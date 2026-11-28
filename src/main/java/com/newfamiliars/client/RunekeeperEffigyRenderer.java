package com.newfamiliars.client;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.entity.misc.RunekeeperEffigy;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.TransformStack;
import io.redspace.ironsspellbooks.render.GeoLivingEntityRenderer;
import net.alshanex.familiarslib.render.FamiliarColorLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/** Stone copy of the Runekeeper. Uses geo/runekeeper_effigy.geo.json and textures/entity/runekeeper_effigy.png. */
public class RunekeeperEffigyRenderer extends GeoLivingEntityRenderer<RunekeeperEffigy> {
    public RunekeeperEffigyRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        this.shadowRadius = 0.3F;
        this.addRenderLayer(new FamiliarColorLayer(this, 0,
                NewFamiliarsMod.id("textures/entity/layers/runekeeper_effigy_rune_glow_layer.png"),
                NewFamiliarsMod.id("textures/entity/layers/runekeeper_effigy_rune_glow_layer_bw.png")).glowing());
    }

    public static class Model extends GeoModel<RunekeeperEffigy> {
        private static final ResourceLocation MODEL = NewFamiliarsMod.id("geo/runekeeper_effigy.geo.json");
        private static final ResourceLocation ANIMATIONS = NewFamiliarsMod.id("animations/runekeeper_effigy.animation.json");
        private static final ResourceLocation TEXTURE = NewFamiliarsMod.id("textures/entity/runekeeper_effigy.png");
        protected TransformStack transformStack = new TransformStack();

        @Override
        public ResourceLocation getModelResource(RunekeeperEffigy animatable) {
            return MODEL;
        }

        @Override
        public ResourceLocation getTextureResource(RunekeeperEffigy animatable) {
            return TEXTURE;
        }

        @Override
        public ResourceLocation getAnimationResource(RunekeeperEffigy animatable) {
            return ANIMATIONS;
        }

        @Override
        public void setCustomAnimations(RunekeeperEffigy entity, long instanceId, AnimationState<RunekeeperEffigy> animationState) {
            super.setCustomAnimations(entity, instanceId, animationState);
            if (!Minecraft.getInstance().isPaused()) {
                this.transformStack.popStack();
            }
        }
    }
}
