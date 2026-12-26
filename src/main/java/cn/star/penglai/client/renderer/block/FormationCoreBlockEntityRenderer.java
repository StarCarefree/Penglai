package cn.star.penglai.client.renderer.block;

import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.ShaderPassDetector;
import cn.star.penglai.client.renderer.vfx.TerrainConformMesh;
import cn.star.penglai.formation.FormationCoreBlockEntity;
import cn.star.penglai.formation.FormationType;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

public class FormationCoreBlockEntityRenderer implements BlockEntityRenderer<FormationCoreBlockEntity> {
    private static final float LOD_DIST_SQ = 48.0F * 48.0F;
    private static final float MAX_DIST_SQ = 128.0F * 128.0F;
    private static final int AABB_CACHE_SIZE = 64;
    private static final int AABB_CACHE_MASK = AABB_CACHE_SIZE - 1;
    private static final BoundsEntry[] BOUNDS_CACHE = new BoundsEntry[AABB_CACHE_SIZE];
    private static final ThreadLocal<BlockPos.MutableBlockPos> PILLAR_POS_SCRATCH =
            ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    private record BoundsEntry(long posLong, int radius, AABB aabb) {
    }

    public FormationCoreBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static int packArgb(int alpha, int rgb) {
        return (Mth.clamp(alpha, 0, 255) << 24) | (rgb & 0x00FFFFFF);
    }

    @Override
    public void render(FormationCoreBlockEntity be,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight,
                       int packedOverlay) {
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        FormationType type = be.formationType();
        if (!be.isActive() || type == null || be.getLevel() == null) {
            return;
        }
        Level level = be.getLevel();
        ClientLevel clientLevel = level instanceof ClientLevel cl ? cl : null;
        BlockPos corePos = be.getBlockPos();
        Minecraft mc = Minecraft.getInstance();
        double distSq = 0.0;
        if (mc != null && mc.gameRenderer != null) {
            Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
            distSq = cam.distanceToSqr(corePos.getX() + 0.5, corePos.getY() + 0.5, corePos.getZ() + 0.5);
            if (distSq > MAX_DIST_SQ) {
                return;
            }
        }
        boolean lowLod = distSq > LOD_DIST_SQ;

        float time = level.getGameTime() + partialTick;
        float pulse = 0.76F + 0.14F * Mth.sin(time * 0.075F);
        if (be.isOverclocked()) {
            pulse = Math.min(1.0F, pulse + 0.14F);
        }

        int primary = type.colorRgb();
        int secondary = ((int) (ArtGeometryHelper.r(primary) * 0.30F) << 16)
                | ((int) (ArtGeometryHelper.g(primary) * 0.36F) << 8)
                | ((int) (ArtGeometryHelper.b(primary) * 0.42F));
        int accent = ArtGeometryHelper.lerpColor(primary, 0xFFFDF5, 0.72F);

        double cx = corePos.getX() + 0.5;
        double cy = corePos.getY() + 0.04;
        double cz = corePos.getZ() + 0.5;
        float radius = Math.min(type.radius(), 16.0F) * 0.75F;
        float spinScroll = time * (be.isOverclocked() ? 0.022F : 0.010F);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.04, 0.5);

        // 1. 逐格贴合真实起伏地形的暗墨衬底 + 双层反向旋转像素古阵
        if (clientLevel != null) {
            VertexConsumer veil = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelVeil(PenglaiVfxTextures.pxSkyCloudTile()));
            TerrainConformMesh.renderConformingOverlay(clientLevel, poseStack, veil, cx, cy, cz,
                    radius * 1.12F, packArgb((int) (130 * pulse), secondary), 1.2F, spinScroll * 0.3F, TerrainConformMesh.UvMode.TILED_SURFACE, 0.0F);

