package com.windex.gamer.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.components.AppIcon
import com.windex.gamer.library.AppInfo
import com.windex.gamer.settings.SettingsState
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.ui.Wallpapers
import com.windex.gamer.windows.Area
import com.windex.gamer.windows.FloatingWindow
import com.windex.gamer.windows.InternalKind
import com.windex.gamer.windows.WindowManager

/**
 * Área de trabalho: papel de parede, atalhos, janelas flutuantes, menu iniciar e barra de tarefas.
 */
@Composable
fun DesktopScreen(
    windowManager: WindowManager,
    settings: SettingsState,
    apps: List<AppInfo>,
    startOpen: Boolean,
    onStartOpenChange: (Boolean) -> Unit,
    startupInternal: InternalKind?,
    onLaunchApp: (AppInfo) -> Unit,
    renderContent: @Composable (InternalKind) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val area = Area(width = maxWidth, height = (maxHeight - TaskbarHeight).coerceAtLeast(120.dp))
        val activeId = windowManager.topVisible()?.id
        val favoriteApps = remember(apps, settings.favorites) {
            apps.filter { it.packageName in settings.favorites }.take(12)
        }

        val openInternal: (InternalKind) -> Unit = { kind ->
            windowManager.open(kind, area)
        }

        // Abre a tela inicial configurada (não duplica se já estiver aberta).
        LaunchedEffect(startupInternal, area) {
            startupInternal?.let { openInternal(it) }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Wallpapers.brush(settings.wallpaper))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DesktopShortcut(label = "Biblioteca", icon = Icons.Filled.Menu) {
                    openInternal(InternalKind.LIBRARY)
                }
                DesktopShortcut(label = "Streaming", icon = Icons.Filled.PlayArrow) {
                    openInternal(InternalKind.STREAMING)
                }
                DesktopShortcut(label = "Ajustes", icon = Icons.Filled.Settings) {
                    openInternal(InternalKind.SETTINGS)
                }
                favoriteApps.forEach { app ->
                    DesktopShortcut(label = app.label, onClick = { onLaunchApp(app) }) {
                        AppIcon(packageName = app.packageName, size = 40.dp)
                    }
                }
            }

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

@Composable
private fun DesktopShortcut(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    DesktopShortcut(label = label, onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = GamerColors.NeonBlue,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
private fun DesktopShortcut(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .width(88.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        icon()
        Text(
            text = label,
            color = GamerColors.TextPrimary,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
