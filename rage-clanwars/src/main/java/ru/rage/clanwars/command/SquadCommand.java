package ru.rage.clanwars.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import ru.rage.clanwars.RageClanWarsPlugin;

public class SquadCommand implements CommandExecutor {

    private final RageClanWarsPlugin plugin;

    public SquadCommand(RageClanWarsPlugin plugin) {
        this.plugin = plugin;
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
            case "create" -> {
                if (args.length < 2) {
                    sendUsage(player);
                    return true;
                }
                plugin.getSquadManager().create(player, args[1]);
            }
            case "invite" -> {
                if (args.length < 2) {
                    sendUsage(player);
                    return true;
                }
                Player target = player.getServer().getPlayer(args[1]);
                if (target == null) {
                    player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Игрок не найден.</red>"));
                    return true;
                }
                plugin.getSquadManager().invite(player, target);
            }
            case "accept" -> {
                plugin.getSquadManager().accept(player);
            }
            case "leave" -> {
                plugin.getSquadManager().leave(player);
            }
            case "chat" -> {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Чат отряда: напишите сообщение с префиксом !</yellow>"));
            }
            default -> sendUsage(player);
        }
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage(Component.text("Использование: /squad create <имя> | invite <игрок> | accept | leave | chat"));
    }
}
