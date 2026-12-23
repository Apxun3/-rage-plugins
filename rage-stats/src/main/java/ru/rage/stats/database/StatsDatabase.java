package ru.rage.stats.database;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.database.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StatsDatabase {

    private static final Logger LOGGER = Logger.getLogger(StatsDatabase.class.getName());
    private final JavaPlugin plugin;
    private final DatabaseManager manager;
    private final Map<UUID, PlayerStats> cache = new HashMap<>();

    public StatsDatabase(JavaPlugin plugin) {
        this.plugin = plugin;
        String path = plugin.getConfig().getString("storage.sqlite-path", "plugins/RageStats/data/rage_stats.db");
        this.manager = new DatabaseManager(path);
    }

    public void initialize() {
        manager.initialize();
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::saveAll, 1200L, 1200L);
    }

    public void close() {
        saveAll();
        manager.close();
    }

    public PlayerStats getStats(UUID uuid) {
        return cache.computeIfAbsent(uuid, this::loadFromDb);
    }

    public void setStats(UUID uuid, PlayerStats stats) {
        cache.put(uuid, stats);
    }

    public void addKill(UUID killerUUID, UUID victimUUID) {
        if (killerUUID == null || victimUUID == null || killerUUID.equals(victimUUID)) {
            return;
        }
        PlayerStats killer = getStats(killerUUID);
        killer.incrementKills();
        killer.incrementStreak();
        PlayerStats victim = getStats(victimUUID);
        victim.incrementDeaths();
        victim.resetStreak();
    }

    public void recordDuel(UUID playerUUID, String botConfigId, boolean won) {
        if (playerUUID == null || botConfigId == null) {
            return;
        }
        PlayerStats stats = getStats(playerUUID);
        stats.recordDuel(botConfigId, won);
    }

    public void setPlaytime(UUID uuid, long seconds) {
        PlayerStats stats = getStats(uuid);
        stats.setPlaytimeSeconds(seconds);
    }

    public long getPlaytime(UUID uuid) {
        return getStats(uuid).getPlaytimeSeconds();
    }

    private PlayerStats loadFromDb(UUID uuid) {
        try (Connection conn = manager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT kills, deaths, kd, streak, max_streak, playtime_seconds, duel_wins, duel_losses FROM player_stats WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PlayerStats(
                            uuid,
                            rs.getInt("kills"),
                            rs.getInt("deaths"),
                            rs.getDouble("kd"),
                            rs.getInt("streak"),
                            rs.getInt("max_streak"),
                            rs.getLong("playtime_seconds"),
                            deserializeMap(rs.getString("duel_wins")),
                            deserializeMap(rs.getString("duel_losses"))
                    );
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load stats for " + uuid, e);
        }
        return new PlayerStats(uuid);
    }

    private void saveAll() {
        for (Map.Entry<UUID, PlayerStats> entry : cache.entrySet()) {
            saveToDb(entry.getKey(), entry.getValue());
        }
    }

    private void saveToDb(UUID uuid, PlayerStats stats) {
        try (Connection conn = manager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT OR REPLACE INTO player_stats (uuid, kills, deaths, kd, streak, max_streak, playtime_seconds, duel_wins, duel_losses) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, uuid.toString());
            ps.setInt(2, stats.getKills());
            ps.setInt(3, stats.getDeaths());
            ps.setDouble(4, stats.getKd());
            ps.setInt(5, stats.getStreak());
            ps.setInt(6, stats.getMaxStreak());
            ps.setLong(7, stats.getPlaytimeSeconds());
            ps.setString(8, serializeMap(stats.getDuelWins()));
            ps.setString(9, serializeMap(stats.getDuelLosses()));
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to save stats for " + uuid, e);
        }
    }

    private String serializeMap(Map<String, Integer> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (sb.length() > 0) {
                sb.append(";");
            }
            sb.append(e.getKey()).append(":").append(e.getValue());
        }
        return sb.toString();
    }

    private Map<String, Integer> deserializeMap(String s) {
        Map<String, Integer> map = new HashMap<>();
        if (s == null || s.isEmpty()) {
            return map;
        }
        for (String part : s.split(";")) {
            String[] kv = part.split(":");
            if (kv.length == 2) {
                try {
                    map.put(kv[0], Integer.parseInt(kv[1]));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return map;
    }

    public OfflinePlayer getOfflinePlayer(UUID uuid) {
        return Bukkit.getOfflinePlayer(uuid);
    }
}
