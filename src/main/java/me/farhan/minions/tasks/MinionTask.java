package me.farhan.minions.tasks;

import me.farhan.minions.MinionsPlugin;
import me.farhan.minions.core.MinionManager;
import me.farhan.minions.core.MinionUpgrades;
import me.farhan.minions.types.MinionType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Set;

public class MinionTask extends BukkitRunnable {

    private static final int BASE_GRID_SIZE = 5;

    private final ArmorStand minion;
    private final MinionType type;

    private int gridSize = BASE_GRID_SIZE;
    private int totalBlocks = gridSize * gridSize;
    private int currentBlockIndex = 0;

    private State state = State.GENERATING;
    private double progress = 0;
    private Location baseLocation;

    private enum State {
        GENERATING,
        BREAKING
    }

    public MinionTask(ArmorStand minion, MinionType type) {
        this.minion = minion;
        this.type = type;
        updateBaseLocation();
    }

    @Override
    public void run() {
        if (!minion.isValid()) {
            MinionManager.unregisterMinion(minion);
            cancel();
            return;
        }

        Inventory storage = MinionManager.getStorage(minion);
        if (storage == null) {
            cancel();
            return;
        }

        Set<MinionUpgrades.UpgradeType> upgrades = MinionUpgrades.getUpgrades(minion);
        refreshGrid(upgrades);

        double interval = Math.max(1.0D, type.getActionIntervalTicks() / MinionUpgrades.getSpeedMultiplier(upgrades));
        progress += 1.0D;
        if (progress < interval) {
            return;
        }
        progress -= interval;

        processAction(storage, upgrades);
    }

    private void processAction(Inventory storage, Set<MinionUpgrades.UpgradeType> upgrades) {
        if (MinionUpgrades.isStorageFull(storage)) {
            showFullHologram();
            return;
        }

        removeFullHologram();

        Block targetBlock = getCurrentBlock();
        switch (state) {
            case GENERATING:
                if (targetBlock.getType() == Material.AIR) {
                    targetBlock.setType(type.getBlockType());
                }
                advanceState();
                break;
            case BREAKING:
                if (targetBlock.getType() == type.getBlockType()) {
                    targetBlock.setType(Material.AIR);
                    handleDrop(storage, upgrades);
                }
                advanceState();
                break;
        }
    }

    private void handleDrop(Inventory storage, Set<MinionUpgrades.UpgradeType> upgrades) {
        Material dropMaterial = MinionUpgrades.applyAutoSmelt(type.getDrop(), upgrades);
        ItemStack drop = new ItemStack(dropMaterial);

        if (!MinionUpgrades.storeDrop(storage, drop, upgrades)) {
            showFullHologram();
            return;
        }

        if (!MinionUpgrades.tryApplyDoubleDrop(storage, drop, upgrades)) {
            showFullHologram();
        }

        MinionUpgrades.applyExtraDrops(storage, upgrades);
    }

    private void advanceState() {
        currentBlockIndex++;
        if (currentBlockIndex >= totalBlocks) {
            currentBlockIndex = 0;
            state = (state == State.GENERATING) ? State.BREAKING : State.GENERATING;
        }
    }

    private Block getCurrentBlock() {
        int xOffset = currentBlockIndex % gridSize;
        int zOffset = currentBlockIndex / gridSize;
        return baseLocation.clone().add(xOffset, 0, zOffset).getBlock();
    }

    private void refreshGrid(Set<MinionUpgrades.UpgradeType> upgrades) {
        int effectiveSize = Math.max(BASE_GRID_SIZE, MinionUpgrades.getEffectiveGridSize(upgrades, BASE_GRID_SIZE));
        if (effectiveSize != gridSize) {
            gridSize = effectiveSize;
            totalBlocks = gridSize * gridSize;
            currentBlockIndex %= totalBlocks;
            updateBaseLocation();
        }
    }

    private void updateBaseLocation() {
        Location origin = minion.getLocation();
        World world = origin.getWorld();
        int half = gridSize / 2;
        baseLocation = new Location(world, origin.getBlockX() - half, origin.getBlockY() - 1, origin.getBlockZ() - half);
    }

    private void showFullHologram() {
        MinionsPlugin plugin = MinionsPlugin.getInstance();
        if (!plugin.notifiedMinions.add(minion)) {
            return;
        }

        Location hologramLocation = minion.getLocation().clone().add(0, 1.5, 0);
        minion.getWorld().spawn(hologramLocation, ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setMarker(true);
            stand.setCustomNameVisible(true);
            stand.setCustomName("§cMinion storage full!");
            stand.setInvulnerable(true);
            stand.setPersistent(false);
            stand.getPersistentDataContainer().set(getHologramKey(), PersistentDataType.STRING, minion.getUniqueId().toString());
        });
    }

    private void removeFullHologram() {
        MinionsPlugin plugin = MinionsPlugin.getInstance();
        if (!plugin.notifiedMinions.remove(minion)) {
            return;
        }

        NamespacedKey key = getHologramKey();
        minion.getWorld().getEntitiesByClass(ArmorStand.class).stream()
                .filter(stand -> stand.getPersistentDataContainer().has(key, PersistentDataType.STRING))
                .filter(stand -> minion.getUniqueId().toString().equals(stand.getPersistentDataContainer().get(key, PersistentDataType.STRING)))
                .forEach(ArmorStand::remove);
    }

    private NamespacedKey getHologramKey() {
        return new NamespacedKey(MinionsPlugin.getInstance(), "minion_holo_owner");
    }
}

