package com.windex.gamer.desktop

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.ui.GamerColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Relógio e data, atualizados periodicamente. */
@Composable
fun ClockText(showSeconds: Boolean, modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(showSeconds) {
        while (isActive) {
            now = Date()
            delay(if (showSeconds) 1_000L else 10_000L)
        }
    }
    val timeFormat = remember(showSeconds) {
        SimpleDateFormat(if (showSeconds) "HH:mm:ss" else "HH:mm", Locale.forLanguageTag("pt-BR"))
    }
    val dateFormat = remember { SimpleDateFormat("dd/MM", Locale.forLanguageTag("pt-BR")) }

    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        Text(
            text = timeFormat.format(now),
            color = GamerColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        Text(
            text = dateFormat.format(now),
            color = GamerColors.TextSecondary,
            fontSize = 10.sp
        )
    }
}

/** Indicador de bateria (porcentagem e carregamento). */
@Composable
fun BatteryText(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var label by remember { mutableStateOf("--") }
    LaunchedEffect(Unit) {
        while (isActive) {
            label = readBattery(context)
            delay(30_000L)
        }
    }
    Text(
        text = label,
        modifier = modifier.padding(horizontal = 4.dp),
        color = GamerColors.TextPrimary,
        fontSize = 12.sp
    )
}

/** Indicador de conexão (Wi-Fi, dados móveis, cabo ou offline). */
@Composable
fun ConnectionText(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var label by remember { mutableStateOf("--") }
    LaunchedEffect(Unit) {
        while (isActive) {
            label = readConnection(context)
            delay(5_000L)
        }
    }
    Text(
        text = label,
        modifier = modifier.padding(horizontal = 4.dp),
        color = GamerColors.TextSecondary,
        fontSize = 11.sp
    )
}

@Composable
fun SystemStatusBar(showSeconds: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ConnectionText()
        BatteryText()
        ClockText(showSeconds = showSeconds)
    }
}

private fun readBattery(context: Context): String {
    val manager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return "--"
    val level = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    if (level < 0) return "--"
    return if (manager.isCharging) "⚡ $level%" else "🔋 $level%"
}

private fun readConnection(context: Context): String = runCatching {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return@runCatching "Sem rede"
    val network = cm.activeNetwork ?: return@runCatching "Offline"
    val caps = cm.getNetworkCapabilities(network) ?: return@runCatching "Offline"
    when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Dados móveis"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        else -> "Conectado"
    }
}.getOrDefault("Desconhecido")
