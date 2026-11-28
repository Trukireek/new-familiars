package com.newfamiliars.gametest.mixin;

import com.newfamiliars.gametest.CastLog;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractSpellCastingMob.class, remap = false)
public abstract class CastLogMixin {
    @Shadow
    private SpellData castingSpell;

    @Inject(method = "initiateCastSpell", at = @At("RETURN"))
    private void new_familiars$logCast(AbstractSpell spell, int spellLevel, CallbackInfo ci) {
        AbstractSpellCastingMob self = (AbstractSpellCastingMob) (Object) this;
        if (!self.level().isClientSide && spell != null) {
            CastLog.record(self.getUUID(), spell.getSpellResource().toString(), this.castingSpell != null);
        }
    }
}
