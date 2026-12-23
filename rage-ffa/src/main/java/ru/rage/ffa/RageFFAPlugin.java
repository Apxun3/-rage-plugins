package ru.rage.ffa;

import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;
import ru.rage.ffa.listener.FFAListener;
import ru.rage.ffa.manager.BlockCleanupManager;

public class RageFFAPlugin extends JavaPlugin {

    private static RageFFAPlugin instance;
    private BlockCleanupManager blockCleanupManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        blockCleanupManager = new BlockCleanupManager(this);
        blockCleanupManager.start();
        getServer().getPluginManager().registerEvents(new FFAListener(this), this);
        getLogger().info("RageFFA enabled");
    }

    @Override
    public void onDisable() {
        blockCleanupManager.stop();
        instance = null;
        getLogger().info("RageFFA disabled");
    }

    public static RageFFAPlugin getInstance() {
        return instance;
    }

    public BlockCleanupManager getBlockCleanupManager() {
        return blockCleanupManager;
    }
}
