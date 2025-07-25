package com.dsalexan.oa.client;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ClientDamageAbsorptionMarkedEntities {
    private static final Map<UUID, Integer> UUIDToEntityID = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> timestamps = new ConcurrentHashMap<>();

    private static final long EXPIRY_TIME = 10_000;

    public static boolean isMarked(UUID uuid) { return UUIDToEntityID.containsKey(uuid); }

    /** Called by packet sync handler */
    public static void onSync(int entityID, UUID entityUUID, boolean marked) {
        if (marked) {
            UUIDToEntityID.put(entityUUID, entityID);
            timestamps.put(entityUUID, System.currentTimeMillis());
        } else {
            UUIDToEntityID.remove(entityUUID);
            timestamps.remove(entityUUID);
        }
    }

    // Clean expired entries and return a copy of the current map
    public static Map<UUID, Integer> getValidEntries() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<UUID, Long>> iterator = timestamps.entrySet().iterator();
        while(iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            if(now - entry.getValue() > EXPIRY_TIME) {
                UUIDToEntityID.remove(entry.getKey());
                iterator.remove();
            }
        }

        return Map.copyOf(UUIDToEntityID);
    }

    public static void logAllEntries() {
        System.out.println("--- [DEBUG] Map State ---");

        System.out.println("UUIDToEntityID (" + UUIDToEntityID.size() + " entries):");
        if (UUIDToEntityID.isEmpty()) {
            System.out.println("  <empty>");
        } else {
            for (Map.Entry<UUID, Integer> entry : UUIDToEntityID.entrySet()) {
                System.out.println("  " + entry.getKey() + " -> " + entry.getValue());
            }
        }

        System.out.println("timestamps (" + timestamps.size() + " entries):");
        if (timestamps.isEmpty()) {
            System.out.println("  <empty>");
        } else {
            for (Map.Entry<UUID, Long> entry : timestamps.entrySet()) {
                System.out.println("  " + entry.getKey() + " -> " + entry.getValue());
            }
        }
        System.out.println("--- [DEBUG] End of State ---");
    }
}
