package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiArchitectService
import com.example.data.PreferencesRepository
import com.example.data.StudioRepository
import com.example.i18n.AppLang
import com.example.model.AiBlueprintResult
import com.example.model.AiGenerationRecord
import com.example.model.AppProject
import com.example.model.AppTemplate
import com.example.model.ComponentStyle
import com.example.model.ComponentType
import com.example.model.TemplateCatalog
import com.example.model.UiComponent
import com.example.model.UiScreen
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface ProjectsUiState {
    data object Loading : ProjectsUiState
    data class Success(val projects: List<AppProject>) : ProjectsUiState
    data class Error(val message: String) : ProjectsUiState
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data class Generating(val charsReceived: Int = 0) : AiUiState
    data class BlueprintReady(val blueprint: AiBlueprintResult) : AiUiState
    data class ReviewStreaming(val text: String) : AiUiState
    data class ReviewReady(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

enum class StudioTab { HOME, BUILDER, AI, CODE, SETTINGS }

class StudioViewModel(
    private val userId: String,
    private val displayName: String,
    private val repository: StudioRepository,
    private val preferences: PreferencesRepository,
    private val aiService: AiArchitectService = AiArchitectService()
) : ViewModel() {

    private val _activeTab = MutableStateFlow(StudioTab.HOME)
    val activeTab: StateFlow<StudioTab> = _activeTab.asStateFlow()

    private val _showTemplates = MutableStateFlow(false)
    val showTemplates: StateFlow<Boolean> = _showTemplates.asStateFlow()

    private val _activeProjectId = MutableStateFlow<String?>(null)
    val activeProjectId: StateFlow<String?> = _activeProjectId.asStateFlow()

    private val _draftProject = MutableStateFlow<AppProject?>(null)
    val draftProject: StateFlow<AppProject?> = _draftProject.asStateFlow()

    private val _activeScreenIndex = MutableStateFlow(0)
    val activeScreenIndex: StateFlow<Int> = _activeScreenIndex.asStateFlow()

    private val _selectedComponentId = MutableStateFlow<String?>(null)
    val selectedComponentId: StateFlow<String?> = _selectedComponentId.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    // Undo / Redo stacks for visual canvas editing
    private val undoStack = ArrayDeque<AppProject>()
    private val redoStack = ArrayDeque<AppProject>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    val projectsState: StateFlow<ProjectsUiState> = repository.observeProjects()
        .map<List<AppProject>, ProjectsUiState> { list ->
            val currentDraft = _draftProject.value
            val currentId = _activeProjectId.value
            if (currentId == null && list.isNotEmpty()) {
                val first = list.first()
                _activeProjectId.value = first.id
                _draftProject.value = first
                _activeScreenIndex.value = 0
            } else if (currentId != null && currentDraft == null) {
                val found = list.firstOrNull { it.id == currentId }
                if (found != null) {
                    _draftProject.value = found
                }
            }
            ProjectsUiState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(ProjectsUiState.Error(rootError.message ?: "Failed to load projects"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ProjectsUiState.Loading
        )

    val aiHistory: StateFlow<List<AiGenerationRecord>> = repository.observeAiHistory()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val languageFlow: StateFlow<AppLang> = preferences.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLang.AR)

    val darkThemeFlow: StateFlow<Boolean> = preferences.darkThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    init {
        viewModelScope.launch {
            repository.upsertUserProfile(
                displayName = displayName.ifBlank { "Builder" },
                langCode = languageFlow.value.code,
                darkTheme = darkThemeFlow.value
            )
        }
    }

    fun selectTab(tab: StudioTab) {
        _showTemplates.value = false
        _activeTab.value = tab
    }

    fun openTemplates() {
        _showTemplates.value = true
    }

    fun closeTemplates() {
        _showTemplates.value = false
    }

    fun toggleLanguage(current: AppLang) {
        val next = if (current == AppLang.AR) AppLang.EN else AppLang.AR
        setLanguage(next)
    }

    fun setLanguage(lang: AppLang) {
        viewModelScope.launch {
            preferences.setLanguage(lang)
            repository.upsertUserProfile(
                displayName = displayName.ifBlank { "Builder" },
                langCode = lang.code,
                darkTheme = darkThemeFlow.value
            )
        }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch {
            preferences.setDarkTheme(dark)
            repository.upsertUserProfile(
                displayName = displayName.ifBlank { "Builder" },
                langCode = languageFlow.value.code,
                darkTheme = dark
            )
        }
    }

    fun openProject(project: AppProject) {
        _activeProjectId.value = project.id
        _draftProject.value = project
        _activeScreenIndex.value = 0
        _selectedComponentId.value = null
        undoStack.clear()
        redoStack.clear()
        syncUndoRedoFlags()
        _showTemplates.value = false
        _activeTab.value = StudioTab.BUILDER
    }

    fun createNewProject(
        nameAr: String,
        nameEn: String,
        packageName: String,
        description: String,
        paletteKey: String,
        darkPreview: Boolean,
        rtlPreview: Boolean,
        toastMsg: String
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val initialScreen = UiScreen(
                id = "scr_${UUID.randomUUID().toString().take(8)}",
                titleEn = "Home",
                titleAr = "الرئيسية",
                route = "home",
                components = listOf(
                    UiComponent(
                        id = "cmp_${UUID.randomUUID().toString().take(8)}",
                        type = ComponentType.TOP_BAR,
                        labelEn = nameEn.ifBlank { "My App" },
                        labelAr = nameAr.ifBlank { "تطبيقي" },
                        subTextEn = "Welcome",
                        subTextAr = "مرحبًا بك",
                        style = ComponentStyle.PRIMARY,
                        iconKey = "SPARK"
                    ),
                    UiComponent(
                        id = "cmp_${UUID.randomUUID().toString().take(8)}",
                        type = ComponentType.HERO_BANNER,
                        labelEn = nameEn.ifBlank { "My App" },
                        labelAr = nameAr.ifBlank { "تطبيقي" },
                        subTextEn = description.ifBlank { "Designed with DroidCraft Studio" },
                        subTextAr = description.ifBlank { "مصمم باستخدام استوديو درويد كرافت" },
                        style = ComponentStyle.PRIMARY,
                        iconKey = "STAR"
                    ),
                    UiComponent(
                        id = "cmp_${UUID.randomUUID().toString().take(8)}",
                        type = ComponentType.PRIMARY_BUTTON,
                        labelEn = "Get Started",
                        labelAr = "ابدأ الآن",
                        style = ComponentStyle.PRIMARY,
                        iconKey = "BOLT"
                    )
                )
            )
            val newProject = AppProject(
                userId = userId,
                nameEn = nameEn.ifBlank { nameAr.ifBlank { "My Android App" } },
                nameAr = nameAr.ifBlank { nameEn.ifBlank { "تطبيقي" } },
                packageName = packageName.ifBlank { "com.studio.myapp" },
                description = description,
                templateKey = "BLANK",
                paletteKey = paletteKey,
                darkPreview = darkPreview,
                rtlPreview = rtlPreview,
                screens = listOf(initialScreen)
            )
            repository.createProject(newProject)
                .onSuccess { id ->
                    openProject(newProject.copy(id = id))
                    _toastEvent.tryEmit(toastMsg)
                }
                .onFailure { e ->
                    _toastEvent.tryEmit(e.localizedMessage ?: "Failed to create project")
                }
            _isSaving.value = false
        }
    }

    fun createFromTemplate(template: AppTemplate, toastMsg: String) {
        viewModelScope.launch {
            _isSaving.value = true
            val project = TemplateCatalog.createProjectFromTemplate(template, userId).copy(
                rtlPreview = languageFlow.value.isArabic
            )
            repository.createProject(project)
                .onSuccess { id ->
                    openProject(project.copy(id = id))
                    _toastEvent.tryEmit(toastMsg)
                }
                .onFailure { e ->
                    _toastEvent.tryEmit(e.localizedMessage ?: "Failed to apply template")
                }
            _isSaving.value = false
        }
    }

    fun duplicateProject(project: AppProject, toastMsg: String) {
        viewModelScope.launch {
            _isSaving.value = true
            val copy = project.copy(
                id = "",
                nameEn = "${project.nameEn} Copy",
                nameAr = "${project.nameAr} (نسخة)"
            )
            repository.createProject(copy)
                .onSuccess { _toastEvent.tryEmit(toastMsg) }
                .onFailure { e -> _toastEvent.tryEmit(e.localizedMessage ?: "Duplicate failed") }
            _isSaving.value = false
        }
    }

    fun deleteProject(projectId: String, toastMsg: String) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.deleteProject(projectId)
                .onSuccess {
                    if (_activeProjectId.value == projectId) {
                        _activeProjectId.value = null
                        _draftProject.value = null
                        undoStack.clear()
                        redoStack.clear()
                        syncUndoRedoFlags()
                    }
                    _toastEvent.tryEmit(toastMsg)
                }
                .onFailure { e ->
                    _toastEvent.tryEmit(e.localizedMessage ?: "Delete failed")
                }
            _isSaving.value = false
        }
    }

    private fun pushMutation(mutator: (AppProject) -> AppProject, autoSave: Boolean = true) {
        val current = _draftProject.value ?: return
        undoStack.addLast(current)
        if (undoStack.size > 25) undoStack.removeFirst()
        redoStack.clear()
        val updated = mutator(current)
        _draftProject.value = updated
        syncUndoRedoFlags()
        if (autoSave) saveActiveProject(silent = true)
    }

    private fun syncUndoRedoFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        _draftProject.value?.let { redoStack.addLast(it) }
        _draftProject.value = prev
        if (_activeScreenIndex.value >= prev.screens.size) {
            _activeScreenIndex.value = (prev.screens.size - 1).coerceAtLeast(0)
        }
        syncUndoRedoFlags()
        saveActiveProject(silent = true)
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        _draftProject.value?.let { undoStack.addLast(it) }
        _draftProject.value = next
        syncUndoRedoFlags()
        saveActiveProject(silent = true)
    }

    fun saveActiveProject(silent: Boolean = false, toastMsg: String? = null) {
        val project = _draftProject.value ?: return
        if (project.id.isBlank()) return
        viewModelScope.launch {
            _isSaving.value = true
            repository.updateProject(project)
                .onSuccess {
                    if (!silent && toastMsg != null) _toastEvent.tryEmit(toastMsg)
                }
                .onFailure { e ->
                    _toastEvent.tryEmit(e.localizedMessage ?: "Cloud save failed")
                }
            _isSaving.value = false
        }
    }

    fun selectScreen(index: Int) {
        val count = _draftProject.value?.screens?.size ?: 0
        if (index in 0 until count) {
            _activeScreenIndex.value = index
            _selectedComponentId.value = null
        }
    }

    fun addScreen(titleAr: String, titleEn: String, route: String) {
        val project = _draftProject.value ?: return
        if (project.screens.size >= 12) return
        val newScreen = UiScreen(
            id = "scr_${UUID.randomUUID().toString().take(8)}",
            titleEn = titleEn.ifBlank { "Screen ${project.screens.size + 1}" },
            titleAr = titleAr.ifBlank { "شاشة ${project.screens.size + 1}" },
            route = route.lowercase().replace(Regex("[^a-z0-9_]"), "").ifBlank { "screen_${project.screens.size + 1}" },
            components = listOf(
                UiComponent(
                    id = "cmp_${UUID.randomUUID().toString().take(8)}",
                    type = ComponentType.TOP_BAR,
                    labelEn = titleEn.ifBlank { "New Screen" },
                    labelAr = titleAr.ifBlank { "شاشة جديدة" },
                    style = ComponentStyle.PRIMARY,
                    iconKey = "SPARK"
                )
            )
        )
        pushMutation({ it.copy(screens = it.screens + newScreen) })
        _activeScreenIndex.value = project.screens.size
    }

    fun deleteActiveScreen() {
        val project = _draftProject.value ?: return
        if (project.screens.size <= 1) return
        val idx = _activeScreenIndex.value.coerceIn(0, project.screens.lastIndex)
        pushMutation({ p -> p.copy(screens = p.screens.filterIndexed { i, _ -> i != idx }) })
        _activeScreenIndex.value = (idx - 1).coerceAtLeast(0)
        _selectedComponentId.value = null
    }

    fun toggleDarkPreview() {
        pushMutation({ it.copy(darkPreview = !it.darkPreview) })
    }

    fun toggleRtlPreview() {
        pushMutation({ it.copy(rtlPreview = !it.rtlPreview) })
    }

    fun selectComponent(componentId: String?) {
        _selectedComponentId.value = componentId
    }

    fun addComponent(type: ComponentType) {
        val idx = _activeScreenIndex.value
        val newCmp = UiComponent(
            id = "cmp_${UUID.randomUUID().toString().take(8)}",
            type = type,
            labelEn = type.defaultLabelEn,
            labelAr = type.defaultLabelAr,
            subTextEn = type.defaultSubEn,
            subTextAr = type.defaultSubAr,
            style = ComponentStyle.PRIMARY,
            iconKey = "SPARK",
            checked = true,
            progress = 0.68f
        )
        pushMutation({ p ->
            val screens = p.screens.toMutableList()
            if (idx in screens.indices) {
                val s = screens[idx]
                if (s.components.size < 30) {
                    screens[idx] = s.copy(components = s.components + newCmp)
                }
            }
            p.copy(screens = screens)
        })
        _selectedComponentId.value = newCmp.id
    }

    fun updateComponent(updated: UiComponent) {
        val idx = _activeScreenIndex.value
        pushMutation({ p ->
            val screens = p.screens.toMutableList()
            if (idx in screens.indices) {
                val s = screens[idx]
                screens[idx] = s.copy(components = s.components.map { if (it.id == updated.id) updated else it })
            }
            p.copy(screens = screens)
        })
    }

    fun moveComponent(componentId: String, delta: Int) {
        val idx = _activeScreenIndex.value
        pushMutation({ p ->
            val screens = p.screens.toMutableList()
            if (idx in screens.indices) {
                val list = screens[idx].components.toMutableList()
                val pos = list.indexOfFirst { it.id == componentId }
                val target = pos + delta
                if (pos >= 0 && target in list.indices) {
                    val item = list.removeAt(pos)
                    list.add(target, item)
                    screens[idx] = screens[idx].copy(components = list)
                }
            }
            p.copy(screens = screens)
        })
    }

    fun duplicateComponent(componentId: String) {
        val idx = _activeScreenIndex.value
        pushMutation({ p ->
            val screens = p.screens.toMutableList()
            if (idx in screens.indices) {
                val list = screens[idx].components.toMutableList()
                val pos = list.indexOfFirst { it.id == componentId }
                if (pos >= 0 && list.size < 30) {
                    val clone = list[pos].copy(id = "cmp_${UUID.randomUUID().toString().take(8)}")
                    list.add(pos + 1, clone)
                    screens[idx] = screens[idx].copy(components = list)
                }
            }
            p.copy(screens = screens)
        })
    }

    fun deleteComponent(componentId: String) {
        val idx = _activeScreenIndex.value
        pushMutation({ p ->
            val screens = p.screens.toMutableList()
            if (idx in screens.indices) {
                screens[idx] = screens[idx].copy(
                    components = screens[idx].components.filterNot { it.id == componentId }
                )
            }
            p.copy(screens = screens)
        })
        if (_selectedComponentId.value == componentId) _selectedComponentId.value = null
    }

    fun updateProjectMetadata(
        nameAr: String,
        nameEn: String,
        packageName: String,
        minSdk: Int,
        targetSdk: Int,
        versionName: String,
        versionCode: Int,
        paletteKey: String,
        toastMsg: String
    ) {
        pushMutation({ p ->
            p.copy(
                nameAr = nameAr.trim().ifBlank { p.nameAr },
                nameEn = nameEn.trim().ifBlank { p.nameEn },
                packageName = packageName.trim().ifBlank { p.packageName },
                minSdk = minSdk.coerceIn(21, 35),
                targetSdk = targetSdk.coerceIn(24, 37),
                versionName = versionName.trim().ifBlank { "1.0.0" },
                versionCode = versionCode.coerceIn(1, 100000),
                paletteKey = paletteKey
            )
        }, autoSave = false)
        saveActiveProject(silent = false, toastMsg = toastMsg)
    }

    // --- AI Architect ---

    fun generateAiBlueprint(prompt: String, lang: AppLang) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _aiState.value = AiUiState.Generating(0)
            try {
                val result = aiService.generateBlueprint(
                    userPrompt = prompt.trim(),
                    lang = lang,
                    onStatusProgress = { count ->
                        _aiState.value = AiUiState.Generating(count)
                    }
                )
                _aiState.value = AiUiState.BlueprintReady(result)
                repository.recordAiGeneration(
                    prompt = prompt,
                    languageCode = lang.code,
                    resultTitle = if (lang == AppLang.AR) result.nameAr else result.nameEn,
                    resultSummary = result.summary,
                    screenCount = result.screens.size
                )
            } catch (e: TimeoutCancellationException) {
                Log.e("StudioViewModel", "AI blueprint generation timed out", e)
                _aiState.value = AiUiState.Error(
                    if (lang == AppLang.AR) "انتهت مهلة التوليد. يرجى المحاولة مجددًا."
                    else "Generation timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudioViewModel", "AI blueprint generation failed", e)
                _aiState.value = AiUiState.Error(
                    e.localizedMessage ?: if (lang == AppLang.AR) "تعذر التوليد حاليًا." else "Generation failed."
                )
            }
        }
    }

    fun reviewActiveProjectCode(lang: AppLang) {
        val project = _draftProject.value ?: return
        viewModelScope.launch {
            _aiState.value = AiUiState.Generating(0)
            try {
                val finalText = aiService.reviewProjectStream(project, lang) { partial ->
                    _aiState.value = AiUiState.ReviewStreaming(partial)
                }
                if (finalText.isNotBlank()) {
                    _aiState.value = AiUiState.ReviewReady(finalText)
                } else {
                    _aiState.value = AiUiState.Error("Empty response from AI reviewer.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("StudioViewModel", "AI review timed out", e)
                _aiState.value = AiUiState.Error(
                    if (lang == AppLang.AR) "انتهت مهلة التحليل. حاول مجددًا."
                    else "Review timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudioViewModel", "AI review failed", e)
                _aiState.value = AiUiState.Error(
                    e.localizedMessage ?: "Code review failed."
                )
            }
        }
    }

    fun applyBlueprintAsNewProject(blueprint: AiBlueprintResult, toastMsg: String) {
        viewModelScope.launch {
            _isSaving.value = true
            val project = AppProject(
                userId = userId,
                nameEn = blueprint.nameEn,
                nameAr = blueprint.nameAr,
                packageName = blueprint.packageName,
                description = blueprint.description,
                templateKey = "AI",
                paletteKey = blueprint.paletteKey,
                darkPreview = blueprint.darkPreview,
                rtlPreview = languageFlow.value.isArabic,
                screens = blueprint.screens
            )
            repository.createProject(project)
                .onSuccess { id ->
                    openProject(project.copy(id = id))
                    _aiState.value = AiUiState.Idle
                    _toastEvent.tryEmit(toastMsg)
                }
                .onFailure { e ->
                    _toastEvent.tryEmit(e.localizedMessage ?: "Failed to save AI project")
                }
            _isSaving.value = false
        }
    }

    fun mergeBlueprintIntoActiveProject(blueprint: AiBlueprintResult, toastMsg: String) {
        val current = _draftProject.value ?: return
        val remainingSlots = (12 - current.screens.size).coerceAtLeast(0)
        if (remainingSlots <= 0) {
            _toastEvent.tryEmit("Maximum 12 screens per project")
            return
        }
        val toAdd = blueprint.screens.take(remainingSlots)
        pushMutation({ p ->
            p.copy(
                paletteKey = blueprint.paletteKey,
                screens = p.screens + toAdd
            )
        })
        _activeScreenIndex.value = current.screens.size
        _activeTab.value = StudioTab.BUILDER
        _aiState.value = AiUiState.Idle
        _toastEvent.tryEmit(toastMsg)
    }

    fun resetAiState() {
        _aiState.value = AiUiState.Idle
    }

    fun showToast(message: String) {
        _toastEvent.tryEmit(message)
    }
}
