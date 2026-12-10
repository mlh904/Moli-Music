package com.songguomusic.app.update

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.songguomusic.app.BuildConfig
import com.songguomusic.app.ui.components.GlassPressKind
import com.songguomusic.app.ui.components.LocalLiquidGlassMaterialMode
import com.songguomusic.app.ui.components.LocalSettingsDetailStyle
import com.songguomusic.app.ui.components.clearLiquidGlass
import com.songguomusic.app.ui.components.rememberGlassIconIndication
import com.songguomusic.app.ui.motion.LocalSongMotion
import com.songguomusic.app.ui.theme.SongText as Text
import java.io.IOException
import java.net.URI
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull

/** Only transport failures belong here; validation and local file failures stay distinct. */
internal class UpdateNetworkException(message: String, cause: IOException? = null) :
    IOException(message, cause)
internal const val RELEASES_URL = "https://github.com/mlh904/Moli-Music/releases"
internal const val UPDATE_MANIFEST_URL = "https://api.github.com/repos/mlh904/Moli-Music/releases/latest"
internal const val RELEASE_CERTIFICATE_SHA256 = "48f87231fb0da0dbf6775aaa072421bced9967c91c93c41188d7cbe82b9305f8"
internal const val MAX_APK_BYTES = 200L * 1024 * 1024
internal const val AUTO_CHECK_INTERVAL_MS = 24L * 60 * 60 * 1000

@Serializable
data class UpdateManifest(
    val schemaVersion: Int,
    val versionCode: Long,
    val versionName: String,
    val minSdk: Int,
    val packageName: String,
    val apkUrl: String,
    val sizeBytes: Long,
    val sha256: String,
    val signingCertificateSha256: String,
    val releaseNotes: String,
    val releaseTag: String = "",
    /** False when the manifest was derived from a GitHub release, which carries no version code. */
    val declaresVersionCode: Boolean = true,
) {
    val releaseUrl: String get() = "$RELEASES_URL/tag/${releaseTag.ifBlank { "v$versionName" }}"
}

internal object UpdatePolicy {
    private val json = Json { ignoreUnknownKeys = true }
    private val versionPattern = Regex("[0-9]+\\.[0-9]+\\.[0-9]+")

    /**
     * Monotonic rank of an x.y.z version (major, then minor, then patch).
     * Version names — not version codes — decide whether a release is newer, so Moli's own
     * numbering never has to line up with the upstream project's.
     */
    fun versionRank(version: String): Long {
        // A version without capture groups matches but yields an empty group list.
        val parts = version.split('.')
            .takeIf { versionPattern.matches(version) && it.size == 3 }
            ?.map { it.toLong() }?.takeIf { it.all { part -> part < 10_000 } }
            ?: error("版本号无效")
        // Plain tuple order: a positional base would make 1.10.0 sort below 1.9.0.
        return parts[0] * 100_000_000L + parts[1] * 10_000L + parts[2]
    }

    fun isNewerVersion(remote: String, installed: String): Boolean =
        versionRank(remote) > versionRank(installed)

