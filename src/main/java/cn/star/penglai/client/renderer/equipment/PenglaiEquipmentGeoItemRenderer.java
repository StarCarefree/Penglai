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
            float tpPitchX, float tpYawY, float tpRollZ,
            float tpScale,
            float groundY, float groundScale
    ) {
    }

    // V4 刚性几何约定：握持中心严格在 (0,0,0)；近战/弓/杖主轴 +Y，扁面 YZ，锋口/弓背/枝头 -Z，刀背/弓弦 +Z；
    // 扇/盾在 XY，盾面 -Z。站立手持 ArmPose.ITEM 下 rightArm.xRot=-18°，hand+Y 已前抬 +18°、hand+Z 为上。
    private static final Map<String, HandPoseSpec> ITEM_SPECS = Map.ofEntries(
            // Y:[-5.5, 19.5] 25u；1P 近景大气握持、柄底自然没入右下屏幕，3P 匹配原版长剑霸气体量
            Map.entry("qingfeng_spirit_sword", new HandPoseSpec(
                    0.32F, -0.30F, -0.14F, -16.0F, 18.0F, -6.0F, 0.86F,
                    0.0F, 0.0F, 0.0F, 22.0F, 0.0F, 0.0F, 1.05F,
                    0.24F, 0.62F)),
            // Y:[-6.0, 21.0] 27u
            Map.entry("huangyan_spirit_sword", new HandPoseSpec(
                    0.32F, -0.32F, -0.14F, -16.0F, 18.0F, -6.0F, 0.84F,
                    0.0F, 0.0F, 0.0F, 24.0F, 0.0F, 0.0F, 1.02F,
                    0.24F, 0.60F)),
            // Y:[-6.0, 22.0] 28u
            Map.entry("zhenlong_yuangu_sword", new HandPoseSpec(
                    0.32F, -0.34F, -0.14F, -16.0F, 18.0F, -6.0F, 0.82F,
                    0.0F, 0.0F, 0.0F, 24.0F, 0.0F, 0.0F, 1.02F,
                    0.24F, 0.58F)),
            // Y:[-5.5, 21.5] 27u，单刃朝 -Z，tpYawY=0 使锋口朝前下方劈砍面
            Map.entry("wushang_bian_blade", new HandPoseSpec(
                    0.32F, -0.32F, -0.14F, -16.0F, 20.0F, -6.0F, 0.84F,
                    0.0F, 0.0F, 0.0F, 24.0F, 0.0F, 0.0F, 1.04F,
                    0.24F, 0.60F)),
            // Y:[-6.5, 17.5] 24u，主斧刃朝 -Z
            Map.entry("liekong_heavy_axe", new HandPoseSpec(
                    0.32F, -0.26F, -0.16F, -18.0F, 20.0F, -6.0F, 0.88F,
                    0.0F, 0.0F, 0.0F, 20.0F, 0.0F, 0.0F, 1.08F,
                    0.26F, 0.62F)),
            // Y:[-9.0, 22.0] 31u，月牙侧刃朝 -Z
            Map.entry("liuyun_halberd", new HandPoseSpec(
                    0.34F, -0.34F, -0.16F, -18.0F, 20.0F, -5.0F, 0.80F,
                    0.0F, 0.0F, 0.0F, 28.0F, 0.0F, 0.0F, 0.96F,
                    0.30F, 0.56F)),
            // Y:[-8.0, 20.0] 28u，枝头前探 -Z，3P 抬升至 74° 威严拄持
            Map.entry("shenliu_branch_staff", new HandPoseSpec(
                    0.32F, -0.30F, -0.16F, -14.0F, 16.0F, -4.0F, 0.80F,
                    0.02F, 0.02F, 0.06F, 56.0F, 0.0F, 0.0F, 0.96F,
                    0.28F, 0.58F)),
            // Y:[-10.5, 10.5] YZ 面，弓背与箭尖严格朝 -Z，弓弦在 +Z；3P 扣紧拳前沿且弦离袖口
            Map.entry("luoxing_spirit_bow", new HandPoseSpec(
                    0.23F, 0.12F, -0.20F, -6.0F, 8.0F, 0.0F, 0.68F,
                    0.09F, 0.09F, 0.02F, 72.0F, 0.0F, 0.0F, 0.90F,
                    0.38F, 0.60F)),
            // Y:[-3.5, 13.5] XY 面展开；1P fpYawY 取负令扇面正对玩家
            Map.entry("qianhe_feather_fan", new HandPoseSpec(
                    0.28F, -0.14F, -0.16F, -12.0F, -22.0F, -6.0F, 0.78F,
                    0.04F, 0.02F, 0.04F, 48.0F, 24.0F, 0.0F, 0.96F,
                    0.20F, 0.64F)),
            // X:[-6,6] Y:[-8,8] XY 面，玄武盾面朝 -Z，贴拳护臂零细缝
            Map.entry("xuanwu_zhenyue_shield", new HandPoseSpec(
                    0.36F, -0.08F, -0.18F, -4.0F, 20.0F, 0.0F, 0.74F,
                    0.11F, 0.07F, 0.07F, 72.0F, -16.0F, 0.0F, 0.90F,
                    0.30F, 0.62F)),
            // X/Z:[-2.7,2.7] Y:[-3.8,9.55] 瓶口朝 +Y，稳托掌心前侧
            Map.entry("qinglian_pure_vase", new HandPoseSpec(
                    0.28F, -0.04F, -0.18F, -6.0F, 16.0F, 0.0F, 0.70F,
                    0.02F, 0.09F, 0.19F, 72.0F, 15.0F, 0.0F, 0.78F,
                    0.20F, 0.62F)),
            // X/Z:[-4.5,4.5] Y:[-10.9,2] 1P 内收防右缘裁切，3P 提环咬入拳底且防穿腿
            Map.entry("qingming_immortal_bell", new HandPoseSpec(
                    0.20F, 0.24F, -0.20F, -6.0F, 16.0F, 0.0F, 0.54F,
                    0.05F, 0.07F, 0.05F, 72.0F, 12.0F, 0.0F, 0.74F,
                    0.42F, 0.58F))
    );

    private static final HandPoseSpec DEFAULT_WEAPON_SPEC = new HandPoseSpec(
            0.32F, -0.30F, -0.14F, -16.0F, 18.0F, -6.0F, 0.84F,
            0.0F, 0.0F, 0.0F, 24.0F, 0.0F, 0.0F, 1.02F,
            0.24F, 0.60F);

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
        switch (ctx) {
            case FIRST_PERSON_RIGHT_HAND -> applyFirstPerson(poseStack, false);
            case FIRST_PERSON_LEFT_HAND -> applyFirstPerson(poseStack, true);
            case THIRD_PERSON_RIGHT_HAND -> applyThirdPerson(poseStack, false);
            case THIRD_PERSON_LEFT_HAND -> applyThirdPerson(poseStack, true);
            case GROUND -> {
                poseStack.translate(0.0F, spec.groundY, 0.0F);
                poseStack.scale(spec.groundScale, spec.groundScale, spec.groundScale);
            }
            case FIXED -> {
                // 新版刃面/弓面在 YZ 平面：先 ZP(-45) 再 YP(90) 使完整轮廓斜置朝向展示框正前方
                if (profile == DisplayProfile.SWORD || profile == DisplayProfile.AXE
                        || profile == DisplayProfile.HALBERD || profile == DisplayProfile.STAFF) {
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0F));
                    poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                } else if (profile == DisplayProfile.BOW) {
                    poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                } else if (profile == DisplayProfile.SHIELD) {
                    poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                }
                float s = Math.min(0.68F, spec.tpScale * 0.88F);
                poseStack.scale(s, s, s);
            }
            case HEAD -> {
                float yOff = profile == DisplayProfile.BELL ? 0.62F : 0.35F;
                poseStack.translate(0.0F, yOff, 0.0F);
                poseStack.scale(0.60F, 0.60F, 0.60F);
            }
            default -> poseStack.scale(spec.tpScale, spec.tpScale, spec.tpScale);
        }
    }

    private void applyFirstPerson(PoseStack poseStack, boolean left) {
        poseStack.translate(left ? -spec.fpX : spec.fpX, spec.fpY, spec.fpZ);
        if (spec.fpYawY != 0.0F) {
            poseStack.mulPose(Axis.YP.rotationDegrees(left ? -spec.fpYawY : spec.fpYawY));
        }
        if (spec.fpPitchX != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(spec.fpPitchX));
        }
        if (spec.fpRollZ != 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(left ? spec.fpRollZ : -spec.fpRollZ));
        }
        poseStack.scale(spec.fpScale, spec.fpScale, spec.fpScale);
    }

    private void applyThirdPerson(PoseStack poseStack, boolean left) {
        poseStack.translate(left ? -spec.tpX : spec.tpX, spec.tpY, spec.tpZ);
        if (spec.tpPitchX != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(spec.tpPitchX));
        }
        if (spec.tpYawY != 0.0F) {
            poseStack.mulPose(Axis.YP.rotationDegrees(left ? -spec.tpYawY : spec.tpYawY));
        }
        if (spec.tpRollZ != 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(left ? -spec.tpRollZ : spec.tpRollZ));
        }
        poseStack.scale(spec.tpScale, spec.tpScale, spec.tpScale);
    }
}
