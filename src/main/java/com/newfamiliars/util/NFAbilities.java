package com.newfamiliars.util;

import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.util.HelperMethods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.Comparator;

/**
 * Tick-based abilities, each a copy of the code in the Alshanex familiar named in its comment, with the effect swapped
 * where the new familiar needs a different one. Call from the familiar's tick() on the server.
 */
public final class NFAbilities {
    private static boolean ownerClose(AbstractSpellCastingPet pet) {
        return pet.getSummoner() != null && HelperMethods.horizontalDistanceSqr(pet.getSummoner(), pet.position()) < 400.0F;
    }

    /** Illusionist's Magic Trick: when the owner drops below 25% health, keep an effect (true invisibility) on them. */
    public static void magicTrick(AbstractSpellCastingPet pet) {
        if (pet.tickCount % 5 == 0 && ownerClose(pet) && pet.getSummoner().getHealth() < pet.getSummoner().getMaxHealth() * 0.25) {
            PetHelper.refreshEffect(pet.getSummoner(), MobEffectRegistry.TRUE_INVISIBILITY, 500);
        }
    }

    /** Summoner's True Vision: night vision for the owner, and blindness / darkness removed. */
    public static void trueVision(AbstractSpellCastingPet pet) {
        if (pet.tickCount % 5 == 0 && ownerClose(pet)) {
            LivingEntity owner = pet.getSummoner();
            PetHelper.refreshEffect(owner, MobEffects.NIGHT_VISION, 500);
            if (owner.hasEffect(MobEffects.BLINDNESS) || owner.hasEffect(MobEffects.DARKNESS)) {
                pet.triggerAnim("interact_controller", "interact");
                owner.removeEffect(MobEffects.BLINDNESS);
                owner.removeEffect(MobEffects.DARKNESS);
            }
        }
    }

    /** Frostling's Ice Heart (freezing immunity) and, optionally, Frozen Feet (frost walker), for the familiar and its owner. */
    public static void frostling(AbstractSpellCastingPet pet, boolean frozenFeet, boolean iceHeart) {
        if (pet.tickCount % 8 != 0) {
            return;
        }
        if (ownerClose(pet)) {
            LivingEntity owner = pet.getSummoner();
            if (iceHeart) {
                owner.removeEffect(MobEffectRegistry.CHILLED);
                owner.setTicksFrozen(0);
                owner.setIsInPowderSnow(false);
            }
            if (frozenFeet) {
                frostWalk(pet, owner);
            }
        }
        if (iceHeart) {
            pet.removeEffect(MobEffectRegistry.CHILLED);
            pet.setTicksFrozen(0);
        }
        if (frozenFeet) {
            frostWalk(pet, pet);
        }
    }

    /** Frostling's applyFrostWalkerEffect. */
    private static void frostWalk(AbstractSpellCastingPet pet, LivingEntity entity) {
        if (!entity.onGround()) {
            return;
        }
        BlockState ice = Blocks.FROSTED_ICE.defaultBlockState();
        BlockPos center = entity.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, -1, 2))) {
            if (pos.closerToCenterThan(entity.position(), 2.0)) {
                BlockState state = pet.level().getBlockState(pos);
                if (state.getBlock() == Blocks.WATER && state.getValue(LiquidBlock.LEVEL) == 0 && pet.level().isEmptyBlock(pos.above())
                        && ice.canSurvive(pet.level(), pos) && pet.level().isUnobstructed(ice, pos, CollisionContext.empty())) {
                    pet.level().setBlockAndUpdate(pos, ice);
                    pet.level().scheduleTick(pos, Blocks.FROSTED_ICE, Mth.nextInt(pet.getRandom(), 60, 120));
                }
            }
        }
    }

    /** Plague Doctor's Poison Blood (tick half): poison immunity and Spider Aspect (bonus damage to poisoned targets). */
    public static void poisonBlood(AbstractSpellCastingPet pet) {
        if (pet.tickCount % 8 != 0) {
            return;
        }
        if (ownerClose(pet)) {
            pet.getSummoner().removeEffect(MobEffects.POISON);
            PetHelper.refreshEffect(pet.getSummoner(), MobEffectRegistry.SPIDER_ASPECT, 500);
        }
        pet.removeEffect(MobEffects.POISON);
        pet.addEffect(new MobEffectInstance(MobEffectRegistry.SPIDER_ASPECT, 15, 0, false, false, true));
    }

    /** Scorcher's Heatproof pattern: keeps an immunity effect on the owner (in range) and the familiar. */
    public static void immunity(AbstractSpellCastingPet pet, Holder<MobEffect> effect) {
        if (pet.tickCount % 5 == 0) {
            if (ownerClose(pet)) {
                PetHelper.refreshEffect(pet.getSummoner(), effect, 500);
            }
            pet.addEffect(new MobEffectInstance(effect, 20, 0, false, false, true));
        }
    }

    /** Dragoon's Dragon Heart: heals 1 health every 3 seconds while not resting in a bed. */
    public static void dragonHeart(AbstractSpellCastingPet pet) {
        if (pet.tickCount % 60 == 0 && !pet.isOnBed() && pet.getHealth() < pet.getMaxHealth()) {
            pet.heal(1.0F);
        }
    }

    /** Cleric's Salvation: cures the nearest zombie villager. (The undead targeting goal is added in registerGoals.) */
    public static void salvation(AbstractSpellCastingPet pet) {
        if (pet.getSummoner() != null && pet.tickCount % 40 == 0) {
            ZombieVillager zombieVillager = pet.level().getEntitiesOfClass(ZombieVillager.class, pet.getBoundingBox().inflate(10.0), e -> !e.isConverting())
                    .stream().min(Comparator.comparingDouble(pet::distanceTo)).orElse(null);
            if (zombieVillager != null) {
                pet.getLookControl().setLookAt(zombieVillager, 10.0F, 10.0F);
                pet.triggerAnim("interact_controller", "interact");
                zombieVillager.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400, 5, false, false, true));
                zombieVillager.startConverting(pet.getOwnerUUID(), 400);
            }
        }
    }

    private NFAbilities() {
    }
}
