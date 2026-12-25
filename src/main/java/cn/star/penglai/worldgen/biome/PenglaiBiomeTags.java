package cn.star.penglai.worldgen.biome;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class PenglaiBiomeTags {
    public static final TagKey<Biome> IS_PENGLAI = create("is_penglai");
    public static final TagKey<Biome> IS_OUTER_RING = create("is_outer_ring");
    public static final TagKey<Biome> IS_INNER_RING = create("is_inner_ring");
    public static final TagKey<Biome> IS_CORE_ISLE = create("is_core_isle");

    public static final TagKey<Biome> HAS_IMMORTAL_PALACE = create("has_structure/immortal_palace");
    public static final TagKey<Biome> HAS_TRANSCENDENCE_POOL = create("has_structure/transcendence_pool");
    public static final TagKey<Biome> HAS_JADE_CLOUD_ALTAR = create("has_structure/jade_cloud_altar");
    public static final TagKey<Biome> HAS_HERB_GARDEN = create("has_structure/herb_garden");
    public static final TagKey<Biome> HAS_OUTER_PAVILION = create("has_structure/outer_pavilion");
    public static final TagKey<Biome> HAS_RUINED_SCRIPTURE_PAVILION = create("has_structure/ruined_scripture_pavilion");
    public static final TagKey<Biome> HAS_ABANDONED_ALCHEMY_HALL = create("has_structure/abandoned_alchemy_hall");
    public static final TagKey<Biome> HAS_INHERITANCE_STELE_RUIN = create("has_structure/inheritance_stele_ruin");
    public static final TagKey<Biome> HAS_STAR_OBSERVATORY_RUIN = create("has_structure/star_observatory_ruin");
    public static final TagKey<Biome> HAS_SUNKEN_CORRIDOR_RUIN = create("has_structure/sunken_corridor_ruin");
    public static final TagKey<Biome> HAS_OUTER_HERMIT_COTTAGE = create("has_structure/outer_hermit_cottage");
    public static final TagKey<Biome> HAS_OUTER_BAMBOO_PIER = create("has_structure/outer_bamboo_pier");
    public static final TagKey<Biome> HAS_OUTER_STONE_ARCHWAY = create("has_structure/outer_stone_archway");
    public static final TagKey<Biome> HAS_INNER_CLOUD_COURTYARD = create("has_structure/inner_cloud_courtyard");
    public static final TagKey<Biome> HAS_INNER_STONE_BRIDGE = create("has_structure/inner_stone_bridge");
    public static final TagKey<Biome> HAS_INNER_TEA_PAVILION = create("has_structure/inner_tea_pavilion");
    public static final TagKey<Biome> HAS_CORE_MOON_GATE_GARDEN = create("has_structure/core_moon_gate_garden");
    public static final TagKey<Biome> HAS_CORE_BELL_TOWER = create("has_structure/core_bell_tower");

    private PenglaiBiomeTags() {
    }

    private static TagKey<Biome> create(String path) {
        return TagKey.create(Registries.BIOME, Penglai.id(path));
    }
}
