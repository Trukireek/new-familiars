package com.newfamiliars.item;

import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.item.AbstractRuneItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Familiar shard. Same behavior as Alshanex's shards (e.g. ScorcherShard). */
public class NFShard extends AbstractRuneItem {
    private final Supplier<? extends EntityType<? extends AbstractSpellCastingPet>> type;

    public NFShard(Supplier<? extends EntityType<? extends AbstractSpellCastingPet>> type) {
        this.type = type;
    }

    @Override
    protected void spawnFamiliar(Level worldIn, Player player, BlockPos pos) {
        AbstractSpellCastingPet pet = type.get().create(worldIn);
        if (pet == null) {
            return;
        }
        pet.setIsImpostor(false);
        pet.setPos(pos.getCenter().add(0.0, 1.0, 0.0));
        pet.setYRot(-player.getYRot());
        worldIn.addFreshEntity(pet);
    }
}
