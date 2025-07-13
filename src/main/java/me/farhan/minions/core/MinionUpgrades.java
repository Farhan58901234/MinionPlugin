package me.farhan.minions.core;

import me.farhan.minions.core.MinionManager;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.Arrays; // 🔹 For Arrays.asList(...)
import org.bukkit.enchantments.Enchantment; // 🔹 For adding enchantments
import org.bukkit.inventory.ItemFlag; // 🔹 To hide enchantments visually


import java.util.Collections;

public class MinionUpgrades {

    public static final String UPGRADE_NAME = "§9Diamond Spreading";

    public static ItemStack createDiamondSpreading() {
        ItemStack item = new ItemStack(Material.DIAMOND);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(UPGRADE_NAME);
        meta.setLore(Arrays.asList(
            "§7This item can be used as a minion upgrade.",
            "§7Place it in any minion and it will",
            "§7occasionally generate Diamonds!"
        ));
        meta.addEnchant(Enchantment.DURABILITY, 1, true); 
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        item.setItemMeta(meta);
        return item;
    }

    public static boolean isDiamondSpreading(ItemStack item) {
        if (item == null || item.getType() != Material.DIAMOND) return false;
        if (!item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        return meta.hasDisplayName() && meta.getDisplayName().equals(UPGRADE_NAME);
    }

    public static boolean hasDiamondSpreading(ArmorStand minion) {
        Inventory storage = MinionManager.getStorage(minion);
        if (storage == null) return false;

        ItemStack slot37 = storage.getItem(37);
        ItemStack slot46 = storage.getItem(46);

        return isDiamondSpreading(slot37) || isDiamondSpreading(slot46);
    }

    public static final String COMPACTOR_NAME = "§aCompactor";

public static ItemStack createCompactor() {
    ItemStack item = new ItemStack(Material.DISPENSER);
    ItemMeta meta = item.getItemMeta();
    meta.setDisplayName(COMPACTOR_NAME);
    meta.setLore(Arrays.asList(
        "§7This item can be used as a minion upgrade.",
        "§7Automatically compacts items into block form.",
        "§8Example: 9x Iron → Block of Iron"
    ));
    meta.addEnchant(Enchantment.DURABILITY, 1, true);
    meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
    item.setItemMeta(meta);
    return item;
}

public static boolean isCompactor(ItemStack item) {
    if (item == null || item.getType() != Material.DISPENSER) return false;
    if (!item.hasItemMeta()) return false;
    ItemMeta meta = item.getItemMeta();
    return meta.hasDisplayName() && meta.getDisplayName().equals(COMPACTOR_NAME);
}

public static boolean hasCompactor(ArmorStand minion) {
    Inventory storage = MinionManager.getStorage(minion);
    if (storage == null) return false;

    ItemStack slot37 = storage.getItem(37);
    ItemStack slot46 = storage.getItem(46);

    return isCompactor(slot37) || isCompactor(slot46);
}

    public static ItemStack getUpgradeFiller() {
    ItemStack filler = new ItemStack(Material.YELLOW_STAINED_GLASS_PANE);
    ItemMeta meta = filler.getItemMeta();
    meta.setDisplayName("§aUpgrade Slot");
    meta.setLore(Arrays.asList(
        "§7You can improve your minion by",
        "§7adding a minion upgrade item here.",
        "§e(Coming soon)"
    ));
    filler.setItemMeta(meta);
    return filler;
}
}
