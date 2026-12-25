package cn.star.penglai.block.flora;

import cn.star.penglai.Penglai;
import cn.star.penglai.worldgen.feature.PenglaiFeatures;
import java.util.Optional;
import net.minecraft.world.level.block.grower.TreeGrower;

public final class PenglaiFloraTreeGrowers {
    public static final TreeGrower GINKGO = new TreeGrower(
            Penglai.MODID + ":ginkgo",
            Optional.empty(),
            Optional.of(PenglaiFeatures.CFG_GINKGO_TREE),
            Optional.empty()
    );

    public static final TreeGrower WILLOW = new TreeGrower(
            Penglai.MODID + ":willow",
            Optional.empty(),
            Optional.of(PenglaiFeatures.CFG_WILLOW_TREE),
            Optional.empty()
    );

    private PenglaiFloraTreeGrowers() {
    }
}
