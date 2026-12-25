package cn.star.penglai.farm;

import cn.star.penglai.Penglai;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiFarmBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Penglai.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Penglai.MODID);

    public static final DeferredBlock<SpiritFarmlandBlock> SPIRIT_FARMLAND = BLOCKS.register(
            "spirit_farmland",
            () -> new SpiritFarmlandBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.75F, 2.0F)
                    .sound(SoundType.GRAVEL)
                    .lightLevel(state -> 4))
    );

    public static final DeferredBlock<CultivatedHerbBlock> CULTIVATED_HERB = BLOCKS.register(
            "cultivated_herb",
            () -> new CultivatedHerbBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .lightLevel(state -> state.getValue(CultivatedHerbBlock.AGE) >= 3 ? 9 : 3)
                    .pushReaction(PushReaction.DESTROY))
    );

    public static final DeferredBlock<ImmortalHerbPlantBlock> IMMORTAL_GINSENG_PLANT =
            registerImmortalPlant("immortal_ginseng_plant", MobEffects.HEALTH_BOOST, 10.0F, MapColor.GOLD);
    public static final DeferredBlock<ImmortalHerbPlantBlock> IMMORTAL_QINGLIAN_PLANT =
            registerImmortalPlant("immortal_qinglian_plant", MobEffects.REGENERATION, 10.0F, MapColor.COLOR_CYAN);
    public static final DeferredBlock<ImmortalHerbPlantBlock> IMMORTAL_XUANWU_PLANT =
            registerImmortalPlant("immortal_xuanwu_plant", MobEffects.DAMAGE_RESISTANCE, 10.0F, MapColor.EMERALD);
    public static final DeferredBlock<ImmortalHerbPlantBlock> IMMORTAL_PANTAO_PLANT =
            registerImmortalPlant("immortal_pantao_plant", MobEffects.ABSORPTION, 10.0F, MapColor.COLOR_PINK);
    public static final DeferredBlock<ImmortalHerbPlantBlock> IMMORTAL_WUDAO_PLANT =
            registerImmortalPlant("immortal_wudao_plant", MobEffects.LUCK, 10.0F, MapColor.COLOR_LIGHT_GREEN);
    public static final DeferredBlock<ImmortalHerbPlantBlock> IMMORTAL_QIANHE_PLANT =
            registerImmortalPlant("immortal_qianhe_plant", MobEffects.MOVEMENT_SPEED, 10.0F, MapColor.QUARTZ);
    public static final DeferredBlock<ImmortalHerbPlantBlock> IMMORTAL_SHENHUANG_PLANT =
            registerImmortalPlant("immortal_shenhuang_plant", MobEffects.FIRE_RESISTANCE, 10.0F, MapColor.FIRE);

    static {
        ITEMS.registerSimpleBlockItem("spirit_farmland", SPIRIT_FARMLAND);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CultivatedHerbBlockEntity>> CULTIVATED_HERB_BE =
            BLOCK_ENTITIES.register(
                    "cultivated_herb",
                    () -> BlockEntityType.Builder.of(
                            CultivatedHerbBlockEntity::new,
                            CULTIVATED_HERB.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ImmortalHerbPlantBlockEntity>> IMMORTAL_HERB_PLANT_BE =
            BLOCK_ENTITIES.register(
                    "immortal_herb_plant",
                    () -> BlockEntityType.Builder.of(
                            ImmortalHerbPlantBlockEntity::new,
                            IMMORTAL_GINSENG_PLANT.get(),
                            IMMORTAL_QINGLIAN_PLANT.get(),
                            IMMORTAL_XUANWU_PLANT.get(),
                            IMMORTAL_PANTAO_PLANT.get(),
                            IMMORTAL_WUDAO_PLANT.get(),
                            IMMORTAL_QIANHE_PLANT.get(),
                            IMMORTAL_SHENHUANG_PLANT.get()
                    ).build(null)
            );

    private static final List<DeferredBlock<ImmortalHerbPlantBlock>> IMMORTAL_PLANT_BLOCKS = List.of(
            IMMORTAL_GINSENG_PLANT,
            IMMORTAL_QINGLIAN_PLANT,
            IMMORTAL_XUANWU_PLANT,
            IMMORTAL_PANTAO_PLANT,
            IMMORTAL_WUDAO_PLANT,
            IMMORTAL_QIANHE_PLANT,
            IMMORTAL_SHENHUANG_PLANT
    );

    private PenglaiFarmBlocks() {
    }

    private static DeferredBlock<ImmortalHerbPlantBlock> registerImmortalPlant(String name,
                                                                               Holder<MobEffect> effect,
                                                                               float seconds,
                                                                               MapColor color) {
        return BLOCKS.register(name, () -> new ImmortalHerbPlantBlock(
                name,
                effect,
                seconds,
                BlockBehaviour.Properties.of()
                        .mapColor(color)
                        .noCollission()
                        .instabreak()
                        .sound(SoundType.GRASS)
                        .offsetType(BlockBehaviour.OffsetType.XZ)
                        .lightLevel(state -> 8)
                        .pushReaction(PushReaction.DESTROY)
        ));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
    }

    public static List<DeferredBlock<ImmortalHerbPlantBlock>> immortalPlantBlocks() {
        return IMMORTAL_PLANT_BLOCKS;
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("block.penglai.spirit_farmland", "药田灵壤");
        en.accept("block.penglai.spirit_farmland", "Spirit Farmland");
        zh.accept("block.penglai.cultivated_herb", "培育灵植");
        en.accept("block.penglai.cultivated_herb", "Cultivated Herb");

        zh.accept("block.penglai.immortal_ginseng_plant", "九转参仙药株");
        en.accept("block.penglai.immortal_ginseng_plant", "Immortal Ginseng Plant");
        zh.accept("block.penglai.immortal_qinglian_plant", "青莲仙药株");
        en.accept("block.penglai.immortal_qinglian_plant", "Immortal Qinglian Plant");
        zh.accept("block.penglai.immortal_xuanwu_plant", "玄武仙药株");
        en.accept("block.penglai.immortal_xuanwu_plant", "Immortal Xuanwu Plant");
        zh.accept("block.penglai.immortal_pantao_plant", "蟠桃仙药株");
        en.accept("block.penglai.immortal_pantao_plant", "Immortal Pantao Plant");
        zh.accept("block.penglai.immortal_wudao_plant", "悟道古树仙株");
        en.accept("block.penglai.immortal_wudao_plant", "Immortal Wudao Plant");
        zh.accept("block.penglai.immortal_qianhe_plant", "千鹤仙药株");
        en.accept("block.penglai.immortal_qianhe_plant", "Immortal Qianhe Plant");
        zh.accept("block.penglai.immortal_shenhuang_plant", "神凰仙药株");
        en.accept("block.penglai.immortal_shenhuang_plant", "Immortal Shenhuang Plant");

        zh.accept("message.penglai.farm.progress", "复生进度：%s%% | 总倍率：%sx | 预计剩余：%s");
        en.accept("message.penglai.farm.progress", "Growth: %s%% | Rate: %sx | ETA: %s");
        zh.accept("message.penglai.farm.planted", "已种下「%s」，灵气浸润中…");
        en.accept("message.penglai.farm.planted", "Planted %s in spirit soil");
        zh.accept("message.penglai.farm.soil_created", "灵石滋养灵苔土，已化为药田灵壤（生长 1.5x）");
        en.accept("message.penglai.farm.soil_created", "Spirit stone nourished the soil into Spirit Farmland (1.5x growth)");
        zh.accept("message.penglai.farm.zhenlong_awakened", "金华化灵！少年真龙于药田苏醒，愿护佑一方灵圃");
        en.accept("message.penglai.farm.zhenlong_awakened", "Golden mist parts—Young Zhenlong awakens to guard your garden!");
    }
}
