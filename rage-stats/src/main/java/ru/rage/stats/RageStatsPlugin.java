package ru.rage.stats;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;
import ru.rage.stats.database.StatsDatabase;
import ru.rage.stats.placeholder.PlaceholderManager;
import ru.rage.stats.papi.StatsPlaceholderExpansion;

public class RageStatsPlugin extends JavaPlugin {

    private static RageStatsPlugin instance;
    private StatsDatabase database;
    private PlaceholderManager placeholderManager;
    private StatsPlaceholderExpansion papiExpansion;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        database = new StatsDatabase(this);
        database.initialize();
        placeholderManager = new PlaceholderManager(this);
        papiExpansion = new StatsPlaceholderExpansion(this);
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            papiExpansion.register();
            getLogger().info("PlaceholderAPI integration enabled");
        }
        getLogger().info("RageStats enabled");
    }

    @Override
    public void onDisable() {
        if (papiExpansion != null) {
            papiExpansion.unregister();
        }
        if (database != null) {
            database.close();
        }
        instance = null;
        getLogger().info("RageStats disabled");
    }

    public static RageStatsPlugin getInstance() {
        return instance;
    }

    public StatsDatabase getDatabase() {
        return database;
    }

    public PlaceholderManager getPlaceholderManager() {
        return placeholderManager;
    }

    public Component format(String template) {
        return MiniMessage.miniMessage().deserialize(template);
    }
}
