package ru.rage.holo.manager;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.TextDisplay;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.utils.MiniMessageUtil;
import ru.rage.holo.RageHoloPlugin;
import ru.rage.holo.model.Hologram;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HologramManager {

    private final RageHoloPlugin plugin;
    private final Map<String, Hologram> holograms = new HashMap<>();
    private final Map<String, TextDisplay> displays = new HashMap<>();

    public HologramManager(RageHoloPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        // Holograms are created via commands; config persistence can be extended here.
    }

    public void create(String id, Location location, String text) {
        if (holograms.containsKey(id)) {
            return;
        }
        Hologram holo = new Hologram(id, location.getX(), location.getY(), location.getZ(), location.getWorld().getName());
        String[] lines = text.split("\\n");
        for (String line : lines) {
            holo.addLine(MiniMessageUtil.parse(line));
        }
        holograms.put(id, holo);
        spawnDisplay(holo);
    }

    public void addLine(String id, String text) {
        Hologram holo = holograms.get(id);
        if (holo == null) {
            return;
        }
        holo.addLine(MiniMessageUtil.parse(text));
        updateDisplay(id);
    }

    public void setLine(String id, int lineIndex, String text) {
        Hologram holo = holograms.get(id);
        if (holo == null || lineIndex < 0 || lineIndex >= holo.getLines().size()) {
            return;
        }
        holo.setLine(lineIndex, MiniMessageUtil.parse(text));
        updateDisplay(id);
    }

    public void moveHere(String id, Location location) {
        Hologram holo = holograms.get(id);
        if (holo == null) {
            return;
        }
        holo.setX(location.getX());
        holo.setY(location.getY());
        holo.setZ(location.getZ());
        holo.setWorld(location.getWorld().getName());
        updateDisplay(id);
    }

    public void delete(String id) {
        TextDisplay display = displays.remove(id);
        if (display != null) {
            display.remove();
        }
        holograms.remove(id);
    }

    public Hologram get(String id) {
        return holograms.get(id);
    }

    public void updateDisplay(String id) {
        Hologram holo = holograms.get(id);
        if (holo == null) {
            return;
        }
        TextDisplay old = displays.remove(id);
        if (old != null) {
            old.remove();
        }
        spawnDisplay(holo);
    }

    private void spawnDisplay(Hologram holo) {
        World world = plugin.getServer().getWorld(holo.getWorld());
        if (world == null) {
            return;
        }
        Location loc = new Location(world, holo.getX(), holo.getY(), holo.getZ());
        TextDisplay display = world.spawn(loc, TextDisplay.class);
        display.text(holo.getLines().isEmpty() ? Component.empty() : holo.getLines().get(0));
        // TextDisplay supports single line via text(); additional lines require line separators handled by Adventure.
        // For multiple lines we join with newline in a single text component.
        if (holo.getLines().size() > 1) {
            StringBuilder sb = new StringBuilder();
            for (Component c : holo.getLines()) {
                sb.append(net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(c)).append("\n");
            }
            display.text(net.kyori.adventure.text.Component.text(sb.toString()));
        }
        switch (holo.getBillboard()) {
            case "FIXED" -> display.billboard(TextDisplay.Billboard.FIXED);
            case "CENTER" -> display.billboard(TextDisplay.Billboard.CENTER);
            case "VERTICAL" -> display.billboard(TextDisplay.Billboard.VERTICAL);
            case "HORIZONTAL" -> display.billboard(TextDisplay.Billboard.HORIZONTAL);
            default -> display.billboard(TextDisplay.Billboard.FIXED);
        }
        display.setBackgroundColor(0);
        display.setBrightness(new org.bukkit.entity.TextDisplay.Brightness(15, 15));
        display.setSeeThrough(true);
        display.setShadowless(true);
        displays.put(holo.getId(), display);
    }

    public void clearAll() {
        for (TextDisplay d : displays.values()) {
            d.remove();
        }
        displays.clear();
        holograms.clear();
    }
}
