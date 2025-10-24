package me.farhan.minions.core;

import me.farhan.minions.MinionsPlugin;
import me.farhan.minions.tasks.MinionTask;
import me.farhan.minions.core.MinionUpgrades;
import me.farhan.minions.types.MinionRegistry;
import me.farhan.minions.types.MinionType;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import java.util.*;

public class MinionManager {

    private static final HashMap<UUID, Inventory> storageMap = new HashMap<>();

    public static void registerMinion(ArmorStand minion, Inventory storage) {
        storageMap.put(minion.getUniqueId(), storage);
    }

    public static Inventory getStorage(ArmorStand minion) {
        return storageMap.get(minion.getUniqueId());
    }

    public static boolean isMinion(ArmorStand stand) {
        return storageMap.containsKey(stand.getUniqueId());
    }

public static void unregisterMinion(ArmorStand minion) {
    if (minion == null) return;
    storageMap.remove(minion.getUniqueId());
    MinionsPlugin plugin = MinionsPlugin.getInstance();
    if (plugin != null) {
        plugin.notifiedMinions.remove(minion);
        NamespacedKey hologramKey = new NamespacedKey(plugin, "minion_holo_owner");
        minion.getWorld().getEntitiesByClass(ArmorStand.class).stream()
                .filter(stand -> stand.getPersistentDataContainer().has(hologramKey, PersistentDataType.STRING))
                .filter(stand -> minion.getUniqueId().toString().equals(stand.getPersistentDataContainer().get(hologramKey, PersistentDataType.STRING)))
                .forEach(ArmorStand::remove);
    }
}

    public static void saveMinionsToFile() {
        FileConfiguration data = MinionsPlugin.getInstance().getMinionData();
        data.set("minions", null); // Clear old data

        int index = 0;
        for (UUID uuid : storageMap.keySet()) {
            ArmorStand minion = Bukkit.getEntity(uuid) instanceof ArmorStand ? (ArmorStand) Bukkit.getEntity(uuid) : null;
            if (minion == null || !minion.isValid()) continue;

            String rawName = ChatColor.stripColor(minion.getCustomName());
            if (rawName == null || !rawName.toLowerCase().endsWith("minion")) continue;

            String id = rawName.toLowerCase().replace(" minion", "");
            MinionType type = MinionRegistry.getById(id);
            if (type == null) continue;

            String path = "minions." + index++;
            Location loc = minion.getLocation().clone().subtract(0.5, 0, 0.5);
            data.set(path + ".world", loc.getWorld().getName());
            data.set(path + ".x", loc.getX());
            data.set(path + ".y", loc.getY());
            data.set(path + ".z", loc.getZ());
            data.set(path + ".type", type.getId());

            Inventory inv = storageMap.get(uuid);
            data.set(path + ".storage", inv.getContents());
        }

        MinionsPlugin.getInstance().saveMinionData();
    }

public static void loadMinionsFromFile() {
    FileConfiguration data = MinionsPlugin.getInstance().getMinionData();
    ConfigurationSection section = data.getConfigurationSection("minions");
    if (section == null) return;

    for (String key : section.getKeys(false)) {
        ConfigurationSection minionSec = section.getConfigurationSection(key);
        if (minionSec == null) continue;

        String worldName = minionSec.getString("world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) continue;

        double x = minionSec.getDouble("x");
        double y = minionSec.getDouble("y");
        double z = minionSec.getDouble("z");
        String typeId = minionSec.getString("type");

        MinionType type = MinionRegistry.getById(typeId);
        if (type == null) continue;

        Location loc = new Location(world, x, y, z);
        ArmorStand minion = findExistingMinionAt(loc, type);

        if (minion == null) {
            // Spawn only if no existing minion
            minion = MinionSpawner.spawnMinionAt(loc, type);
            if (minion == null) continue;
        }

        // Storage inventory setup
        Inventory storage = Bukkit.createInventory(null, 54, "§8Minion Storage");

        List<?> list = minionSec.getList("storage");
        if (list != null) {
            List<ItemStack> itemStacks = new ArrayList<>();
            for (Object obj : list) {
                if (obj instanceof ItemStack) {
                    itemStacks.add((ItemStack) obj);
                } else {
                    itemStacks.add(null);
                }
            }
            storage.setContents(itemStacks.toArray(new ItemStack[0]));
        }

        MinionUpgrades.populateUpgradeSlots(storage);

        // Add Collect All button
        ItemStack collect = new ItemStack(Material.HOPPER);
        ItemMeta collectMeta = collect.getItemMeta();
        collectMeta.setDisplayName("§aCollect All");
        collectMeta.setLore(Collections.singletonList("§eClick to collect all items!"));
        collect.setItemMeta(collectMeta);
        storage.setItem(49, collect);

        ItemStack pickup = new ItemStack(Material.BEDROCK);
        ItemMeta pickupMeta = pickup.getItemMeta();
        pickupMeta.setDisplayName("§aPickup Minion");
        pickupMeta.setLore(Collections.singletonList("§eClick to pickup!"));
        pickup.setItemMeta(pickupMeta);
        storage.setItem(53, pickup);


        registerMinion(minion, storage);
        new MinionTask(minion, type).runTaskTimer(MinionsPlugin.getInstance(), 0L, 1L);
    }
}

public static void cleanupOldMinions() {
    NamespacedKey hologramKey = new NamespacedKey(MinionsPlugin.getInstance(), "minion_holo_owner");
    for (World world : Bukkit.getWorlds()) {
        for (ArmorStand stand : world.getEntitiesByClass(ArmorStand.class)) {
            String name = stand.getCustomName();
            if (stand.getPersistentDataContainer().has(hologramKey, PersistentDataType.STRING)) {
                stand.remove();
                continue;
            }
            if (name != null && ChatColor.stripColor(name).toLowerCase().endsWith("minion")) {
                stand.remove();
            }
        }
    }
    storageMap.clear();
    MinionsPlugin.getInstance().notifiedMinions.clear();
}

    private static ArmorStand findExistingMinionAt(Location loc, MinionType type) {
    for (Entity entity : loc.getWorld().getNearbyEntities(loc, 0.3, 0.5, 0.3)) {
        if (entity instanceof ArmorStand) {
            ArmorStand armorStand = (ArmorStand) entity;
            String name = armorStand.getCustomName();
            if (name != null && ChatColor.stripColor(name).equalsIgnoreCase(type.getDisplayName())) {
                return armorStand;
            }
        }
    }
    return null;
}
}
