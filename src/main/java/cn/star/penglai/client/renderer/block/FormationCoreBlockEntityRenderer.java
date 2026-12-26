package cn.star.penglai.client.renderer.block;

import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxRenderTypes;
import cn.star.penglai.client.renderer.vfx.PenglaiVfxTextures;
import cn.star.penglai.client.renderer.vfx.ShaderPassDetector;
import cn.star.penglai.formation.FormationCoreBlockEntity;
import cn.star.penglai.formation.FormationType;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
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
    private static final float LOD_DIST_SQ = 32.0F * 32.0F;
    private static final float MAX_DIST_SQ = 64.0F * 64.0F;
    private static final int AABB_CACHE_SIZE = 64;
    private static final int AABB_CACHE_MASK = AABB_CACHE_SIZE - 1;
    private static final BoundsEntry[] BOUNDS_CACHE = new BoundsEntry[AABB_CACHE_SIZE];
    private static final ThreadLocal<BlockPos.MutableBlockPos> PILLAR_POS_SCRATCH =
            ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    private record BoundsEntry(long posLong, int radius, AABB aabb) {
    }

    public FormationCoreBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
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
        float pulse = 0.72F + 0.14F * Mth.sin(time * 0.075F);
        if (be.isOverclocked()) {
            pulse = Math.min(1.0F, pulse + 0.14F);
        }

        int primary = type.colorRgb();
        int secondary = ((int) (ArtGeometryHelper.r(primary) * 0.30F) << 16)
                | ((int) (ArtGeometryHelper.g(primary) * 0.36F) << 8)
                | ((int) (ArtGeometryHelper.b(primary) * 0.42F));
        int accent = ArtGeometryHelper.lerpColor(primary, 0xFFFDF5, 0.72F);

        float radius = Math.min(type.radius(), 10.0F) * 0.58F;
        float spinRad = (time * (be.isOverclocked() ? 0.022F : 0.010F));

        poseStack.pushPose();
        poseStack.translate(0.5, 0.04, 0.5);

        // 1. 柔和径向消融底雾（强化白昼翡翠青对比度）
        VertexConsumer veil = bufferSource.getBuffer(PenglaiVfxRenderTypes.softVeil(PenglaiVfxTextures.inkCloudTile()));
        ArtGeometryHelper.drawFeatheredDisc(veil, poseStack.last(), radius * 1.15F, 0.0F, lowLod ? 14 : 24, secondary, secondary, (int) (115 * pulse));

        // 2. 双层反向旋转镂空古阵（additiveCrisp，82%+ 透明留白）
        VertexConsumer outer = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayOuterRing()));
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.02F, 0.0F);
        poseStack.last().pose().rotateY(spinRad);
        ArtGeometryHelper.drawFlatDisc(outer, poseStack.last(), radius, 0.0F, primary, (int) (220 * pulse));
        poseStack.popPose();

        VertexConsumer inner = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveCrisp(PenglaiVfxTextures.arrayBaguaInner()));
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.04F, 0.0F);
        poseStack.last().pose().rotateY(-spinRad * 1.35F);
        ArtGeometryHelper.drawFlatDisc(inner, poseStack.last(), radius * 0.68F, 0.0F, accent, (int) (205 * pulse));
        poseStack.popPose();

        // 3. 阵心聚灵清气带 + 稀疏上升灵光柱 + 阵柱抛物线流光丝带
        VertexConsumer rib = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.energyRibbonTile()));
        if (!lowLod) {
            ArtGeometryHelper.drawScrollingCylinder(rib, poseStack.last(), radius * 0.36F, radius * 0.52F, 2.3F, 12, time * 0.015F, -time * 0.08F, 2.0F, 1.0F, primary, (int) (72 * pulse));
            ArtGeometryHelper.drawHelixRibbon3D(rib, poseStack.last(), radius * 0.42F, radius * 0.16F, 2.6F, 1.25F, time * 0.055F, 0.14F, 16, primary, accent, (int) (145 * pulse), -time * 0.11F);
        }
        renderPillarRibbons(level, corePos, type, poseStack, rib, primary, accent, (int) (175 * pulse), time, lowLod);

        // 4. 阵柱顶端呼吸青玉灵珠锚点（独立 radialAura 阶段提交）
        if (!lowLod) {
            renderPillarOrbs(level, corePos, type, poseStack, bufferSource, mc, primary, accent, (int) (195 * pulse), time);
        }
        poseStack.popPose();
    }

    private static void renderPillarRibbons(Level level,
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
                        0.0F, 0.55F, 0.0F,
                        tx, 1.12F, tz,
                        0.72F, 0.13F, segs, primary, alpha, -time * 0.11F);
                if (!lowLod) {
                    poseStack.pushPose();
                    poseStack.translate(tx, 1.20F + 0.06F * Mth.sin(time * 0.12F + tx), tz);
                    ArtGeometryHelper.drawFeatheredRing(rib, poseStack.last(), 0.34F, 0.08F, 0.0F, 12, primary, accent, alpha, time * 0.06F);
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
        VertexConsumer aura = bufferSource.getBuffer(PenglaiVfxRenderTypes.additiveGlow(PenglaiVfxTextures.radialAura()));
        BlockPos.MutableBlockPos pPos = PILLAR_POS_SCRATCH.get();
        int cx = corePos.getX(), cy = corePos.getY(), cz = corePos.getZ();
        var pillarBlock = PenglaiFormationBlocks.FORMATION_PILLAR.get();
        for (int[] off : type.pillarOffsets()) {
            pPos.set(cx + off[0], cy, cz + off[1]);
            if (level.isLoaded(pPos) && level.getBlockState(pPos).is(pillarBlock)) {
                float bob = 0.06F * Mth.sin(time * 0.12F + off[0]);
                poseStack.pushPose();
                poseStack.translate(off[0], 1.32F + bob, off[1]);
                poseStack.last().pose().rotate(camRot);
                ArtGeometryHelper.drawBillboardQuad(aura, poseStack.last(), 0.65F, 0.65F, primary, alpha);
                ArtGeometryHelper.drawBillboardQuad(aura, poseStack.last(), 0.30F, 0.30F, accent, Math.min(255, alpha + 35));
                poseStack.popPose();
            }
        }
    }

    @Override
    public AABB getRenderBoundingBox(FormationCoreBlockEntity blockEntity) {
        FormationType type = blockEntity.formationType();
        int r = type == null ? 2 : type.radius();
        BlockPos pos = blockEntity.getBlockPos();
        long posLong = pos.asLong();
        int slot = ((int) (posLong ^ (posLong >>> 32))) & AABB_CACHE_MASK;
        BoundsEntry cached = BOUNDS_CACHE[slot];
        if (cached != null && cached.posLong == posLong && cached.radius == r) {
            return cached.aabb;
        }
        AABB box = new AABB(pos).inflate(r, 3, r);
        BOUNDS_CACHE[slot] = new BoundsEntry(posLong, r, box);
        return box;
    }

    public static void clearTextureCache() {
    }

    public static void clearWorldCache() {
        Arrays.fill(BOUNDS_CACHE, null);
    }
}
