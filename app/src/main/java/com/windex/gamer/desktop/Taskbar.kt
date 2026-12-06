package com.windex.gamer.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.windows.InternalKind
import com.windex.gamer.windows.WindowState

val TaskbarHeight = 56.dp

private val TaskbarRed = Color(0xFFE10600)
private val TaskbarRedSoft = Color(0x33E10600)
private val TaskbarBorder = Color(0xFF3A1210)
private val TaskbarGlass = Brush.verticalGradient(listOf(Color(0xE61A0606), Color(0xF2070101)))

/**
 * Barra de tarefas no estilo Windows: flutuante e centralizada, com botão Iniciar,
 * ícones das janelas abertas (com indicador de ativa) e atalhos de organização.
 */
@Composable
fun Taskbar(
    windows: List<WindowState>,
    activeId: Long?,
    startOpen: Boolean,
    showSeconds: Boolean,
    onStartToggle: () -> Unit,
    onWindowClick: (WindowState) -> Unit,
    onTileSideBySide: () -> Unit,
    onTileMosaic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(TaskbarHeight)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(barShape)
                .background(TaskbarGlass)
                .border(1.dp, TaskbarBorder, barShape)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StartButton(selected = startOpen, onClick = onStartToggle)
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(TaskbarBorder)
                )
                windows.forEach { window ->
                    TaskIcon(
                        icon = kindIcon(window.kind),
                        label = window.title,
                        selected = window.id == activeId && !window.minimized,
                        dimmed = window.minimized,
                        open = true,
                        onClick = { onWindowClick(window) }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskTextButton(label = "Dividir", onClick = onTileSideBySide)
                TaskTextButton(label = "Mosaico", onClick = onTileMosaic)
                SystemStatusBar(showSeconds = showSeconds)
            }
        }
    }
}

private fun kindIcon(kind: InternalKind): ImageVector = when (kind) {
    InternalKind.LIBRARY -> Icons.Filled.Menu
    InternalKind.STREAMING -> Icons.Filled.PlayArrow
    InternalKind.SETTINGS -> Icons.Filled.Settings
}

@Composable
private fun StartButton(selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(shape)
            .background(if (selected) TaskbarRedSoft else Color.Transparent)
            .border(1.dp, if (selected) TaskbarRed else Color.Transparent, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                LogoTile()
                LogoTile()
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                LogoTile()
                LogoTile()
            }
        }
    }
}

@Composable
private fun LogoTile() {
    Box(
        modifier = Modifier
            .size(9.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(TaskbarRed)
    )
}

@Composable
private fun TaskIcon(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    dimmed: Boolean,
    open: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = Modifier
            .width(48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(shape)
                .background(if (selected) TaskbarRedSoft else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (dimmed) GamerColors.TextSecondary else GamerColors.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Box(
            modifier = Modifier
                .width(if (open) 16.dp else 0.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) TaskbarRed else GamerColors.TextSecondary)
        )
    }
}

@Composable
private fun TaskTextButton(label: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(Color.Transparent)
            .border(1.dp, TaskbarBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = GamerColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
