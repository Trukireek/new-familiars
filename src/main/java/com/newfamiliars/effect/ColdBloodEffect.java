package com.newfamiliars.effect;

import com.newfamiliars.registry.NFEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Rimeblood's Cold Blood. Adapted from Iron's Spider Aspect (which the Plague Doctor's Poison Blood grants):
 * same damage bonus per level, but against slowed targets instead of poisoned ones.
 */
@EventBusSubscriber(modid = "new_familiars")
public class ColdBloodEffect extends MobEffect {
    public static final float DAMAGE_PER_LEVEL = 0.05F;

    public ColdBloodEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @SubscribeEvent
    public static void increaseDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof LivingEntity attacker
                && attacker.hasEffect(NFEffects.COLD_BLOOD)
                && event.getEntity().hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            int lvl = attacker.getEffect(NFEffects.COLD_BLOOD).getAmplifier() + 1;
            event.setAmount(event.getAmount() * (1.0F + DAMAGE_PER_LEVEL * lvl));
        }
    }
}
