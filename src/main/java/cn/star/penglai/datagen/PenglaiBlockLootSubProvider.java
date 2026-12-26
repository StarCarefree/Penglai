package cn.star.penglai.datagen;

import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.herb.PenglaiHerbBlocks;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class PenglaiBlockLootSubProvider extends BlockLootSubProvider {
    public PenglaiBlockLootSubProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        for (DeferredBlock<? extends Block> block : PenglaiJadeBlocks.allBlocks()) {
            if (block == PenglaiJadeBlocks.WHITE_JADE_SLAB) {
                add(block.get(), this::createSlabItemTable);
            } else {
                dropSelf(block.get());
            }
        }

        for (DeferredBlock<? extends Block> block : PenglaiTileBlocks.allBlocks()) {
            if (block == PenglaiTileBlocks.CELADON_TILE_SLAB || block == PenglaiTileBlocks.BLUESTONE_SLAB) {
                add(block.get(), this::createSlabItemTable);
            } else {
                dropSelf(block.get());
            }
        }

        for (DeferredBlock<? extends Block> block : PenglaiNatureBlocks.allBlocks()) {
            if (block == PenglaiNatureBlocks.PENGLAI_PEACH_SLAB || block == PenglaiNatureBlocks.AZURE_PINE_SLAB) {
                add(block.get(), this::createSlabItemTable);
            } else if (block == PenglaiNatureBlocks.PENGLAI_PEACH_LEAVES) {
                add(block.get(), b -> createLeavesDrops(
                        b, PenglaiNatureBlocks.PENGLAI_PEACH_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            } else if (block == PenglaiNatureBlocks.AZURE_PINE_LEAVES) {
                add(block.get(), b -> createLeavesDrops(
                        b, PenglaiNatureBlocks.AZURE_PINE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            } else {
                dropSelf(block.get());
            }
        }

        for (DeferredBlock<? extends Block> block : PenglaiRusticBlocks.allBlocks()) {
            if (block == PenglaiRusticBlocks.RAMMED_EARTH_SLAB || block == PenglaiRusticBlocks.REED_THATCH_SLAB) {
                add(block.get(), this::createSlabItemTable);
            } else {
                dropSelf(block.get());
            }
        }

        for (DeferredBlock<? extends Block> block : PenglaiTimberBlocks.allBlocks()) {
            if (block == PenglaiTimberBlocks.AGED_NANMU_SLAB) {
                add(block.get(), this::createSlabItemTable);
            } else {
                dropSelf(block.get());
            }
        }

        for (DeferredBlock<? extends Block> block : PenglaiSlateBlocks.allBlocks()) {
            if (block == PenglaiSlateBlocks.INK_TILE_SLAB || block == PenglaiSlateBlocks.WEATHERED_SLATE_SLAB) {
                add(block.get(), this::createSlabItemTable);
            } else {
                dropSelf(block.get());
            }
        }

        for (DeferredBlock<? extends Block> block : PenglaiPropBlocks.allBlocks()) {
            dropSelf(block.get());
        }

        for (DeferredBlock<? extends Block> block : PenglaiFloraBlocks.allBlocks()) {
            if (block == PenglaiFloraBlocks.GINKGO_SLAB) {
                add(block.get(), this::createSlabItemTable);
            } else if (block == PenglaiFloraBlocks.GINKGO_LEAVES) {
                add(block.get(), b -> createLeavesDrops(
                        b, PenglaiFloraBlocks.GINKGO_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            } else if (block == PenglaiFloraBlocks.WILLOW_LEAVES) {
                add(block.get(), b -> createLeavesDrops(
                        b, PenglaiFloraBlocks.WILLOW_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            } else {
                dropSelf(block.get());
            }
        }

        HolderLookup.RegistryLookup<Enchantment> enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        var fortune = enchantments.getOrThrow(Enchantments.FORTUNE);

        add(PenglaiOreBlocks.SPIRIT_STONE_ORE.get(),
                b -> createOreDrop(b, PenglaiSpiritItems.SPIRIT_STONE.get()));
        add(PenglaiOreBlocks.DEEPSLATE_SPIRIT_STONE_ORE.get(),
                b -> createOreDrop(b, PenglaiSpiritItems.SPIRIT_STONE.get()));
        add(PenglaiOreBlocks.PENGLAI_SPIRIT_STONE_ORE.get(),
                b -> createRichOreDropWithBonusHerbs(b, PenglaiSpiritItems.SPIRIT_STONE.get(), 2.0F, 3.0F, fortune,
                        PenglaiHerbItems.JADE_VEIN_FUNGUS.get()));
        add(PenglaiOreBlocks.JADE_SPIRIT_STONE_ORE.get(),
                b -> createRichOreDropWithBonusHerbs(b, PenglaiSpiritItems.SPIRIT_STONE.get(), 3.0F, 4.0F, fortune,
                        PenglaiHerbItems.JADE_VEIN_FUNGUS.get(),
                        PenglaiHerbItems.PURPLE_THUNDER_DENDROBIUM.get()));
        dropSelf(PenglaiOreBlocks.SPIRIT_STONE_BLOCK.get());

        for (DeferredBlock<? extends Block> herb : PenglaiHerbBlocks.allBlocks()) {
            dropSelf(herb.get());
        }

        dropSelf(PenglaiFarmBlocks.SPIRIT_FARMLAND.get());
        add(PenglaiFarmBlocks.CULTIVATED_HERB.get(), noDrop());
        add(PenglaiFarmBlocks.IMMORTAL_GINSENG_PLANT.get(), createSingleItemTable(cn.star.penglai.farm.PenglaiFarmItems.IMMORTAL_GINSENG_HERB.get()));
        add(PenglaiFarmBlocks.IMMORTAL_QINGLIAN_PLANT.get(), createSingleItemTable(cn.star.penglai.farm.PenglaiFarmItems.IMMORTAL_QINGLIAN_HERB.get()));
        add(PenglaiFarmBlocks.IMMORTAL_XUANWU_PLANT.get(), createSingleItemTable(cn.star.penglai.farm.PenglaiFarmItems.IMMORTAL_XUANWU_HERB.get()));
        add(PenglaiFarmBlocks.IMMORTAL_PANTAO_PLANT.get(), createSingleItemTable(cn.star.penglai.farm.PenglaiFarmItems.IMMORTAL_PANTAO_HERB.get()));
        add(PenglaiFarmBlocks.IMMORTAL_WUDAO_PLANT.get(), createSingleItemTable(cn.star.penglai.farm.PenglaiFarmItems.IMMORTAL_WUDAO_HERB.get()));
        add(PenglaiFarmBlocks.IMMORTAL_QIANHE_PLANT.get(), createSingleItemTable(cn.star.penglai.farm.PenglaiFarmItems.IMMORTAL_QIANHE_HERB.get()));
        add(PenglaiFarmBlocks.IMMORTAL_SHENHUANG_PLANT.get(), createSingleItemTable(cn.star.penglai.farm.PenglaiFarmItems.IMMORTAL_SHENHUANG_HERB.get()));
        for (DeferredBlock<? extends Block> formationBlock : PenglaiFormationBlocks.allBlocks()) {
            dropSelf(formationBlock.get());
        }
    }

    private LootTable.Builder createRichOreDropWithBonusHerbs(Block block, Item item, float min, float max,
                                                              net.minecraft.core.Holder<Enchantment> fortune,
                                                              Item... companionHerbs) {
        LootTable.Builder builder = createSilkTouchDispatchTable(
                block,
                applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(item)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
                                .apply(ApplyBonusCount.addOreBonusCount(fortune))
                )
        );
        for (Item herb : companionHerbs) {
            builder.withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .when(doesNotHaveSilkTouch())
                    .when(LootItemRandomChanceCondition.randomChance(0.10F))
                    .add(LootItem.lootTableItem(herb)));
        }
        return builder;
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        List<Block> blocks = new ArrayList<>();
        PenglaiJadeBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiTileBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiNatureBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiRusticBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiTimberBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiSlateBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiPropBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiFloraBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiOreBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiHerbBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        blocks.add(PenglaiFarmBlocks.SPIRIT_FARMLAND.get());
        blocks.add(PenglaiFarmBlocks.CULTIVATED_HERB.get());
        PenglaiFarmBlocks.immortalPlantBlocks().forEach(b -> blocks.add(b.get()));
        PenglaiFormationBlocks.allBlocks().forEach(b -> blocks.add(b.get()));
        return blocks;
    }
}
