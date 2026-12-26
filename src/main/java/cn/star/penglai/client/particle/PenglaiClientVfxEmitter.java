package cn.star.penglai.client.particle;

import cn.star.penglai.network.S2CVfxBurstPayload;
import cn.star.penglai.particle.PenglaiParticles;
import cn.star.penglai.particle.PenglaiVfxParticleOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.Map;

public final class PenglaiClientVfxEmitter {
    private static final int JADE_WHITE = 0xF4FAFF;
    private static final int WARM_WHITE = 0xFFF7E6;
    private static final int JADE_PETAL_SOFT = 0xA6F0DA;
    private static final int JADE_PETAL_WHITE = 0xE8FFF8;
    private static final int PHOENIX_CRIMSON = 0xE6531E;
    private static final int PHOENIX_GOLD = 0xFFB347;
    private static final int ANTIQUE_GOLD = 0xFFE199;
    private static final int ANTIQUE_GOLD_LIGHT = 0xFFF5D6;
    private static final int SAND_GOLD_DUST = 0xB89A68;
    private static final int LAVENDER_MIST = 0x5B3B85;
    private static final int SOUL_VIOLET = 0xD8A6F5;
    private static final int SOUL_SILVER = 0xE8D8FF;

    private static final Map<String, String> LEGACY_ARCHETYPE_MAP = Map.ofEntries(
            Map.entry("qingfeng_blade", "SPIRIT_ARC_SLASH"),
            Map.entry("jiyi_wave", "SPIRIT_ARC_SLASH"),
            Map.entry("yulei_bolt", "LIGHTNING_FRACTAL_BOLT"),
            Map.entry("jiuxiao_bolt", "LIGHTNING_FRACTAL_BOLT"),
            Map.entry("luoshui_ring", "JADE_RIPPLE_WARD"),
            Map.entry("huichun_dew", "JADE_RIPPLE_WARD"),
            Map.entry("zhenyue_quake", "JADE_RIPPLE_WARD"),
            Map.entry("xuanshi_wall", "TALISMAN_VEIL_BARRIER"),
            Map.entry("shenhuo_plume", "SHENHUO_PLUME"),
            Map.entry("luangu_wave", "SUNDERING_WAVE_CLEAVE"),
            Map.entry("liuyun_trail", "SPEAR_STREAK_PIERCE"),
            Map.entry("qinglian_orbit", "ORBITING_SWORD_CROWN"),
            Map.entry("liangyi_array", "ANCIENT_ARRAY_DOMAIN"),
            Map.entry("wanxian_array", "ANCIENT_ARRAY_DOMAIN"),
            Map.entry("xuanbing_lotus", "FROST_LOTUS_CRYSTAL"),
            Map.entry("lihuo_phoenix", "PHOENIX_FLAME_WINGS"),
            Map.entry("lihuo_trail", "LIHUO_TRAIL"),
            Map.entry("qiutian_finger", "COLOSSAL_JADE_PILLAR"),
            Map.entry("douzhan_seal", "COLOSSAL_JADE_PILLAR"),
            Map.entry("jiuxiao_cloud", "TRIBULATION_STORM_DOME"),
            Map.entry("xinghe_dome", "STAR_RIVER_SANCTUARY"),
            Map.entry("xinghe_sword", "FALLING_STAR_SWORD"),
            Map.entry("canghai_wave", "CANGHAI_TIDAL_CURTAIN"),
            Map.entry("qinglian_sanctuary", "TWELVE_PETAL_JADE_LOTUS"),
            Map.entry("dingxian_seal", "STASIS_CHRONO_SPHERE"),
            Map.entry("sushi_guiyuan", "ARMILLARY_TIME_REVERSAL"),
            Map.entry("sushi_astrolabe", "ARMILLARY_TIME_REVERSAL"),
            Map.entry("duanyin_line", "CAUSAL_RIFT_SEVER"),
            Map.entry("suodi_rift", "CAUSAL_RIFT_SEVER"),
            Map.entry("xushen_chain", "XUSHEN_CHAIN")
    );

    private PenglaiClientVfxEmitter() {
    }

    public static void registerClientHandlers() {
        S2CVfxBurstPayload.setClientHandler(PenglaiClientVfxEmitter::handleBurstPayload);
    }

    public static String normalizeArchetype(String archetypeOrKind) {
        if (archetypeOrKind == null || archetypeOrKind.isEmpty()) {
            return "SPIRIT_ARC_SLASH";
        }
        String mapped = LEGACY_ARCHETYPE_MAP.get(archetypeOrKind);
        if (mapped != null) {
            return mapped;
        }
        return archetypeOrKind.toUpperCase(Locale.ROOT);
    }

