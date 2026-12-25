package cn.star.penglai.loot;

import cn.star.penglai.Penglai;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.concurrent.CompletableFuture;

public final class PenglaiGlobalLootModifiersProvider extends GlobalLootModifierProvider {
    private static final ResourceLocation SPIRIT_STONE = Penglai.id("spirit_stone");
    private static final ResourceLocation VOID_SHARD = Penglai.id("void_shard");

    public PenglaiGlobalLootModifiersProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Penglai.MODID);
    }

    @Override
    protected void start() {
        // 主世界遗迹：道宫小法术玉卷 + 灵石
        addChestModifier("overworld_shipwreck_treasure", "chests/shipwreck_treasure", "daogong", 0.16F, SPIRIT_STONE, 1, 3, 0.70F);
        addChestModifier("overworld_desert_pyramid", "chests/desert_pyramid", "daogong", 0.18F, SPIRIT_STONE, 1, 3, 0.70F);
        addChestModifier("overworld_jungle_temple", "chests/jungle_temple", "daogong", 0.18F, SPIRIT_STONE, 1, 3, 0.70F);
        addChestModifier("overworld_simple_dungeon", "chests/simple_dungeon", "daogong", 0.12F, SPIRIT_STONE, 1, 2, 0.55F);

        // 末地城与远古城市：化龙高阶术法玉卷 + 空灵片
        addChestModifier("end_city_treasure_art", "chests/end_city_treasure", "hualong", 0.25F, VOID_SHARD, 1, 2, 0.70F);
        addChestModifier("ancient_city_art", "chests/ancient_city", "hualong", 0.28F, VOID_SHARD, 1, 2, 0.75F);

        // 蓬莱外岛与内岛结构宝箱动态注入术法玉卷
        addPenglaiChestScroll("penglai_outer_pavilion_art", "chests/outer_pavilion", "daogong", 0.25F);
        addPenglaiChestScroll("penglai_outer_hermit_cottage_art", "chests/outer_hermit_cottage", "daogong", 0.25F);
        addPenglaiChestScroll("penglai_outer_bamboo_pier_art", "chests/outer_bamboo_pier", "daogong", 0.20F);
        addPenglaiChestScroll("penglai_abandoned_alchemy_hall_art", "chests/abandoned_alchemy_hall", "daogong", 0.22F);
        addPenglaiChestScroll("penglai_ruined_scripture_pavilion_art", "chests/ruined_scripture_pavilion", "hualong", 0.35F);
        addPenglaiChestScroll("penglai_star_observatory_ruin_art", "chests/star_observatory_ruin", "hualong", 0.25F);
        addPenglaiChestScroll("penglai_inner_cloud_courtyard_art", "chests/inner_cloud_courtyard", "hualong", 0.25F);
        addPenglaiChestScroll("penglai_inner_tea_pavilion_art", "chests/inner_tea_pavilion", "hualong", 0.25F);
    }

    private void addChestModifier(String name,
                                  String vanillaTablePath,
                                  String poolTier,
                                  float scrollChance,
                                  ResourceLocation bonusItem,
                                  int bonusMin,
                                  int bonusMax,
                                  float bonusChance) {
        add(name, new InjectArtScrollLootModifier(
                new LootItemCondition[]{LootTableIdCondition.builder(ResourceLocation.withDefaultNamespace(vanillaTablePath)).build()},
                poolTier, scrollChance, bonusItem, bonusMin, bonusMax, bonusChance
        ));
    }

    private void addPenglaiChestScroll(String name, String penglaiTablePath, String poolTier, float scrollChance) {
        add(name, new InjectArtScrollLootModifier(
                new LootItemCondition[]{LootTableIdCondition.builder(Penglai.id(penglaiTablePath)).build()},
                poolTier, scrollChance, SPIRIT_STONE, 1, 1, 0.0F
        ));
    }
}
