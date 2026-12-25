package cn.star.penglai.item.spirit;

import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class SpiritStoneItem extends Item {
    public static final int EXP_GAIN = 60;
    private static final int USE_COOLDOWN_TICKS = 8;

    public SpiritStoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.pass(stack);
        }

        CultivationData data = PenglaiAttachments.get(serverPlayer);
        CultivationStage stage = data.stage();
        if (stage.isMaxStage()) {
            CultivationService.sendNotice(
                    serverPlayer,
                    PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.spirit_stone.max_realm")
            );
            return InteractionResultHolder.fail(stack);
        }
        if (data.exp() >= stage.requiredExp()) {
            CultivationService.sendNotice(
                    serverPlayer,
                    PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.spirit_stone.capped")
            );
            return InteractionResultHolder.fail(stack);
        }

        int stoneExp = (int) Math.round(EXP_GAIN * cn.star.penglai.equipment.AccessoryLookup.getPassiveExpMultiplier(serverPlayer));
        CultivationService.addExp(serverPlayer, stoneExp);
        if (!serverPlayer.getAbilities().instabuild) {
            stack.shrink(1);
        }
        serverPlayer.getCooldowns().addCooldown(this, USE_COOLDOWN_TICKS);
        serverPlayer.awardStat(Stats.ITEM_USED.get(this));

        level.playSound(
                null,
                serverPlayer.getX(),
                serverPlayer.getY(),
                serverPlayer.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                0.85F,
                1.15F + level.random.nextFloat() * 0.2F
        );
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    serverPlayer.getX(),
                    serverPlayer.getY() + 1.0,
                    serverPlayer.getZ(),
                    12,
                    0.35,
                    0.45,
                    0.35,
                    0.04
            );
            serverLevel.sendParticles(
                    ParticleTypes.GLOW,
                    serverPlayer.getX(),
                    serverPlayer.getY() + 1.0,
                    serverPlayer.getZ(),
                    8,
                    0.3,
                    0.4,
                    0.3,
                    0.02
            );
        }

        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.penglai.spirit_stone").withStyle(ChatFormatting.GRAY));
    }
}
