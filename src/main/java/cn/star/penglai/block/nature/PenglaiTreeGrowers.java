package cn.star.penglai.block.nature;

import cn.star.penglai.Penglai;
import cn.star.penglai.worldgen.feature.PenglaiFeatures;
import java.util.Optional;
import net.minecraft.world.level.block.grower.TreeGrower;

public final class PenglaiTreeGrowers {
    public static final TreeGrower PENGLAI_PEACH = new TreeGrower(
            Penglai.MODID + ":penglai_peach",
            Optional.empty(),
            Optional.of(PenglaiFeatures.CFG_CHERRY_TREE),
            Optional.empty()
    );

    public static final TreeGrower AZURE_PINE = new TreeGrower(
            Penglai.MODID + ":azure_pine",
            Optional.empty(),
            Optional.of(PenglaiFeatures.CFG_JADE_SPRUCE),
            Optional.empty()
    );

    private PenglaiTreeGrowers() {
    }
}
