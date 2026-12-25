package cn.star.penglai.block.jade;

import cn.star.penglai.Penglai;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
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

public final class PenglaiJadeBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    // 必须在方块字段初始化前声明，供 registerBlock 按稳定顺序收集
    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = new ArrayList<>();

    public static final DeferredBlock<Block> WHITE_JADE_BLOCK = registerBlock(
            "white_jade_block", () -> new Block(jadeProperties())
    );
    public static final DeferredBlock<Block> WHITE_JADE_BRICKS = registerBlock(
            "white_jade_bricks", () -> new Block(jadeProperties())
    );
    public static final DeferredBlock<Block> CHISELED_WHITE_JADE = registerBlock(
            "chiseled_white_jade", () -> new Block(jadeProperties())
    );
    public static final DeferredBlock<RotatedPillarBlock> WHITE_JADE_PILLAR = registerBlock(
            "white_jade_pillar", () -> new RotatedPillarBlock(jadeProperties())
    );
    public static final DeferredBlock<StairBlock> WHITE_JADE_STAIRS = registerBlock(
            "white_jade_stairs", () -> new StairBlock(WHITE_JADE_BLOCK.get().defaultBlockState(), jadeProperties())
    );
    public static final DeferredBlock<SlabBlock> WHITE_JADE_SLAB = registerBlock(
            "white_jade_slab", () -> new SlabBlock(jadeProperties())
    );
    public static final DeferredBlock<WallBlock> WHITE_JADE_WALL = registerBlock(
            "white_jade_wall", () -> new WallBlock(jadeProperties())
    );
    public static final DeferredBlock<JadeBalustradeBlock> WHITE_JADE_BALUSTRADE = registerBlock(
            "white_jade_balustrade", () -> new JadeBalustradeBlock(jadeProperties().noOcclusion())
    );
    public static final DeferredBlock<Block> CELADON_JADE_STELE_WALL = registerBlock(
            "celadon_jade_stele_wall", () -> new Block(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_CYAN)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.0F, 9.0F)
                            .sound(SoundType.CALCITE)
            )
    );
    public static final DeferredBlock<JadeLanternBlock> JADE_LANTERN = registerBlock(
            "jade_lantern", () -> new JadeLanternBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ)
                            .forceSolidOn()
                            .strength(1.5F, 4.0F)
                            .sound(SoundType.LANTERN)
                            .lightLevel(state -> 14)
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
            )
    );
    public static final DeferredBlock<Block> JADE_LAMP = registerBlock(
            "jade_lamp", () -> new Block(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ)
                            .instrument(NoteBlockInstrument.CHIME)
                            .strength(1.5F, 4.0F)
                            .sound(SoundType.GLASS)
                            .lightLevel(state -> 15)
            )
    );

    private PenglaiJadeBlocks() {
    }

    private static BlockBehaviour.Properties jadeProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.QUARTZ)
                .instrument(NoteBlockInstrument.CHIME)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.CALCITE);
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
        addBlockTranslation(zh, en, WHITE_JADE_BLOCK, "白玉块", "White Jade Block");
        addBlockTranslation(zh, en, WHITE_JADE_BRICKS, "白玉砖", "White Jade Bricks");
        addBlockTranslation(zh, en, CHISELED_WHITE_JADE, "雕纹白玉", "Chiseled White Jade");
        addBlockTranslation(zh, en, WHITE_JADE_PILLAR, "白玉柱", "White Jade Pillar");
        addBlockTranslation(zh, en, WHITE_JADE_STAIRS, "白玉楼梯", "White Jade Stairs");
        addBlockTranslation(zh, en, WHITE_JADE_SLAB, "白玉台阶", "White Jade Slab");
        addBlockTranslation(zh, en, WHITE_JADE_WALL, "白玉墙", "White Jade Wall");
        addBlockTranslation(zh, en, WHITE_JADE_BALUSTRADE, "白玉望柱栏板", "White Jade Balustrade");
        addBlockTranslation(zh, en, CELADON_JADE_STELE_WALL, "青玉石壁", "Celadon Jade Stele Wall");
        addBlockTranslation(zh, en, JADE_LANTERN, "白玉仙灯", "Jade Lantern");
        addBlockTranslation(zh, en, JADE_LAMP, "长明玉灯", "Everlasting Jade Lamp");
    }

    private static void addBlockTranslation(BiConsumer<String, String> zh, BiConsumer<String, String> en,
                                            DeferredBlock<? extends Block> block, String zhName, String enName) {
        String key = "block." + Penglai.MODID + "." + block.getId().getPath();
        zh.accept(key, zhName);
        en.accept(key, enName);
    }
}
