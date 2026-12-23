package ru.rage.holo;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;
import ru.rage.holo.command.HoloCommand;
import ru.rage.holo.manager.HologramManager;
import ru.rage.holo.placeholder.HoloPlaceholderResolver;

public class RageHoloPlugin extends JavaPlugin {

    private static RageHoloPlugin instance;
    private HologramManager manager;
    private HoloPlaceholderResolver placeholderResolver;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        manager = new HologramManager(this);
        placeholderResolver = new HoloPlaceholderResolver(this);
        manager.loadAll();
        getCommand("rholo").setExecutor(new HoloCommand(this));
        getLogger().info("RageHolo enabled");
    }

    @Override
    public void onDisable() {
        manager.clearAll();
        instance = null;
        getLogger().info("RageHolo disabled");
    }

    public static RageHoloPlugin getInstance() {
        return instance;
    }

    public HologramManager getManager() {
        return manager;
    }

    public HoloPlaceholderResolver getPlaceholderResolver() {
        return placeholderResolver;
    }

    public Component parse(String text) {
        return MiniMessage.miniMessage().deserialize(text);
    }
}
