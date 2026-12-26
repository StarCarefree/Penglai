package cn.star.penglai.alchemy;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

public class AlchemyPillItem extends Item {
    private final int useTicks;
    private final int cooldownTicks;
    private final String tooltipKey;
    private final Consumer<ServerPlayer> effect;

    public AlchemyPillItem(int useTicks,
                           int cooldownTicks,
                           String tooltipKey,
                           Consumer<ServerPlayer> effect,
                           Properties properties) {
        super(properties);
        this.useTicks = Math.max(1, useTicks);
        this.cooldownTicks = Math.max(0, cooldownTicks);
        this.tooltipKey = tooltipKey;
        this.effect = effect;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // 丹药不依赖原版 FoodProperties，确保满饱食度或活炼囚禁时也能随时吞服
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this) || !canStartUse(level, player)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    protected boolean canStartUse(Level level, Player player) {
        return true;
    }

    protected int useTicks() {
        return useTicks;
    }

    protected int cooldownTicks() {
        return cooldownTicks;
    }

    protected String tooltipKey() {
        return tooltipKey;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return useTicks;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer) {
            effect.accept(serverPlayer);
            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
            if (cooldownTicks > 0) {
                serverPlayer.getCooldowns().addCooldown(this, cooldownTicks);
            }
            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        serverPlayer.getX(), serverPlayer.getY() + 1.0, serverPlayer.getZ(),
                        12, 0.35, 0.4, 0.35, 0.03);
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GOLD));
        if (cooldownTicks > 0) {
            tooltip.add(Component.translatable("tooltip.penglai.pill.cooldown", cooldownTicks / 20)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.penglai.pill.shift_hint",
                    String.format("%.1f", useTicks / 20.0)).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
