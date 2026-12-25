package cn.star.penglai.formation;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiFormationBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Penglai.MODID);

    public static final DeferredBlock<FormationCoreBlock> FORMATION_CORE = BLOCKS.register(
            "formation_core",
            () -> new FormationCoreBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .instrument(NoteBlockInstrument.CHIME)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 8.0F)
                    .sound(SoundType.CALCITE)
                    .lightLevel(state -> state.getValue(FormationCoreBlock.ACTIVE) ? 11 : 3)
                    .noOcclusion())
    );

    public static final DeferredBlock<FormationPillarBlock> FORMATION_PILLAR = BLOCKS.register(
            "formation_pillar",
            () -> new FormationPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .instrument(NoteBlockInstrument.CHIME)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.CALCITE)
                    .lightLevel(state -> 7)
                    .noOcclusion())
    );

    static {
        ITEMS.registerSimpleBlockItem("formation_core", FORMATION_CORE);
        ITEMS.registerSimpleBlockItem("formation_pillar", FORMATION_PILLAR);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FormationCoreBlockEntity>> FORMATION_CORE_BE =
            BLOCK_ENTITIES.register(
                    "formation_core",
                    () -> BlockEntityType.Builder.of(
                            FormationCoreBlockEntity::new,
                            FORMATION_CORE.get()
                    ).build(null)
            );

    private static final List<DeferredBlock<? extends Block>> ALL_BLOCKS = List.of(
            FORMATION_CORE,
            FORMATION_PILLAR
    );

    private PenglaiFormationBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
    }

    public static List<DeferredBlock<? extends Block>> allBlocks() {
        return ALL_BLOCKS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("block.penglai.formation_core", "灵玉阵盘");
        en.accept("block.penglai.formation_core", "Jade Formation Core");

        zh.accept("block.penglai.formation_pillar", "灵玉阵柱");
        en.accept("block.penglai.formation_pillar", "Jade Formation Pillar");

        zh.accept("formation.penglai.spirit_gathering", "聚灵阵");
        en.accept("formation.penglai.spirit_gathering", "Spirit Gathering Array");
        zh.accept("formation.penglai.five_elements_vitality", "五行生机阵");
        en.accept("formation.penglai.five_elements_vitality", "Five Elements Vitality Array");
        zh.accept("formation.penglai.star_accelerating", "周天星辰催灵阵");
        en.accept("formation.penglai.star_accelerating", "Celestial Star Accelerating Array");
        zh.accept("formation.penglai.clearheart_guard", "清心护道阵");
        en.accept("formation.penglai.clearheart_guard", "Clearheart Guard Array");
        zh.accept("formation.penglai.liangyi_lock", "两仪锁灵阵");
        en.accept("formation.penglai.liangyi_lock", "Liangyi Spirit-Lock Array");

        zh.accept("message.penglai.formation.empty", "阵盘尚未放入阵图玉符");
        en.accept("message.penglai.formation.empty", "No formation blueprint inscribed in this core");
        zh.accept("message.penglai.formation.blueprint_set", "已刻入「%s」，请按布局放置阵柱");
        en.accept("message.penglai.formation.blueprint_set", "Inscribed %s; place pillars to activate");
        zh.accept("message.penglai.formation.activated", "「%s」已启阵！覆盖半径 %s 格");
        en.accept("message.penglai.formation.activated", "%s activated! Radius: %s blocks");
        zh.accept("message.penglai.formation.missing_pillars", "「%s」阵柱不足（%s/%s），缺位：%s");
        en.accept("message.penglai.formation.missing_pillars", "%s needs more pillars (%s/%s). Missing: %s");
        zh.accept("message.penglai.formation.status_active", "「%s」运行中 | 灵石：%s/64 | %s");
        en.accept("message.penglai.formation.status_active", "%s active | Spirit Stones: %s/64 | %s");
        zh.accept("message.penglai.formation.overclock_on", "超频中");
        en.accept("message.penglai.formation.overclock_on", "Overclocked");
        zh.accept("message.penglai.formation.overclock_off", "常规运转");
        en.accept("message.penglai.formation.overclock_off", "Normal");
        zh.accept("message.penglai.formation.stones_added", "已注入灵石，当前储量：%s/64");
        en.accept("message.penglai.formation.stones_added", "Spirit Stones loaded: %s/64");
        zh.accept("message.penglai.formation.removed", "已收回阵图与灵石");
        en.accept("message.penglai.formation.removed", "Retrieved blueprint and spirit stones");
        zh.accept("message.penglai.formation.already_has_blueprint", "阵盘内已有阵图，请先潜行空手右键取出");
        en.accept("message.penglai.formation.already_has_blueprint", "Core already holds a blueprint; sneak-right-click empty-handed to retrieve");
    }
}
