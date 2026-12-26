package cn.star.penglai.herb;

import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.farm.CultivatedHerbBlockEntity;
import cn.star.penglai.farm.HerbTier;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class HerbItem extends ItemNameBlockItem {
    public static final int COMMON_EXP_GAIN = 25;
    public static final int SPIRIT_EXP_GAIN = 110;
    public static final int SPIRIT_RARE_EXP_GAIN = 180;

    private final int expGain;
    private final boolean spirit;
    private final HerbTier tier;

    public HerbItem(Block block, int expGain, boolean spirit, Item.Properties properties) {
        this(block, spirit ? HerbTier.SPIRIT_COMPLETE : HerbTier.COMMON, expGain, properties);
    }

    public HerbItem(Block block, HerbTier tier, Item.Properties properties) {
        this(block, tier, tier.expGain(), properties);
    }

    private HerbItem(Block block, HerbTier tier, int expGain, Item.Properties properties) {
        super(block, properties);
        this.tier = tier;
        this.expGain = expGain;
        this.spirit = tier.isSpirit();
    }

    public int expGain() {
        return expGain;
    }

    public boolean isSpirit() {
        return spirit;
    }

    public HerbTier tier() {
        return tier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        if (context.getClickedFace() == Direction.UP
                && level.getBlockState(clickedPos).is(PenglaiFarmBlocks.SPIRIT_FARMLAND.get())) {
            BlockPos plantPos = clickedPos.above();
            if (level.getBlockState(plantPos).canBeReplaced()) {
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
        }
        InteractionResult placeResult = super.useOn(context);
        // 未持有 FOOD 组件时 BlockItem 放置失败不会自动回退到 use，显式衔接长按炼化
        if (!placeResult.consumesAction() && context.getPlayer() != null) {
            InteractionResult useResult = this.use(context.getLevel(), context.getPlayer(), context.getHand()).getResult();
            return useResult == InteractionResult.CONSUME ? InteractionResult.CONSUME_PARTIAL : useResult;
        }
        return placeResult;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer && !canGainExp(serverPlayer, true)) {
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
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!level.isClientSide || remainingUseDuration % 4 != 0) {
            return;
        }
        RandomSource random = level.random;
        Vec3 look = entity.getLookAngle();
        double px = entity.getX() + look.x * 0.45 + (random.nextDouble() - 0.5) * 0.4;
        double py = entity.getY() + entity.getBbHeight() * 0.65 + (random.nextDouble() - 0.5) * 0.25;
        double pz = entity.getZ() + look.z * 0.45 + (random.nextDouble() - 0.5) * 0.4;
        level.addParticle(
                spirit ? ParticleTypes.END_ROD : ParticleTypes.HAPPY_VILLAGER,
                px, py, pz,
                (random.nextDouble() - 0.5) * 0.02,
                0.04,
                (random.nextDouble() - 0.5) * 0.02
        );
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer) {
            if (!canGainExp(serverPlayer, true)) {
                return stack;
            }
            Component herbName = stack.getHoverName();
            CultivationData data = PenglaiAttachments.get(serverPlayer);
            int before = data.exp();
            CultivationService.addExp(serverPlayer, expGain);
            int gained = PenglaiAttachments.get(serverPlayer).exp() - before;

            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
            serverPlayer.getCooldowns().addCooldown(this, 8);

            playRefineEffects(level, serverPlayer);
            CultivationService.sendNotice(
                    serverPlayer,
                    PenglaiNetwork.NoticeKind.INFO,
                    Component.translatable("notice.penglai.herb.refined", herbName, gained)
            );
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (tier.isRareSpirit()) {
            tooltip.add(Component.translatable("tooltip.penglai.herb.line.spirit_rare", expGain)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (spirit) {
            tooltip.add(Component.translatable("tooltip.penglai.herb.line.spirit", expGain)
                    .withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.translatable("tooltip.penglai.herb.line.common", expGain)
                    .withStyle(ChatFormatting.AQUA));
        }
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable(
                    tier.isRareSpirit() ? "tooltip.penglai.herb.detail.spirit_rare" : "tooltip.penglai.herb.detail.common_or_spirit"
            ).withStyle(ChatFormatting.GRAY));
        }
    }

    private boolean canGainExp(ServerPlayer player, boolean notify) {
        CultivationData data = PenglaiAttachments.get(player);
        CultivationStage stage = data.stage();
        if (stage.isMaxStage()) {
            if (notify) {
                CultivationService.sendNotice(
                        player,
                        PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.herb.max_realm")
                );
            }
            return false;
        }
        if (data.exp() >= stage.requiredExp()) {
            if (notify) {
                CultivationService.sendNotice(
                        player,
                        PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.herb.stage_full")
                );
            }
            return false;
        }
        return true;
    }

    private void playRefineEffects(Level level, ServerPlayer player) {
        if (spirit) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.35F, 1.45F);
        } else {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.75F, 1.15F);
        }

        if (level instanceof ServerLevel serverLevel) {
            double y = player.getY() + player.getBbHeight() * 0.55;
            if (spirit) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), y, player.getZ(),
                        14, 0.45, 0.4, 0.45, 0.04);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), y, player.getZ(),
                        8, 0.4, 0.35, 0.4, 0.02);
            } else {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), y, player.getZ(),
                        10, 0.4, 0.35, 0.4, 0.02);
            }
        }
    }
}
