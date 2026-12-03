package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.data.model.StyleToken
import com.example.data.model.UiState
import com.example.data.repository.StudioRepository
import com.example.data.templates.FramePreset
import com.example.data.templates.StarterProjectTemplate
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HubViewModel(
    private val repository: StudioRepository,
    private val currentUserId: String,
) : ViewModel() {

    val projectsState: StateFlow<UiState<List<DesignProject>>> = repository.observeProjects(currentUserId)
        .map<List<DesignProject>, UiState<List<DesignProject>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing projects", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat daftar proyek"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading,
        )

    val stylesState: StateFlow<UiState<List<StyleToken>>> = repository.observeStyleTokens(currentUserId)
        .map<List<StyleToken>, UiState<List<StyleToken>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing styles", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat token gaya"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading,
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun syncProfile(user: FirebaseUser?) {
        if (user == null) return
        viewModelScope.launch {
            repository.ensureUserProfile(user)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun createFromTemplate(
        template: StarterProjectTemplate,
        customTitle: String? = null,
        onCreated: (String) -> Unit,
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createProject(
                userId = currentUserId,
                title = customTitle?.takeIf { it.isNotBlank() } ?: template.title,
                category = template.category,
                canvasPreset = template.canvasPreset,
                showGrid = true,
                snapEnabled = true,
                frames = template.buildFrames(),
                nodes = template.buildNodes(),
            )
            _isBusy.value = false
            result.onSuccess { newId ->
                onCreated(newId)
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Gagal membuat proyek"
            }
        }
    }

    fun createCustomBlank(
        title: String,
        preset: FramePreset,
        category: ProjectCategory,
        onCreated: (String) -> Unit,
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val frame = DesignFrame(
                id = "frame_1",
                name = preset.label,
                x = 40f,
                y = 40f,
                width = preset.width,
                height = preset.height,
                cornerRadius = preset.cornerRadius,
            )
            val result = repository.createProject(
                userId = currentUserId,
                title = title,
                category = category,
                canvasPreset = preset.label,
                showGrid = true,
                snapEnabled = true,
                frames = listOf(frame),
                nodes = emptyList(),
            )
            _isBusy.value = false
            result.onSuccess { newId ->
                onCreated(newId)
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Gagal membuat kanvas"
            }
        }
    }

    fun duplicateProject(project: DesignProject) {
        viewModelScope.launch {
            val result = repository.createProject(
                userId = currentUserId,
                title = "${project.title.take(70)} (Salinan)",
                category = ProjectCategory.fromLabel(project.category),
                canvasPreset = project.canvasPreset,
                showGrid = project.showGrid,
                snapEnabled = project.snapEnabled,
                frames = project.parsedFrames(),
                nodes = project.parsedNodes(),
            )
            result.onSuccess {
                _statusMessage.value = "Proyek diduplikasi"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Gagal menduplikasi proyek"
            }
        }
    }

    fun renameProject(projectId: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameProject(currentUserId, projectId, newTitle)
                .onSuccess { _statusMessage.value = "Nama proyek diperbarui" }
                .onFailure { _statusMessage.value = it.message ?: "Gagal mengganti nama" }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(currentUserId, projectId)
                .onSuccess { _statusMessage.value = "Proyek dihapus" }
                .onFailure { _statusMessage.value = it.message ?: "Gagal menghapus proyek" }
        }
    }

    fun addStyleToken(name: String, primaryHex: String, secondaryHex: String?, gradientEnabled: Boolean) {
        viewModelScope.launch {
            repository.saveStyleToken(currentUserId, name, primaryHex, secondaryHex, gradientEnabled)
                .onSuccess { _statusMessage.value = "Token warna disimpan" }
                .onFailure { _statusMessage.value = it.message ?: "Gagal menyimpan token" }
        }
    }

    fun deleteStyleToken(styleId: String) {
        viewModelScope.launch {
            repository.deleteStyleToken(currentUserId, styleId)
                .onFailure { _statusMessage.value = it.message ?: "Gagal menghapus token" }
        }
    }

    private companion object {
        const val TAG = "HubVM"
    }
}
