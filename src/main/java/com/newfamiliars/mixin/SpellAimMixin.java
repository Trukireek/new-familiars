package com.newfamiliars.mixin;

import com.newfamiliars.NewFamiliarsMod;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Iron's points a casting mob at its target's eyes. Some add-on spells aim at the block the caster is looking at, so
 * from a small familiar that line runs over the target and the spell lands behind it. For spells in the
 * new_familiars:aim_low spell tag (chosen by measuring each spell both ways), our familiars aim at the lower part of
 * the target instead. Every other spell, and every other mob, is unchanged.
 */
@Mixin(value = AbstractSpellCastingMob.class, remap = false)
public abstract class SpellAimMixin {
    private static final TagKey<AbstractSpell> AIM_LOW = new TagKey<>(SpellRegistry.SPELL_REGISTRY_KEY, NewFamiliarsMod.id("aim_low"));

    @Shadow
    private @Nullable SpellData castingSpell;

    @Redirect(method = "forceLookAtTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getEyeY()D", ordinal = 0))
    private double new_familiars$aimLow(LivingEntity target) {
        Object self = this;
        if (self instanceof LivingEntity caster && BuiltInRegistries.ENTITY_TYPE.getKey(caster.getType()).getNamespace().equals(NewFamiliarsMod.MODID)
                && this.castingSpell != null) {
            Boolean override = com.newfamiliars.util.NFAim.TEST_OVERRIDE.get(caster.getUUID());
            boolean low = override != null ? override
                    : SpellRegistry.REGISTRY.wrapAsHolder(this.castingSpell.getSpell()).is(AIM_LOW);
            if (low) {
                return target.getY() + target.getBbHeight() * 0.2;
            }
        }
        return target.getEyeY();
    }
}
