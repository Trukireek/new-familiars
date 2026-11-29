package com.newfamiliars.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newfamiliars.NewFamiliarsMod;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidRenderer;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import io.redspace.ironsspellbooks.render.SpellRenderingHelper;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.render.FamiliarColorLayer;
import net.alshanex.familiarslib.render.FamiliarHatLayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Shared renderer for the new familiars, following Alshanex's familiar renderers.
 * Each tintable layer expects textures/entity/layers/<name>_<layer>_layer.png and <name>_<layer>_layer_bw.png
 * (Alshanex's naming). Familiars with fullbright base parts also ship textures/entity/<name>_glowmask.png.
 */
public class NFPetRenderer<T extends AbstractSpellCastingPet> extends HumanoidRenderer<T> {
    /** A tintable layer: texture suffix, color slot, and whether it renders fullbright. */
    public record ColorLayer(String suffix, int slot, boolean glowing) {
    }

    private final ResourceLocation texture;
    private double flyingOffset = 0.0;

    public NFPetRenderer(EntityRendererProvider.Context context, String name, ColorLayer... layers) {
        this(context, name, false, layers);
    }

    public NFPetRenderer(EntityRendererProvider.Context context, String name, boolean hasGlowmask, ColorLayer... layers) {
        super(context, new NFPetModel<>(name));
        this.shadowRadius = 0.3F;
        this.texture = NewFamiliarsMod.id("textures/entity/" + name + ".png");
        for (ColorLayer layer : layers) {
            FamiliarColorLayer colorLayer = new FamiliarColorLayer(this, layer.slot(),
                    NewFamiliarsMod.id("textures/entity/layers/" + name + "_" + layer.suffix() + "_layer.png"),
                    NewFamiliarsMod.id("textures/entity/layers/" + name + "_" + layer.suffix() + "_layer_bw.png"));
            this.addRenderLayer(layer.glowing() ? colorLayer.glowing() : colorLayer);
        }
        if (hasGlowmask) {
            this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        }
        this.addRenderLayer(new FamiliarHatLayer<>(this));
    }

    /** Cosmetic weapon slot on the left_weapon bone: the same placement Alshanex's Archmage/Mage/Summoner use. */
    public NFPetRenderer<T> withWeapon() {
        this.addRenderLayer(new net.alshanex.familiarslib.render.FamiliarCosmeticLayer<>(this).weapon(
                net.alshanex.familiarslib.render.FamiliarCosmeticLayer.Placement.on("left_weapon").offset(0.0F, -2.0F, 0.0F)
                        .rotation(270.0F, 0.0F, 0.0F).scale(1.8F).hideBone()));
        return this;
    }

    /** Flying-melee familiars hover above their hitbox, like the Dragoon. */
    public NFPetRenderer<T> withFlyingOffset(double offset) {
        this.flyingOffset = offset;
        return this;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    public Vec3 getRenderOffset(T entity, float partialTicks) {
        if (flyingOffset == 0.0) {
            return super.getRenderOffset(entity, partialTicks);
        }
        return super.getRenderOffset(entity, partialTicks).add(0.0, entity.isOnBed() ? flyingOffset * 0.6 : flyingOffset, 0.0);
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        SpellRenderingHelper.renderSpellHelper(ClientMagicData.getSyncedSpellData(this.animatable), this.animatable, poseStack, bufferSource, partialTick);
    }

    @Override
    public RenderType getRenderType(T animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return animatable.isInvisible() ? RenderType.itemEntityTranslucentCull(texture) : RenderType.entityCutout(texture);
    }
}
