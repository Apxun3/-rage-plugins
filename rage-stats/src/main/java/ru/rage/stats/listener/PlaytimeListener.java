package ru.rage.stats.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.rage.stats.RageStatsPlugin;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlaytimeListener implements Listener {

    private final RageStatsPlugin plugin;
    private final ConcurrentHashMap<UUID, Long> joinTimes = new ConcurrentHashMap<>();

    public PlaytimeListener(RageStatsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        joinTimes.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        Long join = joinTimes.remove(uuid);
        if (join != null) {
            long played = (System.currentTimeMillis() - join) / 1000;
            long current = plugin.getDatabase().getPlaytime(uuid);
            plugin.getDatabase().setPlaytime(uuid, current + played);
        }
    }
}
