package cn.star.penglai.rift;

import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

public final class RiftTeleporter {
    private static final String COOLDOWN_UNTIL_KEY = "penglai_rift_tp_cooldown_until";
    private static final int COOLDOWN_TICKS = 80;
    private static final int RETURN_OFFSET_RADIUS = 1000;
    private static final int RETURN_RIFT_SEARCH_RADIUS = 16;

    private RiftTeleporter() {
    }

    public static boolean enterPenglai(ServerPlayer player, BlockPos entryPos) {
        MinecraftServer server = player.server;
        if (isOnCooldown(player, server)) {
            return false;
        }
        ServerLevel penglai = server.getLevel(PenglaiDimensions.PENGLAI_LEVEL);
        if (penglai == null) {
            player.displayClientMessage(Component.translatable("message.penglai.rift.missing_dimension"), true);
            return false;
        }

        if (!player.level().dimension().equals(PenglaiDimensions.PENGLAI_LEVEL)) {
            PenglaiRiftAttachments.setReturnAnchor(player, entryPos);
        }

        int tx = PenglaiRingGeometry.DEFAULT_SPAWN_X;
        int tz = PenglaiRingGeometry.DEFAULT_SPAWN_Z;
        penglai.getChunk(tx >> 4, tz >> 4);
        BlockPos landing = findSafeLanding(penglai, tx, tz, PenglaiRingGeometry.SEA_LEVEL + 1);
        ensureSafeFoothold(penglai, landing);
        ensureReturnRiftNearby(penglai, landing);

        markCooldown(player, server);
        movePlayer(player, penglai, landing.getX() + 0.5, landing.getY() + 0.1, landing.getZ() + 0.5);
        playEffects(penglai, landing, true);
        player.displayClientMessage(Component.translatable("message.penglai.rift.enter_penglai"), true);
        return true;
    }

    public static boolean returnToOverworld(ServerPlayer player) {
        MinecraftServer server = player.server;
        if (isOnCooldown(player, server)) {
            return false;
        }
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            player.displayClientMessage(Component.translatable("message.penglai.rift.missing_dimension"), true);
            return false;
        }

        BlockPos anchor = PenglaiRiftAttachments.getReturnAnchor(player).orElse(overworld.getSharedSpawnPos());
        BlockPos landing = findRandomReturnLanding(overworld, anchor, player.getRandom());
        ensureSafeFoothold(overworld, landing);
        int distance = (int) Math.round(Math.hypot(landing.getX() - anchor.getX(), landing.getZ() - anchor.getZ()));

