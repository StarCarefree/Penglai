package cn.star.penglai.formation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

public class FormationCoreBlockEntity extends BlockEntity {
    @FunctionalInterface
    public interface ClientTickHook {
        void onClientTick(FormationCoreBlockEntity blockEntity);
    }

    private static volatile ClientTickHook clientTickHook;

    public static void setClientTickHook(ClientTickHook hook) {
        clientTickHook = hook;
    }

    public static final int MAX_SPIRIT_STONES = 64;
    private static final int OVERCLOCK_CYCLE_TICKS = 12_000;

    private @Nullable FormationType formationType = null;
    private boolean active = false;
    private int spiritStones = 0;
    private int overclockTicksRemaining = 0;
    private int tickCounter = 0;

    public FormationCoreBlockEntity(BlockPos pos, BlockState state) {
        super(PenglaiFormationBlocks.FORMATION_CORE_BE.get(), pos, state);
    }

    public @Nullable FormationType formationType() {
        return formationType;
    }

    public void setFormationType(@Nullable FormationType type) {
        if (this.level != null && !this.level.isClientSide) {
            FormationManager.unregisterActiveCore(this.level, this.worldPosition);
            if (getBlockState().getBlock() instanceof FormationCoreBlock
                    && getBlockState().getValue(FormationCoreBlock.ACTIVE)) {
                this.level.setBlock(this.worldPosition, getBlockState().setValue(FormationCoreBlock.ACTIVE, false), Block.UPDATE_ALL);
            }
        }
        this.formationType = type;
        this.active = false;
        this.overclockTicksRemaining = 0;
        setChangedAndSync();
    }

    public boolean isActive() {
        return active && formationType != null;
    }

    public int spiritStones() {
        return spiritStones;
    }

    public boolean isOverclocked() {
        return isActive() && overclockTicksRemaining > 0;
    }

    public int addSpiritStones(int amount) {
        if (amount <= 0 || spiritStones >= MAX_SPIRIT_STONES) {
            return 0;
        }
        int added = Math.min(amount, MAX_SPIRIT_STONES - spiritStones);
        spiritStones += added;
        setChangedAndSync();
        return added;
    }

    public void clearFormation() {
        this.formationType = null;
        this.active = false;
        this.spiritStones = 0;
        this.overclockTicksRemaining = 0;
        if (level != null) {
            FormationManager.unregisterActiveCore(level, worldPosition);
            if (getBlockState().getBlock() instanceof FormationCoreBlock
                    && getBlockState().getValue(FormationCoreBlock.ACTIVE)) {
                level.setBlock(worldPosition, getBlockState().setValue(FormationCoreBlock.ACTIVE, false), Block.UPDATE_ALL);
            }
        }
        setChangedAndSync();
    }

    public boolean revalidateLayout(Level level, BlockPos pos) {
        boolean nowActive = formationType != null && formationType.isValidLayout(level, pos);
        if (nowActive != active) {
            active = nowActive;
            if (getBlockState().getBlock() instanceof FormationCoreBlock
                    && getBlockState().getValue(FormationCoreBlock.ACTIVE) != active) {
                level.setBlock(pos, getBlockState().setValue(FormationCoreBlock.ACTIVE, active), Block.UPDATE_ALL);
            }
            if (active) {
                FormationManager.registerActiveCore(level, pos, formationType);
            } else {
                FormationManager.unregisterActiveCore(level, pos);
                overclockTicksRemaining = 0;
            }
            setChangedAndSync();
        }
        return active;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FormationCoreBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        be.tickCounter++;
        if (be.tickCounter % 20 != 0) {
            return;
        }

        if (be.formationType == null) {
            if (be.active) {
                be.active = false;
                FormationManager.unregisterActiveCore(serverLevel, pos);
                be.setChangedAndSync();
            }
            return;
        }

        boolean valid = be.revalidateLayout(serverLevel, pos);
        if (!valid) {
            return;
        }

        FormationType type = be.formationType;
        if (type.stonesPerTenMinutes() > 0) {
            if (be.overclockTicksRemaining > 0) {
                be.overclockTicksRemaining = Math.max(0, be.overclockTicksRemaining - 20);
                if (be.overclockTicksRemaining == 0) {
                    be.setChangedAndSync();
                }
            }
            if (be.overclockTicksRemaining <= 0 && be.spiritStones >= type.stonesPerTenMinutes()) {
                be.spiritStones -= type.stonesPerTenMinutes();
                be.overclockTicksRemaining = OVERCLOCK_CYCLE_TICKS;
                be.setChangedAndSync();
            }
        }

        if (be.tickCounter % 40 == 0) {
            be.applyAura(serverLevel, pos, type);
        }
    }

    private void applyAura(ServerLevel level, BlockPos pos, FormationType type) {
        int r = type.radius();
        AABB box = new AABB(pos).inflate(r, 5, r);
        double rSqr = (r + 0.5) * (r + 0.5);

        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;

        if (type.healsAllies()) {
            List<Player> players = level.getEntitiesOfClass(Player.class, box,
                    p -> p.isAlive() && p.distanceToSqr(cx, cy, cz) <= rSqr);
            for (Player player : players) {
                if (player.getHealth() < player.getMaxHealth()) {
                    player.heal(1.5F);
                }
            }
        }

        if (type == FormationType.CLEARHEART_GUARD) {
            List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e.isAlive() && e.distanceToSqr(cx, cy, cz) <= rSqr);
            for (LivingEntity entity : entities) {
                if (entity instanceof Player) {
                    entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, true, false, true));
                } else if (entity instanceof Enemy) {
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, true, false, true));
                }
            }
        }
    }

    public int getClientTickCount() {
        return this.tickCounter;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, FormationCoreBlockEntity be) {
        be.tickCounter++;
        if (!be.isActive() || be.formationType == null) {
            return;
        }
        ClientTickHook hook = clientTickHook;
        if (hook != null) {
            hook.onClientTick(be);
            return;
        }
        if (level.random.nextInt(5) != 0) {
            return;
        }
        int rgb = be.formationType.colorRgb();
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        double angle = level.random.nextDouble() * Math.PI * 2.0;
        double dist = 0.6 + level.random.nextDouble() * Math.min(3.5, be.formationType.radius() * 0.45);
        double px = pos.getX() + 0.5 + Math.cos(angle) * dist;
        double pz = pos.getZ() + 0.5 + Math.sin(angle) * dist;
        double py = pos.getY() + 0.15 + level.random.nextDouble() * 0.4;
        level.addParticle(new DustParticleOptions(new Vector3f(r, g, b), 0.75F), px, py, pz, 0.0, 0.03, 0.0);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel && active && formationType != null) {
            FormationManager.registerActiveCore(level, worldPosition, formationType);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel) {
            FormationManager.unregisterActiveCore(level, worldPosition);
        }
        super.setRemoved();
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
        if (formationType != null) {
            tag.putString("FormationType", formationType.id());
        }
        tag.putBoolean("Active", active);
        tag.putInt("SpiritStones", spiritStones);
        tag.putInt("OverclockTicks", overclockTicksRemaining);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.formationType = tag.contains("FormationType") ? FormationType.byId(tag.getString("FormationType")) : null;
        this.active = tag.getBoolean("Active");
        this.spiritStones = Math.max(0, Math.min(MAX_SPIRIT_STONES, tag.getInt("SpiritStones")));
        this.overclockTicksRemaining = Math.max(0, tag.getInt("OverclockTicks"));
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
