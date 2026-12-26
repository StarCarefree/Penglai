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

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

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
        tooltip.add(Component.translatable("tooltip.penglai.blueprint.effect." + formationType.id())
                .withStyle(ChatFormatting.GOLD));
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.penglai.blueprint.usage." + formationType.id())
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(
                    "tooltip.penglai.blueprint.pillars_compact",
                    formationType.pillarOffsets().length,
                    formatCompactOffsets(formationType)
            ).withStyle(ChatFormatting.DARK_AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.penglai.blueprint.radius", formationType.radius())
                    .withStyle(ChatFormatting.AQUA)
                    .append(Component.translatable("tooltip.penglai.blueprint.shift_hint")
                            .withStyle(ChatFormatting.DARK_GRAY)));
        }
    }

    public static String formatOffsets(FormationType type) {
        return formatCompactOffsets(type);
    }

    public static String formatCompactOffsets(FormationType type) {
        int[][] offsets = type.pillarOffsets();
        Set<Long> remaining = new LinkedHashSet<>();
        TreeSet<Integer> axialRadii = new TreeSet<>();
        TreeSet<Integer> diagRadii = new TreeSet<>();
        for (int[] off : offsets) {
            int x = off[0];
            int z = off[1];
            remaining.add(packOffset(x, z));
            if (x != 0 && z == 0) {
                axialRadii.add(Math.abs(x));
            } else if (x == 0 && z != 0) {
                axialRadii.add(Math.abs(z));
            } else if (x != 0 && Math.abs(x) == Math.abs(z)) {
                diagRadii.add(Math.abs(x));
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int r : axialRadii) {
            long p1 = packOffset(-r, 0), p2 = packOffset(r, 0), p3 = packOffset(0, -r), p4 = packOffset(0, r);
            if (remaining.contains(p1) && remaining.contains(p2) && remaining.contains(p3) && remaining.contains(p4)) {
                appendToken(sb, "(±" + r + ",0) (0,±" + r + ")");
                remaining.remove(p1);
                remaining.remove(p2);
                remaining.remove(p3);
                remaining.remove(p4);
            }
        }
        for (int r : diagRadii) {
            long p1 = packOffset(-r, -r), p2 = packOffset(r, -r), p3 = packOffset(-r, r), p4 = packOffset(r, r);
            if (remaining.contains(p1) && remaining.contains(p2) && remaining.contains(p3) && remaining.contains(p4)) {
                appendToken(sb, "(±" + r + ",±" + r + ")");
                remaining.remove(p1);
                remaining.remove(p2);
                remaining.remove(p3);
                remaining.remove(p4);
            }
        }
        for (int[] off : offsets) {
            long key = packOffset(off[0], off[1]);
            if (remaining.remove(key)) {
                appendToken(sb, "(" + (off[0] > 0 ? "+" : "") + off[0] + "," + (off[1] > 0 ? "+" : "") + off[1] + ")");
            }
        }
        return sb.toString();
    }

    private static void appendToken(StringBuilder sb, String token) {
        if (!sb.isEmpty()) {
            sb.append(' ');
        }
        sb.append(token);
    }

    private static long packOffset(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }
}
