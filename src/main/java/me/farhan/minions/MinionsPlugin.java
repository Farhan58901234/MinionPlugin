package me.farhan.minions;

import me.farhan.minions.commands.MinionCommand;
import me.farhan.minions.core.MinionManager;
import me.farhan.minions.listeners.MinionGUIClickListener;
import me.farhan.minions.listeners.MinionInteractListener;
import me.farhan.minions.listeners.MinionPlaceListener;
import me.farhan.minions.types.MinionRegistry;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import me.farhan.minions.commands.UpgradeCommand;
import java.io.File;
import java.io.IOException;
import java.util.Set;
import java.util.HashSet;
import org.bukkit.entity.ArmorStand;

public class MinionsPlugin extends JavaPlugin {

    private static MinionsPlugin instance;

    private File minionDataFile;
    private FileConfiguration minionData;
    
public final Set<ArmorStand> notifiedMinions = new HashSet<>();

    public static MinionsPlugin getInstance() {
        return instance;
    }

    public FileConfiguration getMinionData() {
        if (minionData == null && minionDataFile != null) {
            minionData = YamlConfiguration.loadConfiguration(minionDataFile);
        }
        return minionData;
    }

    public void saveMinionData() {
        if (minionData == null || minionDataFile == null) return;
        try {
            getMinionData().save(minionDataFile);
        } catch (IOException e) {
            getLogger().severe("Could not save minions_data.yml");
            e.printStackTrace();
        }
    }

    @Override
    public void onEnable() {
        instance = this;

        // Save default config.yml
        saveDefaultConfig();

        // Load minion types from config.yml
        MinionRegistry.loadConfig();

        // Create folder plugins/Minions
        File minionsFolder = new File(getDataFolder(), "Minions");
        if (!minionsFolder.exists()) minionsFolder.mkdirs();


        // Setup minion_data.yml
        minionDataFile = new File(getDataFolder(), "minions_data.yml");
        if (!minionDataFile.exists()) {
            try {
                minionDataFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("Failed to create minions_data.yml");
                e.printStackTrace();
            }
        }
        minionData = YamlConfiguration.loadConfiguration(minionDataFile);

        // Register listeners and commands
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new MinionPlaceListener(), this);
        pm.registerEvents(new MinionInteractListener(), this);
        pm.registerEvents(new MinionGUIClickListener(), this);

        getCommand("minion").setExecutor(new MinionCommand());
        getCommand("upgrade").setExecutor(new UpgradeCommand());

        // Load saved minions
        MinionManager.cleanupOldMinions(); // remove ghost minions
        MinionManager.loadMinionsFromFile(); // now load from YAML

        getLogger().info("Minions Plugin has been enabled.");
    }

    @Override
    public void onDisable() {
        MinionManager.saveMinionsToFile();
        MinionManager.cleanupOldMinions();
        getLogger().info("Minions Plugin has been disabled.");
    }
}
