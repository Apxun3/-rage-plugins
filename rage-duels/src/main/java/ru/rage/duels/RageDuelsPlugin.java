package ru.rage.duels;

import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;
import ru.rage.duels.manager.BotConfigManager;
import ru.rage.duels.manager.DuelManager;
import ru.rage.duels.command.DuelsCommand;
import ru.rage.duels.listener.DuelListener;

public class RageDuelsPlugin extends JavaPlugin {

    private static RageDuelsPlugin instance;
    private DuelManager duelManager;
    private BotConfigManager botConfigManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveResource("bot-configs/example.yml", false);
        botConfigManager = new BotConfigManager(this);
        botConfigManager.loadConfigs();
        duelManager = new DuelManager(this);
        getCommand("duels").setExecutor(new DuelsCommand(this));
        getServer().getPluginManager().registerEvents(new DuelListener(this), this);
        getLogger().info("RageDuels enabled");
    }

    @Override
    public void onDisable() {
        duelManager.endAll();
        instance = null;
        getLogger().info("RageDuels disabled");
    }

    public static RageDuelsPlugin getInstance() {
        return instance;
    }

    public DuelManager getDuelManager() {
        return duelManager;
    }

    public BotConfigManager getBotConfigManager() {
        return botConfigManager;
    }
}
