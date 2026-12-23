package ru.rage.hub.manager;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.hub.RageHubPlugin;

public class SpawnManager {

    private final RageHubPlugin plugin;
    private Location spawn;

    public SpawnManager(RageHubPlugin plugin) {
        this.plugin = plugin;
        loadSpawn();
    }

    private void loadSpawn() {
        String worldName = plugin.getConfig().getString("spawn.world", "hub");
        double x = plugin.getConfig().getDouble("spawn.x", 0);
        double y = plugin.getConfig().getDouble("spawn.y", 100);
        double z = plugin.getConfig().getDouble("spawn.z", 0);
        World world = plugin.getServer().getWorld(worldName);
        if (world != null) {
            spawn = new Location(world, x, y, z);
        }
    }

    public Location getSpawn() {
        return spawn;
    }

    public void setSpawn(Location location) {
        this.spawn = location;
    }
}
