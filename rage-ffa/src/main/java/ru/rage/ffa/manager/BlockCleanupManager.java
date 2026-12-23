package ru.rage.ffa.manager;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.rage.ffa.RageFFAPlugin;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BlockCleanupManager {

    private final RageFFAPlugin plugin;
    private final Map<Location, Long> placedBlocks = new HashMap<>();
    private BukkitRunnable task;

    public BlockCleanupManager(RageFFAPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (!plugin.getConfig().getBoolean("block-cleanup.enabled", true)) {
            return;
        }
        int delaySeconds = plugin.getConfig().getInt("block-cleanup.delay-seconds", 30);
        task = new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();
                for (Map.Entry<Location, Long> entry : new HashMap<>(placedBlocks).entrySet()) {
                    if (now - entry.getValue() >= delaySeconds * 1000L) {
                        Location loc = entry.getKey();
                        World world = loc.getWorld();
                        if (world != null) {
                            Block block = world.getBlockAt(loc);
                            var materials = plugin.getConfig().getStringList("block-cleanup.materials");
                            Material type = block.getType();
                            if (materials.contains(type.name())) {
                                block.setType(Material.AIR);
                            }
                        }
                        placedBlocks.remove(loc);
                    }
                }
            }
        };
        task.runTaskTimer(plugin, 0L, 20L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }
    }

    public void registerPlacedBlock(Block block) {
        if (!plugin.getConfig().getBoolean("block-cleanup.enabled", true)) {
            return;
        }
        var materials = plugin.getConfig().getStringList("block-cleanup.materials");
        if (materials.contains(block.getType().name())) {
            placedBlocks.put(block.getLocation().clone(), System.currentTimeMillis());
        }
    }
}
