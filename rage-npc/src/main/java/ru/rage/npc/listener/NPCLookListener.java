package ru.rage.npc.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import ru.rage.npc.RageNPCPlugin;
import ru.rage.npc.manager.NPCManager;

public class NPCLookListener implements Listener {

    private final RageNPCPlugin plugin;
    private final NPCManager manager;

    public NPCLookListener(RageNPCPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getNpcManager();
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        for (var entry : manager.getAll().entrySet()) {
            org.bukkit.entity.Entity entity = entry.getValue().getEntityUuid() != null
                    ? player.getWorld().getEntities().stream()
                    .filter(e -> e.getUniqueId().equals(entry.getValue().getEntityUuid()))
                    .findFirst().orElse(null)
                    : null;
            if (entity != null) {
                entity.lookAt(player.getLocation(), true, true);
            }
        }
    }
}
