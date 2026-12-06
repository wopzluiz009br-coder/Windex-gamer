package com.windex.gamer.missions

import com.windex.gamer.settings.SettingsState

/** Dados reais que alimentam as missões. */
data class MissionStats(
    val appsLaunched: Int,
    val favorites: Int,
    val streamingOpened: Boolean,
    val controllerSeen: Boolean,
    val settingsOpened: Boolean
)

data class Mission(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val reward: Int,
    val progress: (MissionStats) -> Int
)

data class MissionStatus(val mission: Mission, val current: Int) {
    val done: Boolean get() = current >= mission.target
}

data class PlayerLevel(val level: Int, val xp: Int, val intoLevel: Int, val levelSize: Int)

object Missions {
    const val XP_PER_LEVEL = 100

    val all: List<Mission> = listOf(
        Mission("first_launch", "Primeiro jogo", "Abra qualquer app pelo WinDeX", 1, 20) { it.appsLaunched.coerceAtMost(1) },
        Mission("collector", "Colecionador", "Favorite 3 apps", 3, 40) { it.favorites },
        Mission("marathon", "Maratonista", "Abra 10 apps", 10, 60) { it.appsLaunched },
        Mission("connected", "Conectado", "Conecte um controle", 1, 30) { if (it.controllerSeen) 1 else 0 },
        Mission("streamer", "Streamer", "Abra a central de streaming", 1, 25) { if (it.streamingOpened) 1 else 0 },
        Mission("custom", "Personalizado", "Abra os ajustes", 1, 15) { if (it.settingsOpened) 1 else 0 }
    )

    fun evaluate(stats: MissionStats): List<MissionStatus> =
        all.map { MissionStatus(it, it.progress(stats).coerceAtLeast(0)) }

    fun totalXp(statuses: List<MissionStatus>): Int =
        statuses.filter { it.done }.sumOf { it.mission.reward }

    fun levelOf(xp: Int): PlayerLevel =
        PlayerLevel(
            level = xp / XP_PER_LEVEL + 1,
            xp = xp,
            intoLevel = xp % XP_PER_LEVEL,
            levelSize = XP_PER_LEVEL
        )
}

fun SettingsState.toMissionStats() = MissionStats(
    appsLaunched = appsLaunched,
    favorites = favorites.size,
    streamingOpened = streamingOpened,
    controllerSeen = controllerSeen,
    settingsOpened = settingsOpened
)
