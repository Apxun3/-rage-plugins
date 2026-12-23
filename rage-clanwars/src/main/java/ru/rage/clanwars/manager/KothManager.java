package ru.rage.clanwars.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.rage.clanwars.RageClanWarsPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class KothManager {

    private final RageClanWarsPlugin plugin;
    private final BossBar bossBar;
    private BukkitRunnable task;
    private long captureStart = -1;
    private UUID capturingSquad = null;
    private final Map<UUID, Long> squadPoints = new HashMap<>();

    public KothManager(RageClanWarsPlugin plugin) {
        this.plugin = plugin;
        this.bossBar = Bukkit.createBossBar(
                MiniMessage.miniMessage().deserialize(plugin.getConfig().getString("bossbar.title", "<gradient:#ff0000:#0000ff>Царь горы</gradient>")),
                BarColor.valueOf(plugin.getConfig().getString("bossbar.color", "RED")),
                BarStyle.valueOf(plugin.getConfig().getString("bossbar.style", "SOLID"))
        );
    }

    public void start() {
        task = new BukkitRunnable() {
            @Override
            public void run() {
                update();
            }
        };
        task.runTaskTimer(plugin, 0L, 20L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }
        bossBar.removeAll();
    }

    private void update() {
        World world = plugin.getServer().getWorld(plugin.getConfig().getString("koth.world", "clanwars"));
        if (world == null) {
            return;
        }
        double cx = plugin.getConfig().getDouble("koth.center-x", 0);
        double cy = plugin.getConfig().getDouble("koth.center-y", 64);
        double cz = plugin.getConfig().getDouble("koth.center-z", 0);
        int radius = plugin.getConfig().getInt("koth.radius", 20);
        Location center = new Location(world, cx, cy, cz);

        SquadManager.Squad current = null;
        int count = 0;
        for (Player player : world.getPlayers()) {
            if (player.getLocation().distance(center) <= radius) {
                var squad = plugin.getSquadManager().getSquad(player);
                if (squad != null && (current == null || squad.getId().equals(current.getId()))) {
                    current = squad;
                    count++;
                } else {
                    current = null;
                    break;
                }
            }
        }

        if (current != null) {
            if (capturingSquad == null || !capturingSquad.equals(current.getId())) {
                capturingSquad = current.getId();
                captureStart = System.currentTimeMillis();
            }
            long elapsed = System.currentTimeMillis() - captureStart;
            int captureSeconds = plugin.getConfig().getInt("koth.capture-seconds", 300);
            float progress = Math.min(1.0f, (float) elapsed / (captureSeconds * 1000f));
            bossBar.setProgress(progress);
            bossBar.setTitle(MiniMessage.miniMessage().deserialize(
                    plugin.getConfig().getString("bossbar.title", "<white>КотH</white>") + " " + Math.round(progress * 100) + "%"));
            bossBar.addAll(plugin.getServer().getOnlinePlayers());
            int pointsPerSecond = plugin.getConfig().getInt("koth.points-per-second", 1);
            squadPoints.merge(current.getId(), (long) pointsPerSecond, Long::sum);
        } else {
            capturingSquad = null;
            captureStart = -1;
            bossBar.setProgress(0);
            bossBar.setTitle(MiniMessage.miniMessage().deserialize(plugin.getConfig().getString("bossbar.title", "<white>КотH</white>")));
            if (bossBar.getPlayers().isEmpty()) {
                bossBar.addAll(plugin.getServer().getOnlinePlayers());
            }
        }
    }

    public long getPoints(UUID squadId) {
        return squadPoints.getOrDefault(squadId, 0L);
    }
}
