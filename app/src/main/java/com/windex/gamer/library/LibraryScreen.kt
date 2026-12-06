package com.windex.gamer.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.components.AppCard
import com.windex.gamer.components.NeonButton
import com.windex.gamer.ui.GamerColors

/** Filtra apps pelo nome, sem diferenciar maiúsculas. */
fun List<AppInfo>.matching(query: String): List<AppInfo> =
    if (query.isBlank()) this else filter { it.label.contains(query.trim(), ignoreCase = true) }

@Composable
fun LibraryScreen(
    apps: List<AppInfo>,
    loading: Boolean,
    favorites: Set<String>,
    recents: List<String>,
    onRefresh: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onLaunch: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<AppCategory?>(null) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }

    val filtered = remember(apps, query, category, favoritesOnly, favorites) {
        apps.matching(query).filter { app ->
            (category == null || app.category == category) &&
                (!favoritesOnly || app.packageName in favorites)
        }
    }
    val recentApps = remember(apps, recents) {
        recents.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }
    }
    val showRecents = recentApps.isNotEmpty() && query.isBlank() && category == null && !favoritesOnly

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Pesquisar apps e jogos") },
                modifier = Modifier.weight(1f)
            )
            NeonButton(
                text = if (loading) "Lendo..." else "Atualizar",
                onClick = onRefresh,
                enabled = !loading
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = category == null && !favoritesOnly,
                    onClick = {
                        category = null
                        favoritesOnly = false
                    },
                    label = { Text("Todos") }
                )
            }
            item {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    label = { Text("★ Favoritos") }
                )
            }
            items(AppCategory.entries) { option ->
                FilterChip(
                    selected = category == option,
                    onClick = { category = if (category == option) null else option },
                    label = { Text(option.label) }
                )
            }
        }

        if (showRecents) {
            Text("Recentes", color = GamerColors.TextSecondary, fontSize = 12.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentApps, key = { it.packageName }) { app ->
                    AppCard(
                        app = app,
                        isFavorite = app.packageName in favorites,
                        onLaunch = { onLaunch(app) },
                        onToggleFavorite = { onToggleFavorite(app.packageName) }
                    )
                }
            }
        }

        when {
            loading && apps.isEmpty() -> Text("Lendo apps instalados...", color = GamerColors.TextSecondary)
            filtered.isEmpty() -> Text(
                "Nenhum app encontrado. Toque em Atualizar ou confira a visibilidade de pacotes nas configurações do Android.",
                color = GamerColors.TextSecondary,
                fontSize = 12.sp
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(116.dp),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                AppCard(
                    app = app,
                    isFavorite = app.packageName in favorites,
                    onLaunch = { onLaunch(app) },
                    onToggleFavorite = { onToggleFavorite(app.packageName) }
                )
            }
        }
    }
}
