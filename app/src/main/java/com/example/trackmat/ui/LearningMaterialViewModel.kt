package com.example.trackmat.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.trackmat.data.AttachmentStorage
import com.example.trackmat.data.CopyResult
import com.example.trackmat.data.LearningMaterial
import com.example.trackmat.data.LearningMaterialDatabase
import com.example.trackmat.data.LearningMaterialRepository
import com.example.trackmat.data.MaterialAttachment
import com.example.trackmat.data.MaterialType
import com.example.trackmat.data.PendingAttachment
import com.example.trackmat.data.TaskProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class FilterType {
    ALL, ASSIGNMENT, ACTIVITY, EXERCISE, PROJECT, CUSTOM
}

fun FilterType.menuLabel(): String = when (this) {
    FilterType.ALL -> "All"
    FilterType.ASSIGNMENT -> "Assignment"
    FilterType.ACTIVITY -> "Activity"
    FilterType.EXERCISE -> "Exercise"
    FilterType.PROJECT -> "Project"
    FilterType.CUSTOM -> "Custom"
}

class LearningMaterialViewModel(
    private val repository: LearningMaterialRepository
) : ViewModel() {

    private val _filterType = MutableStateFlow(FilterType.ALL)
    val filterType = _filterType.asStateFlow()

    val materials: StateFlow<List<LearningMaterial>> = combine(
        repository.getAllMaterials(),
        _filterType
    ) { materials, filter ->
        when (filter) {
            FilterType.ALL -> materials
            FilterType.ASSIGNMENT -> materials.filter { it.type == MaterialType.ASSIGNMENT }
            FilterType.ACTIVITY -> materials.filter { it.type == MaterialType.ACTIVITY }
            FilterType.EXERCISE -> materials.filter { it.type == MaterialType.EXERCISE }
            FilterType.PROJECT -> materials.filter { it.type == MaterialType.PROJECT }
            FilterType.CUSTOM -> materials.filter { it.type == MaterialType.CUSTOM }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val attachmentCounts: StateFlow<Map<Int, Int>> = repository.getAttachmentCounts()
        .map { counts -> counts.associate { it.materialId to it.count } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    fun setFilterType(type: FilterType) {
        _filterType.value = type
    }

    private val _currentMaterial = MutableStateFlow<LearningMaterial?>(null)
    val currentMaterial = _currentMaterial.asStateFlow()

    private val _observingMaterialId = MutableStateFlow<Int?>(null)
    val observingMaterialId = _observingMaterialId.asStateFlow()

    private val _materialLoadResolved = MutableStateFlow(false)
    val materialLoadResolved = _materialLoadResolved.asStateFlow()

    private val _attachments = MutableStateFlow<List<MaterialAttachment>>(emptyList())
    val attachments = _attachments.asStateFlow()

    private val _pendingAttachments = MutableStateFlow<List<PendingAttachment>>(emptyList())
    val pendingAttachments = _pendingAttachments.asStateFlow()

    private val _removedAttachmentIds = MutableStateFlow<Set<Int>>(emptySet())
    val removedAttachmentIds = _removedAttachmentIds.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage = _userMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()

    private var loadMaterialJob: Job? = null

    fun loadMaterial(id: Int) {
        loadMaterialJob?.cancel()
        _removedAttachmentIds.value = emptySet()
        _observingMaterialId.value = id
        _materialLoadResolved.value = false
        loadMaterialJob = viewModelScope.launch {
            launch {
                repository.getMaterialById(id).collect { material ->
                    _currentMaterial.value = material
                    _materialLoadResolved.value = true
                }
            }
            launch {
                repository.getAttachmentsForMaterial(id).collect { items ->
                    _attachments.value = items
                }
            }
        }
    }

    fun clearCurrentMaterial() {
        loadMaterialJob?.cancel()
        _currentMaterial.value = null
        _attachments.value = emptyList()
        _observingMaterialId.value = null
        _materialLoadResolved.value = false
        clearAttachmentEdits()
    }

    fun clearAttachmentEdits() {
        _pendingAttachments.value = emptyList()
        _removedAttachmentIds.value = emptySet()
    }

    fun consumeUserMessage() {
        _userMessage.value = null
    }

    fun queueAttachments(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val current = _pendingAttachments.value.toMutableList()
            val messages = mutableListOf<String>()
            withContext(Dispatchers.IO) {
                uris.forEach { uri ->
                    when (val result = repository.inspectUri(uri)) {
                        is CopyResult.Success -> {
                            if (current.none { it.uri == uri }) {
                                current += PendingAttachment(
                                    uri = uri,
                                    fileName = result.fileName,
                                    mimeType = result.mimeType,
                                    fileSize = result.fileSize
                                )
                            }
                        }
                        is CopyResult.Rejected -> messages += result.reason
                    }
                }
            }
            _pendingAttachments.value = current
            if (messages.isNotEmpty()) {
                _userMessage.value = messages.distinct().joinToString("\n")
            }
        }
    }

    fun removePendingAttachment(uri: Uri) {
        _pendingAttachments.value = _pendingAttachments.value.filterNot { it.uri == uri }
    }

    fun removeExistingAttachment(id: Int) {
        _removedAttachmentIds.value = _removedAttachmentIds.value + id
    }

    fun updateProgress(material: LearningMaterial, progress: TaskProgress) {
        if (material.progress == progress) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.updateMaterial(material.copy(progress = progress))
            }
        }
    }

    fun saveMaterial(
        id: Int?,
        title: String,
        notes: String,
        type: MaterialType,
        customTypeName: String,
        dueDate: Long,
        progress: TaskProgress,
        onComplete: () -> Unit
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val pendingUris = _pendingAttachments.value.map { it.uri }
                val removedIds = _removedAttachmentIds.value
                val toRemove = _attachments.value.filter { it.id in removedIds }

                val persistedCustomName =
                    if (type == MaterialType.CUSTOM) customTypeName.trim() else ""
                val materialId = withContext(Dispatchers.IO) {
                    val savedId = if (id != null) {
                        repository.updateMaterial(
                            LearningMaterial(
                                id = id,
                                title = title,
                                notes = notes,
                                type = type,
                                customTypeName = persistedCustomName,
                                dueDate = dueDate,
                                progress = progress
                            )
                        )
                        id
                    } else {
                        repository.insertMaterial(
                            LearningMaterial(
                                title = title,
                                notes = notes,
                                type = type,
                                customTypeName = persistedCustomName,
                                dueDate = dueDate,
                                progress = progress
                            )
                        ).toInt()
                    }
                    repository.deleteAttachments(toRemove)
                    val errors = repository.addAttachmentsFromUris(savedId, pendingUris)
                    savedId to errors
                }

                _pendingAttachments.value = emptyList()
                _removedAttachmentIds.value = emptySet()

                val errors = materialId.second
                if (errors.isNotEmpty()) {
                    _userMessage.value = errors.distinct().joinToString("\n")
                }
                onComplete()
            } catch (e: Exception) {
                _userMessage.value = e.message ?: "Couldn't save this material."
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteMaterial(material: LearningMaterial, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteMaterial(material)
                }
                clearCurrentMaterial()
                onComplete()
                _userMessage.value = "Material deleted."
            } catch (e: Exception) {
                _userMessage.value = e.message ?: "Couldn't delete this material."
            }
        }
    }

    fun openAttachment(context: Context, attachment: MaterialAttachment) {
        val opened = repository.openAttachment(context, attachment)
        if (!opened) {
            _userMessage.value = "No app found to open ${attachment.fileName}"
        }
    }

    fun fileFor(storedName: String): File = repository.fileFor(storedName)

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(extras[APPLICATION_KEY])
                val database = LearningMaterialDatabase.getDatabase(application)
                val storage = AttachmentStorage(application)
                val repository = LearningMaterialRepository(
                    dao = database.learningMaterialDao(),
                    attachmentStorage = storage
                )
                return LearningMaterialViewModel(repository) as T
            }
        }
    }
}
