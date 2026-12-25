package cn.star.penglai.block.timber;

import cn.star.penglai.Penglai;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class PenglaiTimberBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    // 必须在方块字段初始化前声明，供 registerBlock 按稳定顺序收集
    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = new ArrayList<>();

    public static final DeferredBlock<RotatedPillarBlock> AGED_NANMU_LOG = registerBlock(
            "aged_nanmu_log", () -> new RotatedPillarBlock(nanmuStructuralProperties())
    );
    public static final DeferredBlock<RotatedPillarBlock> AGED_NANMU_PILLAR = registerBlock(
            "aged_nanmu_pillar", () -> new RotatedPillarBlock(nanmuStructuralProperties())
    );
    public static final DeferredBlock<RotatedPillarBlock> AGED_NANMU_BEAM = registerBlock(
            "aged_nanmu_beam", () -> new RotatedPillarBlock(nanmuStructuralProperties())
    );
    public static final DeferredBlock<Block> AGED_NANMU_PLANKS = registerBlock(
            "aged_nanmu_planks", () -> new Block(nanmuPlanksProperties())
    );
    public static final DeferredBlock<StairBlock> AGED_NANMU_STAIRS = registerBlock(
            "aged_nanmu_stairs", () -> new StairBlock(AGED_NANMU_PLANKS.get().defaultBlockState(), nanmuPlanksProperties())
    );
    public static final DeferredBlock<SlabBlock> AGED_NANMU_SLAB = registerBlock(
            "aged_nanmu_slab", () -> new SlabBlock(nanmuPlanksProperties())
    );
    public static final DeferredBlock<FenceBlock> AGED_NANMU_FENCE = registerBlock(
            "aged_nanmu_fence", () -> new FenceBlock(nanmuPlanksProperties())
    );
    public static final DeferredBlock<Block> CARVED_NANMU_PANEL = registerBlock(
            "carved_nanmu_panel", () -> new Block(nanmuPlanksProperties())
    );
    public static final DeferredBlock<LatticeWindowBlock> LATTICE_WINDOW_ICE = registerBlock(
            "lattice_window_ice", () -> new LatticeWindowBlock(latticeWindowProperties())
    );
    public static final DeferredBlock<LatticeWindowBlock> LATTICE_WINDOW_FRET = registerBlock(
            "lattice_window_fret", () -> new LatticeWindowBlock(latticeWindowProperties())
    );
    public static final DeferredBlock<DougongBracketBlock> NANMU_DOUGONG = registerBlock(
            "nanmu_dougong", () -> new DougongBracketBlock(nanmuStructuralProperties().noOcclusion())
    );
    public static final DeferredBlock<DougongBracketBlock> JADE_DOUGONG = registerBlock(
            "jade_dougong", () -> new DougongBracketBlock(jadeDougongProperties())
    );

    private PenglaiTimberBlocks() {
    }

    private static BlockBehaviour.Properties nanmuStructuralProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.5F, 4.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava();
    }

    private static BlockBehaviour.Properties nanmuPlanksProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD)
                .ignitedByLava();
    }

    private static BlockBehaviour.Properties latticeWindowProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .instrument(NoteBlockInstrument.BASS)
                .strength(1.5F, 2.5F)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .isViewBlocking((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .ignitedByLava();
    }

    private static BlockBehaviour.Properties jadeDougongProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.QUARTZ)
                .instrument(NoteBlockInstrument.CHIME)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.CALCITE)
                .noOcclusion();
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> factory) {
        DeferredBlock<T> block = BLOCKS.register(name, factory);
        ITEMS.registerSimpleBlockItem(name, block);
        ALL_BLOCKS.add(block);
        return block;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    public static List<DeferredBlock<? extends Block>> allBlocks() {
        return Collections.unmodifiableList(ALL_BLOCKS);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        addBlockTranslation(zh, en, AGED_NANMU_LOG, "古楠原木", "Aged Nanmu Log");
        addBlockTranslation(zh, en, AGED_NANMU_PILLAR, "古楠立柱", "Aged Nanmu Pillar");
        addBlockTranslation(zh, en, AGED_NANMU_BEAM, "古楠横梁", "Aged Nanmu Beam");
        addBlockTranslation(zh, en, AGED_NANMU_PLANKS, "古楠木板", "Aged Nanmu Planks");
        addBlockTranslation(zh, en, AGED_NANMU_STAIRS, "古楠木楼梯", "Aged Nanmu Stairs");
        addBlockTranslation(zh, en, AGED_NANMU_SLAB, "古楠木台阶", "Aged Nanmu Slab");
        addBlockTranslation(zh, en, AGED_NANMU_FENCE, "古楠木栅栏", "Aged Nanmu Fence");
        addBlockTranslation(zh, en, CARVED_NANMU_PANEL, "古楠雕花壁板", "Carved Nanmu Panel");
        addBlockTranslation(zh, en, LATTICE_WINDOW_ICE, "冰裂纹花窗", "Ice-Crackle Lattice Window");
        addBlockTranslation(zh, en, LATTICE_WINDOW_FRET, "回字纹花窗", "Fretwork Lattice Window");
        addBlockTranslation(zh, en, NANMU_DOUGONG, "古楠斗拱", "Nanmu Dougong Bracket");
        addBlockTranslation(zh, en, JADE_DOUGONG, "白玉斗拱", "Jade Dougong Bracket");
    }

    private static void addBlockTranslation(BiConsumer<String, String> zh, BiConsumer<String, String> en,
                                            DeferredBlock<? extends Block> block, String zhName, String enName) {
        String key = "block." + Penglai.MODID + "." + block.getId().getPath();
        zh.accept(key, zhName);
        en.accept(key, enName);
    }
}
