package com.newfamiliars.client;

import com.newfamiliars.NewFamiliarsMod;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.TransformStack;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

/**
 * GeckoLib model for a familiar. Expects (to be supplied later):
 * assets/new_familiars/geo/<name>.geo.json, animations/<name>.animation.json, textures/entity/<name>.png
 */
public class NFPetModel<T extends AbstractSpellCastingPet> extends DefaultedEntityGeoModel<T> {
    private final ResourceLocation model;
    private final ResourceLocation animations;
    private final ResourceLocation texture;
    protected TransformStack transformStack = new TransformStack();

    public NFPetModel(String name) {
        super(NewFamiliarsMod.id(name));
        this.model = NewFamiliarsMod.id("geo/" + name + ".geo.json");
        this.animations = NewFamiliarsMod.id("animations/" + name + ".animation.json");
        this.texture = NewFamiliarsMod.id("textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return model;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return animations;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return texture;
    }

    @Override
    public void setCustomAnimations(T entity, long instanceId, AnimationState<T> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        if (!Minecraft.getInstance().isPaused() && entity.shouldBeExtraAnimated()) {
            this.transformStack.popStack();
        }
    }
}
