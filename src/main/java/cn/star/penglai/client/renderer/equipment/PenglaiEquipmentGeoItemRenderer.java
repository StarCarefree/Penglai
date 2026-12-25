package cn.star.penglai.client.renderer.equipment;

import cn.star.penglai.Penglai;
import cn.star.penglai.client.renderer.ClientRenderCaches;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class PenglaiEquipmentGeoItemRenderer<T extends Item & GeoItem> extends GeoItemRenderer<T> {
    public enum DisplayProfile {
        SWORD,
        AXE,
        HALBERD,
        FAN,
        SHIELD,
        VASE,
        BOW,
        BELL,
        STAFF
    }

    private final String itemId;
    private final DisplayProfile profile;

    public PenglaiEquipmentGeoItemRenderer(String itemId, DisplayProfile profile, boolean translucent) {
        super(new GeoModel<>() {
            private final ResourceLocation geo = Penglai.id("geo/item/" + itemId + ".geo.json");
            private final ResourceLocation tex = Penglai.id("textures/item/" + itemId + ".png");
            private final ResourceLocation anim = Penglai.id("animations/item/" + itemId + ".animation.json");

            @Override
            public ResourceLocation getModelResource(T animatable) {
                return geo;
            }

            @Override
            public ResourceLocation getTextureResource(T animatable) {
                return tex;
            }

            @Override
            public ResourceLocation getAnimationResource(T animatable) {
                return anim;
            }

            @Override
            public RenderType getRenderType(T animatable, ResourceLocation texture) {
                return translucent
                        ? ClientRenderCaches.entityTranslucent(texture)
                        : ClientRenderCaches.cutoutNoCull(texture);
            }
        });
        this.itemId = itemId;
        this.profile = profile;
    }

    @Override
    public void preRender(PoseStack poseStack, T animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        // 已在 renderByItem 抵消 ItemRenderer 的 (-0.5,-0.5,-0.5) 偏移，避免二次平移导致旋转轴偏心
        this.itemRenderTranslations = new Matrix4f(poseStack.last().pose());
        scaleModelForRender(this.scaleWidth, this.scaleHeight, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource bufferSource,
                             int packedLight, int packedOverlay) {
        if (displayContext == ItemDisplayContext.GUI || !PenglaiEquipmentClientModels.hasGeoAssets(itemId)) {
            BakedModel fallback = PenglaiEquipmentClientModels.getOriginal2dModel(itemId);
            if (fallback != null) {
                ItemRenderer ir = Minecraft.getInstance().getItemRenderer();
                VertexConsumer vc = ItemRenderer.getFoilBufferDirect(
                        bufferSource, Sheets.cutoutBlockSheet(), true, stack.hasFoil());
                ir.renderModelLists(fallback, stack, packedLight, packedOverlay, poseStack, vc);
            }
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        applyDisplayTransform(displayContext, poseStack);
        super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private void applyDisplayTransform(ItemDisplayContext ctx, PoseStack poseStack) {
        switch (profile) {
            case SHIELD -> applyShieldTransform(ctx, poseStack);
            case BOW -> applyBowTransform(ctx, poseStack);
            case VASE -> applyRelicTransform(ctx, poseStack, false);
            case BELL -> applyRelicTransform(ctx, poseStack, true);
            case FAN -> applyWeaponTransform(ctx, poseStack, 0.85F, 0.78F);
            case AXE -> applyWeaponTransform(ctx, poseStack, 0.76F, 0.78F);
            case HALBERD -> applyWeaponTransform(ctx, poseStack, 0.68F, 0.72F);
            case STAFF -> applyWeaponTransform(ctx, poseStack, 0.70F, 0.72F);
            case SWORD -> applyWeaponTransform(ctx, poseStack, 0.78F, 0.80F);
        }
    }

    private static void applyWeaponTransform(ItemDisplayContext ctx, PoseStack poseStack,
                                             float firstPersonScale, float thirdPersonScale) {
        switch (ctx) {
            case FIRST_PERSON_RIGHT_HAND -> {
                poseStack.translate(0.18F, -0.10F, -0.16F);
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(-18.0F));
                poseStack.scale(firstPersonScale, firstPersonScale, firstPersonScale);
            }
            case FIRST_PERSON_LEFT_HAND -> {
                poseStack.translate(-0.18F, -0.10F, -0.16F);
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(-18.0F));
                poseStack.scale(firstPersonScale, firstPersonScale, firstPersonScale);
            }
            case THIRD_PERSON_RIGHT_HAND -> {
                poseStack.translate(0.0F, -0.04F, 0.04F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-62.0F));
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                poseStack.scale(thirdPersonScale, thirdPersonScale, thirdPersonScale);
            }
            case THIRD_PERSON_LEFT_HAND -> {
                poseStack.translate(0.0F, -0.04F, 0.04F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-62.0F));
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                poseStack.scale(thirdPersonScale, thirdPersonScale, thirdPersonScale);
            }
            case GROUND -> {
                poseStack.translate(0.0F, 0.14F, 0.0F);
                poseStack.scale(0.55F, 0.55F, 0.55F);
            }
            case FIXED -> {
                poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0F));
                poseStack.scale(0.65F, 0.65F, 0.65F);
            }
            case HEAD -> {
                poseStack.translate(0.0F, 0.35F, 0.0F);
                poseStack.scale(0.65F, 0.65F, 0.65F);
            }
            default -> poseStack.scale(0.75F, 0.75F, 0.75F);
        }
    }

    private static void applyShieldTransform(ItemDisplayContext ctx, PoseStack poseStack) {
        switch (ctx) {
            case FIRST_PERSON_RIGHT_HAND -> {
                poseStack.translate(0.12F, -0.04F, -0.18F);
                poseStack.mulPose(Axis.YP.rotationDegrees(165.0F));
                poseStack.scale(0.85F, 0.85F, 0.85F);
            }
            case FIRST_PERSON_LEFT_HAND -> {
                poseStack.translate(-0.12F, -0.04F, -0.18F);
                poseStack.mulPose(Axis.YP.rotationDegrees(-165.0F));
                poseStack.scale(0.85F, 0.85F, 0.85F);
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                poseStack.translate(0.0F, 0.0F, 0.08F);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                poseStack.scale(0.82F, 0.82F, 0.82F);
            }
            case GROUND -> {
                poseStack.translate(0.0F, 0.25F, 0.0F);
                poseStack.scale(0.55F, 0.55F, 0.55F);
            }
            default -> poseStack.scale(0.75F, 0.75F, 0.75F);
        }
    }

    private static void applyBowTransform(ItemDisplayContext ctx, PoseStack poseStack) {
        switch (ctx) {
            case FIRST_PERSON_RIGHT_HAND -> {
                poseStack.translate(0.12F, 0.0F, -0.12F);
                poseStack.mulPose(Axis.YP.rotationDegrees(-85.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(-12.0F));
                poseStack.scale(0.72F, 0.72F, 0.72F);
            }
            case FIRST_PERSON_LEFT_HAND -> {
                poseStack.translate(-0.12F, 0.0F, -0.12F);
                poseStack.mulPose(Axis.YP.rotationDegrees(85.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(-12.0F));
                poseStack.scale(0.72F, 0.72F, 0.72F);
            }
            case THIRD_PERSON_RIGHT_HAND -> {
                poseStack.translate(0.0F, 0.05F, 0.08F);
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                poseStack.scale(0.72F, 0.72F, 0.72F);
            }
            case THIRD_PERSON_LEFT_HAND -> {
                poseStack.translate(0.0F, 0.05F, 0.08F);
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                poseStack.scale(0.72F, 0.72F, 0.72F);
            }
            case GROUND -> {
                poseStack.translate(0.0F, 0.25F, 0.0F);
                poseStack.scale(0.50F, 0.50F, 0.50F);
            }
            default -> poseStack.scale(0.62F, 0.62F, 0.62F);
        }
    }

    private static void applyRelicTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean isBell) {
        float yShift = isBell ? 0.34F : 0.0F;
        switch (ctx) {
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                poseStack.translate(0.0F, yShift * 0.6F, -0.12F);
                poseStack.scale(0.72F, 0.72F, 0.72F);
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                poseStack.translate(0.0F, yShift * 0.5F, 0.04F);
                poseStack.scale(0.68F, 0.68F, 0.68F);
            }
            case GROUND -> {
                poseStack.translate(0.0F, isBell ? 0.48F : 0.20F, 0.0F);
                poseStack.scale(0.55F, 0.55F, 0.55F);
            }
            case HEAD -> {
                poseStack.translate(0.0F, 0.38F + yShift, 0.0F);
                poseStack.scale(0.65F, 0.65F, 0.65F);
            }
            default -> {
                poseStack.translate(0.0F, yShift * 0.65F, 0.0F);
                poseStack.scale(0.75F, 0.75F, 0.75F);
            }
        }
    }
}
