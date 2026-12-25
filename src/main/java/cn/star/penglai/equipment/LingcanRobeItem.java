package cn.star.penglai.equipment;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class LingcanRobeItem extends ArmorItem {
    public LingcanRobeItem(Properties properties) {
        super(PenglaiArmorMaterials.LINGCAN, Type.CHESTPLATE, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.penglai.lingcan_robe").withStyle(ChatFormatting.GRAY));
    }
}
