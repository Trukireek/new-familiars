package com.newfamiliars.entity.misc;

import com.newfamiliars.registry.NFEntities;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.render.LayerColorHolder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Runekeeper's Stone Effigy. Adapted from Alshanex's IllusionistDecoy: taunts nearby mobs and explodes when hit.
 * Changes: geo (Fissure) damage source instead of fire, stone debris instead of fiery explosion particles,
 * copies the rune glow layer instead of the hat layer.
 */
public class RunekeeperEffigy extends LivingEntity implements GeoEntity, LayerColorHolder {
    private static final ResourceLocation GEO_DAMAGE_SPELL = ResourceLocation.fromNamespaceAndPath("gtbcs_geomancy_plus", "fissure");
    private static final EntityDataAccessor<Integer> DATA_RUNE_COLOR = SynchedEntityData.defineId(RunekeeperEffigy.class, EntityDataSerializers.INT);
    @Nullable
    private LivingEntity owner;
    @Nullable
    private UUID ownerUUID;
    private int age;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public RunekeeperEffigy(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    public RunekeeperEffigy(Level level, LivingEntity pet) {
        this(NFEntities.RUNEKEEPER_EFFIGY.get(), level);
        this.setOwner(pet);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RUNE_COLOR, -1);
    }

    @Override
    public int getLayerColor(int slot) {
        return slot == 0 ? this.entityData.get(DATA_RUNE_COLOR) : -1;
    }

    public void setRuneColor(int rgb) {
        this.entityData.set(DATA_RUNE_COLOR, rgb);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            if (this.age % 10 == 0 && this.getOwner() != null) {
                List<Mob> mobs = this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(10.0), entity -> entity != this.getOwner());
                for (Mob mob : mobs) {
                    if (!(mob instanceof AbstractSpellCastingPet)) {
                        mob.setTarget(this);
                    }
                }
            }
            if (this.age > 200) {
                this.discard();
            }
        }
        this.age++;
    }

    private DamageSource effigyDamageSource() {
        AbstractSpell geoSpell = SpellRegistry.getSpell(GEO_DAMAGE_SPELL);
        AbstractSpell spell = geoSpell == null || geoSpell == SpellRegistry.none() ? SpellRegistry.FIREBALL_SPELL.get() : geoSpell;
        return spell.getDamageSource(this, this.getOwner());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && this.getOwner() != null) {
            float explosionRadius = 4.0F;
            float explosionRadiusSqr = explosionRadius * explosionRadius;
            List<Entity> entities = this.level().getEntities(this, this.getBoundingBox().inflate(explosionRadius),
                    entity -> entity != this.getOwner() && !(entity instanceof RunekeeperEffigy));
            Vec3 losPoint = Utils.raycastForBlock(this.level(), this.position(), this.position().add(0.0, 2.0, 0.0), ClipContext.Fluid.NONE).getLocation();

            for (Entity entity : entities) {
                double distanceSqr = entity.distanceToSqr(this.position());
                if (distanceSqr < explosionRadiusSqr && Utils.hasLineOfSight(this.level(), losPoint, entity.getBoundingBox().getCenter(), true)) {
                    double p = 1.0 - distanceSqr / explosionRadiusSqr;
                    float damage = (float) ((this.getOwner().getMaxHealth() - this.getOwner().getHealth()) / 2.0F * p);
                    DamageSources.applyDamage(entity, damage, this.effigyDamageSource());
                }
            }

            if (ServerConfigs.SPELL_GREIFING.get()) {
                Explosion explosion = new Explosion(this.level(), null, this.effigyDamageSource(), null,
                        this.getX(), this.getY(), this.getZ(), explosionRadius / 2.0F, false, Explosion.BlockInteraction.DESTROY,
                        ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE);
                if (!NeoForge.EVENT_BUS.post(new ExplosionEvent.Start(this.level(), explosion)).isCanceled()) {
                    explosion.explode();
                    explosion.finalizeExplosion(false);
                }
            }

            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()),
                        this.getX(), this.getY() + 0.5, this.getZ(), 80, explosionRadius / 3.0, 0.5, explosionRadius / 3.0, 0.15);
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            }
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 4.0F, (1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F) * 0.7F);
        }

        this.discard();
        return super.hurt(source, amount);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.age = tag.getInt("Age");
        if (tag.hasUUID("Owner")) {
            this.ownerUUID = tag.getUUID("Owner");
        }
        if (tag.contains("RuneColor", 3)) {
            this.setRuneColor(tag.getInt("RuneColor"));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Age", this.age);
        if (this.ownerUUID != null) {
            tag.putUUID("Owner", this.ownerUUID);
        }
        tag.putInt("RuneColor", this.getLayerColor(0));
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return Collections.singleton(ItemStack.EMPTY);
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUUID = owner == null ? null : owner.getUUID();
        if (owner instanceof AbstractSpellCastingPet familiar) {
            this.setRuneColor(familiar.getLayerColor(0));
        }
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            if (serverLevel.getEntity(this.ownerUUID) instanceof LivingEntity living) {
                this.owner = living;
            }
        }
        return this.owner;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
