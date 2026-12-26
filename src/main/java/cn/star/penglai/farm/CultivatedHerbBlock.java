package cn.star.penglai.farm;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.AlchemyBuffData;
import cn.star.penglai.formation.FormationManager;
import cn.star.penglai.herb.PenglaiHerbItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CultivatedHerbBlock extends BaseEntityBlock {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 3);
    public static final com.mojang.serialization.MapCodec<CultivatedHerbBlock> CODEC = simpleCodec(CultivatedHerbBlock::new);

    private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0);

    public CultivatedHerbBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CultivatedHerbBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, PenglaiFarmBlocks.CULTIVATED_HERB_BE.get(), CultivatedHerbBlockEntity::serverTick);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean movedByPiston) {
        if (!level.isClientSide && !CultivatedHerbBlockEntity.isValidSoil(level.getBlockState(pos.below()))) {
            dropHarvestOrSeed(level, pos, false, null);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        super.neighborChanged(state, level, pos, block, fromPos, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack,
                                              BlockState state,
                                              Level level,
                                              BlockPos pos,
                                              Player player,
                                              InteractionHand hand,
                                              BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof CultivatedHerbBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }

        if (be.isMature()) {
            if (be.isZhenlongHerb() && (stack.is(PenglaiHerbItems.DEW_CONDENSE_GRASS.get()) || stack.is(Items.POTION))) {
                if (tryAwakenZhenlongYouth((ServerLevel) level, pos, player)) {
                    be.consumeDropOnce();
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    player.displayClientMessage(
                            Component.translatable("message.penglai.farm.zhenlong_awakened").withStyle(ChatFormatting.GOLD),
                            true
                    );
                    return ItemInteractionResult.CONSUME;
                }
                return ItemInteractionResult.CONSUME;
            }
            dropHarvestOrSeed(level, pos, true, player);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.3F);
            return ItemInteractionResult.CONSUME;
        }

        double pct = be.progressRatio() * 100.0;
        double mult = be.effectiveMultiplier((ServerLevel) level, pos);
        double remainTicks = (be.requiredTicks() * (1.0 - be.progressRatio())) / Math.max(0.01, mult);
        long remainSeconds = Math.max(1L, Math.round(remainTicks / 20.0));
        player.displayClientMessage(
                Component.translatable("message.penglai.farm.progress",
                        String.format("%.1f", pct),
                        String.format("%.2f", mult),
                        formatDuration(remainSeconds)).withStyle(ChatFormatting.AQUA),
                true
        );
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            dropHarvestOrSeed(level, pos, false, null);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private void dropHarvestOrSeed(Level level, BlockPos pos, boolean harvestedByInteract, @Nullable Player harvester) {
        if (!(level.getBlockEntity(pos) instanceof CultivatedHerbBlockEntity be) || !be.consumeDropOnce()) {
            return;
        }
        if (be.isMature()) {
            ItemStack output = PenglaiFarmItems.createHarvestStack(be.plantedItemId());
            if (!output.isEmpty()) {
                if (be.tier() == HerbTier.COMMON && level instanceof ServerLevel serverLevel && serverLevel.random.nextBoolean()) {
                    output.grow(1);
                }
                boolean fengnian = harvestedByInteract
                        && harvester instanceof ServerPlayer sp
                        && AlchemyBuffData.isFengnianActive(sp);
                if (fengnian && !be.tier().isIncomplete() && (be.tier() == HerbTier.COMMON || be.tier().isSpirit())) {
                    output.grow(1);
                }
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, output);
                if (be.tier().isImmortal() && level instanceof ServerLevel serverLevel) {
                    if (FormationManager.hasDoubleImmortalHarvestBonus(serverLevel, pos)
                            && serverLevel.random.nextFloat() < 0.15F) {
                        Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, output.copyWithCount(1));
                    }
                    if (fengnian && serverLevel.random.nextFloat() < 0.25F) {
                        Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, output.copyWithCount(1));
                    }
                }
            }
            if (harvestedByInteract && level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        12, 0.3, 0.3, 0.3, 0.03);
            }
        } else {
            Optional<Item> seed = BuiltInRegistries.ITEM.getOptional(be.plantedItemId());
            seed.ifPresent(item -> Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5,
                    new ItemStack(item)));
        }
    }

    private boolean tryAwakenZhenlongYouth(ServerLevel level, BlockPos pos, Player player) {
        Optional<EntityType<?>> optType = BuiltInRegistries.ENTITY_TYPE.getOptional(Penglai.id("zhenlong_youth"));
        if (optType.isEmpty()) {
            return false;
        }
        EntityType<?> youthType = optType.get();
        if (!level.getEntities(youthType, new net.minecraft.world.phys.AABB(pos).inflate(24.0), Entity::isAlive).isEmpty()) {
            return false;
        }
        Entity youth = youthType.create(level);
        if (youth == null) {
            return false;
        }
        youth.moveTo(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(youth);
        level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0F, 1.35F);
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
                28, 0.5, 0.7, 0.5, 0.06);
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(AGE) >= 3 && random.nextInt(8) == 0) {
            level.addParticle(ParticleTypes.END_ROD,
                    pos.getX() + 0.25 + random.nextDouble() * 0.5,
                    pos.getY() + 0.35 + random.nextDouble() * 0.45,
                    pos.getZ() + 0.25 + random.nextDouble() * 0.5,
                    0.0, 0.02, 0.0);
        }
    }

    private static String formatDuration(long seconds) {
        if (seconds < 60L) {
            return seconds + "s";
        }
        long mins = seconds / 60L;
        long secs = seconds % 60L;
        if (mins < 60L) {
            return mins + "m" + secs + "s";
        }
        long hours = mins / 60L;
        return hours + "h" + (mins % 60L) + "m";
    }
}
