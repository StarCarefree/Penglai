package cn.star.penglai.block.slate;

import cn.star.penglai.Penglai;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PenglaiSlateBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredBlock<Block> INK_TILE_BLOCK = registerBlock(
            "ink_tile_block", () -> new Block(inkTileProperties()));
    public static final DeferredBlock<StairBlock> INK_TILE_STAIRS = registerBlock(
            "ink_tile_stairs", () -> new StairBlock(INK_TILE_BLOCK.get().defaultBlockState(), inkTileProperties()));
    public static final DeferredBlock<SlabBlock> INK_TILE_SLAB = registerBlock(
            "ink_tile_slab", () -> new SlabBlock(inkTileProperties()));
    public static final DeferredBlock<WallBlock> INK_TILE_WALL = registerBlock(
            "ink_tile_wall", () -> new WallBlock(inkTileProperties()));
    public static final DeferredBlock<InkEaveBlock> INK_TILE_EAVE = registerBlock(
            "ink_tile_eave", () -> new InkEaveBlock(inkTileProperties().noOcclusion()));
    public static final DeferredBlock<InkFinialBlock> INK_RIDGE_FINIAL = registerBlock(
            "ink_ridge_finial", () -> new InkFinialBlock(inkTileProperties().noOcclusion()));
    public static final DeferredBlock<SlateRidgeBlock> SLATE_RIDGE_TILE = registerBlock(
            "slate_ridge_tile", () -> new SlateRidgeBlock(inkTileProperties().noOcclusion()));

    public static final DeferredBlock<Block> WEATHERED_SLATE_BRICKS = registerBlock(
            "weathered_slate_bricks", () -> new Block(weatheredSlateProperties()));
    public static final DeferredBlock<StairBlock> WEATHERED_SLATE_STAIRS = registerBlock(
            "weathered_slate_stairs", () -> new StairBlock(WEATHERED_SLATE_BRICKS.get().defaultBlockState(), weatheredSlateProperties()));
    public static final DeferredBlock<SlabBlock> WEATHERED_SLATE_SLAB = registerBlock(
            "weathered_slate_slab", () -> new SlabBlock(weatheredSlateProperties()));
    public static final DeferredBlock<WallBlock> WEATHERED_SLATE_WALL = registerBlock(
            "weathered_slate_wall", () -> new WallBlock(weatheredSlateProperties()));
    public static final DeferredBlock<Block> CHISELED_SLATE_STONE = registerBlock(
            "chiseled_slate_stone", () -> new Block(weatheredSlateProperties()));
    public static final DeferredBlock<Block> MIST_BLUESTONE_TILES = registerBlock(
            "mist_bluestone_tiles", () -> new Block(mistBluestoneProperties()));

    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = List.of(
            INK_TILE_BLOCK,
            INK_TILE_STAIRS,
            INK_TILE_SLAB,
            INK_TILE_WALL,
            INK_TILE_EAVE,
            INK_RIDGE_FINIAL,
            SLATE_RIDGE_TILE,
            WEATHERED_SLATE_BRICKS,
            WEATHERED_SLATE_STAIRS,
            WEATHERED_SLATE_SLAB,
            WEATHERED_SLATE_WALL,
            CHISELED_SLATE_STONE,
            MIST_BLUESTONE_TILES
    );

    private PenglaiSlateBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    public static List<DeferredBlock<? extends Block>> allBlocks() {
        return ALL_BLOCKS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        addBlockTranslation(zh, en, "ink_tile_block", "黛瓦块", "Ink Tile Block");
        addBlockTranslation(zh, en, "ink_tile_stairs", "黛瓦楼梯", "Ink Tile Stairs");
        addBlockTranslation(zh, en, "ink_tile_slab", "黛瓦台阶", "Ink Tile Slab");
        addBlockTranslation(zh, en, "ink_tile_wall", "黛瓦墙", "Ink Tile Wall");
        addBlockTranslation(zh, en, "ink_tile_eave", "黛瓦飞檐", "Ink Tile Eave");
        addBlockTranslation(zh, en, "ink_ridge_finial", "黛瓦吻兽宝顶", "Ink Ridge Finial");
        addBlockTranslation(zh, en, "slate_ridge_tile", "青灰屋脊瓦", "Slate Ridge Tile");
        addBlockTranslation(zh, en, "weathered_slate_bricks", "风化青石砖", "Weathered Slate Bricks");
        addBlockTranslation(zh, en, "weathered_slate_stairs", "风化青石楼梯", "Weathered Slate Stairs");
        addBlockTranslation(zh, en, "weathered_slate_slab", "风化青石台阶", "Weathered Slate Slab");
        addBlockTranslation(zh, en, "weathered_slate_wall", "风化青石墙", "Weathered Slate Wall");
        addBlockTranslation(zh, en, "chiseled_slate_stone", "雕纹青石", "Chiseled Slate Stone");
        addBlockTranslation(zh, en, "mist_bluestone_tiles", "烟岚青石砖", "Mist Bluestone Tiles");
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

    private static BlockBehaviour.Properties inkTileProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.DEEPSLATE_TILES);
    }

    private static BlockBehaviour.Properties weatheredSlateProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties mistBluestoneProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.DEEPSLATE_TILES);
    }
}
