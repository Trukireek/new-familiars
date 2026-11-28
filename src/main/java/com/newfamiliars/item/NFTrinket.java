package com.newfamiliars.item;

import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Familiar trinket. Same as Alshanex's trinkets: the familiar checks for it in getValidTrinket(). */
public class NFTrinket extends CurioBaseItem {
    private final String tooltipKey;

    public NFTrinket(String itemName) {
        super(ItemPropertiesHelper.equipment().stacksTo(1).rarity(Rarity.EPIC));
        this.tooltipKey = "tooltip.new_familiars." + itemName;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        tooltipComponents.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.WHITE));
    }
}
