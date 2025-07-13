package me.farhan.minions.core;

import me.farhan.minions.types.MinionType;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Random;

public class MinionSpawner {

    public static ArmorStand spawnMinionAt(Location loc, MinionType type) {
        Random random = new Random();

        loc = loc.clone().add(0.5, 0, 0.5);
        ArmorStand minion = loc.getWorld().spawn(loc, ArmorStand.class);

        minion.setCustomName(type.getDisplayName());
        minion.setCustomNameVisible(true);
        minion.setInvisible(false);
        minion.setSmall(true);
        minion.setGravity(false);
        minion.setMarker(false);
        minion.setCanPickupItems(false);
        minion.setArms(true);
        minion.setBasePlate(false);
        minion.setInvulnerable(true);
        minion.setCollidable(false);
        minion.setSilent(true);
        minion.setRemoveWhenFarAway(false);
        minion.setPersistent(true);

        // Tool
        ItemStack tool = new ItemStack(type.getTool());
        minion.getEquipment().setItemInMainHand(tool);

        // Head skin
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) head.getItemMeta();
        skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(type.getSkin()));
        head.setItemMeta(skullMeta);
        minion.getEquipment().setHelmet(head);

        // Random leather armor
        minion.getEquipment().setChestplate(randomLeather(Material.LEATHER_CHESTPLATE, random));
        minion.getEquipment().setLeggings(randomLeather(Material.LEATHER_LEGGINGS, random));
        minion.getEquipment().setBoots(randomLeather(Material.LEATHER_BOOTS, random));

        // Lock gear
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            minion.addEquipmentLock(slot, ArmorStand.LockType.REMOVING_OR_CHANGING);
        }

        return minion;
    }

    private static ItemStack randomLeather(Material material, Random random) {
        ItemStack item = new ItemStack(material);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(random.nextInt(256), random.nextInt(256), random.nextInt(256)));
        item.setItemMeta(meta);
        return item;
    }
}
