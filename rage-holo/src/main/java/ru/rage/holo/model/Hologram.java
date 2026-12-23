package ru.rage.holo.model;

import net.kyori.adventure.text.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Hologram {

    private final String id;
    private final List<Component> lines = new ArrayList<>();
    private double x;
    private double y;
    private double z;
    private String world;
    private String billboard = "FIXED";

    public Hologram(String id, double x, double y, double z, String world) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.z = z;
        this.world = world;
    }

    public String getId() {
        return id;
    }

    public List<Component> getLines() {
        return lines;
    }

    public void addLine(Component line) {
        lines.add(line);
    }

    public void setLine(int index, Component line) {
        if (index >= 0 && index < lines.size()) {
            lines.set(index, line);
        }
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public String getWorld() {
        return world;
    }

    public void setWorld(String world) {
        this.world = world;
    }

    public String getBillboard() {
        return billboard;
    }

    public void setBillboard(String billboard) {
        this.billboard = billboard;
    }
}
