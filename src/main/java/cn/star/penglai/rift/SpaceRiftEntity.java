package cn.star.penglai.rift;

import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.List;

public class SpaceRiftEntity extends Entity {
    public enum RiftType {
        UNSTABLE(0, "unstable", false),
        STABLE(1, "stable", true),
        RETURN(2, "return", true);

        private final int id;
        private final String key;
        private final boolean stable;

        RiftType(int id, String key, boolean stable) {
            this.id = id;
            this.key = key;
            this.stable = stable;
        }

        public int id() {
            return id;
        }

        public String key() {
            return key;
        }

        public boolean stable() {
            return stable;
        }

        public static RiftType byId(int id) {
            return switch (id) {
                case 1 -> STABLE;
                case 2 -> RETURN;
                default -> UNSTABLE;
            };
        }

        @Nullable
        public static RiftType byKey(String key) {
            return switch (key) {
                case "unstable" -> UNSTABLE;
                case "stable" -> STABLE;
                case "return" -> RETURN;
                default -> null;
            };
        }
    }

    public static final int REQUIRED_STONES = 16;
    public static final int STAGE_1_THRESHOLD = 8;
    public static final int SPAWN_INTERVAL_TICKS = 240;

    private static final double PLAYER_RANGE = 24.0;
    private static final double MOB_CAP_RANGE = 18.0;
    private static final int MAX_NEARBY_RIFT_MOBS = 6;
    private static final double STONE_PULL_RADIUS = 3.5;
    private static final double STONE_ABSORB_RADIUS_SQ = 1.25 * 1.25;
    private static final String NARROW_HINT_TICK_KEY = "penglai_rift_narrow_hint_tick";

    private static final String KEY_TYPE = "RiftType";
    private static final String KEY_STAGE = "Stage";
    private static final String KEY_STONES_FED = "StonesFed";
    private static final String KEY_SPAWN_TIMER = "SpawnTimer";
    private static final String KEY_ROLLED = "InitialStageRolled";

