package ru.rage.hub;

import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;
import ru.rage.hub.listener.HubListener;
import ru.rage.hub.manager.SpawnManager;
import ru.rage.hub.command.HubCommand;

public class RageHubPlugin extends JavaPlugin {

    private static RageHubPlugin instance;
    private SpawnManager spawnManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        spawnManager = new SpawnManager(this);
        getServer().getPluginManager().registerEvents(new HubListener(this), this);
        getCommand("hub").setExecutor(new HubCommand(this));
        getLogger().info("RageHub enabled");
    }

    @Override
    public void onDisable() {
        instance = null;
        getLogger().info("RageHub disabled");
    }

    public static RageHubPlugin getInstance() {
        return instance;
    }

    public SpawnManager getSpawnManager() {
        return spawnManager;
    }
}
