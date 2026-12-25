package cn.star.penglai.worldgen.structure;

import cn.star.penglai.registry.PenglaiWorldgenRegistries;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;

public final class PenglaiLandmarkStructure extends Structure {
    public static final MapCodec<PenglaiLandmarkStructure> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    settingsCodec(instance),
                    Kind.CODEC.fieldOf("kind").forGetter(s -> s.kind)
            ).apply(instance, PenglaiLandmarkStructure::new)
    );

    private final Kind kind;

    public PenglaiLandmarkStructure(StructureSettings settings, Kind kind) {
        super(settings);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int centerX = context.chunkPos().getMiddleBlockX();
        int centerZ = context.chunkPos().getMiddleBlockZ();
        int baseY = resolveBaseY(centerX, centerZ);
        if (baseY < 0) {
            return Optional.empty();
        }
        BlockPos origin = new BlockPos(centerX, baseY, centerZ);
        Rotation rotation = Rotation.getRandom(context.random());
        return Optional.of(new GenerationStub(origin, builder -> addPiece(builder, origin, rotation)));
    }

    private int resolveBaseY(int centerX, int centerZ) {
        return switch (kind) {
            case IMMORTAL_PALACE -> PenglaiRingGeometry.PALACE_PLATFORM_Y;
            case TRANSCENDENCE_POOL -> PenglaiRingGeometry.POOL_PLATFORM_Y;
            case JADE_CLOUD_ALTAR -> PenglaiRingGeometry.ALTAR_PLATFORM_Y;
            case HERB_GARDEN -> sampleFlatGround(centerX, centerZ, 10, 10);
            case OUTER_PAVILION -> sampleFlatGround(centerX, centerZ, 5, 8);
            case RUINED_SCRIPTURE_PAVILION -> sampleFlatGround(centerX, centerZ, 8, 9);
            case ABANDONED_ALCHEMY_HALL -> sampleFlatGround(centerX, centerZ, 7, 9);
            case INHERITANCE_STELE_RUIN -> sampleFlatGround(centerX, centerZ, 5, 8);
            case STAR_OBSERVATORY_RUIN -> sampleHighlandGround(centerX, centerZ, 6, 12, 78.0);
            case SUNKEN_CORRIDOR_RUIN -> sampleShallowWater(centerX, centerZ, 8);
            case OUTER_HERMIT_COTTAGE -> sampleFlatGround(centerX, centerZ, 7, 8);
            case OUTER_BAMBOO_PIER -> sampleShallowWater(centerX, centerZ, 7);
            case OUTER_STONE_ARCHWAY -> sampleFlatGround(centerX, centerZ, 5, 8);
            case INNER_CLOUD_COURTYARD -> sampleFlatGround(centerX, centerZ, 9, 9);
            case INNER_STONE_BRIDGE -> sampleFlatGround(centerX, centerZ, 7, 10);
            case INNER_TEA_PAVILION -> sampleHighlandGround(centerX, centerZ, 6, 11, 70.0);
            case CORE_MOON_GATE_GARDEN -> sampleFlatGround(centerX, centerZ, 7, 9);
            case CORE_BELL_TOWER -> sampleFlatGround(centerX, centerZ, 6, 10);
        };
    }

    private int sampleHighlandGround(int cx, int cz, int halfSpan, int maxSlope, double minElevation) {
        double hc = PenglaiRingGeometry.sampleSurfaceHeight(cx, cz);
        double h1 = PenglaiRingGeometry.sampleSurfaceHeight(cx - halfSpan, cz - halfSpan);
        double h2 = PenglaiRingGeometry.sampleSurfaceHeight(cx + halfSpan, cz - halfSpan);
        double h3 = PenglaiRingGeometry.sampleSurfaceHeight(cx - halfSpan, cz + halfSpan);
        double h4 = PenglaiRingGeometry.sampleSurfaceHeight(cx + halfSpan, cz + halfSpan);
        double min = Math.min(hc, Math.min(Math.min(h1, h2), Math.min(h3, h4)));
        double max = Math.max(hc, Math.max(Math.max(h1, h2), Math.max(h3, h4)));
        if (min < minElevation || max - min > maxSlope) {
            return -1;
        }
        return (int) Math.round((hc + h1 + h2 + h3 + h4) * 0.2);
    }

    private int sampleShallowWater(int cx, int cz, int halfSpan) {
        double hc = PenglaiRingGeometry.sampleSurfaceHeight(cx, cz);
        double h1 = PenglaiRingGeometry.sampleSurfaceHeight(cx - halfSpan, cz - halfSpan);
        double h2 = PenglaiRingGeometry.sampleSurfaceHeight(cx + halfSpan, cz - halfSpan);
        double h3 = PenglaiRingGeometry.sampleSurfaceHeight(cx - halfSpan, cz + halfSpan);
        double h4 = PenglaiRingGeometry.sampleSurfaceHeight(cx + halfSpan, cz + halfSpan);
        double min = Math.min(hc, Math.min(Math.min(h1, h2), Math.min(h3, h4)));
        double max = Math.max(hc, Math.max(Math.max(h1, h2), Math.max(h3, h4)));
        if (min < 46.0 || max > 61.5) {
            return -1;
        }
        return PenglaiRingGeometry.SEA_LEVEL;
    }

    private int sampleFlatGround(int cx, int cz, int halfSpan, int maxSlope) {
        double hc = PenglaiRingGeometry.sampleSurfaceHeight(cx, cz);
        double h1 = PenglaiRingGeometry.sampleSurfaceHeight(cx - halfSpan, cz - halfSpan);
        double h2 = PenglaiRingGeometry.sampleSurfaceHeight(cx + halfSpan, cz - halfSpan);
        double h3 = PenglaiRingGeometry.sampleSurfaceHeight(cx - halfSpan, cz + halfSpan);
        double h4 = PenglaiRingGeometry.sampleSurfaceHeight(cx + halfSpan, cz + halfSpan);
        double min = Math.min(hc, Math.min(Math.min(h1, h2), Math.min(h3, h4)));
        double max = Math.max(hc, Math.max(Math.max(h1, h2), Math.max(h3, h4)));
        if (min <= PenglaiRingGeometry.SEA_LEVEL + 1.0 || max - min > maxSlope) {
            return -1;
        }
        return (int) Math.round((hc + h1 + h2 + h3 + h4) * 0.2);
    }

    private void addPiece(StructurePiecesBuilder builder, BlockPos origin, Rotation rotation) {
        // 3 座核心唯一地标保持正朝向以契合地形压平与方位叙事，7 座常规遗迹启用四向旋转
        switch (kind) {
            case IMMORTAL_PALACE -> builder.addPiece(new ImmortalPalacePiece(origin.getX(), origin.getY(), origin.getZ()));
            case TRANSCENDENCE_POOL -> builder.addPiece(new TranscendencePoolPiece(origin.getX(), origin.getY(), origin.getZ()));
            case JADE_CLOUD_ALTAR -> builder.addPiece(new JadeCloudAltarPiece(origin.getX(), origin.getY(), origin.getZ()));
            case HERB_GARDEN -> builder.addPiece(new HerbGardenPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case OUTER_PAVILION -> builder.addPiece(new OuterPavilionPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case RUINED_SCRIPTURE_PAVILION -> builder.addPiece(new RuinedScripturePavilionPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case ABANDONED_ALCHEMY_HALL -> builder.addPiece(new AbandonedAlchemyHallPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case INHERITANCE_STELE_RUIN -> builder.addPiece(new InheritanceSteleRuinPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case STAR_OBSERVATORY_RUIN -> builder.addPiece(new StarObservatoryRuinPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case SUNKEN_CORRIDOR_RUIN -> builder.addPiece(new SunkenCorridorRuinPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case OUTER_HERMIT_COTTAGE -> builder.addPiece(new OuterHermitCottagePiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case OUTER_BAMBOO_PIER -> builder.addPiece(new OuterBambooPierPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case OUTER_STONE_ARCHWAY -> builder.addPiece(new OuterStoneArchwayPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case INNER_CLOUD_COURTYARD -> builder.addPiece(new InnerCloudCourtyardPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case INNER_STONE_BRIDGE -> builder.addPiece(new InnerStoneBridgePiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case INNER_TEA_PAVILION -> builder.addPiece(new InnerTeaPavilionPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case CORE_MOON_GATE_GARDEN -> builder.addPiece(new CoreMoonGateGardenPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
            case CORE_BELL_TOWER -> builder.addPiece(new CoreBellTowerPiece(origin.getX(), origin.getY(), origin.getZ(), rotation));
        }
    }

    @Override
    public StructureType<?> type() {
        return PenglaiWorldgenRegistries.LANDMARK_STRUCTURE.get();
    }

    public enum Kind implements StringRepresentable {
        IMMORTAL_PALACE("immortal_palace"),
        TRANSCENDENCE_POOL("transcendence_pool"),
        JADE_CLOUD_ALTAR("jade_cloud_altar"),
        HERB_GARDEN("herb_garden"),
        OUTER_PAVILION("outer_pavilion"),
        RUINED_SCRIPTURE_PAVILION("ruined_scripture_pavilion"),
        ABANDONED_ALCHEMY_HALL("abandoned_alchemy_hall"),
        INHERITANCE_STELE_RUIN("inheritance_stele_ruin"),
        STAR_OBSERVATORY_RUIN("star_observatory_ruin"),
        SUNKEN_CORRIDOR_RUIN("sunken_corridor_ruin"),
        OUTER_HERMIT_COTTAGE("outer_hermit_cottage"),
        OUTER_BAMBOO_PIER("outer_bamboo_pier"),
        OUTER_STONE_ARCHWAY("outer_stone_archway"),
        INNER_CLOUD_COURTYARD("inner_cloud_courtyard"),
        INNER_STONE_BRIDGE("inner_stone_bridge"),
        INNER_TEA_PAVILION("inner_tea_pavilion"),
        CORE_MOON_GATE_GARDEN("core_moon_gate_garden"),
        CORE_BELL_TOWER("core_bell_tower");

        public static final EnumCodec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String serializedName;

        Kind(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
