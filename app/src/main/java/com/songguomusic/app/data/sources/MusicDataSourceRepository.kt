package com.songguomusic.app.data.sources

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.songguomusic.app.data.remote.PlatformSecretCrypto
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.musicDataSourcesStore by preferencesDataStore("music_data_sources")

internal fun stableDeviceId(saved: String?) = saved ?: UUID.randomUUID().toString()

internal suspend fun Context.embyDeviceId(): String {
    val key = stringPreferencesKey("emby_device_id")
    return musicDataSourcesStore.edit { it[key] = stableDeviceId(it[key]) }[key]!!
}

@Serializable
internal data class MusicDataSource(
    val id: String,
    val protocolId: String,
    val name: String,
    val address: String,
    val credentialCiphertext: String,
)

@Serializable
internal data class MusicSourceCredentials(val username: String, val password: String) {
    override fun toString() = "MusicSourceCredentials(redacted)"
}

@Singleton
internal class MusicDataSourceRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val registry: MusicSourceProtocolRegistry,
) {
    private val key = stringPreferencesKey("sources_v1")
    private val json = Json { ignoreUnknownKeys = true }
    // Reuse the existing Keystore-backed AES/GCM implementation, never plaintext preferences.
    private val crypto by lazy { PlatformSecretCrypto() }
    private fun decode(value: String?): List<MusicDataSource> =
        value?.let { json.decodeFromString<List<MusicDataSource>>(it) }.orEmpty()
    val sources: Flow<List<MusicDataSource>> = context.musicDataSourcesStore.data
        .map { decode(it[key]) }.flowOn(Dispatchers.Default)

    suspend fun credentials(source: MusicDataSource): MusicSourceCredentials = withContext(Dispatchers.IO) {
        json.decodeFromString(crypto.decrypt(source.credentialCiphertext))
    }

    suspend fun checkAndSave(
        id: String?, protocolId: String, name: String, address: String, username: String, password: String,
    ) = withContext(Dispatchers.IO) {
        if (name.isBlank()) throw SourceConnectionException("请填写音乐源名称")
        if (username.isBlank()) throw SourceConnectionException("请填写用户名")
        if (password.isEmpty()) throw SourceConnectionException("请填写密码")
        val protocol = registry.find(protocolId)
        val base = protocol.normalizeAddress(address)
        protocol.checkConnection(base, username.trim(), password)
        // Only a successful ping reaches encryption and the atomic DataStore edit.
        val record = MusicDataSource(id ?: UUID.randomUUID().toString(), protocolId, name.trim(), base,
            crypto.encrypt(json.encodeToString(MusicSourceCredentials(username.trim(), password))))
        context.musicDataSourcesStore.edit { prefs ->
            val current = decode(prefs[key])
            if (id != null && current.none { it.id == id }) throw SourceConnectionException("音乐源已被删除，请重新添加")
            prefs[key] = json.encodeToString(current.filterNot { it.id == record.id } + record)
        }
    }

    suspend fun delete(id: String) {
        context.musicDataSourcesStore.edit { prefs ->
            prefs[key] = json.encodeToString(decode(prefs[key]).filterNot { it.id == id })
        }
    }
}
