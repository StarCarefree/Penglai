package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import cn.star.penglai.entity.saint.WillowHeartEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class WillowHeartRenderer extends EntityRenderer<WillowHeartEntity> {
    private static final ResourceLocation GLOW_TEX = Penglai.id("textures/entity/space_rift_glow.png");
    private static final ThreadLocal<Vector3f> NORMAL_SCRATCH = ThreadLocal.withInitial(Vector3f::new);

    public WillowHeartRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(WillowHeartEntity entity) {
        return GLOW_TEX;
    }

    @Override
    public void render(WillowHeartEntity entity,
                       float entityYaw,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight) {
        float age = entity.tickCount + partialTick;
        float s = 0.52F + 0.07F * Mth.sin(age * 0.2F);
        VertexConsumer consumer = bufferSource.getBuffer(ClientRenderCaches.translucentEmissive(GLOW_TEX));
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.55F + 0.08F * Mth.sin(age * 0.12F), 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(age * 2.5F));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f m = pose.pose();
        Vector3f n = pose.transformNormal(0.0F, 1.0F, 0.0F, NORMAL_SCRATCH.get());
        float nx = n.x, ny = n.y, nz = n.z;
        vtx(consumer, m, -s, -s, 0.0F, 0.0F, 1.0F, 92, 238, 174, 240, nx, ny, nz);
        vtx(consumer, m, s, -s, 0.0F, 1.0F, 1.0F, 92, 238, 174, 240, nx, ny, nz);
        vtx(consumer, m, s, s, 0.0F, 1.0F, 0.0F, 215, 255, 230, 240, nx, ny, nz);
        vtx(consumer, m, -s, s, 0.0F, 0.0F, 0.0F, 215, 255, 230, 240, nx, ny, nz);
        poseStack.popPose();
    }

    private static void vtx(VertexConsumer consumer, Matrix4f m,
                            float x, float y, float z, float u, float v, int r, int g, int b, int a,
                            float nx, float ny, float nz) {
        consumer.addVertex(m, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(nx, ny, nz);
    }
}
