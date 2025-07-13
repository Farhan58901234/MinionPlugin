package me.farhan.minions.commands;

import me.farhan.minions.types.MinionRegistry;
import me.farhan.minions.types.MinionType;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import org.bukkit.NamespacedKey;
import me.farhan.minions.MinionsPlugin;

public class MinionCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length != 1) {
            player.sendMessage("§cUsage: /minion <type>");
            return true;
        }

        String typeId = args[0].toLowerCase();
        MinionType type = MinionRegistry.getById(typeId);

        if (type == null) {
            player.sendMessage("§cUnknown minion type: " + typeId);
            return true;
        }

        ItemStack minionItem = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = minionItem.getItemMeta();
        meta.setDisplayName(type.getDisplayName());

        // Store minion type in item
        NamespacedKey key = new NamespacedKey(MinionsPlugin.getInstance(), "minion_type");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, type.getId());

        minionItem.setItemMeta(meta);

        player.getInventory().addItem(minionItem);
        player.sendMessage("§aYou received a " + type.getDisplayName() + "§a!");

        return true;
    }
}
