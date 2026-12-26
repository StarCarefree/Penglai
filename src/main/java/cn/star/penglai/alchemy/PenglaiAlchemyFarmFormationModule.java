package cn.star.penglai.alchemy;

import cn.star.penglai.Penglai;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.farm.PenglaiFarmEvents;
import cn.star.penglai.farm.PenglaiFarmItems;
import cn.star.penglai.formation.FormationManager;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.formation.PenglaiFormationItems;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public final class PenglaiAlchemyFarmFormationModule {
    private PenglaiAlchemyFarmFormationModule() {
    }

    public static void register(IEventBus modBus) {
        PenglaiPillItems.register(modBus);
        PenglaiAlchemyEntities.register(modBus);
        PenglaiFarmBlocks.register(modBus);
        PenglaiFarmItems.register(modBus);
        PenglaiFormationBlocks.register(modBus);
        PenglaiFormationItems.register(modBus);
    }

    public static void registerForgeEvents(IEventBus forgeBus) {
        forgeBus.addListener(PenglaiFarmEvents::onRightClickBlock);
        forgeBus.addListener(FormationManager::onLivingIncomingDamage);
        forgeBus.addListener(AlchemyBuffData::onLivingIncomingDamage);
        forgeBus.addListener(AlchemyBuffData::onLivingDamagePost);
        forgeBus.addListener(AlchemyBuffData::onLivingHeal);
        forgeBus.addListener(AlchemyBuffData::onLivingDeath);
        forgeBus.addListener(AlchemyBuffData::onMobEffectApplicable);
        forgeBus.addListener(AlchemyBuffData::onCriticalHit);
        forgeBus.addListener(AlchemyBuffData::onLivingChangeTarget);
        forgeBus.addListener(AlchemyBuffData::onBlockBreak);
        forgeBus.addListener((ServerTickEvent.Post e) -> AlchemySessionManager.tickAll(e.getServer()));
        forgeBus.addListener((PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                AlchemyBuffData.tickPlayer(sp);
            }
        });
        forgeBus.addListener((PlayerEvent.PlayerLoggedOutEvent e) ->
                AlchemyBuffData.clearPlayer(e.getEntity().getUUID()));
        forgeBus.addListener((PlayerEvent.PlayerRespawnEvent e) -> {
            if (!e.isEndConquered()) {
                AlchemyBuffData.clearPlayer(e.getEntity().getUUID());
            }
        });
        forgeBus.addListener((LevelEvent.Unload e) -> {
            if (e.getLevel() instanceof ServerLevel sl) {
                FormationManager.clearDimension(sl.dimension());
            }
        });
        forgeBus.addListener((ServerStoppingEvent e) -> {
            AlchemySessionManager.clearAll();
            AlchemyBuffData.clearAll();
            FormationManager.clearAll();
        });
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        PenglaiPillItems.addTranslations(zh, en);
        PenglaiAlchemyEntities.addTranslations(zh, en);
        AlchemySessionManager.addTranslations(zh, en);
        PenglaiFarmBlocks.addTranslations(zh, en);
        PenglaiFarmItems.addTranslations(zh, en);
        PenglaiFormationBlocks.addTranslations(zh, en);
        PenglaiFormationItems.addTranslations(zh, en);
    }

    public static List<DeferredItem<? extends Item>> allCreativeTabItems() {
        List<DeferredItem<? extends Item>> list = new ArrayList<>();
        list.addAll(PenglaiPillItems.allItems());
        list.addAll(PenglaiFormationItems.allItems());
        list.addAll(PenglaiFarmItems.allItems());
        return list;
    }

    public static void buildRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiFormationBlocks.FORMATION_CORE.get())
                .pattern("JSJ")
                .pattern("SVS")
                .pattern("JSJ")
                .define('J', PenglaiJadeBlocks.WHITE_JADE_BLOCK.get())
                .define('S', PenglaiSpiritItems.SPIRIT_STONE.get())
                .define('V', PenglaiSpiritItems.VOID_SHARD.get())
                .unlockedBy("has_spirit_stone", has(PenglaiSpiritItems.SPIRIT_STONE.get()))
                .save(output, Penglai.id("formation_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, PenglaiFormationBlocks.FORMATION_PILLAR.get(), 2)
                .pattern(" S ")
                .pattern(" P ")
                .pattern(" P ")
                .define('P', PenglaiJadeBlocks.WHITE_JADE_PILLAR.get())
                .define('S', PenglaiSpiritItems.SPIRIT_STONE.get())
                .unlockedBy("has_spirit_stone", has(PenglaiSpiritItems.SPIRIT_STONE.get()))
                .save(output, Penglai.id("formation_pillar"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PenglaiPillItems.SAINT_SUMMON_INCENSE.get())
                .requires(PenglaiSpiritItems.SPIRIT_STONE.get(), 4)
                .requires(PenglaiSpiritItems.VOID_SHARD.get(), 2)
                .requires(PenglaiHerbItems.DEW_CONDENSE_GRASS.get(), 2)
                .requires(Items.GOLD_INGOT)
                .unlockedBy("has_void_shard", has(PenglaiSpiritItems.VOID_SHARD.get()))
                .save(output, Penglai.id("saint_summon_incense"));
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }
}
