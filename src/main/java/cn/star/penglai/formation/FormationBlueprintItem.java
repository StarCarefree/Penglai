package cn.star.penglai.formation;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class FormationBlueprintItem extends Item {
    private final FormationType formationType;

    public FormationBlueprintItem(FormationType formationType, Properties properties) {
        super(properties);
        this.formationType = formationType;
    }

    public FormationType formationType() {
        return formationType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.displayClientMessage(
                    Component.translatable(
                            "tooltip.penglai.blueprint.layout",
                            Component.translatable(formationType.translationKey()),
                            formatOffsets(formationType),
                            formationType.radius()
                    ).withStyle(ChatFormatting.AQUA),
                    true
            );
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.penglai.blueprint.usage")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.penglai.blueprint.radius", formationType.radius())
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.penglai.blueprint.effect." + formationType.id())
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(formatOffsets(formationType))
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    public static String formatOffsets(FormationType type) {
        StringBuilder sb = new StringBuilder();
        int[][] offsets = type.pillarOffsets();
        for (int i = 0; i < offsets.length; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append('(').append(offsets[i][0] > 0 ? "+" : "").append(offsets[i][0])
                    .append(',').append(offsets[i][1] > 0 ? "+" : "").append(offsets[i][1]).append(')');
        }
        return sb.toString();
    }
}
