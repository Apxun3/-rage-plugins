package ru.rage.duels.listener;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import ru.rage.duels.RageDuelsPlugin;
import ru.rage.duels.manager.DuelManager;

public class DuelListener implements Listener {

    private final RageDuelsPlugin plugin;
    private final DuelManager duelManager;

    public DuelListener(RageDuelsPlugin plugin) {
        this.plugin = plugin;
        this.duelManager = plugin.getDuelManager();
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getDamager();
        if (!duelManager.isInDuel(player)) {
            return;
        }
        org.bukkit.entity.Entity bot = duelManager.getBot(player);
        if (bot != null && event.getEntity().equals(bot)) {
            // Bot took damage from player
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.getKiller() instanceof Player player)) {
            return;
        }
        if (!duelManager.isInDuel(player)) {
            return;
        }
        org.bukkit.entity.Entity bot = duelManager.getBot(player);
        if (bot != null && entity.equals(bot)) {
            duelManager.endDuel(player, true);
        }
    }
}
