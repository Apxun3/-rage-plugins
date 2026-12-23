package ru.rage.duels.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class BotConfig {

    private final String id;
    private final String name;
    private double killAuraRange = 4.0;
    private int aps = 10;
    private int fov = 120;
    private int velocityPercent = 50;
    private int autoTotemDelay = 10;
    private boolean targetStrafe = true;
    private double strafeSpeed = 0.5;
    private double speedMultiplier = 1.0;
    private final Map<String, Object> extra = new LinkedHashMap<>();

    public BotConfig(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getKillAuraRange() {
        return killAuraRange;
    }

    public void setKillAuraRange(double killAuraRange) {
        this.killAuraRange = killAuraRange;
    }

    public int getAps() {
        return aps;
    }

    public void setAps(int aps) {
        this.aps = aps;
    }

    public int getFov() {
        return fov;
    }

    public void setFov(int fov) {
        this.fov = fov;
    }

    public int getVelocityPercent() {
        return velocityPercent;
    }

    public void setVelocityPercent(int velocityPercent) {
        this.velocityPercent = velocityPercent;
    }

    public int getAutoTotemDelay() {
        return autoTotemDelay;
    }

    public void setAutoTotemDelay(int autoTotemDelay) {
        this.autoTotemDelay = autoTotemDelay;
    }

    public boolean isTargetStrafe() {
        return targetStrafe;
    }

    public void setTargetStrafe(boolean targetStrafe) {
        this.targetStrafe = targetStrafe;
    }

    public double getStrafeSpeed() {
        return strafeSpeed;
    }

    public void setStrafeSpeed(double strafeSpeed) {
        this.strafeSpeed = strafeSpeed;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public void setSpeedMultiplier(double speedMultiplier) {
        this.speedMultiplier = speedMultiplier;
    }

    public Map<String, Object> getExtra() {
        return extra;
    }
}
