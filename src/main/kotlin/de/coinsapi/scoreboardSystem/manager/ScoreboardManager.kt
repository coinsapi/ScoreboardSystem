package de.coinsapi.scoreboardSystem.manager

import de.coinsapi.scoreboardSystem.ScoreboardSystem
import fr.mrmicky.fastboard.adventure.FastBoard
import me.clip.placeholderapi.PlaceholderAPI
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitTask
import java.util.concurrent.ConcurrentHashMap

class ScoreboardManager(private val plugin: ScoreboardSystem) {

    private val boards = ConcurrentHashMap<Player, FastBoard>()
    private var updateTask: BukkitTask? = null
    private val miniMessage = MiniMessage.miniMessage()
    private val legacySerializer = LegacyComponentSerializer.legacyAmpersand()
    private val hasPlaceholderAPI = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null

    private var title: String = ""
    private var lines: List<String> = emptyList()
    private var updateInterval: Long = 20L

    init {
        loadConfig()
        startUpdateTask()
    }

    fun loadConfig() {
        val config = plugin.config
        title = config.getString("scoreboard.title", "&6&lServer ScoreBoard")!!
        lines = config.getStringList("scoreboard.lines").ifEmpty {
            listOf("&7-----------------", "&eOnline: &f%server_online%", "&7-----------------")
        }
        updateInterval = config.getLong("scoreboard.update-interval", 20L)
    }

    fun createBoard(player: Player) {
        val board = FastBoard(player)
        boards[player] = board
        updateBoard(player, board)
    }

    fun removeBoard(player: Player) {
        boards.remove(player)?.delete()
    }

    fun toggleBoard(player: Player): Boolean {
        return if (boards.containsKey(player)) {
            removeBoard(player)
            false
        } else {
            createBoard(player)
            true
        }
    }

    fun reloadConfig() {
        loadConfig()
        boards.forEach { (player, board) -> updateBoard(player, board) }
        updateTask?.cancel()
        startUpdateTask()
    }

    fun shutdown() {
        updateTask?.cancel()
        boards.values.forEach(FastBoard::delete)
        boards.clear()
    }

    private fun startUpdateTask() {
        updateTask = Bukkit.getScheduler().runTaskTimer(plugin, Runnable {
            boards.forEach { (player, board) -> updateBoard(player, board) }
        }, 0L, updateInterval)
    }

    private fun updateBoard(player: Player, board: FastBoard) {
        try {
            board.updateTitle(processText(title, player))
            board.updateLines(lines.map { processText(it, player) })
        } catch (e: Exception) {
            plugin.logger.warning("Error updating scoreboard for ${player.name}: ${e.message}")
        }
    }

    private fun processText(text: String, player: Player): Component {
        val result = if (hasPlaceholderAPI) PlaceholderAPI.setPlaceholders(player, text) else text

        return if (result.contains('<') && result.contains('>')) {
            try {
                miniMessage.deserialize(result)
            } catch (e: Exception) {
                legacySerializer.deserialize(result)
            }
        } else {
            legacySerializer.deserialize(result)
        }
    }
}