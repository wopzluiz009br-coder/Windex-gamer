package com.windex.gamer.desktop

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import com.windex.gamer.missions.MissionStatus
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.windows.InternalKind

private val HubRed = Color(0xFFE10600)
private val HubRedDeep = Color(0xFF3A0605)
private val HubPanel = Color(0xFF120708)
private val HubPanelBorder = Color(0xFF3A1210)
private val HubRail = Color(0xFF0B0304)

/**
 * Tela inicial do desktop no estilo console: barra lateral de navegação,
 * busca, destaque com o último app aberto e fileiras de cartões.
 */
@Composable
fun HomeHub(
    apps: List<AppInfo>,
    favorites: Set<String>,
    recents: List<String>,
    missions: List<MissionStatus>,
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
    val mainRow = if (favoriteApps.isNotEmpty()) favoriteApps else recentApps
    val mainTitle = if (favoriteApps.isNotEmpty()) "Seus jogos" else "Recentes"

    Row(
        modifier = modifier
            .background(GamerColors.BackgroundDeep)
            .padding(bottom = TaskbarHeight)
    ) {
        SideRail(onOpenInternal = onOpenInternal)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SearchBar(onClick = { onOpenInternal(InternalKind.LIBRARY) })

            HeroCard(
                app = featured,
                onLaunch = onLaunchApp,
                onOpenLibrary = { onOpenInternal(InternalKind.LIBRARY) }
            )

            SectionHeader(
                title = mainTitle,
                actionLabel = "Ver todos",
                onAction = { onOpenInternal(InternalKind.LIBRARY) }
            )

            if (mainRow.isEmpty()) {
                Text(
                    text = "Abra a biblioteca e toque longo em um app para favoritá-lo.",
                    color = GamerColors.TextSecondary,
                    fontSize = 12.sp
                )
            } else {
                AppRowOf(
                    apps = mainRow,
                    favorites = favorites,
                    onLaunchApp = onLaunchApp,
                    onToggleFavorite = onToggleFavorite
                )
            }

            if (favoriteApps.isNotEmpty() && recentApps.isNotEmpty()) {
                SectionHeader(title = "Recentes")
                AppRowOf(
                    apps = recentApps,
                    favorites = favorites,
                    onLaunchApp = onLaunchApp,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(280.dp)
                .padding(top = 16.dp, bottom = 16.dp, end = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MissionsPanel(statuses = missions)
            RecentPanel(apps = recentApps, onLaunchApp = onLaunchApp)
        }
    }
}

@Composable
private fun AppRowOf(
    apps: List<AppInfo>,
    favorites: Set<String>,
    onLaunchApp: (AppInfo) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        items(apps, key = { it.packageName }) { app ->
            AppTile(
                app = app,
                isFavorite = app.packageName in favorites,
                onLaunch = { onLaunchApp(app) },
                onToggleFavorite = { onToggleFavorite(app.packageName) }
            )
        }
    }
}

@Composable
private fun SideRail(onOpenInternal: (InternalKind) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(84.dp)
            .background(HubRail)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "WD",
            color = HubRed,
            fontWeight = FontWeight.Black,
            fontSize = 22.sp
        )
        Spacer(Modifier.height(12.dp))
        RailItem(label = "Início", icon = Icons.Filled.Home, selected = true, onClick = {})
        RailItem(label = "Biblioteca", icon = Icons.Filled.Menu, onClick = { onOpenInternal(InternalKind.LIBRARY) })
        RailItem(label = "Streaming", icon = Icons.Filled.PlayArrow, onClick = { onOpenInternal(InternalKind.STREAMING) })
        RailItem(label = "Ajustes", icon = Icons.Filled.Settings, onClick = { onOpenInternal(InternalKind.SETTINGS) })
    }
}

@Composable
private fun RailItem(
    label: String,
    icon: ImageVector,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .width(68.dp)
            .clip(shape)
            .background(if (selected) HubRedDeep else Color.Transparent)
            .border(1.dp, if (selected) HubRed else Color.Transparent, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.White else GamerColors.TextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = if (selected) Color.White else GamerColors.TextSecondary,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun RecentPanel(apps: List<AppInfo>, onLaunchApp: (AppInfo) -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HubPanel)
            .border(1.dp, HubPanelBorder, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Recentes",
            color = GamerColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        if (apps.isEmpty()) {
            Text(
                text = "Nenhum app aberto ainda.",
                color = GamerColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        apps.take(5).forEachIndexed { index, app ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onLaunchApp(app) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${index + 1}",
                    color = HubRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    modifier = Modifier.width(18.dp)
                )
                AppIcon(packageName = app.packageName, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        color = GamerColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.category.label,
                        color = GamerColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBar(onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HubPanel)
            .border(1.dp, HubPanelBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "Buscar",
            tint = GamerColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Text(text = "Buscar jogos...", color = GamerColors.TextSecondary, fontSize = 14.sp)
    }
}

@Composable
private fun HeroCard(app: AppInfo?, onLaunch: (AppInfo) -> Unit, onOpenLibrary: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF4A0806), Color(0xFF1A0303), Color(0xFF080203))
                )
            )
            .border(1.dp, HubPanelBorder, shape)
            .padding(22.dp)
    ) {
        if (app != null) {
            AppIcon(
                packageName = app.packageName,
                size = 120.dp,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.6f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (app != null) "ÚLTIMO JOGO ABERTO" else "BEM-VINDO AO WINDEX",
                color = HubRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = app?.label ?: "Sua biblioteca gamer",
                color = GamerColors.TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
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

@Composable
private fun SectionHeader(title: String, actionLabel: String? = null, onAction: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = GamerColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        if (actionLabel != null) {
            Text(
                text = "$actionLabel →",
                color = HubRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onAction)
            )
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
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(150.dp)
            .height(200.dp)
            .clip(shape)
            .background(tileBrush(app.packageName))
            .border(
                if (focused) 2.dp else 1.dp,
                if (focused) HubRed else HubPanelBorder,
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
    val top = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 0.55f, 0.36f)))
    return Brush.verticalGradient(listOf(top, HubRail))
}
