package ru.rage.hub.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import ru.rage.hub.RageHubPlugin;
import ru.rage.hub.manager.SpawnManager;

public class HubCommand implements CommandExecutor {

    private final RageHubPlugin plugin;
    private final SpawnManager spawnManager;

    public HubCommand(RageHubPlugin plugin) {
        this.plugin = plugin;
        this.spawnManager = plugin.getSpawnManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Только для игроков.");
            return true;
        }
        SpawnManager sm = plugin.getSpawnManager();
        if (sm.getSpawn() != null) {
            player.teleport(sm.getSpawn());
            player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Вы телепортированы на спавн хаба.</green>"));
        } else {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Спавн не настроен.</red>"));
        }
        return true;
    }
}
