package ru.rage.core.api;

import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.utils.InventorySerializer;

public class RageAPI {

    private final JavaPlugin plugin;
    private final InventorySerializer inventorySerializer;

    public RageAPI(JavaPlugin plugin) {
        this.plugin = plugin;
        this.inventorySerializer = new InventorySerializer();
    }

    public void register() {
        // Central registration hook. Other modules obtain this API via RageCorePlugin.getAPI().
    }

    public void shutdown() {
        inventorySerializer.clearCache();
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }

    public InventorySerializer getInventorySerializer() {
        return inventorySerializer;
    }
}
