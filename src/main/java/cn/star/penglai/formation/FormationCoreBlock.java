package cn.star.penglai.formation;

import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FormationCoreBlock extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final com.mojang.serialization.MapCodec<FormationCoreBlock> CODEC = simpleCodec(FormationCoreBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 3, 15),
            Block.box(3, 3, 3, 13, 6, 13),
            Block.box(5, 6, 5, 11, 8, 11)
    );

    public FormationCoreBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FormationCoreBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return createTickerHelper(type, PenglaiFormationBlocks.FORMATION_CORE_BE.get(), FormationCoreBlockEntity::clientTick);
        }
        return createTickerHelper(type, PenglaiFormationBlocks.FORMATION_CORE_BE.get(), FormationCoreBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack,
                                              BlockState state,
                                              Level level,
                                              BlockPos pos,
                                              Player player,
                                              InteractionHand hand,
                                              BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof FormationCoreBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }

        if (stack.getItem() instanceof FormationBlueprintItem blueprintItem) {
            if (be.formationType() != null) {
                player.displayClientMessage(
                        Component.translatable("message.penglai.formation.already_has_blueprint")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
                return ItemInteractionResult.CONSUME;
            }
            be.setFormationType(blueprintItem.formationType());
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            boolean valid = be.revalidateLayout(level, pos);
            level.playSound(null, pos, valid ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.STONE_PLACE,
                    SoundSource.BLOCKS, 1.0F, valid ? 1.2F : 0.9F);
            if (valid) {
                player.displayClientMessage(
                        Component.translatable("message.penglai.formation.activated",
                                Component.translatable(blueprintItem.formationType().translationKey()),
                                blueprintItem.formationType().radius()).withStyle(ChatFormatting.AQUA),
                        true
                );
            } else {
                sendMissingPillarsMessage(player, blueprintItem.formationType(), level, pos);
            }
            return ItemInteractionResult.CONSUME;
        }

        if (stack.is(PenglaiSpiritItems.SPIRIT_STONE.get())) {
            int added = be.addSpiritStones(stack.getCount());
            if (added > 0) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(added);
                }
                level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.7F, 1.3F);
                player.displayClientMessage(
                        Component.translatable("message.penglai.formation.stones_added", be.spiritStones())
                                .withStyle(ChatFormatting.AQUA),
                        true
                );
            }
            return ItemInteractionResult.CONSUME;
        }

        if (player.isShiftKeyDown() && stack.isEmpty()) {
            boolean dropped = dropStoredContents(level, pos, be);
            if (dropped) {
                be.clearFormation();
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 0.9F);
                player.displayClientMessage(
                        Component.translatable("message.penglai.formation.removed").withStyle(ChatFormatting.GRAY),
                        true
                );
            }
            return ItemInteractionResult.CONSUME;
        }

        FormationType type = be.formationType();
        if (type == null) {
            player.displayClientMessage(
                    Component.translatable("message.penglai.formation.empty").withStyle(ChatFormatting.GRAY),
                    true
            );
            return ItemInteractionResult.CONSUME;
        }

        boolean valid = be.revalidateLayout(level, pos);
        if (valid) {
            Component oc = Component.translatable(be.isOverclocked()
                    ? "message.penglai.formation.overclock_on"
                    : "message.penglai.formation.overclock_off");
            player.displayClientMessage(
                    Component.translatable("message.penglai.formation.status_active",
                            Component.translatable(type.translationKey()),
                            be.spiritStones(),
                            oc).withStyle(ChatFormatting.GREEN),
                    true
            );
        } else {
            sendMissingPillarsMessage(player, type, level, pos);
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            FormationManager.unregisterActiveCore(level, pos);
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof FormationCoreBlockEntity be) {
                dropStoredContents(level, pos, be);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private static boolean dropStoredContents(Level level, BlockPos pos, FormationCoreBlockEntity be) {
        boolean any = false;
        FormationType type = be.formationType();
        int stones = be.spiritStones();
        if (type == null && stones <= 0) {
            return false;
        }
        be.clearFormation();
        if (type != null) {
            Item bp = PenglaiFormationItems.blueprintItemFor(type);
            if (bp != null) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, new ItemStack(bp));
                any = true;
            }
        }
        if (stones > 0) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                    new ItemStack(PenglaiSpiritItems.SPIRIT_STONE.get(), stones));
            any = true;
        }
        return any;
    }

    private static void sendMissingPillarsMessage(Player player, FormationType type, Level level, BlockPos pos) {
        List<int[]> missing = type.findMissingOffsets(level, pos);
        int found = type.countValidPillars(level, pos);
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(4, missing.size());
        for (int i = 0; i < limit; i++) {
            int[] off = missing.get(i);
            if (i > 0) {
                sb.append("、");
            }
            sb.append(directionLabel(off[0], off[1]))
                    .append('(').append(off[0] > 0 ? "+" : "").append(off[0])
                    .append(',').append(off[1] > 0 ? "+" : "").append(off[1]).append(')');
        }
        if (missing.size() > limit) {
            sb.append(" ...");
        }
        player.displayClientMessage(
                Component.translatable("message.penglai.formation.missing_pillars",
                        Component.translatable(type.translationKey()),
                        found,
                        type.minPillars(),
                        sb.toString()).withStyle(ChatFormatting.YELLOW),
                true
        );
    }

    private static String directionLabel(int dx, int dz) {
        String ns = dz < 0 ? "北" : (dz > 0 ? "南" : "");
        String ew = dx > 0 ? "东" : (dx < 0 ? "西" : "");
        return ns + ew;
    }
}
