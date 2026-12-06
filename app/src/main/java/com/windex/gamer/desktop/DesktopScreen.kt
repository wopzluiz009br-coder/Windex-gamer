package com.windex.gamer.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.windex.gamer.library.AppInfo
import com.windex.gamer.missions.MissionStatus
import com.windex.gamer.settings.SettingsState
import com.windex.gamer.ui.Wallpapers
import com.windex.gamer.windows.Area
import com.windex.gamer.windows.FloatingWindow
import com.windex.gamer.windows.InternalKind
import com.windex.gamer.windows.WindowManager

/**
 * Área de trabalho: papel de parede, tela inicial (HomeHub), janelas flutuantes,
 * menu iniciar e barra de tarefas. Respeita as áreas do sistema (barra de status e navegação).
 */
@Composable
fun DesktopScreen(
    windowManager: WindowManager,
    settings: SettingsState,
    apps: List<AppInfo>,
    missions: List<MissionStatus>,
    startOpen: Boolean,
    onStartOpenChange: (Boolean) -> Unit,
    startupInternal: InternalKind?,
    onLaunchApp: (AppInfo) -> Unit,
    onToggleFavorite: (String) -> Unit,
    renderContent: @Composable (InternalKind) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Wallpapers.brush(settings.wallpaper))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val area = Area(width = maxWidth, height = (maxHeight - TaskbarHeight).coerceAtLeast(120.dp))
            val activeId = windowManager.topVisible()?.id

            val openInternal: (InternalKind) -> Unit = { kind ->
                windowManager.open(kind, area)
            }

            // Abre a tela inicial configurada (não duplica se já estiver aberta).
            LaunchedEffect(startupInternal, area) {
                startupInternal?.let { openInternal(it) }
            }

            HomeHub(
                apps = apps,
                favorites = settings.favorites,
                recents = settings.recents,
                missions = missions,
                onOpenInternal = openInternal,
                onLaunchApp = onLaunchApp,
                onToggleFavorite = onToggleFavorite,
                modifier = Modifier.fillMaxSize()
            )

            windowManager.windows.forEach { state ->
                key(state.id) {
                    if (!state.minimized) {
                        FloatingWindow(
                            state = state,
                            area = area,
                            isActive = state.id == activeId,
                            onFocus = { windowManager.focus(state.id) },
                            onMinimize = { windowManager.minimize(state.id) },
                            onToggleMaximize = { windowManager.toggleMaximize(state.id, area) },
                            onClose = { windowManager.close(state.id) },
                            onSnap = { target -> windowManager.snap(state.id, target, area) },
                            onMove = { dx, dy -> windowManager.move(state.id, dx, dy, area) },
                            onResize = { dw, dh -> windowManager.resize(state.id, dw, dh, area) }
                        ) {
                            renderContent(state.kind)
                        }
                    }
                }
            }

            if (startOpen) {
                StartMenu(
                    apps = apps,
                    favorites = settings.favorites,
                    recents = settings.recents,
                    onOpenInternal = { kind ->
                        openInternal(kind)
                        onStartOpenChange(false)
                    },
                    onLaunchApp = { app ->
                        onLaunchApp(app)
                        onStartOpenChange(false)
                    },
                    onDismiss = { onStartOpenChange(false) }
                )
            }

            Taskbar(
                windows = windowManager.windows.toList(),
                activeId = activeId,
                startOpen = startOpen,
                showSeconds = settings.showSeconds,
                onStartToggle = { onStartOpenChange(!startOpen) },
                onWindowClick = { windowManager.taskbarClick(it.id) },
                onTileSideBySide = { windowManager.tile(2, area) },
                onTileMosaic = { windowManager.tile(4, area) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
