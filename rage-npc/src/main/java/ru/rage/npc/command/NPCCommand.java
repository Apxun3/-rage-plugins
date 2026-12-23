package ru.rage.npc.command;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import ru.rage.npc.RageNPCPlugin;
import ru.rage.npc.manager.NPCManager;

public class NPCCommand implements CommandExecutor {

    private final RageNPCPlugin plugin;
    private final NPCManager manager;

    public NPCCommand(RageNPCPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getNpcManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Только для игроков.");
            return true;
        }
        if (!player.hasPermission("rage.npc.admin")) {
            player.sendMessage(ChatColor.RED + "Нет прав.");
            return true;
        }
        if (args.length < 1) {
            sendUsage(player);
            return true;
        }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "create" -> {
                if (args.length < 3) {
                    sendUsage(player);
                    return true;
                }
                String id = args[1];
                String skin = args[2];
                String cmd = args.length > 3 ? args[3] : "";
                manager.create(id, skin, player.getLocation(), cmd);
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>NPC <aqua>" + id + "</green> создан."));
            }
            case "setname" -> {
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
                manager.setName(id, sb.toString());
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Имя NPC <aqua>" + id + "</green> обновлено."));
            }
            case "setcmd" -> {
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
                manager.setCommand(id, sb.toString());
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Команда NPC <aqua>" + id + "</green> установлена."));
            }
            case "movehere" -> {
                if (args.length < 2) {
                    sendUsage(player);
                    return true;
                }
                manager.moveHere(args[1], player.getLocation());
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>NPC <aqua>" + args[1] + "</green> перемещён."));
            }
            case "delete" -> {
                if (args.length < 2) {
                    sendUsage(player);
                    return true;
                }
                manager.delete(args[1]);
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>NPC <aqua>" + args[1] + "</green> удалён."));
            }
            default -> sendUsage(player);
        }
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage(Component.text("Использование: /rnpc create <id> <ник_скина> | /rnpc setname <id> <имя> | /rnpc setcmd <id> <команда> | /rnpc movehere <id> | /rnpc delete <id>"));
    }
}
