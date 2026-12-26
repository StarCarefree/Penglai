package cn.star.penglai.loot;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.equipment.PenglaiEquipmentItems;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.compass.PenglaiCompassItems;
import cn.star.penglai.item.compass.RealmLootCondition;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import cn.star.penglai.worldgen.structure.PenglaiStructures;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.function.BiConsumer;

public final class PenglaiStructureChestLoot {
    private PenglaiStructureChestLoot() {
    }

    public static void generateAllStructureChests(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(PenglaiStructures.LOOT_OUTER_PAVILION, outerPavilion());
        output.accept(PenglaiStructures.LOOT_OUTER_HERMIT_COTTAGE, outerHermitCottage());
        output.accept(PenglaiStructures.LOOT_OUTER_BAMBOO_PIER, outerBambooPier());
        output.accept(PenglaiStructures.LOOT_ABANDONED_ALCHEMY_HALL, abandonedAlchemyHall());
        output.accept(PenglaiStructures.LOOT_RUINED_SCRIPTURE_PAVILION, ruinedScripturePavilion());
        output.accept(PenglaiStructures.LOOT_STAR_OBSERVATORY_RUIN, starObservatoryRuin());
        output.accept(PenglaiStructures.LOOT_SUNKEN_CORRIDOR_RUIN, sunkenCorridorRuin());
        output.accept(PenglaiStructures.LOOT_INNER_CLOUD_COURTYARD, innerCloudCourtyard());
        output.accept(PenglaiStructures.LOOT_INNER_TEA_PAVILION, innerTeaPavilion());
        output.accept(PenglaiStructures.LOOT_CORE_BELL_TOWER, coreBellTower());
    }

