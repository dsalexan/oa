package com.dsalexan.oa.capabilities.damage_absorption;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DamageAbsorptionData {
    private static String TAG_KEY = "DamageAbsorptionTargets";

    private final Set<UUID> markedEntities = new HashSet<>();

    public boolean isMarked(UUID entityID) {
        return markedEntities.contains(entityID);
    }

    public void setMarked(UUID entityID, boolean state) {
        if (state) markedEntities.add(entityID);
        else markedEntities.remove(entityID);
    }

    public void mark(UUID entityID) { setMarked(entityID, true); }

    public void unmark(UUID entityID) {
        setMarked(entityID, false);
    }

    public Set<UUID> getMarkedEntities() {return this.markedEntities;}

    public CompoundTag save() {
        /**
         * A CompoundTag is a data structure used by Minecraft to store named values, like a dictionary or JSON object.
         * It is part of the NBT system (Named Binary Tag), which Minecraft uses to store:
         *  - Entity data (player health, inventory)
         *  - Block entity data (chest contents)
         *  - World and chunk data
         *  - Forge Capabilities
         *  - Items, attributes, custom data, etc...
         */
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (UUID uuid : markedEntities) list.add(StringTag.valueOf(uuid.toString()));

        tag.put(TAG_KEY, list);
        return tag;
    }

    public void load(CompoundTag tag) {
        markedEntities.clear();
        ListTag list = tag.getList(TAG_KEY, Tag.TAG_STRING);
        for (Tag entry : list) markedEntities.add(UUID.fromString(entry.getAsString()));
    }
}
