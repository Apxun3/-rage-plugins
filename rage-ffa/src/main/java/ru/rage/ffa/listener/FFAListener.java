package ru.rage.ffa.listener;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.rage.ffa.RageFFAPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class FFAListener implements Listener {

    private final RageFFAPlugin plugin;

    public FFAListener(RageFFAPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean isEnabledWorld(Player player) {
        return plugin.getConfig().getStringList("enabled-worlds").contains(player.getWorld().getName());
    }

    private void giveKit(Player player) {
        var kit = plugin.getConfig().getConfigurationSection("kit");
        if (kit == null) {
            return;
        }
        Material mat = Material.valueOf(kit.getString("material", "NETHERITE_SWORD"));
        int amount = kit.getInt("amount", 1);
        player.getInventory().clear();
        player.getInventory().addItem(new ItemStack(mat, amount));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!isEnabledWorld(player)) {
            return;
        }
        giveKit(player);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (!isEnabledWorld(player)) {
            return;
        }
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> giveKit(player), 2L);
    }

    @EventHandler
    public void onKill(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player killer)) {
            return;
        }
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        if (!isEnabledWorld(killer)) {
            return;
        }
        if (event.getEntity().getHealth() - event.getFinalDamage() <= 0) {
            applyRewards(killer);
        }
    }

    private void applyRewards(Player killer) {
        if (plugin.getConfig().getBoolean("kill-rewards.heal", true)) {
            killer.setHealth(killer.getMaxHealth());
            killer.setFoodLevel(20);
        }
        var effects = plugin.getConfig().getList("kill-rewards.effects");
        int duration = plugin.getConfig().getInt("kill-rewards.duration-seconds", 10);
        if (effects != null) {
            for (Object o : effects) {
                try {
                    PotionEffectType type = PotionEffectType.valueOf(o.toString());
                    killer.addPotionEffect(new PotionEffect(type, duration * 20, 1));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        String msg = plugin.getConfig().getString("kill-rewards.message", "<green>Награда за убийство!</green>");
        killer.sendMessage(MiniMessage.miniMessage().deserialize(msg));
    }
}
