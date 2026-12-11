package com.songguomusic.app.ui.screens.plugins

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.songguomusic.app.data.plugins.MusicPluginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

internal data class PluginManagementState(
    val pluginId: String? = null,
    val capabilities: Set<String> = emptySet(),
    val account: JsonObject? = null,
    val loading: Boolean = false,
    val operation: String? = null,
    val error: String? = null,
    val notice: String? = null,
    val loginInProgress: Boolean = false,
    val loginRevision: Long = 0L,
)

@HiltViewModel
internal class PluginManagementViewModel @Inject constructor(
    val repository: MusicPluginRepository,
) : ViewModel() {
    private val plugins = repository.store.plugins
    private val _state = MutableStateFlow(PluginManagementState())
    val state = _state.asStateFlow()
    private var navigationJob: Job? = null
    private var operationJob: Job? = null
    private var retiringOperation: Job? = null
    private var navigationRevision = 0L
    private var operationRevision = 0L

    fun dismissMessage() { _state.update { it.copy(error = null, notice = null) } }

    fun leaveSection() {
        navigationRevision++
        navigationJob?.cancel()
        cancelOperation()
        _state.update { it.copy(loading = false, operation = null, loginInProgress = false) }
    }

    override fun onCleared() {
        leaveSection()
        super.onCleared()
    }

    fun select(id: String, refreshAccount: Boolean = true, onReady: (() -> Unit)? = null) {
        val previousNavigation = navigationJob
        previousNavigation?.cancel()
        val previousOperation = cancelOperation()
        val revision = ++navigationRevision
        _state.value = PluginManagementState(pluginId = id, loading = true)
        navigationJob = viewModelScope.launch {
            try {
                previousNavigation?.join()
                previousOperation?.join()
                repository.initialize()
                val plugin = plugins.value.firstOrNull { it.manifest.id == id } ?: error("插件已移除")
                val capabilities = if (plugin.enabled) repository.capabilities(id) else emptySet()
                val account = if ("account" in capabilities && refreshAccount) readAccount(id) else repository.accountSnapshot(id)
                if (revision == navigationRevision) {
                    _state.update { it.copy(capabilities = capabilities, account = account, loading = false) }
                    onReady?.invoke()
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) { if (revision == navigationRevision) _state.update { it.copy(loading = false, error = readableError(error)) } }
        }
    }

    fun signIn() {
        val id = _state.value.pluginId ?: return
        if ("signIn" !in _state.value.capabilities) {
            _state.update { it.copy(notice = "此音源可直接使用") }
            return
        }
        operate("正在登录") { revision ->
            _state.update { it.copy(loginInProgress = true, loginRevision = revision) }
            try {
                if (id == "netease") {
                    val method = repository.store.setting(id, "loginMethod").trim().lowercase()
                    if (method.isBlank() || (Build.VERSION.SDK_INT < 28 && method == "web")) {
                        repository.setSetting(id, "loginMethod", if (Build.VERSION.SDK_INT >= 28) "web" else "qr")
                    }
                }
                repository.signIn(id)
                val account = repository.accountSnapshot(id)
                if (revision == operationRevision && _state.value.pluginId == id) {
                    _state.update { it.copy(account = account, notice = if (account != null) "登录完成，个人内容已接入首页与音乐库" else "未取得登录账号，请重试") }
                }
            } finally {
                if (revision == operationRevision) _state.update { it.copy(loginInProgress = false) }
            }
        }
    }

    fun loginSource(id: String) {
        select(id, refreshAccount = false) {
            if (repository.isSignedIn(id)) _state.update { it.copy(notice = "此音源已登录") }
            else signIn()
        }
    }

    fun logoutSource(id: String) {
        select(id, refreshAccount = false, onReady = ::signOut)
    }

    fun signOut() {
        val id = _state.value.pluginId ?: return
        operate("正在退出登录") { revision ->
            repository.signOut(id)
            if (revision == operationRevision && _state.value.pluginId == id)
                _state.update { it.copy(account = null, notice = "已退出此音源账号") }
        }
    }

    private suspend fun readAccount(id: String): JsonObject? = try {
        repository.account(id) as? JsonObject
    } catch (cancelled: CancellationException) { throw cancelled }
    catch (_: Exception) {
        repository.accountSnapshot(id)
    }

    private fun cancelOperation(): Job? {
        val previous = operationJob ?: retiringOperation?.takeUnless { it.isCompleted }
        val login = repository.loginRequest.value?.takeIf {
            _state.value.loginInProgress && it.pluginId == _state.value.pluginId
        }
        operationRevision++
        previous?.cancel()
        operationJob = null
        retiringOperation = previous
        login?.let { repository.finishLogin(it.token, null, true) }
        return previous
    }

    suspend fun awaitPendingOperation() { retiringOperation?.join() }

    private fun operate(label: String, block: suspend (Long) -> Unit) {
        if (operationJob?.isActive == true) return
        val revision = ++operationRevision
        _state.update { it.copy(operation = label, error = null, notice = null) }
        operationJob = viewModelScope.launch {
            try { block(revision) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                if (revision == operationRevision) _state.update { it.copy(error = readableError(error)) }
            }
            finally {
                if (revision == operationRevision) {
                    operationJob = null
                    _state.update { it.copy(operation = null) }
                }
            }
        }
    }

    private fun readableError(error: Exception): String =
        error.message?.takeIf(String::isNotBlank)?.take(300) ?: "操作未完成，请检查连接后重试"
}
