package cn.star.penglai.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class TerrainFeedbackEmitter {
    private static final ThreadLocal<BlockPos.MutableBlockPos> SCRATCH_POS =
            ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    private TerrainFeedbackEmitter() {
    }

    public static BlockState sampleGroundBlock(ClientLevel level, double x, double y, double z, double[] outSurfaceY) {
        if (level == null) {
            return Blocks.AIR.defaultBlockState();
        }
        BlockPos.MutableBlockPos pos = SCRATCH_POS.get();
        int bx = Mth.floor(x);
        int startY = Mth.floor(y);
        int bz = Mth.floor(z);

        for (int dy = 0; dy <= 3; dy++) {
            pos.set(bx, startY - dy, bz);
            BlockState state = level.getBlockState(pos);
            if (!state.getFluidState().isEmpty()) {
                if (outSurfaceY != null && outSurfaceY.length > 0) {
                    outSurfaceY[0] = pos.getY() + state.getFluidState().getHeight(level, pos);
                }
                return state;
            }
            if (!state.isAir() && !state.canBeReplaced()) {
                VoxelShape shape = state.getCollisionShape(level, pos);
                if (!shape.isEmpty()) {
                    if (outSurfaceY != null && outSurfaceY.length > 0) {
                        outSurfaceY[0] = pos.getY() + shape.max(Direction.Axis.Y);
                    }
                    return state;
                }
            }
        }
        return Blocks.AIR.defaultBlockState();
    }

    public static void emitGroundImpact(ClientLevel level,
                                        String archetypeOrKind,
                                        double x, double y, double z,
                                        float radius,
                                        int tierOrdinal) {
        if (level == null) {
            return;
        }
        int tier = Mth.clamp(tierOrdinal, 0, 3);
        int baseCount = switch (tier) {
            case 0 -> 5;
            case 1 -> 10;
            case 2 -> 16;
            default -> 24;
        };
        int budget = PenglaiParticleBudget.allocateCount(x, y, z, baseCount, level.getGameTime());
        if (budget <= 0) {
            return;
        }
        RandomSource rand = level.random;
        String key = PenglaiClientVfxEmitter.normalizeArchetype(archetypeOrKind);
        double[] sy = new double[]{y};
        float spreadR = Math.min(Math.max(1.0F, radius * 0.45F), 14.0F);
        int spots = tier >= 2 ? 3 : 1;
        int perSpot = Math.max(1, budget / spots);

        for (int s = 0; s < spots; s++) {
            double sx = s == 0 ? x : x + (rand.nextDouble() - 0.5) * 2.0 * spreadR;
            double sz = s == 0 ? z : z + (rand.nextDouble() - 0.5) * 2.0 * spreadR;
            BlockState ground = sampleGroundBlock(level, sx, y + 0.5, sz, sy);
            double gy = sy[0] + 0.08;

            if (!ground.getFluidState().isEmpty()) {
                emitBurst(level, rand, ParticleTypes.SPLASH, sx, gy, sz, perSpot, spreadR * 0.25, 0.08, 0.22);
                emitBurst(level, rand, ParticleTypes.BUBBLE_POP, sx, gy + 0.05, sz, Math.max(1, perSpot / 3), spreadR * 0.2, 0.04, 0.10);
            } else if (isColdBlock(ground)) {
                emitBurst(level, rand, ParticleTypes.SNOWFLAKE, sx, gy, sz, perSpot, spreadR * 0.25, 0.05, 0.16);
            } else if (!ground.isAir()) {
                BlockParticleOption blockOpt = new BlockParticleOption(ParticleTypes.BLOCK, ground);
                emitBurst(level, rand, blockOpt, sx, gy, sz, perSpot, spreadR * 0.3, 0.08, 0.24);
            }
        }

        // 30% 克制融合 MC 原版环境粒子，打破自定义粒子与原生体素的次元壁
        int vanillaAccentCount = Math.max(1, Math.round(budget * 0.35F));
        ParticleOptions accent = resolveVanillaAccent(key, rand);
        if (accent != null) {
            emitBurst(level, rand, accent, x, y + 0.35, z, vanillaAccentCount, spreadR * 0.5, 0.04, 0.16);
        }
    }

    public static void emitAmbientVanillaAccent(ClientLevel level,
                                                String archetypeKey,
                                                Vec3 origin,
                                                Vec3 dst,
                                                float radius,
                                                int ageTicks) {
        if (level == null || origin == null) {
            return;
        }
        if ((ageTicks & 1) != 0) {
            return;
        }
        RandomSource rand = level.random;
        ParticleOptions opt = resolveVanillaAccent(archetypeKey, rand);
        if (opt == null) {
            return;
        }
        float spread = Math.min(Math.max(0.8F, radius * 0.45F), 16.0F);
        double a = rand.nextDouble() * Mth.TWO_PI;
        double rad = spread * Math.sqrt(rand.nextDouble());
        double px = origin.x + Math.cos(a) * rad;
        double py = origin.y + 0.25 + rand.nextDouble() * Math.min(spread * 0.5, 5.0);
        double pz = origin.z + Math.sin(a) * rad;
        if (opt == ParticleTypes.CHERRY_LEAVES || opt == ParticleTypes.SPORE_BLOSSOM_AIR) {
            py += 1.2 + rand.nextDouble() * 3.0;
        }
        if ("XUSHEN_CHAIN".equals(archetypeKey) || "CAUSAL_RIFT_SEVER".equals(archetypeKey)) {
            Vec3 mid = origin.lerp(dst != null ? dst : origin, rand.nextDouble());
            px = mid.x + (rand.nextDouble() - 0.5) * 0.8;
            py = mid.y + 0.8 + (rand.nextDouble() - 0.5) * 0.8;
            pz = mid.z + (rand.nextDouble() - 0.5) * 0.8;
        }
        level.addAlwaysVisibleParticle(opt, true, px, py, pz,
                (rand.nextDouble() - 0.5) * 0.04,
                0.02 + rand.nextDouble() * 0.04,
                (rand.nextDouble() - 0.5) * 0.04);
    }

    public static void emitCastSound(ClientLevel level,
                                     String archetypeOrKind,
                                     double x, double y, double z,
                                     int tierOrdinal) {
        if (level == null) {
            return;
        }
        int tier = Mth.clamp(tierOrdinal, 0, 3);
        String key = PenglaiClientVfxEmitter.normalizeArchetype(archetypeOrKind);

        switch (tier) {
            case 0 -> {
                level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.55F, 1.4F, false);
                switch (key) {
                    case "LIGHTNING_FRACTAL_BOLT" ->
                            level.playLocalSound(x, y, z, SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 0.45F, 1.35F, false);
                    case "SHENHUO_PLUME", "PHOENIX_FLAME_WINGS" ->
                            level.playLocalSound(x, y, z, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.42F, 1.25F, false);
                    case "JADE_RIPPLE_WARD" ->
                            level.playLocalSound(x, y, z, SoundEvents.WATER_AMBIENT, SoundSource.PLAYERS, 0.45F, 1.3F, false);
                    default ->
                            level.playLocalSound(x, y, z, SoundEvents.BREEZE_SHOOT, SoundSource.PLAYERS, 0.45F, 1.25F, false);
                }
            }
            case 1 -> {
                level.playLocalSound(x, y, z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85F, 0.92F, false);
                level.playLocalSound(x, y, z, SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.30F, 0.65F, false);
                level.playLocalSound(x, y, z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.42F, 1.15F, false);
            }
            case 2 -> {
                level.playLocalSound(x, y, z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.48F, 0.75F, false);
                level.playLocalSound(x, y, z, SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.65F, 0.92F, false);
                level.playLocalSound(x, y, z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.70F, 0.85F, false);
            }
            default -> {
                level.playLocalSound(x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.15F, 0.55F, false);
                level.playLocalSound(x, y, z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.52F, 0.75F, false);
                switch (key) {
                    case "CANGHAI_TIDAL_CURTAIN" -> {
                        level.playLocalSound(x, y, z, SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.PLAYERS, 0.95F, 0.70F, false);
                        level.playLocalSound(x, y, z, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, 0.35F, 0.60F, false);
                    }
                    case "STAR_RIVER_SANCTUARY", "FALLING_STAR_SWORD", "ARMILLARY_TIME_REVERSAL" -> {
                        level.playLocalSound(x, y, z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.80F, 0.85F, false);
                        level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.90F, 0.75F, false);
                    }
                    case "TWELVE_PETAL_JADE_LOTUS" ->
                            level.playLocalSound(x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.78F, 1.05F, false);
                    case "STASIS_CHRONO_SPHERE" -> {
                        level.playLocalSound(x, y, z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.85F, 0.70F, false);
                        level.playLocalSound(x, y, z, SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.70F, 0.62F, false);
                    }
                    case "CAUSAL_RIFT_SEVER", "XUSHEN_CHAIN" ->
                            level.playLocalSound(x, y, z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.70F, 0.55F, false);
                    default ->
                            level.playLocalSound(x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.70F, 0.80F, false);
                }
            }
        }
    }

    public static void emitTribulationSound(ClientLevel level, double x, double y, double z, boolean warning, boolean enhanced) {
        if (level == null) {
            return;
        }
        if (warning) {
            level.playLocalSound(x, y, z, SoundEvents.BELL_RESONATE, SoundSource.WEATHER, 0.65F, enhanced ? 0.58F : 0.72F, false);
            level.playLocalSound(x, y, z, SoundEvents.BEACON_AMBIENT, SoundSource.WEATHER, 0.55F, 0.65F, false);
        } else {
            level.playLocalSound(x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, enhanced ? 1.35F : 1.05F, enhanced ? 0.50F : 0.62F, false);
            level.playLocalSound(x, y, z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, enhanced ? 0.95F : 0.75F, 0.72F, false);
            if (enhanced) {
                level.playLocalSound(x, y, z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.WEATHER, 0.45F, 0.55F, false);
            }
        }
    }

    public static void emitRefiningSound(ClientLevel level, double x, double y, double z, int phaseId) {
        if (level == null) {
            return;
        }
        if (phaseId <= 0) {
            level.playLocalSound(x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.55F, 0.82F, false);
        } else {
            level.playLocalSound(x, y, z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 0.35F, 0.70F, false);
            level.playLocalSound(x, y, z, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.55F, 0.85F, false);
        }
    }

    private static ParticleOptions resolveVanillaAccent(String key, RandomSource rand) {
        return switch (key) {
            case "LIGHTNING_FRACTAL_BOLT", "TRIBULATION_STORM_DOME" ->
                    rand.nextInt(3) == 0 ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK;
            case "PHOENIX_FLAME_WINGS", "SHENHUO_PLUME", "LIHUO_TRAIL" -> {
                int roll = rand.nextInt(5);
                yield roll == 0 ? ParticleTypes.LAVA : (roll == 1 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME);
            }
            case "FROST_LOTUS_CRYSTAL" -> ParticleTypes.SNOWFLAKE;
            case "CANGHAI_TIDAL_CURTAIN", "JADE_RIPPLE_WARD" ->
                    rand.nextInt(3) == 0 ? ParticleTypes.BUBBLE_POP : ParticleTypes.SPLASH;
            case "TWELVE_PETAL_JADE_LOTUS", "ORBITING_SWORD_CROWN" -> {
                int roll = rand.nextInt(3);
                yield roll == 0 ? ParticleTypes.CHERRY_LEAVES : (roll == 1 ? ParticleTypes.SPORE_BLOSSOM_AIR : ParticleTypes.HAPPY_VILLAGER);
            }
            case "STAR_RIVER_SANCTUARY", "FALLING_STAR_SWORD", "ARMILLARY_TIME_REVERSAL", "STASIS_CHRONO_SPHERE" -> {
                int roll = rand.nextInt(3);
                yield roll == 0 ? ParticleTypes.END_ROD : (roll == 1 ? ParticleTypes.PORTAL : ParticleTypes.REVERSE_PORTAL);
            }
            case "CAUSAL_RIFT_SEVER", "XUSHEN_CHAIN" ->
                    rand.nextBoolean() ? ParticleTypes.PORTAL : ParticleTypes.REVERSE_PORTAL;
            case "ANCIENT_ARRAY_DOMAIN", "TALISMAN_VEIL_BARRIER", "COLOSSAL_JADE_PILLAR" -> ParticleTypes.ENCHANT;
            case "SPIRIT_ARC_SLASH", "SUNDERING_WAVE_CLEAVE", "SPEAR_STREAK_PIERCE" ->
                    rand.nextBoolean() ? ParticleTypes.CRIT : ParticleTypes.ELECTRIC_SPARK;
            case "GALE_SPIRAL_VORTEX" ->
                    rand.nextInt(3) == 0 ? ParticleTypes.CLOUD : ParticleTypes.CAMPFIRE_COSY_SMOKE;
            case "SOLAR_INK_VINE_REALM" ->
                    rand.nextBoolean() ? ParticleTypes.ENCHANT : ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.END_ROD;
        };
    }

    private static boolean isColdBlock(BlockState state) {
        return state.is(Blocks.SNOW)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.FROSTED_ICE);
    }

    private static void emitBurst(ClientLevel level, RandomSource rand, ParticleOptions opt,
                                  double x, double y, double z, int count,
                                  double spread, double minUp, double maxUp) {
        for (int i = 0; i < count; i++) {
            double px = x + (rand.nextDouble() - 0.5) * 2.0 * spread;
            double py = y + rand.nextDouble() * 0.25;
            double pz = z + (rand.nextDouble() - 0.5) * 2.0 * spread;
            double vx = (rand.nextDouble() - 0.5) * 0.22;
            double vy = Mth.lerp(rand.nextDouble(), minUp, maxUp);
            double vz = (rand.nextDouble() - 0.5) * 0.22;
            level.addAlwaysVisibleParticle(opt, true, px, py, pz, vx, vy, vz);
        }
    }
}
