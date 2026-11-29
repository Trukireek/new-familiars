package com.newfamiliars.entity;

import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFColorData;
import com.newfamiliars.util.NFBalance;
import com.newfamiliars.util.NFTags;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.melee.AttackAnimationData;
import net.alshanex.alshanex_familiars.util.familiars.AlshanexFamiliarGoals;
import net.alshanex.familiarslib.compendium.CompendiumAbility;
import net.alshanex.familiarslib.entity.AbstractFlyingMeleeSpellCastingPet;
import net.alshanex.familiarslib.util.familiars.EggColor;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.FlyingSkirmisherAttackGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Riftwalker: Lightning + Ender, Assassin, flying-melee (built like the Dragoon). */
public class RiftwalkerPetEntity extends AbstractFlyingMeleeSpellCastingPet {
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "discerning_the_eldritch:esoteric_edge";
    public static final String NAME = "riftwalker_pet";

    public RiftwalkerPetEntity(EntityType<? extends AbstractFlyingMeleeSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.initializeAttackGoal(2);
        // Rift Strike: Dragoon's Protector.
        this.goalSelector.addGoal(1, new AlshanexFamiliarGoals.ProtectiveSwapGoal(this, this::getSummoner, 4.0, 10));
    }

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {
        NFTags.SpellSet s = NFTags.RIFTWALKER;
        NFBalance.Entry b = PetHelper.balance(s);
        return new com.newfamiliars.entity.goal.DefensiveSkirmisherAttackGoal<>(this, 1.25F, b.interval()[0], b.interval()[1])
                .setGapCloserSpell(SpellRegistry.SHADOW_SLASH.get(), (int) max)
                .setGapCloserDistance(3.0)
                .setPreferredDistance(6.0F)
                .setDisengageDistance(8.0F)
                .setEngageCooldown(30)
                .setMaxCombosPerEngage(2)
                .setMaxEngageTicks(60)
                .setMaxDisengageTicks(50)
                .setThreatAwarenessRadius(12.0F)
                .setCrowdedThreshold(3)
                .setMoveset(List.of(new AttackAnimationData(20, "melee_attack_1", new int[]{6}), new AttackAnimationData(20, "melee_attack_2", new int[]{10})))
                .setComboChance(0.4F)
                .setMeleeAttackInverval(15, 20)
                .setMeleeMovespeedModifier(1.5F)
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setIsFlying()
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setSpellQuality(min, max);
    }

    /** Weapon cosmetic slot, like Alshanex's Archmage/Mage/Summoner (rendered on the left_weapon bone). */
    @Override
    public boolean canHoldCosmeticWeapon() {
        return true;
    }

    /** Helmet cosmetic slot, like Alshanex's familiars (rendered on the armorBipedHead bone). */
    @Override
    public boolean canWearCosmeticHat() {
        return true;
    }

    @Override
    protected Item getValidTrinket() {
        return NFItems.RIFTWALKER_TRINKET.get();
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0)
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.ENTITY_INTERACTION_RANGE, 3.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public @Nullable Holder<Attribute> getPreferredPowerAttribute() {
        return AttributeRegistry.LIGHTNING_SPELL_POWER;
    }

    @Override
    public void tick() {
        super.tick();
        // Arc Shield: Archmage's Shulker Protection.
        if (this.tickCount % 5 == 0 && !this.level().isClientSide) {
            List<ShulkerBullet> bullets = this.level().getEntitiesOfClass(ShulkerBullet.class, this.getBoundingBox().inflate(10.0));
            if (!bullets.isEmpty()) {
                this.triggerAnim("interact_controller", "interact");
                for (ShulkerBullet bullet : bullets) {
                    MagicManager.spawnParticles(this.level(), ParticleTypes.ELECTRIC_SPARK, bullet.getX(), bullet.getY(), bullet.getZ(), 25, 0.4, 0.8, 0.4, 0.03, false);
                    bullet.remove(Entity.RemovalReason.DISCARDED);
                }
            }
        }
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.getSummoner() != null) {
            PetHelper.spawnSchoolBlastwave(this, SchoolRegistry.LIGHTNING);
        }
    }

    // Flying-melee body behavior, as on the Dragoon.
    @Override
    public boolean hasEffect(Holder<MobEffect> effect) {
        return effect.is(MobEffects.SLOW_FALLING) || super.hasEffect(effect);
    }

    @Override
    public boolean shouldAlwaysAnimateLegs() {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected void triggerAdvancement(ServerPlayer player) {
        NFTriggers.RIFTWALKER.get().trigger(player);
    }

    @Override
    protected void initializeLayerColors(LevelReader level, @Nullable MobSpawnType reason) {
        NFColorData.RIFTWALKER.applyTo(this, level);
    }

    @Override
    public int getEyeDyeLayerSlot() {
        return 1;
    }

    @Override
    public List<AbstractSpell> getCompendiumSpells() {
        return PetHelper.compendiumSpells(NFTags.RIFTWALKER, List.of(SpellRegistry.SHADOW_SLASH.get(), PetHelper.spell(SIGNATURE_SPELL)));
    }

    @Override
    public List<Component> getCompendiumDescription() {
        return PetHelper.description(NAME);
    }

    @Override
    public List<Component> getCompendiumObtaining() {
        return PetHelper.obtaining(NAME);
    }

    @Override
    public List<CompendiumAbility> getCompendiumAbilities() {
        return PetHelper.abilities(NAME, "rift_strike", "arc_shield");
    }

    @Override
    public float getCompendiumPreviewOffsetY() {
        return -0.1F;
    }

    @Override
    public float getSleepingOffsetY() {
        return -0.3F;
    }

    @Override
    public EggColor getEggColor() {
        return EggColor.of(0x9B59FF);
    }
}
