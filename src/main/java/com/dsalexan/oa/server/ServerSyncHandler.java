package com.dsalexan.oa.server;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ServerSyncHandler {
    private static final Map<UUID, Map<UUID, Long>> lastSyncs = new HashMap<>();
    private static final long SYNC_COOLDOWN_MS = 5_000;

    public static Map<UUID, Map<UUID, Long>> getLastSyncs() { return lastSyncs; }

    public static long getSyncCooldownMs() { return SYNC_COOLDOWN_MS; }
}
