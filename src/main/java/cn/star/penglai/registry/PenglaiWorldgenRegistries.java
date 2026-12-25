package cn.star.penglai.registry;

import cn.star.penglai.Penglai;
import cn.star.penglai.worldgen.biome.PenglaiBiomeSource;
import cn.star.penglai.worldgen.density.PenglaiFinalDensityFunction;
import cn.star.penglai.worldgen.density.PenglaiSurfaceHeightDensityFunction;
import cn.star.penglai.worldgen.structure.AbandonedAlchemyHallPiece;
import cn.star.penglai.worldgen.structure.AnnulusSpreadStructurePlacement;
import cn.star.penglai.worldgen.structure.CoreBellTowerPiece;
import cn.star.penglai.worldgen.structure.CoreMoonGateGardenPiece;
import cn.star.penglai.worldgen.structure.FixedChunkStructurePlacement;
import cn.star.penglai.worldgen.structure.HerbGardenPiece;
import cn.star.penglai.worldgen.structure.ImmortalPalacePiece;
import cn.star.penglai.worldgen.structure.InheritanceSteleRuinPiece;
import cn.star.penglai.worldgen.structure.InnerCloudCourtyardPiece;
import cn.star.penglai.worldgen.structure.InnerStoneBridgePiece;
import cn.star.penglai.worldgen.structure.InnerTeaPavilionPiece;
import cn.star.penglai.worldgen.structure.JadeCloudAltarPiece;
import cn.star.penglai.worldgen.structure.OuterBambooPierPiece;
import cn.star.penglai.worldgen.structure.OuterHermitCottagePiece;
import cn.star.penglai.worldgen.structure.OuterPavilionPiece;
import cn.star.penglai.worldgen.structure.OuterStoneArchwayPiece;
import cn.star.penglai.worldgen.structure.PenglaiLandmarkStructure;
import cn.star.penglai.worldgen.structure.RuinedScripturePavilionPiece;
import cn.star.penglai.worldgen.structure.StarObservatoryRuinPiece;
import cn.star.penglai.worldgen.structure.SunkenCorridorRuinPiece;
import cn.star.penglai.worldgen.structure.TranscendencePoolPiece;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PenglaiWorldgenRegistries {
    private static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, Penglai.MODID);
    private static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_FUNCTIONS =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, Penglai.MODID);
    private static final DeferredRegister<StructurePlacementType<?>> STRUCTURE_PLACEMENTS =
            DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, Penglai.MODID);
    private static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, Penglai.MODID);
    private static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, Penglai.MODID);

    public static final DeferredHolder<MapCodec<? extends BiomeSource>, MapCodec<PenglaiBiomeSource>> PENGLAI_BIOME_SOURCE =
            BIOME_SOURCES.register("penglai", () -> PenglaiBiomeSource.CODEC);

    public static final DeferredHolder<MapCodec<? extends DensityFunction>, MapCodec<PenglaiSurfaceHeightDensityFunction>> SURFACE_HEIGHT_DF =
            DENSITY_FUNCTIONS.register("surface_height", () -> PenglaiSurfaceHeightDensityFunction.MAP_CODEC);
    public static final DeferredHolder<MapCodec<? extends DensityFunction>, MapCodec<PenglaiFinalDensityFunction>> FINAL_DENSITY_DF =
            DENSITY_FUNCTIONS.register("final_density", () -> PenglaiFinalDensityFunction.MAP_CODEC);

    public static final DeferredHolder<StructurePlacementType<?>, StructurePlacementType<FixedChunkStructurePlacement>> FIXED_CHUNK_PLACEMENT =
            STRUCTURE_PLACEMENTS.register("fixed_chunk", () -> () -> FixedChunkStructurePlacement.CODEC);
    public static final DeferredHolder<StructurePlacementType<?>, StructurePlacementType<AnnulusSpreadStructurePlacement>> ANNULUS_SPREAD_PLACEMENT =
            STRUCTURE_PLACEMENTS.register("annulus_spread", () -> () -> AnnulusSpreadStructurePlacement.CODEC);

    public static final DeferredHolder<StructureType<?>, StructureType<PenglaiLandmarkStructure>> LANDMARK_STRUCTURE =
            STRUCTURE_TYPES.register("landmark", () -> () -> PenglaiLandmarkStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> IMMORTAL_PALACE_PIECE =
            STRUCTURE_PIECES.register("immortal_palace", () -> (StructurePieceType.ContextlessType) ImmortalPalacePiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> TRANSCENDENCE_POOL_PIECE =
            STRUCTURE_PIECES.register("transcendence_pool", () -> (StructurePieceType.ContextlessType) TranscendencePoolPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> JADE_CLOUD_ALTAR_PIECE =
            STRUCTURE_PIECES.register("jade_cloud_altar", () -> (StructurePieceType.ContextlessType) JadeCloudAltarPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> HERB_GARDEN_PIECE =
            STRUCTURE_PIECES.register("herb_garden", () -> (StructurePieceType.ContextlessType) HerbGardenPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> OUTER_PAVILION_PIECE =
            STRUCTURE_PIECES.register("outer_pavilion", () -> (StructurePieceType.ContextlessType) OuterPavilionPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> RUINED_SCRIPTURE_PAVILION_PIECE =
            STRUCTURE_PIECES.register("ruined_scripture_pavilion", () -> (StructurePieceType.ContextlessType) RuinedScripturePavilionPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> ABANDONED_ALCHEMY_HALL_PIECE =
            STRUCTURE_PIECES.register("abandoned_alchemy_hall", () -> (StructurePieceType.ContextlessType) AbandonedAlchemyHallPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> INHERITANCE_STELE_RUIN_PIECE =
            STRUCTURE_PIECES.register("inheritance_stele_ruin", () -> (StructurePieceType.ContextlessType) InheritanceSteleRuinPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> STAR_OBSERVATORY_RUIN_PIECE =
            STRUCTURE_PIECES.register("star_observatory_ruin", () -> (StructurePieceType.ContextlessType) StarObservatoryRuinPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> SUNKEN_CORRIDOR_RUIN_PIECE =
            STRUCTURE_PIECES.register("sunken_corridor_ruin", () -> (StructurePieceType.ContextlessType) SunkenCorridorRuinPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> OUTER_HERMIT_COTTAGE_PIECE =
            STRUCTURE_PIECES.register("outer_hermit_cottage", () -> (StructurePieceType.ContextlessType) OuterHermitCottagePiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> OUTER_BAMBOO_PIER_PIECE =
            STRUCTURE_PIECES.register("outer_bamboo_pier", () -> (StructurePieceType.ContextlessType) OuterBambooPierPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> OUTER_STONE_ARCHWAY_PIECE =
            STRUCTURE_PIECES.register("outer_stone_archway", () -> (StructurePieceType.ContextlessType) OuterStoneArchwayPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> INNER_CLOUD_COURTYARD_PIECE =
            STRUCTURE_PIECES.register("inner_cloud_courtyard", () -> (StructurePieceType.ContextlessType) InnerCloudCourtyardPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> INNER_STONE_BRIDGE_PIECE =
            STRUCTURE_PIECES.register("inner_stone_bridge", () -> (StructurePieceType.ContextlessType) InnerStoneBridgePiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> INNER_TEA_PAVILION_PIECE =
            STRUCTURE_PIECES.register("inner_tea_pavilion", () -> (StructurePieceType.ContextlessType) InnerTeaPavilionPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> CORE_MOON_GATE_GARDEN_PIECE =
            STRUCTURE_PIECES.register("core_moon_gate_garden", () -> (StructurePieceType.ContextlessType) CoreMoonGateGardenPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> CORE_BELL_TOWER_PIECE =
            STRUCTURE_PIECES.register("core_bell_tower", () -> (StructurePieceType.ContextlessType) CoreBellTowerPiece::new);

    private PenglaiWorldgenRegistries() {
    }

    public static void register(IEventBus modEventBus) {
        BIOME_SOURCES.register(modEventBus);
        DENSITY_FUNCTIONS.register(modEventBus);
        STRUCTURE_PLACEMENTS.register(modEventBus);
        STRUCTURE_TYPES.register(modEventBus);
        STRUCTURE_PIECES.register(modEventBus);
    }
}
