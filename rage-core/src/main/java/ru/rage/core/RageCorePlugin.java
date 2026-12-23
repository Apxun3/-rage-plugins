package ru.rage.core;

import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;

public final class RageCorePlugin extends JavaPlugin {

    private static RageCorePlugin instance;
    private RageAPI api;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        api = new RageAPI(this);
        api.register();
        getLogger().info("RageCore enabled");
    }

    @Override
    public void onDisable() {
        if (api != null) {
            api.shutdown();
        }
        instance = null;
        getLogger().info("RageCore disabled");
    }

    public static RageCorePlugin getInstance() {
        return instance;
    }

    public RageAPI getAPI() {
        return api;
    }
}
