package ru.rage.holo.command;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import ru.rage.holo.RageHoloPlugin;
import ru.rage.holo.manager.HologramManager;

public class HoloCommand implements CommandExecutor {

    private final RageHoloPlugin plugin;
    private final HologramManager manager;

    public HoloCommand(RageHoloPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Эта команда доступна только игрокам.");
            return true;
        }
        if (!player.hasPermission("rage.holo.admin")) {
            player.sendMessage(ChatColor.RED + "У вас нет прав на эту команду.");
            return true;
        }
        if (args.length < 1) {
            sendUsage(player);
            return true;
        }
        String sub = args[0];
        switch (sub.toLowerCase()) {
            case "create" -> {
                if (args.length < 3) {
                    sendUsage(player);
                    return true;
                }
                String id = args[1];
                StringBuilder sb = new StringBuilder();
                for (int i = 2; i < args.length; i++) {
                    if (i > 2) sb.append(' ');
                    sb.append(args[i]);
                }
                manager.create(id, player.getLocation(), sb.toString());
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Голограмма <aqua>" + id + "</green> создана."));
            }
            case "addline" -> {
                if (args.length < 3) {
                    sendUsage(player);
                    return true;
                }
                String id = args[1];
                StringBuilder sb = new StringBuilder();
                for (int i = 2; i < args.length; i++) {
                    if (i > 2) sb.append(' ');
                    sb.append(args[i]);
                }
                manager.addLine(id, sb.toString());
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Строка добавлена в голограмму <aqua>" + id + "</green>."));
            }
            case "setline" -> {
                if (args.length < 4) {
                    sendUsage(player);
                    return true;
                }
                String id = args[1];
                int line;
                try {
                    line = Integer.parseInt(args[2]);
                } catch (NumberFormatException e) {
                    player.sendMessage(ChatColor.RED + "Неверный индекс строки.");
                    return true;
                }
                StringBuilder sb = new StringBuilder();
                for (int i = 3; i < args.length; i++) {
                    if (i > 3) sb.append(' ');
                    sb.append(args[i]);
                }
                manager.setLine(id, line, sb.toString());
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Строка <aqua>" + line + "</green> обновлена в <aqua>" + id + "</green>."));
            }
            case "movehere" -> {
                if (args.length < 2) {
                    sendUsage(player);
                    return true;
                }
                manager.moveHere(args[1], player.getLocation());
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Голограмма <aqua>" + args[1] + "</green> перемещена к вам."));
            }
            case "delete" -> {
                if (args.length < 2) {
                    sendUsage(player);
                    return true;
                }
                manager.delete(args[1]);
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Голограмма <aqua>" + args[1] + "</green> удалена."));
            }
            default -> sendUsage(player);
        }
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage(Component.text("Использование: /rholo create <id> <текст> | /rholo addline <id> <текст> | /rholo setline <id> <строка> <текст> | /rholo movehere <id> | /rholo delete <id>"));
    }
}
