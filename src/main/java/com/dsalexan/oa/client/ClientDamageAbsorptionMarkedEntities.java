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
}
