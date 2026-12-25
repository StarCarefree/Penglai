package cn.star.penglai.farm;

import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class PenglaiFarmEvents {
    private PenglaiFarmEvents() {
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(PenglaiSpiritItems.SPIRIT_STONE.get())) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!level.getBlockState(pos).is(PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get())) {
            return;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, PenglaiFarmBlocks.SPIRIT_FARMLAND.get().defaultBlockState(), Block.UPDATE_ALL);
            if (!event.getEntity().getAbilities().instabuild) {
                event.getItemStack().shrink(1);
            }
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, 1.25F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.GLOW,
                        pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                        10, 0.35, 0.1, 0.35, 0.02);
            }
            event.getEntity().displayClientMessage(
                    Component.translatable("message.penglai.farm.soil_created").withStyle(ChatFormatting.AQUA),
                    true
            );
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
