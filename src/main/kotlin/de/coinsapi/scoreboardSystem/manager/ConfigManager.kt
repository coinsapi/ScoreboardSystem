package de.coinsapi.scoreboardSystem.manager

import de.coinsapi.scoreboardSystem.ScoreboardSystem


class ConfigManager(private val plugin: ScoreboardSystem) {

    var title: String = ""
        private set

    var lines: List<String> = emptyList()
        private set

    var updateInterval: Long = 20L
        private set

    init {
        loadConfig()
    }

    fun loadConfig() {
        val config = plugin.config

        title = config.getString("scoreboard.title") ?: "&6&lServer ScoreBoard"

        lines = config.getStringList("scoreboard.lines").ifEmpty {
            listOf(
                "&7-----------------",
                "&eOnline: &f%server_online%",
                "&ePing: &f%player_ping%ms",
                "&7-----------------"
            )
        }

        updateInterval = config.getLong("scoreboard.update-interval", 20L)
    }
}