package cn.star.penglai.client.renderer.vfx;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.client.renderer.art.ArtGeometryHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class VoxelAvatarRenderer {
    public static final String GIANT_SWORD = "vx_giant_sword";
    public static final String JADE_PILLAR_SEAL = "vx_jade_pillar_seal";
    public static final String TWELVE_LOTUS_THRONE = "vx_twelve_lotus_throne";
    public static final String FROST_SPIRE_CLUSTER = "vx_frost_spire_cluster";
    public static final String PHOENIX_AVATAR = "vx_phoenix_avatar";
    public static final String ARMILLARY_RINGS = "vx_armillary_rings";
    public static final String THUNDER_EDICT_SEAL = "vx_thunder_edict_seal";
    public static final String JADE_WARD_STELE = "vx_jade_ward_stele";
    public static final String ANCIENT_VINE_PILLAR = "vx_ancient_vine_pillar";

    private record AvatarAssets(ResourceLocation geo, ResourceLocation tex, boolean hasTex) {
    }

    private static final Map<String, AvatarAssets> ASSET_CACHE = new ConcurrentHashMap<>();
    private static volatile int cachedGeneration = -1;
    private static final ThreadLocal<Vector3f> TMP_NORM = ThreadLocal.withInitial(Vector3f::new);
    private static final ThreadLocal<Quaternionf> TMP_QUAT = ThreadLocal.withInitial(Quaternionf::new);

    private VoxelAvatarRenderer() {
    }

    private static void syncGeneration() {
        int gen = ClientRenderCaches.resourceGeneration();
        if (cachedGeneration != gen) {
            ASSET_CACHE.clear();
            cachedGeneration = gen;
        }
    }

    public static void clearCache() {
        ASSET_CACHE.clear();
        cachedGeneration = -1;
    }

    private static AvatarAssets resolve(String avatarId) {
        syncGeneration();
        return ASSET_CACHE.computeIfAbsent(avatarId, id -> {
            ResourceLocation geo = Penglai.id("geo/entity/vfx/" + id + ".geo.json");
            ResourceLocation tex = Penglai.id("textures/entity/vfx/" + id + ".png");
            Minecraft mc = Minecraft.getInstance();
            boolean hasTex = mc != null && mc.getResourceManager() != null && mc.getResourceManager().getResource(tex).isPresent();
            return new AvatarAssets(geo, tex, hasTex);
        });
    }

    public static boolean hasBakedModel(String avatarId) {
        if (avatarId == null || avatarId.isEmpty()) {
            return false;
        }
        AvatarAssets a = resolve(avatarId);
        return a.hasTex && GeckoLibCache.getBakedModels().containsKey(a.geo);
    }

    // 优先直渲 Blockbench 导出体素法相；未落盘时优雅回退同比例阶梯体素盒几何
    public static void render(String avatarId, PoseStack ps, MultiBufferSource buf,
                              float scale, int primaryRgb, int secondaryRgb, int accentRgb,
                              float alpha, float age) {
        if (avatarId == null || avatarId.isEmpty() || alpha <= 0.01F || ShaderPassDetector.isShadowPass()) {
            return;
        }
        int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
        if (hasBakedModel(avatarId)) {
            AvatarAssets assets = resolve(avatarId);
            BakedGeoModel model = GeckoLibCache.getBakedModels().get(assets.geo);
            if (model != null) {
                ps.pushPose();
                ps.scale(scale, scale, scale);
                RenderType rt = PenglaiVfxRenderTypes.voxelAvatarSolid(assets.tex);
                VertexConsumer vc = buf.getBuffer(rt);
                // 保留 Blockbench 多色手绘像素细节（72% 本色 + 28% 术法色相轻染）
                int r = (int) (255.0F * 0.72F + ArtGeometryHelper.r(primaryRgb) * 0.28F);
                int g = (int) (255.0F * 0.72F + ArtGeometryHelper.g(primaryRgb) * 0.28F);
                int b = (int) (255.0F * 0.72F + ArtGeometryHelper.b(primaryRgb) * 0.28F);
                for (GeoBone bone : model.topLevelBones()) {
                    renderBoneRecursive(bone, ps, vc, r, g, b, a);
                }
                ps.popPose();
                return;
            }
        }
        renderProceduralVoxelFallback(avatarId, ps, buf, scale, primaryRgb, secondaryRgb, accentRgb, a, age);
    }

    private static void renderBoneRecursive(GeoBone bone, PoseStack ps, VertexConsumer vc,
                                            int r, int g, int b, int a) {
        if (bone.isHidden()) {
            return;
        }
        ps.pushPose();
        // 使用 mulPose 同步更新 pose 与 normal 矩阵，避免法线失配产生纯黑底面
        float bpx = bone.getPivotX() / 16.0F;
        float bpy = bone.getPivotY() / 16.0F;
        float bpz = bone.getPivotZ() / 16.0F;
        ps.translate(bpx, bpy, bpz);
        float brx = bone.getRotX(), bry = bone.getRotY(), brz = bone.getRotZ();
        if (brx != 0.0F || bry != 0.0F || brz != 0.0F) {
            ps.mulPose(TMP_QUAT.get().rotationZYX(brz, bry, brx));
        }
        ps.scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
        ps.translate(-bpx, -bpy, -bpz);

        Vector3f tmpNorm = TMP_NORM.get();
        Quaternionf tmpQuat = TMP_QUAT.get();
        for (GeoCube cube : bone.getCubes()) {
            Vec3 cp = cube.pivot();
            Vec3 cr = cube.rotation();
            boolean hasRot = cr.x != 0.0 || cr.y != 0.0 || cr.z != 0.0;
            if (hasRot) {
                ps.pushPose();
                double cpx = cp.x / 16.0, cpy = cp.y / 16.0, cpz = cp.z / 16.0;
                ps.translate(cpx, cpy, cpz);
                ps.mulPose(tmpQuat.rotationZYX((float) cr.z, (float) cr.y, (float) cr.x));
                ps.translate(-cpx, -cpy, -cpz);
            }
            PoseStack.Pose pose = ps.last();
            Matrix4f m = pose.pose();
            for (GeoQuad quad : cube.quads()) {
                if (quad == null) {
                    continue;
                }
                pose.transformNormal(quad.normal(), tmpNorm);
                if (tmpNorm.y < -0.20F) {
                    tmpNorm.y = -0.20F;
                    float lenSq = tmpNorm.lengthSquared();
                    if (lenSq > 1.0E-6F) {
                        tmpNorm.mul(1.0F / Mth.sqrt(lenSq));
                    } else {
                        tmpNorm.set(0.0F, 1.0F, 0.0F);
                    }
                }
                float nx = tmpNorm.x, ny = tmpNorm.y, nz = tmpNorm.z;
                for (GeoVertex v : quad.vertices()) {
                    vc.addVertex(m, v.position().x(), v.position().y(), v.position().z())
                            .setColor(r, g, b, a)
                            .setUv(v.texU(), v.texV())
                            .setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(LightTexture.FULL_BRIGHT)
                            .setNormal(nx, ny, nz);
                }
            }
            if (hasRot) {
                ps.popPose();
            }
        }
        for (GeoBone child : bone.getChildBones()) {
            renderBoneRecursive(child, ps, vc, r, g, b, a);
        }
        ps.popPose();
    }

    private static void renderProceduralVoxelFallback(String avatarId, PoseStack ps, MultiBufferSource buf,
                                                      float scale, int primary, int secondary, int accent,
                                                      int alpha, float age) {
        // 统一走单相 pixelVeil(pxSigilTalisman/pxEnergyBeam) 或 lightningCore 棱角体素盒
        ps.pushPose();
        ps.scale(scale, scale, scale);
        VertexConsumer vc = buf.getBuffer(PenglaiVfxRenderTypes.lightningCore());
        switch (avatarId) {
            case THUNDER_EDICT_SEAL -> {
                drawVoxelBox(vc, ps.last().pose(), -0.55F, 0.0F, -0.55F, 0.55F, 0.90F, 0.55F, secondary, alpha);
                drawVoxelBox(vc, ps.last().pose(), -0.38F, 0.90F, -0.38F, 0.38F, 1.32F, 0.38F, primary, alpha);
                drawVoxelBox(vc, ps.last().pose(), -0.62F, 0.14F, -0.62F, 0.62F, 0.24F, 0.62F, accent, alpha);
                drawVoxelBox(vc, ps.last().pose(), -0.62F, 0.66F, -0.62F, 0.62F, 0.76F, 0.62F, accent, alpha);
            }
            case JADE_WARD_STELE -> {
                drawVoxelBox(vc, ps.last().pose(), -0.45F, 0.0F, -0.14F, 0.45F, 1.85F, 0.14F, secondary, alpha);
                drawVoxelBox(vc, ps.last().pose(), -0.34F, 1.85F, -0.12F, 0.34F, 2.25F, 0.12F, primary, alpha);
                drawVoxelBox(vc, ps.last().pose(), -0.52F, 0.0F, -0.20F, 0.52F, 0.24F, 0.20F, primary, alpha);
                drawVoxelBox(vc, ps.last().pose(), -0.12F, 0.40F, -0.16F, 0.12F, 1.65F, 0.16F, accent, (int) (alpha * 0.85F));
            }
            case ANCIENT_VINE_PILLAR -> {
                for (int i = 0; i < 6; i++) {
                    float y = i * 0.45F;
                    float a = age * 0.04F + i * 0.9F;
                    float ox = Mth.cos(a) * 0.26F, oz = Mth.sin(a) * 0.26F;
                    drawVoxelBox(vc, ps.last().pose(), ox - 0.18F, y, oz - 0.18F, ox + 0.18F, y + 0.52F, oz + 0.18F, (i & 1) == 0 ? secondary : primary, alpha);
                    drawVoxelBox(vc, ps.last().pose(), ox - 0.30F, y + 0.22F, oz - 0.08F, ox + 0.30F, y + 0.34F, oz + 0.08F, accent, (int) (alpha * 0.78F));
                }
            }
            case JADE_PILLAR_SEAL -> {
                drawVoxelBox(vc, ps.last().pose(), -0.32F, 0.0F, -0.32F, 0.32F, 2.4F, 0.32F, secondary, alpha);
                drawVoxelBox(vc, ps.last().pose(), -0.42F, 2.15F, -0.42F, 0.42F, 2.65F, 0.42F, primary, alpha);
                drawVoxelBox(vc, ps.last().pose(), -0.22F, 2.65F, -0.22F, 0.22F, 2.95F, 0.22F, accent, alpha);
            }
            default -> {
                // 其余法相已有高精程序化阶梯体素几何渲染，此处提供紧凑玉核锚点
                drawVoxelBox(vc, ps.last().pose(), -0.18F, 0.0F, -0.18F, 0.18F, 0.36F, 0.18F, accent, (int) (alpha * 0.75F));
            }
        }
        ps.popPose();
    }

    public static void drawVoxelBox(VertexConsumer vc, Matrix4f m,
                                    float x0, float y0, float z0,
                                    float x1, float y1, float z1,
                                    int rgb, int alpha) {
        if (alpha <= 1) {
            return;
        }
        int r = ArtGeometryHelper.r(rgb), g = ArtGeometryHelper.g(rgb), b = ArtGeometryHelper.b(rgb);
        int sr = Math.max(8, (int) (r * 0.76F)), sg = Math.max(8, (int) (g * 0.76F)), sb = Math.max(8, (int) (b * 0.76F));
        int tr = Math.min(255, (int) (r * 1.12F)), tg = Math.min(255, (int) (g * 1.12F)), tb = Math.min(255, (int) (b * 1.12F));
        // +Z / -Z
        ArtGeometryHelper.vtxPC(vc, m, x0, y0, z1, r, g, b, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y0, z1, r, g, b, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y1, z1, r, g, b, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x0, y1, z1, r, g, b, alpha);

        ArtGeometryHelper.vtxPC(vc, m, x1, y0, z0, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x0, y0, z0, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x0, y1, z0, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y1, z0, sr, sg, sb, alpha);
        // -X / +X
        ArtGeometryHelper.vtxPC(vc, m, x0, y0, z0, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x0, y0, z1, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x0, y1, z1, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x0, y1, z0, sr, sg, sb, alpha);

        ArtGeometryHelper.vtxPC(vc, m, x1, y0, z1, r, g, b, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y0, z0, r, g, b, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y1, z0, r, g, b, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y1, z1, r, g, b, alpha);
        // +Y / -Y
        ArtGeometryHelper.vtxPC(vc, m, x0, y1, z1, tr, tg, tb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y1, z1, tr, tg, tb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y1, z0, tr, tg, tb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x0, y1, z0, tr, tg, tb, alpha);

        ArtGeometryHelper.vtxPC(vc, m, x0, y0, z0, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y0, z0, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x1, y0, z1, sr, sg, sb, alpha);
        ArtGeometryHelper.vtxPC(vc, m, x0, y0, z1, sr, sg, sb, alpha);
    }
}
