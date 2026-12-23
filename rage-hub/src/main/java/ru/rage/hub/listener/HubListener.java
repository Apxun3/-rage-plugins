package ru.rage.hub.listener;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import ru.rage.hub.RageHubPlugin;
import ru.rage.hub.manager.SpawnManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class HubListener implements Listener {

    private final RageHubPlugin plugin;

    public HubListener(RageHubPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean isEnabledWorld(Player player) {
        return plugin.getConfig().getStringList("enabled-worlds").contains(player.getWorld().getName());
    }

    private boolean hasBypass(Player player) {
        return player.hasPermission(plugin.getConfig().getString("bypass-permission", "rage.hub.bypass"));
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!isEnabledWorld(player)) {
            return;
        }
        if (plugin.getConfig().getBoolean("disable-damage", true) && !hasBypass(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onHunger(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!isEnabledWorld(player)) {
            return;
        }
        if (plugin.getConfig().getBoolean("disable-hunger", true) && !hasBypass(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!isEnabledWorld(player)) {
            return;
        }
        if (plugin.getConfig().getBoolean("disable-block-break", true) && !hasBypass(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!isEnabledWorld(player)) {
            return;
        }
        if (plugin.getConfig().getBoolean("disable-block-place", true) && !hasBypass(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!isEnabledWorld(player)) {
            return;
        }
        int returnY = plugin.getConfig().getInt("return-below-y", 55);
        if (player.getLocation().getY() < returnY) {
            SpawnManager sm = plugin.getSpawnManager();
            if (sm.getSpawn() != null) {
                player.teleport(sm.getSpawn());
                player.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Вы вернулись на спавн.</yellow>"));
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (!isEnabledWorld(player)) {
            return;
        }
        SpawnManager sm = plugin.getSpawnManager();
        if (sm.getSpawn() != null) {
            event.setRespawnLocation(sm.getSpawn());
        }
    }
}
