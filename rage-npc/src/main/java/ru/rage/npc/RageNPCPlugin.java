package ru.rage.npc;

import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.api.RageAPI;
import ru.rage.npc.command.NPCCommand;
import ru.rage.npc.manager.NPCManager;
import ru.rage.npc.listener.NPCClickListener;
import ru.rage.npc.listener.NPCLookListener;

public class RageNPCPlugin extends JavaPlugin {

    private static RageNPCPlugin instance;
    private NPCManager npcManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        npcManager = new NPCManager(this);
        npcManager.loadAll();
        getCommand("rnpc").setExecutor(new NPCCommand(this));
        getServer().getPluginManager().registerEvents(new NPCClickListener(this), this);
        getServer().getPluginManager().registerEvents(new NPCLookListener(this), this);
        getLogger().info("RageNPC enabled");
    }

    @Override
    public void onDisable() {
        npcManager.removeAll();
        instance = null;
        getLogger().info("RageNPC disabled");
    }

    public static RageNPCPlugin getInstance() {
        return instance;
    }

    public NPCManager getNpcManager() {
        return npcManager;
    }
}