    fun parse(text: String): UpdateManifest {
        require(text.length <= 64 * 1024) { "更新说明过大" }
        val root = json.parseToJsonElement(text).jsonObject
        val manifest = if ("schemaVersion" in root) {
            json.decodeFromString<UpdateManifest>(text)
        } else {
            val tag = root["tag_name"]?.jsonPrimitive?.contentOrNull
                ?: error("GitHub 发布标签缺失")
            val version = Regex("moli-v(\\d+\\.\\d+\\.\\d+)(?:-r\\d+)?").matchEntire(tag)?.groupValues?.get(1)
                ?: error("GitHub 发布版本无效")
            val asset = root["assets"]?.jsonArray
                ?.firstOrNull { it.jsonObject["name"]?.jsonPrimitive?.contentOrNull
                    ?.endsWith(".apk", ignoreCase = true) == true }
                ?.jsonObject ?: error("GitHub 发布缺少 APK")
            val assetUrl = asset["browser_download_url"]?.jsonPrimitive?.contentOrNull
                ?: error("GitHub APK 地址缺失")
            val digest = asset["digest"]?.jsonPrimitive?.contentOrNull.orEmpty().removePrefix("sha256:")
            require(digest.matches(Regex("[a-fA-F0-9]{64}"))) { "GitHub APK 校验信息缺失" }
            UpdateManifest(
                schemaVersion = 1,
                // A GitHub release declares no version code; the version name decides whether
                // this is an update, and the downloaded APK must still be newer than the
                // installed build (see verifyIdentity).
                versionCode = 0,
                declaresVersionCode = false,
                versionName = version,
                minSdk = 26,
                packageName = BuildConfig.APPLICATION_ID,
                apkUrl = assetUrl,
                sizeBytes = asset["size"]?.jsonPrimitive?.longOrNull ?: error("GitHub APK 大小缺失"),
                sha256 = digest,
                signingCertificateSha256 = RELEASE_CERTIFICATE_SHA256,
                releaseNotes = root["body"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                releaseTag = tag,
            )
        }
        require(manifest.schemaVersion == 1) { "暂不支持此更新格式" }
        require(manifest.packageName == BuildConfig.APPLICATION_ID) { "安装包不属于当前Moli Music应用" }
        require(manifest.minSdk >= 26) { "更新版本信息无效" }
        require(!manifest.declaresVersionCode || manifest.versionCode > 0) { "更新版本信息无效" }
        require(versionPattern.matches(manifest.versionName)) { "更新版本号无效" }
        require(manifest.sizeBytes in 1..MAX_APK_BYTES) { "安装包大小无效" }
        require(manifest.sha256.matches(Regex("[a-fA-F0-9]{64}"))) { "缺少安装包校验信息" }
        require(manifest.signingCertificateSha256.equals(RELEASE_CERTIFICATE_SHA256, true)) { "更新签名信息不匹配" }
        val url = URI(manifest.apkUrl)
        require(url.scheme == "https" && url.host == "github.com" && url.port == -1 &&
            url.userInfo == null && url.query == null && url.fragment == null &&
            url.rawPath.startsWith("/mlh904/Moli-Music/releases/download/${manifest.releaseTag.ifBlank { "v${manifest.versionName}" }}/")) {
            "更新下载地址不属于官方发布仓库"
        }
        require(manifest.releaseNotes.length <= 12_000) { "更新说明过大" }
        return manifest
    }

    fun shouldCheckAutomatically(nowMs: Long, lastAttemptMs: Long): Boolean =
        lastAttemptMs <= 0 || nowMs < lastAttemptMs || nowMs - lastAttemptMs >= AUTO_CHECK_INTERVAL_MS

    fun verifyIdentity(
        manifest: UpdateManifest,
        actualPackage: String,
        actualCode: Long,
        actualVersionName: String,
        actualSigners: Set<String>,
        installedSigners: Set<String>,
    ) {
        require(actualPackage == BuildConfig.APPLICATION_ID && actualPackage == manifest.packageName) {
            "安装包版本或包名与发布信息不一致"
        }
        require(actualVersionName == manifest.versionName &&
            (!manifest.declaresVersionCode || actualCode == manifest.versionCode)) {
            "安装包版本或包名与发布信息不一致"
        }
        // Android refuses to install over a build with an equal or higher version code.
        require(actualCode > BuildConfig.VERSION_CODE.toLong()) { "安装包版本不比当前版本新" }
        val signers = actualSigners.map { it.lowercase() }.toSet()
        require(signers == setOf(RELEASE_CERTIFICATE_SHA256)) { "安装包不是正式签名版本" }
        require(signers == installedSigners.map { it.lowercase() }.toSet()) {
            "当前安装的是不同签名版本，无法覆盖更新。请勿卸载，以免丢失数据。"
        }
    }
}

/** Shared flat update action: no elevation, ripple, or pressed scrim. */
@Composable
internal fun UpdateActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    enabled: Boolean = true,
    visualEnabled: Boolean = enabled,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val motion = LocalSongMotion.current
    val flatDetail = LocalSettingsDetailStyle.current
    val container by animateColorAsState(
        if (flatDetail) contentColor.copy(alpha = if (enabled && pressed) .08f else .045f) else containerColor,
        motion.fade(), label = "actionContainer",
    )
    val border by animateColorAsState(
        if (flatDetail) contentColor.copy(alpha = .09f) else borderColor,
        motion.fade(), label = "actionBorder",
    )
    val indication = rememberGlassIconIndication(GlassPressKind.Capsule)
    val shape = RoundedCornerShape(14.dp)
    val showFocus = enabled && focused
    val labelColor = if (visualEnabled) contentColor else contentColor.copy(alpha = contentColor.alpha * 0.38f)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .then(if (!flatDetail && LocalLiquidGlassMaterialMode.current != null) Modifier.clearLiquidGlass(shape) else Modifier)
            // Detail actions share a flat tint; other surfaces retain the caller's glass tint.
            .background(if (visualEnabled) container else container.copy(alpha = container.alpha * 0.5f))
            .border(
                width = if (showFocus) 2.dp else 1.dp,
                color = when {
                    showFocus -> contentColor.copy(alpha = 0.65f)
                    visualEnabled -> border
                    else -> border.copy(alpha = border.alpha * 0.5f)
                },
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = if (flatDetail) null else indication,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = labelColor)
    }
}
