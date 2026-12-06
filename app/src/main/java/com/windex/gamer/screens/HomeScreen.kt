package com.windex.gamer.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.windex.gamer.controllers.ControllerAction
import com.windex.gamer.controllers.ControllerManager
import com.windex.gamer.desktop.DesktopScreen
import com.windex.gamer.library.AppInfo
import com.windex.gamer.library.GameRepository
import com.windex.gamer.library.LibraryScreen
import com.windex.gamer.missions.Missions
import com.windex.gamer.missions.toMissionStats
import com.windex.gamer.settings.SettingsRepository
import com.windex.gamer.settings.SettingsScreen
import com.windex.gamer.settings.SettingsState
import com.windex.gamer.streaming.StreamingScreen
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.windows.InternalKind
import com.windex.gamer.windows.WindowManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Raiz da interface: conecta a área de trabalho, a biblioteca, o streaming,
 * as configurações, os controles e o DataStore.
 */
@Composable
fun HomeScreen(
    settingsRepository: SettingsRepository,
    settings: SettingsState,
    controllers: ControllerManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gameRepository = remember { GameRepository(context.applicationContext) }
    val windowManager = remember { WindowManager() }
    val controllerList by controllers.controllers.collectAsState()

    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var startOpen by rememberSaveable { mutableStateOf(false) }
    var startupInternal by remember { mutableStateOf<InternalKind?>(null) }
    val missionStatuses = remember(settings) { Missions.evaluate(settings.toMissionStats()) }

    val refreshApps: () -> Unit = {
        scope.launch {
            loading = true
            apps = gameRepository.loadApps()
            loading = false
        }
    }

    val launchApp: (AppInfo) -> Unit = { app ->
        if (gameRepository.launch(app.packageName)) {
            scope.launch {
                settingsRepository.addRecent(app.packageName)
                settingsRepository.incrementLaunches()
            }
        } else {
            Toast.makeText(context, "Não foi possível abrir ${app.label}", Toast.LENGTH_SHORT).show()
        }
    }

    val openHomeSettings: () -> Unit = {
        try {
            context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Configurações de launcher indisponíveis", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        refreshApps()
        val initial = settingsRepository.settings.first()
        if (initial.openLibraryOnStart) startupInternal = InternalKind.LIBRARY
    }

    LaunchedEffect(controllerList.isNotEmpty()) {
        if (controllerList.isNotEmpty()) settingsRepository.markControllerSeen()
    }

    // Botões de controle e teclas de atalho chegam aqui.
    LaunchedEffect(controllers) {
        controllers.actions.collect { action ->
            when (action) {
                ControllerAction.BACK -> {
                    if (startOpen) {
                        startOpen = false
                    } else {
                        windowManager.minimizeTop()
                    }
                }
                ControllerAction.MENU -> {
                    startOpen = !startOpen
                }
                ControllerAction.SWITCH -> windowManager.cycleFocus()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GamerColors.Background)
    ) {
        DesktopScreen(
            windowManager = windowManager,
            settings = settings,
            apps = apps,
            missions = missionStatuses,
            startOpen = startOpen,
            onStartOpenChange = { startOpen = it },
            startupInternal = startupInternal,
            onLaunchApp = launchApp,
            onToggleFavorite = { pkg -> scope.launch { settingsRepository.toggleFavorite(pkg) } },
            renderContent = { kind ->
                LaunchedEffect(kind) {
                    when (kind) {
                        InternalKind.STREAMING -> settingsRepository.markStreamingOpened()
                        InternalKind.SETTINGS -> settingsRepository.markSettingsOpened()
                        else -> Unit
                    }
                }
                when (kind) {
                    InternalKind.LIBRARY -> LibraryScreen(
                        apps = apps,
                        loading = loading,
                        favorites = settings.favorites,
                        recents = settings.recents,
                        onRefresh = refreshApps,
                        onToggleFavorite = { pkg -> scope.launch { settingsRepository.toggleFavorite(pkg) } },
                        onLaunch = launchApp
                    )
                    InternalKind.STREAMING -> StreamingScreen(
                        isInstalled = gameRepository::isInstalled,
                        onLaunch = gameRepository::launch
                    )
                    InternalKind.SETTINGS -> SettingsScreen(
                        settings = settings,
                        controllers = controllerList,
                        onWallpaper = { index -> scope.launch { settingsRepository.setWallpaper(index) } },
                        onAnimations = { on -> scope.launch { settingsRepository.setAnimations(on) } },
                        onShowSeconds = { on -> scope.launch { settingsRepository.setShowSeconds(on) } },
                        onOpenLibraryOnStart = { on -> scope.launch { settingsRepository.setOpenLibraryOnStart(on) } },
                        onOpenHomeSettings = openHomeSettings
                    )
                }
            }
        )
    }
}