            VertexConsumer outer = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxArrayBand()));
            TerrainConformMesh.renderConformingOverlay(clientLevel, poseStack, outer, cx, cy, cz,
                    radius, packArgb((int) (225 * pulse), primary), 1.0F, spinScroll, TerrainConformMesh.UvMode.POLAR_RING, 0.70F);

            VertexConsumer inner = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxBaguaCore()));
            TerrainConformMesh.renderConformingOverlay(clientLevel, poseStack, inner, cx, cy, cz,
                    radius * 0.66F, packArgb((int) (210 * pulse), accent), 1.0F, -spinScroll * 1.35F, TerrainConformMesh.UvMode.RADIAL_DISC, 0.0F);
        }

        // 2. 阵心聚灵玉光柱 + 螺旋灵带 + 四柱像素玉光柱与抛物线灵气带
        VertexConsumer rib = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.pxEnergyBeam()));
        if (!lowLod) {
            ArtGeometryHelper.drawScrollingCylinder(rib, poseStack.last(), radius * 0.24F, radius * 0.38F, 4.8F, 12,
                    time * 0.015F, -time * 0.08F, 2.0F, 1.8F, primary, (int) (85 * pulse));
            ArtGeometryHelper.drawHelixRibbon3D(rib, poseStack.last(), radius * 0.40F, radius * 0.14F, 5.2F,
                    1.35F, time * 0.055F, 0.18F, 16, primary, accent, (int) (160 * pulse), -time * 0.11F);
        }
        renderPillarBeamsAndRibbons(level, corePos, type, poseStack, rib, primary, accent, (int) (185 * pulse), time, lowLod);

        // 3. 阵柱顶端呼吸青玉灵珠锚点
        if (!lowLod) {
            renderPillarOrbs(level, corePos, type, poseStack, bufferSource, mc, primary, accent, (int) (205 * pulse), time);
        }
        poseStack.popPose();
    }

    private static void renderPillarBeamsAndRibbons(Level level,
                                                    BlockPos corePos,
                                                    FormationType type,
                                                    PoseStack poseStack,
                                                    VertexConsumer rib,
                                                    int primary,
                                                    int accent,
                                                    int alpha,
                                                    float time,
                                                    boolean lowLod) {
        BlockPos.MutableBlockPos pPos = PILLAR_POS_SCRATCH.get();
        int cx = corePos.getX();
        int cy = corePos.getY();
        int cz = corePos.getZ();
        var pillarBlock = PenglaiFormationBlocks.FORMATION_PILLAR.get();
        int segs = lowLod ? 6 : 10;
        for (int[] off : type.pillarOffsets()) {
            pPos.set(cx + off[0], cy, cz + off[1]);
            if (level.isLoaded(pPos) && level.getBlockState(pPos).is(pillarBlock)) {
                float tx = off[0];
                float tz = off[1];
                ArtGeometryHelper.drawParabolicRibbon3D(rib, poseStack.last(),
                        0.0F, 0.60F, 0.0F,
                        tx, 1.18F, tz,
                        0.85F, 0.16F, segs, primary, alpha, -time * 0.11F);
                if (!lowLod) {
                    poseStack.pushPose();
                    poseStack.translate(tx, 1.10F, tz);
                    ArtGeometryHelper.drawScrollingCylinder(rib, poseStack.last(), 0.22F, 0.08F, 6.2F, 8,
                            time * 0.04F, -time * 0.14F, 1.0F, 2.2F, primary, (int) (alpha * 0.72F));
                    poseStack.translate(0.0F, 0.12F + 0.06F * Mth.sin(time * 0.12F + tx), 0.0F);
                    ArtGeometryHelper.drawFeatheredRing(rib, poseStack.last(), 0.40F, 0.10F, 0.0F, 12, primary, accent, alpha, time * 0.06F);
                    poseStack.popPose();
                }
            }
        }
    }

    private static void renderPillarOrbs(Level level,
                                         BlockPos corePos,
                                         FormationType type,
                                         PoseStack poseStack,
                                         MultiBufferSource bufferSource,
                                         @org.jetbrains.annotations.Nullable Minecraft mc,
                                         int primary,
                                         int accent,
                                         int alpha,
                                         float time) {
        if (mc == null || mc.gameRenderer == null) {
            return;
        }
        var camRot = mc.gameRenderer.getMainCamera().rotation();
        VertexConsumer aura = bufferSource.getBuffer(PenglaiVfxRenderTypes.pixelAdditive(PenglaiVfxTextures.radialAura()));
        BlockPos.MutableBlockPos pPos = PILLAR_POS_SCRATCH.get();
        int cx = corePos.getX(), cy = corePos.getY(), cz = corePos.getZ();
        var pillarBlock = PenglaiFormationBlocks.FORMATION_PILLAR.get();
        for (int[] off : type.pillarOffsets()) {
            pPos.set(cx + off[0], cy, cz + off[1]);
            if (level.isLoaded(pPos) && level.getBlockState(pPos).is(pillarBlock)) {
                float bob = 0.06F * Mth.sin(time * 0.12F + off[0]);
                poseStack.pushPose();
                poseStack.translate(off[0], 1.38F + bob, off[1]);
                poseStack.last().pose().rotate(camRot);
                ArtGeometryHelper.drawBillboardQuad(aura, poseStack.last(), 0.78F, 0.78F, primary, alpha);
                ArtGeometryHelper.drawBillboardQuad(aura, poseStack.last(), 0.36F, 0.36F, accent, Math.min(255, alpha + 35));
                poseStack.popPose();
            }
        }
    }

    @Override
    public AABB getRenderBoundingBox(FormationCoreBlockEntity blockEntity) {
        FormationType type = blockEntity.formationType();
        int r = type == null ? 4 : Math.max(4, type.radius());
        BlockPos pos = blockEntity.getBlockPos();
        long posLong = pos.asLong();
        int slot = ((int) (posLong ^ (posLong >>> 32))) & AABB_CACHE_MASK;
        BoundsEntry cached = BOUNDS_CACHE[slot];
        if (cached != null && cached.posLong == posLong && cached.radius == r) {
            return cached.aabb;
        }
        AABB box = new AABB(pos).inflate(r, 8, r);
        BOUNDS_CACHE[slot] = new BoundsEntry(posLong, r, box);
        return box;
    }

    public static void clearTextureCache() {
    }

    public static void clearWorldCache() {
        Arrays.fill(BOUNDS_CACHE, null);
    }
}
