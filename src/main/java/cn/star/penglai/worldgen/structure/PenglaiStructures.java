package cn.star.penglai.worldgen.structure;

import cn.star.penglai.Penglai;
import cn.star.penglai.worldgen.biome.PenglaiBiomeTags;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Map;

public final class PenglaiStructures {
    public static final ResourceKey<Structure> IMMORTAL_PALACE = structureKey("immortal_palace");
    public static final ResourceKey<Structure> TRANSCENDENCE_POOL = structureKey("transcendence_pool");
    public static final ResourceKey<Structure> JADE_CLOUD_ALTAR = structureKey("jade_cloud_altar");
    public static final ResourceKey<Structure> HERB_GARDEN = structureKey("herb_garden");
    public static final ResourceKey<Structure> OUTER_PAVILION = structureKey("outer_pavilion");
    public static final ResourceKey<Structure> RUINED_SCRIPTURE_PAVILION = structureKey("ruined_scripture_pavilion");
    public static final ResourceKey<Structure> ABANDONED_ALCHEMY_HALL = structureKey("abandoned_alchemy_hall");
    public static final ResourceKey<Structure> INHERITANCE_STELE_RUIN = structureKey("inheritance_stele_ruin");
    public static final ResourceKey<Structure> STAR_OBSERVATORY_RUIN = structureKey("star_observatory_ruin");
    public static final ResourceKey<Structure> SUNKEN_CORRIDOR_RUIN = structureKey("sunken_corridor_ruin");
    public static final ResourceKey<Structure> OUTER_HERMIT_COTTAGE = structureKey("outer_hermit_cottage");
    public static final ResourceKey<Structure> OUTER_BAMBOO_PIER = structureKey("outer_bamboo_pier");
    public static final ResourceKey<Structure> OUTER_STONE_ARCHWAY = structureKey("outer_stone_archway");
    public static final ResourceKey<Structure> INNER_CLOUD_COURTYARD = structureKey("inner_cloud_courtyard");
    public static final ResourceKey<Structure> INNER_STONE_BRIDGE = structureKey("inner_stone_bridge");
    public static final ResourceKey<Structure> INNER_TEA_PAVILION = structureKey("inner_tea_pavilion");
    public static final ResourceKey<Structure> CORE_MOON_GATE_GARDEN = structureKey("core_moon_gate_garden");
    public static final ResourceKey<Structure> CORE_BELL_TOWER = structureKey("core_bell_tower");

    public static final ResourceKey<StructureSet> SET_IMMORTAL_PALACE = setKey("immortal_palace");
    public static final ResourceKey<StructureSet> SET_TRANSCENDENCE_POOL = setKey("transcendence_pool");
    public static final ResourceKey<StructureSet> SET_JADE_CLOUD_ALTAR = setKey("jade_cloud_altar");
    public static final ResourceKey<StructureSet> SET_HERB_GARDEN = setKey("herb_garden");
    public static final ResourceKey<StructureSet> SET_OUTER_PAVILION = setKey("outer_pavilion");
    public static final ResourceKey<StructureSet> SET_RUINED_SCRIPTURE_PAVILION = setKey("ruined_scripture_pavilion");
    public static final ResourceKey<StructureSet> SET_ABANDONED_ALCHEMY_HALL = setKey("abandoned_alchemy_hall");
    public static final ResourceKey<StructureSet> SET_INHERITANCE_STELE_RUIN = setKey("inheritance_stele_ruin");
    public static final ResourceKey<StructureSet> SET_STAR_OBSERVATORY_RUIN = setKey("star_observatory_ruin");
    public static final ResourceKey<StructureSet> SET_SUNKEN_CORRIDOR_RUIN = setKey("sunken_corridor_ruin");
    public static final ResourceKey<StructureSet> SET_OUTER_HERMIT_COTTAGE = setKey("outer_hermit_cottage");
    public static final ResourceKey<StructureSet> SET_OUTER_BAMBOO_PIER = setKey("outer_bamboo_pier");
    public static final ResourceKey<StructureSet> SET_OUTER_STONE_ARCHWAY = setKey("outer_stone_archway");
    public static final ResourceKey<StructureSet> SET_INNER_CLOUD_COURTYARD = setKey("inner_cloud_courtyard");
    public static final ResourceKey<StructureSet> SET_INNER_STONE_BRIDGE = setKey("inner_stone_bridge");
    public static final ResourceKey<StructureSet> SET_INNER_TEA_PAVILION = setKey("inner_tea_pavilion");
    public static final ResourceKey<StructureSet> SET_CORE_MOON_GATE_GARDEN = setKey("core_moon_gate_garden");
    public static final ResourceKey<StructureSet> SET_CORE_BELL_TOWER = setKey("core_bell_tower");

