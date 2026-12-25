package cn.star.penglai.block.nature;

import cn.star.penglai.Penglai;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PenglaiNatureBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredBlock<RotatedPillarBlock> PENGLAI_PEACH_LOG = registerBlock(
            "penglai_peach_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_LOG)));
    public static final DeferredBlock<RotatedPillarBlock> PENGLAI_PEACH_WOOD = registerBlock(
            "penglai_peach_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_WOOD)));
    public static final DeferredBlock<Block> PENGLAI_PEACH_PLANKS = registerBlock(
            "penglai_peach_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_PLANKS)));
    public static final DeferredBlock<LeavesBlock> PENGLAI_PEACH_LEAVES = registerBlock(
            "penglai_peach_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_LEAVES)));
    public static final DeferredBlock<SaplingBlock> PENGLAI_PEACH_SAPLING = registerBlock(
            "penglai_peach_sapling", () -> new SaplingBlock(PenglaiTreeGrowers.PENGLAI_PEACH,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_SAPLING)));
    public static final DeferredBlock<StairBlock> PENGLAI_PEACH_STAIRS = registerBlock(
            "penglai_peach_stairs", () -> new StairBlock(PENGLAI_PEACH_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_STAIRS)));
    public static final DeferredBlock<SlabBlock> PENGLAI_PEACH_SLAB = registerBlock(
            "penglai_peach_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_SLAB)));
    public static final DeferredBlock<FenceBlock> PENGLAI_PEACH_FENCE = registerBlock(
            "penglai_peach_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_FENCE)));

    public static final DeferredBlock<RotatedPillarBlock> AZURE_PINE_LOG = registerBlock(
            "azure_pine_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_LOG)));
    public static final DeferredBlock<RotatedPillarBlock> AZURE_PINE_WOOD = registerBlock(
            "azure_pine_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_WOOD)));
    public static final DeferredBlock<Block> AZURE_PINE_PLANKS = registerBlock(
            "azure_pine_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS)));
    public static final DeferredBlock<LeavesBlock> AZURE_PINE_LEAVES = registerBlock(
            "azure_pine_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_LEAVES)));
    public static final DeferredBlock<SaplingBlock> AZURE_PINE_SAPLING = registerBlock(
            "azure_pine_sapling", () -> new SaplingBlock(PenglaiTreeGrowers.AZURE_PINE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_SAPLING)));
    public static final DeferredBlock<StairBlock> AZURE_PINE_STAIRS = registerBlock(
            "azure_pine_stairs", () -> new StairBlock(AZURE_PINE_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_STAIRS)));
    public static final DeferredBlock<SlabBlock> AZURE_PINE_SLAB = registerBlock(
            "azure_pine_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_SLAB)));
    public static final DeferredBlock<FenceBlock> AZURE_PINE_FENCE = registerBlock(
            "azure_pine_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_FENCE)));

    public static final DeferredBlock<Block> IMMORTAL_JADE_ROCK = registerBlock(
            "immortal_jade_rock", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE)
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops()));
    // 用普通土块承载苔藓质感，避免原版 MossBlock 骨粉扩散原版苔藓破坏地貌
    public static final DeferredBlock<Block> SPIRIT_MOSS_SOIL = registerBlock(
            "spirit_moss_soil", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)
                    .mapColor(MapColor.COLOR_CYAN)
                    .sound(SoundType.MOSS)));
    public static final DeferredBlock<FlowerBlock> SPIRIT_ORCHID = registerBlock(
            "spirit_orchid", () -> new FlowerBlock(MobEffects.REGENERATION, 6.0F,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BLUE_ORCHID)));
    public static final DeferredBlock<FlowerBlock> MIST_LILY = registerBlock(
            "mist_lily", () -> new FlowerBlock(MobEffects.NIGHT_VISION, 6.0F,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LILY_OF_THE_VALLEY)));

    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = List.of(
            PENGLAI_PEACH_LOG,
            PENGLAI_PEACH_WOOD,
            PENGLAI_PEACH_PLANKS,
            PENGLAI_PEACH_LEAVES,
            PENGLAI_PEACH_SAPLING,
            PENGLAI_PEACH_STAIRS,
            PENGLAI_PEACH_SLAB,
            PENGLAI_PEACH_FENCE,
            AZURE_PINE_LOG,
            AZURE_PINE_WOOD,
            AZURE_PINE_PLANKS,
            AZURE_PINE_LEAVES,
            AZURE_PINE_SAPLING,
            AZURE_PINE_STAIRS,
            AZURE_PINE_SLAB,
            AZURE_PINE_FENCE,
            IMMORTAL_JADE_ROCK,
            SPIRIT_MOSS_SOIL,
            SPIRIT_ORCHID,
            MIST_LILY
    );

    private PenglaiNatureBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    public static List<DeferredBlock<? extends Block>> allBlocks() {
        return ALL_BLOCKS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        addBlockTranslation(zh, en, "penglai_peach_log", "蓬莱桃木原木", "Penglai Peach Log");
        addBlockTranslation(zh, en, "penglai_peach_wood", "蓬莱桃木", "Penglai Peach Wood");
        addBlockTranslation(zh, en, "penglai_peach_planks", "蓬莱桃木板", "Penglai Peach Planks");
        addBlockTranslation(zh, en, "penglai_peach_leaves", "蓬莱桃叶", "Penglai Peach Leaves");
        addBlockTranslation(zh, en, "penglai_peach_sapling", "蓬莱桃木树苗", "Penglai Peach Sapling");
        addBlockTranslation(zh, en, "penglai_peach_stairs", "蓬莱桃木楼梯", "Penglai Peach Stairs");
        addBlockTranslation(zh, en, "penglai_peach_slab", "蓬莱桃木台阶", "Penglai Peach Slab");
        addBlockTranslation(zh, en, "penglai_peach_fence", "蓬莱桃木栅栏", "Penglai Peach Fence");

        addBlockTranslation(zh, en, "azure_pine_log", "青冥仙松原木", "Azure Pine Log");
        addBlockTranslation(zh, en, "azure_pine_wood", "青冥仙松木", "Azure Pine Wood");
        addBlockTranslation(zh, en, "azure_pine_planks", "青冥仙松木板", "Azure Pine Planks");
        addBlockTranslation(zh, en, "azure_pine_leaves", "青冥松叶", "Azure Pine Leaves");
        addBlockTranslation(zh, en, "azure_pine_sapling", "青冥仙松树苗", "Azure Pine Sapling");
        addBlockTranslation(zh, en, "azure_pine_stairs", "青冥仙松楼梯", "Azure Pine Stairs");
        addBlockTranslation(zh, en, "azure_pine_slab", "青冥仙松台阶", "Azure Pine Slab");
        addBlockTranslation(zh, en, "azure_pine_fence", "青冥仙松栅栏", "Azure Pine Fence");

        addBlockTranslation(zh, en, "immortal_jade_rock", "仙玉岩", "Immortal Jade Rock");
        addBlockTranslation(zh, en, "spirit_moss_soil", "灵苔土", "Spirit Moss Soil");
        addBlockTranslation(zh, en, "spirit_orchid", "灵兰", "Spirit Orchid");
        addBlockTranslation(zh, en, "mist_lily", "雾百合", "Mist Lily");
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
