package com.newfamiliars.entity;

import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFBalance;
import com.newfamiliars.util.NFTags;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import net.alshanex.familiarslib.compendium.CompendiumAbility;
import net.alshanex.familiarslib.entity.AbstractTerrestrianSpellCastingPet;
import net.alshanex.familiarslib.util.familiars.EggColor;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** Inquisitor: Fire + Holy, Offensive Support, ground. */
public class InquisitorPetEntity extends AbstractTerrestrianSpellCastingPet {
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "gtbcs_geomancy_plus:solar_beam";
    public static final String NAME = "inquisitor_pet";

    public InquisitorPetEntity(EntityType<? extends AbstractTerrestrianSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.initializeAttackGoal(2);
        // Purge (part 1): Cleric's Salvation targeting - attack undead on sight, except zombie villagers.
        this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Monster.class, 10, false, false,
                entity -> entity.getType().is(EntityTypeTags.UNDEAD) && !(entity instanceof ZombieVillager)));
    }

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {
        NFTags.SpellSet s = NFTags.INQUISITOR;
        NFBalance.Entry b = PetHelper.balance(s);
        return new com.newfamiliars.entity.goal.DefensiveWizardAttackGoal(this, 1.25, b.interval()[0], b.interval()[1])
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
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
        return NFItems.INQUISITOR_TRINKET.get();
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.getSummoner() != null) {
            PetHelper.spawnSchoolBlastwave(this, SchoolRegistry.HOLY);
        }
    }

    @Override
    public void tick() {
        super.tick();
        // Purge (part 2): Cleric's Salvation - cure nearby zombie villagers.
        if (!this.level().isClientSide && this.getSummoner() != null && this.tickCount % 40 == 0) {
            ZombieVillager zombieVillager = this.level()
                    .getEntitiesOfClass(ZombieVillager.class, this.getBoundingBox().inflate(10.0), entity -> !entity.isConverting())
                    .stream()
                    .min(Comparator.comparingDouble(this::distanceTo))
                    .orElse(null);
            if (zombieVillager != null) {
                this.getLookControl().setLookAt(zombieVillager, 10.0F, 10.0F);
                this.triggerAnim("interact_controller", "interact");
                zombieVillager.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400, 5, false, false, true));
                zombieVillager.startConverting(this.getOwnerUUID(), 400);
            }
        }
    }

    @Override
    protected void triggerAdvancement(ServerPlayer player) {
        NFTriggers.INQUISITOR.get().trigger(player);
    }

    @Override
    public @Nullable Holder<Attribute> getPreferredPowerAttribute() {
        return AttributeRegistry.FIRE_SPELL_POWER;
    }

    @Override
    public int getEyeDyeLayerSlot() {
        return 0;
    }

    @Override
    public List<AbstractSpell> getCompendiumSpells() {
        return PetHelper.compendiumSpells(NFTags.INQUISITOR, List.of(PetHelper.spell(SIGNATURE_SPELL)));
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
        return PetHelper.abilities(NAME, "purge", "retribution");
    }

    @Override
    public EggColor getEggColor() {
        return EggColor.of(0xE8C15A);
    }
}
