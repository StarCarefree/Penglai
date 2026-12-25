package cn.star.penglai.client.renderer.block;

import cn.star.penglai.farm.CultivatedHerbBlock;
import cn.star.penglai.farm.CultivatedHerbBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class CultivatedHerbBlockEntityRenderer implements BlockEntityRenderer<CultivatedHerbBlockEntity> {
    private static final int MAX_STACK_CACHE = 512;
    // renderStatic 只读 ItemStack；按物品 ID 复用不可变展示栈，避免成片灵田每帧堆分配
    private static final Map<ResourceLocation, ItemStack> DISPLAY_STACK_CACHE = new ConcurrentHashMap<>();

    public CultivatedHerbBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CultivatedHerbBlockEntity be,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight,
                       int packedOverlay) {
        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        ItemStack stack = resolveDisplayStack(be.plantedItemId());
        if (stack.isEmpty()) {
            return;
        }
        BlockState state = be.getBlockState();
        int age = state.getBlock() instanceof CultivatedHerbBlock
                ? state.getValue(CultivatedHerbBlock.AGE)
                : 0;
        float scale = 0.38F + age * 0.19F;
        float bob;
        float spin;
        if (age >= 3) {
            float time = level.getGameTime() + partialTick;
            bob = 0.06F * Mth.sin(time * 0.1F);
            spin = (time * 1.4F) % 360.0F;
        } else {
            BlockPos pos = be.getBlockPos();
            bob = 0.0F;
            spin = 22.5F * (pos.getX() + pos.getZ());
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0.25 + age * 0.11 + bob, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                packedLight,
                packedOverlay,
                poseStack,
                bufferSource,
                level,
                0
        );
        poseStack.popPose();
    }

    private static ItemStack resolveDisplayStack(ResourceLocation itemId) {
        ItemStack cached = DISPLAY_STACK_CACHE.get(itemId);
        if (cached != null) {
            return cached;
        }
        if (DISPLAY_STACK_CACHE.size() >= MAX_STACK_CACHE) {
            DISPLAY_STACK_CACHE.clear();
        }
        return DISPLAY_STACK_CACHE.computeIfAbsent(itemId, id -> {
            Optional<Item> opt = BuiltInRegistries.ITEM.getOptional(id);
            return opt.map(ItemStack::new).orElse(ItemStack.EMPTY);
        });
    }

    public static void clearCache() {
        DISPLAY_STACK_CACHE.clear();
    }
}