    public static void emitForArchetype(ClientLevel level,
                                        String archetypeName,
                                        Vec3 origin,
                                        Vec3 target,
                                        float radius,
                                        float length,
                                        int primaryRgb,
                                        int secondaryRgb,
                                        int tierOrdinal,
                                        float progress,
                                        int ageTicks,
                                        int seed) {
        if (level == null || origin == null || progress >= 0.80F) {
            return;
        }
        String key = normalizeArchetype(archetypeName);
        if ("LIHUO_TRAIL".equals(key)) {
            if (ageTicks % 3 != 0) {
                return;
            }
            if (PenglaiParticleBudget.allocateCount(origin.x, origin.y, origin.z, 1, ageTicks + seed) <= 0) {
                return;
            }
            RandomSource rand = level.random;
            spawn(level, PenglaiParticles.FLAME_WISP.get(), PHOENIX_CRIMSON,
                    0.18F + rand.nextFloat() * 0.08F, 14 + rand.nextInt(6),
                    PenglaiVfxParticleOptions.MODE_DEFAULT, 0.55F,
                    origin.x + jitter(rand, radius * 0.4), origin.y + 0.15 + rand.nextDouble() * 0.35,
                    origin.z + jitter(rand, radius * 0.4),
                    jitter(rand, 0.015), 0.025 + rand.nextDouble() * 0.025, jitter(rand, 0.015));
            return;
        }

        Vec3 dst = target != null ? target : origin;
        float r = Math.max(0.4F, radius);
        float len = Math.max(0.5F, length);
        int pRgb = primaryRgb & 0x00FFFFFF;
        int sRgb = (secondaryRgb & 0x00FFFFFF) == 0 ? deriveSecondary(pRgb) : (secondaryRgb & 0x00FFFFFF);
        int tier = Mth.clamp(tierOrdinal, 0, 3);
        int desired = resolveDesiredCount(key, tier, progress, ageTicks);
        if (progress > 0.70F) {
            // 尾段 70~80% 线性收束停发，确保 F4(90%) 自然散尽
            float tail = Mth.clamp((0.80F - progress) / 0.10F, 0.0F, 1.0F);
            desired = Math.round(desired * tail);
        }
        if (desired <= 0) {
            return;
        }
        int budget = PenglaiParticleBudget.allocateCount(origin.x, origin.y, origin.z, desired, ageTicks + seed);
        if (budget <= 0) {
            return;
        }
        RandomSource rand = level.random;
        TerrainFeedbackEmitter.emitAmbientVanillaAccent(level, key, origin, dst, r, ageTicks);

        switch (key) {
            case "SPIRIT_ARC_SLASH" -> {
                emitArcSparks(level, rand, origin, dst, r, pRgb, Math.max(1, budget - 1));
                spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), mixRgb(pRgb, JADE_WHITE, 0.35F),
                        0.16F, 14, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.72F,
                        origin.x + jitter(rand, r * 0.5), origin.y + 0.3 + jitter(rand, 0.35), origin.z + jitter(rand, r * 0.5),
                        jitter(rand, 0.04), 0.02 + rand.nextDouble() * 0.03, jitter(rand, 0.04));
            }
            case "LIGHTNING_FRACTAL_BOLT" -> {
                int sparks = (progress < 0.25F && ageTicks <= 2) ? budget : Math.max(1, Math.min(5, budget));
                for (int i = 0; i < sparks; i++) {
                    double angle = rand.nextDouble() * Mth.TWO_PI;
                    double speed = 0.09 + rand.nextDouble() * 0.16;
                    boolean lowBurst = (progress < 0.25F && ageTicks <= 2);
                    double spawnY = lowBurst
                            ? origin.y + 0.2 + rand.nextDouble() * 0.9
                            : origin.y + 0.15 + rand.nextDouble() * Math.min(len * 0.55, 4.5);
                    spawn(level, PenglaiParticles.LIGHTNING_SPARK.get(),
                            i % 3 == 0 ? JADE_WHITE : pRgb,
                            0.18F + rand.nextFloat() * 0.12F, 6 + rand.nextInt(5),
                            PenglaiVfxParticleOptions.MODE_DEFAULT, 0.92F,
                            origin.x + Math.cos(angle) * r * 0.22, spawnY, origin.z + Math.sin(angle) * r * 0.22,
                            Math.cos(angle) * speed, 0.04 + rand.nextDouble() * 0.11, Math.sin(angle) * speed);
                }
                if (budget >= 3 && (ageTicks & 1) == 0) {
                    spawn(level, PenglaiParticles.INK_MIST.get(), mixRgb(pRgb, LAVENDER_MIST, 0.55F),
                            0.48F + r * 0.10F, 22, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.18F,
                            origin.x + jitter(rand, r * 0.45), origin.y + 0.2, origin.z + jitter(rand, r * 0.45),
                            jitter(rand, 0.025), 0.025 + rand.nextDouble() * 0.02, jitter(rand, 0.025));
                }
            }
            case "JADE_RIPPLE_WARD" -> {
                int ringN = Math.max(1, budget - 1);
                boolean waterTone = ((pRgb & 0xFF) >= ((pRgb >> 16) & 0xFF));
                ParticleType<PenglaiVfxParticleOptions> mainType = waterTone
                        ? PenglaiParticles.WATER_SPRAY.get()
                        : PenglaiParticles.SPIRIT_MOTE.get();
                float curR = r * Mth.lerp(progress, 0.25F, 1.0F);
                for (int i = 0; i < ringN; i++) {
                    double a = (i + rand.nextDouble()) * Mth.TWO_PI / ringN;
                    spawn(level, mainType, mixRgb(pRgb, JADE_WHITE, 0.25F),
                            waterTone ? 0.14F : 0.16F, waterTone ? 16 : 22,
                            PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.72F,
                            origin.x + Math.cos(a) * curR, origin.y + 0.15, origin.z + Math.sin(a) * curR,
                            Math.cos(a) * 0.03, 0.04 + rand.nextDouble() * 0.04, Math.sin(a) * 0.03);
                }
                spawn(level, PenglaiParticles.STAR_GLINT.get(), JADE_WHITE,
                        0.15F, 18, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.65F,
                        origin.x + jitter(rand, curR * 0.5), origin.y + 0.5 + rand.nextDouble() * 0.8, origin.z + jitter(rand, curR * 0.5),
                        0.0, 0.015, 0.0);
            }
            case "TALISMAN_VEIL_BARRIER" -> {
                if ((ageTicks & 1) == 0) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    spawn(level, PenglaiParticles.RUNE_WISP.get(), mixRgb(pRgb, WARM_WHITE, 0.35F),
                            0.22F, 26, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.85F,
                            origin.x + Math.cos(a) * r * 0.82, origin.y + 0.4 + rand.nextDouble() * 1.4, origin.z + Math.sin(a) * r * 0.82,
                            0.0, 0.02 + rand.nextDouble() * 0.015, 0.0);
                }
                for (int i = 0; i < Math.max(1, budget / 2); i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), pRgb,
                            0.14F, 24, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.68F,
                            origin.x + Math.cos(a) * r * 0.9, origin.y + rand.nextDouble() * 1.8, origin.z + Math.sin(a) * r * 0.9,
                            0.0, 0.02, 0.0);
                }
            }
            case "SHENHUO_PLUME" -> {
                // 神火诀统一暖金/朱赤流焰与金星，严禁混入青白与花瓣
                for (int i = 0; i < budget; i++) {
                    double a = ageTicks * 0.35 + i * Mth.TWO_PI / budget + jitter(rand, 0.25);
                    double rad = r * (0.28 + 0.58 * rand.nextDouble());
                    double y = origin.y + rand.nextDouble() * Math.min(len, 4.8);
                    boolean glint = (i % 3 == 2);
                    spawn(level,
                            glint ? PenglaiParticles.STAR_GLINT.get() : PenglaiParticles.FLAME_WISP.get(),
                            glint ? 0xFFF0C2 : (i % 2 == 0 ? PHOENIX_CRIMSON : PHOENIX_GOLD),
                            glint ? 0.14F : 0.20F,
                            glint ? 14 + rand.nextInt(6) : 16 + rand.nextInt(8),
                            PenglaiVfxParticleOptions.MODE_SWIRL, 0.82F,
                            origin.x + Math.cos(a) * rad, y, origin.z + Math.sin(a) * rad,
                            -Math.sin(a) * 0.05, 0.05 + rand.nextDouble() * 0.04, Math.cos(a) * 0.05);
                }
            }
            case "GALE_SPIRAL_VORTEX" -> {
                boolean fiery = ((pRgb >> 16) & 0xFF) > 190 && (pRgb & 0xFF) < 120;
                for (int i = 0; i < budget; i++) {
                    double a = ageTicks * 0.35 + i * Mth.TWO_PI / budget + jitter(rand, 0.25);
                    double rad = r * (0.35 + 0.55 * rand.nextDouble());
                    double y = origin.y + rand.nextDouble() * Math.min(len, 6.0);
                    if (fiery) {
                        boolean glint = (i % 3 == 2);
                        spawn(level,
                                glint ? PenglaiParticles.STAR_GLINT.get() : PenglaiParticles.FLAME_WISP.get(),
                                glint ? 0xFFF0C2 : (i % 2 == 0 ? PHOENIX_CRIMSON : PHOENIX_GOLD),
                                glint ? 0.14F : 0.19F, 16 + rand.nextInt(8),
                                PenglaiVfxParticleOptions.MODE_SWIRL, 0.80F,
                                origin.x + Math.cos(a) * rad, y, origin.z + Math.sin(a) * rad,
                                -Math.sin(a) * 0.05, 0.05 + rand.nextDouble() * 0.04, Math.cos(a) * 0.05);
                    } else {
                        ParticleType<PenglaiVfxParticleOptions> type = (i % 3 == 0)
                                ? PenglaiParticles.LOTUS_PETAL.get()
                                : PenglaiParticles.SPIRIT_MOTE.get();
                        spawn(level, type, i % 3 == 0 ? JADE_PETAL_SOFT : pRgb,
                                type == PenglaiParticles.LOTUS_PETAL.get() ? 0.15F : 0.17F, 18 + rand.nextInt(12),
                                PenglaiVfxParticleOptions.MODE_SWIRL, 0.78F,
                                origin.x + Math.cos(a) * rad, y, origin.z + Math.sin(a) * rad,
                                -Math.sin(a) * 0.06, 0.05 + rand.nextDouble() * 0.05, Math.cos(a) * 0.06);
                    }
                }
            }
            case "SUNDERING_WAVE_CLEAVE" -> {
                Vec3 fwd = dst.subtract(origin);
                double yaw = fwd.lengthSqr() > 1.0E-4 ? Math.atan2(fwd.z, fwd.x) : 0.0;
                double sideX = -Math.sin(yaw);
                double sideZ = Math.cos(yaw);
                int sparks = Math.max(1, budget - 1);
                for (int i = 0; i < sparks; i++) {
                    double sideSign = (i % 2 == 0) ? 1.0 : -1.0;
                    double off = sideSign * (0.35 + rand.nextDouble() * r * 0.55);
                    spawn(level, PenglaiParticles.SWORD_SPARK.get(), i % 2 == 0 ? ANTIQUE_GOLD_LIGHT : pRgb,
                            0.19F, 9 + rand.nextInt(5), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.90F,
                            origin.x + sideX * off, origin.y + 0.25 + rand.nextDouble() * 1.3, origin.z + sideZ * off,
                            sideX * sideSign * 0.07 + jitter(rand, 0.02), 0.05 + rand.nextDouble() * 0.07,
                            sideZ * sideSign * 0.07 + jitter(rand, 0.02));
                }
                // 暖金清浅沙尘贴紧推进斧罡双侧斜向迸溅
                double dSign = rand.nextBoolean() ? 1.0 : -1.0;
                double dOff = dSign * (0.45 + rand.nextDouble() * r * 0.55);
                spawn(level, PenglaiParticles.INK_MIST.get(), SAND_GOLD_DUST,
                        0.42F, 18, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.20F,
                        origin.x + sideX * dOff, origin.y + 0.18, origin.z + sideZ * dOff,
                        sideX * dSign * 0.055, 0.025, sideZ * dSign * 0.055);
            }
            case "SPEAR_STREAK_PIERCE" -> {
                Vec3 dir = dst.subtract(origin);
                if (dir.lengthSqr() < 1.0E-4) {
                    dir = new Vec3(0.0, 0.0, 1.0);
                }
                dir = dir.normalize();
                for (int i = 0; i < budget; i++) {
                    double f = rand.nextDouble() * Math.min(len, 6.0);
                    double vx = -dir.x * (0.14 + rand.nextDouble() * 0.14) + jitter(rand, 0.04);
                    double vy = -dir.y * 0.1 + jitter(rand, 0.03);
                    double vz = -dir.z * (0.14 + rand.nextDouble() * 0.14) + jitter(rand, 0.04);
                    if (i % 3 == 2) {
                        spawn(level, PenglaiParticles.INK_MIST.get(), mixRgb(pRgb, JADE_WHITE, 0.45F), 0.32F, 16,
                                PenglaiVfxParticleOptions.MODE_DEFAULT, 0.18F,
                                origin.x + dir.x * f, origin.y + dir.y * f, origin.z + dir.z * f,
                                vx * 0.2, 0.01, vz * 0.2);
                    } else {
                        spawn(level, PenglaiParticles.SWORD_SPARK.get(), i == 0 ? JADE_WHITE : pRgb, 0.19F, 9 + rand.nextInt(5),
                                PenglaiVfxParticleOptions.MODE_DEFAULT, 0.90F,
                                origin.x + dir.x * f, origin.y + dir.y * f, origin.z + dir.z * f,
                                vx, vy, vz);
                    }
                }
            }
            case "ORBITING_SWORD_CROWN" -> {
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    boolean petal = (i % 3 == 0);
                    double rad = r + (petal ? jitter(rand, 0.48) : jitter(rand, 0.18));
                    double py = origin.y + 0.9 + (petal ? jitter(rand, 0.48) : Math.sin(a * 2.0) * 0.22);
                    spawn(level, petal ? PenglaiParticles.LOTUS_PETAL.get() : PenglaiParticles.SWORD_SPARK.get(),
                            petal ? (rand.nextBoolean() ? JADE_PETAL_SOFT : JADE_PETAL_WHITE) : mixRgb(pRgb, JADE_WHITE, 0.3F),
                            petal ? 0.14F + rand.nextFloat() * 0.04F : 0.13F,
                            petal ? 22 + rand.nextInt(10) : 10,
                            PenglaiVfxParticleOptions.MODE_DEFAULT, 0.78F,
                            origin.x + Math.cos(a) * rad, py, origin.z + Math.sin(a) * rad,
                            -Math.sin(a) * (petal ? 0.035 : 0.075) + jitter(rand, 0.015),
                            petal ? 0.01 + rand.nextDouble() * 0.02 : 0.01,
                            Math.cos(a) * (petal ? 0.035 : 0.075) + jitter(rand, 0.015));
                }
            }
            case "ANCIENT_ARRAY_DOMAIN" -> {
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double rad = r * Math.sqrt(rand.nextDouble());
                    if (i % 4 == 0) {
                        spawn(level, PenglaiParticles.RUNE_WISP.get(), mixRgb(pRgb, WARM_WHITE, 0.3F),
                                0.21F, 26 + rand.nextInt(10), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.80F,
                                origin.x + Math.cos(a) * rad, origin.y + 0.25, origin.z + Math.sin(a) * rad,
                                0.0, 0.025 + rand.nextDouble() * 0.02, 0.0);
                    } else if (i % 4 == 1) {
                        spawn(level, PenglaiParticles.SWORD_SPARK.get(), JADE_WHITE,
                                0.15F, 10, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.84F,
                                origin.x + Math.cos(a) * rad * 0.85, origin.y + 0.2, origin.z + Math.sin(a) * rad * 0.85,
                                jitter(rand, 0.05), 0.07 + rand.nextDouble() * 0.07, jitter(rand, 0.05));
                    } else {
                        spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), pRgb,
                                0.16F, 26 + rand.nextInt(10), PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.70F,
                                origin.x + Math.cos(a) * rad, origin.y + 0.15, origin.z + Math.sin(a) * rad,
                                0.0, 0.03 + rand.nextDouble() * 0.02, 0.0);
                    }
                }
            }
            case "FROST_LOTUS_CRYSTAL" -> {
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    if (i % 3 == 0) {
                        // 寒雾向外圈推移，烘托而非遮挡弧面霜莲
                        double outerR = r * (0.78 + 0.35 * rand.nextDouble());
                        spawn(level, PenglaiParticles.INK_MIST.get(), mixRgb(pRgb, JADE_WHITE, 0.55F),
                                0.52F + r * 0.06F, 24, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.20F,
                                origin.x + Math.cos(a) * outerR, origin.y + 0.2, origin.z + Math.sin(a) * outerR,
                                Math.cos(a) * 0.015, 0.01, Math.sin(a) * 0.015);
                    } else {
                        double rad = r * (0.2 + 0.75 * rand.nextDouble());
                        spawn(level, PenglaiParticles.FROST_SHARD.get(), i % 2 == 0 ? JADE_WHITE : pRgb,
                                0.16F + rand.nextFloat() * 0.08F, 20 + rand.nextInt(10), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.86F,
                                origin.x + Math.cos(a) * rad, origin.y + 0.5 + rand.nextDouble() * 2.0, origin.z + Math.sin(a) * rad,
                                jitter(rand, 0.025), 0.02 + rand.nextDouble() * 0.03, jitter(rand, 0.025));
                    }
                }
            }
            case "PHOENIX_FLAME_WINGS" -> {
                for (int i = 0; i < budget; i++) {
                    double side = (i % 2 == 0 ? 1.0 : -1.0) * (0.35 + rand.nextDouble() * r * 0.85);
                    if (i % 4 == 3) {
                        spawn(level, PenglaiParticles.STAR_GLINT.get(), PHOENIX_GOLD,
                                0.15F, 14 + rand.nextInt(6), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.82F,
                                origin.x + side, origin.y + 0.8 + rand.nextDouble() * 1.6, origin.z + jitter(rand, r * 0.4),
                                jitter(rand, 0.025), 0.05 + rand.nextDouble() * 0.05, jitter(rand, 0.025));
                    } else {
                        spawn(level, PenglaiParticles.FLAME_WISP.get(), i % 3 == 0 ? PHOENIX_GOLD : PHOENIX_CRIMSON,
                                0.21F + rand.nextFloat() * 0.10F, 15 + rand.nextInt(8), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.78F,
                                origin.x + side, origin.y + 0.5 + rand.nextDouble() * 1.3, origin.z + jitter(rand, r * 0.4),
                                side * 0.018, 0.045 + rand.nextDouble() * 0.065, jitter(rand, 0.025));
                    }
                }
            }
            case "COLOSSAL_JADE_PILLAR" -> {
                double maxH = Math.min(Math.max(len, 10.0), 28.0);
                double spreadR = Math.min(r, 26.0);
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double rad = spreadR * (0.35 + 0.65 * rand.nextDouble());
                    if (i % 4 == 0) {
                        spawn(level, PenglaiParticles.RUNE_WISP.get(), mixRgb(pRgb, WARM_WHITE, 0.35F),
                                0.26F, 28, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.84F,
                                origin.x + Math.cos(a) * rad, origin.y + 0.4 + rand.nextDouble() * Math.min(maxH * 0.4, 8.0), origin.z + Math.sin(a) * rad,
                                0.0, 0.035, 0.0);
                    } else if (i % 4 == 1) {
                        spawn(level, PenglaiParticles.STAR_GLINT.get(), WARM_WHITE,
                                0.18F, 18, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.80F,
                                origin.x + jitter(rand, spreadR * 0.4), origin.y + 1.5 + rand.nextDouble() * maxH,
                                origin.z + jitter(rand, spreadR * 0.4),
                                0.0, 0.025, 0.0);
                    } else {
                        spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), pRgb,
                                0.20F, 26, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.78F,
                                origin.x + Math.cos(a) * rad, origin.y + 0.2, origin.z + Math.sin(a) * rad,
                                Math.cos(a) * 0.04, 0.04 + rand.nextDouble() * 0.04, Math.sin(a) * 0.04);
                    }
                }
            }
            case "TRIBULATION_STORM_DOME" -> {
                double cloudY = origin.y + Math.max(14.0, Math.min(len * 0.45, 42.0));
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double rad = Math.min(r, 34.0F) * Math.sqrt(rand.nextDouble());
                    if (i % 3 == 0) {
                        spawn(level, PenglaiParticles.WATER_SPRAY.get(), mixRgb(pRgb, JADE_WHITE, 0.55F),
                                0.16F, 34, PenglaiVfxParticleOptions.MODE_FALL, 0.52F,
                                origin.x + Math.cos(a) * rad, cloudY - rand.nextDouble() * 6.0, origin.z + Math.sin(a) * rad,
                                jitter(rand, 0.025), -0.22 - rand.nextDouble() * 0.12, jitter(rand, 0.025));
                    } else if (i % 3 == 1) {
                        spawn(level, PenglaiParticles.LIGHTNING_SPARK.get(), i % 2 == 0 ? JADE_WHITE : pRgb,
                                0.24F, 8 + rand.nextInt(5), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.90F,
                                origin.x + Math.cos(a) * rad * 0.75, cloudY - 2.0 + jitter(rand, 3.0), origin.z + Math.sin(a) * rad * 0.75,
                                jitter(rand, 0.14), jitter(rand, 0.08), jitter(rand, 0.14));
                    } else {
                        spawn(level, PenglaiParticles.INK_MIST.get(), LAVENDER_MIST,
                                0.95F, 30, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.20F,
                                origin.x + Math.cos(a) * rad * 0.9, cloudY + jitter(rand, 1.5), origin.z + Math.sin(a) * rad * 0.9,
                                jitter(rand, 0.04), 0.0, jitter(rand, 0.04));
                    }
                }
            }
            case "STAR_RIVER_SANCTUARY" -> {
                double domeY = origin.y + Math.max(12.0, Math.min(len * 0.42, 38.0));
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double rad = Math.min(r, 34.0F) * Math.sqrt(rand.nextDouble());
                    if (i % 2 == 0) {
                        spawn(level, PenglaiParticles.STAR_GLINT.get(), i % 4 == 0 ? JADE_WHITE : pRgb,
                                0.22F + rand.nextFloat() * 0.10F, 26 + rand.nextInt(12), PenglaiVfxParticleOptions.MODE_FALL, 0.88F,
                                origin.x + Math.cos(a) * rad, domeY - rand.nextDouble() * 8.0, origin.z + Math.sin(a) * rad,
                                jitter(rand, 0.02), -0.045 - rand.nextDouble() * 0.04, jitter(rand, 0.02));
                    } else {
                        spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), mixRgb(pRgb, JADE_WHITE, 0.25F),
                                0.17F, 26, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.70F,
                                origin.x + Math.cos(a) * rad, origin.y + 1.0 + rand.nextDouble() * Math.min(len * 0.35, 22.0), origin.z + Math.sin(a) * rad,
                                jitter(rand, 0.02), -0.025, jitter(rand, 0.02));
                    }
                }
            }
            case "FALLING_STAR_SWORD" -> {
                boolean landing = (ageTicks == 1) || (progress >= 0.42F && progress <= 0.49F);
                if (landing) {
                    emitRadialBurst(level, rand, PenglaiParticles.STAR_GLINT.get(), JADE_WHITE, pRgb,
                            origin.x, origin.y + 0.25, origin.z, Math.min(r * 0.5F, 1.0F),
                            Math.min(budget, 5), 0.06, 0.14, 0.16F, 14, 0.88F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                } else {
                    int trailN = Math.min(budget, 2);
                    for (int i = 0; i < trailN; i++) {
                        spawn(level, PenglaiParticles.SWORD_SPARK.get(), i == 0 ? JADE_WHITE : pRgb,
                                0.15F, 8 + rand.nextInt(4), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.84F,
                                origin.x + jitter(rand, 0.28), origin.y + 0.6 + rand.nextDouble() * 3.5, origin.z + jitter(rand, 0.28),
                                jitter(rand, 0.03), 0.08 + rand.nextDouble() * 0.07, jitter(rand, 0.03));
                    }
                }
            }
            case "CANGHAI_TIDAL_CURTAIN" -> {
                double halfW = Math.min(Math.max(r * 1.9, 24.0), 50.0);
                double maxH = Math.min(Math.max(len * 0.72, 6.0), 28.0);
                for (int i = 0; i < budget; i++) {
                    double offset = (rand.nextDouble() - 0.5) * halfW;
                    boolean crest = (i % 2 == 0);
                    double py = crest
                            ? origin.y + maxH * (0.70 + 0.30 * rand.nextDouble())
                            : origin.y + 0.35 + rand.nextDouble() * Math.max(2.5, maxH * 0.25);
                    if (i % 3 == 0) {
                        spawn(level, PenglaiParticles.INK_MIST.get(), mixRgb(pRgb, JADE_WHITE, 0.52F),
                                0.78F + Math.min(r * 0.03F, 0.6F), 24, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.24F,
                                origin.x + offset, py, origin.z + jitter(rand, 2.2),
                                jitter(rand, 0.07), 0.04, jitter(rand, 0.07));
                    } else {
                        spawn(level, PenglaiParticles.WATER_SPRAY.get(), crest ? JADE_WHITE : pRgb,
                                0.20F + rand.nextFloat() * 0.12F, 18 + rand.nextInt(8), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.86F,
                                origin.x + offset, py, origin.z + jitter(rand, 2.0),
                                jitter(rand, 0.14), 0.10 + rand.nextDouble() * 0.16, jitter(rand, 0.14));
                    }
                }
            }
            case "TWELVE_PETAL_JADE_LOTUS" -> {
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double rad = r * (0.3 + 0.75 * rand.nextDouble());
                    if (i % 3 == 2) {
                        spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), mixRgb(pRgb, JADE_PETAL_WHITE, 0.4F),
                                0.16F, 26, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.78F,
                                origin.x + Math.cos(a) * rad * 0.5, origin.y + 0.3, origin.z + Math.sin(a) * rad * 0.5,
                                0.0, 0.04 + rand.nextDouble() * 0.03, 0.0);
                    } else {
                        spawn(level, PenglaiParticles.LOTUS_PETAL.get(),
                                i % 2 == 0 ? JADE_PETAL_WHITE : JADE_PETAL_SOFT,
                                0.17F + rand.nextFloat() * 0.05F, 30 + rand.nextInt(14),
                                PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.84F,
                                origin.x + Math.cos(a) * rad, origin.y + 0.4 + rand.nextDouble() * 1.4, origin.z + Math.sin(a) * rad,
                                Math.cos(a) * 0.025, 0.025 + rand.nextDouble() * 0.03, Math.sin(a) * 0.025);
                    }
                }
            }
            case "STASIS_CHRONO_SPHERE" -> {
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double elev = (rand.nextDouble() - 0.5) * Mth.PI;
                    double rad = r * (0.35 + 0.6 * rand.nextDouble());
                    double px = origin.x + Math.cos(elev) * Math.cos(a) * rad;
                    double py = origin.y + Math.sin(elev) * rad * 0.75;
                    double pz = origin.z + Math.cos(elev) * Math.sin(a) * rad;
                    ParticleType<PenglaiVfxParticleOptions> type = (i % 2 == 0)
                            ? PenglaiParticles.STAR_GLINT.get()
                            : PenglaiParticles.SPIRIT_MOTE.get();
                    spawn(level, type, i % 2 == 0 ? JADE_WHITE : pRgb,
                            type == PenglaiParticles.STAR_GLINT.get() ? 0.15F : 0.13F, 24 + rand.nextInt(12),
                            PenglaiVfxParticleOptions.MODE_STASIS, 0.80F,
                            px, py, pz, 0.0, 0.0, 0.0);
                }
            }
            case "ARMILLARY_TIME_REVERSAL" -> {
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double rad = r * (0.58 + 0.35 * rand.nextDouble());
                    double px = origin.x + Math.cos(a) * rad;
                    double py = origin.y + 0.4 + rand.nextDouble() * 2.2;
                    double pz = origin.z + Math.sin(a) * rad;
                    double pull = 0.05 + rand.nextDouble() * 0.035;
                    ParticleType<PenglaiVfxParticleOptions> type = (i % 2 == 0)
                            ? PenglaiParticles.STAR_GLINT.get()
                            : PenglaiParticles.SPIRIT_MOTE.get();
                    spawn(level, type, i % 2 == 0 ? ANTIQUE_GOLD_LIGHT : ANTIQUE_GOLD,
                            0.13F, 22 + rand.nextInt(8), PenglaiVfxParticleOptions.MODE_CONVERGE, 0.84F,
                            px, py, pz,
                            -Math.cos(a) * pull, (origin.y + 1.1 - py) * 0.03, -Math.sin(a) * pull);
                }
            }
            case "CAUSAL_RIFT_SEVER" -> {
                boolean cutBurst = (progress >= 0.42F && progress <= 0.58F) || (ageTicks % 6 == 0);
                Vec3 mid = origin.lerp(dst, 0.5);
                if (cutBurst) {
                    emitRadialBurst(level, rand, PenglaiParticles.SWORD_SPARK.get(), JADE_WHITE, SOUL_VIOLET,
                            mid.x, mid.y + 1.2, mid.z, Math.min(r * 0.25F, 4.0F), Math.max(1, budget - 2),
                            0.14, 0.26, 0.20F, 14, 0.90F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                }
                for (int i = 0; i < budget; i++) {
                    int band = i % 3;
                    if (band == 0) {
                        // 高空裂口星辉
                        spawn(level, PenglaiParticles.STAR_GLINT.get(), i % 2 == 0 ? SOUL_SILVER : JADE_WHITE,
                                0.22F, 18 + rand.nextInt(8), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.88F,
                                mid.x + jitter(rand, Math.min(r * 0.65, 16.0)),
                                origin.y + 10.0 + rand.nextDouble() * 14.0,
                                mid.z + jitter(rand, Math.min(r * 0.35, 8.0)),
                                jitter(rand, 0.04), -0.04 - rand.nextDouble() * 0.04, jitter(rand, 0.04));
                    } else if (band == 1) {
                        Vec3 anchor = (i % 2 == 0) ? origin : dst;
                        spawn(level, PenglaiParticles.SWORD_SPARK.get(), SOUL_VIOLET,
                                0.19F, 12 + rand.nextInt(6), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.88F,
                                anchor.x + jitter(rand, 1.4), anchor.y + 0.8 + rand.nextDouble() * 3.2, anchor.z + jitter(rand, 1.4),
                                jitter(rand, 0.10), jitter(rand, 0.06), jitter(rand, 0.10));
                    } else {
                        double f = rand.nextDouble();
                        spawn(level, PenglaiParticles.RUNE_WISP.get(), SOUL_SILVER,
                                0.22F, 22, PenglaiVfxParticleOptions.MODE_CONVERGE, 0.82F,
                                origin.x + (dst.x - origin.x) * f + jitter(rand, 0.8),
                                origin.y + 0.9 + (dst.y - origin.y) * f + jitter(rand, 1.2),
                                origin.z + (dst.z - origin.z) * f + jitter(rand, 0.8),
                                jitter(rand, 0.02), 0.025, jitter(rand, 0.02));
                    }
                }
            }
            case "XUSHEN_CHAIN" -> {
                Vec3 span = dst.subtract(origin);
                for (int i = 0; i < budget; i++) {
                    if (i % 3 == 0) {
                        double f = rand.nextDouble();
                        double px = origin.x + span.x * f + jitter(rand, 0.25);
                        double py = origin.y + 0.9 + span.y * f + jitter(rand, 0.3);
                        double pz = origin.z + span.z * f + jitter(rand, 0.25);
                        spawn(level, PenglaiParticles.RUNE_WISP.get(), i % 2 == 0 ? SOUL_VIOLET : SOUL_SILVER,
                                0.20F, 24 + rand.nextInt(8), PenglaiVfxParticleOptions.MODE_DEFAULT, 0.82F,
                                px, py, pz, jitter(rand, 0.015), 0.02 + rand.nextDouble() * 0.015, jitter(rand, 0.015));
                    } else {
                        Vec3 anchor = (i % 2 == 0) ? origin : dst;
                        double a = rand.nextDouble() * Mth.TWO_PI;
                        double rad = 0.6 + rand.nextDouble() * Math.min(r * 0.55, 2.2);
                        spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), (i % 2 == 0) ? SOUL_VIOLET : SOUL_SILVER,
                                0.15F, 24 + rand.nextInt(10), PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.78F,
                                anchor.x + Math.cos(a) * rad, anchor.y + 0.2 + rand.nextDouble() * 0.9, anchor.z + Math.sin(a) * rad,
                                0.0, 0.025 + rand.nextDouble() * 0.02, 0.0);
                    }
                }
            }
            case "SOLAR_INK_VINE_REALM" -> {
                int red = (pRgb >> 16) & 0xFF;
                int green = (pRgb >> 8) & 0xFF;
                int blue = pRgb & 0xFF;
                ParticleType<PenglaiVfxParticleOptions> accent;
                if (red > 200 && green > 130 && blue < 110) {
                    accent = PenglaiParticles.FLAME_WISP.get();
                } else if (green > red + 30 && green > blue) {
                    accent = PenglaiParticles.LOTUS_PETAL.get();
                } else if (blue > green + 20 && red > 160) {
                    accent = PenglaiParticles.RUNE_WISP.get();
                } else {
                    accent = PenglaiParticles.INK_MIST.get();
                }
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double rad = r * Math.sqrt(rand.nextDouble());
                    boolean useAccent = (i % 2 == 0);
                    spawn(level, useAccent ? accent : PenglaiParticles.SPIRIT_MOTE.get(),
                            useAccent ? pRgb : mixRgb(pRgb, WARM_WHITE, 0.35F),
                            accent == PenglaiParticles.INK_MIST.get() && useAccent ? 0.62F : 0.18F,
                            26 + rand.nextInt(10),
                            PenglaiVfxParticleOptions.MODE_RISE_SPIRAL,
                            accent == PenglaiParticles.INK_MIST.get() && useAccent ? 0.22F : 0.78F,
                            origin.x + Math.cos(a) * rad, origin.y + 0.3 + rand.nextDouble() * 2.0, origin.z + Math.sin(a) * rad,
                            0.0, 0.025 + rand.nextDouble() * 0.03, 0.0);
                }
            }
            default -> {
                for (int i = 0; i < budget; i++) {
                    double a = rand.nextDouble() * Mth.TWO_PI;
                    double rad = r * rand.nextDouble();
                    spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), i % 2 == 0 ? pRgb : JADE_WHITE,
                            0.16F, 22, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.78F,
                            origin.x + Math.cos(a) * rad, origin.y + 0.3 + rand.nextDouble() * 1.2, origin.z + Math.sin(a) * rad,
                            0.0, 0.03, 0.0);
                }
            }
        }
    }

    private static int resolveDesiredCount(String key, int tier, float progress, int ageTicks) {
        return switch (key) {
            case "STAR_RIVER_SANCTUARY" -> 8;
            case "FALLING_STAR_SWORD" -> ((ageTicks == 1) || (progress >= 0.42F && progress <= 0.49F)) ? 6 : 2;
            case "PHOENIX_FLAME_WINGS" -> 7;
            case "STASIS_CHRONO_SPHERE" -> 7;
            case "ARMILLARY_TIME_REVERSAL" -> 7;
            case "CAUSAL_RIFT_SEVER" -> ((progress >= 0.42F && progress <= 0.58F) || (ageTicks % 6 == 0)) ? 8 : 6;
            case "XUSHEN_CHAIN" -> 7;
            case "LIGHTNING_FRACTAL_BOLT" -> (progress < 0.25F && ageTicks <= 2) ? 12 : 6;
            case "SHENHUO_PLUME" -> 4;
            case "TRIBULATION_STORM_DOME" -> 11;
            case "TWELVE_PETAL_JADE_LOTUS" -> 10;
            case "CANGHAI_TIDAL_CURTAIN" -> 13;
            default -> switch (tier) {
                case 0 -> 3;
                case 1 -> 5;
                case 2 -> 8;
                default -> 10;
            };
        };
    }

    public static void handleBurstPayload(S2CVfxBurstPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        int budget = PenglaiParticleBudget.allocateCount(
                payload.x(), payload.y(), payload.z(), payload.count(), level.getGameTime());
        if (budget <= 0) {
            return;
        }
        RandomSource rand = level.random;
        double x = payload.x();
        double y = payload.y();
        double z = payload.z();
        float r = payload.radius();
        int pRgb = payload.primaryRgb();
        int sRgb = payload.secondaryRgb() == 0 ? deriveSecondary(pRgb) : payload.secondaryRgb();

        switch (payload.burstKind()) {
            case S2CVfxBurstPayload.BURST_SWORD_SLASH -> {
                emitRadialBurst(level, rand, PenglaiParticles.SWORD_SPARK.get(), pRgb, JADE_WHITE,
                        x, y, z, r, Math.max(1, budget - 2), 0.14, 0.24, 0.18F, 10, 0.92F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                emitRadialBurst(level, rand, PenglaiParticles.SPIRIT_MOTE.get(), pRgb, pRgb,
                        x, y, z, r * 0.6F, Math.min(2, budget), 0.03, 0.08, 0.15F, 20, 0.75F, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL);
            }
            case S2CVfxBurstPayload.BURST_LIGHTNING_STRIKE -> {
                int sparks = Math.max(1, (budget * 3) / 4);
                emitRadialBurst(level, rand, PenglaiParticles.LIGHTNING_SPARK.get(), pRgb, JADE_WHITE,
                        x, y, z, r * 0.5F, sparks, 0.12, 0.28, 0.24F, 9, 0.95F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                emitRadialBurst(level, rand, PenglaiParticles.INK_MIST.get(), LAVENDER_MIST, pRgb,
                        x, y, z, r * 0.7F, Math.max(1, budget - sparks), 0.03, 0.08, 0.56F, 24, 0.20F, PenglaiVfxParticleOptions.MODE_DEFAULT);
            }
            case S2CVfxBurstPayload.BURST_LOTUS_BLOOM -> {
                int petals = Math.max(1, (budget * 2) / 3);
                emitRadialBurst(level, rand, PenglaiParticles.LOTUS_PETAL.get(), JADE_PETAL_SOFT, JADE_PETAL_WHITE,
                        x, y, z, r * 0.7F, petals, 0.05, 0.14, 0.17F, 34, 0.85F, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL);
                emitRadialBurst(level, rand, PenglaiParticles.SPIRIT_MOTE.get(), JADE_WHITE, pRgb,
                        x, y, z, r * 0.4F, Math.max(1, budget - petals), 0.02, 0.08, 0.16F, 28, 0.80F, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL);
            }
            case S2CVfxBurstPayload.BURST_FROST_SHATTER -> {
                int shards = Math.max(1, (budget * 3) / 4);
                emitRadialBurst(level, rand, PenglaiParticles.FROST_SHARD.get(), pRgb, JADE_WHITE,
                        x, y, z, r * 0.6F, shards, 0.08, 0.22, 0.20F, 24, 0.90F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                emitRadialBurst(level, rand, PenglaiParticles.INK_MIST.get(), mixRgb(pRgb, JADE_WHITE, 0.55F), sRgb,
                        x, y, z, r * 0.8F, Math.max(1, budget - shards), 0.03, 0.07, 0.52F, 24, 0.20F, PenglaiVfxParticleOptions.MODE_DEFAULT);
            }
            case S2CVfxBurstPayload.BURST_FLAME_ERUPT -> {
                int flames = Math.max(1, (budget * 3) / 4);
                emitRadialBurst(level, rand, PenglaiParticles.FLAME_WISP.get(), PHOENIX_CRIMSON, PHOENIX_GOLD,
                        x, y, z, r * 0.6F, flames, 0.06, 0.18, 0.24F, 18, 0.86F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                emitRadialBurst(level, rand, PenglaiParticles.STAR_GLINT.get(), WARM_WHITE, PHOENIX_GOLD,
                        x, y, z, r * 0.7F, Math.max(1, budget - flames), 0.06, 0.16, 0.15F, 16, 0.88F, PenglaiVfxParticleOptions.MODE_DEFAULT);
            }
            case S2CVfxBurstPayload.BURST_WATER_SPLASH -> {
                int drops = Math.max(1, (budget * 3) / 4);
                emitRadialBurst(level, rand, PenglaiParticles.WATER_SPRAY.get(), pRgb, JADE_WHITE,
                        x, y, z, r * 0.7F, drops, 0.08, 0.22, 0.18F, 20, 0.82F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                emitRadialBurst(level, rand, PenglaiParticles.INK_MIST.get(), mixRgb(pRgb, JADE_WHITE, 0.5F), sRgb,
                        x, y, z, r * 0.8F, Math.max(1, budget - drops), 0.03, 0.08, 0.56F, 24, 0.22F, PenglaiVfxParticleOptions.MODE_DEFAULT);
            }
            case S2CVfxBurstPayload.BURST_STAR_BURST -> {
                int stars = Math.max(1, (budget * 2) / 3);
                emitRadialBurst(level, rand, PenglaiParticles.STAR_GLINT.get(), JADE_WHITE, pRgb,
                        x, y, z, r * 0.7F, stars, 0.06, 0.18, 0.18F, 20, 0.90F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                emitRadialBurst(level, rand, PenglaiParticles.SWORD_SPARK.get(), pRgb, JADE_WHITE,
                        x, y, z, r * 0.5F, Math.max(1, budget - stars), 0.10, 0.22, 0.16F, 10, 0.88F, PenglaiVfxParticleOptions.MODE_DEFAULT);
            }
            case S2CVfxBurstPayload.BURST_RUNE_PULSE, S2CVfxBurstPayload.BURST_REFINING_BREAK -> {
                int runes = Math.max(1, Math.min(4, budget / 3));
                emitRadialBurst(level, rand, PenglaiParticles.RUNE_WISP.get(), mixRgb(pRgb, WARM_WHITE, 0.35F), pRgb,
                        x, y, z, r * 0.6F, runes, 0.02, 0.07, 0.24F, 28, 0.86F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                emitRadialBurst(level, rand, PenglaiParticles.SPIRIT_MOTE.get(), pRgb, WARM_WHITE,
                        x, y, z, r * 0.7F, Math.max(1, budget - runes), 0.05, 0.16, 0.16F, 24, 0.80F, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL);
            }
            case S2CVfxBurstPayload.BURST_INK_DISPERSE ->
                    emitRadialBurst(level, rand, PenglaiParticles.INK_MIST.get(), mixRgb(sRgb, JADE_WHITE, 0.3F), pRgb,
                            x, y, z, r * 0.8F, budget, 0.04, 0.10, 0.58F, 26, 0.22F, PenglaiVfxParticleOptions.MODE_DEFAULT);
            case S2CVfxBurstPayload.BURST_RIFT_TEAR -> {
                int sparks = Math.max(1, budget / 2);
                emitRadialBurst(level, rand, PenglaiParticles.SWORD_SPARK.get(), JADE_WHITE, pRgb,
                        x, y, z, r * 0.5F, sparks, 0.12, 0.24, 0.18F, 10, 0.90F, PenglaiVfxParticleOptions.MODE_DEFAULT);
                emitRadialBurst(level, rand, PenglaiParticles.INK_MIST.get(), LAVENDER_MIST, pRgb,
                        x, y, z, r * 0.7F, Math.max(1, budget - sparks), 0.03, 0.08, 0.42F, 22, 0.20F, PenglaiVfxParticleOptions.MODE_CONVERGE);
            }
            default -> emitRadialBurst(level, rand, PenglaiParticles.SPIRIT_MOTE.get(), pRgb, JADE_WHITE,
                    x, y, z, r * 0.5F, budget, 0.05, 0.14, 0.16F, 22, 0.80F, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL);
        }
    }

    public static void emitFormationAmbient(ClientLevel level,
                                            double x, double y, double z,
                                            float radius,
                                            int primaryRgb, int secondaryRgb,
                                            int ageTicks) {
        emitFormationAmbient(level, x, y, z, radius, primaryRgb, secondaryRgb, null, ageTicks);
    }

    public static void emitFormationAmbient(ClientLevel level,
                                            double x, double y, double z,
                                            float radius,
                                            int primaryRgb, int secondaryRgb,
                                            int[][] pillarOffsets,
                                            int ageTicks) {
        if (level == null || (ageTicks & 1) != 0) {
            return;
        }
        int desired = (pillarOffsets != null && pillarOffsets.length > 0) ? 4 : 3;
        int budget = PenglaiParticleBudget.allocateCount(x, y, z, desired, ageTicks);
        if (budget <= 0) {
            return;
        }
        RandomSource rand = level.random;
        int motes = Math.max(1, budget - 1);
        for (int i = 0; i < motes; i++) {
            double a = rand.nextDouble() * Mth.TWO_PI;
            double rad = radius * (0.2 + 0.8 * rand.nextDouble());
            spawn(level, PenglaiParticles.SPIRIT_MOTE.get(),
                    i == 0 ? mixRgb(primaryRgb, JADE_WHITE, 0.3F) : primaryRgb,
                    0.15F, 32 + rand.nextInt(12), PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.78F,
                    x + Math.cos(a) * rad, y + 0.25, z + Math.sin(a) * rad,
                    0.0, 0.025 + rand.nextDouble() * 0.015, 0.0);
        }
        if (budget >= 2) {
            if (pillarOffsets != null && pillarOffsets.length > 0) {
                int idx = Math.floorMod(ageTicks >> 1, pillarOffsets.length);
                int[] off = pillarOffsets[idx];
                spawn(level, PenglaiParticles.RUNE_WISP.get(), mixRgb(primaryRgb, WARM_WHITE, 0.35F),
                        0.21F, 34, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.82F,
                        x + off[0], y + 2.05, z + off[1],
                        0.0, 0.022, 0.0);
            } else {
                double a = rand.nextDouble() * Mth.TWO_PI;
                spawn(level, PenglaiParticles.RUNE_WISP.get(), mixRgb(primaryRgb, WARM_WHITE, 0.35F),
                        0.20F, 32, PenglaiVfxParticleOptions.MODE_DEFAULT, 0.78F,
                        x + Math.cos(a) * radius * 0.8, y + 0.5, z + Math.sin(a) * radius * 0.8,
                        0.0, 0.02, 0.0);
            }
        }
    }

    public static void emitRefiningAmbient(ClientLevel level,
                                           double x, double y, double z,
                                           float radius,
                                           int primaryRgb, int secondaryRgb,
                                           int ageTicks,
                                           boolean warning) {
        emitRefiningAmbient(level, x, y, z, radius, primaryRgb, secondaryRgb, ageTicks, warning ? 2 : 1);
    }

    public static void emitRefiningAmbient(ClientLevel level,
                                           double x, double y, double z,
                                           float radius,
                                           int primaryRgb, int secondaryRgb,
                                           int ageTicks,
                                           int phaseId) {
        if (level == null) {
            return;
        }
        boolean hotPhase = phaseId >= 2;
        int desired = hotPhase ? 5 : 3;
        int budget = PenglaiParticleBudget.allocateCount(x, y, z, desired, ageTicks);
        if (budget <= 0) {
            return;
        }
        RandomSource rand = level.random;
        int flameColor = hotPhase ? 0xE84D1C : primaryRgb;
        int runeColor = hotPhase ? PHOENIX_GOLD : mixRgb(secondaryRgb, WARM_WHITE, 0.4F);
        for (int i = 0; i < budget; i++) {
            double a = ageTicks * 0.22 + i * Mth.TWO_PI / budget;
            if (i % 3 == 0) {
                spawn(level, PenglaiParticles.FLAME_WISP.get(), flameColor,
                        0.21F, 18 + rand.nextInt(8), PenglaiVfxParticleOptions.MODE_SWIRL, hotPhase ? 0.88F : 0.76F,
                        x + Math.cos(a) * radius, y + 0.35 + rand.nextDouble() * 1.5, z + Math.sin(a) * radius,
                        -Math.sin(a) * 0.045, 0.04, Math.cos(a) * 0.045);
            } else if (i % 3 == 1) {
                spawn(level, PenglaiParticles.RUNE_WISP.get(), runeColor,
                        0.20F, 26 + rand.nextInt(8), PenglaiVfxParticleOptions.MODE_SWIRL, 0.80F,
                        x + Math.cos(a) * radius, y + 0.6 + rand.nextDouble() * 1.4, z + Math.sin(a) * radius,
                        -Math.sin(a) * 0.03, 0.028, Math.cos(a) * 0.03);
            } else {
                // 炉心暖金微尘
                spawn(level, PenglaiParticles.SPIRIT_MOTE.get(), hotPhase ? PHOENIX_GOLD : ANTIQUE_GOLD,
                        0.15F, 22 + rand.nextInt(8), PenglaiVfxParticleOptions.MODE_RISE_SPIRAL, 0.80F,
                        x + jitter(rand, 0.55), y + 0.9 + rand.nextDouble() * 0.9, z + jitter(rand, 0.55),
                        jitter(rand, 0.015), 0.032, jitter(rand, 0.015));
            }
        }
    }

    public static void emitTribulationStrike(ClientLevel level,
                                             double x, double y, double z,
                                             float radius,
                                             int primaryRgb, int secondaryRgb,
                                             boolean isWarning,
                                             boolean enhanced,
                                             int ageTicks) {
        emitTribulationStrike(level, x, y, z, radius, primaryRgb, secondaryRgb, isWarning, enhanced, ageTicks, 0.25F);
    }

    public static void emitTribulationStrike(ClientLevel level,
                                             double x, double y, double z,
                                             float radius,
                                             int primaryRgb, int secondaryRgb,
                                             boolean isWarning,
                                             boolean enhanced,
                                             int ageTicks,
                                             float progress) {
        if (level == null || progress >= 0.82F) {
            return;
        }
        RandomSource rand = level.random;
        if (isWarning) {
            if ((ageTicks & 1) != 0) {
                return;
            }
            int budget = PenglaiParticleBudget.allocateCount(x, y, z, 3, ageTicks);
            for (int i = 0; i < budget; i++) {
                double a = rand.nextDouble() * Mth.TWO_PI;
                boolean rune = (i == 0);
                spawn(level, rune ? PenglaiParticles.RUNE_WISP.get() : PenglaiParticles.LIGHTNING_SPARK.get(),
                        rune ? ANTIQUE_GOLD : primaryRgb,
                        rune ? 0.22F : 0.17F, rune ? 20 : 9,
                        PenglaiVfxParticleOptions.MODE_CONVERGE, 0.84F,
                        x + Math.cos(a) * radius, y + 0.2, z + Math.sin(a) * radius,
                        -Math.cos(a) * 0.045, 0.03, -Math.sin(a) * 0.045);
            }
            return;
        }

        boolean initialBurst = ageTicks <= 2;
        int desired = initialBurst ? (enhanced ? 32 : 24) : (progress > 0.70F ? 3 : (enhanced ? 9 : 7));
        int budget = PenglaiParticleBudget.allocateCount(x, y, z, desired, ageTicks);
        if (budget <= 0) {
            return;
        }
        int sparks = Math.max(1, (budget * 2) / 3);
        int runes = Math.max(1, budget / 5);
        int mist = Math.max(0, budget - sparks - runes);
        emitRadialBurst(level, rand, PenglaiParticles.LIGHTNING_SPARK.get(),
                enhanced ? mixRgb(primaryRgb, WARM_WHITE, 0.3F) : primaryRgb, JADE_WHITE,
                x, y + 0.35, z, radius * 0.55F, sparks, 0.14, enhanced ? 0.34 : 0.28,
                enhanced ? 0.28F : 0.22F, 14, 0.95F, PenglaiVfxParticleOptions.MODE_DEFAULT);
        emitRadialBurst(level, rand, PenglaiParticles.RUNE_WISP.get(),
                enhanced ? ANTIQUE_GOLD_LIGHT : primaryRgb, JADE_WHITE,
                x, y + 0.8, z, radius * 0.65F, runes, 0.03, 0.10,
                0.22F, 22, 0.86F, PenglaiVfxParticleOptions.MODE_RISE_SPIRAL);
        if (mist > 0) {
            emitRadialBurst(level, rand, PenglaiParticles.INK_MIST.get(), LAVENDER_MIST, mixRgb(secondaryRgb, JADE_WHITE, 0.35F),
                    x, y + 0.18, z, radius * 0.75F, mist,
                    0.04, 0.09, enhanced ? 0.72F : 0.58F, 26, 0.22F, PenglaiVfxParticleOptions.MODE_DEFAULT);
        }
    }

    private static void emitArcSparks(ClientLevel level, RandomSource rand,
                                      Vec3 origin, Vec3 dst, float radius,
                                      int primaryRgb, int count) {
        Vec3 forward = dst.subtract(origin);
        double yaw = forward.lengthSqr() > 1.0E-4 ? Math.atan2(forward.z, forward.x) : rand.nextDouble() * Mth.TWO_PI;
        for (int i = 0; i < count; i++) {
            double spread = (rand.nextDouble() - 0.5) * 2.0;
            double a = yaw + spread;
            double speed = 0.09 + rand.nextDouble() * 0.14;
            spawn(level, PenglaiParticles.SWORD_SPARK.get(), i % 2 == 0 ? JADE_WHITE : primaryRgb,
                    0.18F + rand.nextFloat() * 0.08F, 8 + rand.nextInt(5),
                    PenglaiVfxParticleOptions.MODE_DEFAULT, 0.92F,
                    origin.x + Math.cos(a) * radius * 0.75, origin.y + 0.5 + jitter(rand, 0.3), origin.z + Math.sin(a) * radius * 0.75,
                    Math.cos(a) * speed, jitter(rand, 0.04), Math.sin(a) * speed);
        }
    }

    private static void emitRadialBurst(ClientLevel level, RandomSource rand,
                                        ParticleType<PenglaiVfxParticleOptions> type,
                                        int colorA, int colorB,
                                        double x, double y, double z, float radius,
                                        int count, double minSpeed, double maxSpeed,
                                        float size, int life, float alpha, int mode) {
        for (int i = 0; i < count; i++) {
            double a = (i + rand.nextDouble() * 0.7) * Mth.TWO_PI / Math.max(1, count);
            double elev = (rand.nextDouble() - 0.2) * 0.9;
            double speed = Mth.lerp(rand.nextDouble(), minSpeed, maxSpeed);
            double px = x + Math.cos(a) * radius * rand.nextDouble();
            double py = y + jitter(rand, Math.min(radius * 0.35, 0.8));
            double pz = z + Math.sin(a) * radius * rand.nextDouble();
            int rgb = (i & 1) == 0 ? colorA : colorB;
            spawn(level, type, rgb, size * (0.8F + rand.nextFloat() * 0.45F),
                    Math.max(4, life + rand.nextInt(Math.max(2, life / 3))),
                    mode, alpha, px, py, pz,
                    Math.cos(a) * speed, elev * speed + 0.03, Math.sin(a) * speed);
        }
    }

    private static void spawn(ClientLevel level,
                              ParticleType<PenglaiVfxParticleOptions> type,
                              int rgb, float scale, int lifetime, int mode, float alpha,
                              double x, double y, double z,
                              double xd, double yd, double zd) {
        PenglaiVfxParticleOptions options = PenglaiVfxParticleOptions.of(type, rgb, scale, lifetime, mode, alpha);
        // 绕过原版 LevelRenderer 32 格距离静默丢弃，统一交由 PenglaiParticleBudget(128m LOD / 380 软帽) 管控
        level.addAlwaysVisibleParticle(options, true, x, y, z, xd, yd, zd);
    }

    private static double jitter(RandomSource rand, double amp) {
        return (rand.nextDouble() - 0.5) * 2.0 * amp;
    }

    private static int deriveSecondary(int rgb) {
        int r = (int) (((rgb >> 16) & 0xFF) * 0.42F);
        int g = (int) (((rgb >> 8) & 0xFF) * 0.45F);
        int b = (int) ((rgb & 0xFF) * 0.52F);
        return (r << 16) | (g << 8) | b;
    }

    private static int mixRgb(int a, int b, float t) {
        float k = Mth.clamp(t, 0.0F, 1.0F);
        int ar = (a >> 16) & 0xFF;
        int ag = (a >> 8) & 0xFF;
        int ab = a & 0xFF;
        int br = (b >> 16) & 0xFF;
        int bg = (b >> 8) & 0xFF;
        int bb = b & 0xFF;
        int r = Mth.clamp(Math.round(Mth.lerp(k, ar, br)), 0, 255);
        int g = Mth.clamp(Math.round(Mth.lerp(k, ag, bg)), 0, 255);
        int bl = Mth.clamp(Math.round(Mth.lerp(k, ab, bb)), 0, 255);
        return (r << 16) | (g << 8) | bl;
    }
}
