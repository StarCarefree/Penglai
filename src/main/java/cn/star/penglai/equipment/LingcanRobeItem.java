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
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.penglai.lingcan_robe.shift").withStyle(ChatFormatting.DARK_AQUA));
        } else {
            tooltip.add(Component.translatableWithFallback("tooltip.penglai.hold_shift", "[按住 Shift 查看详情]")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