    public static final ResourceKey<LootTable> LOOT_OUTER_PAVILION = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/outer_pavilion"));
    public static final ResourceKey<LootTable> LOOT_RUINED_SCRIPTURE_PAVILION = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/ruined_scripture_pavilion"));
    public static final ResourceKey<LootTable> LOOT_ABANDONED_ALCHEMY_HALL = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/abandoned_alchemy_hall"));
    public static final ResourceKey<LootTable> LOOT_STAR_OBSERVATORY_RUIN = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/star_observatory_ruin"));
    public static final ResourceKey<LootTable> LOOT_SUNKEN_CORRIDOR_RUIN = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/sunken_corridor_ruin"));
    public static final ResourceKey<LootTable> LOOT_OUTER_HERMIT_COTTAGE = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/outer_hermit_cottage"));
    public static final ResourceKey<LootTable> LOOT_OUTER_BAMBOO_PIER = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/outer_bamboo_pier"));
    public static final ResourceKey<LootTable> LOOT_INNER_CLOUD_COURTYARD = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/inner_cloud_courtyard"));
    public static final ResourceKey<LootTable> LOOT_INNER_TEA_PAVILION = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/inner_tea_pavilion"));
    public static final ResourceKey<LootTable> LOOT_CORE_BELL_TOWER = ResourceKey.create(Registries.LOOT_TABLE, Penglai.id("chests/core_bell_tower"));

    private PenglaiStructures() {
    }

