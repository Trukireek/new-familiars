package com.newfamiliars.entity;

import net.minecraft.world.entity.LivingEntity;

/** Familiars with a Molten Heart-style ability (something happens to whoever hits them). Called from NFServerEvents. */
public interface NFOnHit {
    void onHurtBy(LivingEntity attacker);
}
