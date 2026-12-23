package ru.rage.npc.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import ru.rage.npc.RageNPCPlugin;
import ru.rage.npc.manager.NPCManager;

public class NPCClickListener implements Listener {

    private final RageNPCPlugin plugin;
    private final NPCManager manager;

    public NPCClickListener(RageNPCPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getNpcManager();
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof org.bukkit.entity.Entity entity)) {
            return;
        }
        for (var entry : manager.getAll().entrySet()) {
            if (entry.getValue().getEntityUuid() != null && entry.getValue().getEntityUuid().equals(entity.getUniqueId())) {
                event.setCancelled(true);
                Player player = event.getPlayer();
                String cmd = entry.getValue().getCommand();
                if (cmd != null && !cmd.isEmpty()) {
                    player.performCommand(cmd);
                }
                return;
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            for (var entry : manager.getAll().entrySet()) {
                if (entry.getValue().getEntityUuid() != null && entry.getValue().getEntityUuid().equals(event.getEntity().getUniqueId())) {
                    event.setCancelled(true);
                }
            }
        }
    }
}
