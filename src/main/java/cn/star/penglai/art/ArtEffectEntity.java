package cn.star.penglai.art;

import cn.star.penglai.network.S2CCelestialEventPayload;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ArtEffectEntity extends Entity implements GeoEntity {
    // V2 已全面切换至 PenglaiVfxEngine 3D 体积光效，不再映射旧纸片 fx_*.geo.json
    public static String resolveFxId(String kind) {
        return null;
    }

    @FunctionalInterface
    public interface ClientTickHook {
        void onClientTick(ArtEffectEntity entity);
    }

    private static volatile ClientTickHook clientTickHook;

    public static void setClientTickHook(ClientTickHook hook) {
        clientTickHook = hook;
    }

    private static final EntityDataAccessor<String> DATA_KIND =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> DATA_ARCHETYPE =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_CELESTIAL =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TIER =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LENGTH =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_DURATION =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SECONDARY_COLOR =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ACCENT_COLOR =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_VFX_SEED =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_INTENSITY =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TARGET_X =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TARGET_Y =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TARGET_Z =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_YAW =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_PITCH =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_OWNER_ID =
            SynchedEntityData.defineId(ArtEffectEntity.class, EntityDataSerializers.INT);

    private UUID ownerUuid;
    private UUID targetEntityUuid;
    private ResourceLocation artId;
    private float baseDamage;
    private int wardHp = 45;
    private int hitCount;
    private int actionTimer;
    private Vec3 velocityVec = Vec3.ZERO;
    private final Set<UUID> hitEntities = new HashSet<>();
    private final Map<UUID, Integer> perTargetHits = new HashMap<>();
    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);
    public boolean v3BurstTriggered = false;

    // 服务端逻辑战斗参数，与客户端宏大渲染 DATA_RADIUS 解耦
    private float combatRadius = 0.0F;
    private float combatHalfHeight = 2.5F;
    private float homingMaxTurnDeg = 0.0F;
    private float homingAcquireRange = 0.0F;
    private boolean homingHorizontalOnly = false;
    private int hitSoundThrottleTick = -10;
    private long hitConfirmThrottleTick = -10;
    private int hitBurstCountThisTick = 0;

    public ArtEffectEntity(EntityType<? extends ArtEffectEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static CelestialArchetype resolveDefaultCelestial(ArtTier tier, VfxArchetype arch, String kind, int primaryRgb) {
        if (tier == null || tier.ordinal() < 2) {
            return CelestialArchetype.NONE;
        }
        if ("jiuxiao_bolt".equals(kind) || "xinghe_sword".equals(kind) || "lihuo_trail".equals(kind)) {
            return CelestialArchetype.NONE;
        }
        if ("xushen_chain".equals(kind)) {
            return CelestialArchetype.XUSHEN_SOUL_ECLIPSE;
        }
        VfxArchetype a = arch != null ? arch : VfxArchetype.fromKind(kind);
        boolean xiantai = tier.ordinal() >= 3;
        return switch (a) {
            case TRIBULATION_STORM_DOME -> CelestialArchetype.THUNDER_CATACLYSM;
            case LIGHTNING_FRACTAL_BOLT -> xiantai ? CelestialArchetype.THUNDER_CATACLYSM : CelestialArchetype.NONE;
            case STAR_RIVER_SANCTUARY -> CelestialArchetype.STAR_RIVER_DESCENT;
            case ANCIENT_ARRAY_DOMAIN -> CelestialArchetype.STAR_RIVER_DESCENT;
            case CANGHAI_TIDAL_CURTAIN, FROST_LOTUS_CRYSTAL -> CelestialArchetype.ABYSSAL_DELUGE;
            case TWELVE_PETAL_JADE_LOTUS, COLOSSAL_JADE_PILLAR -> CelestialArchetype.PURE_LOTUS_EPOCH;
            case STASIS_CHRONO_SPHERE, ARMILLARY_TIME_REVERSAL -> CelestialArchetype.CHRONO_STASIS_REALM;
            case CAUSAL_RIFT_SEVER -> CelestialArchetype.CAUSAL_SKY_REND;
            case PHOENIX_FLAME_WINGS -> CelestialArchetype.SOLAR_INFERNO_SKY;
            case SOLAR_INK_VINE_REALM -> {
                int r = (primaryRgb >> 16) & 0xFF;
                int g = (primaryRgb >> 8) & 0xFF;
                int b = primaryRgb & 0xFF;
                yield (r > 190 && g > 120 && b < 110)
                        ? CelestialArchetype.SOLAR_INFERNO_SKY
                        : CelestialArchetype.PURE_LOTUS_EPOCH;
            }
            default -> xiantai ? CelestialArchetype.PURE_LOTUS_EPOCH : CelestialArchetype.NONE;
        };
    }

    public static ArtEffectEntity spawn(ServerLevel level,
                                        ServerPlayer owner,
                                        String kind,
                                        ArtTier tier,
                                        Vec3 pos,
                                        float radius,
                                        float length,
                                        int durationTicks,
                                        int colorHex,
                                        float baseDamage) {
        VfxArchetype arch = VfxArchetype.fromKind(kind);
        CelestialArchetype celestial = resolveDefaultCelestial(tier, arch, kind, colorHex);
        return spawn(level, owner, kind, arch, celestial, tier, pos, radius, length, durationTicks,
                colorHex,
                VfxArchetype.deriveSecondaryRgb(colorHex),
                VfxArchetype.deriveAccentRgb(colorHex),
                arch.defaultIntensity(),
                baseDamage);
    }

    public static ArtEffectEntity spawn(ServerLevel level,
                                        ServerPlayer owner,
                                        String kind,
                                        VfxArchetype archetype,
                                        ArtTier tier,
                                        Vec3 pos,
                                        float radius,
                                        float length,
                                        int durationTicks,
                                        int primaryColorHex,
                                        int secondaryColorHex,
                                        int accentColorHex,
                                        float intensity,
                                        float baseDamage) {
        CelestialArchetype celestial = resolveDefaultCelestial(tier, archetype, kind, primaryColorHex);
        return spawn(level, owner, kind, archetype, celestial, tier, pos, radius, length, durationTicks,
                primaryColorHex, secondaryColorHex, accentColorHex, intensity, baseDamage);
    }

    public static ArtEffectEntity spawn(ServerLevel level,
                                        ServerPlayer owner,
                                        String kind,
                                        VfxArchetype archetype,
                                        CelestialArchetype celestial,
                                        ArtTier tier,
                                        Vec3 pos,
                                        float radius,
                                        float length,
                                        int durationTicks,
                                        int primaryColorHex,
                                        int secondaryColorHex,
                                        int accentColorHex,
                                        float intensity,
                                        float baseDamage) {
        VfxArchetype safeArch = archetype != null ? archetype : VfxArchetype.fromKind(kind);
        CelestialArchetype safeCelestial = celestial != null ? celestial : CelestialArchetype.NONE;
        ArtEffectEntity e = new ArtEffectEntity(PenglaiArtEntities.ART_EFFECT.get(), level);
        e.setPos(pos.x, pos.y, pos.z);
        e.ownerUuid = owner.getUUID();
        e.artId = ArtDamageHelper.currentArtId();
        e.baseDamage = baseDamage;
        e.setEffectKind(kind);
        e.setArchetype(safeArch);
        e.setCelestial(safeCelestial);
        e.setTierOrdinal(tier.ordinal());
        e.setRadius(radius);
        e.setLength(length);
        e.setDurationTicks(Math.max(1, durationTicks));
        e.setColorHex(primaryColorHex);
        e.setSecondaryColorHex(secondaryColorHex);
        e.setAccentColorHex(accentColorHex);
        e.setIntensity(intensity);
        e.setVfxSeed(level.random.nextInt());
        e.setOwnerEntityId(owner.getId());
        e.setTargetPos(pos);
        e.setYRotDeg(owner.getYRot());
        e.setXRotDeg(owner.getXRot());
        level.addFreshEntity(e);
        if (safeCelestial != CelestialArchetype.NONE && !isSubEffectKind(kind)) {
            boolean xiantai = tier.ordinal() >= ArtTier.XIANTAI_IMMORTAL.ordinal();
            float skyIntensity = xiantai ? 0.95F : 0.42F;
            float skyRadius = Math.max(radius * 2.5F, safeCelestial.defaultRadius());
            int skyDur = xiantai ? Math.max(14, durationTicks - 2) : Math.max(14, durationTicks - 5);
            S2CCelestialEventPayload.broadcast(level, safeCelestial, pos.x, pos.y, pos.z,
                    skyRadius, skyDur, primaryColorHex, accentColorHex, skyIntensity);
        }
        return e;
    }

    private static boolean isSubEffectKind(String kind) {
        return "jiuxiao_bolt".equals(kind) || "xinghe_sword".equals(kind) || "lihuo_trail".equals(kind);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_KIND, "yulei_bolt");
        builder.define(DATA_ARCHETYPE, "");
        builder.define(DATA_CELESTIAL, CelestialArchetype.NONE.id());
        builder.define(DATA_TIER, 0);
        builder.define(DATA_RADIUS, 1.5F);
        builder.define(DATA_LENGTH, 2.0F);
        builder.define(DATA_DURATION, 20);
        builder.define(DATA_COLOR, 0xFF7FD4C6);
        builder.define(DATA_SECONDARY_COLOR, 0);
        builder.define(DATA_ACCENT_COLOR, 0);
        builder.define(DATA_VFX_SEED, 0);
        builder.define(DATA_INTENSITY, 1.0F);
        builder.define(DATA_TARGET_X, 0.0F);
        builder.define(DATA_TARGET_Y, 0.0F);
        builder.define(DATA_TARGET_Z, 0.0F);
        builder.define(DATA_YAW, 0.0F);
        builder.define(DATA_PITCH, 0.0F);
        builder.define(DATA_OWNER_ID, -1);
    }

    public String getEffectKind() {
        return entityData.get(DATA_KIND);
    }

    public void setEffectKind(String kind) {
        entityData.set(DATA_KIND, kind == null ? "yulei_bolt" : kind);
    }

    public VfxArchetype getArchetype() {
        VfxArchetype explicit = VfxArchetype.fromNameOrNull(entityData.get(DATA_ARCHETYPE));
        return explicit != null ? explicit : VfxArchetype.fromKind(getEffectKind());
    }

    public void setArchetype(VfxArchetype archetype) {
        entityData.set(DATA_ARCHETYPE, archetype == null ? "" : archetype.name());
    }

    public void setArchetypeName(String name) {
        entityData.set(DATA_ARCHETYPE, name == null ? "" : name);
    }

    public CelestialArchetype getCelestial() {
        return CelestialArchetype.byId(entityData.get(DATA_CELESTIAL));
    }

    public void setCelestial(CelestialArchetype celestial) {
        entityData.set(DATA_CELESTIAL, (celestial != null ? celestial : CelestialArchetype.NONE).id());
    }

    public int getSecondaryColorHex() {
        int val = entityData.get(DATA_SECONDARY_COLOR);
        return val != 0 ? val : VfxArchetype.deriveSecondaryRgb(getColorHex());
    }

    public void setSecondaryColorHex(int color) {
        entityData.set(DATA_SECONDARY_COLOR, color);
    }

    public int getAccentColorHex() {
        int val = entityData.get(DATA_ACCENT_COLOR);
        return val != 0 ? val : VfxArchetype.deriveAccentRgb(getColorHex());
    }

    public void setAccentColorHex(int color) {
        entityData.set(DATA_ACCENT_COLOR, color);
    }

    public int getVfxSeed() {
        int seed = entityData.get(DATA_VFX_SEED);
        return seed != 0 ? seed : getId() * 1973 + 9277;
    }

    public void setVfxSeed(int seed) {
        entityData.set(DATA_VFX_SEED, seed);
    }

    public float getIntensity() {
        float v = entityData.get(DATA_INTENSITY);
        return v > 0.0F ? v : getArchetype().defaultIntensity();
    }

    public void setIntensity(float intensity) {
        entityData.set(DATA_INTENSITY, Math.max(0.1F, intensity));
    }

    public int getTierOrdinal() {
        return entityData.get(DATA_TIER);
    }

    public void setTierOrdinal(int tier) {
        entityData.set(DATA_TIER, tier);
    }

    public float getRadius() {
        return entityData.get(DATA_RADIUS);
    }

    public void setRadius(float radius) {
        entityData.set(DATA_RADIUS, radius);
    }

    public float getLength() {
        return entityData.get(DATA_LENGTH);
    }

    public void setLength(float length) {
        entityData.set(DATA_LENGTH, length);
    }

    public int getDurationTicks() {
        return entityData.get(DATA_DURATION);
    }

    public void setDurationTicks(int ticks) {
        entityData.set(DATA_DURATION, ticks);
    }

    public int getColorHex() {
        return entityData.get(DATA_COLOR);
    }

    public void setColorHex(int color) {
        entityData.set(DATA_COLOR, color);
    }

    public Vec3 getTargetPos() {
        return new Vec3(entityData.get(DATA_TARGET_X), entityData.get(DATA_TARGET_Y), entityData.get(DATA_TARGET_Z));
    }

    public void setTargetPos(Vec3 pos) {
        entityData.set(DATA_TARGET_X, (float) pos.x);
        entityData.set(DATA_TARGET_Y, (float) pos.y);
        entityData.set(DATA_TARGET_Z, (float) pos.z);
    }

    public float getYRotDeg() {
        return entityData.get(DATA_YAW);
    }

    public void setYRotDeg(float yaw) {
        entityData.set(DATA_YAW, yaw);
        this.setYRot(yaw);
    }

    public float getXRotDeg() {
        return entityData.get(DATA_PITCH);
    }

    public void setXRotDeg(float pitch) {
        entityData.set(DATA_PITCH, pitch);
        this.setXRot(pitch);
    }

    public int getOwnerEntityId() {
        return entityData.get(DATA_OWNER_ID);
    }

    public void setOwnerEntityId(int id) {
        entityData.set(DATA_OWNER_ID, id);
    }

    public void setVelocityVec(Vec3 vel) {
        this.velocityVec = vel;
    }

    public void setTargetEntityUuid(UUID uuid) {
        this.targetEntityUuid = uuid;
    }

    public ResourceLocation getArtId() {
        return artId;
    }

    public void setArtId(ResourceLocation artId) {
        this.artId = artId;
    }

    public void setWardHp(int wardHp) {
        this.wardHp = wardHp;
    }

    public ArtEffectEntity configureCombatBounds(float combatRadius, float combatHalfHeight) {
        this.combatRadius = combatRadius;
        this.combatHalfHeight = Math.max(0.5F, combatHalfHeight);
        return this;
    }

    public ArtEffectEntity configureHoming(UUID targetUuid, float maxTurnDeg, float acquireRange, boolean horizontalOnly) {
        this.targetEntityUuid = targetUuid;
        this.homingMaxTurnDeg = Math.max(0.0F, maxTurnDeg);
        this.homingAcquireRange = Math.max(0.0F, acquireRange);
        this.homingHorizontalOnly = horizontalOnly;
        return this;
    }

    public float effectiveCombatRadius() {
        if (this.combatRadius > 0.0F) {
            return this.combatRadius;
        }
        return switch (getEffectKind()) {
            case "shenhuo_plume" -> 1.55F;
            case "qingfeng_blade" -> 1.70F;
            case "jiyi_wave" -> 2.60F;
            case "luangu_wave" -> 3.40F;
            case "lihuo_phoenix" -> 4.00F;
            case "canghai_wave" -> 5.80F;
            case "douzhan_seal" -> 5.50F;
            case "liangyi_array" -> 8.50F;
            case "qiutian_finger" -> 5.50F;
            case "xuanbing_lotus" -> 3.20F;
            case "jiuxiao_cloud" -> 12.50F;
            case "xinghe_dome" -> 11.50F;
            case "qinglian_sanctuary" -> 11.00F;
            case "lihuo_trail" -> 2.40F;
            case "xinghe_sword" -> 3.20F;
            default -> Math.min(getRadius(), 10.0F);
        };
    }

    public float effectiveCombatHalfHeight() {
        if (this.combatRadius > 0.0F) {
            return this.combatHalfHeight;
        }
        return switch (getEffectKind()) {
            case "shenhuo_plume" -> 1.8F;
            case "qingfeng_blade" -> 1.9F;
            case "jiyi_wave" -> 2.6F;
            case "luangu_wave" -> 3.0F;
            case "lihuo_phoenix" -> 3.5F;
            case "canghai_wave" -> 5.8F;
            case "douzhan_seal" -> 4.5F;
            case "liangyi_array" -> 5.0F;
            case "qiutian_finger" -> 6.0F;
            case "xuanbing_lotus" -> 3.5F;
            case "jiuxiao_cloud", "xinghe_dome" -> 12.0F;
            case "qinglian_sanctuary" -> 6.0F;
            default -> 3.5F;
        };
    }

    public float getProgress(float partialTick) {
        int dur = Math.max(1, getDurationTicks());
        return Mth.clamp((this.tickCount + partialTick) / dur, 0.0F, 1.0F);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        double r = Math.max(getRadius(), 24.0) + 16.0;
        double top = Math.max(getLength() + 24.0, 128.0);
        return new AABB(getX() - r, getY() - 8.0, getZ() - r, getX() + r, getY() + top, getZ() + r);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSq) {
        return distanceSq < 256.0 * 256.0;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= getDurationTicks()) {
            if (!level().isClientSide()) {
                discard();
            }
            return;
        }
        if (level().isClientSide()) {
            spawnAmbientParticles();
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level();
        ServerPlayer owner = resolveOwner(serverLevel);
        if (owner == null) {
            discard();
            return;
        }
        ResourceLocation prevArt = ArtDamageHelper.pushCurrentArt(this.artId);
        try {
            tickServerLogic(serverLevel, owner);
        } finally {
            ArtDamageHelper.popCurrentArt(prevArt);
        }
    }

    private ServerPlayer resolveOwner(ServerLevel level) {
        if (ownerUuid == null) {
            return null;
        }
        Entity e = level.getServer().getPlayerList().getPlayer(ownerUuid);
        return e instanceof ServerPlayer sp && sp.isAlive() && sp.serverLevel() == level ? sp : null;
    }

    private void tickServerLogic(ServerLevel level, ServerPlayer owner) {
        hitBurstCountThisTick = 0;
        String kind = getEffectKind();
        switch (kind) {
            case "shenhuo_plume" -> tickProjectile(level, owner, false, true, false);
            case "qingfeng_blade" -> tickProjectile(level, owner, false, false, true);
            case "jiyi_wave" -> tickJiyiWave(level, owner);
            case "luangu_wave" -> tickLuanguWave(level, owner);
            case "huichun_dew", "sushi_astrolabe", "qinglian_orbit" -> {
                setPos(owner.getX(), owner.getY() + (kind.equals("huichun_dew") ? 2.1 : 0.9), owner.getZ());
            }
            case "xuanshi_wall" -> tickXuanshiWall(level, owner);
            case "douzhan_seal" -> {
                if (this.tickCount == 8) {
                    float r = effectiveCombatRadius();
                    float h = effectiveCombatHalfHeight();
                    for (LivingEntity t : findEnemies(level, owner, position(), r, h)) {
                        if (ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true)) {
                            emitHitConfirm(level, owner);
                        }
                        Vec3 push = t.position().subtract(position());
                        Vec3 dir = push.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : push.normalize();
                        t.setDeltaMovement(dir.x * 0.55, 0.35, dir.z * 0.55);
                        t.hurtMarked = true;
                        if (t.distanceToSqr(position()) <= 9.0) {
                            ArtDamageHelper.applyStun(t, 24, 12, 240);
                        }
                    }
                    level.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7F, 0.7F);
                }
            }
            case "liangyi_array" -> {
                if (this.tickCount % 10 == 0 && actionTimer < 8) {
                    actionTimer++;
                    float r = effectiveCombatRadius();
                    float h = effectiveCombatHalfHeight();
                    for (LivingEntity t : findEnemies(level, owner, position(), r, h)) {
                        if (ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true)) {
                            emitHitConfirm(level, owner);
                        }
                        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, false, true, true));
                    }
                    level.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.35F, 1.35F);
                }
            }
            case "qiutian_finger" -> {
                if (this.tickCount == 12) {
                    float r = effectiveCombatRadius();
                    float h = effectiveCombatHalfHeight();
                    for (LivingEntity t : findEnemies(level, owner, position(), r, h)) {
                        if (ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true)) {
                            emitHitConfirm(level, owner);
                        }
                        ArtDamageHelper.applyGroundLock(t, 80);
                        ArtDamageHelper.applyStun(t, 30, 15, 240);
                        t.setDeltaMovement(t.getDeltaMovement().x * 0.2, -0.9, t.getDeltaMovement().z * 0.2);
                        t.hurtMarked = true;
                    }
                    level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.9F, 0.65F);
                }
            }
            case "wanxian_array" -> {
                if (this.tickCount % 10 == 0) {
                    double rSq = getRadius() * getRadius();
                    for (ServerPlayer sp : level.players()) {
                        if (sp.distanceToSqr(position()) <= rSq && (sp == owner || ArtDamageHelper.isFriendlyTarget(owner, sp))) {
                            PenglaiArtEntities.getState(sp).setWanxianBuffTicks(24);
                            if (this.tickCount % 20 == 0) {
                                sp.heal(sp.getMaxHealth() * 0.02F);
                            }
                        }
                    }
                }
            }
            case "xuanbing_lotus" -> {
                if (this.tickCount == 4) {
                    float r = effectiveCombatRadius();
                    float h = effectiveCombatHalfHeight();
                    for (LivingEntity t : findEnemies(level, owner, position(), r, h)) {
                        if (ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true)) {
                            emitHitConfirm(level, owner);
                        }
                        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2, false, true, true));
                    }
                    level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.55F, 1.45F);
                }
            }
            case "lihuo_phoenix" -> tickLihuoPhoenix(level, owner);
            case "lihuo_trail" -> {
                if (this.tickCount % 15 == 0) {
                    for (LivingEntity t : findEnemies(level, owner, position(), effectiveCombatRadius(), effectiveCombatHalfHeight())) {
                        ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, false);
                        t.igniteForSeconds(2.0F);
                    }
                }
            }
            case "dingxian_seal" -> {
                LivingEntity tracked = null;
                if (targetEntityUuid != null && level.getEntity(targetEntityUuid) instanceof LivingEntity le
                        && ArtTargetResolver.isValidBaseTarget(owner, le)) {
                    tracked = le;
                }
                if (tracked == null) {
                    long now = level.getGameTime();
                    double bestSq = 36.0;
                    for (LivingEntity cand : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.0),
                            e -> ArtTargetResolver.isSoftLockable(ArtTargetResolver.classifyTarget(owner, e))
                                    && e.getPersistentData().getLong(ArtDamageHelper.TAG_FREEZE_UNTIL) > now)) {
                        double dSq = cand.distanceToSqr(this);
                        if (dSq < bestSq) {
                            bestSq = dSq;
                            tracked = cand;
                        }
                    }
                    targetEntityUuid = tracked != null ? tracked.getUUID() : null;
                }
                if (tracked != null) {
                    setPos(tracked.getX(), tracked.getY() + tracked.getBbHeight() * 0.5, tracked.getZ());
                } else {
                    discard();
                }
            }
            case "duanyin_line" -> {
                if (this.tickCount == 12) {
                    LivingEntity living = targetEntityUuid != null && level.getEntity(targetEntityUuid) instanceof LivingEntity le
                            && ArtTargetResolver.isValidBaseTarget(owner, le) ? le : null;
                    if (living == null) {
                        living = ArtTargetResolver.reacquireTarget(owner, null, getTargetPos(), 10.0, 32.0, 22.0);
                        if (living != null) {
                            targetEntityUuid = living.getUUID();
                        }
                    }
                    if (living != null) {
                        Vec3 hitCenter = ArtTargetResolver.getTargetCenter(living);
                        setTargetPos(hitCenter);
                        float lostBonus = Math.min(ArtDamageHelper.isBossLike(living) ? 120.0F : 160.0F,
                                (living.getMaxHealth() - living.getHealth()) * 0.10F);
                        if (ArtDamageHelper.dealConceptualDamage(owner, living, baseDamage + lostBonus)) {
                            emitHitConfirm(level, owner);
                        }
                        ArtDamageHelper.applyNoHeal(living, 160);
                        ArtVfxProfiles.burst(level, this.artId, hitCenter, 2.2F, 18);
                        level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.65F, 1.8F);
                    }
                }
            }
            case "suodi_rift" -> {
                if (this.tickCount == 16) {
                    Vec3 a = position();
                    Vec3 b = getTargetPos();
                    for (LivingEntity t : findEnemiesAlongSegment(level, owner, a, b, 3.0, 4.5)) {
                        if (hitEntities.add(t.getUUID())) {
                            if (ArtDamageHelper.dealConceptualDamage(owner, t, baseDamage)) {
                                emitHitConfirm(level, owner);
                            }
                        }
                    }
                    level.playSound(null, b.x, b.y, b.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.4F);
                }
            }
            case "jiuxiao_cloud" -> tickJiuxiaoCloud(level, owner);
            case "canghai_wave" -> tickCanghaiWave(level, owner);
            case "xinghe_dome" -> tickXingheDome(level, owner);
            case "xinghe_sword" -> {
                if (this.tickCount == 8) {
                    for (LivingEntity t : findEnemies(level, owner, position(), effectiveCombatRadius(), 3.5)) {
                        int prev = perTargetHits.getOrDefault(t.getUUID(), 0);
                        if (prev < 1) {
                            perTargetHits.put(t.getUUID(), 1);
                            ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true);
                        }
                    }
                }
            }
            case "qinglian_sanctuary" -> {
                if (this.tickCount % 20 == 0) {
                    float r = effectiveCombatRadius();
                    float h = effectiveCombatHalfHeight();
                    for (LivingEntity t : findEnemies(level, owner, position(), r, h)) {
                        ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true);
                        ArtDamageHelper.applyArmorBreak(t, 40, 0.30);
                    }
                    double rSq = r * r;
                    for (ServerPlayer sp : level.players()) {
                        if (sp.distanceToSqr(position()) <= rSq && (sp == owner || sp.isAlliedTo(owner))) {
                            float healScale = (float) cn.star.penglai.equipment.AccessoryLookup.getHealingBonusMultiplier(owner);
                            sp.heal(sp.getMaxHealth() * 0.08F * healScale);
                            sp.removeEffect(MobEffects.POISON);
                            sp.removeEffect(MobEffects.WITHER);
                            sp.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                            sp.removeEffect(MobEffects.WEAKNESS);
                        }
                    }
                }
            }
            case "xushen_chain" -> tickXushenChain(level, owner);
            default -> {
            }
        }
    }

    private void steerVelocityTowardsTarget(ServerLevel level, ServerPlayer owner) {
        if (homingMaxTurnDeg <= 0.0F || velocityVec.lengthSqr() < 1.0E-6) {
            return;
        }
        double speed = velocityVec.length();
        Vec3 curDir = velocityVec.scale(1.0 / speed);
        LivingEntity target = null;
        if (targetEntityUuid != null) {
            Entity ent = level.getEntity(targetEntityUuid);
            if (ent instanceof LivingEntity living
                    && ArtTargetResolver.isValidBaseTarget(owner, living)
                    && !hitEntities.contains(targetEntityUuid)
                    && living.distanceToSqr(this) <= 34.0 * 34.0) {
                Vec3 toCur = ArtTargetResolver.getTargetCenter(living).subtract(position());
                if (homingHorizontalOnly) {
                    toCur = new Vec3(toCur.x, 0.0, toCur.z);
                }
                // 超过 55° 视为已擦肩飞过，清空当前目标以便立刻重寻前方其他敌对
                if (toCur.lengthSqr() >= 1.0E-4 && curDir.dot(toCur.normalize()) >= 0.5735764) {
                    target = living;
                } else {
                    targetEntityUuid = null;
                }
            } else {
                targetEntityUuid = null;
            }
        }
        if (target == null && homingAcquireRange > 0.0F) {
            double acquireR = Math.max(homingAcquireRange, 12.0);
            AABB search = getBoundingBox().inflate(acquireR);
            double maxAngleRad = Math.toRadians(55.0);
            double minDot = Math.cos(maxAngleRad);
            double bestDistSq = acquireR * acquireR;
            double bestScore = Double.MAX_VALUE;
            for (LivingEntity cand : level.getEntitiesOfClass(LivingEntity.class, search,
                    e -> !hitEntities.contains(e.getUUID())
                            && ArtTargetResolver.isSoftLockable(ArtTargetResolver.classifyTarget(owner, e)))) {
                Vec3 to = ArtTargetResolver.getTargetCenter(cand).subtract(position());
                if (homingHorizontalOnly) {
                    to = new Vec3(to.x, 0.0, to.z);
                }
                double dSq = to.lengthSqr();
                if (dSq < 1.0E-4 || dSq > bestDistSq) {
                    continue;
                }
                double d = Math.sqrt(dSq);
                double dotCand = curDir.dot(to.scale(1.0 / d));
                if (dotCand < minDot) {
                    continue;
                }
                double angleNorm = Math.acos(Mth.clamp(dotCand, -1.0, 1.0)) / maxAngleRad;
                double distNorm = d / acquireR;
                double score = angleNorm * 0.45 + distNorm * 0.55;
                if (score < bestScore) {
                    bestScore = score;
                    target = cand;
                    targetEntityUuid = cand.getUUID();
                }
            }
        }
        if (target == null) {
            return;
        }
        Vec3 toTarget = ArtTargetResolver.getTargetCenter(target).subtract(position());
        if (homingHorizontalOnly) {
            toTarget = new Vec3(toTarget.x, 0.0, toTarget.z);
        }
        if (toTarget.lengthSqr() < 1.0E-4) {
            return;
        }
        Vec3 desiredDir = toTarget.normalize();
        double dot = Mth.clamp(curDir.dot(desiredDir), -1.0, 1.0);
        if (dot < 0.5735764) {
            targetEntityUuid = null;
            return;
        }
        double angleRad = Math.acos(dot);
        double maxTurnRad = Math.toRadians(homingMaxTurnDeg);
        Vec3 nextDir;
        if (angleRad <= maxTurnRad) {
            nextDir = desiredDir;
        } else {
            double t = maxTurnRad / angleRad;
            double sinA = Math.sin(angleRad);
            double w0 = Math.sin((1.0 - t) * angleRad) / sinA;
            double w1 = Math.sin(t * angleRad) / sinA;
            nextDir = curDir.scale(w0).add(desiredDir.scale(w1)).normalize();
        }
        velocityVec = nextDir.scale(speed);
        setYRotDeg((float) (Mth.atan2(-nextDir.x, nextDir.z) * Mth.RAD_TO_DEG));
        if (!homingHorizontalOnly) {
            setXRotDeg((float) (Mth.atan2(-nextDir.y, Math.hypot(nextDir.x, nextDir.z)) * Mth.RAD_TO_DEG));
        }
    }

    private Vec3 followGroundSlope(ServerLevel level, Vec3 next, double hoverOffset) {
        double groundY = ArtTargetResolver.resolveGroundY(level, next.x, next.y + 0.5, next.z, 2, 2, next.y - hoverOffset);
        double desiredY = groundY + hoverOffset;
        double deltaY = Mth.clamp(desiredY - next.y, -0.45, 0.45);
        return new Vec3(next.x, next.y + deltaY, next.z);
    }

    private void tickProjectile(ServerLevel level, ServerPlayer owner, boolean weaponArt, boolean ignite, boolean pierceAll) {
        steerVelocityTowardsTarget(level, owner);
        Vec3 prev = position();
        Vec3 next = prev.add(velocityVec);
        boolean hitWall = false;
        if (!pierceAll) {
            BlockHitResult blockHit = level.clip(new ClipContext(prev, next,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
            if (blockHit.getType() == HitResult.Type.BLOCK) {
                next = blockHit.getLocation();
                hitWall = true;
            }
        }
        setPos(next.x, next.y, next.z);
        float combatR = effectiveCombatRadius();
        float halfH = effectiveCombatHalfHeight();
        String kind = getEffectKind();
        for (LivingEntity t : findEnemiesAlongSegment(level, owner, prev, next, combatR, halfH)) {
            if (!hitEntities.add(t.getUUID())) {
                continue;
            }
            boolean dealt = weaponArt
                    ? ArtDamageHelper.dealWeaponArtDamage(owner, t, baseDamage)
                    : ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, false);
            if (dealt) {
                emitProjectileHitFeedback(level, owner, t, kind);
                if (ignite) {
                    t.igniteForSeconds(3.0F);
                }
            }
            hitCount++;
            if (!pierceAll && hitCount >= 1) {
                if ("shenhuo_plume".equals(kind)) {
                    for (LivingEntity splash : findEnemies(level, owner, t.position(), 1.2, 1.8)) {
                        if (splash != t && hitEntities.add(splash.getUUID())) {
                            ArtDamageHelper.dealMagicDamage(owner, splash, baseDamage * 0.5F, false);
                            splash.igniteForSeconds(2.0F);
                        }
                    }
                }
                discard();
                return;
            }
        }
        if (hitWall) {
            if ("shenhuo_plume".equals(kind)) {
                for (LivingEntity splash : findEnemies(level, owner, next, 1.8, 2.0)) {
                    if (hitEntities.add(splash.getUUID())) {
                        if (ArtDamageHelper.dealMagicDamage(owner, splash, baseDamage * 0.6F, false)) {
                            emitProjectileHitFeedback(level, owner, splash, kind);
                        }
                        splash.igniteForSeconds(2.0F);
                    }
                }
                ArtVfxProfiles.burst(level, this.artId, next, 1.4F, 10);
            }
            discard();
        }
    }

    private void tickJiyiWave(ServerLevel level, ServerPlayer owner) {
        steerVelocityTowardsTarget(level, owner);
        Vec3 prev = position();
        Vec3 next = prev.add(velocityVec);
        setPos(next.x, next.y, next.z);
        for (LivingEntity t : findEnemiesAlongSegment(level, owner, prev, next, effectiveCombatRadius(), effectiveCombatHalfHeight())) {
            if (!hitEntities.add(t.getUUID())) {
                continue;
            }
            float decay = (float) Math.pow(0.7, Math.min(3, hitCount));
            if (ArtDamageHelper.dealWeaponArtDamage(owner, t, baseDamage * decay)) {
                emitProjectileHitFeedback(level, owner, t, "jiyi_wave");
            }
            hitCount++;
        }
    }

    private void tickLuanguWave(ServerLevel level, ServerPlayer owner) {
        steerVelocityTowardsTarget(level, owner);
        Vec3 prev = position();
        Vec3 next = followGroundSlope(level, prev.add(velocityVec), 0.6);
        setPos(next.x, next.y, next.z);
        for (LivingEntity t : findEnemiesAlongSegment(level, owner, prev, next, effectiveCombatRadius(), effectiveCombatHalfHeight())) {
            if (!hitEntities.add(t.getUUID())) {
                continue;
            }
            if (ArtDamageHelper.dealWeaponArtDamage(owner, t, baseDamage)) {
                emitProjectileHitFeedback(level, owner, t, "luangu_wave");
            }
            ArtDamageHelper.applyStun(t, 40, 20, 240);
            Vec3 push = velocityVec.lengthSqr() > 1.0E-6 ? velocityVec.normalize().scale(0.65) : new Vec3(0.0, 0.0, 0.65);
            t.setDeltaMovement(push.x, 0.35, push.z);
            t.hurtMarked = true;
        }
    }

    private void tickXuanshiWall(ServerLevel level, ServerPlayer owner) {
        AABB box = new AABB(getX() - getRadius(), getY() - 0.5, getZ() - getRadius(),
                getX() + getRadius(), getY() + 2.6, getZ() + getRadius());
        List<Projectile> projectiles = level.getEntitiesOfClass(Projectile.class, box,
                p -> p.getOwner() != owner && p.isAlive());
        for (Projectile p : projectiles) {
            wardHp -= 8;
            level.sendParticles(ParticleTypes.CRIT, p.getX(), p.getY(), p.getZ(), 4, 0.1, 0.1, 0.1, 0.02);
            p.discard();
            if (wardHp <= 0) {
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 0.8F, 0.9F);
                discard();
                return;
            }
        }
    }

    private void tickLihuoPhoenix(ServerLevel level, ServerPlayer owner) {
        steerVelocityTowardsTarget(level, owner);
        Vec3 prev = position();
        Vec3 next = followGroundSlope(level, prev.add(velocityVec), 1.2);
        setPos(next.x, next.y, next.z);
        if (this.tickCount % 5 == 0 && getProgress(0.0F) <= 0.70F) {
            double gy = ArtTargetResolver.resolveGroundY(level, getX(), getY() + 0.5, getZ(), 6, 2, getY());
            ArtEffectEntity trail = spawn(level, owner, "lihuo_trail", ArtTier.HUALONG_HIGH,
                    new Vec3(getX(), gy, getZ()), 2.4F, 1.0F, 24, 0xFFE6531E, baseDamage * 0.28F);
            trail.setYRotDeg(getYRotDeg());
        }
        for (LivingEntity t : findEnemiesAlongSegment(level, owner, prev, next, effectiveCombatRadius(), effectiveCombatHalfHeight())) {
            if (!hitEntities.add(t.getUUID())) {
                continue;
            }
            if (ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true)) {
                emitProjectileHitFeedback(level, owner, t, "lihuo_phoenix");
            }
            t.igniteForSeconds(4.0F);
        }
    }

    private Vec3 pickDomainStrikePoint(ServerLevel level, ServerPlayer owner, double domainR, int perTargetCap,
                                       int waveIndex, double jitterRange) {
        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class,
                new AABB(getX() - domainR, getY() - 12.0, getZ() - domainR,
                        getX() + domainR, getY() + 12.0, getZ() + domainR),
                e -> {
                    if (!ArtTargetResolver.isSoftLockable(ArtTargetResolver.classifyTarget(owner, e))) {
                        return false;
                    }
                    double dx = e.getX() - getX();
                    double dz = e.getZ() - getZ();
                    return dx * dx + dz * dz <= domainR * domainR
                            && perTargetHits.getOrDefault(e.getUUID(), 0) < perTargetCap;
                });

        if (!candidates.isEmpty()) {
            int minHits = Integer.MAX_VALUE;
            for (LivingEntity c : candidates) {
                minHits = Math.min(minHits, perTargetHits.getOrDefault(c.getUUID(), 0));
            }
            List<LivingEntity> leastHit = new ArrayList<>();
            for (LivingEntity c : candidates) {
                if (perTargetHits.getOrDefault(c.getUUID(), 0) == minHits) {
                    leastHit.add(c);
                }
            }
            LivingEntity chosen = leastHit.get(level.random.nextInt(leastHit.size()));
            double jx = (level.random.nextDouble() * 2.0 - 1.0) * jitterRange;
            double jz = (level.random.nextDouble() * 2.0 - 1.0) * jitterRange;
            return new Vec3(chosen.getX() + jx, chosen.getY(), chosen.getZ() + jz);
        }

        double angle = level.random.nextDouble() * Mth.TWO_PI;
        double dist = Math.sqrt(level.random.nextDouble()) * Math.max(1.0, domainR - 1.0);
        double sx = getX() + Math.cos(angle) * dist;
        double sz = getZ() + Math.sin(angle) * dist;
        double gy = ArtTargetResolver.resolveGroundY(level, sx, getY() + 2.5, sz,
                ArtTargetResolver.GROUND_SEARCH_DOWN_BLOCKS, ArtTargetResolver.GROUND_SEARCH_UP_BLOCKS, getY());
        return new Vec3(sx, gy, sz);
    }

    private void tickJiuxiaoCloud(ServerLevel level, ServerPlayer owner) {
        double domainR = effectiveCombatRadius();
        if (this.tickCount % 20 == 0) {
            double rSq = domainR * domainR;
            for (ServerPlayer sp : level.players()) {
                if (sp.distanceToSqr(position()) <= rSq && (sp == owner || sp.isAlliedTo(owner))) {
                    sp.heal(2.0F);
                }
            }
        }
        if (this.tickCount % 10 == 0 && actionTimer < 10 && getProgress(0.0F) <= 0.70F) {
            actionTimer++;
            Vec3 strikePos = pickDomainStrikePoint(level, owner, domainR, 5, actionTimer, 0.45);
            spawn(level, owner, "jiuxiao_bolt", ArtTier.XIANTAI_IMMORTAL, strikePos, 4.5F, 105.0F, 16, 0xFFC599FF, 0.0F);
            boolean hitAny = false;
            for (LivingEntity t : findEnemies(level, owner, strikePos, 4.2, 8.0)) {
                int hits = perTargetHits.getOrDefault(t.getUUID(), 0);
                if (hits < 5 && ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true)) {
                    perTargetHits.put(t.getUUID(), hits + 1);
                    hitAny = true;
                    ArtVfxProfiles.burst(level, this.artId, ArtTargetResolver.getTargetCenter(t), 1.6F, 10);
                }
            }
            if (hitAny) {
                emitHitConfirm(level, owner);
            }
            level.playSound(null, strikePos.x, strikePos.y, strikePos.z,
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.65F, 1.05F + level.random.nextFloat() * 0.2F);
        }
    }

    private void tickCanghaiWave(ServerLevel level, ServerPlayer owner) {
        steerVelocityTowardsTarget(level, owner);
        Vec3 prev = position();
        Vec3 next = followGroundSlope(level, prev.add(velocityVec), 0.1);
        setPos(next.x, next.y, next.z);
        for (LivingEntity t : findEnemiesAlongSegment(level, owner, prev, next, effectiveCombatRadius(), effectiveCombatHalfHeight())) {
            if (!hitEntities.add(t.getUUID())) {
                continue;
            }
            if (ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true)) {
                emitProjectileHitFeedback(level, owner, t, "canghai_wave");
            }
            ArtDamageHelper.applyArmorBreak(t, 120, 0.30);
            Vec3 push = velocityVec.lengthSqr() > 1.0E-6 ? velocityVec.normalize().scale(1.35) : new Vec3(0.0, 0.0, 1.35);
            t.setDeltaMovement(push.x, 0.45, push.z);
            t.hurtMarked = true;
        }
    }

    private void tickXingheDome(ServerLevel level, ServerPlayer owner) {
        double domainR = effectiveCombatRadius();
        if (this.tickCount % 4 == 0 && actionTimer < 24 && getProgress(0.0F) <= 0.70F) {
            actionTimer++;
            Vec3 hitPos = pickDomainStrikePoint(level, owner, domainR, 6, actionTimer, 0.40);
            ArtEffectEntity sword = spawn(level, owner, "xinghe_sword", ArtTier.XIANTAI_IMMORTAL,
                    hitPos, 4.2F, 42.0F, 20, 0xFF9EC5FF, 0.0F);
            sword.setYRotDeg(level.random.nextFloat() * 360.0F);
            boolean hitAny = false;
            for (LivingEntity t : findEnemies(level, owner, hitPos, 3.2, 8.0)) {
                int hits = perTargetHits.getOrDefault(t.getUUID(), 0);
                if (hits < 6) {
                    // 星河剑雨 4t/波短于原版 10t 无敌帧，仅在受限于 6 次上限内清无敌帧防止吞伤
                    if (t.invulnerableTime > 10) {
                        t.invulnerableTime = 0;
                    }
                    if (ArtDamageHelper.dealMagicDamage(owner, t, baseDamage, true)) {
                        perTargetHits.put(t.getUUID(), hits + 1);
                        hitAny = true;
                        if (hitBurstCountThisTick < 2) {
                            hitBurstCountThisTick++;
                            ArtVfxProfiles.burst(level, this.artId, ArtTargetResolver.getTargetCenter(t), 1.4F, 8);
                        }
                    }
                }
            }
            if (hitAny) {
                emitHitConfirm(level, owner);
            }
            if (actionTimer % 3 == 0) {
                level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 1.3F);
            }
        }
    }

    private void tickXushenChain(ServerLevel level, ServerPlayer owner) {
        setPos(owner.getX(), owner.getY() + 1.2, owner.getZ());
        if (targetEntityUuid == null) {
            discard();
            return;
        }
        Entity target = level.getEntity(targetEntityUuid);
        if (!(target instanceof LivingEntity saint) || !saint.isAlive() || !ArtExecutionHandler.canSubjugateSaint(saint)) {
            ArtExecutionHandler.notify(owner, "notice.penglai.xushen.interrupted");
            discard();
            return;
        }
        setTargetPos(new Vec3(saint.getX(), saint.getY() + saint.getBbHeight() * 0.5, saint.getZ()));
        if (saint.distanceToSqr(owner) > 28.0 * 28.0) {
            ArtExecutionHandler.notify(owner, "notice.penglai.xushen.too_far");
            discard();
            return;
        }
        if (this.tickCount >= 39) {
            ArtExecutionHandler.completeXushenBind(owner, saint);
            discard();
        }
    }

    private List<LivingEntity> findEnemiesAlongSegment(ServerLevel level, ServerPlayer owner,
                                                       Vec3 prev, Vec3 next, double combatR, double halfH) {
        AABB sweepBox = new AABB(prev, next).inflate(combatR + 1.0, halfH + 1.0, combatR + 1.0);
        List<LivingEntity> found = level.getEntitiesOfClass(LivingEntity.class, sweepBox, e -> {
            if (hitEntities.contains(e.getUUID()) || !ArtTargetResolver.isValidBaseTarget(owner, e)) {
                return false;
            }
            if (ArtTargetResolver.isCalmShenliu(e) && !e.getUUID().equals(targetEntityUuid)) {
                return false;
            }
            return ArtTargetResolver.isSegmentHit(prev, next, e, combatR, halfH);
        });
        if (found.size() > 1) {
            found.sort(Comparator.comparingDouble(e ->
                    ArtTargetResolver.closestParamOnSegment(prev, next, ArtTargetResolver.getTargetCenter(e))));
        }
        return found;
    }

    private void emitProjectileHitFeedback(ServerLevel level, ServerPlayer owner, LivingEntity victim, String kind) {
        if (hitBurstCountThisTick < 2) {
            hitBurstCountThisTick++;
            ArtVfxProfiles.burst(level, this.artId, ArtTargetResolver.getTargetCenter(victim), 1.4F, 10);
        }
        if (this.tickCount - hitSoundThrottleTick >= 2) {
            hitSoundThrottleTick = this.tickCount;
            switch (kind) {
                case "shenhuo_plume", "lihuo_phoenix" -> level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                        SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.65F, 1.35F);
                case "qingfeng_blade", "jiyi_wave" -> level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                        SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.75F, 1.45F);
                case "luangu_wave" -> level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                        SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.55F, 0.75F);
                case "canghai_wave" -> level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                        SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 0.80F, 0.90F);
                default -> {
                }
            }
        }
        emitHitConfirm(level, owner);
    }

    private void emitHitConfirm(ServerLevel level, ServerPlayer owner) {
        long now = level.getGameTime();
        if (now - hitConfirmThrottleTick >= 2) {
            hitConfirmThrottleTick = now;
            owner.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.22F, 1.85F);
        }
    }

    private List<LivingEntity> findEnemies(ServerLevel level, ServerPlayer owner, Vec3 center, double radius, double halfHeight) {
        AABB box = new AABB(center.x - radius, center.y - halfHeight, center.z - radius,
                center.x + radius, center.y + halfHeight, center.z + radius);
        double rSq = radius * radius;
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> {
            if (!ArtTargetResolver.isValidAoETarget(owner, e)) {
                return false;
            }
            double dx = e.getX() - center.x;
            double dz = e.getZ() - center.z;
            return dx * dx + dz * dz <= rSq;
        });
    }

    private void spawnAmbientParticles() {
        ClientTickHook hook = clientTickHook;
        if (hook != null) {
            hook.onClientTick(this);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "fx_main", 0, state -> PlayState.STOP));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }
}