        markCooldown(player, server);
        movePlayer(player, overworld, landing.getX() + 0.5, landing.getY() + 0.1, landing.getZ() + 0.5);
        playEffects(overworld, landing, false);
        player.displayClientMessage(Component.translatable("message.penglai.rift.return_overworld", distance), true);
        return true;
    }

    private static void ensureReturnRiftNearby(ServerLevel penglai, BlockPos landing) {
        var existingEntities = penglai.getEntitiesOfClass(
                SpaceRiftEntity.class,
                new net.minecraft.world.phys.AABB(landing).inflate(RETURN_RIFT_SEARCH_RADIUS),
                e -> e.isAlive() && e.getRiftType() == SpaceRiftEntity.RiftType.RETURN
        );
        if (!existingEntities.isEmpty()) {
            return;
        }

        RiftIndexSavedData index = RiftIndexSavedData.get(penglai);
        var existing = index.findNearest(landing, RETURN_RIFT_SEARCH_RADIUS);
        if (existing.isPresent()) {
            BlockPos pos = existing.get().pos();
            if (penglai.hasChunkAt(pos)) {
                index.removeRift(pos);
            } else {
                return;
            }
        }

        int[][] offsets = {{4, 0}, {-4, 0}, {0, 4}, {0, -4}, {3, 3}, {-3, -3}};
        for (int[] offset : offsets) {
            int rx = landing.getX() + offset[0];
            int rz = landing.getZ() + offset[1];
            penglai.getChunk(rx >> 4, rz >> 4);
            BlockPos candidate = findSafeLanding(penglai, rx, rz, PenglaiRingGeometry.SEA_LEVEL + 1);
            if (isPassableAndDry(penglai, candidate) && isPassableAndDry(penglai, candidate.above())) {
                SpaceRiftEntity.spawnAt(
                        penglai,
                        new Vec3(candidate.getX() + 0.5, candidate.getY() + 0.15, candidate.getZ() + 0.5),
                        SpaceRiftEntity.RiftType.RETURN,
                        2
                );
                return;
            }
        }
    }

    private static BlockPos findRandomReturnLanding(ServerLevel overworld, BlockPos anchor, RandomSource random) {
        BlockPos oceanFallback = null;
        for (int i = 0; i < 16; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = Math.sqrt(random.nextDouble()) * RETURN_OFFSET_RADIUS;
            double rawX = anchor.getX() + Math.cos(angle) * radius;
            double rawZ = anchor.getZ() + Math.sin(angle) * radius;
            BlockPos clamped = overworld.getWorldBorder().clampToBounds(rawX, 0.0, rawZ);
            int cx = clamped.getX();
            int cz = clamped.getZ();

            overworld.getChunk(cx >> 4, cz >> 4);
            int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
            BlockPos candidate = new BlockPos(cx, Math.max(y, overworld.getMinBuildHeight() + 2), cz);
            BlockPos below = candidate.below();
            BlockState belowState = overworld.getBlockState(below);

            if (belowState.isFaceSturdy(overworld, below, Direction.UP)
                    && overworld.getFluidState(below).isEmpty()
                    && isPassableAndDry(overworld, candidate)
                    && isPassableAndDry(overworld, candidate.above())) {
                return candidate;
            }
            if (oceanFallback == null) {
                oceanFallback = findSafeLanding(overworld, cx, cz, overworld.getSeaLevel() + 1);
            }
        }
        return oceanFallback != null
                ? oceanFallback
                : findSafeLanding(overworld, anchor.getX(), anchor.getZ(), overworld.getSeaLevel() + 1);
    }

    private static BlockPos findSafeLanding(ServerLevel level, int x, int z, int minY) {
        int safeMinY = Math.max(minY, level.getMinBuildHeight() + 2);
        int maxY = level.getMaxBuildHeight() - 3;
        int y = Math.min(maxY, Math.max(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), safeMinY));
        BlockPos pos = new BlockPos(x, y, z);
        for (int dy = 0; dy <= 12 && pos.getY() + dy <= maxY; dy++) {
            BlockPos check = pos.above(dy);
            if (isPassableAndDry(level, check) && isPassableAndDry(level, check.above())) {
                return check;
            }
        }
        return pos;
    }

    private static boolean isPassableAndDry(ServerLevel level, BlockPos pos) {
        if (!level.getFluidState(pos).isEmpty()) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        return !state.is(Blocks.FIRE)
                && !state.is(Blocks.SOUL_FIRE)
                && !state.is(Blocks.CAMPFIRE)
                && !state.is(Blocks.MAGMA_BLOCK)
                && state.getCollisionShape(level, pos).isEmpty();
    }

    private static void ensureSafeFoothold(ServerLevel level, BlockPos landing) {
        BlockPos below = landing.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.isFaceSturdy(level, below, Direction.UP)
                || !level.getFluidState(below).isEmpty()
                || belowState.is(Blocks.MAGMA_BLOCK)) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = below.offset(dx, 0, dz);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir() || s.canBeReplaced() || !level.getFluidState(p).isEmpty() || s.is(Blocks.MAGMA_BLOCK)) {
                        level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }
        for (int dy = 0; dy <= 1; dy++) {
            BlockPos headOrFeet = landing.above(dy);
            if (!isPassableAndDry(level, headOrFeet) && level.getBlockEntity(headOrFeet) == null) {
                BlockState s = level.getBlockState(headOrFeet);
                if (!s.is(Blocks.BEDROCK) && s.getDestroySpeed(level, headOrFeet) >= 0.0F) {
                    level.setBlock(headOrFeet, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
    }

    private static boolean isOnCooldown(ServerPlayer player, MinecraftServer server) {
        return server.getTickCount() < player.getPersistentData().getInt(COOLDOWN_UNTIL_KEY);
    }

    private static void markCooldown(ServerPlayer player, MinecraftServer server) {
        // 使用全服单调 tick 计数，避免跨维度切换时不同维度时间偏差导致冷却失效
        player.getPersistentData().putInt(COOLDOWN_UNTIL_KEY, server.getTickCount() + COOLDOWN_TICKS);
    }

    private static void movePlayer(ServerPlayer player, ServerLevel target, double x, double y, double z) {
        DimensionTransition transition = new DimensionTransition(
                target,
                new Vec3(x, y, z),
                Vec3.ZERO,
                player.getYRot(),
                player.getXRot(),
                DimensionTransition.DO_NOTHING
        );
        player.changeDimension(transition);
    }

    private static void playEffects(ServerLevel level, BlockPos pos, boolean enteringPenglai) {
        level.sendParticles(
                enteringPenglai ? ParticleTypes.END_ROD : ParticleTypes.PORTAL,
                pos.getX() + 0.5,
                pos.getY() + 1.0,
                pos.getZ() + 0.5,
                32,
                0.6,
                0.9,
                0.6,
                0.08
        );
        level.playSound(
                null,
                pos,
                SoundEvents.PORTAL_TRAVEL,
                SoundSource.PLAYERS,
                0.65F,
                enteringPenglai ? 1.2F : 0.9F
        );
    }
}
