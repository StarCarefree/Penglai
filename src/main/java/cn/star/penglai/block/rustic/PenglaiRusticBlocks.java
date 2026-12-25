package cn.star.penglai.block.rustic;

import cn.star.penglai.Penglai;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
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

public final class PenglaiRusticBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    // 必须在方块字段初始化前声明，供 registerBlock 按稳定顺序收集
    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = new ArrayList<>();

    public static final DeferredBlock<Block> RAMMED_EARTH = registerBlock(
            "rammed_earth", () -> new Block(rammedEarthProperties())
    );
    public static final DeferredBlock<StairBlock> RAMMED_EARTH_STAIRS = registerBlock(
            "rammed_earth_stairs", () -> new StairBlock(RAMMED_EARTH.get().defaultBlockState(), rammedEarthProperties())
    );
    public static final DeferredBlock<SlabBlock> RAMMED_EARTH_SLAB = registerBlock(
            "rammed_earth_slab", () -> new SlabBlock(rammedEarthProperties())
    );
    public static final DeferredBlock<WallBlock> RAMMED_EARTH_WALL = registerBlock(
            "rammed_earth_wall", () -> new WallBlock(rammedEarthProperties())
    );

    public static final DeferredBlock<Block> LIME_PLASTER_WALL = registerBlock(
            "lime_plaster_wall", () -> new Block(limePlasterProperties())
    );
    public static final DeferredBlock<Block> LIME_PLASTER_TRIM = registerBlock(
            "lime_plaster_trim", () -> new Block(limePlasterProperties())
    );

    public static final DeferredBlock<Block> REED_THATCH_BLOCK = registerBlock(
            "reed_thatch_block", () -> new Block(reedThatchProperties())
    );
    public static final DeferredBlock<StairBlock> REED_THATCH_STAIRS = registerBlock(
            "reed_thatch_stairs", () -> new StairBlock(REED_THATCH_BLOCK.get().defaultBlockState(), reedThatchProperties())
    );
    public static final DeferredBlock<SlabBlock> REED_THATCH_SLAB = registerBlock(
            "reed_thatch_slab", () -> new SlabBlock(reedThatchProperties())
    );
    public static final DeferredBlock<ReedEaveBlock> REED_THATCH_EAVE = registerBlock(
            "reed_thatch_eave", () -> new ReedEaveBlock(reedThatchProperties().noOcclusion())
    );

    public static final DeferredBlock<Block> SEASONED_BAMBOO_PLANKS = registerBlock(
            "seasoned_bamboo_planks", () -> new Block(bambooProperties())
    );
    public static final DeferredBlock<Block> BAMBOO_LATTICE = registerBlock(
            "bamboo_lattice", () -> new Block(bambooProperties().noOcclusion())
    );
    public static final DeferredBlock<BambooLanternBlock> BAMBOO_LANTERN = registerBlock(
            "bamboo_lantern", () -> new BambooLanternBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .forceSolidOn()
                            .strength(1.0F, 2.5F)
                            .sound(SoundType.BAMBOO_WOOD)
                            .lightLevel(state -> 12)
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
            )
    );

    public static final DeferredBlock<Block> SEA_WORN_FLAGSTONE = registerBlock(
            "sea_worn_flagstone", () -> new Block(seaStoneProperties())
    );
    public static final DeferredBlock<SteppingStoneBlock> STONE_STEPPING_SLAB = registerBlock(
            "stone_stepping_slab", () -> new SteppingStoneBlock(seaStoneProperties().noOcclusion())
    );

    private PenglaiRusticBlocks() {
    }

    private static BlockBehaviour.Properties rammedEarthProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.SAND)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 5.0F)
                .sound(SoundType.PACKED_MUD);
    }

    private static BlockBehaviour.Properties limePlasterProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.TERRACOTTA_WHITE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 5.0F)
                .sound(SoundType.CALCITE);
    }

    private static BlockBehaviour.Properties reedThatchProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.SAND)
                .strength(0.6F, 1.5F)
                .sound(SoundType.GRASS);
    }

    private static BlockBehaviour.Properties bambooProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .instrument(NoteBlockInstrument.BASS)
                .strength(1.5F, 3.0F)
                .sound(SoundType.BAMBOO_WOOD)
                .ignitedByLava();
    }

    private static BlockBehaviour.Properties seaStoneProperties() {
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
        addBlockTranslation(zh, en, RAMMED_EARTH, "夯土", "Rammed Earth");
        addBlockTranslation(zh, en, RAMMED_EARTH_STAIRS, "夯土楼梯", "Rammed Earth Stairs");
        addBlockTranslation(zh, en, RAMMED_EARTH_SLAB, "夯土台阶", "Rammed Earth Slab");
        addBlockTranslation(zh, en, RAMMED_EARTH_WALL, "夯土墙", "Rammed Earth Wall");
        addBlockTranslation(zh, en, LIME_PLASTER_WALL, "米灰粉墙", "Lime Plaster Wall");
        addBlockTranslation(zh, en, LIME_PLASTER_TRIM, "粉墙饰边", "Lime Plaster Trim");
        addBlockTranslation(zh, en, REED_THATCH_BLOCK, "苇草块", "Reed Thatch Block");
        addBlockTranslation(zh, en, REED_THATCH_STAIRS, "苇草楼梯", "Reed Thatch Stairs");
        addBlockTranslation(zh, en, REED_THATCH_SLAB, "苇草台阶", "Reed Thatch Slab");
        addBlockTranslation(zh, en, REED_THATCH_EAVE, "苇草垂檐", "Reed Thatch Eave");
        addBlockTranslation(zh, en, SEASONED_BAMBOO_PLANKS, "熟竹木板", "Seasoned Bamboo Planks");
        addBlockTranslation(zh, en, BAMBOO_LATTICE, "竹编格栅", "Bamboo Lattice");
        addBlockTranslation(zh, en, BAMBOO_LANTERN, "竹编风灯", "Bamboo Lantern");
        addBlockTranslation(zh, en, SEA_WORN_FLAGSTONE, "潮蚀青石板", "Sea-Worn Flagstone");
        addBlockTranslation(zh, en, STONE_STEPPING_SLAB, "汀步石", "Stone Stepping Slab");
    }

    private static void addBlockTranslation(BiConsumer<String, String> zh, BiConsumer<String, String> en,
                                            DeferredBlock<? extends Block> block, String zhName, String enName) {
        String key = "block." + Penglai.MODID + "." + block.getId().getPath();
        zh.accept(key, zhName);
        en.accept(key, enName);
    }
}
