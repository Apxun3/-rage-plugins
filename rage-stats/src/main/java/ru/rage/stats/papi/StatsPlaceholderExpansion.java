package ru.rage.stats.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.stats.RageStatsPlugin;
import ru.rage.stats.placeholder.PlaceholderManager;

public class StatsPlaceholderExpansion extends PlaceholderExpansion {

    private final RageStatsPlugin plugin;
    private final PlaceholderManager manager;

    public StatsPlaceholderExpansion(RageStatsPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getPlaceholderManager();
    }

    @Override
    public String getIdentifier() {
        return "ragestats";
    }

    @Override
    public String getAuthor() {
        return "RAGE Clan";
    }

    @Override
    public String getVersion() {
        return "1.21.4";
    }

    @Override
    public String onPlaceholderRequest(Player player, String params) {
        if (player == null) {
            return "";
        }
        if (params.equals("kills")) {
            return String.valueOf(plugin.getDatabase().getStats(player.getUniqueId()).getKills());
        }
        if (params.equals("deaths")) {
            return String.valueOf(plugin.getDatabase().getStats(player.getUniqueId()).getDeaths());
        }
        if (params.equals("kd")) {
            return String.format("%.2f", plugin.getDatabase().getStats(player.getUniqueId()).getKd());
        }
        if (params.equals("streak")) {
            return String.valueOf(plugin.getDatabase().getStats(player.getUniqueId()).getStreak());
        }
        if (params.equals("maxstreak")) {
            return String.valueOf(plugin.getDatabase().getStats(player.getUniqueId()).getMaxStreak());
        }
        if (params.equals("playtime")) {
            return String.valueOf(plugin.getDatabase().getStats(player.getUniqueId()).getPlaytimeSeconds());
        }
        if (params.startsWith("duel_wins_")) {
            String id = params.substring("duel_wins_".length());
            return String.valueOf(plugin.getDatabase().getStats(player.getUniqueId()).getDuelWins(id));
        }
        if (params.startsWith("duel_losses_")) {
            String id = params.substring("duel_losses_".length());
            return String.valueOf(plugin.getDatabase().getStats(player.getUniqueId()).getDuelLosses(id));
        }
        if (params.startsWith("top_kills_")) {
            try {
                int index = Integer.parseInt(params.substring("top_kills_".length()));
                return manager.replaceTopKills(player, index);
            } catch (NumberFormatException e) {
                return "None";
            }
        }
        if (params.startsWith("top_duel_wins_")) {
            try {
                int index = Integer.parseInt(params.substring("top_duel_wins_".length()));
                return manager.replaceTopDuelWins(player, index);
            } catch (NumberFormatException e) {
                return "None";
            }
        }
        return null;
    }
}
