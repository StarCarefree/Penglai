package cn.star.penglai.client.renderer.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class TerrainConformMesh {
    public enum UvMode {
        TILED_SURFACE,
        RADIAL_DISC,
        POLAR_RING
    }

    private static final int MAX_CACHE_ENTRIES = 16;
    private static final long CACHE_TTL_TICKS = 40L;
    private static final float MAX_CLIFF_DROP = 2.5F;
    private static final int SCAN_UP = 4;
    private static final int SCAN_DOWN = 6;
    private static final float WATER_LIFT = 0.04F;
    private static final float SOLID_LIFT = 0.045F;

    private static final ThreadLocal<BlockPos.MutableBlockPos> MUT_POS =
            ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    private static final class CacheKey {
        final long centerPosLong;
        final int radiusBucket;
        final int step;

        CacheKey(long centerPosLong, int radiusBucket, int step) {
            this.centerPosLong = centerPosLong;
            this.radiusBucket = radiusBucket;
            this.step = step;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CacheKey k)) return false;
            return centerPosLong == k.centerPosLong && radiusBucket == k.radiusBucket && step == k.step;
        }

        @Override
        public int hashCode() {
            int h = Long.hashCode(centerPosLong);
            h = 31 * h + radiusBucket;
            h = 31 * h + step;
            return h;
        }
    }

    private static final class PatchData {
        final int gridSize;
        final int halfExtent;
        final int step;
        final double originY;
        final float[] relHeights;
        final long createdTick;

        PatchData(int gridSize, int halfExtent, int step, double originY, float[] relHeights, long createdTick) {
            this.gridSize = gridSize;
            this.halfExtent = halfExtent;
            this.step = step;
            this.originY = originY;
            this.relHeights = relHeights;
            this.createdTick = createdTick;
        }
    }

    private static final LinkedHashMap<CacheKey, PatchData> PATCH_CACHE =
            new LinkedHashMap<>(MAX_CACHE_ENTRIES + 4, 0.75F, true);

    private TerrainConformMesh() {
    }

    public static void renderConformingOverlay(ClientLevel level,
                                               PoseStack ps,
                                               VertexConsumer vc,
                                               double centerX,
                                               double centerY,
                                               double centerZ,
                                               float radius,
                                               int argb,
                                               float uvScale,
                                               float timeScroll,
                                               boolean ringOnly,
                                               float innerRadiusRatio) {
        renderConformingOverlay(level, ps, vc, centerX, centerY, centerZ, radius, argb, uvScale, timeScroll,
                ringOnly ? UvMode.POLAR_RING : UvMode.TILED_SURFACE, innerRadiusRatio);
    }

    // 约定：调用前 PoseStack 原点已平移至 (centerX, centerY, centerZ) - cameraPos
    public static void renderConformingOverlay(ClientLevel level,
                                               PoseStack ps,
                                               VertexConsumer vc,
                                               double centerX,
                                               double centerY,
                                               double centerZ,
                                               float radius,
                                               int argb,
                                               float uvScale,
                                               float timeScroll,
                                               UvMode uvMode,
                                               float innerRadiusRatio) {
        if (level == null || ps == null || vc == null || radius <= 0.25F) {
            return;
        }
        int baseAlpha = (argb >>> 24) & 0xFF;
        if (baseAlpha <= 1) {
            return;
        }
        UvMode mode = uvMode != null ? uvMode : UvMode.TILED_SURFACE;
        boolean ringOnly = mode == UvMode.POLAR_RING;
        int red = (argb >>> 16) & 0xFF;
        int green = (argb >>> 8) & 0xFF;
        int blue = argb & 0xFF;

        int step = radius <= 12.0F ? 1 : 2;
        int radiusBucket = Mth.clamp(Mth.ceil(radius), 1, 38);
        int baseX = Mth.floor(centerX);
        int baseY = Mth.floor(centerY);
        int baseZ = Mth.floor(centerZ);
        double fracX = centerX - baseX;
        double fracZ = centerZ - baseZ;

        PatchData patch = getOrBakePatch(level, baseX, baseY, baseZ, centerY, radiusBucket, step);
        float[] heights = patch.relHeights;
        int g = patch.gridSize;
        int half = patch.halfExtent;
        int st = patch.step;
        float invR = 1.0F / radius;
        float innerR = ringOnly ? Mth.clamp(innerRadiusRatio, 0.0F, 0.94F) : 0.0F;
        float radialSpan = Math.max(0.05F, 1.0F - innerR);
        float safeUvScale = uvScale <= 0.0F ? 1.0F : uvScale;
        float cosS = Mth.cos(timeScroll);
        float sinS = Mth.sin(timeScroll);
        float polarRepeat = Math.max(4, Math.round(radius * 0.45F)) * safeUvScale;

        PoseStack.Pose pose = ps.last();

        for (int gz = 0; gz < g - 1; gz++) {
            float lz0 = (gz * st - half) - (float) fracZ;
            float lz1 = lz0 + st;
            float cz = (lz0 + lz1) * 0.5F;
            for (int gx = 0; gx < g - 1; gx++) {
                float lx0 = (gx * st - half) - (float) fracX;
                float lx1 = lx0 + st;
                float cx = (lx0 + lx1) * 0.5F;

                float distC = Mth.sqrt(cx * cx + cz * cz);
                float nrC = distC * invR;
                if (nrC > 1.04F) {
                    continue;
                }
                if (ringOnly && nrC < innerR - 0.12F) {
                    continue;
                }

                int idx00 = gz * g + gx;
                float h00 = heights[idx00];
                float h10 = heights[idx00 + 1];
                float h01 = heights[idx00 + g];
                float h11 = heights[idx00 + g + 1];
                if (Float.isNaN(h00) || Float.isNaN(h10) || Float.isNaN(h01) || Float.isNaN(h11)) {
                    continue;
                }

                float minH = Math.min(Math.min(h00, h10), Math.min(h01, h11));
                float maxH = Math.max(Math.max(h00, h10), Math.max(h01, h11));
                if (maxH - minH > MAX_CLIFF_DROP) {
                    continue;
                }

                float a00 = vertexAlpha(lx0, lz0, invR, ringOnly, innerR, baseAlpha);
                float a10 = vertexAlpha(lx1, lz0, invR, ringOnly, innerR, baseAlpha);
                float a11 = vertexAlpha(lx1, lz1, invR, ringOnly, innerR, baseAlpha);
                float a01 = vertexAlpha(lx0, lz1, invR, ringOnly, innerR, baseAlpha);
                if (a00 <= 0.5F && a10 <= 0.5F && a11 <= 0.5F && a01 <= 0.5F) {
                    continue;
                }

                float u00, v00, u10, v10, u11, v11, u01, v01;
                switch (mode) {
                    case RADIAL_DISC -> {
                        float invD = 0.5F * invR * safeUvScale;
                        u00 = 0.5F + (lx0 * cosS - lz0 * sinS) * invD;
                        v00 = 0.5F + (lx0 * sinS + lz0 * cosS) * invD;
                        u10 = 0.5F + (lx1 * cosS - lz0 * sinS) * invD;
                        v10 = 0.5F + (lx1 * sinS + lz0 * cosS) * invD;
                        u11 = 0.5F + (lx1 * cosS - lz1 * sinS) * invD;
                        v11 = 0.5F + (lx1 * sinS + lz1 * cosS) * invD;
                        u01 = 0.5F + (lx0 * cosS - lz1 * sinS) * invD;
                        v01 = 0.5F + (lx0 * sinS + lz1 * cosS) * invD;
                    }
                    case POLAR_RING -> {
                        u00 = polarU(lx0, lz0, polarRepeat, timeScroll);
                        u10 = unwrapU(u00, polarU(lx1, lz0, polarRepeat, timeScroll), polarRepeat);
                        u11 = unwrapU(u00, polarU(lx1, lz1, polarRepeat, timeScroll), polarRepeat);
                        u01 = unwrapU(u00, polarU(lx0, lz1, polarRepeat, timeScroll), polarRepeat);
                        v00 = Mth.clamp((Mth.sqrt(lx0 * lx0 + lz0 * lz0) * invR - innerR) / radialSpan, 0.0F, 1.0F);
                        v10 = Mth.clamp((Mth.sqrt(lx1 * lx1 + lz0 * lz0) * invR - innerR) / radialSpan, 0.0F, 1.0F);
                        v11 = Mth.clamp((Mth.sqrt(lx1 * lx1 + lz1 * lz1) * invR - innerR) / radialSpan, 0.0F, 1.0F);
                        v01 = Mth.clamp((Mth.sqrt(lx0 * lx0 + lz1 * lz1) * invR - innerR) / radialSpan, 0.0F, 1.0F);
                    }
                    default -> {
                        float scale = safeUvScale * 0.25F;
                        u00 = (baseX + gx * st - half) * scale + timeScroll;
                        v00 = (baseZ + gz * st - half) * scale + timeScroll;
                        u10 = (baseX + (gx + 1) * st - half) * scale + timeScroll;
                        v10 = v00;
                        u11 = u10;
                        v11 = (baseZ + (gz + 1) * st - half) * scale + timeScroll;
                        u01 = u00;
                        v01 = v11;
                    }
                }

                putVert(vc, pose, lx0, h00, lz0, red, green, blue, (int) a00, u00, v00);
                putVert(vc, pose, lx0, h01, lz1, red, green, blue, (int) a01, u01, v01);
                putVert(vc, pose, lx1, h11, lz1, red, green, blue, (int) a11, u11, v11);
                putVert(vc, pose, lx1, h10, lz0, red, green, blue, (int) a10, u10, v10);
            }
        }
    }

    // 约定：调用前 PoseStack 原点已平移至 (x0, y0, z0) - cameraPos
    public static void renderConformingLineStrip(ClientLevel level,
                                                 PoseStack ps,
                                                 VertexConsumer vc,
                                                 double x0, double y0, double z0,
                                                 double x1, double y1, double z1,
                                                 float halfWidth,
                                                 int argb,
                                                 float timeScroll) {
        if (level == null || ps == null || vc == null || halfWidth <= 0.05F) {
            return;
        }
        int baseAlpha = (argb >>> 24) & 0xFF;
        if (baseAlpha <= 1) {
            return;
        }
        double dx = x1 - x0;
        double dz = z1 - z0;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.4) {
            return;
        }
        int red = (argb >>> 16) & 0xFF;
        int green = (argb >>> 8) & 0xFF;
        int blue = argb & 0xFF;

        float nx = (float) (-dz / len) * halfWidth;
        float nz = (float) (dx / len) * halfWidth;
        int steps = Mth.clamp(Mth.ceil((float) (len / 0.8)), 2, 48);
        int minBuildY = level.getMinBuildHeight();
        int maxBuildY = level.getMaxBuildHeight() - 1;
        BlockPos.MutableBlockPos mut = MUT_POS.get();
        PoseStack.Pose pose = ps.last();

        float prevLx = 0.0F, prevLz = 0.0F, prevLy = Float.NaN;
        int prevAlpha = 0;

        for (int i = 0; i <= steps; i++) {
            float t = (float) i / steps;
            double wx = Mth.lerp(t, x0, x1);
            double wz = Mth.lerp(t, z0, z1);
            double refY = Mth.lerp(t, y0, y1);
            LevelChunk chunk = level.getChunkSource().getChunkNow(Mth.floor(wx) >> 4, Mth.floor(wz) >> 4);
            float wy = chunk == null ? Float.NaN
                    : sampleColumnY(level, chunk, Mth.floor(wx), Mth.floor(wz), Mth.floor(refY), minBuildY, maxBuildY, mut);
            float ly = Float.isNaN(wy) ? (float) (refY - y0 + 0.05) : (float) (wy - y0 + 0.01F);
            float lx = (float) (wx - x0);
            float lz = (float) (wz - z0);
            float endFade = Mth.sin(t * Mth.PI);
            int curAlpha = (int) (baseAlpha * (0.25F + 0.75F * endFade));

            if (i > 0 && !Float.isNaN(prevLy) && Math.abs(ly - prevLy) <= MAX_CLIFF_DROP) {
                float u0 = (i - 1) * 0.25F + timeScroll;
                float u1 = i * 0.25F + timeScroll;
                putVert(vc, pose, prevLx - nx, prevLy, prevLz - nz, red, green, blue, prevAlpha, u0, 0.0F);
                putVert(vc, pose, prevLx + nx, prevLy, prevLz + nz, red, green, blue, prevAlpha, u0, 1.0F);
                putVert(vc, pose, lx + nx, ly, lz + nz, red, green, blue, curAlpha, u1, 1.0F);
                putVert(vc, pose, lx - nx, ly, lz - nz, red, green, blue, curAlpha, u1, 0.0F);
            }
            prevLx = lx;
            prevLz = lz;
            prevLy = ly;
            prevAlpha = curAlpha;
        }
    }

    private static float polarU(float lx, float lz, float repeat, float scroll) {
        double angle = Math.atan2(lz, lx);
        return (float) ((angle / Mth.TWO_PI + 0.5) * repeat) + scroll;
    }

    // 防止 ±π 接缝处 4 顶点 U 突变造成反向一整圈拉伸贴图
    private static float unwrapU(float refU, float u, float repeat) {
        float half = repeat * 0.5F;
        float diff = u - refU;
        if (diff > half) {
            return u - repeat;
        }
        if (diff < -half) {
            return u + repeat;
        }
        return u;
    }

    private static float vertexAlpha(float lx, float lz, float invR,
                                     boolean ringOnly, float innerR, int baseAlpha) {
        float nr = Mth.sqrt(lx * lx + lz * lz) * invR;
        if (nr >= 1.0F) {
            return 0.0F;
        }
        float outerFade = ringOnly
                ? smoothFade(1.0F, 0.84F, nr)
                : smoothFade(1.0F, 0.65F, nr);
        float innerFade = ringOnly ? smoothFade(innerR - 0.02F, innerR + 0.08F, nr) : 1.0F;
        return baseAlpha * outerFade * innerFade;
    }

    private static float smoothFade(float edge0, float edge1, float x) {
        float t = Mth.clamp((x - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static void putVert(VertexConsumer vc, PoseStack.Pose pose,
                                float x, float y, float z,
                                int r, int g, int b, int a,
                                float u, float v) {
        vc.addVertex(pose, x, y, z)
                .setColor(r, g, b, Mth.clamp(a, 0, 255))
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static PatchData getOrBakePatch(ClientLevel level,
                                            int baseX, int baseY, int baseZ,
                                            double centerY,
                                            int radiusBucket, int step) {
        long gameTime = level.getGameTime();
        long posKey = BlockPos.asLong(baseX, baseY, baseZ);
        CacheKey key = new CacheKey(posKey, radiusBucket, step);
        PatchData cached = PATCH_CACHE.get(key);
        if (cached != null && gameTime - cached.createdTick <= CACHE_TTL_TICKS) {
            return cached;
        }
        if (PATCH_CACHE.size() >= MAX_CACHE_ENTRIES) {
            Iterator<Map.Entry<CacheKey, PatchData>> it = PATCH_CACHE.entrySet().iterator();
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        }
        PatchData baked = bakePatch(level, baseX, baseY, baseZ, centerY, radiusBucket, step, gameTime);
        PATCH_CACHE.put(key, baked);
        return baked;
    }

    private static PatchData bakePatch(ClientLevel level,
                                       int baseX, int baseY, int baseZ,
                                       double centerY,
                                       int radiusBucket, int step,
                                       long gameTime) {
        int halfExtent = ((radiusBucket + step - 1) / step) * step;
        int gridSize = (halfExtent * 2) / step + 1;
        float[] heights = new float[gridSize * gridSize];

        int minCx = (baseX - halfExtent) >> 4;
        int maxCx = (baseX + halfExtent) >> 4;
        int minCz = (baseZ - halfExtent) >> 4;
        int maxCz = (baseZ + halfExtent) >> 4;
        int spanX = maxCx - minCx + 1;
        int spanZ = maxCz - minCz + 1;
        LevelChunk[] chunks = new LevelChunk[spanX * spanZ];
        for (int cz = minCz; cz <= maxCz; cz++) {
            for (int cx = minCx; cx <= maxCx; cx++) {
                chunks[(cz - minCz) * spanX + (cx - minCx)] = level.getChunkSource().getChunkNow(cx, cz);
            }
        }

        BlockPos.MutableBlockPos mut = MUT_POS.get();
        int minBuildY = level.getMinBuildHeight();
        int maxBuildY = level.getMaxBuildHeight() - 1;

        for (int gz = 0; gz < gridSize; gz++) {
            int wz = baseZ + gz * step - halfExtent;
            int chunkZ = (wz >> 4) - minCz;
            for (int gx = 0; gx < gridSize; gx++) {
                int wx = baseX + gx * step - halfExtent;
                int chunkX = (wx >> 4) - minCx;
                LevelChunk chunk = chunks[chunkZ * spanX + chunkX];
                if (chunk == null) {
                    heights[gz * gridSize + gx] = Float.NaN;
                    continue;
                }
                float wy = sampleColumnY(level, chunk, wx, wz, baseY, minBuildY, maxBuildY, mut);
                heights[gz * gridSize + gx] = Float.isNaN(wy) ? Float.NaN : (float) (wy - centerY);
            }
        }
        return new PatchData(gridSize, halfExtent, step, centerY, heights, gameTime);
    }

    private static float sampleColumnY(ClientLevel level, LevelChunk chunk,
                                       int wx, int wz, int refY,
                                       int minBuildY, int maxBuildY,
                                       BlockPos.MutableBlockPos mut) {
        int lx = wx & 15;
        int lz = wz & 15;
        // 客户端区块仅同步 MOTION_BLOCKING / WORLD_SURFACE
        int hmY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, lx, lz);
        int topY = Math.min(maxBuildY, Math.max(refY + SCAN_UP, Math.min(hmY + 1, refY + SCAN_UP + 2)));
        int botY = Math.max(minBuildY, refY - SCAN_DOWN);

        for (int y = topY; y >= botY; y--) {
            mut.set(wx, y, wz);
            BlockState state = chunk.getBlockState(mut);
            if (state.isAir() || state.getBlock() instanceof LeavesBlock || state.is(Blocks.SHORT_GRASS)
                    || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)) {
                continue;
            }
            FluidState fluid = state.getFluidState();
            if (!fluid.isEmpty()) {
                return y + fluid.getHeight(level, mut) + WATER_LIFT;
            }
            if (state.canBeReplaced()) {
                continue;
            }
            VoxelShape shape = state.getCollisionShape(level, mut);
            if (!shape.isEmpty()) {
                return y + (float) shape.max(Direction.Axis.Y) + SOLID_LIFT;
            }
        }
        return Float.NaN;
    }

    public static void clearCache() {
        PATCH_CACHE.clear();
    }
}
