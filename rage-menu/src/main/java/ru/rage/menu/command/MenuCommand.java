package ru.rage.menu.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import ru.rage.menu.RageMenuPlugin;
import ru.rage.menu.manager.MenuManager;

public class MenuCommand implements CommandExecutor {

    private final RageMenuPlugin plugin;
    private final MenuManager manager;

    public MenuCommand(RageMenuPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getMenuManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Только для игроков.");
            return true;
        }
        if (!player.hasPermission("rage.menu.use")) {
            player.sendMessage(ChatColor.RED + "Нет прав.");
            return true;
        }
        if (args.length < 1) {
            player.sendMessage(ChatColor.YELLOW + "Использование: /menu <id>");
            return true;
        }
        manager.open(player, args[0]);
        return true;
    }
}
