package com.newfamiliars.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Dev-only hook for the spell measurement test: forces low (true) or eye (false) aim for a given caster. */
public final class NFAim {
    public static final Map<UUID, Boolean> TEST_OVERRIDE = new ConcurrentHashMap<>();

    private NFAim() {
    }
}
