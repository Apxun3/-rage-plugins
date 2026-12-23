package ru.rage.clanwars.manager;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.clanwars.RageClanWarsPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

public class SquadManager {

    private final RageClanWarsPlugin plugin;
    private final Map<UUID, Squad> squads = new HashMap<>();
    private final Map<UUID, UUID> playerSquad = new HashMap<>();
    private final Map<UUID, UUID> invites = new HashMap<>();

    public SquadManager(RageClanWarsPlugin plugin) {
        this.plugin = plugin;
    }

    public void create(Player leader, String name) {
        UUID uuid = leader.getUniqueId();
        if (playerSquad.containsKey(uuid)) {
            leader.sendMessage(MiniMessage.miniMessage().deserialize("<red>Вы уже в отряде.</red>"));
            return;
        }
        Squad squad = new Squad(name, leader);
        squads.put(squad.getId(), squad);
        playerSquad.put(uuid, squad.getId());
        squad.addMember(uuid);
        leader.sendMessage(MiniMessage.miniMessage().deserialize("<green>Отряд <aqua>" + name + "</green> создан.</green>"));
    }

    public void invite(Player leader, Player target) {
        UUID leaderUuid = leader.getUniqueId();
        UUID targetUuid = target.getUniqueId();
        Squad squad = getSquad(leader);
        if (squad == null || !squad.isLeader(leaderUuid)) {
            leader.sendMessage(MiniMessage.miniMessage().deserialize("<red>Вы не лидер отряда.</red>"));
            return;
        }
        if (playerSquad.containsKey(targetUuid)) {
            leader.sendMessage(MiniMessage.miniMessage().deserialize("<red>Игрок уже в отряде.</red>"));
            return;
        }
        invites.put(targetUuid, leaderUuid);
        target.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Приглашение в отряд от <aqua>" + leader.getName() + "</yellow>."));
        leader.sendMessage(MiniMessage.miniMessage().deserialize("<green>Приглашение отправлено <aqua>" + target.getName() + "</green>."));
    }

    public void accept(Player player) {
        UUID uuid = player.getUniqueId();
        UUID leaderUuid = invites.remove(uuid);
        if (leaderUuid == null) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Нет активного приглашения.</red>"));
            return;
        }
        Squad squad = squads.get(leaderUuid != null ? findSquadIdByLeader(leaderUuid) : null);
        if (squad == null) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Отряд не найден.</red>"));
            return;
        }
        squad.addMember(uuid);
        playerSquad.put(uuid, squad.getId());
        player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Вы присоединились к отряду <aqua>" + squad.getName() + "</green>."));
    }

    public void leave(Player player) {
        UUID uuid = player.getUniqueId();
        UUID squadId = playerSquad.remove(uuid);
        if (squadId == null) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Вы не в отряде.</red>"));
            return;
        }
        Squad squad = squads.get(squadId);
        if (squad != null) {
            squad.removeMember(uuid);
            if (squad.getMembers().isEmpty()) {
                squads.remove(squadId);
            } else if (squad.getLeaderId().equals(uuid)) {
                // Transfer leadership
                UUID newLeader = squad.getMembers().iterator().next();
                squad.setLeader(newLeader);
                Player nl = plugin.getServer().getPlayer(newLeader);
                if (nl != null) {
                    nl.sendMessage(MiniMessage.miniMessage().deserialize("<green>Вы стали лидером отряда.</green>"));
                }
            }
        }
        player.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Вы покинули отряд.</yellow>"));
    }

    public Squad getSquad(Player player) {
        UUID squadId = playerSquad.get(player.getUniqueId());
        return squadId != null ? squads.get(squadId) : null;
    }

    public boolean isInSameSquad(Player a, Player b) {
        UUID sa = playerSquad.get(a.getUniqueId());
        UUID sb = playerSquad.get(b.getUniqueId());
        return sa != null && sa.equals(sb);
    }

    private UUID findSquadIdByLeader(UUID leaderUuid) {
        for (var entry : squads.entrySet()) {
            if (entry.getValue().getLeaderId().equals(leaderUuid)) {
                return entry.getKey();
            }
        }
        return null;
    }
}

class Squad {

    private final UUID id;
    private final String name;
    private UUID leaderId;
    private final Set<UUID> members = new HashSet<>();

    Squad(String name, org.bukkit.entity.Player leader) {
        this.id = java.util.UUID.randomUUID();
        this.name = name;
        this.leaderId = leader.getUniqueId();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UUID getLeaderId() {
        return leaderId;
    }

    public void setLeader(UUID leaderId) {
        this.leaderId = leaderId;
    }

    public Set<UUID> getMembers() {
        return members;
    }

    public boolean isLeader(UUID uuid) {
        return leaderId.equals(uuid);
    }

    public void addMember(UUID uuid) {
        members.add(uuid);
    }

    public void removeMember(UUID uuid) {
        members.remove(uuid);
    }
}
