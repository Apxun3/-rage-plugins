package ru.rage.duels.model;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import ru.rage.duels.manager.BotConfigManager;
import java.util.UUID;

public class DuelSession {

    private final UUID playerUuid;
    private final BotConfig botConfig;
    private final ItemStack[] playerArmorContents;
    private final ItemStack[] playerInventoryContents;
    private boolean active = true;
    private boolean playerWon = false;

    public DuelSession(UUID playerUuid, BotConfig botConfig, ItemStack[] armor, ItemStack[] inventory) {
        this.playerUuid = playerUuid;
        this.botConfig = botConfig;
        this.playerArmorContents = armor;
        this.playerInventoryContents = inventory;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public BotConfig getBotConfig() {
        return botConfig;
    }

    public ItemStack[] getPlayerArmorContents() {
        return playerArmorContents;
    }

    public ItemStack[] getPlayerInventoryContents() {
        return playerInventoryContents;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isPlayerWon() {
        return playerWon;
    }

    public void setPlayerWon(boolean playerWon) {
        this.playerWon = playerWon;
    }
}
