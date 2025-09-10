package de.coinsapi.scoreboardSystem

import de.coinsapi.scoreboardSystem.commands.ScoreboardCommand
import de.coinsapi.scoreboardSystem.listeners.PlayerConnectionListener
import de.coinsapi.scoreboardSystem.manager.ConfigManager
import de.coinsapi.scoreboardSystem.manager.ScoreboardManager
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin

class ScoreboardSystem : JavaPlugin() {

    private lateinit var configManager: ConfigManager
    private lateinit var scoreboardManager: ScoreboardManager

    override fun onEnable() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            logger.warning("PlaceholderAPI not found! Plugin will work with limited functionality.")
        }

        saveDefaultConfig()
        configManager = ConfigManager(this)
        scoreboardManager = ScoreboardManager(this)

        server.pluginManager.registerEvents(PlayerConnectionListener(this),this)
        getCommand("scoreboard")?.setExecutor(ScoreboardCommand(this))

        Bukkit.getOnlinePlayers().forEach(scoreboardManager::createBoard)
        logger.info("ScoreBoard Plugin enabled!")
    }

    override fun onDisable() {
        if (::scoreboardManager.isInitialized) {
            scoreboardManager.shutdown()
        }
    }

    fun getConfigManager(): ConfigManager = configManager
    fun getScoreboardManager(): ScoreboardManager = scoreboardManager
}
