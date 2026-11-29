package com.newfamiliars.entity;

import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFColorData;
import com.newfamiliars.util.NFBalance;
import com.newfamiliars.util.NFTags;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.SupportMob;
import io.redspace.ironsspellbooks.entity.mobs.goals.FindSupportableTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardSupportGoal;
import io.redspace.ironsspellbooks.util.ModTags;
import net.alshanex.familiarslib.compendium.CompendiumAbility;
import net.alshanex.familiarslib.entity.AbstractFlyingSpellCastingPet;
import net.alshanex.familiarslib.util.HelperMethods;
import net.alshanex.familiarslib.util.familiars.EggColor;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.ApplyRandomEffectGoal;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.FlyingWizardAttackGoal;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Seraph: Holy + Wind, Healing / Mobility, flying. Requires Wind Spellbooks. Uses the Cleric's healing/buffing support setup. */
public class SeraphPetEntity extends AbstractFlyingSpellCastingPet implements SupportMob {
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "somakespells:sovereign_armory";
    public static final String NAME = "seraph_pet";
    public GoalSelector supportTargetSelector;
    LivingEntity supportTarget;
    private int regenTimer = 0;

    public SeraphPetEntity(EntityType<? extends AbstractFlyingSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        List<AbstractSpell> healingSpells = HelperMethods.getSpellsFromTag(NFTags.SERAPH_HEALING);
        List<AbstractSpell> buffingSpells = HelperMethods.getSpellsFromTag(NFTags.SERAPH_BUFFING);
        this.goalSelector.addGoal(2, new WizardSupportGoal<>(this, 1.25, 100, 180).setSpells(healingSpells, buffingSpells));
        this.initializeAttackGoal(2);
        // Heavenly Breeze: Lightning Mage's Charge Owner, with Regeneration instead of Charged.
        this.goalSelector.addGoal(2, new ApplyRandomEffectGoal(this, this::getSummoner,
                List.of(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, false, false)), 600));
        this.supportTargetSelector = new GoalSelector(this.level().getProfilerSupplier());
        this.supportTargetSelector.addGoal(0, new FindSupportableTargetGoal<>(this, LivingEntity.class, true,
                mob -> mob.getHealth() * 1.6F < mob.getMaxHealth() && (mob.getType().is(ModTags.VILLAGE_ALLIES) || mob instanceof Player)));
    }

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {
        NFTags.SpellSet s = NFTags.SERAPH;
        NFBalance.Entry b = PetHelper.balance(s);
        return new com.newfamiliars.entity.goal.DefensiveFlyingWizardAttackGoal(this, 1.0, b.interval()[0], b.interval()[1])
                .setPreferredHeight(4.0F)
                .setCombatRanges(5.0F, 7.0F, 10.0F)
                .setThreatAwarenessRadius(10.0F)
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setIsFlying()
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setAllowFleeing(true)
                .setSpellQuality(min, max);
    }

    /** Helmet cosmetic slot, like Alshanex's familiars (rendered on the armorBipedHead bone). */
    @Override
    public boolean canWearCosmeticHat() {
        return true;
    }

    @Override
    protected Item getValidTrinket() {
        return NFItems.SERAPH_TRINKET.get();
    }

    @Override
    protected void clericSetGoal(ServerPlayer player) {
        this.setSupportTarget(player);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.MAX_HEALTH, 25.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.FLYING_SPEED, 0.12F)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public @Nullable LivingEntity getSupportTarget() {
        return this.supportTarget;
    }

    @Override
    public void setSupportTarget(LivingEntity target) {
        this.supportTarget = target;
    }

    @Override
    public void tick() {
        super.tick();
        // The heal target is only set when tamed/hatched and isn't saved, so it is lost after the familiar is
        // stored and re-summoned or the world reloads. Fall back to the owner so healing keeps working.
        if (!this.level().isClientSide && this.tickCount % 20 == 0) {
            LivingEntity owner = this.getSummoner();
            if (owner != null && (this.supportTarget == null || !this.supportTarget.isAlive() || this.supportTarget.level() != this.level())) {
                this.setSupportTarget(owner);
            }
        }
        // Blessed Wings: Dragoon's Dragon Heart.
        if (!this.level().isClientSide && this.isAlive()) {
            this.regenTimer++;
            if (!this.isOnBed() && this.regenTimer >= 60) {
                this.regenTimer = 0;
                if (this.getHealth() < this.getMaxHealth()) {
                    this.heal(1.0F);
                }
            }
        }
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.getSummoner() != null) {
            PetHelper.spawnSchoolBlastwave(this, SchoolRegistry.HOLY);
        }
    }

    @Override
    protected void triggerAdvancement(ServerPlayer player) {
        NFTriggers.SERAPH.get().trigger(player);
    }

    @Override
    public @Nullable Holder<Attribute> getPreferredPowerAttribute() {
        return AttributeRegistry.HOLY_SPELL_POWER;
    }

    @Override
    protected void initializeLayerColors(LevelReader level, @Nullable MobSpawnType reason) {
        NFColorData.SERAPH.applyTo(this, level);
    }

    @Override
    public int getEyeDyeLayerSlot() {
        return 2;
    }

    @Override
    public List<AbstractSpell> getCompendiumSpells() {
        return PetHelper.compendiumSpells(NFTags.SERAPH, java.util.stream.Stream.concat(java.util.stream.Stream.concat(
                HelperMethods.getSpellsFromTag(NFTags.SERAPH_HEALING).stream(),
                HelperMethods.getSpellsFromTag(NFTags.SERAPH_BUFFING).stream()), java.util.stream.Stream.of(PetHelper.spell(SIGNATURE_SPELL))).toList());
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
        return PetHelper.abilities(NAME, "heavenly_breeze", "blessed_wings");
    }

    @Override
    public EggColor getEggColor() {
        return EggColor.of(0xFFF4D6);
    }
}
