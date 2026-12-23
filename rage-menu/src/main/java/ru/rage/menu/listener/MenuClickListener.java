package ru.rage.menu.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import ru.rage.menu.RageMenuPlugin;
import ru.rage.menu.manager.MenuManager;
import ru.rage.menu.model.MenuAction;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;

public class MenuClickListener implements Listener {

    private final RageMenuPlugin plugin;
    private final MenuManager manager;

    public MenuClickListener(RageMenuPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getMenuManager();
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        ItemStack item = event.getCurrentItem();
        if (item == null || item.getType().isAir()) {
            return;
        }
        // Determine which menu by title; simple approach: match open inventory title against known menus.
        String title = event.getView().title().toString();
        for (var entry : manager.getAllMenus().entrySet()) {
            if (title.equals(entry.getValue().getTitle())) {
                MenuAction action = entry.getValue().getItems().get(event.getSlot()).getAction();
                if (action != null) {
                    event.setCancelled(true);
                    execute(player, action);
                }
                return;
            }
        }
    }

    private void execute(Player player, MenuAction action) {
        switch (action.getType()) {
            case COMMAND -> player.performCommand(action.getValue());
            case CONSOLE -> player.getServer().dispatchCommand(player.getServer().getConsoleSender(), action.getValue());
            case MESSAGE -> player.sendMessage(MiniMessage.miniMessage().deserialize(action.getValue()));
            case OPEN_MENU -> manager.open(player, action.getValue());
            case CLOSE -> player.closeInventory();
            case SOUND -> {
                try {
                    player.playSound(player.getLocation(), Sound.valueOf(action.getValue()), SoundCategory.MASTER, 1f, 1f);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }
}
