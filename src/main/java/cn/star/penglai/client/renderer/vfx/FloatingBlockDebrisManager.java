package cn.star.penglai.client.renderer.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.Random;

public final class FloatingBlockDebrisManager {
    public enum MotionMode {
        EXPLOSIVE_ARC,
        GRAVITY_SUSPEND,
        ORBITAL_VORTEX,
        TIME_REWIND
    }

    private static final int MAX_DEBRIS = 96;
    private static final float GRAVITY = 0.045F;
    private static final RenderType BLOCK_CUTOUT_TYPE = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);

    private static final class DebrisSlot {
        boolean active;
        MotionMode mode = MotionMode.EXPLOSIVE_ARC;
        int age;
        int maxAge;
        double x, y, z;
        double prevX, prevY, prevZ;
        double originX, originY, originZ;
        double centerX, centerY, centerZ;
        double vx, vy, vz;
        float size;
        float rotX, rotY, rotZ;
        float prevRotX, prevRotY, prevRotZ;
        float vRotX, vRotY, vRotZ;
        float u0, u1, v0, v1;
        int r, g, b;
        boolean bounced;
    }

    private static final DebrisSlot[] POOL = initPool();
    private static final Random RNG = new Random(0x50454E47L);
    private static final BlockPos.MutableBlockPos MUT_POS = new BlockPos.MutableBlockPos();
    private static int nextSlotCursor = 0;

    private FloatingBlockDebrisManager() {
    }

    private static DebrisSlot[] initPool() {
        DebrisSlot[] arr = new DebrisSlot[MAX_DEBRIS];
        for (int i = 0; i < MAX_DEBRIS; i++) {
            arr[i] = new DebrisSlot();
        }
        return arr;
    }

    public static void spawnBurst(ClientLevel level,
                                  double cx,
                                  double cy,
                                  double cz,
                                  float radius,
                                  int count,
                                  MotionMode mode,
                                  int durationTicks,
                                  int tintRgb) {
        if (level == null || count <= 0 || durationTicks <= 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        BlockModelShaper shaper = mc.getBlockRenderer().getBlockModelShaper();
        var blockColors = mc.getBlockColors();
        int clampedCount = Math.min(count, 40);
        float safeR = Math.max(1.0F, radius);
        int tintR = tintRgb != 0 ? (tintRgb >>> 16) & 0xFF : 255;
        int tintG = tintRgb != 0 ? (tintRgb >>> 8) & 0xFF : 255;
        int tintB = tintRgb != 0 ? tintRgb & 0xFF : 255;
        float tintMix = tintRgb != 0 ? 0.14F : 0.0F;

        for (int i = 0; i < clampedCount; i++) {
            double ang = RNG.nextDouble() * Mth.TWO_PI;
            double dist = Math.sqrt(RNG.nextDouble()) * safeR;
            int bx = Mth.floor(cx + Math.cos(ang) * dist);
            int bz = Mth.floor(cz + Math.sin(ang) * dist);
            int by = findSurfaceBlockY(level, bx, Mth.floor(cy), bz);
            if (by == Integer.MIN_VALUE) {
                continue;
            }
            MUT_POS.set(bx, by, bz);
            BlockState state = level.getBlockState(MUT_POS);
            if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) {
                continue;
            }
            TextureAtlasSprite sprite = shaper.getTexture(state, level, MUT_POS);
            if (sprite == null) {
                continue;
            }
            int col = blockColors.getColor(state, level, MUT_POS, 0);
            int cr = col >= 0 ? (col >>> 16) & 0xFF : 255;
            int cg = col >= 0 ? (col >>> 8) & 0xFF : 255;
            int cb = col >= 0 ? col & 0xFF : 255;

            DebrisSlot slot = acquireSlot();
            slot.active = true;
            slot.mode = mode != null ? mode : MotionMode.EXPLOSIVE_ARC;
            slot.age = 0;
            slot.maxAge = durationTicks + RNG.nextInt(Math.max(4, durationTicks / 4));
            slot.originX = bx + 0.5;
            slot.originY = by + 0.65;
            slot.originZ = bz + 0.5;
            slot.centerX = cx;
            slot.centerY = cy;
            slot.centerZ = cz;
            slot.u0 = sprite.getU0();
            slot.u1 = sprite.getU1();
            slot.v0 = sprite.getV0();
            slot.v1 = sprite.getV1();
            slot.r = (int) Mth.lerp(tintMix, cr, tintR);
            slot.g = (int) Mth.lerp(tintMix, cg, tintG);
            slot.b = (int) Mth.lerp(tintMix, cb, tintB);
            slot.bounced = false;

            slot.rotX = RNG.nextFloat() * 360.0F;
            slot.rotY = RNG.nextFloat() * 360.0F;
            slot.rotZ = RNG.nextFloat() * 360.0F;
            slot.prevRotX = slot.rotX;
            slot.prevRotY = slot.rotY;
            slot.prevRotZ = slot.rotZ;

            switch (slot.mode) {
                case EXPLOSIVE_ARC -> {
                    slot.x = slot.originX;
                    slot.y = slot.originY;
                    slot.z = slot.originZ;
                    double speed = 0.14 + RNG.nextDouble() * 0.24;
                    slot.vx = Math.cos(ang) * speed;
                    slot.vy = 0.28 + RNG.nextDouble() * 0.34;
                    slot.vz = Math.sin(ang) * speed;
                    slot.size = 0.28F + RNG.nextFloat() * 0.22F;
                    slot.vRotX = (RNG.nextFloat() - 0.5F) * 18.0F;
                    slot.vRotY = (RNG.nextFloat() - 0.5F) * 18.0F;
                    slot.vRotZ = (RNG.nextFloat() - 0.5F) * 18.0F;
                }
                case GRAVITY_SUSPEND -> {
                    slot.x = slot.originX;
                    slot.y = slot.originY;
                    slot.z = slot.originZ;
                    slot.vx = (RNG.nextDouble() - 0.5) * 0.02;
                    slot.vy = 1.6 + RNG.nextDouble() * 5.8; // 存储目标抬升高度
                    slot.vz = (RNG.nextDouble() - 0.5) * 0.02;
                    slot.size = 0.38F + RNG.nextFloat() * 0.30F;
                    slot.vRotX = (RNG.nextFloat() - 0.5F) * 2.4F;
                    slot.vRotY = (RNG.nextFloat() - 0.5F) * 3.0F;
                    slot.vRotZ = (RNG.nextFloat() - 0.5F) * 2.0F;
                }
                case ORBITAL_VORTEX -> {
                    slot.x = slot.originX;
                    slot.y = slot.originY;
                    slot.z = slot.originZ;
                    slot.vx = ang;
                    slot.vy = Math.max(1.5, dist);
                    slot.vz = 0.07 + RNG.nextDouble() * 0.06;
                    slot.size = 0.32F + RNG.nextFloat() * 0.26F;
                    slot.vRotX = (RNG.nextFloat() - 0.5F) * 12.0F;
                    slot.vRotY = (RNG.nextFloat() - 0.5F) * 14.0F;
                    slot.vRotZ = (RNG.nextFloat() - 0.5F) * 10.0F;
                }
                case TIME_REWIND -> {
                    double lift = 2.0 + RNG.nextDouble() * 5.0;
                    slot.x = slot.originX + Math.cos(ang) * (1.2 + RNG.nextDouble() * 2.4);
                    slot.y = slot.originY + lift;
                    slot.z = slot.originZ + Math.sin(ang) * (1.2 + RNG.nextDouble() * 2.4);
                    slot.vx = slot.x;
                    slot.vy = slot.y;
                    slot.vz = slot.z;
                    slot.size = 0.34F + RNG.nextFloat() * 0.26F;
                    slot.vRotX = -10.0F + RNG.nextFloat() * 20.0F;
                    slot.vRotY = -12.0F + RNG.nextFloat() * 24.0F;
                    slot.vRotZ = -8.0F + RNG.nextFloat() * 16.0F;
                }
            }
            slot.prevX = slot.x;
            slot.prevY = slot.y;
            slot.prevZ = slot.z;
        }
    }

    public static int activeCount() {
        int c = 0;
        for (int i = 0; i < MAX_DEBRIS; i++) {
            if (POOL[i].active) {
                c++;
            }
        }
        return c;
    }

    private static int findSurfaceBlockY(ClientLevel level, int bx, int refY, int bz) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(bx >> 4, bz >> 4);
        if (chunk == null) {
            return Integer.MIN_VALUE;
        }
        int minY = Math.max(level.getMinBuildHeight(), refY - 6);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, refY + 4);
        for (int y = maxY; y >= minY; y--) {
            MUT_POS.set(bx, y, bz);
            BlockState state = chunk.getBlockState(MUT_POS);
            if (!state.isAir() && state.getFluidState().isEmpty() && !state.canBeReplaced()) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static DebrisSlot acquireSlot() {
        for (int i = 0; i < MAX_DEBRIS; i++) {
            int idx = (nextSlotCursor + i) % MAX_DEBRIS;
            if (!POOL[idx].active) {
                nextSlotCursor = (idx + 1) % MAX_DEBRIS;
                return POOL[idx];
            }
        }
        int idx = nextSlotCursor;
        nextSlotCursor = (nextSlotCursor + 1) % MAX_DEBRIS;
        return POOL[idx];
    }

    public static void onClientTick() {
        for (int i = 0; i < MAX_DEBRIS; i++) {
            DebrisSlot s = POOL[i];
            if (!s.active) {
                continue;
            }
            s.prevX = s.x;
            s.prevY = s.y;
            s.prevZ = s.z;
            s.prevRotX = s.rotX;
            s.prevRotY = s.rotY;
            s.prevRotZ = s.rotZ;

            s.age++;
            if (s.age >= s.maxAge) {
                s.active = false;
                continue;
            }
            float t = (float) s.age / s.maxAge;
            switch (s.mode) {
                case EXPLOSIVE_ARC -> {
                    s.vy -= GRAVITY;
                    s.x += s.vx;
                    s.y += s.vy;
                    s.z += s.vz;
                    if (s.y < s.originY && !s.bounced) {
                        s.y = s.originY;
                        s.vy = Math.abs(s.vy) * 0.36;
                        s.vx *= 0.6;
                        s.vz *= 0.6;
                        s.bounced = true;
                    }
                    s.rotX += s.vRotX;
                    s.rotY += s.vRotY;
                    s.rotZ += s.vRotZ;
                }
                case GRAVITY_SUSPEND -> {
                    if (t < 0.22F) {
                        float p = t / 0.22F;
                        float ease = 1.0F - (1.0F - p) * (1.0F - p) * (1.0F - p);
                        s.y = s.originY + s.vy * ease;
                    } else if (t < 0.80F) {
                        s.y = s.originY + s.vy + Math.sin(s.age * 0.14 + i) * 0.16;
                        s.x += s.vx * 0.3;
                        s.z += s.vz * 0.3;
                    } else {
                        float drop = (t - 0.80F) / 0.20F;
                        s.y = s.originY + s.vy * (1.0F - drop * drop);
                    }
                    s.rotX += s.vRotX;
                    s.rotY += s.vRotY;
                    s.rotZ += s.vRotZ;
                }
                case ORBITAL_VORTEX -> {
                    s.vx += s.vz;
                    double rad = s.vy * (1.0 + t * 0.45);
                    s.x = s.centerX + Math.cos(s.vx) * rad;
                    s.z = s.centerZ + Math.sin(s.vx) * rad;
                    s.y = s.originY + Math.sin(t * Mth.PI) * (3.5 + (i % 5) * 0.9);
                    s.rotX += s.vRotX;
                    s.rotY += s.vRotY;
                    s.rotZ += s.vRotZ;
                }
                case TIME_REWIND -> {
                    float ease = t * t * (3.0F - 2.0F * t);
                    s.x = Mth.lerp(ease, s.vx, s.originX);
                    s.y = Mth.lerp(ease, s.vy, s.originY) + Math.sin(ease * Mth.PI) * 1.1;
                    s.z = Mth.lerp(ease, s.vz, s.originZ);
                    s.rotX -= s.vRotX * (1.0F - ease * 0.6F);
                    s.rotY -= s.vRotY * (1.0F - ease * 0.6F);
                    s.rotZ -= s.vRotZ * (1.0F - ease * 0.6F);
                }
            }
        }
    }

    public static void onRenderAfterEntities(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        boolean anyActive = false;
        for (int i = 0; i < MAX_DEBRIS; i++) {
            if (POOL[i].active) {
                anyActive = true;
                break;
            }
        }
        if (!anyActive) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        PoseStack ps = event.getPoseStack();
        if (level == null || ps == null) {
            return;
        }
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(BLOCK_CUTOUT_TYPE);

        // 单批合批：全部活跃 3D 真实方块碎片 1 次 draw call
        for (int i = 0; i < MAX_DEBRIS; i++) {
            DebrisSlot s = POOL[i];
            if (!s.active) {
                continue;
            }
            float lifeT = (s.age + pt) / s.maxAge;
            float scale = s.size;
            if (lifeT > 0.80F) {
                scale *= Mth.clamp((1.0F - lifeT) / 0.20F, 0.0F, 1.0F);
            } else if (lifeT < 0.08F) {
                scale *= Mth.clamp(lifeT / 0.08F, 0.0F, 1.0F);
            }
            if (scale <= 0.02F) {
                continue;
            }

            double ix = Mth.lerp(pt, s.prevX, s.x);
            double iy = Mth.lerp(pt, s.prevY, s.y);
            double iz = Mth.lerp(pt, s.prevZ, s.z);
            float rx = Mth.lerp(pt, s.prevRotX, s.rotX);
            float ry = Mth.lerp(pt, s.prevRotY, s.rotY);
            float rz = Mth.lerp(pt, s.prevRotZ, s.rotZ);

            MUT_POS.set(Mth.floor(ix), Mth.floor(iy), Mth.floor(iz));
            if (level.getBlockState(MUT_POS).isSolidRender(level, MUT_POS)) {
                MUT_POS.move(0, 1, 0);
            }
            int rawLight = LevelRenderer.getLightColor(level, MUT_POS);
            int light = LightTexture.pack(
                    Math.max(LightTexture.block(rawLight), 7),
                    Math.max(LightTexture.sky(rawLight), 10));

            ps.pushPose();
            ps.translate(ix - cam.x, iy - cam.y, iz - cam.z);
            ps.mulPose(Axis.YP.rotationDegrees(ry));
            ps.mulPose(Axis.XP.rotationDegrees(rx));
            ps.mulPose(Axis.ZP.rotationDegrees(rz));
            float h = scale * 0.5F;
            emitCube(vc, ps.last(), h, s.u0, s.u1, s.v0, s.v1, s.r, s.g, s.b, light);
            ps.popPose();
        }
        buffers.endBatch(BLOCK_CUTOUT_TYPE);
    }

    private static void emitCube(VertexConsumer vc, PoseStack.Pose pose, float h,
                                 float u0, float u1, float v0, float v1,
                                 int r, int g, int b, int light) {
        // 顶 +Y
        emitQuad(vc, pose, -h, h, -h, -h, h, h, h, h, h, h, h, -h, u0, v0, u0, v1, u1, v1, u1, v0, r, g, b, 1.0F, 0, 1, 0, light);
        // 底 -Y
        emitQuad(vc, pose, -h, -h, h, -h, -h, -h, h, -h, -h, h, -h, h, u0, v0, u0, v1, u1, v1, u1, v0, r, g, b, 0.72F, 0, -1, 0, light);
        // 北 -Z
        emitQuad(vc, pose, h, h, -h, h, -h, -h, -h, -h, -h, -h, h, -h, u0, v0, u0, v1, u1, v1, u1, v0, r, g, b, 0.86F, 0, 0, -1, light);
        // 南 +Z
        emitQuad(vc, pose, -h, h, h, -h, -h, h, h, -h, h, h, h, h, u0, v0, u0, v1, u1, v1, u1, v0, r, g, b, 0.86F, 0, 0, 1, light);
        // 西 -X
        emitQuad(vc, pose, -h, h, -h, -h, -h, -h, -h, -h, h, -h, h, h, u0, v0, u0, v1, u1, v1, u1, v0, r, g, b, 0.78F, -1, 0, 0, light);
        // 东 +X
        emitQuad(vc, pose, h, h, h, h, -h, h, h, -h, -h, h, h, -h, u0, v0, u0, v1, u1, v1, u1, v0, r, g, b, 0.78F, 1, 0, 0, light);
    }

    private static void emitQuad(VertexConsumer vc, PoseStack.Pose pose,
                                 float x0, float y0, float z0,
                                 float x1, float y1, float z1,
                                 float x2, float y2, float z2,
                                 float x3, float y3, float z3,
                                 float u0, float v0, float u1, float v1,
                                 float u2, float v2, float u3, float v3,
                                 int r, int g, int b, float shade,
                                 float nx, float ny, float nz, int light) {
        int sr = (int) (r * shade);
        int sg = (int) (g * shade);
        int sb = (int) (b * shade);
        vc.addVertex(pose, x0, y0, z0).setColor(sr, sg, sb, 255).setUv(u0, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(sr, sg, sb, 255).setUv(u1, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(sr, sg, sb, 255).setUv(u2, v2)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(sr, sg, sb, 255).setUv(u3, v3)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }

    public static void clearAll() {
        for (int i = 0; i < MAX_DEBRIS; i++) {
            POOL[i].active = false;
        }
        nextSlotCursor = 0;
    }
}
