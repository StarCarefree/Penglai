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

import java.util.Map;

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

    private record HandPoseSpec(
            float fpX, float fpY, float fpZ,
            float fpPitchX, float fpYawY, float fpRollZ,
            float fpScale,
            float tpX, float tpY, float tpZ,
            float tpPitchX, float tpYawY,
            float tpScale,
            float groundY, float groundScale
    ) {
    }

    // 依各装备 .geo.json 实测包围盒与握柄位置逐件归一化；3P HAND 空间已含原版 XP(-90)+YP(180)
    private static final Map<String, HandPoseSpec> ITEM_SPECS = Map.ofEntries(
            // Y:[-10.8, 22.3] 长 33.1u
            Map.entry("qingfeng_spirit_sword", new HandPoseSpec(
                    0.30F, -0.28F, -0.26F, -8.0F, 90.0F, 26.0F, 0.56F,
                    0.0F, -0.02F, 0.04F, 62.0F, 90.0F, 0.78F,
                    0.18F, 0.52F)),
            // Y:[-9.4, 18.5] 长 28.0u，宽刃在 XY 平面，YP(90) 竖立劈砍面
            Map.entry("liekong_heavy_axe", new HandPoseSpec(
                    0.25F, -0.06F, -0.22F, -8.0F, 76.0F, 26.0F, 0.62F,
                    0.0F, -0.02F, 0.04F, 60.0F, 90.0F, 0.78F,
                    0.20F, 0.52F)),
            // Y:[-13.7, 23.5] 长 37.2u
            Map.entry("liuyun_halberd", new HandPoseSpec(
                    0.26F, -0.10F, -0.26F, -8.0F, 78.0F, 26.0F, 0.56F,
                    0.0F, -0.02F, 0.05F, 64.0F, 90.0F, 0.66F,
                    0.18F, 0.46F)),
            // Y:[-7.9, 18.5] 长 26.4u，扇面在 XY 平面，YP(35) 斜展朝前
            Map.entry("qianhe_feather_fan", new HandPoseSpec(
                    0.26F, -0.08F, -0.24F, -10.0F, 18.0F, 18.0F, 0.56F,
                    0.02F, 0.0F, 0.04F, 72.0F, 35.0F, 0.76F,
                    0.18F, 0.54F)),
            // Y:[-6.7, 35.2] 长 41.9u
            Map.entry("huangyan_spirit_sword", new HandPoseSpec(
                    0.28F, -0.18F, -0.26F, -8.0F, 76.0F, 26.0F, 0.48F,
                    0.0F, -0.03F, 0.04F, 62.0F, 90.0F, 0.60F,
                    0.16F, 0.44F)),
            // Y:[-6.7, 43.3] 长 50.0u
            Map.entry("zhenlong_yuangu_sword", new HandPoseSpec(
                    0.28F, -0.20F, -0.26F, -8.0F, 76.0F, 26.0F, 0.44F,
                    0.0F, -0.03F, 0.04F, 62.0F, 90.0F, 0.50F,
                    0.14F, 0.38F)),
            // Y:[-4.6, 27.0] 长 31.6u
            Map.entry("wushang_bian_blade", new HandPoseSpec(
                    0.30F, -0.28F, -0.26F, -8.0F, 90.0F, 26.0F, 0.50F,
                    0.0F, -0.02F, 0.04F, 60.0F, 90.0F, 0.68F,
                    0.18F, 0.50F)),
            // Y:[-14.5, 22.2] 长 36.7u，X:[-10.1, 10.1] 宽冠，近竖直高举防拖地
            Map.entry("shenliu_branch_staff", new HandPoseSpec(
                    0.26F, -0.08F, -0.26F, -14.0F, 30.0F, 10.0F, 0.50F,
                    0.02F, 0.0F, 0.06F, 80.0F, 35.0F, 0.62F,
                    0.22F, 0.46F)),
            // X:[-9.5, 9.5] Y:[-7.3, 7.3] Z:[-6.1, 0.5] 盾面在 -Z，XP(+90) 立起正朝前方
            Map.entry("xuanwu_zhenyue_shield", new HandPoseSpec(
                    0.28F, -0.04F, -0.26F, 2.0F, 152.0F, 0.0F, 0.54F,
                    0.08F, 0.02F, 0.08F, 90.0F, -24.0F, 0.66F,
                    0.25F, 0.50F)),
            // Y:[-5.8, 11.3] 瓶口朝 +Y，XP(+90) 竖立托于掌心
            Map.entry("qinglian_pure_vase", new HandPoseSpec(
                    0.24F, 0.02F, -0.22F, 8.0F, 20.0F, 0.0F, 0.58F,
                    0.0F, 0.02F, 0.20F, 90.0F, 15.0F, 0.56F,
                    0.20F, 0.52F)),
            // Y:[-13.6, 1.8] 钟身向下垂 13.6u，HAND +Z(上) 抬升 0.42F 防切大腿
            Map.entry("qingming_immortal_bell", new HandPoseSpec(
                    0.24F, 0.28F, -0.24F, 0.0F, 20.0F, 0.0F, 0.48F,
                    0.0F, 0.04F, 0.42F, 90.0F, 15.0F, 0.48F,
                    0.46F, 0.48F)),
            // Y:[-15.5, 15.5] star_arrow X:[-8.8, 13.9] 箭尖在 +X，YP(+90) 左右手均指向正前
            Map.entry("luoxing_spirit_bow", new HandPoseSpec(
                    0.22F, -0.08F, -0.22F, -8.0F, 92.0F, 0.0F, 0.54F,
                    0.0F, 0.06F, 0.06F, 98.0F, 90.0F, 0.64F,
                    0.26F, 0.48F))
    );

    private static final HandPoseSpec DEFAULT_WEAPON_SPEC = new HandPoseSpec(
            0.24F, -0.26F, -0.22F, -24.0F, 90.0F, 12.0F, 0.58F,
            0.0F, -0.02F, 0.04F, 62.0F, 90.0F, 0.72F,
            0.18F, 0.50F);

    private final String itemId;
    private final DisplayProfile profile;
    private final HandPoseSpec spec;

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
        this.spec = ITEM_SPECS.getOrDefault(itemId, DEFAULT_WEAPON_SPEC);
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
        boolean isBow = profile == DisplayProfile.BOW;
        switch (ctx) {
            case FIRST_PERSON_RIGHT_HAND -> applyFirstPerson(poseStack, false, isBow);
            case FIRST_PERSON_LEFT_HAND -> applyFirstPerson(poseStack, true, isBow);
            case THIRD_PERSON_RIGHT_HAND -> applyThirdPerson(poseStack, false, isBow);
            case THIRD_PERSON_LEFT_HAND -> applyThirdPerson(poseStack, true, isBow);
            case GROUND -> {
                poseStack.translate(0.0F, spec.groundY, 0.0F);
                poseStack.scale(spec.groundScale, spec.groundScale, spec.groundScale);
            }
            case FIXED -> {
                if (profile == DisplayProfile.SWORD || profile == DisplayProfile.AXE
                        || profile == DisplayProfile.HALBERD || profile == DisplayProfile.STAFF) {
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0F));
                }
                float s = Math.min(0.64F, spec.tpScale * 0.90F);
                poseStack.scale(s, s, s);
            }
            case HEAD -> {
                float yOff = profile == DisplayProfile.BELL ? 0.68F : 0.35F;
                poseStack.translate(0.0F, yOff, 0.0F);
                poseStack.scale(0.60F, 0.60F, 0.60F);
            }
            default -> poseStack.scale(spec.tpScale, spec.tpScale, spec.tpScale);
        }
    }

    private void applyFirstPerson(PoseStack poseStack, boolean left, boolean isBow) {
        poseStack.translate(left ? -spec.fpX : spec.fpX, spec.fpY, spec.fpZ);
        // 箭尖沿 +X：左右手均需 YP(+90° 左右) 才能指向屏幕 -Z 前方，不可取负
        float yaw = isBow ? (left ? 88.0F : spec.fpYawY) : (left ? -spec.fpYawY : spec.fpYawY);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        if (spec.fpPitchX != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(spec.fpPitchX));
        }
        if (spec.fpRollZ != 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(left ? spec.fpRollZ : -spec.fpRollZ));
        }
        poseStack.scale(spec.fpScale, spec.fpScale, spec.fpScale);
    }

    private void applyThirdPerson(PoseStack poseStack, boolean left, boolean isBow) {
        poseStack.translate(left ? -spec.tpX : spec.tpX, spec.tpY, spec.tpZ);
        poseStack.mulPose(Axis.XP.rotationDegrees(spec.tpPitchX));
        float yaw = isBow ? spec.tpYawY : (left ? -spec.tpYawY : spec.tpYawY);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.scale(spec.tpScale, spec.tpScale, spec.tpScale);
    }
}
