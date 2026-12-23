package ru.rage.duels.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import ru.rage.duels.RageDuelsPlugin;
import ru.rage.duels.manager.BotConfigManager;
import ru.rage.duels.manager.DuelManager;
import ru.rage.duels.model.BotConfig;

public class DuelsCommand implements CommandExecutor {

    private final RageDuelsPlugin plugin;
    private final DuelManager duelManager;
    private final BotConfigManager botConfigManager;

    public DuelsCommand(RageDuelsPlugin plugin) {
        this.plugin = plugin;
        this.duelManager = plugin.getDuelManager();
        this.botConfigManager = plugin.getBotConfigManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Только для игроков.");
            return true;
        }
        if (args.length < 1) {
            sendUsage(player);
            return true;
        }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "start" -> {
                if (!duelManager.isInDuel(player)) {
                    player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Нет выбранного бота. Откройте меню дуэли.</red>"));
                }
            }
            case "editor" -> {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Конструктор конфигов скоро откроется через GUI.</yellow>"));
            }
            default -> sendUsage(player);
        }
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage(Component.text("Использование: /duels start | /duels editor"));
    }
}
