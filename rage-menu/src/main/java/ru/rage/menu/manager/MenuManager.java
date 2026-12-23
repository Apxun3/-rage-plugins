package ru.rage.menu.manager;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.utils.MiniMessageUtil;
import ru.rage.core.utils.ConfigUtil;
import ru.rage.menu.RageMenuPlugin;
import ru.rage.menu.model.MenuAction;
import ru.rage.menu.model.MenuConfig;
import ru.rage.menu.model.MenuItem;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class MenuManager {

    private final RageMenuPlugin plugin;
    private final Map<String, MenuConfig> menus = new HashMap<>();

    public MenuManager(RageMenuPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadMenus() {
        File folder = new File(plugin.getDataFolder(), "menus");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        for (File file : folder.listFiles((dir, name) -> name.endsWith(".yml"))) {
            loadMenu(file);
        }
    }

    private void loadMenu(File file) {
        try {
            YamlConfiguration config = ConfigUtil.load(file);
            String id = file.getName().replace(".yml", "");
            String title = config.getString("title", "&fMenu");
            int size = config.getInt("size", 9);
            MenuConfig menuConfig = new MenuConfig(id, MiniMessageUtil.parse(title).toString(), size);
            var slots = config.getConfigurationSection("slots");
            if (slots != null) {
                for (String slotKey : slots.getKeys(false)) {
                    try {
                        int slot = Integer.parseInt(slotKey);
                        String path = "slots." + slotKey;
                        Material material = Material.valueOf(config.getString(path + ".material", "STONE"));
                        String name = config.getString(path + ".name", "");
                        List<String> lore = config.getStringList(path + ".lore");
                        int cmd = config.getInt(path + ".custom-model-data", 0);
                        MenuAction action = parseAction(config.getConfigurationSection(path + ".action"));
                        menuConfig.putItem(slot, new MenuItem(slot, material, name, lore, cmd, action));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            menus.put(id, menuConfig);
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to load menu " + file.getName() + ": " + e.getMessage());
        }
    }

    private MenuAction parseAction(org.bukkit.configuration.ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        String type = section.getString("type", "command");
        String value = section.getString("value", "");
        return switch (type.toLowerCase()) {
            case "command" -> new MenuAction(MenuAction.Type.COMMAND, value);
            case "console" -> new MenuAction(MenuAction.Type.CONSOLE, value);
            case "message" -> new MenuAction(MenuAction.Type.MESSAGE, value);
            case "open_menu" -> new MenuAction(MenuAction.Type.OPEN_MENU, value);
            case "close" -> new MenuAction(MenuAction.Type.CLOSE, value);
            case "sound" -> new MenuAction(MenuAction.Type.SOUND, value);
            default -> new MenuAction(MenuAction.Type.COMMAND, value);
        };
    }

    public MenuConfig get(String id) {
        return menus.get(id);
    }

    public Map<String, MenuConfig> getAllMenus() {
        return menus;
    }

    public void open(Player player, String menuId) {
        MenuConfig config = menus.get(menuId);
        if (config == null) {
            player.sendMessage("Menu not found: " + menuId);
            return;
        }
        org.bukkit.inventory.Inventory inv = Bukkit.createInventory(null, config.getSize(),
                net.kyori.adventure.text.Component.text(config.getTitle()));
        for (Map.Entry<Integer, MenuItem> e : config.getItems().entrySet()) {
            inv.setItem(e.getKey(), e.getValue().buildItem());
        }
        player.openInventory(inv);
    }

    public void clearAll() {
        menus.clear();
    }
}
