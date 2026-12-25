package cn.star.penglai.farm;

import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.formation.FormationManager;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CultivatedHerbBlockEntity extends BlockEntity {
    private static final long MAX_CATCHUP_TICKS = 240_000L;

    private ResourceLocation plantedItemId = ResourceLocation.withDefaultNamespace("air");
    private boolean zhenlongHerb = false;
    private HerbTier tier = HerbTier.SPIRIT_INCOMPLETE;
    private double growthProgressTicks = 0.0;
    private long lastGameTime = -1L;
    private int tickCounter = 0;
    private boolean dropConsumed = false;

    public CultivatedHerbBlockEntity(BlockPos pos, BlockState state) {
        super(PenglaiFarmBlocks.CULTIVATED_HERB_BE.get(), pos, state);
    }

    public void initialize(ResourceLocation plantedItemId, HerbTier tier, long currentGameTime) {
        this.plantedItemId = plantedItemId;
        this.zhenlongHerb = "incomplete_zhenlong_herb".equals(plantedItemId.getPath());
        this.tier = tier;
        this.growthProgressTicks = 0.0;
        this.lastGameTime = currentGameTime;
        setChangedAndSync();
    }

    public ResourceLocation plantedItemId() {
        return plantedItemId;
    }

    public HerbTier tier() {
        return tier;
    }

    public long requiredTicks() {
        return tier.requiredTicks();
    }

    public double progressRatio() {
        long req = requiredTicks();
        if (req <= 0L) {
            return 1.0;
        }
        return Math.max(0.0, Math.min(1.0, growthProgressTicks / (double) req));
    }

    public boolean isMature() {
        return growthProgressTicks >= requiredTicks();
    }

    public boolean consumeDropOnce() {
        if (dropConsumed) {
            return false;
        }
        dropConsumed = true;
        return true;
    }

    public void boostProgress(double extraTicks) {
        if (extraTicks <= 0.0 || isMature()) {
            return;
        }
        growthProgressTicks = Math.min(requiredTicks(), growthProgressTicks + extraTicks);
        syncAgeState();
        setChangedAndSync();
    }

    public double effectiveMultiplier(ServerLevel level, BlockPos pos) {
        double dimMult = level.dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)
                ? 1.0
                : (1.0 / FarmGrowthConfig.penglaiDimensionBonus());
        double soilMult = level.getBlockState(pos.below()).is(PenglaiFarmBlocks.SPIRIT_FARMLAND.get())
                ? SpiritFarmlandBlock.SOIL_GROWTH_MULTIPLIER
                : 1.0;
        double formationMult = FormationManager.getHerbGrowthMultiplier(level, pos);
        return dimMult * soilMult * formationMult * FarmGrowthConfig.speedMultiplier();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CultivatedHerbBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        be.tickCounter++;
        if (be.tickCounter % 20 != 0) {
            return;
        }
        if (!be.isMature()) {
            long now = serverLevel.getGameTime();
            if (be.lastGameTime < 0L) {
                be.lastGameTime = now;
                be.setChanged();
                return;
            }
            long delta = now - be.lastGameTime;
            if (delta > 0L) {
                long clampedDelta = Math.min(delta, MAX_CATCHUP_TICKS);
                double mult = be.effectiveMultiplier(serverLevel, pos);
                be.growthProgressTicks = Math.min(be.requiredTicks(), be.growthProgressTicks + clampedDelta * mult);
                be.lastGameTime = now;
                be.syncAgeState();
                be.setChanged();
            }
        }
    }

    private void syncAgeState() {
        if (level == null || level.isClientSide) {
            return;
        }
        int newAge = computeAge(progressRatio());
        BlockState state = getBlockState();
        if (state.getBlock() instanceof CultivatedHerbBlock && state.getValue(CultivatedHerbBlock.AGE) != newAge) {
            level.setBlock(worldPosition, state.setValue(CultivatedHerbBlock.AGE, newAge), Block.UPDATE_ALL);
        }
    }

    public static int computeAge(double ratio) {
        if (ratio >= 1.0) {
            return 3;
        }
        if (ratio >= 0.66) {
            return 2;
        }
        if (ratio >= 0.33) {
            return 1;
        }
        return 0;
    }

    public boolean isZhenlongHerb() {
        return zhenlongHerb;
    }

    public static boolean isValidSoil(BlockState soil) {
        return soil.is(PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get()) || soil.is(PenglaiFarmBlocks.SPIRIT_FARMLAND.get());
    }

    public String plantedDisplayPath() {
        return plantedItemId.getPath();
    }

    public boolean hasItemRegistered() {
        return BuiltInRegistries.ITEM.containsKey(plantedItemId);
    }

    private void setChangedAndSync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("PlantedItem", plantedItemId.toString());
        tag.putString("Tier", tier.name());
        tag.putDouble("GrowthProgress", growthProgressTicks);
        tag.putLong("LastGameTime", lastGameTime);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ResourceLocation parsed = ResourceLocation.tryParse(tag.getString("PlantedItem"));
        this.plantedItemId = parsed == null ? ResourceLocation.withDefaultNamespace("air") : parsed;
        this.zhenlongHerb = "incomplete_zhenlong_herb".equals(this.plantedItemId.getPath());
        try {
            this.tier = HerbTier.valueOf(tag.getString("Tier"));
        } catch (IllegalArgumentException ignored) {
            this.tier = HerbTier.SPIRIT_INCOMPLETE;
        }
        this.growthProgressTicks = Math.max(0.0, tag.getDouble("GrowthProgress"));
        this.lastGameTime = tag.contains("LastGameTime") ? tag.getLong("LastGameTime") : -1L;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