    private static LootTable.Builder outerPavilion() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2.0F, 4.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(5)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.DEW_CONDENSE_GRASS.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.MOONLIGHT_ORCHID.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.CLEARHEART_BAMBOO_SHOOT.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.AZURE_CLOUD_FERN.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.MIST_BELL_GRASS.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.SAKURA_SPIRIT_TEA.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.BAMBOO).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 6.0F))))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(RealmLootCondition.minStage(5))
                        .add(LootItem.lootTableItem(PenglaiCompassItems.ALCHEMY_CODEX.get()))
                );
        addOptionalChancePool(builder, "blueprint_spirit_gathering", 0.15F);
        addOptionalChancePool(builder, "jade_dew_peony", 0.25F);
        return builder;
    }

    private static LootTable.Builder outerHermitCottage() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2.0F, 4.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.DEW_CONDENSE_GRASS.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.MOONLIGHT_ORCHID.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.CLEARHEART_BAMBOO_SHOOT.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.SAKURA_SPIRIT_TEA.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.BAMBOO).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 7.0F))))
                        .add(LootItem.lootTableItem(Items.BREAD).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(RealmLootCondition.minStage(5))
                        .when(LootItemRandomChanceCondition.randomChance(0.50F))
                        .add(LootItem.lootTableItem(PenglaiCompassItems.ALCHEMY_CODEX.get()))
                );
        addOptionalChancePool(builder, "blueprint_spirit_gathering", 0.15F);
        addOptionalChancePool(builder, "phantom_fox_tail", 0.25F);
        return builder;
    }

    private static LootTable.Builder outerBambooPier() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2.0F, 4.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.DEW_CONDENSE_GRASS.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.TIDAL_KELP_BUD.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.BAMBOO).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 8.0F))))
                        .add(LootItem.lootTableItem(Items.COOKED_COD).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))))
                        .add(LootItem.lootTableItem(Items.STRING).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.PRISMARINE_SHARD).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(1)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                );
        addOptionalChancePool(builder, "blueprint_spirit_gathering", 0.15F);
        addOptionalChancePool(builder, "turtle_shell_moss", 0.30F);
        return builder;
    }

    private static LootTable.Builder abandonedAlchemyHall() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3.0F, 5.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(5)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.CRIMSON_BLOOD_VINE.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.STONE_MARROW_MOSS.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.GOLDEN_CUP_LINGZHI.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.AMBER_CICADA_FLOWER.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.CINNABAR_KNOTWEED.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.SUNFIRE_MARIGOLD.get()).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.GLASS_BOTTLE).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.GLOWSTONE_DUST).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4.0F))))
                        .add(LootItem.lootTableItem(Items.BLAZE_POWDER).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.GOLD_NUGGET).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 8.0F))))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(RealmLootCondition.minStage(5))
                        .add(LootItem.lootTableItem(PenglaiCompassItems.ALCHEMY_CODEX.get()))
                );
        addOptionalChoicePool(builder, 0.30F, "rejuvenation_jade_pill", "minor_poe_pill", "juling_peiyuan_pill");
        addOptionalChancePool(builder, "blueprint_clearheart_guard", 0.20F);
        addOptionalCountPool(builder, "alchemy_spirit_ash", 1.0F, 3.0F, 0.60F);
        addOptionalCountPool(builder, "alchemy_ash_bloom", 1.0F, 2.0F, 0.45F);
        return builder;
    }

    private static LootTable.Builder ruinedScripturePavilion() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3.0F, 5.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4.0F))))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(5)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4.0F))))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(5)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 6.0F))))
                        .add(LootItem.lootTableItem(Items.LAPIS_LAZULI).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.EXPERIENCE_BOTTLE).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.WRITABLE_BOOK).setWeight(1)
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F))))
                );
        addOptionalChoicePool(builder, 0.25F, "blueprint_five_elements", "blueprint_liangyi_lock");
        addOptionalCountPool(builder, "scripture_ink_fern", 1.0F, 2.0F, 0.40F);
        return builder;
    }

    private static LootTable.Builder starObservatoryRuin() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2.0F, 4.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))))
                        .add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.LAPIS_LAZULI).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 6.0F))))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.SPYGLASS).setWeight(1))
                        .add(LootItem.lootTableItem(Items.CLOCK).setWeight(1))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.30F))
                        .add(LootItem.lootTableItem(PenglaiEquipmentItems.LUOXING_BOW_EMBRYO.get()))
                );
        addOptionalChancePool(builder, "blueprint_star_accelerating", 0.25F);
        addOptionalCountPool(builder, "starfall_astrolabe_grass", 1.0F, 2.0F, 0.45F);
        return builder;
    }

    private static LootTable.Builder sunkenCorridorRuin() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2.0F, 4.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.FROST_JADE_LOTUS.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.PRISMARINE_SHARD).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.PRISMARINE_CRYSTALS).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4.0F))))
                        .add(LootItem.lootTableItem(Items.LILY_PAD).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.HEART_OF_THE_SEA).setWeight(1))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.30F))
                        .add(LootItem.lootTableItem(PenglaiEquipmentItems.XUANWU_SHIELD_EMBRYO.get()))
                );
        addOptionalChancePool(builder, "coral_pearl_seaweed", 0.35F);
        addOptionalChancePool(builder, "turtle_shell_moss", 0.30F);
        addOptionalCountPool(builder, "sunken_abyss_lotus", 1.0F, 2.0F, 0.45F);
        return builder;
    }

    private static LootTable.Builder innerCloudCourtyard() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3.0F, 5.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.MOONLIGHT_ORCHID.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.CLEARHEART_BAMBOO_SHOOT.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.STONE_MARROW_MOSS.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.FROST_SILKWORM_HERB.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.JADE_CALAMUS.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 6.0F))))
                        .add(LootItem.lootTableItem(Items.HONEY_BOTTLE).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.25F))
                        .add(LootItem.lootTableItem(PenglaiEquipmentItems.QINGLIAN_VASE_EMBRYO.get()))
                );
        addOptionalChoicePool(builder, 0.25F, "ningshen_qingxin_pill", "guiyuan_dahuan_pill");
        return builder;
    }

    private static LootTable.Builder innerTeaPavilion() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3.0F, 4.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.CLEARHEART_BAMBOO_SHOOT.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.GOLDEN_CUP_LINGZHI.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.HONEY_BOTTLE).setWeight(4)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.EXPERIENCE_BOTTLE).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.25F))
                        .add(LootItem.lootTableItem(PenglaiEquipmentItems.QINGLIAN_VASE_EMBRYO.get()))
                );
        addOptionalChoicePool(builder, 0.25F, "ningshen_qingxin_pill", "guiyuan_dahuan_pill");
        addOptionalCountPool(builder, "scripture_ink_fern", 1.0F, 2.0F, 0.40F);
        return builder;
    }

    private static LootTable.Builder coreBellTower() {
        LootTable.Builder builder = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3.0F, 5.0F))
                        .add(LootItem.lootTableItem(PenglaiSpiritItems.SPIRIT_STONE.get()).setWeight(5)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 6.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.FROST_JADE_LOTUS.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.EMERALD_LINGZHI.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.STARLIGHT_GINKGO.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.NINE_APERTURE_GINSENG.get()).setWeight(2))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.PHOENIX_FEATHER_GRASS.get()).setWeight(2))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.LUNAR_MIRROR_LOTUS.get()).setWeight(2))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.DRAGON_SCALE_ALOE.get()).setWeight(2))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.NETHER_LANTERN_FRUIT.get()).setWeight(2))
                        .add(LootItem.lootTableItem(PenglaiHerbItems.AZURE_WIND_ORCHID.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                        .add(LootItem.lootTableItem(PenglaiJadeBlocks.WHITE_JADE_BLOCK.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 6.0F))))
                        .add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))))
                        .add(LootItem.lootTableItem(Items.EXPERIENCE_BOTTLE).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.40F))
                        .add(LootItem.lootTableItem(PenglaiEquipmentItems.QINGMING_BELL_EMBRYO.get()))
                );
        addOptionalChoicePool(builder, 0.30F, "supreme_poe_pill", "hujie_zixiao_pill");
        addOptionalChancePool(builder, "blueprint_star_accelerating", 0.25F);
        addOptionalCountPool(builder, "bell_chime_grass", 1.0F, 3.0F, 0.50F);
        return builder;
    }

    private static void addOptionalChancePool(LootTable.Builder builder, String itemPath, float chance) {
        BuiltInRegistries.ITEM.getOptional(Penglai.id(itemPath)).ifPresent(item ->
                builder.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(chance))
                        .add(LootItem.lootTableItem(item)))
        );
    }

    private static void addOptionalCountPool(LootTable.Builder builder, String itemPath, float min, float max, float chance) {
        BuiltInRegistries.ITEM.getOptional(Penglai.id(itemPath)).ifPresent(item ->
                builder.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(chance))
                        .add(LootItem.lootTableItem(item)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))))
        );
    }

    private static void addOptionalChoicePool(LootTable.Builder builder, float chance, String... itemPaths) {
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(chance));
        boolean any = false;
        for (String path : itemPaths) {
            Item item = BuiltInRegistries.ITEM.getOptional(Penglai.id(path)).orElse(null);
            if (item != null) {
                pool.add(LootItem.lootTableItem(item));
                any = true;
            }
        }
        if (any) {
            builder.withPool(pool);
        }
    }
}
