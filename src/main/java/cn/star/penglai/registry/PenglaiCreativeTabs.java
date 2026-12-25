package cn.star.penglai.registry;

import cn.star.penglai.Penglai;
import cn.star.penglai.alchemy.PenglaiPillItems;
import cn.star.penglai.art.AbstractPenglaiArt;
import cn.star.penglai.art.ArtTier;
import cn.star.penglai.art.PenglaiArtItems;
import cn.star.penglai.art.PenglaiArtRegistry;
import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.jade.PenglaiJadeBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.block.ore.PenglaiOreBlocks;
import cn.star.penglai.block.prop.PenglaiPropBlocks;
import cn.star.penglai.block.rustic.PenglaiRusticBlocks;
import cn.star.penglai.block.slate.PenglaiSlateBlocks;
import cn.star.penglai.block.tile.PenglaiTileBlocks;
import cn.star.penglai.block.timber.PenglaiTimberBlocks;
import cn.star.penglai.equipment.PenglaiEquipmentItems;
import cn.star.penglai.farm.PenglaiFarmBlocks;
import cn.star.penglai.farm.PenglaiFarmItems;
import cn.star.penglai.formation.PenglaiFormationBlocks;
import cn.star.penglai.formation.PenglaiFormationItems;
import cn.star.penglai.herb.PenglaiHerbItems;
import cn.star.penglai.item.compass.PenglaiCompassItems;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PenglaiCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Penglai.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BUILDING = TABS.register("building", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.penglai.building"))
                    .icon(() -> PenglaiJadeBlocks.JADE_LANTERN.get().asItem().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        PenglaiJadeBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiTileBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiNatureBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiRusticBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiTimberBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiSlateBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiPropBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiFloraBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                    })
                    .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MATERIALS = TABS.register("materials", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.penglai.materials"))
                    .icon(() -> PenglaiSpiritItems.SPIRIT_STONE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        PenglaiOreBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiSpiritItems.allItems().forEach(i -> output.accept(i.get()));
                        output.accept(PenglaiCompassItems.SPACE_COMPASS.get());
                        output.accept(PenglaiFarmBlocks.SPIRIT_FARMLAND.get());
                        PenglaiFormationBlocks.allBlocks().forEach(b -> output.accept(b.get()));
                        PenglaiEquipmentItems.allMaterialItems().forEach(i -> output.accept(i.get()));
                    })
                    .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> HERBS_ALCHEMY = TABS.register("herbs_alchemy", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.penglai.herbs_alchemy"))
                    .icon(() -> PenglaiCompassItems.ALCHEMY_CODEX.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        PenglaiHerbItems.allItems().forEach(i -> output.accept(i.get()));
                        PenglaiFarmItems.allItems().forEach(i -> output.accept(i.get()));
                        output.accept(PenglaiCompassItems.ALCHEMY_CODEX.get());
                        PenglaiPillItems.allItems().forEach(i -> output.accept(i.get()));
                    })
                    .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARTS = TABS.register("arts", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.penglai.arts"))
                    .icon(() -> PenglaiArtItems.XUSHEN_JADE_SLIP.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (AbstractPenglaiArt art : PenglaiArtRegistry.all()) {
                            if (art.tier() == ArtTier.SIJI_WEAPON) {
                                output.accept(PenglaiArtItems.createSeal(art.id()));
                            } else if (art.tier() != ArtTier.SPECIAL_SECRET) {
                                output.accept(PenglaiArtItems.createScroll(art.id()));
                            }
                        }
                        output.accept(PenglaiArtItems.XUSHEN_JADE_SLIP.get());
                        PenglaiFormationItems.allItems().forEach(i -> output.accept(i.get()));
                    })
                    .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARTIFACTS = TABS.register("artifacts", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.penglai.artifacts"))
                    .icon(() -> PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        PenglaiEquipmentItems.allEquipmentItems().forEach(i -> output.accept(i.get()));
                    })
                    .build()
    );

    private PenglaiCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("itemGroup.penglai.building", "蓬莱 · 建材与家具");
        en.accept("itemGroup.penglai.building", "Penglai: Building & Props");

        zh.accept("itemGroup.penglai.materials", "蓬莱 · 灵材与矿石");
        en.accept("itemGroup.penglai.materials", "Penglai: Materials & Ores");

        zh.accept("itemGroup.penglai.herbs_alchemy", "蓬莱 · 药材与丹药");
        en.accept("itemGroup.penglai.herbs_alchemy", "Penglai: Herbs & Alchemy");

        zh.accept("itemGroup.penglai.arts", "蓬莱 · 术法与神通");
        en.accept("itemGroup.penglai.arts", "Penglai: Arts & Divine Skills");

        zh.accept("itemGroup.penglai.artifacts", "蓬莱 · 灵器与仙兵");
        en.accept("itemGroup.penglai.artifacts", "Penglai: Artifacts & Relics");
    }
}
