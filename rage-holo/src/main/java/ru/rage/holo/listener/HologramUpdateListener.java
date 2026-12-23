package ru.rage.holo.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.rage.holo.RageHoloPlugin;
import ru.rage.holo.manager.HologramManager;

public class HologramUpdateListener implements Listener {

    private final RageHoloPlugin plugin;
    private final HologramManager manager;

    public HologramUpdateListener(RageHoloPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getManager();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // Placeholder refresh could be triggered here for nearby holograms.
    }
}
