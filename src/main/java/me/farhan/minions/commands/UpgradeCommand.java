package me.farhan.minions.commands;

import me.farhan.minions.core.MinionUpgrades;
import me.farhan.minions.core.MinionUpgrades.UpgradeType;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.Optional;
import java.util.StringJoiner;

public class UpgradeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1) {
            player.sendMessage("§cUsage: /upgrade <name|list> [amount]");
            return true;
        }

        if (args[0].equalsIgnoreCase("list")) {
            StringJoiner joiner = new StringJoiner("§7, §f", "§aAvailable upgrades: §f", "");
            MinionUpgrades.getUpgradeIds().forEach(joiner::add);
            player.sendMessage(joiner.toString());
            return true;
        }

        Optional<UpgradeType> upgrade = resolveUpgrade(args[0]);
        if (upgrade.isEmpty()) {
            player.sendMessage("§cUnknown upgrade: §f" + args[0]);
            return true;
        }

        int amount = 1;
        if (args.length > 1) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[1])));
            } catch (NumberFormatException ex) {
                player.sendMessage("§cInvalid amount: §f" + args[1]);
                return true;
            }
        }

        ItemStack item = MinionUpgrades.createUpgradeItem(upgrade.get());
        item.setAmount(amount);
        player.getInventory().addItem(item);
        player.sendMessage("§aYou received §f" + upgrade.get().getDisplayName() + "§a!");
        return true;
    }

    private Optional<UpgradeType> resolveUpgrade(String input) {
        String target = sanitise(input);
        for (UpgradeType type : UpgradeType.values()) {
            if (sanitise(type.getId()).equals(target) || sanitise(type.getDisplayName()).equals(target)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    private String sanitise(String value) {
        if (value == null) {
            return "";
        }
        return ChatColor.stripColor(value)
                .toLowerCase(Locale.ENGLISH)
                .replaceAll("[\\s_]+", "");
    }
}
