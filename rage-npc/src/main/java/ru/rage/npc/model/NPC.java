package ru.rage.npc.model;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import net.kyori.adventure.text.Component;
import java.util.UUID;

public class NPC {

    private final String id;
    private final String skinName;
    private final Location location;
    private final String world;
    private String command;
    private String botConfigId;
    private Component displayName;
    private UUID entityUuid;
    private TextDisplay nameTag;

    public NPC(String id, String skinName, Location location, String command) {
        this.id = id;
        this.skinName = skinName;
        this.location = location;
        this.world = location.getWorld().getName();
        this.command = command;
        this.displayName = Component.text(skinName);
        this.botConfigId = "";
    }

    public String getId() {
        return id;
    }

    public String getSkinName() {
        return skinName;
    }

    public void setSkinName(String skinName) {
        this.skinName = skinName;
    }

    public Location getLocation() {
        return location;
    }

    public String getWorld() {
        return world;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getBotConfigId() {
        return botConfigId;
    }

    public void setBotConfigId(String botConfigId) {
        this.botConfigId = botConfigId;
    }

    public Component getDisplayName() {
        return displayName;
    }

    public void setDisplayName(Component displayName) {
        this.displayName = displayName;
    }

    public UUID getEntityUuid() {
        return entityUuid;
    }

    public void setEntityUuid(UUID entityUuid) {
        this.entityUuid = entityUuid;
    }

    public TextDisplay getNameTag() {
        return nameTag;
    }

    public void setNameTag(TextDisplay nameTag) {
        this.nameTag = nameTag;
    }

    public double getX() {
        return location.getX();
    }

    public double getY() {
        return location.getY();
    }

    public double getZ() {
        return location.getZ();
    }
}
