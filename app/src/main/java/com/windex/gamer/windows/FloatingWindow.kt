package com.windex.gamer.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.windex.gamer.ui.GamerColors

/**
 * Janela flutuante: arrastar pela barra de título, duplo toque para maximizar,
 * alça no canto inferior direito para redimensionar e botões de encaixe/controle.
 */
@Composable
fun FloatingWindow(
    state: WindowState,
    area: Area,
    isActive: Boolean,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onSnap: (SnapTarget) -> Unit,
    onMove: (Dp, Dp) -> Unit,
    onResize: (Dp, Dp) -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val bounds = state.bounds
    val shape = MaterialTheme.shapes.large
    val borderColor = if (isActive) GamerColors.NeonBlue else GamerColors.Border

    Box(
        modifier = Modifier
            .offset(x = bounds.x, y = bounds.y)
            .size(width = bounds.width, height = bounds.height)
            .zIndex(state.zOrder.toFloat())
            .shadow(if (isActive) 18.dp else 6.dp, shape)
            .clip(shape)
            .background(GamerColors.SurfaceStrong)
            .border(1.dp, borderColor, shape)
            .pointerInput(state.id) {
                detectTapGestures(onTap = { onFocus() })
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(GamerColors.Surface)
                    .padding(horizontal = 8.dp)
                    .pointerInput(state.id, area) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, drag ->
                                change.consume()
                                val dx = with(density) { drag.x.toDp() }
                                val dy = with(density) { drag.y.toDp() }
                                onMove(dx, dy)
                            }
                        )
                    }
                    .pointerInput(state.id) {
                        detectTapGestures(onDoubleTap = { onToggleMaximize() })
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.title,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                    color = GamerColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                WindowButton(Icons.Filled.KeyboardArrowLeft, "Encaixar à esquerda") { onSnap(SnapTarget.LEFT) }
                WindowButton(Icons.Filled.KeyboardArrowRight, "Encaixar à direita") { onSnap(SnapTarget.RIGHT) }
                if (state.maximized) {
                    WindowButton(Icons.Filled.Refresh, "Restaurar") { onToggleMaximize() }
                } else {
                    WindowButton(Icons.Filled.KeyboardArrowUp, "Maximizar") { onToggleMaximize() }
                }
                WindowButton(Icons.Filled.KeyboardArrowDown, "Minimizar") { onMinimize() }
                WindowButton(Icons.Filled.Close, "Fechar", tint = GamerColors.Danger) { onClose() }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                content()
            }
        }

        if (state.restoreBounds == null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .pointerInput(state.id, area) {
                        detectDragGestures(
                            onDrag = { change, drag ->
                                change.consume()
                                val dw = with(density) { drag.x.toDp() }
                                val dh = with(density) { drag.y.toDp() }
                                onResize(dw, dh)
                            }
                        )
                    }
            )
        }
    }
}

@Composable
private fun WindowButton(
    icon: ImageVector,
    description: String,
    tint: Color = GamerColors.TextPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}
