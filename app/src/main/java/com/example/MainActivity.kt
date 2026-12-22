package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.PreferencesRepository
import com.example.data.StudioRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.configureAppCheck
import com.example.firebase.signOut
import com.example.i18n.AppLang
import com.example.i18n.LocalAppLang
import com.example.i18n.LocalAppStrings
import com.example.i18n.strings
import com.example.ui.screens.AiArchitectScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BuilderStudioScreen
import com.example.ui.screens.CodeExportScreen
import com.example.ui.screens.ProjectsDashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.DroidCraftTheme
import com.example.viewmodel.StudioTab
import com.example.viewmodel.StudioViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            DroidCraftRoot()
        }
    }
}

private data class NavItemSpec(
    val tab: StudioTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun DroidCraftRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember(context) { PreferencesRepository(context.applicationContext) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val lang by preferences.languageFlow.collectAsStateWithLifecycle(initialValue = AppLang.AR)
    val darkTheme by preferences.darkThemeFlow.collectAsStateWithLifecycle(initialValue = true)
    val appStrings = lang.strings()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    CompositionLocalProvider(
        LocalAppLang provides lang,
        LocalAppStrings provides appStrings
    ) {
        DroidCraftTheme(darkTheme = darkTheme, isArabic = lang.isArabic) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                val user = currentUser
                if (user == null) {
                    AuthScreen(
                        onToggleLanguage = {
                            val next = if (lang == AppLang.AR) AppLang.EN else AppLang.AR
                            scope.launch { preferences.setLanguage(next) }
                        },
                        onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                    )
                } else {
                    val uid = user.uid
                    key(uid) {
                        val repo = remember(context) { StudioRepository(context.applicationContext) }
                        val studioViewModel: StudioViewModel = viewModel(
                            key = uid,
                            factory = viewModelFactory {
                                initializer {
                                    StudioViewModel(
                                        userId = uid,
                                        displayName = user.displayName.orEmpty(),
                                        repository = repo,
                                        preferences = preferences
                                    )
                                }
                            }
                        )
                        DroidCraftStudioShell(
                            viewModel = studioViewModel,
                            userName = user.displayName.orEmpty(),
                            userEmail = user.email.orEmpty(),
                            userPhotoUrl = user.photoUrl?.toString(),
                            onSignOut = {
                                signOut(credentialManager, scope) {
                                    currentUser = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DroidCraftStudioShell(
    viewModel: StudioViewModel,
    userName: String,
    userEmail: String,
    userPhotoUrl: String?,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLang.current

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val showTemplates by viewModel.showTemplates.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val draftProject by viewModel.draftProject.collectAsStateWithLifecycle()
    val activeProjectId by viewModel.activeProjectId.collectAsStateWithLifecycle()
    val activeScreenIndex by viewModel.activeScreenIndex.collectAsStateWithLifecycle()
    val selectedComponentId by viewModel.selectedComponentId.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val aiHistory by viewModel.aiHistory.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkThemeFlow.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.toastEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (activeTab != StudioTab.HOME && !showTemplates) {
        BackHandler { viewModel.selectTab(StudioTab.HOME) }
    }

    val navItems = remember(strings) {
        listOf(
            NavItemSpec(StudioTab.HOME, strings.navHome, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
            NavItemSpec(StudioTab.BUILDER, strings.navBuilder, Icons.Rounded.DesignServices, Icons.Outlined.DesignServices),
            NavItemSpec(StudioTab.AI, strings.navAi, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
            NavItemSpec(StudioTab.CODE, strings.navCode, Icons.Rounded.Code, Icons.Outlined.Code),
            NavItemSpec(StudioTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isExpanded && !showTemplates) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        item.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded && !showTemplates) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                    ) {
                        Spacer(Modifier.height(16.dp))
                        navItems.forEach { item ->
                            val selected = activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (showTemplates) {
                        TemplatesScreen(
                            onBack = { viewModel.closeTemplates() },
                            onUseTemplate = { tpl ->
                                viewModel.createFromTemplate(tpl, strings.templateAppliedToast)
                            }
                        )
                    } else {
                        Crossfade(targetState = activeTab, label = "studioTabs") { tab ->
                            when (tab) {
                                StudioTab.HOME -> ProjectsDashboardScreen(
                                    projectsState = projectsState,
                                    activeProjectId = activeProjectId,
                                    onToggleLanguage = { viewModel.toggleLanguage(lang) },
                                    onOpenProject = { viewModel.openProject(it) },
                                    onCreateProject = { ar, en, pkg, desc, paletteKey, dark ->
                                        viewModel.createNewProject(
                                            nameAr = ar,
                                            nameEn = en,
                                            packageName = pkg,
                                            description = desc,
                                            paletteKey = paletteKey,
                                            darkPreview = dark,
                                            rtlPreview = lang.isArabic,
                                            toastMsg = strings.projectCreatedToast
                                        )
                                    },
                                    onDuplicateProject = {
                                        viewModel.duplicateProject(it, strings.projectCreatedToast)
                                    },
                                    onDeleteProject = {
                                        viewModel.deleteProject(it, strings.projectDeletedToast)
                                    },
                                    onOpenTemplates = { viewModel.openTemplates() },
                                    onUseTemplate = { tpl ->
                                        viewModel.createFromTemplate(tpl, strings.templateAppliedToast)
                                    },
                                    onOpenAi = { viewModel.selectTab(StudioTab.AI) }
                                )
                                StudioTab.BUILDER -> BuilderStudioScreen(
                                    project = draftProject,
                                    activeScreenIndex = activeScreenIndex,
                                    selectedComponentId = selectedComponentId,
                                    canUndo = canUndo,
                                    canRedo = canRedo,
                                    isSaving = isSaving,
                                    onSelectScreen = { viewModel.selectScreen(it) },
                                    onAddScreen = { ar, en, route -> viewModel.addScreen(ar, en, route) },
                                    onDeleteActiveScreen = { viewModel.deleteActiveScreen() },
                                    onToggleDarkPreview = { viewModel.toggleDarkPreview() },
                                    onToggleRtlPreview = { viewModel.toggleRtlPreview() },
                                    onUndo = { viewModel.undo() },
                                    onRedo = { viewModel.redo() },
                                    onSelectComponent = { viewModel.selectComponent(it) },
                                    onAddComponent = { viewModel.addComponent(it) },
                                    onUpdateComponent = { viewModel.updateComponent(it) },
                                    onMoveComponent = { id, delta -> viewModel.moveComponent(id, delta) },
                                    onDuplicateComponent = { viewModel.duplicateComponent(it) },
                                    onDeleteComponent = { viewModel.deleteComponent(it) },
                                    onGoHome = { viewModel.selectTab(StudioTab.HOME) }
                                )
                                StudioTab.AI -> AiArchitectScreen(
                                    aiState = aiState,
                                    activeProject = draftProject,
                                    history = aiHistory,
                                    onGenerateBlueprint = { viewModel.generateAiBlueprint(it, lang) },
                                    onReviewActiveProject = { viewModel.reviewActiveProjectCode(lang) },
                                    onApplyAsNewProject = { bp ->
                                        viewModel.applyBlueprintAsNewProject(bp, strings.aiAppliedToast)
                                    },
                                    onMergeIntoActive = { bp ->
                                        viewModel.mergeBlueprintIntoActiveProject(bp, strings.aiAppliedToast)
                                    },
                                    onResetAi = { viewModel.resetAiState() }
                                )
                                StudioTab.CODE -> CodeExportScreen(
                                    project = draftProject,
                                    onCopiedToast = { msg -> viewModel.showToast(msg) },
                                    onGoHome = { viewModel.selectTab(StudioTab.HOME) }
                                )
                                StudioTab.SETTINGS -> SettingsScreen(
                                    userName = userName,
                                    userEmail = userEmail,
                                    userPhotoUrl = userPhotoUrl,
                                    darkTheme = darkTheme,
                                    activeProject = draftProject,
                                    onSetLanguage = { viewModel.setLanguage(it) },
                                    onSetDarkTheme = { viewModel.setDarkTheme(it) },
                                    onSaveProjectConfig = { ar, en, pkg, minSdk, targetSdk, verName, verCode, palette ->
                                        viewModel.updateProjectMetadata(
                                            nameAr = ar,
                                            nameEn = en,
                                            packageName = pkg,
                                            minSdk = minSdk,
                                            targetSdk = targetSdk,
                                            versionName = verName,
                                            versionCode = verCode,
                                            paletteKey = palette,
                                            toastMsg = strings.projectSavedToast
                                        )
                                    },
                                    onSignOut = onSignOut
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
