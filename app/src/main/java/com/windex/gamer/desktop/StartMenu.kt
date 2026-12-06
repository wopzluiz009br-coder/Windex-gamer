package com.windex.gamer.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.components.AppIcon
import com.windex.gamer.components.NeonButton
import com.windex.gamer.library.AppInfo
import com.windex.gamer.library.matching
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.windows.InternalKind

/** Menu iniciar com pesquisa, telas internas, recentes e lista completa de apps. */
@Composable
fun StartMenu(
    apps: List<AppInfo>,
    favorites: Set<String>,
    recents: List<String>,
    onOpenInternal: (InternalKind) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(apps, query) { apps.matching(query) }
    val recentApps = remember(apps, recents) {
        recents.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }.take(5)
    }
    val panelShape = MaterialTheme.shapes.large

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = TaskbarHeight + 8.dp)
                .fillMaxWidth(0.94f)
                .widthIn(max = 420.dp)
                .clip(panelShape)
                .background(GamerColors.SurfaceStrong)
                .border(1.dp, GamerColors.Border, panelShape)
                // Consome toques dentro do painel para não fechar o menu ao tocar nele.
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Pesquisar apps e jogos") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonButton(
                    text = "Biblioteca",
                    onClick = { onOpenInternal(InternalKind.LIBRARY) },
                    modifier = Modifier.weight(1f)
                )
                NeonButton(
                    text = "Streaming",
                    onClick = { onOpenInternal(InternalKind.STREAMING) },
                    modifier = Modifier.weight(1f)
                )
                NeonButton(
                    text = "Ajustes",
                    onClick = { onOpenInternal(InternalKind.SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (recentApps.isNotEmpty() && query.isBlank()) {
                Text("Recentes", color = GamerColors.TextSecondary, fontSize = 11.sp)
                recentApps.forEach { app ->
                    AppRow(app = app, isFavorite = app.packageName in favorites, onClick = { onLaunchApp(app) })
                }
            }

            if (results.isEmpty()) {
                Text(
                    text = if (apps.isEmpty()) "Nenhum app carregado. Abra a Biblioteca e toque em Atualizar." else "Nada encontrado.",
                    color = GamerColors.TextSecondary,
                    fontSize = 12.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(results, key = { it.packageName }) { app ->
                        AppRow(app = app, isFavorite = app.packageName in favorites, onClick = { onLaunchApp(app) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AppRow(app: AppInfo, isFavorite: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppIcon(packageName = app.packageName, size = 32.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                color = GamerColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isFavorite) "★ ${app.category.label}" else app.category.label,
                color = GamerColors.TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}
