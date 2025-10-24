package me.farhan.minions.types;

import org.bukkit.Material;

public class MinionType {
    private final String id;
    private final String displayName;
    private final Material blockType;
    private final String skin;
    private final Material tool;
    private final int storageSize;
    private final Material drop;
    private final int actionIntervalTicks;

    public MinionType(String id, String displayName, Material blockType, String skin, Material tool, int storageSize, Material drop, int actionIntervalTicks) {
        this.id = id;
        this.displayName = displayName;
        this.blockType = blockType;
        this.skin = skin;
        this.tool = tool;
        this.storageSize = storageSize;
        this.drop = drop;
        this.actionIntervalTicks = actionIntervalTicks;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Material getBlockType() { return blockType; }
    public String getSkin() { return skin; }
    public Material getTool() { return tool; }
    public int getStorageSize() { return storageSize; }
    public Material getDrop() { return drop; }
    public int getActionIntervalTicks() { return actionIntervalTicks; }
}
