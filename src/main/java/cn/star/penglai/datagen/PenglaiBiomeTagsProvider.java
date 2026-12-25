package cn.star.penglai.datagen;

import cn.star.penglai.Penglai;
import cn.star.penglai.worldgen.biome.PenglaiBiomeTags;
import cn.star.penglai.worldgen.biome.PenglaiBiomes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public final class PenglaiBiomeTagsProvider extends BiomeTagsProvider {
    public PenglaiBiomeTagsProvider(PackOutput output,
                                    CompletableFuture<HolderLookup.Provider> lookupProvider,
                                    @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Penglai.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(PenglaiBiomeTags.IS_OUTER_RING).add(
                PenglaiBiomes.OUTER_BAMBOO_ISLE,
                PenglaiBiomes.OUTER_BLOSSOM_SHORE,
                PenglaiBiomes.OUTER_REED_SHOALS
        );
        tag(PenglaiBiomeTags.IS_INNER_RING).add(
                PenglaiBiomes.INNER_JADE_PEAKS,
                PenglaiBiomes.INNER_CLOUD_VALLEY,
                PenglaiBiomes.INNER_GINKGO_GROVE,
                PenglaiBiomes.INNER_MISTY_GLEN
        );
        tag(PenglaiBiomeTags.IS_CORE_ISLE).add(
                PenglaiBiomes.CORE_IMMORTAL_ISLE,
                PenglaiBiomes.CORE_TRANSCENDENCE_POOL,
                PenglaiBiomes.CORE_IMMORTAL_PALACE,
                PenglaiBiomes.CORE_JADE_GROVE
        );
        tag(PenglaiBiomeTags.IS_PENGLAI)
                .add(PenglaiBiomes.MIST_SHALLOWS)
                .addTag(PenglaiBiomeTags.IS_OUTER_RING)
                .addTag(PenglaiBiomeTags.IS_INNER_RING)
                .addTag(PenglaiBiomeTags.IS_CORE_ISLE);

        tag(PenglaiBiomeTags.HAS_IMMORTAL_PALACE).add(PenglaiBiomes.CORE_IMMORTAL_PALACE);
        tag(PenglaiBiomeTags.HAS_TRANSCENDENCE_POOL).add(PenglaiBiomes.CORE_TRANSCENDENCE_POOL);
        tag(PenglaiBiomeTags.HAS_JADE_CLOUD_ALTAR).addTag(PenglaiBiomeTags.IS_OUTER_RING);
        tag(PenglaiBiomeTags.HAS_HERB_GARDEN).addTag(PenglaiBiomeTags.IS_INNER_RING);
        tag(PenglaiBiomeTags.HAS_OUTER_PAVILION).addTag(PenglaiBiomeTags.IS_OUTER_RING);
        tag(PenglaiBiomeTags.HAS_RUINED_SCRIPTURE_PAVILION).addTag(PenglaiBiomeTags.IS_INNER_RING);
        tag(PenglaiBiomeTags.HAS_ABANDONED_ALCHEMY_HALL).addTag(PenglaiBiomeTags.IS_OUTER_RING);
        tag(PenglaiBiomeTags.HAS_INHERITANCE_STELE_RUIN).addTag(PenglaiBiomeTags.IS_INNER_RING);
        tag(PenglaiBiomeTags.HAS_STAR_OBSERVATORY_RUIN).add(PenglaiBiomes.INNER_JADE_PEAKS);
        tag(PenglaiBiomeTags.HAS_SUNKEN_CORRIDOR_RUIN).add(PenglaiBiomes.MIST_SHALLOWS);
        tag(PenglaiBiomeTags.HAS_OUTER_HERMIT_COTTAGE).addTag(PenglaiBiomeTags.IS_OUTER_RING);
        tag(PenglaiBiomeTags.HAS_OUTER_BAMBOO_PIER).add(PenglaiBiomes.MIST_SHALLOWS, PenglaiBiomes.OUTER_REED_SHOALS);
        tag(PenglaiBiomeTags.HAS_OUTER_STONE_ARCHWAY).addTag(PenglaiBiomeTags.IS_OUTER_RING);
        tag(PenglaiBiomeTags.HAS_INNER_CLOUD_COURTYARD).add(PenglaiBiomes.INNER_CLOUD_VALLEY, PenglaiBiomes.INNER_GINKGO_GROVE);
        tag(PenglaiBiomeTags.HAS_INNER_STONE_BRIDGE).add(PenglaiBiomes.INNER_MISTY_GLEN, PenglaiBiomes.INNER_CLOUD_VALLEY);
        tag(PenglaiBiomeTags.HAS_INNER_TEA_PAVILION).add(PenglaiBiomes.INNER_GINKGO_GROVE, PenglaiBiomes.INNER_JADE_PEAKS);
        tag(PenglaiBiomeTags.HAS_CORE_MOON_GATE_GARDEN).add(PenglaiBiomes.CORE_JADE_GROVE, PenglaiBiomes.CORE_IMMORTAL_ISLE);
        tag(PenglaiBiomeTags.HAS_CORE_BELL_TOWER).add(PenglaiBiomes.CORE_IMMORTAL_ISLE, PenglaiBiomes.CORE_JADE_GROVE);
    }
}
