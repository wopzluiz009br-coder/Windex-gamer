package com.windex.gamer.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.library.AppInfo
import com.windex.gamer.library.IconCache
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.ui.LocalAnimationsEnabled

@Composable
fun AppIcon(packageName: String, size: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap = remember(packageName) { IconCache.get(context, packageName) }
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = modifier.size(size).clip(shape)
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(GamerColors.SurfaceStrong),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = packageName.take(1).uppercase(),
                color = GamerColors.NeonBlue,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Cartão de app: toque abre, toque longo alterna favorito. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppCard(
    app: AppInfo,
    isFavorite: Boolean,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val animate = LocalAnimationsEnabled.current
    val borderColor by animateColorAsState(
        targetValue = if (focused) GamerColors.NeonBlue else GamerColors.Border,
        animationSpec = if (animate) tween(durationMillis = 180) else snap(),
        label = "appCardBorder"
    )
    val shape = MaterialTheme.shapes.medium

    Column(
        modifier = modifier
            .width(108.dp)
            .clip(shape)
            .background(GamerColors.Surface)
            .border(1.dp, borderColor, shape)
            .onFocusChanged { focused = it.isFocused }
            .combinedClickable(onClick = onLaunch, onLongClick = onToggleFavorite)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppIcon(packageName = app.packageName, size = 56.dp)
        Text(
            text = app.label,
            color = GamerColors.TextPrimary,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (isFavorite) "★ Favorito" else app.category.label,
            color = if (isFavorite) GamerColors.NeonBlue else GamerColors.TextSecondary,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}
