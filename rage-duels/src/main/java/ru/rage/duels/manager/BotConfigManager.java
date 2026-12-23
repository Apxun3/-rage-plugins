package ru.rage.duels.manager;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rage.core.utils.ConfigUtil;
import ru.rage.duels.RageDuelsPlugin;
import ru.rage.duels.model.BotConfig;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class BotConfigManager {

    private final RageDuelsPlugin plugin;
    private final Map<String, BotConfig> configs = new HashMap<>();

    public BotConfigManager(RageDuelsPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfigs() {
        File folder = new File(plugin.getDataFolder(), "bot-configs");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        for (File file : folder.listFiles((dir, name) -> name.endsWith(".yml"))) {
            loadConfig(file);
        }
    }

    private void loadConfig(File file) {
        try {
            YamlConfiguration config = ConfigUtil.load(file);
            String id = config.getString("id", file.getName().replace(".yml", ""));
            String name = config.getString("name", id);
            BotConfig botConfig = new BotConfig(id, name);
            botConfig.setKillAuraRange(config.getDouble("kill-aura-range", 4.0));
            botConfig.setAps(config.getInt("aps", 10));
            botConfig.setFov(config.getInt("fov", 120));
            botConfig.setVelocityPercent(config.getInt("velocity-percent", 50));
            botConfig.setAutoTotemDelay(config.getInt("auto-totem-delay", 10));
            botConfig.setTargetStrafe(config.getBoolean("target-strafe", true));
            botConfig.setStrafeSpeed(config.getDouble("strafe-speed", 0.5));
            botConfig.setSpeedMultiplier(config.getDouble("speed-multiplier", 1.0));
            configs.put(id, botConfig);
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to load bot config " + file.getName() + ": " + e.getMessage());
        }
    }

    public BotConfig get(String id) {
        return configs.get(id);
    }

    public Map<String, BotConfig> getAll() {
        return configs;
    }

    public void save(BotConfig botConfig) {
        File folder = new File(plugin.getDataFolder(), "bot-configs");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        File file = new File(folder, botConfig.getId() + ".yml");
        try {
            YamlConfiguration config = ConfigUtil.load(file);
            config.set("id", botConfig.getId());
            config.set("name", botConfig.getName());
            config.set("kill-aura-range", botConfig.getKillAuraRange());
            config.set("aps", botConfig.getAps());
            config.set("fov", botConfig.getFov());
            config.set("velocity-percent", botConfig.getVelocityPercent());
            config.set("auto-totem-delay", botConfig.getAutoTotemDelay());
            config.set("target-strafe", botConfig.isTargetStrafe());
            config.set("strafe-speed", botConfig.getStrafeSpeed());
            config.set("speed-multiplier", botConfig.getSpeedMultiplier());
            ConfigUtil.save(config, file);
            configs.put(botConfig.getId(), botConfig);
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to save bot config " + botConfig.getId() + ": " + e.getMessage());
        }
    }

    public void remove(String id) {
        configs.remove(id);
        File folder = new File(plugin.getDataFolder(), "bot-configs");
        File file = new File(folder, id + ".yml");
        if (file.exists()) {
            file.delete();
        }
    }
}
