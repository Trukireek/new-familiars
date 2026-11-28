package com.newfamiliars.entity.goal;

import com.newfamiliars.entity.misc.RunekeeperEffigy;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;

/** Runekeeper's Stone Effigy. Alshanex's DecoyGoal, spawning a RunekeeperEffigy and crumbling-stone particles. */
public class StoneEffigyGoal extends Goal {
    private final AbstractSpellCastingPet pet;
    private final int interval;
    private int tickCounter;

    public StoneEffigyGoal(AbstractSpellCastingPet pet, int interval) {
        this.pet = pet;
        this.interval = interval;
        this.tickCounter = 0;
    }

    @Override
    public boolean canUse() {
        return ++this.tickCounter >= this.interval && this.pet.getHealth() <= this.pet.getMaxHealth() / 2.0F && this.pet.canExecuteGoalsInHouse();
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        this.tickCounter = 0;
        this.pet.triggerAnim("interact_controller", "interact");
        if (this.pet.level() instanceof ServerLevel level) {
            this.pet.addEffect(new MobEffectInstance(MobEffectRegistry.TRUE_INVISIBILITY, 100, 0, false, false, true));
            this.pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 5, false, false, true));
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()),
                    this.pet.getX(), this.pet.getY() + 0.5, this.pet.getZ(), 40, 0.3, 0.5, 0.3, 0.1);
            RunekeeperEffigy effigy = new RunekeeperEffigy(level, this.pet);
            effigy.moveTo(this.pet.position());
            effigy.setYRot(this.pet.getYRot());
            level.addFreshEntity(effigy);
        }
    }
}
