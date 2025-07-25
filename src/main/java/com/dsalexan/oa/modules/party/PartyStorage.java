package com.dsalexan.oa.modules.party;

import com.dsalexan.oa.OA;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PartyStorage extends SavedData {
    private static final String DATA_NAME = OA.MOD_ID + ":party_data";

    /**
     * Get the PartyStorage instance
     * @return PartyStorage instance
     */
    public static PartyStorage getInstance() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server.overworld().getDataStorage().computeIfAbsent(PartyStorage::load, PartyStorage::new, DATA_NAME);
    }

    public PartyStorage() {}

    /**
     * Load parties from NBT
     * @param tag NBT tag to load from
     * @return PartyStorage instance
     */
    public static PartyStorage load(CompoundTag tag) {
        Map<UUID, Party> loadedParties = new HashMap<>();

        ListTag partyList = tag.getList("parties", Tag.TAG_COMPOUND);
        for (Tag t : partyList) {
            CompoundTag pt = (CompoundTag) t;

            UUID leader = pt.getUUID("leader");
            Party party = new Party(leader);

            ListTag memberList = pt.getList("members", Tag.TAG_STRING);
            for (Tag m : memberList) {
                party.addMember(UUID.fromString(m.getAsString()));
            }

            loadedParties.put(leader, party);
        }

        PartyManager.loadFromStorage(loadedParties); // load into runtime
        
        PartyStorage storage = new PartyStorage();
        OA.LOGGER.info("[" + OA.MOD_ID + "] Loaded " + loadedParties.size() + " parties from storage");
        return storage;
    }

    /**
     * Save parties to NBT
     * @param tag NBT tag to save to
     * @return NBT tag
     */
    @Override
    public CompoundTag save(CompoundTag tag) {
        var parties = PartyManager.getPartiesForStorage();

        ListTag partyList = new ListTag();
        for (Party party : parties.values()) {
            CompoundTag pt = new CompoundTag();
            pt.putUUID("leader", party.getLeader());

            ListTag members = new ListTag();
            for (UUID member : party.getMembers()) members.add(net.minecraft.nbt.StringTag.valueOf(member.toString()));

            pt.put("members", members);
            partyList.add(pt);
        }

        tag.put("parties", partyList);
        return tag;
    }

    /**
     * Mark the storage as dirty
     */
    public void markDirty() {
        setDirty();
    }
}
