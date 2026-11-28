package com.newfamiliars.effect;

import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Passive effect a familiar keeps on itself and its owner, like Scorcher's Heatproof does with Fire Resistance.
 * While active, damage whose type is in {@link #immuneTo()} is cancelled (see NFServerEvents).
 */
public class ImmunityEffect extends MobEffect {
    private final TagKey<DamageType> immuneTo;

    public ImmunityEffect(int color, TagKey<DamageType> immuneTo) {
        super(MobEffectCategory.BENEFICIAL, color);
        this.immuneTo = immuneTo;
    }

    public TagKey<DamageType> immuneTo() {
        return immuneTo;
    }
}