    private static final EntityDataAccessor<Integer> DATA_RIFT_TYPE =
            SynchedEntityData.defineId(SpaceRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STAGE =
            SynchedEntityData.defineId(SpaceRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STONES_FED =
            SynchedEntityData.defineId(SpaceRiftEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_OFFSET =
            SynchedEntityData.defineId(SpaceRiftEntity.class, EntityDataSerializers.INT);

    private static final DustParticleOptions UNSTABLE_ARC =
            new DustParticleOptions(new Vector3f(0.48F, 0.16F, 0.78F), 0.75F);
    private static final DustParticleOptions STABLE_MIST =
            new DustParticleOptions(new Vector3f(0.55F, 0.91F, 0.85F), 0.8F);
    private static final DustParticleOptions RETURN_MIST =
            new DustParticleOptions(new Vector3f(0.62F, 0.93F, 0.90F), 0.85F);

    private int spawnTimer = 60;
    private boolean initialStageRolled = false;

    public SpaceRiftEntity(EntityType<? extends SpaceRiftEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.blocksBuilding = false;
    }

    public static SpaceRiftEntity create(Level level, RiftType type, int initialStage) {
        SpaceRiftEntity entity = new SpaceRiftEntity(PenglaiRiftEntities.SPACE_RIFT.get(), level);
        entity.configure(type, initialStage);
        return entity;
    }

    public static SpaceRiftEntity spawnAt(ServerLevel level, Vec3 pos, RiftType type, int initialStage) {
        SpaceRiftEntity entity = create(level, type, initialStage);
        entity.setPos(pos.x, pos.y, pos.z);
        level.addFreshEntity(entity);
        return entity;
    }

    public void configure(RiftType type, int initialStage) {
        int clampedStage = Mth.clamp(initialStage, 0, 2);
        entityData.set(DATA_RIFT_TYPE, type.id());
        entityData.set(DATA_ANIM_OFFSET, Math.abs(random.nextInt(1000)));
        if (type == RiftType.RETURN) {
            clampedStage = 2;
        }
        entityData.set(DATA_STAGE, clampedStage);
        int stones = switch (type) {
            case STABLE -> clampedStage >= 2 ? REQUIRED_STONES : (clampedStage == 1 ? STAGE_1_THRESHOLD : 0);
            case RETURN -> REQUIRED_STONES;
            case UNSTABLE -> 0;
        };
        entityData.set(DATA_STONES_FED, stones);
        if (type == RiftType.UNSTABLE) {
            this.spawnTimer = random.nextInt(SPAWN_INTERVAL_TICKS);
        }
        this.initialStageRolled = true;
        refreshDimensions();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RIFT_TYPE, RiftType.UNSTABLE.id());
        builder.define(DATA_STAGE, 0);
        builder.define(DATA_STONES_FED, 0);
        builder.define(DATA_ANIM_OFFSET, 0);
    }

    public RiftType getRiftType() {
        return RiftType.byId(entityData.get(DATA_RIFT_TYPE));
    }

    public int getStage() {
        return entityData.get(DATA_STAGE);
    }

    public int getStonesFed() {
        return entityData.get(DATA_STONES_FED);
    }

    public float getAnimationAge(float partialTick) {
        return this.tickCount + partialTick + entityData.get(DATA_ANIM_OFFSET);
    }

    @Override
    public Component getName() {
        return Component.translatable("entity.penglai.space_rift." + getRiftType().key());
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return switch (getRiftType()) {
            case UNSTABLE -> EntityDimensions.scalable(1.3F, 2.5F);
            case RETURN -> EntityDimensions.scalable(1.45F, 2.85F);
            case STABLE -> switch (getStage()) {
                case 2 -> EntityDimensions.scalable(1.45F, 2.85F);
                case 1 -> EntityDimensions.scalable(1.15F, 2.45F);
                default -> EntityDimensions.scalable(0.85F, 2.1F);
            };
        };
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_RIFT_TYPE.equals(key) || DATA_STAGE.equals(key)) {
            refreshDimensions();
        }
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (level() instanceof ServerLevel serverLevel) {
            RiftIndexSavedData.get(serverLevel).registerRift(blockPosition(), getRiftType().stable());
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        // 区块卸载同样会触发 remove，仅在实体被真正销毁时移除罗盘索引
        if (reason.shouldDestroy() && level() instanceof ServerLevel serverLevel) {
            RiftIndexSavedData.get(serverLevel).removeRift(blockPosition());
        }
        super.remove(reason);
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(Vec3.ZERO);

        if (level().isClientSide()) {
            spawnAmbientParticles();
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level();
        RiftType type = getRiftType();
        if (type == RiftType.UNSTABLE) {
            tickUnstable(serverLevel);
        } else if (type == RiftType.STABLE) {
            tickStable(serverLevel);
        } else {
            tickReturn(serverLevel);
        }
    }

    private void tickUnstable(ServerLevel serverLevel) {
        spawnTimer++;
        if (spawnTimer < SPAWN_INTERVAL_TICKS) {
            return;
        }
        spawnTimer = 0;

        BlockPos riftPos = blockPosition();
        Player nearestPlayer = serverLevel.getNearestPlayer(
                getX(),
                getY() + getBbHeight() * 0.5,
                getZ(),
                PLAYER_RANGE,
                entity -> entity instanceof Player p && !p.isSpectator()
        );
        if (nearestPlayer == null) {
            return;
        }

        AABB capBox = new AABB(riftPos).inflate(MOB_CAP_RANGE);
        int nearbyRiftMobs = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                capBox,
                e -> e.isAlive() && e.getPersistentData().getBoolean(PenglaiRiftEvents.RIFT_MOB_TAG)
        ).size();
        if (nearbyRiftMobs >= MAX_NEARBY_RIFT_MOBS) {
            return;
        }

        RiftMobPool.spawnEmpoweredMob(serverLevel, riftPos, serverLevel.random, nearestPlayer);
    }

    private void tickStable(ServerLevel serverLevel) {
        if (!initialStageRolled) {
            initialStageRolled = true;
            if (getStage() >= 2) {
                entityData.set(DATA_STONES_FED, REQUIRED_STONES);
            } else if (serverLevel.random.nextFloat() < 0.2F) {
                entityData.set(DATA_STONES_FED, REQUIRED_STONES);
                entityData.set(DATA_STAGE, 2);
                refreshDimensions();
            }
        }

        if ((this.tickCount + this.getId()) % 4 != 0) {
            return;
        }
        if (getStage() < 2) {
            pullAndAbsorbThrownStones(serverLevel);
        }

        List<ServerPlayer> players = serverLevel.players();
        if (players.isEmpty()) {
            return;
        }
        AABB hitBox = getBoundingBox().inflate(0.15);
        for (ServerPlayer player : players) {
            if (!player.isSpectator() && hitBox.intersects(player.getBoundingBox())) {
                if (getStage() >= 2) {
                    RiftTeleporter.enterPenglai(player, blockPosition());
                } else {
                    sendNarrowHint(player);
                }
            }
        }
    }

    private void tickReturn(ServerLevel serverLevel) {
        if ((this.tickCount + this.getId()) % 4 != 0) {
            return;
        }
        List<ServerPlayer> players = serverLevel.players();
        if (players.isEmpty()) {
            return;
        }
        AABB hitBox = getBoundingBox().inflate(0.15);
        for (ServerPlayer player : players) {
            if (!player.isSpectator() && hitBox.intersects(player.getBoundingBox())) {
                RiftTeleporter.returnToOverworld(player);
            }
        }
    }

    private void pullAndAbsorbThrownStones(ServerLevel serverLevel) {
        Vec3 center = new Vec3(getX(), getY() + getBbHeight() * 0.5, getZ());
        AABB searchBox = getBoundingBox().inflate(STONE_PULL_RADIUS);
        List<ItemEntity> items = serverLevel.getEntitiesOfClass(
                ItemEntity.class,
                searchBox,
                e -> e.isAlive() && e.getItem().is(PenglaiSpiritItems.SPIRIT_STONE.get())
        );

        for (ItemEntity itemEntity : items) {
            if (getStage() >= 2) {
                break;
            }
            Vec3 delta = center.subtract(itemEntity.position());
            double distSq = delta.lengthSqr();
            if (distSq <= STONE_ABSORB_RADIUS_SQ) {
                ItemStack stack = itemEntity.getItem();
                int needed = REQUIRED_STONES - getStonesFed();
                int consume = Math.min(needed, stack.getCount());
                if (consume <= 0) {
                    continue;
                }
                stack.shrink(consume);
                if (stack.isEmpty()) {
                    itemEntity.discard();
                } else {
                    itemEntity.setItem(stack);
                }
                int fed = addSpiritStones(serverLevel, consume);
                notifyNearbyPlayers(serverLevel, fed);
            } else {
                Vec3 pull = delta.normalize().scale(0.24);
                itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().scale(0.65).add(pull));
                itemEntity.hasImpulse = true;
            }
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        RiftType type = getRiftType();
        if (type == RiftType.UNSTABLE) {
            return InteractionResult.PASS;
        }
        if (type == RiftType.RETURN) {
            if (player instanceof ServerPlayer serverPlayer) {
                RiftTeleporter.returnToOverworld(serverPlayer);
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }

        if (getStage() >= 2) {
            if (player instanceof ServerPlayer serverPlayer) {
                RiftTeleporter.enterPenglai(serverPlayer, blockPosition());
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }

        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(PenglaiSpiritItems.SPIRIT_STONE.get())) {
            if (level() instanceof ServerLevel serverLevel) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                int fed = addSpiritStones(serverLevel, 1);
                boolean opened = fed >= REQUIRED_STONES;
                player.displayClientMessage(
                        opened
                                ? Component.translatable("message.penglai.rift.opened")
                                : Component.translatable("message.penglai.rift.widening", fed, REQUIRED_STONES),
                        true
                );
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }

        if (player instanceof ServerPlayer serverPlayer) {
            sendNarrowHint(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    private int addSpiritStones(ServerLevel serverLevel, int count) {
        initialStageRolled = true;
        int prevStage = getStage();
        int fed = Math.min(REQUIRED_STONES, getStonesFed() + count);
        int nextStage = fed >= REQUIRED_STONES ? 2 : (fed >= STAGE_1_THRESHOLD ? 1 : 0);
        entityData.set(DATA_STONES_FED, fed);
        if (nextStage != prevStage) {
            entityData.set(DATA_STAGE, nextStage);
            refreshDimensions();
        }
        boolean opened = fed >= REQUIRED_STONES;
        serverLevel.sendParticles(
                opened ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK,
                getX(),
                getY() + getBbHeight() * 0.5,
                getZ(),
                opened ? 36 : 12,
                0.4,
                0.65,
                0.4,
                0.06
        );
        serverLevel.playSound(
                null,
                getX(),
                getY() + getBbHeight() * 0.5,
                getZ(),
                opened ? SoundEvents.BEACON_ACTIVATE : SoundEvents.AMETHYST_CLUSTER_BREAK,
                SoundSource.AMBIENT,
                opened ? 1.0F : 0.85F,
                opened ? 1.15F : (0.9F + fed * 0.03F)
        );
        return fed;
    }

    private void notifyNearbyPlayers(ServerLevel serverLevel, int fed) {
        boolean opened = fed >= REQUIRED_STONES;
        Component msg = opened
                ? Component.translatable("message.penglai.rift.opened")
                : Component.translatable("message.penglai.rift.widening", fed, REQUIRED_STONES);
        Vec3 center = position();
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(center) <= 100.0) {
                player.displayClientMessage(msg, true);
            }
        }
    }

    private void sendNarrowHint(ServerPlayer player) {
        int now = player.server.getTickCount();
        int lastHint = player.getPersistentData().getInt(NARROW_HINT_TICK_KEY);
        if (now - lastHint >= 40) {
            player.getPersistentData().putInt(NARROW_HINT_TICK_KEY, now);
            player.displayClientMessage(
                    Component.translatable("message.penglai.rift.narrow", getStonesFed(), REQUIRED_STONES),
                    true
            );
        }
    }

    private void spawnAmbientParticles() {
        double cx = getX();
        double cy = getY() + getBbHeight() * 0.5;
        double cz = getZ();
        RiftType type = getRiftType();
        if (type == RiftType.UNSTABLE) {
            if (random.nextInt(2) == 0) {
                double angle = random.nextDouble() * Math.PI * 2.0;
                double radius = 0.55 + random.nextDouble() * 0.5;
                double ox = Math.cos(angle) * radius;
                double oy = (random.nextDouble() - 0.5) * 1.9;
                double oz = Math.sin(angle) * radius;
                level().addParticle(ParticleTypes.REVERSE_PORTAL, cx + ox, cy + oy, cz + oz, -ox * 0.2, 0.02, -oz * 0.2);
            }
            if (random.nextInt(3) == 0) {
                double ox = (random.nextDouble() - 0.5) * 0.9;
                double oy = (random.nextDouble() - 0.5) * 2.0;
                double oz = (random.nextDouble() - 0.5) * 0.9;
                level().addParticle(UNSTABLE_ARC, cx + ox, cy + oy, cz + oz, 0.0, 0.02, 0.0);
            }
            return;
        }

        if (type == RiftType.STABLE) {
            int stage = getStage();
            double spread = 0.25 + stage * 0.28;
            if (random.nextInt(stage == 2 ? 1 : 2) == 0) {
                double ox = (random.nextDouble() - 0.5) * spread * 2.0;
                double oy = (random.nextDouble() - 0.5) * (1.4 + stage * 0.45);
                double oz = (random.nextDouble() - 0.5) * spread * 2.0;
                level().addParticle(ParticleTypes.END_ROD, cx + ox, cy + oy, cz + oz, 0.0, 0.018, 0.0);
            }
            if (random.nextInt(3) == 0) {
                double angle = random.nextDouble() * Math.PI * 2.0;
                double r = 0.45 + stage * 0.28;
                level().addParticle(STABLE_MIST, cx + Math.cos(angle) * r, cy + (random.nextDouble() - 0.5) * 1.6, cz + Math.sin(angle) * r, 0.0, 0.01, 0.0);
            }
            return;
        }

        // RETURN
        if (random.nextInt(2) == 0) {
            double ox = (random.nextDouble() - 0.5) * 1.1;
            double oy = (random.nextDouble() - 0.5) * 2.1;
            double oz = (random.nextDouble() - 0.5) * 1.1;
            level().addParticle(ParticleTypes.END_ROD, cx + ox, cy + oy, cz + oz, 0.0, 0.025, 0.0);
        }
        if (random.nextInt(3) == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double r = 0.85 + random.nextDouble() * 0.25;
            level().addParticle(RETURN_MIST, cx + Math.cos(angle) * r, cy + (random.nextDouble() - 0.5) * 1.8, cz + Math.sin(angle) * r, 0.0, 0.018, 0.0);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains(KEY_TYPE)) {
            entityData.set(DATA_RIFT_TYPE, RiftType.byId(tag.getInt(KEY_TYPE)).id());
        }
        int stage = Mth.clamp(tag.getInt(KEY_STAGE), 0, 2);
        entityData.set(DATA_STAGE, getRiftType() == RiftType.RETURN ? 2 : stage);
        entityData.set(DATA_STONES_FED, Mth.clamp(tag.getInt(KEY_STONES_FED), 0, REQUIRED_STONES));
        spawnTimer = tag.getInt(KEY_SPAWN_TIMER);
        initialStageRolled = tag.getBoolean(KEY_ROLLED);
        refreshDimensions();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt(KEY_TYPE, getRiftType().id());
        tag.putInt(KEY_STAGE, getStage());
        tag.putInt(KEY_STONES_FED, getStonesFed());
        tag.putInt(KEY_SPAWN_TIMER, spawnTimer);
        tag.putBoolean(KEY_ROLLED, initialStageRolled);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Nullable
    @Override
    public ItemStack getPickResult() {
        return null;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1.5);
    }
}
