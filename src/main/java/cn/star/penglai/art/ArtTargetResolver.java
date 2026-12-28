package cn.star.penglai.art;

import cn.star.penglai.combat.refining.RefiningCoreOrbEntity;
import cn.star.penglai.entity.saint.ShenliuBossEntity;
import cn.star.penglai.entity.saint.WillowHeartEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

public final class ArtTargetResolver {
    public static final double DEFAULT_RAY_INFLATE = 1.15;
    public static final double MIN_SMALL_MOB_HALF_WIDTH = 0.75;
    public static final double DEFAULT_CONE_HALF_ANGLE_DEG = 16.0;
    public static final double PRECISION_CONE_HALF_ANGLE_DEG = 14.0;
    public static final double MELEE_CONE_HALF_ANGLE_DEG = 22.0;
    public static final double CLOSE_RANGE_EXEMPT_DIST = 4.5;
    public static final double POINT_BLANK_DIST = 3.5;
    public static final double DEFAULT_GROUND_SNAP_RADIUS = 5.0;
    public static final double SKY_AIM_MAX_PROBE_DIST = 12.0;
    public static final int GROUND_SEARCH_DOWN_BLOCKS = 16;
    public static final int GROUND_SEARCH_UP_BLOCKS = 6;
    public static final double HUD_LOCK_PREVIEW_RANGE = 24.0;

    public enum TargetCategory {
        INVALID,
        MECHANIC_CORE,
        BOSS_HOSTILE,
        HOSTILE,
        PASSIVE_OR_CALM
    }

    public record ResolvedTarget(LivingEntity entity, boolean directRayHit, double distance, double angleDeg) {
    }

    public record AimSolution(
            Vec3 direction,
            @Nullable LivingEntity target,
            Vec3 aimPoint,
            float yawDeg,
            float pitchDeg
    ) {
    }

    private ArtTargetResolver() {
    }

    public static boolean isCalmShenliu(LivingEntity entity) {
        return entity instanceof ShenliuBossEntity sl && !sl.isEnraged() && !sl.isAggressive();
    }

    public static boolean isValidAoETarget(LivingEntity caster, LivingEntity candidate) {
        return isValidBaseTarget(caster, candidate) && !isCalmShenliu(candidate);
    }

    public static TargetCategory classifyTarget(LivingEntity caster, LivingEntity candidate) {
        if (!isValidBaseTarget(caster, candidate)) {
            return TargetCategory.INVALID;
        }
        if (candidate instanceof RefiningCoreOrbEntity || candidate instanceof WillowHeartEntity) {
            return TargetCategory.MECHANIC_CORE;
        }
        if (isCalmShenliu(candidate)) {
            return TargetCategory.PASSIVE_OR_CALM;
        }
        if (ArtDamageHelper.isBossLike(candidate)) {
            return TargetCategory.BOSS_HOSTILE;
        }
        if (candidate instanceof Enemy) {
            return TargetCategory.HOSTILE;
        }
        if (candidate instanceof Mob mob) {
            LivingEntity mobTarget = mob.getTarget();
            if (mobTarget != null && (mobTarget == caster || ArtDamageHelper.isFriendlyTarget(caster, mobTarget))) {
                return TargetCategory.HOSTILE;
            }
            if (mob.isAggressive()) {
                return TargetCategory.HOSTILE;
            }
            return TargetCategory.PASSIVE_OR_CALM;
        }
        if (candidate instanceof Player) {
            return TargetCategory.HOSTILE;
        }
        return TargetCategory.PASSIVE_OR_CALM;
    }

    public static boolean isSoftLockable(TargetCategory category) {
        return category == TargetCategory.MECHANIC_CORE
                || category == TargetCategory.BOSS_HOSTILE
                || category == TargetCategory.HOSTILE;
    }

