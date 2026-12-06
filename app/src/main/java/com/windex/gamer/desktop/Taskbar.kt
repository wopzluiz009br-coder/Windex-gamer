package com.windex.gamer.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.windows.WindowState

val TaskbarHeight = 56.dp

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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(TaskbarHeight)
            .background(GamerColors.SurfaceStrong)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TaskbarButton(label = "Iniciar", selected = startOpen, onClick = onStartToggle)

        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(windows, key = { it.id }) { window ->
                TaskbarButton(
                    label = window.title,
                    selected = window.id == activeId && !window.minimized,
                    dimmed = window.minimized,
                    onClick = { onWindowClick(window) }
                )
            }
        }

        TaskbarButton(label = "Dividir", selected = false, onClick = onTileSideBySide)
        TaskbarButton(label = "Mosaico", selected = false, onClick = onTileMosaic)
        SystemStatusBar(showSeconds = showSeconds)
    }
}

@Composable
private fun TaskbarButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    dimmed: Boolean = false
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) GamerColors.NeonBlue.copy(alpha = 0.18f) else Color.Transparent)
            .border(1.dp, if (selected) GamerColors.NeonBlue else GamerColors.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (dimmed) GamerColors.TextSecondary else GamerColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
