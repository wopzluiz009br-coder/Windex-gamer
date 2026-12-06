package com.windex.gamer.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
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
import com.windex.gamer.library.AppInfo
import com.windex.gamer.library.matching
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.windows.InternalKind

private val MenuRed = Color(0xFFE10600)
private val MenuPanel = Color(0xF2121011)
private val MenuBorder = Color(0x33FFFFFF)

/**
 * Menu iniciar no estilo Windows 11: painel centralizado acima da barra de tarefas,
 * pesquisa, grade de fixados, recomendados (recentes) e rodapé com usuário e ajustes.
 */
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
    val matches = remember(apps, query) { apps.matching(query) }
    val pinned = remember(apps, favorites) {
        (apps.filter { it.packageName in favorites } + apps.filter { it.packageName !in favorites })
            .take(18)
    }
    val recentApps = remember(apps, recents) {
        recents.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }.take(5)
    }
    val gridItems = if (query.isBlank()) pinned else matches.take(18)
    val panelShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.2f))
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = TaskbarHeight + 12.dp)
                .fillMaxWidth(0.92f)
                .widthIn(max = 600.dp)
                .clip(panelShape)
                .background(MenuPanel)
                .border(1.dp, MenuBorder, panelShape)
                // Consome toques dentro do painel para não fechar o menu ao tocar nele.
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = GamerColors.TextSecondary
                    )
                },
                placeholder = { Text("Pesquisar apps e jogos") },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (query.isBlank()) "Fixados" else "Resultados",
                    color = GamerColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Todos os apps →",
                    color = GamerColors.TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onOpenInternal(InternalKind.LIBRARY) }
                )
            }

            if (gridItems.isEmpty()) {
                Text(
                    text = if (apps.isEmpty()) "Nenhum app carregado. Abra a Biblioteca e toque em Atualizar." else "Nada encontrado.",
                    color = GamerColors.TextSecondary,
                    fontSize = 12.sp
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    gridItems.chunked(6).forEach { rowApps ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            rowApps.forEach { app ->
                                PinnedTile(
                                    app = app,
                                    onClick = { onLaunchApp(app) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(6 - rowApps.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            if (query.isBlank() && recentApps.isNotEmpty()) {
                Text(
                    text = "Recomendados",
                    color = GamerColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    recentApps.forEach { app ->
                        RecommendedRow(app = app, onClick = { onLaunchApp(app) })
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x14FFFFFF))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MenuRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "W", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
                Text(
                    text = "Usuário WinDeX",
                    color = GamerColors.TextPrimary,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Ajustes",
                    tint = GamerColors.TextSecondary,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { onOpenInternal(InternalKind.SETTINGS) }
                )
            }
        }
    }
}

@Composable
private fun PinnedTile(app: AppInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppIcon(packageName = app.packageName, size = 40.dp)
        Text(
            text = app.label,
            color = GamerColors.TextPrimary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecommendedRow(app: AppInfo, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppIcon(packageName = app.packageName, size = 32.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                color = GamerColors.TextPrimary,
                fontSize = 13.sp,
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
