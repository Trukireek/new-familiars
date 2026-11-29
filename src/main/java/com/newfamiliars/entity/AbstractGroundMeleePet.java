package com.newfamiliars.entity;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.entity.mobs.IAnimatedAttacker;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.entity.AbstractTerrestrianSpellCastingPet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Ground melee familiar. FamiliarsLib only ships a flying melee base (the Dragoon's); this is FamiliarsLib's
 * terrestrial base plus the exact melee-animation and spell-power-to-damage code from AbstractFlyingMeleeSpellCastingPet.
 * The attack goal is FamiliarsLib's own MeleeSpellCastWarlockAttackGoal.
 */
public abstract class AbstractGroundMeleePet extends AbstractTerrestrianSpellCastingPet implements IAnimatedAttacker {
    private static final ResourceLocation SPELL_POWER_DAMAGE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("familiarslib", "spell_power_damage_boost");
    private RawAnimation animationToPlay = null;
    private final AnimationController<AbstractGroundMeleePet> meleeController = new AnimationController<>(this, "melee_animations", 0, this::meleePredicate);

    protected AbstractGroundMeleePet(EntityType<? extends AbstractSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount % 20 == 0) {
            this.updateSpellPowerDamageModifier();
        }
    }

    private void updateSpellPowerDamageModifier() {
        AttributeInstance attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null) {
            double spellPower = this.getAttributeValue(AttributeRegistry.SPELL_POWER);
            attackDamage.removeModifier(SPELL_POWER_DAMAGE_MODIFIER_ID);
            double multiplier = spellPower - 1.0;
            if (multiplier > 0.0) {
                attackDamage.addTransientModifier(new AttributeModifier(SPELL_POWER_DAMAGE_MODIFIER_ID, multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }
    }

    @Override
    public void playAnimation(String animationId) {
        this.animationToPlay = RawAnimation.begin().thenPlay(animationId);
    }

    private PlayState meleePredicate(AnimationState<AbstractGroundMeleePet> state) {
        AnimationController<AbstractGroundMeleePet> controller = state.getController();
        if (this.animationToPlay != null) {
            controller.forceAnimationReset();
            controller.setAnimation(this.animationToPlay);
            this.animationToPlay = null;
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(this.meleeController);
        super.registerControllers(registrar);
    }

    @Override
    public boolean isAnimating() {
        return this.meleeController.getAnimationState() != AnimationController.State.STOPPED || super.isAnimating();
    }
}
