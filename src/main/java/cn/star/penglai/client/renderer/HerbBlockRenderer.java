package cn.star.penglai.client.renderer;

import cn.star.penglai.herb.HerbBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

import java.util.Arrays;

public final class HerbBlockRenderer extends GeoBlockRenderer<HerbBlockEntity> {
    private static final int CACHE_SIZE = 512;
    private static final int CACHE_MASK = CACHE_SIZE - 1;
    private static final Quaternionf[] YAW_QUATERNIONS = new Quaternionf[16];
    // 不可变槽位记录保证单引用原子读写，避免多线程预览时发生撕裂读
    private static final PlacementEntry[] PLACEMENT_CACHE = new PlacementEntry[CACHE_SIZE];

    static {
        for (int i = 0; i < 16; i++) {
            YAW_QUATERNIONS[i] = Axis.YP.rotationDegrees(i * 22.5F);
        }
    }

    private record PlacementEntry(long posLong, BlockState state, float ox, float oy, float oz, int yawIndex) {
    }

    public HerbBlockRenderer() {
        super(new HerbGeoModel());
    }

    @Override
    public void preRender(PoseStack poseStack,
                          HerbBlockEntity animatable,
                          BakedGeoModel model,
                          @Nullable MultiBufferSource bufferSource,
                          @Nullable VertexConsumer buffer,
                          boolean isReRender,
                          float partialTick,
                          int packedLight,
                          int packedOverlay,
                          int colour) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, colour);
        if (!isReRender) {
            BlockPos pos = animatable.getBlockPos();
            Level level = animatable.getLevel();
            if (level != null) {
                BlockState state = animatable.getBlockState();
                long posLong = pos.asLong();
                int slot = mixSlot(posLong);
                PlacementEntry entry = PLACEMENT_CACHE[slot];
                if (entry == null || entry.posLong != posLong || entry.state != state) {
                    Vec3 offset = state.getOffset(level, pos);
                    int yawIdx = (int) (Mth.getSeed(pos.getX(), pos.getY(), pos.getZ()) & 15L);
                    entry = new PlacementEntry(posLong, state,
                            (float) (offset.x * 0.65), (float) offset.y, (float) (offset.z * 0.65), yawIdx);
                    PLACEMENT_CACHE[slot] = entry;
                }
                poseStack.translate(entry.ox, entry.oy, entry.oz);
                poseStack.mulPose(YAW_QUATERNIONS[entry.yawIndex]);
            } else {
                int yawIdx = (int) (Mth.getSeed(pos.getX(), pos.getY(), pos.getZ()) & 15L);
                poseStack.mulPose(YAW_QUATERNIONS[yawIdx]);
            }
        }
    }

    public static void clearWorldCache() {
        Arrays.fill(PLACEMENT_CACHE, null);
    }

    private static int mixSlot(long posLong) {
        long h = posLong ^ (posLong >>> 33);
        h *= 0xff51afd7ed558ccdL;
        h ^= (h >>> 33);
        return (int) h & CACHE_MASK;
    }
}
