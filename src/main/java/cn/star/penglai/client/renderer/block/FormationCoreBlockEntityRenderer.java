package cn.star.penglai.client.renderer.block;

import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.RenderTrigCache;
import cn.star.penglai.formation.FormationCoreBlockEntity;
import cn.star.penglai.formation.FormationType;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FormationCoreBlockEntityRenderer implements BlockEntityRenderer<FormationCoreBlockEntity> {
    private static final int MAX_TEX_CACHE = 64;
    private static final int AABB_CACHE_SIZE = 64;
    private static final int AABB_CACHE_MASK = AABB_CACHE_SIZE - 1;
    private static final Map<ResourceLocation, Boolean> TEXTURE_EXISTS_CACHE = new ConcurrentHashMap<>();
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
        FormationType type = be.formationType();
        if (!be.isActive() || type == null || be.getLevel() == null) {
            return;
        }
        Level level = be.getLevel();
        float time = level.getGameTime() + partialTick;
        float pulse = 0.72F + 0.16F * Mth.sin(time * 0.08F);
        if (be.isOverclocked()) {
            pulse = Math.min(1.0F, pulse + 0.14F);
        }

        int rgb = type.colorRgb();
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;

        float radius = Math.min(type.radius(), 10.0F) * 0.65F;
        float spinDeg = (time * (be.isOverclocked() ? 0.9F : 0.35F)) % 360.0F;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.035, 0.5);

        ResourceLocation tex = type.textureLocation();
        boolean hasTexture = hasFormationTexture(tex);
        VertexConsumer lines = null;

        if (hasTexture) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(spinDeg));
            VertexConsumer vc = bufferSource.getBuffer(ClientRenderCaches.translucentEmissive(tex));
            Matrix4f mat = poseStack.last().pose();
            int alpha = (int) (pulse * 225);
            vc.addVertex(mat, -radius, 0.0F, -radius).setColor(255, 255, 255, alpha).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(mat, -radius, 0.0F, radius).setColor(255, 255, 255, alpha).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(mat, radius, 0.0F, radius).setColor(255, 255, 255, alpha).setUv(1.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
            vc.addVertex(mat, radius, 0.0F, -radius).setColor(255, 255, 255, alpha).setUv(1.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
            poseStack.popPose();
        } else {
            // 美术阵纹贴图尚未落盘时回退为几何八角灵环线框，避免缺失材质紫黑块
            lines = bufferSource.getBuffer(RenderType.lines());
            renderRing(poseStack, lines, radius * 0.45F, 24, spinDeg, r, g, b, pulse);
            renderRing(poseStack, lines, radius * 0.85F, 8, -spinDeg * 0.6F, r, g, b, pulse * 0.9F);
            renderRing(poseStack, lines, radius * 0.95F, 32, spinDeg * 0.3F, r, g, b, pulse * 0.7F);
        }

        renderPillarBeams(level, be.getBlockPos(), type, poseStack, bufferSource, lines, r, g, b, pulse * 0.6F);
        poseStack.popPose();
    }

    private static boolean hasFormationTexture(ResourceLocation tex) {
        Boolean cached = TEXTURE_EXISTS_CACHE.get(tex);
        if (cached != null) {
            return cached;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null) {
            return false;
        }
        if (TEXTURE_EXISTS_CACHE.size() >= MAX_TEX_CACHE) {
            TEXTURE_EXISTS_CACHE.clear();
        }
        return TEXTURE_EXISTS_CACHE.computeIfAbsent(tex, loc -> mc.getResourceManager().getResource(loc).isPresent());
    }

    private static void renderRing(PoseStack poseStack,
                                   VertexConsumer vc,
                                   float radius,
                                   int segments,
                                   float spinDeg,
                                   float r,
                                   float g,
                                   float b,
                                   float a) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(spinDeg));
        Matrix4f mat = poseStack.last().pose();
        RenderTrigCache.UnitCircle circle = RenderTrigCache.circle(segments);
        float[] cos = circle.cos;
        float[] sin = circle.sin;
        float[] segNx = circle.segNx;
        float[] segNz = circle.segNz;
        for (int i = 0; i < segments; i++) {
            float x0 = cos[i] * radius;
            float z0 = sin[i] * radius;
            float x1 = cos[i + 1] * radius;
            float z1 = sin[i + 1] * radius;
            float nx = segNx[i];
            float nz = segNz[i];
            vc.addVertex(mat, x0, 0.01F, z0).setColor(r, g, b, a).setNormal(nx, 0.0F, nz);
            vc.addVertex(mat, x1, 0.01F, z1).setColor(r, g, b, a).setNormal(nx, 0.0F, nz);
        }
        poseStack.popPose();
    }

    private static void renderPillarBeams(Level level,
                                          BlockPos corePos,
                                          FormationType type,
                                          PoseStack poseStack,
                                          MultiBufferSource bufferSource,
                                          @Nullable VertexConsumer existingLines,
                                          float r,
                                          float g,
                                          float b,
                                          float a) {
        VertexConsumer lines = existingLines != null ? existingLines : bufferSource.getBuffer(RenderType.lines());
        Matrix4f mat = poseStack.last().pose();
        BlockPos.MutableBlockPos pPos = PILLAR_POS_SCRATCH.get();
        int cx = corePos.getX();
        int cy = corePos.getY();
        int cz = corePos.getZ();
        var pillarBlock = PenglaiFormationBlocks.FORMATION_PILLAR.get();
        float tailAlpha = a * 0.45F;
        for (int[] off : type.pillarOffsets()) {
            pPos.set(cx + off[0], cy, cz + off[1]);
            if (level.isLoaded(pPos) && level.getBlockState(pPos).is(pillarBlock)) {
                float tx = off[0];
                float tz = off[1];
                float inv = 1.0F / Math.max(0.0001F, Mth.sqrt(tx * tx + tz * tz));
                float nx = tx * inv;
                float nz = tz * inv;
                lines.addVertex(mat, 0.0F, 0.52F, 0.0F).setColor(r, g, b, a).setNormal(nx, 0.2F, nz);
                lines.addVertex(mat, tx, 1.08F, tz).setColor(r, g, b, tailAlpha).setNormal(nx, 0.2F, nz);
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
        TEXTURE_EXISTS_CACHE.clear();
    }

    public static void clearWorldCache() {
        Arrays.fill(BOUNDS_CACHE, null);
    }
}
