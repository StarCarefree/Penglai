package cn.star.penglai.block.prop;

import cn.star.penglai.Penglai;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class PenglaiPropBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    // 必须在方块字段初始化前声明，供 registerBlock 按稳定顺序收集
    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = new ArrayList<>();

    public static final DeferredBlock<StoneCourtyardLanternBlock> STONE_COURTYARD_LANTERN = registerBlock(
            "stone_courtyard_lantern", () -> new StoneCourtyardLanternBlock(
                    stonePropProperties()
                            .lightLevel(state -> 13)
                            .noOcclusion()
            )
    );

    public static final DeferredBlock<StoneBenchBlock> STONE_BENCH = registerBlock(
            "stone_bench", () -> new StoneBenchBlock(
                    stonePropProperties()
                            .noOcclusion()
            )
    );

    public static final DeferredBlock<JadeCenserBlock> JADE_INCENSE_CENSER = registerBlock(
            "jade_incense_censer", () -> new JadeCenserBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_CYAN)
                            .instrument(NoteBlockInstrument.CHIME)
                            .requiresCorrectToolForDrops()
                            .strength(1.8F, 5.0F)
                            .sound(SoundType.CALCITE)
                            .lightLevel(state -> 7)
                            .noOcclusion()
            )
    );

    public static final DeferredBlock<JadeWindChimeBlock> JADE_WIND_CHIME = registerBlock(
            "jade_wind_chime", () -> new JadeWindChimeBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_CYAN)
                            .instrument(NoteBlockInstrument.CHIME)
                            .strength(0.8F, 2.0F)
                            .sound(SoundType.AMETHYST)
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
            )
    );

    public static final DeferredBlock<JadeScreenBlock> JADE_SCREEN_PANEL = registerBlock(
            "jade_screen_panel", () -> new JadeScreenBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_CYAN)
                            .instrument(NoteBlockInstrument.CHIME)
                            .strength(1.8F, 4.5F)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
            )
    );

    public static final DeferredBlock<ScholarLowTableBlock> SCHOLAR_LOW_TABLE = registerBlock(
            "scholar_low_table", () -> new ScholarLowTableBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .instrument(NoteBlockInstrument.BASS)
                            .strength(1.5F, 3.5F)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
            )
    );

    public static final DeferredBlock<LotusBasinBlock> LOTUS_STONE_BASIN = registerBlock(
            "lotus_stone_basin", () -> new LotusBasinBlock(
                    stonePropProperties()
                            .noOcclusion()
            )
    );

    public static final DeferredBlock<Block> CLOUD_JADE_TILES = registerBlock(
            "cloud_jade_tiles", () -> new Block(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ)
                            .instrument(NoteBlockInstrument.CHIME)
                            .requiresCorrectToolForDrops()
                            .strength(2.0F, 6.0F)
                            .sound(SoundType.CALCITE)
            )
    );

    public static final DeferredBlock<ImmortalTripodDingBlock> IMMORTAL_TRIPOD_DING = registerBlock(
            "immortal_tripod_ding", () -> new ImmortalTripodDingBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_BROWN)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.0F, 9.0F)
                            .sound(SoundType.COPPER)
                            .lightLevel(state -> 12)
                            .noOcclusion()
            )
    );

    public static final DeferredBlock<ImmortalJadeThroneBlock> IMMORTAL_JADE_THRONE = registerBlock(
            "immortal_jade_throne", () -> new ImmortalJadeThroneBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ)
                            .instrument(NoteBlockInstrument.CHIME)
                            .requiresCorrectToolForDrops()
                            .strength(2.4F, 7.0F)
                            .sound(SoundType.CALCITE)
                            .noOcclusion()
            )
    );

    public static final DeferredBlock<ImmortalHallChairBlock> IMMORTAL_HALL_CHAIR = registerBlock(
            "immortal_hall_chair", () -> new ImmortalHallChairBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .instrument(NoteBlockInstrument.BASS)
                            .strength(1.8F, 4.5F)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
            )
    );

    private PenglaiPropBlocks() {
    }

    private static BlockBehaviour.Properties stonePropProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.STONE);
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
        addBlockTranslation(zh, en, STONE_COURTYARD_LANTERN, "庭院石灯笼", "Stone Courtyard Lantern");
        addBlockTranslation(zh, en, STONE_BENCH, "素石长凳", "Stone Bench");
        addBlockTranslation(zh, en, JADE_INCENSE_CENSER, "青玉香炉", "Jade Incense Censer");
        addBlockTranslation(zh, en, JADE_WIND_CHIME, "青玉风铃", "Jade Wind Chime");
        addBlockTranslation(zh, en, JADE_SCREEN_PANEL, "青玉屏风", "Jade Screen Panel");
        addBlockTranslation(zh, en, SCHOLAR_LOW_TABLE, "素木矮几", "Scholar Low Table");
        addBlockTranslation(zh, en, LOTUS_STONE_BASIN, "莲钵石水盆", "Lotus Stone Basin");
        addBlockTranslation(zh, en, CLOUD_JADE_TILES, "云纹青玉地砖", "Cloud Jade Tiles");
        addBlockTranslation(zh, en, IMMORTAL_TRIPOD_DING, "玄黄母气鼎", "Xuanhuang Mother-Qi Ding");
        addBlockTranslation(zh, en, IMMORTAL_JADE_THRONE, "太虚素玉宝座", "Immortal Jade Throne");
        addBlockTranslation(zh, en, IMMORTAL_HALL_CHAIR, "素楠玉纹太师椅", "Immortal Hall Chair");
    }

    private static void addBlockTranslation(BiConsumer<String, String> zh, BiConsumer<String, String> en,
                                            DeferredBlock<? extends Block> block, String zhName, String enName) {
        String key = "block." + Penglai.MODID + "." + block.getId().getPath();
        zh.accept(key, zhName);
        en.accept(key, enName);
    }
}
