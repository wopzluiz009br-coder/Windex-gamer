package com.windex.gamer.desktop

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.components.AppIcon
import com.windex.gamer.components.NeonButton
import com.windex.gamer.library.AppInfo
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.windows.InternalKind

/**
 * Tela inicial do desktop: barra de navegação, destaque com o último app aberto
 * e fileira de cartões com favoritos (ou recentes, se não houver favoritos).
 */
@Composable
fun HomeHub(
    apps: List<AppInfo>,
    favorites: Set<String>,
    recents: List<String>,
    onOpenInternal: (InternalKind) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val recentApps = remember(apps, recents) {
        recents.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }
    }
    val favoriteApps = remember(apps, favorites) {
        apps.filter { it.packageName in favorites }
    }
    val featured = recentApps.firstOrNull() ?: favoriteApps.firstOrNull()
    val rowApps = if (favoriteApps.isNotEmpty()) favoriteApps else recentApps
    val rowTitle = if (favoriteApps.isNotEmpty()) "Favoritos" else "Recentes"

    Column(
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = TaskbarHeight + 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        HubTopBar(onOpenInternal = onOpenInternal)

        FeaturedCard(
            app = featured,
            onLaunch = onLaunchApp,
            onOpenLibrary = { onOpenInternal(InternalKind.LIBRARY) }
        )

        Text(
            text = rowTitle,
            color = GamerColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        if (rowApps.isEmpty()) {
            Text(
                text = "Toque longo em um app na Biblioteca para favoritá-lo.",
                color = GamerColors.TextSecondary,
                fontSize = 12.sp
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(rowApps, key = { it.packageName }) { app ->
                    AppTile(
                        app = app,
                        isFavorite = app.packageName in favorites,
                        onLaunch = { onLaunchApp(app) },
                        onToggleFavorite = { onToggleFavorite(app.packageName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HubTopBar(onOpenInternal: (InternalKind) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "WinDeX",
            color = GamerColors.NeonBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )
        Spacer(Modifier.width(6.dp))
        HubNavButton(label = "Biblioteca", icon = Icons.Filled.Menu) {
            onOpenInternal(InternalKind.LIBRARY)
        }
        HubNavButton(label = "Streaming", icon = Icons.Filled.PlayArrow) {
            onOpenInternal(InternalKind.STREAMING)
        }
        HubNavButton(label = "Ajustes", icon = Icons.Filled.Settings) {
            onOpenInternal(InternalKind.SETTINGS)
        }
    }
}

@Composable
private fun HubNavButton(label: String, icon: ImageVector, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(GamerColors.Surface)
            .border(1.dp, GamerColors.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = GamerColors.NeonBlue,
            modifier = Modifier.size(18.dp)
        )
        Text(text = label, color = GamerColors.TextPrimary, fontSize = 13.sp)
    }
}

@Composable
private fun FeaturedCard(app: AppInfo?, onLaunch: (AppInfo) -> Unit, onOpenLibrary: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(shape)
            .background(tileBrush(app?.packageName ?: "windex"))
            .border(1.dp, GamerColors.Border, shape)
            .padding(18.dp)
    ) {
        if (app != null) {
            AppIcon(
                packageName = app.packageName,
                size = 88.dp,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
        Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = app?.label ?: "Nenhum app recente",
                color = GamerColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = app?.category?.label ?: "Abra um app para vê-lo aqui",
                color = GamerColors.TextSecondary,
                fontSize = 12.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonButton(
                    text = "Abrir",
                    onClick = { app?.let { onLaunch(it) } },
                    enabled = app != null
                )
                NeonButton(text = "Biblioteca", onClick = onOpenLibrary)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppTile(
    app: AppInfo,
    isFavorite: Boolean,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .width(150.dp)
            .height(200.dp)
            .clip(shape)
            .background(tileBrush(app.packageName))
            .border(
                if (focused) 2.dp else 1.dp,
                if (focused) GamerColors.NeonBlue else GamerColors.Border,
                shape
            )
            .onFocusChanged { focused = it.isFocused }
            .combinedClickable(onClick = onLaunch, onLongClick = onToggleFavorite)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIcon(packageName = app.packageName, size = 84.dp)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = app.label,
                color = GamerColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isFavorite) "★ Favorito" else app.category.label,
                color = GamerColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

/** Gradiente estável por app, derivado do nome do pacote (sem usar arte de terceiros). */
private fun tileBrush(packageName: String): Brush {
    val hue = ((packageName.hashCode() and 0x7fffffff) % 360).toFloat()
    val top = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 0.6f, 0.42f)))
    return Brush.verticalGradient(listOf(top, GamerColors.BackgroundDeep))
}
