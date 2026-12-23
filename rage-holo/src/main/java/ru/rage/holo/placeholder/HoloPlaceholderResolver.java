package ru.rage.holo.placeholder;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import ru.rage.holo.RageHoloPlugin;
import ru.rage.stats.RageStatsPlugin;
import ru.rage.stats.placeholder.PlaceholderManager;

public class HoloPlaceholderResolver {

    private final RageHoloPlugin plugin;
    private final PlaceholderManager statsManager;

    public HoloPlaceholderResolver(RageHoloPlugin plugin) {
        this.plugin = plugin;
        RageStatsPlugin stats = RageStatsPlugin.getInstance();
        this.statsManager = stats != null ? stats.getPlaceholderManager() : null;
    }

    public Component resolve(String text, Player viewer) {
        if (text == null) {
            return Component.empty();
        }
        String resolved = text;
        if (statsManager != null && viewer != null) {
            resolved = statsManager.replace(viewer, resolved);
        }
        return MiniMessage.miniMessage().deserialize(resolved);
    }
}
