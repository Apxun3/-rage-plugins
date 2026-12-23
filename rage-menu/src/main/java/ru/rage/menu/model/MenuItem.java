package ru.rage.menu.model;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;

public class MenuItem {

    private final int slot;
    private final Material material;
    private final String name;
    private final List<String> lore;
    private final int customModelData;
    private final MenuAction action;

    public MenuItem(int slot, Material material, String name, List<String> lore, int customModelData, MenuAction action) {
        this.slot = slot;
        this.material = material;
        this.name = name;
        this.lore = lore;
        this.customModelData = customModelData;
        this.action = action;
    }

    public int getSlot() {
        return slot;
    }

    public ItemStack buildItem() {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        if (name != null && !name.isEmpty()) {
            meta.displayName(MiniMessage.miniMessage().deserialize(name));
        }
        if (lore != null && !lore.isEmpty()) {
            List<Component> loreComponents = new ArrayList<>();
            for (String line : lore) {
                loreComponents.add(MiniMessage.miniMessage().deserialize(line));
            }
            meta.lore(loreComponents);
        }
        if (customModelData > 0) {
            meta.setCustomModelData(customModelData);
        }
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE);
        item.setItemMeta(meta);
        return item;
    }

    public MenuAction getAction() {
        return action;
    }
}
