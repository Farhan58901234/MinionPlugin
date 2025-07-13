package me.farhan.minions.listeners;

import me.farhan.minions.core.MinionManager;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.Inventory;

public class MinionInteractListener implements Listener {

    @EventHandler
    public void onMinionInteract(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof ArmorStand)) return;

        ArmorStand stand = (ArmorStand) event.getRightClicked();
        Player player = event.getPlayer();

        // ✅ Match prefix only (allows level to vary)
        String name = stand.getCustomName();
        if (name == null || !name.contains("Minion")) return;

        // 🛑 Cancel interaction so player can't steal head or tools
        event.setCancelled(true);
        player.updateInventory();


        // ✅ Normal right-click: open storage inventory
        Inventory storage = MinionManager.getStorage(stand);
        if (storage != null) {
            player.openInventory(storage);
        } else {
            player.sendMessage("§cThis minion has no storage.");
        }
    }
}
