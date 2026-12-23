package ru.rage.core.utils;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class InventorySerializer {

    private static final Logger LOGGER = Logger.getLogger(InventorySerializer.class.getName());

    private InventorySerializer() {
    }

    public String serialize(ItemStack[] contents) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             BukkitObjectOutputStream boos = new BukkitObjectOutputStream(baos)) {
            boos.writeInt(contents.length);
            for (ItemStack item : contents) {
                boos.writeObject(item);
            }
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to serialize inventory", e);
            return "";
        }
    }

    public ItemStack[] deserialize(String base64) {
        if (base64 == null || base64.isEmpty()) {
            return new ItemStack[0];
        }
        try (ByteArrayInputStream bais = new ByteArrayInputStream(Base64.getDecoder().decode(base64));
             BukkitObjectInputStream bois = new BukkitObjectInputStream(bais)) {
            int length = bois.readInt();
            ItemStack[] contents = new ItemStack[length];
            for (int i = 0; i < length; i++) {
                contents[i] = (ItemStack) bois.readObject();
            }
            return contents;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to deserialize inventory", e);
            return new ItemStack[0];
        }
    }

    public void clearCache() {
        // No cache held; kept for API symmetry.
    }
}
