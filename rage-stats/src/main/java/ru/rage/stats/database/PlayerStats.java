package ru.rage.stats.database;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerStats {

    private final UUID uuid;
    private int kills;
    private int deaths;
    private double kd;
    private int streak;
    private int maxStreak;
    private long playtimeSeconds;
    private final Map<String, Integer> duelWins = new HashMap<>();
    private final Map<String, Integer> duelLosses = new HashMap<>();

    public PlayerStats(UUID uuid) {
        this.uuid = uuid;
    }

    public PlayerStats(UUID uuid, int kills, int deaths, double kd, int streak, int maxStreak,
                       long playtimeSeconds, Map<String, Integer> duelWins, Map<String, Integer> duelLosses) {
        this.uuid = uuid;
        this.kills = kills;
        this.deaths = deaths;
        this.kd = kd;
        this.streak = streak;
        this.maxStreak = maxStreak;
        this.playtimeSeconds = playtimeSeconds;
        if (duelWins != null) this.duelWins.putAll(duelWins);
        if (duelLosses != null) this.duelLosses.putAll(duelLosses);
    }

    public UUID getUuid() {
        return uuid;
    }

    public int getKills() {
        return kills;
    }

    public void incrementKills() {
        this.kills++;
        this.kd = deaths == 0 ? kills : (double) kills / deaths;
    }

    public int getDeaths() {
        return deaths;
    }

    public void incrementDeaths() {
        this.deaths++;
        this.kd = deaths == 0 ? kills : (double) kills / deaths;
    }

    public double getKd() {
        return kd;
    }

    public int getStreak() {
        return streak;
    }

    public void incrementStreak() {
        this.streak++;
        if (streak > maxStreak) {
            this.maxStreak = streak;
        }
    }

    public void resetStreak() {
        this.streak = 0;
    }

    public int getMaxStreak() {
        return maxStreak;
    }

    public long getPlaytimeSeconds() {
        return playtimeSeconds;
    }

    public void setPlaytimeSeconds(long playtimeSeconds) {
        this.playtimeSeconds = playtimeSeconds;
    }

    public Map<String, Integer> getDuelWins() {
        return duelWins;
    }

    public Map<String, Integer> getDuelLosses() {
        return duelLosses;
    }

    public void recordDuel(String botConfigId, boolean won) {
        if (won) {
            duelWins.merge(botConfigId, 1, Integer::sum);
        } else {
            duelLosses.merge(botConfigId, 1, Integer::sum);
        }
    }

    public int getDuelWins(String botConfigId) {
        return duelWins.getOrDefault(botConfigId, 0);
    }

    public int getDuelLosses(String botConfigId) {
        return duelLosses.getOrDefault(botConfigId, 0);
    }
}
