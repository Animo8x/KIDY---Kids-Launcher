package com.example

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.i18n.LocalStrings
import com.example.ui.KidyViewModel
import com.example.ui.apps.KidyBrowserScreen
import com.example.ui.apps.KidyCalculatorScreen
import com.example.ui.apps.KidyCameraScreen
import com.example.ui.apps.KidyCustomizerScreen
import com.example.ui.apps.KidyDrawingScreen
import com.example.ui.apps.KidyGalleryScreen
import com.example.ui.apps.KidyGamesScreen
import com.example.ui.apps.KidyMusicScreen
import com.example.ui.components.KidyRightEdgePeekOverlay
import com.example.ui.games.KidyHouseScreen
import com.example.ui.home.KidyRoutes
import com.example.ui.home.LauncherHomeScreen
import com.example.ui.parent.ParentDashboardScreen
import com.example.ui.parent.PinGateDialog
import com.example.ui.parent.TimesUpScreen
import com.example.ui.theme.KidyTheme

class MainActivity : ComponentActivity() {

    private val viewModel: KidyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            val defaultHomeLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                viewModel.refreshLauncherStatusAndPrune()
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> viewModel.onAppForegroundChanged(true)
                        Lifecycle.Event.ON_PAUSE -> viewModel.onAppForegroundChanged(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            KidyTheme(
                language = uiState.settings.language,
                characterConfig = uiState.settings.characterConfig
            ) {
                KidyLauncherApp(
                    viewModel = viewModel,
                    onRequestSetDefaultLauncher = {
                        runCatching {
                            defaultHomeLauncher.launch(viewModel.buildRequestDefaultHomeIntent())
                        }.onFailure {
                            runCatching { startActivity(viewModel.buildOpenHomeSettingsIntent()) }
                        }
                    },
                    onOpenSystemHomeSettings = {
                        runCatching { startActivity(viewModel.buildOpenHomeSettingsIntent()) }
                    },
                    onExitToLauncher = { chosen ->
                        if (chosen != null) {
                            val launched = runCatching {
                                val intent = Intent(Intent.ACTION_MAIN).apply {
                                    addCategory(Intent.CATEGORY_HOME)
                                    component = ComponentName(chosen.packageName, chosen.activityName)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                startActivity(intent)
                                true
                            }.getOrDefault(false)
                            if (launched) {
                                finishAndRemoveTask()
                            } else {
                                runCatching { startActivity(viewModel.buildOpenHomeSettingsIntent()) }
                            }
                        } else {
                            runCatching { startActivity(viewModel.buildOpenHomeSettingsIntent()) }
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.refreshLauncherStatusAndPrune()
    }
}

@Composable
private fun KidyLauncherApp(
    viewModel: KidyViewModel,
    onRequestSetDefaultLauncher: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
    onExitToLauncher: (com.example.data.repository.LauncherChoiceInfo?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: KidyRoutes.HOME

    var showPinDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentRoute, strings.language) {
        val label = when (currentRoute) {
            KidyRoutes.HOME -> "KIDY Home"
            KidyRoutes.CAMERA -> strings.appCamera
            KidyRoutes.GALLERY -> strings.appGallery
            KidyRoutes.DRAWING -> strings.appDrawing
            KidyRoutes.GAMES -> strings.appGames
            KidyRoutes.BROWSER -> strings.appBrowser
            KidyRoutes.MUSIC -> strings.appMusic
            KidyRoutes.CALCULATOR -> strings.appCalculator
            KidyRoutes.CUSTOMIZE_KIDY -> strings.appCustomizeKidy
            KidyRoutes.KIDY_HOUSE -> strings.houseTitle
            KidyRoutes.PARENT -> strings.parentDashboardTitle
            else -> "KIDY"
        }
        viewModel.setActiveScreen(currentRoute, label)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.isTimeUp && currentRoute != KidyRoutes.PARENT) {
            TimesUpScreen(
                onParentUnlockClick = { showPinDialog = true }
            )
        } else {
            NavHost(
                navController = navController,
                startDestination = KidyRoutes.HOME,
                enterTransition = {
                    fadeIn(tween(260)) + scaleIn(initialScale = 0.92f, animationSpec = tween(260))
                },
                exitTransition = {
                    fadeOut(tween(220)) + scaleOut(targetScale = 1.04f, animationSpec = tween(220))
                },
                popEnterTransition = {
                    fadeIn(tween(260)) + scaleIn(initialScale = 0.95f, animationSpec = tween(260))
                },
                popExitTransition = {
                    fadeOut(tween(220)) + slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        tween(220)
                    )
                }
            ) {
                composable(KidyRoutes.HOME) {
                    LauncherHomeScreen(
                        uiState = uiState,
                        onOpenBuiltInApp = { route -> navController.navigate(route) },
                        onOpenExternalApp = { app -> viewModel.launchExternalApp(app) },
                        onOpenParentControls = { showPinDialog = true },
                        onSelectWallpaper = { wp -> viewModel.setWallpaper(wp) },
                        loadAppIcon = { pkg -> viewModel.repository.loadAppIcon(pkg) }
                    )
                }

                composable(KidyRoutes.CAMERA) {
                    KidyCameraScreen(
                        photosDir = viewModel.repository.getPhotosDir(),
                        latestPhoto = uiState.photos.firstOrNull(),
                        soundsEnabled = uiState.settings.playfulSoundsEnabled,
                        onPhotoSaved = { file -> viewModel.onPhotoCaptured(file) },
                        onOpenGallery = { navController.navigate(KidyRoutes.GALLERY) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.GALLERY) {
                    KidyGalleryScreen(
                        photos = uiState.photos,
                        drawings = uiState.drawings,
                        onDeleteFile = { file -> viewModel.deleteMediaFile(file) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.DRAWING) {
                    KidyDrawingScreen(
                        soundsEnabled = uiState.settings.playfulSoundsEnabled,
                        onSaveDrawing = { bitmap ->
                            val saved = viewModel.repository.saveDrawingBitmap(bitmap)
                            if (saved != null) {
                                viewModel.refreshGalleryMedia()
                                true
                            } else false
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.GAMES) {
                    KidyGamesScreen(
                        games = uiState.allowedGames,
                        loadAppIcon = { pkg -> viewModel.repository.loadAppIcon(pkg) },
                        onOpenKidyHouse = { navController.navigate(KidyRoutes.KIDY_HOUSE) },
                        onLaunchGame = { game -> viewModel.launchExternalApp(game) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.KIDY_HOUSE) {
                    KidyHouseScreen(
                        petState = uiState.petState,
                        soundsEnabled = uiState.settings.playfulSoundsEnabled,
                        onUpdatePetState = { transform -> viewModel.updatePetState(transform) },
                        onFlushPetState = { viewModel.flushPetState() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.BROWSER) {
                    KidyBrowserScreen(
                        allowedWebsites = uiState.allowedWebsites,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.MUSIC) {
                    KidyMusicScreen(
                        musicUris = uiState.settings.musicUris,
                        onAddMusicUris = { uris -> viewModel.addMusicUris(uris) },
                        onRemoveMusicUri = { uri -> viewModel.removeMusicUri(uri) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.CALCULATOR) {
                    KidyCalculatorScreen(
                        soundsEnabled = uiState.settings.playfulSoundsEnabled,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.CUSTOMIZE_KIDY) {
                    KidyCustomizerScreen(
                        characterConfig = uiState.settings.characterConfig,
                        soundsEnabled = uiState.settings.playfulSoundsEnabled,
                        onUpdateCharacter = { nextConfig -> viewModel.setCharacterConfig(nextConfig) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KidyRoutes.PARENT) {
                    ParentDashboardScreen(
                        uiState = uiState,
                        onLoadInstalledApps = { viewModel.loadInstalledApps() },
                        onRefreshLauncherStatus = { viewModel.refreshLauncherStatusAndPrune() },
                        onAllowExternalApp = { pkg, name, isGame ->
                            viewModel.allowExternalApp(pkg, name, isGame)
                        },
                        onRemoveExternalApp = { pkg -> viewModel.removeExternalApp(pkg) },
                        onSetChildName = { name -> viewModel.setChildName(name) },
                        onSetLanguage = { lang -> viewModel.setLanguage(lang) },
                        onSetWallpaper = { wp -> viewModel.setWallpaper(wp) },
                        onPickCustomWallpaperUri = { uri, cb ->
                            viewModel.setCustomWallpaperFromUri(uri, cb)
                        },
                        onSetGridColumns = { cols -> viewModel.setGridColumns(cols) },
                        onSetIconShape = { shape -> viewModel.setIconShape(shape) },
                        onSetAccentTheme = { theme -> viewModel.setAccentTheme(theme) },
                        onSetShowClockWidget = { show -> viewModel.setShowClockWidget(show) },
                        onSetShowKidyMascotBanner = { show -> viewModel.setShowKidyMascotBanner(show) },
                        onSetAllowChildWallpaperChange = { allow ->
                            viewModel.setAllowChildWallpaperChange(allow)
                        },
                        onSetPlayfulSoundsEnabled = { enabled ->
                            viewModel.setPlayfulSoundsEnabled(enabled)
                        },
                        onAddWebsite = { title, url, cb -> viewModel.addAllowedWebsite(title, url, cb) },
                        onRemoveWebsite = { id -> viewModel.removeAllowedWebsite(id) },
                        onSetDailyLimit = { enabled, mins -> viewModel.setDailyLimit(enabled, mins) },
                        onResetTodayUsage = { viewModel.resetTodayUsage() },
                        onVerifyPin = { pin -> viewModel.verifyPin(pin) },
                        onSavePin = { pin -> viewModel.savePin(pin) },
                        onRequestSetDefaultLauncher = onRequestSetDefaultLauncher,
                        onOpenSystemHomeSettings = onOpenSystemHomeSettings,
                        onExitToLauncher = onExitToLauncher,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        // Every 30 seconds, KIDY peeks from the right edge, waves his hand, and slides back out!
        KidyRightEdgePeekOverlay(
            soundsEnabled = uiState.settings.playfulSoundsEnabled,
            enabled = !uiState.isTimeUp && currentRoute != KidyRoutes.PARENT
        )
    }

    if (showPinDialog) {
        PinGateDialog(
            hasPinSet = uiState.settings.hasPinSet,
            onVerifyPin = { pin -> viewModel.verifyPin(pin) },
            onCreatePin = { pin -> viewModel.savePin(pin) },
            onSwitchLanguage = { lang -> viewModel.setLanguage(lang) },
            onDismiss = { showPinDialog = false },
            onSuccess = {
                showPinDialog = false
                if (currentRoute != KidyRoutes.PARENT) {
                    navController.navigate(KidyRoutes.PARENT)
                }
            }
        )
    }
}
