package ru.rage.menu;

import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;
import ru.rage.menu.manager.MenuManager;
import ru.rage.menu.command.MenuCommand;
import ru.rage.menu.listener.MenuClickListener;

public class RageMenuPlugin extends JavaPlugin {

    private static RageMenuPlugin instance;
    private MenuManager menuManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveResource("menus/duels.yml", false);
        menuManager = new MenuManager(this);
        menuManager.loadMenus();
        getCommand("menu").setExecutor(new MenuCommand(this));
        getServer().getPluginManager().registerEvents(new MenuClickListener(this), this);
        getLogger().info("RageMenu enabled");
    }

    @Override
    public void onDisable() {
        menuManager.clearAll();
        instance = null;
        getLogger().info("RageMenu disabled");
    }

    public static RageMenuPlugin getInstance() {
        return instance;
    }

    public MenuManager getMenuManager() {
        return menuManager;
    }
}
