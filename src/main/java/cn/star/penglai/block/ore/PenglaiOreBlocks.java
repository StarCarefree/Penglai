package cn.star.penglai.block.ore;

import cn.star.penglai.Penglai;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class PenglaiOreBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredBlock<DropExperienceBlock> SPIRIT_STONE_ORE = registerBlock(
            "spirit_stone_ore",
            () -> new DropExperienceBlock(
                    UniformInt.of(3, 7),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.0F, 3.0F)
                            .sound(SoundType.STONE)
            )
    );

    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_SPIRIT_STONE_ORE = registerBlock(
            "deepslate_spirit_stone_ore",
            () -> new DropExperienceBlock(
                    UniformInt.of(3, 7),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(4.5F, 3.0F)
                            .sound(SoundType.DEEPSLATE)
            )
    );

    public static final DeferredBlock<DropExperienceBlock> PENGLAI_SPIRIT_STONE_ORE = registerBlock(
            "penglai_spirit_stone_ore",
            () -> new DropExperienceBlock(
                    UniformInt.of(4, 9),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.5F, 3.5F)
                            .sound(SoundType.STONE)
                            .lightLevel(state -> 4)
            )
    );

    public static final DeferredBlock<DropExperienceBlock> JADE_SPIRIT_STONE_ORE = registerBlock(
            "jade_spirit_stone_ore",
            () -> new DropExperienceBlock(
                    UniformInt.of(5, 10),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ)
                            .instrument(NoteBlockInstrument.CHIME)
                            .requiresCorrectToolForDrops()
                            .strength(4.0F, 4.0F)
                            .sound(SoundType.AMETHYST)
                            .lightLevel(state -> 6)
            )
    );

    public static final DeferredBlock<Block> SPIRIT_STONE_BLOCK = registerBlock(
            "spirit_stone_block",
            () -> new Block(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DIAMOND)
                            .instrument(NoteBlockInstrument.CHIME)
                            .requiresCorrectToolForDrops()
                            .strength(5.0F, 6.0F)
                            .sound(SoundType.AMETHYST)
                            .lightLevel(state -> 6)
            )
    );

    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = List.of(
            SPIRIT_STONE_ORE,
            DEEPSLATE_SPIRIT_STONE_ORE,
            PENGLAI_SPIRIT_STONE_ORE,
            JADE_SPIRIT_STONE_ORE,
            SPIRIT_STONE_BLOCK
    );

    private PenglaiOreBlocks() {
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> supplier) {
        DeferredBlock<T> block = BLOCKS.register(name, supplier);
        ITEMS.registerSimpleBlockItem(name, block);
        return block;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    public static List<DeferredBlock<? extends Block>> allBlocks() {
        return ALL_BLOCKS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("block.penglai.spirit_stone_ore", "灵石矿");
        en.accept("block.penglai.spirit_stone_ore", "Spirit Stone Ore");

        zh.accept("block.penglai.deepslate_spirit_stone_ore", "深层灵石矿");
        en.accept("block.penglai.deepslate_spirit_stone_ore", "Deepslate Spirit Stone Ore");

        zh.accept("block.penglai.penglai_spirit_stone_ore", "蓬莱富灵石矿");
        en.accept("block.penglai.penglai_spirit_stone_ore", "Penglai Rich Spirit Stone Ore");

        zh.accept("block.penglai.jade_spirit_stone_ore", "仙玉灵石矿");
        en.accept("block.penglai.jade_spirit_stone_ore", "Immortal Jade Spirit Stone Ore");

        zh.accept("block.penglai.spirit_stone_block", "灵石块");
        en.accept("block.penglai.spirit_stone_block", "Block of Spirit Stone");
    }
}
