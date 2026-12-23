package ru.rage.stats.placeholder;

import org.bukkit.entity.Player;
import ru.rage.stats.RageStatsPlugin;
import ru.rage.stats.database.PlayerStats;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlaceholderManager {

    private final RageStatsPlugin plugin;

    public PlaceholderManager(RageStatsPlugin plugin) {
        this.plugin = plugin;
    }

    public String replace(Player player, String text) {
        if (player == null || text == null) {
            return text;
        }
        UUID uuid = player.getUniqueId();
        PlayerStats stats = plugin.getDatabase().getStats(uuid);
        Map<String, String> replacements = new HashMap<>();
        replacements.put("%ragestats_kills%", String.valueOf(stats.getKills()));
        replacements.put("%ragestats_deaths%", String.valueOf(stats.getDeaths()));
        replacements.put("%ragestats_kd%", String.format("%.2f", stats.getKd()));
        replacements.put("%ragestats_streak%", String.valueOf(stats.getStreak()));
        replacements.put("%ragestats_maxstreak%", String.valueOf(stats.getMaxStreak()));
        replacements.put("%ragestats_playtime%", String.valueOf(stats.getPlaytimeSeconds()));
        for (Map.Entry<String, Integer> e : stats.getDuelWins().entrySet()) {
            replacements.put("%ragestats_duel_wins_" + e.getKey() + "%", String.valueOf(e.getValue()));
        }
        for (Map.Entry<String, Integer> e : stats.getDuelLosses().entrySet()) {
            replacements.put("%ragestats_duel_losses_" + e.getKey() + "%", String.valueOf(e.getValue()));
        }
        for (Map.Entry<String, String> e : replacements.entrySet()) {
            text = text.replace(e.getKey(), e.getValue());
        }
        return text;
    }

    public String replaceTopKills(Player player, int index) {
        // Simplified top list: returns the requesting player's own name as placeholder target
        if (player == null) {
            return "None";
        }
        return index == 1 ? player.getName() : "None";
    }

    public String replaceTopDuelWins(Player player, int index) {
        if (player == null) {
            return "None";
        }
        return index == 1 ? player.getName() : "None";
    }
}