    public static void bootstrapStructures(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

        context.register(IMMORTAL_PALACE, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_IMMORTAL_PALACE),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.IMMORTAL_PALACE
        ));

        context.register(TRANSCENDENCE_POOL, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_TRANSCENDENCE_POOL),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.TRANSCENDENCE_POOL
        ));

        context.register(JADE_CLOUD_ALTAR, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_JADE_CLOUD_ALTAR),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.JADE_CLOUD_ALTAR
        ));

        context.register(HERB_GARDEN, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_HERB_GARDEN),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.HERB_GARDEN
        ));

        context.register(OUTER_PAVILION, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_OUTER_PAVILION),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.OUTER_PAVILION
        ));

        context.register(RUINED_SCRIPTURE_PAVILION, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_RUINED_SCRIPTURE_PAVILION),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.RUINED_SCRIPTURE_PAVILION
        ));

        context.register(ABANDONED_ALCHEMY_HALL, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_ABANDONED_ALCHEMY_HALL),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.ABANDONED_ALCHEMY_HALL
        ));

        context.register(INHERITANCE_STELE_RUIN, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_INHERITANCE_STELE_RUIN),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.INHERITANCE_STELE_RUIN
        ));

        context.register(STAR_OBSERVATORY_RUIN, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_STAR_OBSERVATORY_RUIN),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.STAR_OBSERVATORY_RUIN
        ));

        // 沉雾残廊锚定浅海水面，关闭地形适配避免抬升海床成陆地
        context.register(SUNKEN_CORRIDOR_RUIN, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_SUNKEN_CORRIDOR_RUIN),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.NONE
                ),
                PenglaiLandmarkStructure.Kind.SUNKEN_CORRIDOR_RUIN
        ));

        context.register(OUTER_HERMIT_COTTAGE, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_OUTER_HERMIT_COTTAGE),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.OUTER_HERMIT_COTTAGE
        ));

        // 烟波竹渡锚定浅海水面，关闭地形适配防止抬升滩涂
        context.register(OUTER_BAMBOO_PIER, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_OUTER_BAMBOO_PIER),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.NONE
                ),
                PenglaiLandmarkStructure.Kind.OUTER_BAMBOO_PIER
        ));

        context.register(OUTER_STONE_ARCHWAY, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_OUTER_STONE_ARCHWAY),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.OUTER_STONE_ARCHWAY
        ));

        context.register(INNER_CLOUD_COURTYARD, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_INNER_CLOUD_COURTYARD),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.INNER_CLOUD_COURTYARD
        ));

        context.register(INNER_STONE_BRIDGE, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_INNER_STONE_BRIDGE),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.INNER_STONE_BRIDGE
        ));

        context.register(INNER_TEA_PAVILION, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_INNER_TEA_PAVILION),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.INNER_TEA_PAVILION
        ));

        context.register(CORE_MOON_GATE_GARDEN, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_CORE_MOON_GATE_GARDEN),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.CORE_MOON_GATE_GARDEN
        ));

        context.register(CORE_BELL_TOWER, new PenglaiLandmarkStructure(
                new Structure.StructureSettings(
                        biomes.getOrThrow(PenglaiBiomeTags.HAS_CORE_BELL_TOWER),
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                ),
                PenglaiLandmarkStructure.Kind.CORE_BELL_TOWER
        ));
    }

    public static void bootstrapStructureSets(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);

        context.register(SET_IMMORTAL_PALACE, new StructureSet(
                structures.getOrThrow(IMMORTAL_PALACE),
                new FixedChunkStructurePlacement(PenglaiRingGeometry.PALACE_CHUNK_X, PenglaiRingGeometry.PALACE_CHUNK_Z, 190101)
        ));

        context.register(SET_TRANSCENDENCE_POOL, new StructureSet(
                structures.getOrThrow(TRANSCENDENCE_POOL),
                new FixedChunkStructurePlacement(PenglaiRingGeometry.POOL_CHUNK_X, PenglaiRingGeometry.POOL_CHUNK_Z, 190102)
        ));

        context.register(SET_JADE_CLOUD_ALTAR, new StructureSet(
                structures.getOrThrow(JADE_CLOUD_ALTAR),
                new FixedChunkStructurePlacement(PenglaiRingGeometry.ALTAR_CHUNK_X, PenglaiRingGeometry.ALTAR_CHUNK_Z, 190103)
        ));

        // spacing=72 / separation=63 确保任意两座药园最小间隔 >= 64 区块 (1024 格 > 1000 格)
        context.register(SET_HERB_GARDEN, new StructureSet(
                structures.getOrThrow(HERB_GARDEN),
                new AnnulusSpreadStructurePlacement(72, 63, PenglaiRingGeometry.HERB_GARDEN_MIN_R, PenglaiRingGeometry.HERB_GARDEN_MAX_R, 190201)
        ));

        context.register(SET_OUTER_PAVILION, new StructureSet(
                structures.getOrThrow(OUTER_PAVILION),
                new AnnulusSpreadStructurePlacement(24, 12, 1920.0, 2650.0, 190202)
        ));

        context.register(SET_RUINED_SCRIPTURE_PAVILION, new StructureSet(
                structures.getOrThrow(RUINED_SCRIPTURE_PAVILION),
                new AnnulusSpreadStructurePlacement(36, 18, 760.0, 1620.0, 190203)
        ));

        context.register(SET_ABANDONED_ALCHEMY_HALL, new StructureSet(
                structures.getOrThrow(ABANDONED_ALCHEMY_HALL),
                new AnnulusSpreadStructurePlacement(30, 16, 1880.0, 2680.0, 190204)
        ));

        context.register(SET_INHERITANCE_STELE_RUIN, new StructureSet(
                structures.getOrThrow(INHERITANCE_STELE_RUIN),
                new AnnulusSpreadStructurePlacement(26, 13, 700.0, 1650.0, 190205)
        ));

        context.register(SET_STAR_OBSERVATORY_RUIN, new StructureSet(
                structures.getOrThrow(STAR_OBSERVATORY_RUIN),
                new AnnulusSpreadStructurePlacement(34, 17, 740.0, 1620.0, 190206)
        ));

        context.register(SET_SUNKEN_CORRIDOR_RUIN, new StructureSet(
                structures.getOrThrow(SUNKEN_CORRIDOR_RUIN),
                new AnnulusSpreadStructurePlacement(28, 14, 500.0, 2750.0, 190207)
        ));

        context.register(SET_OUTER_HERMIT_COTTAGE, new StructureSet(
                structures.getOrThrow(OUTER_HERMIT_COTTAGE),
                new AnnulusSpreadStructurePlacement(26, 14, 1900.0, 2700.0, 190208)
        ));

        context.register(SET_OUTER_BAMBOO_PIER, new StructureSet(
                structures.getOrThrow(OUTER_BAMBOO_PIER),
                new AnnulusSpreadStructurePlacement(24, 12, 1660.0, 2780.0, 190209)
        ));

        context.register(SET_OUTER_STONE_ARCHWAY, new StructureSet(
                structures.getOrThrow(OUTER_STONE_ARCHWAY),
                new AnnulusSpreadStructurePlacement(28, 15, 1940.0, 2660.0, 190210)
        ));

        context.register(SET_INNER_CLOUD_COURTYARD, new StructureSet(
                structures.getOrThrow(INNER_CLOUD_COURTYARD),
                new AnnulusSpreadStructurePlacement(32, 16, 740.0, 1600.0, 190211)
        ));

        context.register(SET_INNER_STONE_BRIDGE, new StructureSet(
                structures.getOrThrow(INNER_STONE_BRIDGE),
                new AnnulusSpreadStructurePlacement(30, 15, 720.0, 1620.0, 190212)
        ));

        context.register(SET_INNER_TEA_PAVILION, new StructureSet(
                structures.getOrThrow(INNER_TEA_PAVILION),
                new AnnulusSpreadStructurePlacement(28, 14, 760.0, 1600.0, 190213)
        ));

        context.register(SET_CORE_MOON_GATE_GARDEN, new StructureSet(
                structures.getOrThrow(CORE_MOON_GATE_GARDEN),
                new AnnulusSpreadStructurePlacement(18, 10, 120.0, 440.0, 190214)
        ));

        context.register(SET_CORE_BELL_TOWER, new StructureSet(
                structures.getOrThrow(CORE_BELL_TOWER),
                new AnnulusSpreadStructurePlacement(20, 11, 140.0, 440.0, 190215)
        ));
    }

    private static ResourceKey<Structure> structureKey(String name) {
        return ResourceKey.create(Registries.STRUCTURE, Penglai.id(name));
    }

    private static ResourceKey<StructureSet> setKey(String name) {
        return ResourceKey.create(Registries.STRUCTURE_SET, Penglai.id(name));
    }
}
