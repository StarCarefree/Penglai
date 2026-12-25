package cn.star.penglai.block.tile;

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

public final class PenglaiTileBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredBlock<Block> CELADON_TILE_BLOCK = registerBlock(
            "celadon_tile_block", () -> new Block(celadonTileProperties()));
    public static final DeferredBlock<StairBlock> CELADON_TILE_STAIRS = registerBlock(
            "celadon_tile_stairs", () -> new StairBlock(CELADON_TILE_BLOCK.get().defaultBlockState(), celadonTileProperties()));
    public static final DeferredBlock<SlabBlock> CELADON_TILE_SLAB = registerBlock(
            "celadon_tile_slab", () -> new SlabBlock(celadonTileProperties()));
    public static final DeferredBlock<FlyingEaveBlock> CELADON_FLYING_EAVE = registerBlock(
            "celadon_flying_eave", () -> new FlyingEaveBlock(celadonTileProperties().noOcclusion()));
    public static final DeferredBlock<RidgeFinialBlock> CELADON_RIDGE_FINIAL = registerBlock(
            "celadon_ridge_finial", () -> new RidgeFinialBlock(celadonTileProperties().noOcclusion()));

    public static final DeferredBlock<Block> ANCIENT_BLUESTONE_BRICKS = registerBlock(
            "ancient_bluestone_bricks", () -> new Block(bluestoneProperties()));
    public static final DeferredBlock<Block> MOSSY_BLUESTONE_BRICKS = registerBlock(
            "mossy_bluestone_bricks", () -> new Block(bluestoneProperties()));
    public static final DeferredBlock<Block> CRACKED_BLUESTONE_BRICKS = registerBlock(
            "cracked_bluestone_bricks", () -> new Block(bluestoneProperties()));
    public static final DeferredBlock<StairBlock> BLUESTONE_STAIRS = registerBlock(
            "bluestone_stairs", () -> new StairBlock(ANCIENT_BLUESTONE_BRICKS.get().defaultBlockState(), bluestoneProperties()));
    public static final DeferredBlock<SlabBlock> BLUESTONE_SLAB = registerBlock(
            "bluestone_slab", () -> new SlabBlock(bluestoneProperties()));
    public static final DeferredBlock<WallBlock> BLUESTONE_WALL = registerBlock(
            "bluestone_wall", () -> new WallBlock(bluestoneProperties()));

    public static final DeferredBlock<Block> EXTINGUISHED_STAR_STONE = registerBlock(
            "extinguished_star_stone", () -> new Block(starStoneProperties()));

    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = List.of(
            CELADON_TILE_BLOCK,
            CELADON_TILE_STAIRS,
            CELADON_TILE_SLAB,
            CELADON_FLYING_EAVE,
            CELADON_RIDGE_FINIAL,
            ANCIENT_BLUESTONE_BRICKS,
            MOSSY_BLUESTONE_BRICKS,
            CRACKED_BLUESTONE_BRICKS,
            BLUESTONE_STAIRS,
            BLUESTONE_SLAB,
            BLUESTONE_WALL,
            EXTINGUISHED_STAR_STONE
    );

    private PenglaiTileBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    public static List<DeferredBlock<? extends Block>> allBlocks() {
        return ALL_BLOCKS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        addBlockTranslation(zh, en, "celadon_tile_block", "青瓷瓦块", "Celadon Tile Block");
        addBlockTranslation(zh, en, "celadon_tile_stairs", "青瓷瓦楼梯", "Celadon Tile Stairs");
        addBlockTranslation(zh, en, "celadon_tile_slab", "青瓷瓦台阶", "Celadon Tile Slab");
        addBlockTranslation(zh, en, "celadon_flying_eave", "青瓷飞檐", "Celadon Flying Eave");
        addBlockTranslation(zh, en, "celadon_ridge_finial", "青瓷宝顶", "Celadon Ridge Finial");
        addBlockTranslation(zh, en, "ancient_bluestone_bricks", "古青石砖", "Ancient Bluestone Bricks");
        addBlockTranslation(zh, en, "mossy_bluestone_bricks", "苔藓古青石砖", "Mossy Bluestone Bricks");
        addBlockTranslation(zh, en, "cracked_bluestone_bricks", "裂纹古青石砖", "Cracked Bluestone Bricks");
        addBlockTranslation(zh, en, "bluestone_stairs", "古青石楼梯", "Bluestone Stairs");
        addBlockTranslation(zh, en, "bluestone_slab", "古青石台阶", "Bluestone Slab");
        addBlockTranslation(zh, en, "bluestone_wall", "古青石墙", "Bluestone Wall");
        addBlockTranslation(zh, en, "extinguished_star_stone", "熄灭星石", "Extinguished Star Stone");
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

    private static BlockBehaviour.Properties celadonTileProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_CYAN)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.DEEPSLATE_TILES);
    }

    private static BlockBehaviour.Properties bluestoneProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties starStoneProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 8.0F)
                .sound(SoundType.DEEPSLATE);
    }
}
