package cn.star.penglai.block.flora;

import cn.star.penglai.Penglai;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PenglaiFloraBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredBlock<RotatedPillarBlock> GINKGO_LOG = registerBlock(
            "ginkgo_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.WOOD)));
    public static final DeferredBlock<RotatedPillarBlock> GINKGO_WOOD = registerBlock(
            "ginkgo_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                    .mapColor(MapColor.WOOD)));
    public static final DeferredBlock<Block> GINKGO_PLANKS = registerBlock(
            "ginkgo_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.SAND)));
    public static final DeferredBlock<LeavesBlock> GINKGO_LEAVES = registerBlock(
            "ginkgo_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                    .mapColor(MapColor.TERRACOTTA_YELLOW)));
    public static final DeferredBlock<SaplingBlock> GINKGO_SAPLING = registerBlock(
            "ginkgo_sapling", () -> new SaplingBlock(PenglaiFloraTreeGrowers.GINKGO,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
                            .mapColor(MapColor.TERRACOTTA_YELLOW)));
    public static final DeferredBlock<StairBlock> GINKGO_STAIRS = registerBlock(
            "ginkgo_stairs", () -> new StairBlock(GINKGO_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
                            .mapColor(MapColor.SAND)));
    public static final DeferredBlock<SlabBlock> GINKGO_SLAB = registerBlock(
            "ginkgo_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                    .mapColor(MapColor.SAND)));
    public static final DeferredBlock<FenceBlock> GINKGO_FENCE = registerBlock(
            "ginkgo_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
                    .mapColor(MapColor.SAND)));

    public static final DeferredBlock<RotatedPillarBlock> WILLOW_LOG = registerBlock(
            "willow_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.PODZOL)));
    public static final DeferredBlock<Block> WILLOW_PLANKS = registerBlock(
            "willow_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)));
    public static final DeferredBlock<LeavesBlock> WILLOW_LEAVES = registerBlock(
            "willow_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                    .mapColor(MapColor.PLANT)));
    public static final DeferredBlock<SaplingBlock> WILLOW_SAPLING = registerBlock(
            "willow_sapling", () -> new SaplingBlock(PenglaiFloraTreeGrowers.WILLOW,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
                            .mapColor(MapColor.PLANT)));
    public static final DeferredBlock<WillowDrapeBlock> WILLOW_DRAPE = registerBlock(
            "willow_drape", () -> new WillowDrapeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.VINE)
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)));

    // 使用普通方块承载潮汐淤沙，避免重力下落导致滩涂悬空塌方
    public static final DeferredBlock<Block> COASTAL_SILT_SAND = registerBlock(
            "coastal_silt_sand", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)
                    .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final DeferredBlock<Block> MOSSY_CLIFF_STONE = registerBlock(
            "mossy_cliff_stone", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .mapColor(MapColor.STONE)
                    .strength(1.8F, 6.0F)
                    .requiresCorrectToolForDrops()));
    public static final DeferredBlock<CoastalReedBlock> COASTAL_REED = registerBlock(
            "coastal_reed", () -> new CoastalReedBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)));

    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = List.of(
            GINKGO_LOG,
            GINKGO_WOOD,
            GINKGO_PLANKS,
            GINKGO_LEAVES,
            GINKGO_SAPLING,
            GINKGO_STAIRS,
            GINKGO_SLAB,
            GINKGO_FENCE,
            WILLOW_LOG,
            WILLOW_PLANKS,
            WILLOW_LEAVES,
            WILLOW_SAPLING,
            WILLOW_DRAPE,
            COASTAL_SILT_SAND,
            MOSSY_CLIFF_STONE,
            COASTAL_REED
    );

    private PenglaiFloraBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    public static List<DeferredBlock<? extends Block>> allBlocks() {
        return ALL_BLOCKS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        addBlockTranslation(zh, en, "ginkgo_log", "银杏原木", "Ginkgo Log");
        addBlockTranslation(zh, en, "ginkgo_wood", "银杏木", "Ginkgo Wood");
        addBlockTranslation(zh, en, "ginkgo_planks", "银杏木板", "Ginkgo Planks");
        addBlockTranslation(zh, en, "ginkgo_leaves", "银杏叶", "Ginkgo Leaves");
        addBlockTranslation(zh, en, "ginkgo_sapling", "银杏树苗", "Ginkgo Sapling");
        addBlockTranslation(zh, en, "ginkgo_stairs", "银杏木楼梯", "Ginkgo Stairs");
        addBlockTranslation(zh, en, "ginkgo_slab", "银杏木台阶", "Ginkgo Slab");
        addBlockTranslation(zh, en, "ginkgo_fence", "银杏木栅栏", "Ginkgo Fence");

        addBlockTranslation(zh, en, "willow_log", "垂柳原木", "Willow Log");
        addBlockTranslation(zh, en, "willow_planks", "垂柳木板", "Willow Planks");
        addBlockTranslation(zh, en, "willow_leaves", "垂柳叶", "Willow Leaves");
        addBlockTranslation(zh, en, "willow_sapling", "垂柳树苗", "Willow Sapling");
        addBlockTranslation(zh, en, "willow_drape", "垂柳帘", "Willow Drape");

        addBlockTranslation(zh, en, "coastal_silt_sand", "潮汐淤沙", "Coastal Silt Sand");
        addBlockTranslation(zh, en, "mossy_cliff_stone", "苍苔崖石", "Mossy Cliff Stone");
        addBlockTranslation(zh, en, "coastal_reed", "海畔芦苇", "Coastal Reed");
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> blockSupplier) {
        DeferredBlock<T> block = BLOCKS.register(name, blockSupplier);
        ITEMS.registerSimpleBlockItem(name, block);
        return block;
    }

    private static void addBlockTranslation(
            BiConsumer<String, String> zh,
            BiConsumer<String, String> en,
            String id,
            String zhName,
            String enName) {
        String key = "block." + Penglai.MODID + "." + id;
        zh.accept(key, zhName);
        en.accept(key, enName);
    }
}
