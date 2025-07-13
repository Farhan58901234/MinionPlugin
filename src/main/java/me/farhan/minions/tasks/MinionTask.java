package me.farhan.minions.tasks;

import me.farhan.minions.MinionsPlugin;
import me.farhan.minions.core.MinionManager;
import me.farhan.minions.core.MinionUpgrades;
import me.farhan.minions.types.MinionType;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;

public class MinionTask extends BukkitRunnable {

    private final ArmorStand minion;
    private final MinionType type;
    private final Location baseLocation;

    private final int gridSize = 5;
    private final int totalBlocks = gridSize * gridSize;
    private int currentBlockIndex = 0;

    private enum State { GENERATING, BREAKING }
    private State currentState = State.GENERATING;

    private int animationTick = 0;
    private boolean animationDirection = true;

    public MinionTask(ArmorStand minion, MinionType type) {
        this.minion = minion;
        this.type = type;
        this.baseLocation = minion.getLocation().clone().add(-2, -1, -2);
    }

    @Override
    public void run() {
        if (!minion.isValid()) {
            cancel();
            return;
        }

        Inventory storage = MinionManager.getStorage(minion);
        if (storage == null) {
            cancel();
            return;
        }


        int xOffset = currentBlockIndex % gridSize;
        int zOffset = currentBlockIndex / gridSize;

        Block targetBlock = baseLocation.clone().add(xOffset, 0, zOffset).getBlock();
        Material blockType = targetBlock.getType();

        switch (currentState) {
            case GENERATING:
                if (blockType == Material.AIR) {
                    targetBlock.setType(type.getBlockType());
                    currentBlockIndex++;
                    if (currentBlockIndex >= totalBlocks) {
                        currentBlockIndex = 0;
                        currentState = State.BREAKING;
                    }
                } else {
                    currentBlockIndex++;
                    if (currentBlockIndex >= totalBlocks) {
                        currentBlockIndex = 0;
                        currentState = State.BREAKING;
                    }
                }
                break;

            case BREAKING:
                if (blockType == type.getBlockType()) {

                if (isInventoryFull(storage)) {
                    showFullHologram();
                    return;
                } else {
                    removeFullHologram();
                }
                    if (animationTick >= 6) {
                        targetBlock.setType(Material.AIR);
                        ItemStack dropItem = new ItemStack(type.getDrop());
                        Material dropType = dropItem.getType();
                        boolean compacted = false;

                        if (MinionUpgrades.hasCompactor(minion)) {
switch (dropType) {
    case IRON_INGOT:
        compacted = tryCompact(storage, Material.IRON_INGOT, Material.IRON_BLOCK);
        break;
    case GOLD_INGOT:
        compacted = tryCompact(storage, Material.GOLD_INGOT, Material.GOLD_BLOCK);
        break;
    case COAL:
        compacted = tryCompact(storage, Material.COAL, Material.COAL_BLOCK);
        break;
    case REDSTONE:
        compacted = tryCompact(storage, Material.REDSTONE, Material.REDSTONE_BLOCK);
        break;
    case LAPIS_LAZULI:
        compacted = tryCompact(storage, Material.LAPIS_LAZULI, Material.LAPIS_BLOCK);
        break;
    case DIAMOND:
        compacted = tryCompact(storage, Material.DIAMOND, Material.DIAMOND_BLOCK);
        break;
    default:
        compacted = false;
        break;
}
                        }

                        if (!compacted) {
                            storage.addItem(dropItem);
                        }

                        // 🔹 Diamond Spreading effect
                        if (MinionUpgrades.hasDiamondSpreading(minion)) {
                            if (Math.random() < 0.1) {
                                storage.addItem(new ItemStack(Material.DIAMOND));
                            }
                        }

                        animationTick = 0;
                        currentBlockIndex++;
                        if (currentBlockIndex >= totalBlocks) {
                            currentBlockIndex = 0;
                            currentState = State.GENERATING;
                        }
                    } else {
                        float yaw = minion.getLocation().getYaw();
                        float deltaYaw = 10f;
                        yaw += (animationDirection ? deltaYaw : -deltaYaw);
                        animationDirection = !animationDirection;

                        Location loc = minion.getLocation().clone();
                        loc.setYaw(yaw);
                        minion.teleport(loc);

                        animationTick++;
                    }
                } else {
                    currentBlockIndex++;
                    animationTick = 0;
                    if (currentBlockIndex >= totalBlocks) {
                        currentBlockIndex = 0;
                        currentState = State.GENERATING;
                    }
                }
                break;
        }
    }

    private boolean isInventoryFull(Inventory inv) {
        for (ItemStack item : inv.getStorageContents()) {
            if (item == null || item.getType() == Material.AIR) return false;
        }
        return true;
    }



    private boolean tryCompact(Inventory storage, Material material, Material blockType) {
        int count = 0;
        for (ItemStack item : storage.getContents()) {
            if (item != null && item.getType() == material) {
                count += item.getAmount();
            }
        }

        if (count >= 9) {
            int removed = 0;
            for (int i = 0; i < storage.getSize(); i++) {
                ItemStack item = storage.getItem(i);
                if (item != null && item.getType() == material) {
                    int amt = item.getAmount();
                    int toRemove = Math.min(9 - removed, amt);
                    item.setAmount(amt - toRemove);
                    if (item.getAmount() <= 0) storage.setItem(i, null);
                    removed += toRemove;
                    if (removed >= 9) break;
                }
            }

            storage.addItem(new ItemStack(blockType));
            return true;
        }
        return false;
    }

    private void showFullHologram() {
    // Check if already exists to avoid duplicates
    for (ArmorStand as : minion.getWorld().getEntitiesByClass(ArmorStand.class)) {
        if (as.getLocation().distance(minion.getLocation().add(0, 1.5, 0)) < 0.5 &&
            as.getCustomName() != null &&
            as.getCustomName().equals("§cMinion is full!")) {
            return; // Already exists
        }
    }

    ArmorStand holo = minion.getWorld().spawn(minion.getLocation().add(0, 1.5, 0), ArmorStand.class);
    holo.setVisible(false);
    holo.setCustomName("§cMinion is full!");
    holo.setCustomNameVisible(true);
    holo.setGravity(false);
    holo.setMarker(true);
}

    private void removeFullHologram() {
    for (ArmorStand as : minion.getWorld().getEntitiesByClass(ArmorStand.class)) {
        if (as.getCustomName() != null &&
            as.getCustomName().equals("§cMinion is full!") &&
            as.getLocation().distance(minion.getLocation().add(0, 1.5, 0)) < 0.5) {
            as.remove();
        }
    }
}



}
