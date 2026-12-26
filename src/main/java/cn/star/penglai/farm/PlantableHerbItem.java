package cn.star.penglai.farm;

import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class PlantableHerbItem extends Item {
    private final HerbTier tier;
    private final boolean plantable;

    public PlantableHerbItem(HerbTier tier, boolean plantable, Properties properties) {
        super(properties);
        this.tier = tier;
        this.plantable = plantable;
    }

    public HerbTier tier() {
        return tier;
    }

    public boolean isPlantable() {
        return plantable;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockState soilState = level.getBlockState(clickedPos);
        BlockPos plantPos = clickedPos.above();

        if (plantable && CultivatedHerbBlockEntity.isValidSoil(soilState) && level.getBlockState(plantPos).canBeReplaced()) {
            if (!level.isClientSide) {
                level.setBlock(plantPos, PenglaiFarmBlocks.CULTIVATED_HERB.get().defaultBlockState(), Block.UPDATE_ALL);
                if (level.getBlockEntity(plantPos) instanceof CultivatedHerbBlockEntity be) {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(this);
                    be.initialize(id, tier, level.getGameTime());
                }
                Player player = context.getPlayer();
                if (player != null && !player.getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                level.playSound(null, plantPos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.9F, 1.1F);
                if (player != null) {
                    player.displayClientMessage(
                            Component.translatable("message.penglai.farm.planted", context.getItemInHand().getHoverName())
                                    .withStyle(ChatFormatting.GREEN),
                            true
                    );
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (context.getPlayer() != null) {
            InteractionResult useRes = this.use(level, context.getPlayer(), context.getHand()).getResult();
            return useRes == InteractionResult.CONSUME ? InteractionResult.CONSUME_PARTIAL : useRes;
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer && !canGainExp(serverPlayer)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return tier.useTicks();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer) {
            if (!canGainExp(serverPlayer)) {
                return stack;
            }
            CultivationData data = PenglaiAttachments.get(serverPlayer);
            int before = data.exp();
            CultivationService.addExp(serverPlayer, tier.expGain());
            int gained = PenglaiAttachments.get(serverPlayer).exp() - before;

            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
            serverPlayer.getCooldowns().addCooldown(this, 8);
            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, tier.isSaint() ? 1.4F : 1.15F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        serverPlayer.getX(), serverPlayer.getY() + 1.0, serverPlayer.getZ(),
                        tier.isSaint() ? 22 : 12, 0.45, 0.4, 0.45, 0.04);
            }
            CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.herb.refined", stack.getHoverName(), gained));
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (tier.isIncomplete()) {
            tooltip.add(Component.translatable("tooltip.penglai.herb.line.incomplete", tier.expGain())
                    .withStyle(tier.isSaint() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
            if (flag.hasShiftDown()) {
                tooltip.add(Component.translatable("tooltip.penglai.herb.detail.incomplete")
                        .withStyle(ChatFormatting.GRAY));
            }
        } else if (tier.isSaint()) {
            tooltip.add(Component.translatable("tooltip.penglai.herb.line.saint", tier.expGain())
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            if (flag.hasShiftDown()) {
                tooltip.add(Component.translatable("tooltip.penglai.herb.detail.saint")
                        .withStyle(ChatFormatting.GRAY));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.penglai.herb.line.immortal", tier.expGain())
                    .withStyle(ChatFormatting.GOLD));
            if (flag.hasShiftDown()) {
                tooltip.add(Component.translatable("tooltip.penglai.herb.detail.immortal")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private boolean canGainExp(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        CultivationStage stage = data.stage();
        if (stage.isMaxStage()) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.herb.max_realm"));
            return false;
        }
        if (data.exp() >= stage.requiredExp()) {
            CultivationService.sendNotice(player, PenglaiNetwork.NoticeKind.WARNING,
                    Component.translatable("notice.penglai.herb.stage_full"));
            return false;
        }
        return true;
    }
}
