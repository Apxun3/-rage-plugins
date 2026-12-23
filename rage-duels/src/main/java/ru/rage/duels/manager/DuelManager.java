package ru.rage.duels.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.bukkit.Material;
import ru.rage.core.utils.MiniMessageUtil;
import ru.rage.duels.RageDuelsPlugin;
import ru.rage.duels.model.BotConfig;
import ru.rage.duels.model.DuelSession;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class DuelManager {

    private final RageDuelsPlugin plugin;
    private final Map<UUID, DuelSession> sessions = new HashMap<>();
    private final Map<UUID, org.bukkit.entity.Entity> botEntities = new HashMap<>();

    public DuelManager(RageDuelsPlugin plugin) {
        this.plugin = plugin;
        startBotAiLoop();
    }

    public void startDuel(Player player, BotConfig botConfig) {
        if (sessions.containsKey(player.getUniqueId())) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Вы уже в дуэли.</red>"));
            return;
        }
        PlayerInventory inv = player.getInventory();
        ItemStack[] armor = inv.getArmorContents().clone();
        ItemStack[] contents = inv.getContents().clone();
        DuelSession session = new DuelSession(player.getUniqueId(), botConfig, armor, contents);
        sessions.put(player.getUniqueId(), session);

        // Clear and give kit
        inv.clear();
        inv.setArmorContents(null);
        inv.setItem(0, new ItemStack(Material.NETHERITE_SWORD));
        inv.setItem(1, new ItemStack(Material.GOLDEN_APPLE, 16));

        // Teleport to arena
        Location arena = parseLocation(plugin.getConfig().getString("arena.spawn", "duels_arena,0,100,0"));
        if (arena != null) {
            player.teleport(arena);
        }

        // Spawn bot
        Location botLoc = parseLocation(plugin.getConfig().getString("arena.bot-spawn", "duels_arena,10,100,0"));
        if (botLoc != null) {
            LivingEntity bot = (LivingEntity) botLoc.getWorld().spawnEntity(botLoc, EntityType.ZOMBIE);
            bot.setAI(false);
            bot.setCustomName(MiniMessage.miniMessage().deserialize("<gradient:#ff0000:#aa00ff>Бот: " + botConfig.getName() + "</gradient>"));
            bot.setCustomNameVisible(true);
            bot.setRemoveWhenFarAway(false);
            bot.getEquipment().setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
            botEntities.put(player.getUniqueId(), bot);
        }

        player.sendMessage(MiniMessage.miniMessage().deserialize("<gradient:#00ff00:#00aa00>Дуэль началась против <aqua>" + botConfig.getName() + "</green>!</gradient>"));
    }

    public void endDuel(Player player, boolean playerWon) {
        UUID uuid = player.getUniqueId();
        DuelSession session = sessions.remove(uuid);
        if (session == null) {
            return;
        }
        session.setActive(false);
        session.setPlayerWon(playerWon);

        // Restore inventory
        PlayerInventory inv = player.getInventory();
        inv.clear();
        inv.setArmorContents(session.getPlayerArmorContents());
        inv.setContents(session.getPlayerInventoryContents());

        // Remove bot
        org.bukkit.entity.Entity bot = botEntities.remove(uuid);
        if (bot != null) {
            bot.remove();
        }

        // Teleport to spawn
        Location spawn = parseLocation(plugin.getConfig().getString("arena.spawn", "duels_arena,0,100,0"));
        if (spawn != null) {
            player.teleport(spawn);
        }

        // Record stats
        String botConfigId = session.getBotConfig().getId();
        ru.rage.stats.RageStatsPlugin statsPlugin = ru.rage.stats.RageStatsPlugin.getInstance();
        if (statsPlugin != null) {
            statsPlugin.getDatabase().recordDuel(uuid, botConfigId, playerWon);
        }

        player.sendMessage(MiniMessage.miniMessage().deserialize(playerWon
                ? "<gradient:#00ff00:#00aa00>Победа в дуэли!</gradient>"
                : "<red>Поражение в дуэли.</red>"));
    }

    public DuelSession getSession(Player player) {
        return sessions.get(player.getUniqueId());
    }

    public boolean isInDuel(Player player) {
        return sessions.containsKey(player.getUniqueId());
    }

    public org.bukkit.entity.Entity getBot(Player player) {
        return botEntities.get(player.getUniqueId());
    }

    public void endAll() {
        for (Player player : new java.util.HashSet<>(sessions.keySet()).stream()
                .map(Bukkit::getPlayer)
                .filter(java.util.Objects::nonNull)
                .toList()) {
            endDuel(player, false);
        }
    }

    private void startBotAiLoop() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Map.Entry<UUID, DuelSession> entry : new HashMap<>(sessions).entrySet()) {
                    UUID uuid = entry.getKey();
                    Player player = Bukkit.getPlayer(uuid);
                    if (player == null || !player.isOnline()) {
                        endDuel(player, false);
                        continue;
                    }
                    org.bukkit.entity.Entity bot = botEntities.get(uuid);
                    if (bot == null || bot.isDead()) {
                        continue;
                    }
                    BotConfig config = entry.getValue().getBotConfig();
                    runBotAi(player, bot, config);
                }
            }
        }.runTaskTimer(plugin, 0L, Math.max(1, 20 / 20));
    }

    private void runBotAi(Player player, org.bukkit.entity.Entity bot, BotConfig config) {
        double dist = player.getLocation().distance(bot.getLocation());
        if (dist > config.getKillAuraRange()) {
            // Strafe / approach
            approach(bot, player.getLocation(), config);
            return;
        }
        // Attack logic
        if (player instanceof LivingEntity target && target.isAlive()) {
            // Face target
            bot.lookAt(player.getLocation(), true, true);
            // Simple hit via damage
            target.damage(2.0, bot);
            // Strafe
            if (config.isTargetStrafe()) {
                strafeAround(bot, player.getLocation(), config);
            }
        }
    }

    private void approach(org.bukkit.entity.Entity bot, Location target, BotConfig config) {
        Location botLoc = bot.getLocation();
        Vector dir = target.toVector().subtract(botLoc.toVector()).normalize();
        botLoc.add(dir.multiply(config.getSpeedMultiplier() * 0.3));
        bot.teleport(botLoc);
    }

    private void strafeAround(org.bukkit.entity.Entity bot, Location center, BotConfig config) {
        double angle = Math.random() * Math.PI * 2;
        double radius = config.getKillAuraRange() * 0.7;
        Location loc = center.clone().add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
        bot.teleport(loc);
    }

    private Location parseLocation(String spec) {
        if (spec == null || spec.isEmpty()) {
            return null;
        }
        String[] parts = spec.split(",");
        if (parts.length < 4) {
            return null;
        }
        World world = Bukkit.getWorld(parts[0]);
        if (world == null) {
            return null;
        }
        try {
            return new Location(world, Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
