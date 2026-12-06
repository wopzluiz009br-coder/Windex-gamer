package com.windex.gamer.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.windex.gamer.missions.MissionStatus
import com.windex.gamer.missions.Missions
import com.windex.gamer.ui.GamerColors

private val MissionRed = Color(0xFFE10600)
private val MissionRedDeep = Color(0xFF3A0605)
private val MissionPanel = Color(0xFF120708)
private val MissionBorder = Color(0xFF3A1210)

/** Painel de missões com nível, XP e progresso de cada missão (dados reais do app). */
@Composable
fun MissionsPanel(statuses: List<MissionStatus>, modifier: Modifier = Modifier) {
    val xp = Missions.totalXp(statuses)
    val player = Missions.levelOf(xp)
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MissionPanel)
            .border(1.dp, MissionBorder, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Missões",
                color = GamerColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = "Nv. ${player.level}",
                color = MissionRed,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "${player.intoLevel} / ${player.levelSize} XP",
                color = GamerColors.TextSecondary,
                fontSize = 11.sp
            )
            LinearProgressIndicator(
                progress = { player.intoLevel / player.levelSize.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = MissionRed,
                trackColor = MissionRedDeep
            )
        }

        statuses.forEach { status ->
            MissionRow(status)
        }
    }
}

@Composable
private fun MissionRow(status: MissionStatus) {
    val mission = status.mission
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = mission.title,
                color = if (status.done) GamerColors.TextPrimary else GamerColors.TextSecondary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Text(
                text = if (status.done) "✓ +${mission.reward} XP" else "+${mission.reward} XP",
                color = if (status.done) MissionRed else GamerColors.TextSecondary,
                fontSize = 11.sp
            )
        }
        Text(
            text = "${mission.description} (${status.current}/${mission.target})",
            color = GamerColors.TextSecondary,
            fontSize = 11.sp
        )
        LinearProgressIndicator(
            progress = { status.current / mission.target.toFloat() },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = MissionRed,
            trackColor = MissionRedDeep
        )
    }
}
