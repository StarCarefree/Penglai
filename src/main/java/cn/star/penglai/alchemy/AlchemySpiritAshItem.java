package cn.star.penglai.alchemy;

import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.farm.CultivatedHerbBlockEntity;
import cn.star.penglai.farm.FarmGrowthConfig;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

public class AlchemySpiritAshItem extends Item {
    public static final int EXP_GAIN = 40;
    private static final double LORE_BOOST_TICKS = 240_000.0;
    private static final double PLAYABLE_BOOST_MIN_TICKS = 6_000.0;

    public AlchemySpiritAshItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (level.getBlockEntity(pos) instanceof CultivatedHerbBlockEntity be && !be.isMature()) {
            if (!level.isClientSide) {
                double boost = FarmGrowthConfig.isLoreThousandDayGrowth()
                        ? LORE_BOOST_TICKS
                        : Math.max(PLAYABLE_BOOST_MIN_TICKS, be.requiredTicks() * 0.25);
                be.boostProgress(boost);
                Player player = context.getPlayer();
                if (player != null && !player.getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 0.9F, 1.2F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            12, 0.35, 0.3, 0.35, 0.03);
                }
                if (player != null) {
                    player.displayClientMessage(
                            Component.translatable("message.penglai.ash.boosted",
                                    String.format("%.1f", be.progressRatio() * 100.0))
                                    .withStyle(ChatFormatting.GREEN),
                            true
                    );
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 20;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer) {
            CultivationData data = PenglaiAttachments.get(serverPlayer);
            if (!data.stage().isMaxStage() && data.exp() < data.stage().requiredExp()) {
                int before = data.exp();
                CultivationService.addExp(serverPlayer, EXP_GAIN);
                int gained = PenglaiAttachments.get(serverPlayer).exp() - before;
                if (!serverPlayer.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.herb.refined", stack.getHoverName(), gained));
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.penglai.alchemy_spirit_ash").withStyle(ChatFormatting.GRAY));
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.penglai.alchemy_spirit_ash.detail").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
