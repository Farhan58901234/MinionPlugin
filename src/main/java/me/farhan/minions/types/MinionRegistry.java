package me.farhan.minions.types;

import me.farhan.minions.MinionsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

public class MinionRegistry {

    private static final Map<String, MinionType> registeredMinions = new HashMap<>();

    public static void loadConfig() {
        MinionsPlugin plugin = MinionsPlugin.getInstance();

        // Make sure config.yml is saved from JAR if not exists
        plugin.saveDefaultConfig();

        FileConfiguration config = plugin.getConfig();

        ConfigurationSection section = config.getConfigurationSection("minions");
        if (section == null) {
            Bukkit.getLogger().warning("No 'minions' section found in config.yml!");
            return;
        }

        registeredMinions.clear();

        for (String id : section.getKeys(false)) {
            ConfigurationSection minionSec = section.getConfigurationSection(id);
            if (minionSec == null) continue;

            String name = minionSec.getString("display-name");
            Material blockType = Material.matchMaterial(minionSec.getString("type", "COBBLESTONE"));
            String skin = minionSec.getString("skin", "Steve");
            Material tool = Material.matchMaterial(minionSec.getString("tool", "WOODEN_PICKAXE"));
            int storageSize = minionSec.getInt("storage-size", 27);
            int actionInterval = Math.max(1, minionSec.getInt("action-interval", 40));

            if (blockType == null || tool == null || name == null) {
                Bukkit.getLogger().warning("Invalid minion definition: " + id);
                continue;
            }

            String dropStr = minionSec.getString("drop", blockType.name()); // Default to blockType
Material drop = Material.matchMaterial(dropStr);

if (drop == null) {
    Bukkit.getLogger().warning("Invalid drop material for minion: " + id);
    continue;
}

            MinionType type = new MinionType(id, name, blockType, skin, tool, storageSize, drop, actionInterval);
            registeredMinions.put(id.toLowerCase(), type);

            Bukkit.getLogger().info("[Minions] Loaded minion: " + id);
        }
    }

    public static MinionType getById(String id) {
        return registeredMinions.get(id.toLowerCase());
    }

    public static Map<String, MinionType> getAll() {
        return registeredMinions;
    }
}