    public static boolean isValidBaseTarget(LivingEntity caster, LivingEntity candidate) {
        if (candidate == null || candidate == caster || !candidate.isAlive() || candidate.isDeadOrDying() || candidate.isRemoved()) {
            return false;
        }
        if (candidate.isSpectator()) {
            return false;
        }
        if (candidate instanceof ArmorStand as && as.isMarker()) {
            return false;
        }
        if (ArtDamageHelper.isFriendlyTarget(caster, candidate)) {
            return false;
        }
        if (caster instanceof Player p && candidate.isInvisibleTo(p) && !candidate.hasEffect(MobEffects.GLOWING)) {
            return false;
        }
        return true;
    }

    public static Vec3 getTargetCenter(LivingEntity entity) {
        return new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() * 0.55, entity.getZ());
    }

    public static Vec3 flattenLook(Vec3 look) {
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        return flat.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : flat.normalize();
    }

    public static Vec3 flattenDir(Vec3 delta) {
        Vec3 flat = new Vec3(delta.x, 0.0, delta.z);
        return flat.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : flat.normalize();
    }

    @Nullable
    public static LivingEntity resolveTargetEntity(LivingEntity caster, double range, double coneHalfAngleDeg) {
        ResolvedTarget resolved = resolveTargetDetailed(caster, range, coneHalfAngleDeg, null);
        return resolved != null ? resolved.entity() : null;
    }

    @Nullable
    public static LivingEntity resolveTargetEntity(LivingEntity caster, double range, double coneHalfAngleDeg,
                                                     @Nullable Predicate<LivingEntity> extraFilter) {
        ResolvedTarget resolved = resolveTargetDetailed(caster, range, coneHalfAngleDeg, extraFilter);
        return resolved != null ? resolved.entity() : null;
    }

    @Nullable
    public static ResolvedTarget resolveTargetDetailed(LivingEntity caster, double range, double coneHalfAngleDeg,
                                                       @Nullable Predicate<LivingEntity> extraFilter) {
        return resolveTargetDetailed(caster, range, coneHalfAngleDeg, extraFilter, coneHalfAngleDeg > 10.0);
    }

    @Nullable
    public static ResolvedTarget resolveTargetDetailed(LivingEntity caster, double range, double coneHalfAngleDeg,
                                                       @Nullable Predicate<LivingEntity> extraFilter,
                                                       boolean allowRangeFallback) {
        if (caster == null || range <= 0.0) {
            return null;
        }
        Level level = caster.level();
        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle().normalize();
        Vec3 rayEnd = eye.add(look.scale(range));

        BlockHitResult blockHit = level.clip(new ClipContext(eye, rayEnd,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        double maxRayDist = blockHit.getType() == HitResult.Type.BLOCK
                ? Math.min(range, blockHit.getLocation().distanceTo(eye) + 0.35)
                : range;
        Vec3 clippedEnd = eye.add(look.scale(maxRayDist));

        // Stage 1: 宽容直射线（允许主动锁定和平态神柳与动物）
        AABB raySearch = caster.getBoundingBox().expandTowards(look.scale(maxRayDist)).inflate(2.2);
        List<LivingEntity> rayCandidates = level.getEntitiesOfClass(LivingEntity.class, raySearch,
                e -> isValidBaseTarget(caster, e) && (extraFilter == null || extraFilter.test(e)));

        LivingEntity bestRay = null;
        double bestRayDist = Double.MAX_VALUE;
        boolean bestRayIsCore = false;
        double bestRayAngle = 0.0;

        for (LivingEntity e : rayCandidates) {
            double extraW = Math.max(DEFAULT_RAY_INFLATE, MIN_SMALL_MOB_HALF_WIDTH - e.getBbWidth() * 0.5);
            AABB box = e.getBoundingBox().inflate(extraW, Math.max(DEFAULT_RAY_INFLATE * 0.85, 0.9), extraW);
            double hitDist;
            if (box.contains(eye)) {
                hitDist = 0.0;
            } else {
                Optional<Vec3> hit = box.clip(eye, clippedEnd);
                if (hit.isEmpty()) {
                    continue;
                }
                hitDist = hit.get().distanceTo(eye);
            }
            boolean isCore = e instanceof RefiningCoreOrbEntity || e instanceof WillowHeartEntity;
            boolean replace;
            if (bestRay == null) {
                replace = true;
            } else if (isCore && !bestRayIsCore && hitDist - bestRayDist < 1.5) {
                replace = true;
            } else if (!isCore && bestRayIsCore && bestRayDist - hitDist < 1.5) {
                replace = false;
            } else {
                replace = hitDist < bestRayDist;
            }
            if (replace) {
                bestRay = e;
                bestRayDist = hitDist;
                bestRayIsCore = isCore;
                Vec3 to = getTargetCenter(e).subtract(eye);
                double len = to.length();
                bestRayAngle = len < 1.0E-4 ? 0.0 : Math.toDegrees(Math.acos(Mth.clamp(look.dot(to.scale(1.0 / len)), -1.0, 1.0)));
            }
        }
        if (bestRay != null) {
            return new ResolvedTarget(bestRay, true, bestRayDist, bestRayAngle);
        }

        // Stage 2: 视野锥形软锁敌（默认屏蔽被动动物与和平态神柳，除非显式传入特化 extraFilter）
        if (coneHalfAngleDeg <= 0.0) {
            return null;
        }
        boolean bypassCalmFilter = extraFilter != null;
        double rad = Math.toRadians(Math.max(coneHalfAngleDeg, 28.0));
        double inflateR = Math.min(12.0, range * Math.sin(rad) + 2.5);
        AABB coneSearch = caster.getBoundingBox().expandTowards(look.scale(range)).inflate(inflateR);
        List<LivingEntity> coneCandidates = level.getEntitiesOfClass(LivingEntity.class, coneSearch,
                e -> isValidBaseTarget(caster, e) && (extraFilter == null || extraFilter.test(e)));

        LivingEntity bestCone = null;
        double bestScore = Double.MAX_VALUE;
        double bestConeDist = 0.0;
        double bestConeAngle = 0.0;

        for (LivingEntity e : coneCandidates) {
            TargetCategory category = classifyTarget(caster, e);
            if (!bypassCalmFilter && !isSoftLockable(category)) {
                continue;
            }
            Vec3 center = getTargetCenter(e);
            Vec3 to = center.subtract(eye);
            double dist = to.length();
            if (dist < 1.0E-4 || dist > range) {
                continue;
            }
            double dot = Mth.clamp(look.dot(to.scale(1.0 / dist)), -1.0, 1.0);
            double angleDeg = Math.toDegrees(Math.acos(dot));
            double effHalfAngle = dist <= POINT_BLANK_DIST ? Math.max(coneHalfAngleDeg, 28.0) : coneHalfAngleDeg;
            if (angleDeg > effHalfAngle) {
                continue;
            }
            if (dist > CLOSE_RANGE_EXEMPT_DIST && !hasLineOfSight(level, caster, eye, e)) {
                continue;
            }
            double angleNorm = angleDeg / effHalfAngle;
            double distNorm = dist / range;
            double rawScore = angleNorm * 0.68 + distNorm * 0.32;
            double catWeight = switch (category) {
                case MECHANIC_CORE -> 0.78;
                case BOSS_HOSTILE -> 0.88;
                default -> 1.00;
            };
            if (dist <= 5.0) {
                catWeight *= 0.90;
            }
            double finalScore = rawScore * catWeight;
            if (finalScore < bestScore) {
                bestScore = finalScore;
                bestCone = e;
                bestConeDist = dist;
                bestConeAngle = angleDeg;
            }
        }
        if (bestCone != null) {
            return new ResolvedTarget(bestCone, false, bestConeDist, bestConeAngle);
        }

        // Stage 3: 宽域切锁兜底（首个目标死亡后无缝接管射程内前方扇面或近身敌对）
        if (!allowRangeFallback) {
            return null;
        }
        double vertHalf = Math.min(range, 10.0);
        AABB fallbackSearch = new AABB(
                caster.getX() - range, caster.getY() - vertHalf, caster.getZ() - range,
                caster.getX() + range, caster.getY() + vertHalf, caster.getZ() + range);
        List<LivingEntity> fallbackCandidates = level.getEntitiesOfClass(LivingEntity.class, fallbackSearch,
                e -> isValidBaseTarget(caster, e) && (extraFilter == null ? isSoftLockable(classifyTarget(caster, e)) : extraFilter.test(e)));

        LivingEntity bestFallback = null;
        double bestFallbackScore = Double.MAX_VALUE;
        double bestFallbackDist = 0.0;
        double bestFallbackAngle = 0.0;
        double closeRadius = Math.min(range, 8.5);

        for (LivingEntity e : fallbackCandidates) {
            Vec3 center = getTargetCenter(e);
            Vec3 to = center.subtract(eye);
            double dist = to.length();
            if (dist < 1.0E-4 || dist > range) {
                continue;
            }
            double dot = Mth.clamp(look.dot(to.scale(1.0 / dist)), -1.0, 1.0);
            double angleDeg = Math.toDegrees(Math.acos(dot));
            boolean frontSector = angleDeg <= 75.0 && (dist <= CLOSE_RANGE_EXEMPT_DIST || hasLineOfSight(level, caster, eye, e));
            boolean closeRing = dist <= closeRadius && (dist <= 5.5 || hasLineOfSight(level, caster, eye, e));
            if (!frontSector && !closeRing) {
                continue;
            }
            TargetCategory category = classifyTarget(caster, e);
            double rawScore = (angleDeg / 180.0) * 0.45 + (dist / range) * 0.55;
            double catWeight = switch (category) {
                case MECHANIC_CORE -> 0.78;
                case BOSS_HOSTILE -> 0.88;
                default -> 1.00;
            };
            if (dist <= 5.0) {
                catWeight *= 0.88;
            }
            double finalScore = rawScore * catWeight;
            if (finalScore < bestFallbackScore) {
                bestFallbackScore = finalScore;
                bestFallback = e;
                bestFallbackDist = dist;
                bestFallbackAngle = angleDeg;
            }
        }
        return bestFallback != null ? new ResolvedTarget(bestFallback, false, bestFallbackDist, bestFallbackAngle) : null;
    }

    public static boolean hasLineOfSight(Level level, LivingEntity caster, Vec3 eye, LivingEntity target) {
        Vec3 center = getTargetCenter(target);
        if (isClearRay(level, caster, eye, center)) {
            return true;
        }
        return isClearRay(level, caster, eye, target.getEyePosition());
    }

    private static boolean isClearRay(Level level, LivingEntity caster, Vec3 from, Vec3 to) {
        BlockHitResult hit = level.clip(new ClipContext(from, to,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        if (hit.getType() == HitResult.Type.MISS) {
            return true;
        }
        return hit.getLocation().distanceToSqr(to) <= 0.36;
    }

    public static Vec3 resolveGroundTargetPoint(LivingEntity caster, double range, double snapRadius) {
        return resolveGroundTargetPoint(caster, range, snapRadius, DEFAULT_CONE_HALF_ANGLE_DEG);
    }

    public static Vec3 resolveGroundTargetPoint(LivingEntity caster, double range, double snapRadius,
                                                double coneHalfAngleDeg) {
        Level level = caster.level();
        LivingEntity locked = resolveTargetEntity(caster, range, coneHalfAngleDeg);
        if (locked != null) {
            return anchorEntityPoint(level, locked);
        }

        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle().normalize();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));

        Vec3 basePos;
        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 hitLoc = hit.getLocation();
            if (hit.getDirection() == Direction.UP) {
                basePos = new Vec3(hitLoc.x, hit.getBlockPos().getY() + 1.0, hitLoc.z);
            } else {
                Vec3 backed = hitLoc.subtract(look.scale(0.45));
                double gy = resolveGroundY(level, backed.x, backed.y + 0.5, backed.z,
                        GROUND_SEARCH_DOWN_BLOCKS, 2, caster.getY());
                basePos = new Vec3(backed.x, gy, backed.z);
            }
        } else {
            double probeDist = Math.min(range * 0.55, SKY_AIM_MAX_PROBE_DIST);
            Vec3 flatLook = flattenLook(look);
            double px = caster.getX() + flatLook.x * probeDist;
            double pz = caster.getZ() + flatLook.z * probeDist;
            double gy = resolveGroundY(level, px, caster.getY() + 2.5, pz,
                    GROUND_SEARCH_DOWN_BLOCKS, GROUND_SEARCH_UP_BLOCKS, caster.getY());
            basePos = new Vec3(px, gy, pz);
        }

        if (snapRadius > 0.0) {
            AABB snapBox = new AABB(basePos.x - snapRadius, basePos.y - 4.0, basePos.z - snapRadius,
                    basePos.x + snapRadius, basePos.y + 4.5, basePos.z + snapRadius);
            List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, snapBox,
                    e -> isSoftLockable(classifyTarget(caster, e)));
            LivingEntity best = null;
            double bestMetric = Double.MAX_VALUE;
            double rSq = snapRadius * snapRadius;
            for (LivingEntity e : candidates) {
                double dx = e.getX() - basePos.x;
                double dz = e.getZ() - basePos.z;
                double dSq = dx * dx + dz * dz;
                if (dSq > rSq) {
                    continue;
                }
                double dist = Math.sqrt(dSq);
                double metric = (e instanceof RefiningCoreOrbEntity || e instanceof WillowHeartEntity)
                        ? Math.max(0.0, dist - 1.5)
                        : dist;
                if (metric < bestMetric) {
                    bestMetric = metric;
                    best = e;
                }
            }
            if (best != null) {
                return anchorEntityPoint(level, best);
            }
        }
        return basePos;
    }

    private static Vec3 anchorEntityPoint(Level level, LivingEntity entity) {
        if (entity.onGround()) {
            double gy = resolveGroundY(level, entity.getX(), entity.getY() + 0.5, entity.getZ(), 4, 1, entity.getY());
            return new Vec3(entity.getX(), gy, entity.getZ());
        }
        BlockPos start = BlockPos.containing(entity.getX(), entity.getY() - 0.1, entity.getZ());
        for (int dy = 0; dy <= 3; dy++) {
            BlockPos check = start.below(dy);
            BlockState state = level.getBlockState(check);
            VoxelShape shape = state.getCollisionShape(level, check);
            if (!shape.isEmpty()) {
                return new Vec3(entity.getX(), check.getY() + shape.max(Direction.Axis.Y), entity.getZ());
            }
        }
        return entity.position();
    }

    public static double resolveGroundY(Level level, double x, double startY, double z,
                                        int maxDownBlocks, int maxUpBlocks) {
        return resolveGroundY(level, x, startY, z, maxDownBlocks, maxUpBlocks, startY);
    }

    public static double resolveGroundY(Level level, double x, double startY, double z,
                                        int maxDownBlocks, int maxUpBlocks, double fallbackY) {
        BlockPos startPos = BlockPos.containing(x, startY, z);
        if (!level.isLoaded(startPos)) {
            return fallbackY;
        }
        BlockState startState = level.getBlockState(startPos);
        VoxelShape startShape = startState.getCollisionShape(level, startPos);

        if (!startShape.isEmpty()) {
            for (int dy = 0; dy <= maxUpBlocks; dy++) {
                BlockPos cur = startPos.above(dy);
                BlockPos above = cur.above();
                VoxelShape curShape = level.getBlockState(cur).getCollisionShape(level, cur);
                VoxelShape aboveShape = level.getBlockState(above).getCollisionShape(level, above);
                if (!curShape.isEmpty() && aboveShape.isEmpty()) {
                    return cur.getY() + curShape.max(Direction.Axis.Y);
                }
            }
            return fallbackY;
        }

        for (int dy = 1; dy <= maxDownBlocks; dy++) {
            BlockPos cur = startPos.below(dy);
            VoxelShape shape = level.getBlockState(cur).getCollisionShape(level, cur);
            if (!shape.isEmpty()) {
                return cur.getY() + shape.max(Direction.Axis.Y);
            }
        }
        return fallbackY;
    }

    public static Vec3 findSafeLandingPos(Level level, Vec3 desired, LivingEntity caster) {
        BlockPos bp = BlockPos.containing(desired);
        for (int dy = 0; dy <= 3; dy++) {
            BlockPos check = bp.above(dy);
            if (isPassable(level, check) && isPassable(level, check.above())) {
                return new Vec3(desired.x, check.getY(), desired.z);
            }
        }
        for (int dy = 1; dy <= 2; dy++) {
            BlockPos check = bp.below(dy);
            if (isPassable(level, check) && isPassable(level, check.above())) {
                return new Vec3(desired.x, check.getY(), desired.z);
            }
        }
        return caster != null ? caster.position() : desired;
    }

    private static boolean isPassable(Level level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    public static Vec3 findSafeStep(LivingEntity caster, Vec3 origin, Vec3 dir, double maxDist) {
        Level level = caster.level();
        Vec3 norm = dir.lengthSqr() < 1.0E-4 ? flattenLook(caster.getLookAngle()) : dir.normalize();
        Vec3 eye = caster.getEyePosition();
        Vec3 end = eye.add(norm.scale(maxDist));
        BlockHitResult hit = level.clip(new ClipContext(eye, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 candidate = hit.getType() == HitResult.Type.BLOCK
                ? hit.getLocation().subtract(norm.scale(0.8))
                : origin.add(norm.scale(maxDist));
        return findSafeLandingPos(level, candidate, caster);
    }

    public static AimSolution resolveAimDirection(LivingEntity caster, Vec3 origin, double range,
                                                  double coneHalfAngleDeg, boolean horizontalOnly) {
        return resolveAimDirection(caster, origin, range, coneHalfAngleDeg, horizontalOnly, coneHalfAngleDeg > 10.0);
    }

    public static AimSolution resolveAimDirection(LivingEntity caster, Vec3 origin, double range,
                                                  double coneHalfAngleDeg, boolean horizontalOnly,
                                                  boolean allowRangeFallback) {
        ResolvedTarget resolved = resolveTargetDetailed(caster, range, coneHalfAngleDeg, null, allowRangeFallback);
        LivingEntity target = resolved != null ? resolved.entity() : null;
        if (target != null) {
            Vec3 aimPoint = getTargetCenter(target);
            Vec3 delta = aimPoint.subtract(origin);
            Vec3 dir;
            float pitchDeg;
            if (horizontalOnly) {
                dir = flattenDir(delta);
                pitchDeg = 0.0F;
            } else {
                dir = delta.lengthSqr() > 1.0E-4 ? delta.normalize() : caster.getLookAngle().normalize();
                pitchDeg = (float) (Mth.atan2(-dir.y, Math.hypot(dir.x, dir.z)) * Mth.RAD_TO_DEG);
            }
            float yawDeg = (float) (Mth.atan2(-dir.x, dir.z) * Mth.RAD_TO_DEG);
            return new AimSolution(dir, target, aimPoint, yawDeg, pitchDeg);
        }
        Vec3 look = caster.getLookAngle();
        Vec3 dir = horizontalOnly ? flattenLook(look) : look.normalize();
        Vec3 aimPoint = origin.add(dir.scale(Math.min(range, 12.0)));
        return new AimSolution(dir, null, aimPoint, caster.getYRot(), horizontalOnly ? 0.0F : caster.getXRot());
    }

    @Nullable
    public static LivingEntity reacquireTarget(
            LivingEntity owner,
            @Nullable UUID currentTargetId,
            Vec3 anchorPos,
            double localRadius,
            double casterMaxRange,
            double coneHalfAngleDeg
    ) {
        double maxCasterDistSq = (casterMaxRange + 6.0) * (casterMaxRange + 6.0);
        if (currentTargetId != null && owner.level() instanceof ServerLevel sl) {
            if (sl.getEntity(currentTargetId) instanceof LivingEntity le
                    && isValidBaseTarget(owner, le)
                    && le.level() == owner.level()
                    && le.distanceToSqr(owner) <= maxCasterDistSq) {
                return le;
            }
        }
        if (localRadius > 0.0) {
            Level level = owner.level();
            AABB box = new AABB(anchorPos.x - localRadius, anchorPos.y - 6.5, anchorPos.z - localRadius,
                    anchorPos.x + localRadius, anchorPos.y + 6.5, anchorPos.z + localRadius);
            double localSq = localRadius * localRadius;
            LivingEntity best = null;
            double bestMetric = Double.MAX_VALUE;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                    ent -> isSoftLockable(classifyTarget(owner, ent))
                            && ent.distanceToSqr(owner) <= maxCasterDistSq)) {
                double dx = e.getX() - anchorPos.x;
                double dz = e.getZ() - anchorPos.z;
                double dSq = dx * dx + dz * dz;
                if (dSq > localSq) {
                    continue;
                }
                double metric = dSq * (e instanceof RefiningCoreOrbEntity || e instanceof WillowHeartEntity ? 0.6 : 1.0);
                if (metric < bestMetric) {
                    bestMetric = metric;
                    best = e;
                }
            }
            if (best != null) {
                return best;
            }
        }
        LivingEntity locked = resolveTargetEntity(owner, casterMaxRange, coneHalfAngleDeg);
        if (locked != null && isSoftLockable(classifyTarget(owner, locked))) {
            return locked;
        }
        return findClosestHostile(owner, owner.position(), Math.min(casterMaxRange, 14.0), 6.0);
    }

    public static Vec3 resolveHorizontalAim(LivingEntity caster, double range, double coneHalfAngleDeg) {
        return resolveAimDirection(caster, caster.position(), range, coneHalfAngleDeg, true).direction();
    }

    @Nullable
    public static LivingEntity findClosestHostile(LivingEntity caster, Vec3 center, double radius, double halfHeight) {
        Level level = caster.level();
        AABB box = new AABB(center.x - radius, center.y - halfHeight, center.z - radius,
                center.x + radius, center.y + halfHeight, center.z + radius);
        double rSq = radius * radius;
        LivingEntity best = null;
        double bestMetric = Double.MAX_VALUE;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                ent -> isSoftLockable(classifyTarget(caster, ent)))) {
            double dx = e.getX() - center.x;
            double dz = e.getZ() - center.z;
            double dSq = dx * dx + dz * dz;
            if (dSq > rSq) {
                continue;
            }
            double metric = dSq * (e instanceof RefiningCoreOrbEntity || e instanceof WillowHeartEntity ? 0.6 : 1.0);
            if (metric < bestMetric) {
                bestMetric = metric;
                best = e;
            }
        }
        return best;
    }

    @Nullable
    public static LivingEntity findAutoDefenseTarget(LivingEntity caster, double range, double coneHalfAngleDeg) {
        LivingEntity locked = resolveTargetEntity(caster, range, coneHalfAngleDeg);
        if (locked != null && isSoftLockable(classifyTarget(caster, locked))) {
            return locked;
        }
        return findClosestHostile(caster, caster.position(), range, 4.5);
    }

    public static double closestParamOnSegment(Vec3 prev, Vec3 next, Vec3 point) {
        Vec3 seg = next.subtract(prev);
        double segLenSq = seg.lengthSqr();
        if (segLenSq < 1.0E-6) {
            return 0.0;
        }
        return Mth.clamp(point.subtract(prev).dot(seg) / segLenSq, 0.0, 1.0);
    }

    public static boolean isSegmentHit(Vec3 prev, Vec3 next, LivingEntity e, double combatRadius, double halfHeight) {
        double vertInflate = Math.min(halfHeight * 0.5, 1.25);
        if (e.getBoundingBox().inflate(combatRadius * 0.85, vertInflate, combatRadius * 0.85).clip(prev, next).isPresent()) {
            return true;
        }
        Vec3 center = getTargetCenter(e);
        double t = closestParamOnSegment(prev, next, center);
        Vec3 closest = prev.add(next.subtract(prev).scale(t));
        double dx = closest.x - e.getX();
        double dz = closest.z - e.getZ();
        double hitR = combatRadius + e.getBbWidth() * 0.5;
        if (dx * dx + dz * dz > hitR * hitR) {
            return false;
        }
        return closest.y >= e.getY() - halfHeight * 0.5 && closest.y <= e.getY() + e.getBbHeight() + halfHeight * 0.5;
    }
}
