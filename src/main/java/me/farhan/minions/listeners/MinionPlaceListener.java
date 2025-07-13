package me.farhan.minions.listeners;

import me.farhan.minions.MinionsPlugin;
import me.farhan.minions.core.MinionManager;
import me.farhan.minions.tasks.MinionTask;
import me.farhan.minions.types.MinionRegistry;
import me.farhan.minions.types.MinionType;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Collections;
import java.util.Random;

public class MinionPlaceListener implements Listener {

    private final Random random = new Random();

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemInHand();
        ItemMeta meta = item.getItemMeta();

        if (meta == null || !meta.hasDisplayName()) return;

        NamespacedKey key = new NamespacedKey(MinionsPlugin.getInstance(), "minion_type");
        PersistentDataContainer container = meta.getPersistentDataContainer();

        if (!container.has(key, PersistentDataType.STRING)) return;

        String typeId = container.get(key, PersistentDataType.STRING);
        MinionType type = MinionRegistry.getById(typeId);
        if (type == null) return;

        event.setCancelled(true);
        event.getBlockPlaced().setType(Material.AIR);

        Location loc = event.getBlockPlaced().getLocation().add(0.5, 0, 0.5);
        loc.setYaw(player.getLocation().getYaw());

        spawnMinionAt(loc, type);

        
        // ✅ Remove placed item
        event.getItemInHand().setAmount(event.getItemInHand().getAmount() - 1);
    }

    public static ArmorStand spawnMinionAt(Location loc, MinionType type) {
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

        // Head
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) head.getItemMeta();
        skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(type.getSkin()));
        head.setItemMeta(skullMeta);
        minion.getEquipment().setHelmet(head);

        // Leather Armor
        minion.getEquipment().setChestplate(randomLeather(Material.LEATHER_CHESTPLATE));
        minion.getEquipment().setLeggings(randomLeather(Material.LEATHER_LEGGINGS));
        minion.getEquipment().setBoots(randomLeather(Material.LEATHER_BOOTS));

        // Lock gear
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            minion.addEquipmentLock(slot, ArmorStand.LockType.REMOVING_OR_CHANGING);
        }

        // Setup Inventory
        Inventory storage = Bukkit.createInventory(null, 54, "§8Minion Storage");

        // Filler slots
int[] fillerSlots = {
    0, 1, 2, 3, 4, 5, 6, 7, 8,
    9, 10, 11, 12, 13, 14, 15, 16, 17,
    18, 19, 20, 26, 27, 28, 29,
    35, 36, 38, 44, 45, 47,
    48, 50, 51, 52
};

ItemStack upgradeSlot = new ItemStack(Material.YELLOW_STAINED_GLASS_PANE);
ItemMeta upgradeMeta = upgradeSlot.getItemMeta();
upgradeMeta.setDisplayName("§aUpgrade Slot");
upgradeMeta.setLore(Collections.singletonList("§7You can improve your minion by adding a minion upgrade item here. §e(Coming soon)"));
upgradeSlot.setItemMeta(upgradeMeta);

// Place at slots 37 and 46
storage.setItem(37, upgradeSlot);
storage.setItem(46, upgradeSlot);


        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);

        for (int slot : fillerSlots) {
            storage.setItem(slot, filler);
        }

        // Collect All button
        ItemStack collect = new ItemStack(Material.HOPPER);
        ItemMeta collectMeta = collect.getItemMeta();
        collectMeta.setDisplayName("§aCollect All");
        collectMeta.setLore(Collections.singletonList("§eClick to collect all items!"));
        collect.setItemMeta(collectMeta);
        storage.setItem(49, collect);

        // Pickup Minion button
        ItemStack pickup = new ItemStack(Material.BEDROCK);
        ItemMeta pickupMeta = pickup.getItemMeta();
        pickupMeta.setDisplayName("§aPickup Minion");
        pickupMeta.setLore(Collections.singletonList("§eClick to pickup!"));
        pickup.setItemMeta(pickupMeta);
        storage.setItem(53, pickup);

        MinionManager.registerMinion(minion, storage);
        new MinionTask(minion, type).runTaskTimer(MinionsPlugin.getInstance(), 0L, 40L);

        return minion;
    }

    private static ItemStack randomLeather(Material mat) {
        ItemStack item = new ItemStack(mat);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        Random rand = new Random();
        meta.setColor(Color.fromRGB(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256)));
        item.setItemMeta(meta);
        return item;
    }
}
