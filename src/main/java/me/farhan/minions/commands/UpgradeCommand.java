package me.farhan.minions.commands;

import me.farhan.minions.core.MinionUpgrades;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class UpgradeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1) {
            player.sendMessage("§cUsage: /upgrade <name>");
            return true;
        }

        if (args[0].equalsIgnoreCase("diamondspreading")) {
            player.getInventory().addItem(MinionUpgrades.createDiamondSpreading());
            player.sendMessage("§aYou received §9Diamond Spreading§a upgrade!");

        } else if (args[0].equalsIgnoreCase("compactor")) {
    player.getInventory().addItem(MinionUpgrades.createCompactor());
    player.sendMessage("§aYou received the §aCompactor§a upgrade!");
        } else {
            player.sendMessage("§cUnknown upgrade: " + args[0]);
        }

        return true;
    }
}
