package cn.star.penglai.alchemy;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;

public class SaintSummonIncenseItem extends Item {
    private static BiPredicate<ServerLevel, BlockPos> customSummonHandler = null;

    public SaintSummonIncenseItem(Properties properties) {
        super(properties);
    }

    public static void setCustomSummonHandler(BiPredicate<ServerLevel, BlockPos> handler) {
        customSummonHandler = handler;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (!level.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            if (!level.isClientSide && player != null) {
                player.displayClientMessage(
                        Component.translatable("message.penglai.incense.wrong_place").withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
            return InteractionResult.FAIL;
        }

        double distToPalace = Math.hypot(pos.getX() - PenglaiRingGeometry.PALACE_CENTER_X,
                pos.getZ() - PenglaiRingGeometry.PALACE_CENTER_Z);
        boolean nearCenser = level.getBlockState(pos).is(PenglaiPropBlocks.JADE_INCENSE_CENSER.get()) || distToPalace <= 48.0;
        if (!nearCenser) {
            if (!level.isClientSide && player != null) {
                player.displayClientMessage(
                        Component.translatable("message.penglai.incense.wrong_place").withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            boolean summoned;
            if (customSummonHandler != null) {
                summoned = customSummonHandler.test(serverLevel, pos);
            } else {
                summoned = defaultSummonZhenlong(serverLevel, pos);
            }

            if (summoned) {
                if (player != null && !player.getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                serverLevel.playSound(null, pos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 0.7F, 0.85F);
                serverLevel.playSound(null, pos, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.0F, 0.75F);
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5,
                        36, 1.2, 1.5, 1.2, 0.08);
                if (player != null) {
                    player.displayClientMessage(
                            Component.translatable("message.penglai.incense.summoned").withStyle(ChatFormatting.GOLD),
                            true
                    );
                }
            } else if (player != null) {
                player.displayClientMessage(
                        Component.translatable("message.penglai.incense.already_present").withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private boolean defaultSummonZhenlong(ServerLevel level, BlockPos origin) {
        Optional<EntityType<?>> optType = BuiltInRegistries.ENTITY_TYPE.getOptional(Penglai.id("zhenlong_boss"));
        if (optType.isEmpty()) {
            return false;
        }
        EntityType<?> type = optType.get();
        List<Entity> existing = level.getEntities((Entity) null, new AABB(origin).inflate(72), e -> e.getType() == type && e.isAlive());
        if (!existing.isEmpty()) {
            return false;
        }
        Entity boss = type.create(level);
        if (boss == null) {
            return false;
        }
        double sx = PenglaiRingGeometry.PALACE_CENTER_X + 0.5;
        double sy = PenglaiRingGeometry.PALACE_PLATFORM_Y + 8.0;
        double sz = PenglaiRingGeometry.PALACE_CENTER_Z - 42.0;
        if (Math.hypot(origin.getX() - sx, origin.getZ() - sz) > 64.0) {
            sx = origin.getX() + 0.5;
            sy = origin.getY() + 1.5;
            sz = origin.getZ() + 0.5;
        }
        boss.moveTo(sx, sy, sz, 0.0F, 0.0F);
        level.addFreshEntity(boss);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.penglai.saint_summon_incense").withStyle(ChatFormatting.GOLD));
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.penglai.saint_summon_incense.detail").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
