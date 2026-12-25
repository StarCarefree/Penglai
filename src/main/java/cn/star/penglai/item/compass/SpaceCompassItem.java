package cn.star.penglai.item.compass;

import cn.star.penglai.rift.RiftIndexSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class SpaceCompassItem extends Item {
    public static final int SCAN_RADIUS = 256;

    public SpaceCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            Optional<RiftIndexSavedData.RiftEntry> nearest = RiftIndexSavedData.get(serverLevel)
                    .findNearest(player.blockPosition(), SCAN_RADIUS);

            if (nearest.isPresent()) {
                RiftIndexSavedData.RiftEntry entry = nearest.get();
                stack.set(
                        PenglaiCompassItems.COMPASS_TARGET.get(),
                        new CompassTarget(entry.pos(), serverLevel.dimension(), entry.stable())
                );
                int distance = (int) Math.round(Math.sqrt(player.blockPosition().distSqr(entry.pos())));
                String key = entry.stable()
                        ? "message.penglai.space_compass.found_stable"
                        : "message.penglai.space_compass.found_unstable";
                player.displayClientMessage(Component.translatable(key, distance), true);
                serverLevel.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.PLAYERS,
                        0.9F,
                        entry.stable() ? 1.25F : 0.82F
                );
            } else {
                stack.remove(PenglaiCompassItems.COMPASS_TARGET.get());
                player.displayClientMessage(Component.translatable("message.penglai.space_compass.none"), true);
                serverLevel.playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.AMETHYST_BLOCK_STEP,
                        SoundSource.PLAYERS,
                        0.7F,
                        0.65F
                );
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        CompassTarget target = stack.get(PenglaiCompassItems.COMPASS_TARGET.get());
        if (target == null) {
            tooltipComponents.add(Component.translatable("tooltip.penglai.space_compass.idle").withStyle(ChatFormatting.GRAY));
        } else {
            String key = target.stable()
                    ? "tooltip.penglai.space_compass.target_stable"
                    : "tooltip.penglai.space_compass.target_unstable";
            ChatFormatting color = target.stable() ? ChatFormatting.AQUA : ChatFormatting.DARK_PURPLE;
            tooltipComponents.add(Component.translatable(key, target.pos().getX(), target.pos().getY(), target.pos().getZ()).withStyle(color));
        }
    }
}
