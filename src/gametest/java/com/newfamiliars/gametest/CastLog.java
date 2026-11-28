package com.newfamiliars.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Test-only record of every spell a mob actually started casting (filled by CastLogMixin). */
public final class CastLog {
    public static final Map<UUID, List<String>> CASTS = new ConcurrentHashMap<>();
    public static final Map<UUID, List<String>> REJECTED = new ConcurrentHashMap<>();

    public static void record(UUID id, String spell, boolean started) {
        (started ? CASTS : REJECTED).computeIfAbsent(id, k -> new ArrayList<>()).add(spell);
    }

    private CastLog() {
    }
}
