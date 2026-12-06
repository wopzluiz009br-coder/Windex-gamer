package com.windex.gamer.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.components.NeonButton
import com.windex.gamer.controllers.ConnectedController
import com.windex.gamer.ui.GamerColors
import com.windex.gamer.ui.Wallpapers

@Composable
fun SettingsScreen(
    settings: SettingsState,
    controllers: List<ConnectedController>,
    onWallpaper: (Int) -> Unit,
    onAnimations: (Boolean) -> Unit,
    onShowSeconds: (Boolean) -> Unit,
    onOpenLibraryOnStart: (Boolean) -> Unit,
    onOpenHomeSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSection(title = "Tema e papel de parede") {
            Text("Tema: neon escuro", color = GamerColors.TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(Wallpapers.COUNT) { index ->
                    val selected = settings.wallpaper == index
                    Box(
                        modifier = Modifier
                            .size(width = 72.dp, height = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Wallpapers.brush(index))
                            .border(
                                2.dp,
                                if (selected) GamerColors.NeonBlue else GamerColors.Border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onWallpaper(index) }
                    )
                }
            }
        }

        SettingsSection(title = "Interface e animações") {
            SettingsSwitch("Animações leves", settings.animations, onAnimations)
            SettingsSwitch("Barra de tarefas: mostrar segundos", settings.showSeconds, onShowSeconds)
        }

        SettingsSection(title = "Inicialização") {
            SettingsSwitch("Abrir Biblioteca ao iniciar", settings.openLibraryOnStart, onOpenLibraryOnStart)
        }

        SettingsSection(title = "Controles") {
            if (controllers.isEmpty()) {
                Text(
                    "Nenhum controle conectado. Mouse, teclado e toque funcionam normalmente.",
                    color = GamerColors.TextSecondary,
                    fontSize = 12.sp
                )
            } else {
                controllers.forEach { controller ->
                    Text(
                        "${controller.name} (${controller.kind.label})",
                        color = GamerColors.TextPrimary,
                        fontSize = 13.sp
                    )
                }
            }
            Text(
                "B ou Esc fecha o menu/minimiza a janela. Start/Menu abre o menu iniciar. Y alterna entre janelas. A confirma.",
                color = GamerColors.TextSecondary,
                fontSize = 12.sp
            )
        }

        SettingsSection(title = "Launcher padrão") {
            Text(
                "Para usar a WinDeX como tela inicial, escolha-a nas configurações de launcher do Android. O app não altera essa configuração sozinho.",
                color = GamerColors.TextSecondary,
                fontSize = 12.sp
            )
            NeonButton(text = "Abrir configurações de launcher", onClick = onOpenHomeSettings)
        }

        SettingsSection(title = "Sobre") {
            Text(
                "WinDeX Gamer Edition 1.0.0 • com.windex.gamer",
                color = GamerColors.TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GamerColors.Surface)
            .border(1.dp, GamerColors.Border, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, color = GamerColors.NeonBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        content()
    }
}

@Composable
private fun SettingsSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = GamerColors.TextPrimary, fontSize = 14.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GamerColors.NeonBlue,
                checkedTrackColor = GamerColors.NeonBlue.copy(alpha = 0.35f)
            )
        )
    }
}
