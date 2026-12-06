package com.windex.gamer.streaming

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.components.NeonButton
import com.windex.gamer.ui.GamerColors

data class StreamingService(
    val name: String,
    val packageName: String,
    val description: String,
    val requirements: String
)

val StreamingServices = listOf(
    StreamingService(
        name = "Steam Link",
        packageName = "com.valvesoftware.steamlink",
        description = "Transmite jogos de um PC com Steam via Remote Play.",
        requirements = "Precisa do Steam no PC com Remote Play ativado e do Steam Link instalado neste aparelho, na mesma rede ou com acesso remoto configurado."
    ),
    StreamingService(
        name = "Moonlight",
        packageName = "com.limelight",
        description = "Cliente aberto para hosts NVIDIA GameStream ou Sunshine.",
        requirements = "Precisa de um PC host com GameStream (GPU NVIDIA) ou Sunshine, pareado com o Moonlight na mesma rede ou por VPN."
    )
)

/**
 * Central de streaming. Só abre os clientes instalados: não simula conexões.
 * A disponibilidade depende do PC host, da rede e dos apps externos.
 */
@Composable
fun StreamingScreen(
    isInstalled: (String) -> Boolean,
    onLaunch: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    val installed = remember { StreamingServices.map { isInstalled(it.packageName) } }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "O streaming depende do PC host, da rede e dos apps externos. Aqui você só abre os clientes; nenhuma conexão é simulada.",
            color = GamerColors.TextSecondary,
            fontSize = 12.sp
        )

        StreamingServices.forEachIndexed { index, service ->
            val isInstalled = installed[index]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GamerColors.Surface)
                    .border(1.dp, GamerColors.Border, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(service.name, color = GamerColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(service.description, color = GamerColors.TextPrimary, fontSize = 13.sp)
                Text(
                    text = if (isInstalled) "Estado: instalado, pronto para abrir" else "Estado: não instalado neste aparelho",
                    color = if (isInstalled) GamerColors.NeonBlue else GamerColors.TextSecondary,
                    fontSize = 12.sp
                )
                Text("Configuração: ${service.requirements}", color = GamerColors.TextSecondary, fontSize = 12.sp)
                NeonButton(
                    text = "Abrir ${service.name}",
                    enabled = isInstalled,
                    onClick = {
                        message = if (onLaunch(service.packageName)) null
                        else "Não foi possível abrir ${service.name}."
                    }
                )
            }
        }

        message?.let { Text(it, color = GamerColors.Danger, fontSize = 12.sp) }
    }
}
