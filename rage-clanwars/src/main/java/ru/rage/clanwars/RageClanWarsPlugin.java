package ru.rage.clanwars;

import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;
import ru.rage.clanwars.manager.SquadManager;
import ru.rage.clanwars.manager.KothManager;
import ru.rage.clanwars.command.SquadCommand;
import ru.rage.clanwars.listener.ClanWarsListener;

public class RageClanWarsPlugin extends JavaPlugin {

    private static RageClanWarsPlugin instance;
    private SquadManager squadManager;
    private KothManager kothManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        squadManager = new SquadManager(this);
        kothManager = new KothManager(this);
        kothManager.start();
        getCommand("squad").setExecutor(new SquadCommand(this));
        getServer().getPluginManager().registerEvents(new ClanWarsListener(this), this);
        getLogger().info("RageClanWars enabled");
    }

    @Override
    public void onDisable() {
        kothManager.stop();
        instance = null;
        getLogger().info("RageClanWars disabled");
    }

    public static RageClanWarsPlugin getInstance() {
        return instance;
    }

    public SquadManager getSquadManager() {
        return squadManager;
    }

    public KothManager getKothManager() {
        return kothManager;
    }
}
