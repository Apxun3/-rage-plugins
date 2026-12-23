package ru.rage.clanwars.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import ru.rage.clanwars.RageClanWarsPlugin;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class ClanWarsListener implements Listener {

    private final RageClanWarsPlugin plugin;

    public ClanWarsListener(RageClanWarsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(PlayerChatEvent event) {
        Player player = event.getPlayer();
        String msg = event.getMessage();
        if (!msg.startsWith("!")) {
            return;
        }
        event.setCancelled(true);
        var squad = plugin.getSquadManager().getSquad(player);
        if (squad == null) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Вы не в отряде.</red>"));
            return;
        }
        String text = msg.substring(1);
        Component formatted = MiniMessage.miniMessage().deserialize(
                "<gradient:#aa00ff:#00ffaa>[Отряд " + squad.getName() + "] " + player.getName() + ":</gradient> <white>" + text + "</white>"
        );
        for (UUID uuid : squad.getMembers()) {
            Player m = player.getServer().getPlayer(uuid);
            if (m != null) {
                m.sendMessage(formatted);
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player a) || !(event.getEntity() instanceof Player b)) {
            return;
        }
        if (plugin.getSquadManager().isInSameSquad(a, b)) {
            event.setCancelled(true);
        }
    }
}
