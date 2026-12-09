package com.songguomusic.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.songguomusic.app.data.sources.MusicDataSource
import com.songguomusic.app.data.sources.MusicDataSourceRepository
import com.songguomusic.app.data.sources.MusicSourceProtocolRegistry
import com.songguomusic.app.data.sources.SourceConnectionException
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class MusicSourceDraft(
    val id: String? = null,
    val protocolId: String,
    val name: String = "",
    val address: String = "",
    val username: String = "",
    val password: String = "",
) {
    override fun toString() = "MusicSourceDraft(redacted)"
}

internal data class MusicDataSourcesState(
    val sources: List<MusicDataSource> = emptyList(),
    val draft: MusicSourceDraft? = null,
    val browsingSource: MusicDataSource? = null,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val notice: String? = null,
    val error: String? = null,
    val deleteId: String? = null,
)

@HiltViewModel
internal class MusicDataSourcesViewModel @Inject constructor(
    val registry: MusicSourceProtocolRegistry,
    private val repository: MusicDataSourceRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(MusicDataSourcesState())
    val state = mutableState.asStateFlow()
    private var operation: Job? = null

    init {
        viewModelScope.launch {
            try {
                repository.sources.collect { sources -> mutableState.update { it.copy(sources = sources, loading = false) } }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                mutableState.update { it.copy(loading = false, error = "音乐源读取失败，请重试；已有数据未删除") }
            }
        }
    }

    fun add(protocolId: String) {
        if (state.value.busy || state.value.loading) return
        mutableState.update { it.copy(draft = MusicSourceDraft(protocolId = protocolId), notice = null, error = null, deleteId = null) }
    }

    fun edit(source: MusicDataSource) {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, error = null, notice = null, deleteId = null) }
        operation = viewModelScope.launch {
            try {
                val credentials = repository.credentials(source)
                mutableState.update { it.copy(draft = MusicSourceDraft(source.id, source.protocolId, source.name,
                    source.address, credentials.username, credentials.password)) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                mutableState.update { it.copy(error = "凭证读取失败，请删除该源后重新添加") }
            } finally { mutableState.update { it.copy(busy = false) } }
        }
    }

    fun change(transform: (MusicSourceDraft) -> MusicSourceDraft) {
        if (!state.value.busy) mutableState.update { it.copy(draft = it.draft?.let(transform), error = null) }
    }

    fun back() {
        // Keep controls locked until the cancelled operation finishes its cleanup.
        // Its finally block must not unlock a newer check/edit operation.
        val pending = operation?.takeUnless { it.isCompleted }
        pending?.cancel()
        operation = pending
        mutableState.update { it.copy(draft = null, browsingSource = null, busy = pending != null, error = null, deleteId = null) }
    }

    fun browse(source: MusicDataSource) {
        if (!state.value.busy) mutableState.update { it.copy(browsingSource = source, error = null, notice = null) }
    }

    fun checkAndSave() {
        val draft = state.value.draft ?: return
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, error = null, notice = null) }
        operation = viewModelScope.launch {
            try {
                repository.checkAndSave(draft.id, draft.protocolId, draft.name, draft.address, draft.username, draft.password)
                mutableState.update { it.copy(draft = null, notice = "连接成功，音乐源已保存") }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                val reason = (e as? SourceConnectionException)?.reason ?: "本地加密保存失败，请检查设备存储后重试"
                mutableState.update { it.copy(error = "连接服务器失败：$reason") }
            } finally { mutableState.update { it.copy(busy = false) } }
        }
    }

    fun requestDelete(id: String?) {
        if (!state.value.busy) mutableState.update { it.copy(deleteId = id, error = null, notice = null) }
    }

    fun delete() {
        val id = state.value.deleteId ?: return
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true) }
        operation = viewModelScope.launch {
            try {
                repository.delete(id)
                mutableState.update { it.copy(deleteId = null, notice = "音乐源已删除") }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                mutableState.update { it.copy(error = "删除失败，请检查设备存储后重试") }
            } finally { mutableState.update { it.copy(busy = false) } }
        }
    }
}
