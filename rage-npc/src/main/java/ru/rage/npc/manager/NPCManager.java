package ru.rage.npc.manager;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import ru.rage.core.utils.MiniMessageUtil;
import ru.rage.npc.RageNPCPlugin;
import ru.rage.npc.model.NPC;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NPCManager {

    private final RageNPCPlugin plugin;
    private final Map<String, NPC> npcs = new HashMap<>();
    private final Map<String, org.bukkit.entity.Entity> entities = new HashMap<>();

    public NPCManager(RageNPCPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        // NPcs are persisted via commands; extend with file loading if needed.
    }

    public NPC create(String id, String skinName, Location location, String command) {
        if (npcs.containsKey(id)) {
            return null;
        }
        NPC npc = new NPC(id, skinName, location, command);
        npcs.put(id, npc);
        spawn(npc);
        return npc;
    }

    public void spawn(NPC npc) {
        World world = plugin.getServer().getWorld(npc.getWorld());
        if (world == null) {
            return;
        }
        Location loc = new Location(world, npc.getX(), npc.getY(), npc.getZ());
        org.bukkit.entity.Entity entity = world.spawnEntity(loc, EntityType.PLAYER);
        entity.setAI(false);
        entity.setGravity(false);
        entity.setCollidable(false);
        entity.setSilent(true);
        entity.setMarker(true);
        entity.setCustomName(npc.getDisplayName());
        entity.setCustomNameVisible(true);
        entity.setRemoveWhenFarAway(false);
        npc.setEntityUuid(entity.getUniqueId());
        entities.put(npc.getId(), entity);

        // Name tag above NPC
        TextDisplay tag = world.spawn(loc.add(0, npc.getEyeHeight() == 0 ? 2.5 : 0, 0), TextDisplay.class);
        tag.text(npc.getDisplayName());
        tag.billboard(TextDisplay.Billboard.CENTER);
        tag.setBackgroundColor(0);
        tag.setBrightness(new org.bukkit.entity.TextDisplay.Brightness(15, 15));
        tag.setSeeThrough(true);
        tag.setShadowless(true);
        tag.setMarker(true);
        tag.setGravity(false);
        tag.setCollidable(false);
        npc.setNameTag(tag);
    }

    public NPC get(String id) {
        return npcs.get(id);
    }

    public void setName(String id, String name) {
        NPC npc = npcs.get(id);
        if (npc == null) {
            return;
        }
        npc.setDisplayName(MiniMessage.miniMessage().deserialize(name));
        org.bukkit.entity.Entity entity = entities.get(id);
        if (entity != null) {
            entity.setCustomName(npc.getDisplayName());
        }
        TextDisplay tag = npc.getNameTag();
        if (tag != null) {
            tag.text(npc.getDisplayName());
        }
    }

    public void setCommand(String id, String command) {
        NPC npc = npcs.get(id);
        if (npc != null) {
            npc.setCommand(command);
        }
    }

    public void moveHere(String id, Location location) {
        NPC npc = npcs.get(id);
        if (npc == null) {
            return;
        }
        org.bukkit.entity.Entity entity = entities.remove(id);
        if (entity != null) {
            entity.remove();
        }
        TextDisplay tag = npc.getNameTag();
        if (tag != null) {
            tag.remove();
        }
        npc.setNameTag(null);
        npc.setEntityUuid(null);
        // Rebuild location-based NPC; spawn at new location
        Location old = npc.getLocation();
        // NPC location is immutable final; we spawn a fresh entity at new location and keep id.
        spawnAt(npc, location);
    }

    private void spawnAt(NPC npc, Location location) {
        World world = plugin.getServer().getWorld(location.getWorld().getName());
        if (world == null) {
            return;
        }
        org.bukkit.entity.Entity entity = world.spawnEntity(location, EntityType.PLAYER);
        entity.setAI(false);
        entity.setGravity(false);
        entity.setCollidable(false);
        entity.setSilent(true);
        entity.setMarker(true);
        entity.setCustomName(npc.getDisplayName());
        entity.setCustomNameVisible(true);
        entity.setRemoveWhenFarAway(false);
        npc.setEntityUuid(entity.getUniqueId());
        entities.put(npc.getId(), entity);
        TextDisplay tag = world.spawn(location.add(0, 2.5, 0), TextDisplay.class);
        tag.text(npc.getDisplayName());
        tag.billboard(TextDisplay.Billboard.CENTER);
        tag.setBackgroundColor(0);
        tag.setBrightness(new org.bukkit.entity.TextDisplay.Brightness(15, 15));
        tag.setSeeThrough(true);
        tag.setShadowless(true);
        tag.setMarker(true);
        tag.setGravity(false);
        tag.setCollidable(false);
        npc.setNameTag(tag);
    }

    public void delete(String id) {
        NPC npc = npcs.remove(id);
        if (npc == null) {
            return;
        }
        org.bukkit.entity.Entity entity = entities.remove(id);
        if (entity != null) {
            entity.remove();
        }
        TextDisplay tag = npc.getNameTag();
        if (tag != null) {
            tag.remove();
        }
    }

    public void removeAll() {
        for (String id : new java.util.HashSet<>(npcs.keySet())) {
            delete(id);
        }
    }

    public Map<String, NPC> getAll() {
        return npcs;
    }
}
