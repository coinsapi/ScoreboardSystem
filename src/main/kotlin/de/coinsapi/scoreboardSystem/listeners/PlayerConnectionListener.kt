package de.coinsapi.scoreboardSystem.listeners

import de.coinsapi.scoreboardSystem.ScoreboardSystem
import de.coinsapi.scoreboardSystem.manager.ConfigManager
import de.coinsapi.scoreboardSystem.manager.ScoreboardManager
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent

class PlayerConnectionListener(private val plugin: ScoreboardSystem) : Listener {



    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        Bukkit.getScheduler().runTaskLater(plugin, Runnable {
            plugin.getScoreboardManager().createBoard(event.player)
        }, 1L)
    }

    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        plugin.getScoreboardManager().removeBoard(event.player)
    }

}