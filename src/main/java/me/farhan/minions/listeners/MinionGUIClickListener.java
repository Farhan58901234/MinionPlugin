package me.farhan.minions.listeners;

import me.farhan.minions.MinionsPlugin;
import me.farhan.minions.core.MinionManager;
import me.farhan.minions.core.MinionUpgrades;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;

public class MinionGUIClickListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        if (!event.getView().getTitle().equals("§8Minion Storage")) return;

        Inventory topInventory = event.getView().getTopInventory();
        Inventory clickedInventory = event.getClickedInventory();
        if (clickedInventory == null || !clickedInventory.equals(topInventory)) return;

        int rawSlot = event.getRawSlot();
        event.setCancelled(true);

        // --- 🔶 Upgrade Insert / Remove
        if (rawSlot == 37 || rawSlot == 46) {
            ItemStack clicked = topInventory.getItem(rawSlot);
            ItemStack cursor = event.getCursor();

            boolean clickedIsUpgrade = MinionUpgrades.isDiamondSpreading(clicked) || MinionUpgrades.isCompactor(clicked);
            boolean cursorIsUpgrade = MinionUpgrades.isDiamondSpreading(cursor) || MinionUpgrades.isCompactor(cursor);

            // ✅ Remove upgrade
            if (clickedIsUpgrade && (cursor == null || cursor.getType() == Material.AIR)) {
                topInventory.setItem(rawSlot, getUpgradeFiller());
                event.setCursor(clicked);

                String removed = MinionUpgrades.isDiamondSpreading(clicked) ? "Diamond Spreading" : "Compactor";
                player.sendMessage("§e" + removed + " upgrade removed.");
                return;
            }

            // ✅ Apply upgrade
            if (cursorIsUpgrade && (clicked == null || clicked.getType() == Material.YELLOW_STAINED_GLASS_PANE)) {
                if (MinionUpgrades.isDiamondSpreading(cursor)) {
                    topInventory.setItem(rawSlot, MinionUpgrades.createDiamondSpreading());
                    player.sendMessage("§aDiamond Spreading upgrade applied!");
                } else {
                    topInventory.setItem(rawSlot, MinionUpgrades.createCompactor());
                    player.sendMessage("§aCompactor upgrade applied!");
                }

                event.setCursor(null);
                return;
            }

            return;
        }

        // --- 🧺 Collect All
        if (rawSlot == 49) {
            for (int i = 0; i < topInventory.getSize(); i++) {
                if (i == 49 || i == 53 || i == 37 || i == 46) continue;

                ItemStack item = topInventory.getItem(i);
                if (item != null &&
                        item.getType() != Material.AIR &&
                        item.getType() != Material.GRAY_STAINED_GLASS_PANE &&
                        item.getType() != Material.YELLOW_STAINED_GLASS_PANE &&
                        !MinionUpgrades.isDiamondSpreading(item) &&
                        !MinionUpgrades.isCompactor(item)) {

                    player.getInventory().addItem(item);
                    topInventory.setItem(i, null);
                }
            }
            player.sendMessage("§aCollected all resources from your minion!");
            player.closeInventory();
            return;
        }

        // --- 🛑 Pickup Minion
        if (rawSlot == 53) {
            ArmorStand target = null;
            for (ArmorStand stand : player.getWorld().getEntitiesByClass(ArmorStand.class)) {
                if (MinionManager.isMinion(stand) && MinionManager.getStorage(stand) == topInventory) {
                    target = stand;
                    break;
                }
            }

            if (target != null) {
                MinionManager.unregisterMinion(target);
                target.remove();

                ItemStack head = new ItemStack(Material.PLAYER_HEAD);
                ItemMeta meta = head.getItemMeta();
                meta.setDisplayName(target.getCustomName());

                NamespacedKey key = new NamespacedKey(MinionsPlugin.getInstance(), "minion_type");
                String typeId = ChatColor.stripColor(target.getCustomName()).toLowerCase().replace(" minion", "");
                PersistentDataContainer container = meta.getPersistentDataContainer();
                container.set(key, PersistentDataType.STRING, typeId);

                head.setItemMeta(meta);
                player.getInventory().addItem(head);
                player.sendMessage("§aMinion picked up!");
            } else {
                player.sendMessage("§cFailed to find minion.");
            }

            player.closeInventory();
        }
    }

    private ItemStack getUpgradeFiller() {
        ItemStack yellow = new ItemStack(Material.YELLOW_STAINED_GLASS_PANE);
        ItemMeta yellowMeta = yellow.getItemMeta();
        yellowMeta.setDisplayName("§aUpgrade Slot");
        yellowMeta.setLore(Arrays.asList(
                "§7You can improve your minion",
                "§7by adding a minion upgrade item here.",
                "§e(Coming soon)"
        ));
        yellow.setItemMeta(yellowMeta);
        return yellow;
    }
}
