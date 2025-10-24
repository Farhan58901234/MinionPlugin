package me.farhan.minions.listeners;

import me.farhan.minions.MinionsPlugin;
import me.farhan.minions.core.MinionManager;
import me.farhan.minions.core.MinionUpgrades;
import me.farhan.minions.core.MinionUpgrades.UpgradeType;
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

            UpgradeType clickedUpgrade = MinionUpgrades.fromItem(clicked);
            UpgradeType cursorUpgrade = MinionUpgrades.fromItem(cursor);

            if (clickedUpgrade != null && (cursor == null || cursor.getType() == Material.AIR)) {
                topInventory.setItem(rawSlot, MinionUpgrades.getUpgradeFiller());
                event.setCursor(MinionUpgrades.createUpgradeItem(clickedUpgrade));
                player.sendMessage("§eRemoved upgrade: " + clickedUpgrade.getDisplayName());
                return;
            }

            if (cursorUpgrade != null && (clicked == null || clicked.getType() == Material.AIR || MinionUpgrades.isUpgradeSlotFiller(clicked))) {
                topInventory.setItem(rawSlot, MinionUpgrades.createUpgradeItem(cursorUpgrade));
                reduceCursor(event, cursor);
                player.sendMessage("§aApplied upgrade: " + cursorUpgrade.getDisplayName());
                return;
            }

            if (MinionUpgrades.isUpgradeSlotFiller(clicked)) {
                return;
            }

            player.sendMessage("§cYou can only place minion upgrades in this slot.");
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
                        !MinionUpgrades.isUpgrade(item) &&
                        !MinionUpgrades.isUpgradeSlotFiller(item)) {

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

    private void reduceCursor(InventoryClickEvent event, ItemStack cursor) {
        if (cursor == null) {
            return;
        }
        ItemStack clone = cursor.clone();
        clone.setAmount(clone.getAmount() - 1);
        if (clone.getAmount() <= 0) {
            event.setCursor(null);
        } else {
            event.setCursor(clone);
        }
    }
}
