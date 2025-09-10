package de.coinsapi.scoreboardSystem.commands

import de.coinsapi.scoreboardSystem.ScoreboardSystem
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class ScoreboardCommand(private val plugin: ScoreboardSystem) : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        when (args.getOrNull(0)?.lowercase()) {
            "reload" -> {
                if (!sender.hasPermission("scoreboard.admin")) {
                    sender.sendMessage("§cNo permission!")
                    return true
                }
                plugin.getConfigManager().loadConfig()
                plugin.getScoreboardManager().reloadConfig()
                sender.sendMessage("§aConfiguration reloaded!")
            }

            "toggle" -> {
                if (sender !is Player) {
                    sender.sendMessage("§cPlayers only!")
                    return true
                }
                if (!sender.hasPermission("scoreboard.toggle")) {
                    sender.sendMessage("§cNo permission!")
                    return true
                }
                val enabled = plugin.getScoreboardManager().toggleBoard(sender)
                sender.sendMessage(if (enabled) "§aScoreboard enabled!" else "§cScoreboard disabled!")
            }

            else -> {
                sender.sendMessage("§6ScoreBoard Commands:")
                if (sender.hasPermission("scoreboard.toggle")) sender.sendMessage("§e/scoreboard toggle")
                if (sender.hasPermission("scoreboard.admin")) sender.sendMessage("§e/scoreboard reload")
            }
        }
        return true
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>): List<String> {
        if (args.size != 1) return emptyList()

        val commands = mutableListOf<String>()
        if (sender.hasPermission("scoreboard.toggle")) commands.add("toggle")
        if (sender.hasPermission("scoreboard.admin")) commands.add("reload")

        return commands.filter { it.startsWith(args[0].lowercase()) }
    }
}