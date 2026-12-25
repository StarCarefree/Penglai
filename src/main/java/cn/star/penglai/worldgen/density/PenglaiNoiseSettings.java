package cn.star.penglai.worldgen.density;

import cn.star.penglai.block.flora.PenglaiFloraBlocks;
import cn.star.penglai.block.nature.PenglaiNatureBlocks;
import cn.star.penglai.worldgen.biome.PenglaiBiomes;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

import java.util.List;

public final class PenglaiNoiseSettings {
    private PenglaiNoiseSettings() {
    }

    public static void bootstrap(BootstrapContext<NoiseGeneratorSettings> context) {
        DensityFunction cachedHeight = DensityFunctions.flatCache(PenglaiSurfaceHeightDensityFunction.INSTANCE);
        DensityFunction baseDensity = new PenglaiFinalDensityFunction(cachedHeight);
        DensityFunction finalDensity = DensityFunctions.interpolated(baseDensity);
        DensityFunction zero = DensityFunctions.zero();

        NoiseRouter router = new NoiseRouter(
                zero,
                zero,
                zero,
                zero,
                zero,
                zero,
                zero,
                zero,
                zero,
                zero,
                baseDensity,
                finalDensity,
                zero,
                zero,
                zero
        );

        NoiseGeneratorSettings settings = new NoiseGeneratorSettings(
                NoiseSettings.create(PenglaiRingGeometry.MIN_Y, PenglaiRingGeometry.HEIGHT, 1, 2),
                Blocks.STONE.defaultBlockState(),
                Blocks.WATER.defaultBlockState(),
                router,
                surfaceRules(),
                List.of(),
                PenglaiRingGeometry.SEA_LEVEL,
                false,
                false,
                false,
                false
        );

        context.register(PenglaiDimensions.PENGLAI_NOISE_SETTINGS, settings);
    }

    private static SurfaceRules.RuleSource surfaceRules() {
        SurfaceRules.RuleSource grass = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
        SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
        SurfaceRules.RuleSource sand = SurfaceRules.state(Blocks.SAND.defaultBlockState());
        SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());
        SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
        SurfaceRules.RuleSource immortalJadeRock = SurfaceRules.state(PenglaiNatureBlocks.IMMORTAL_JADE_ROCK.get().defaultBlockState());
        SurfaceRules.RuleSource spiritMossSoil = SurfaceRules.state(PenglaiNatureBlocks.SPIRIT_MOSS_SOIL.get().defaultBlockState());
        SurfaceRules.RuleSource coastalSiltSand = SurfaceRules.state(PenglaiFloraBlocks.COASTAL_SILT_SAND.get().defaultBlockState());
        SurfaceRules.RuleSource mossyCliffStone = SurfaceRules.state(PenglaiFloraBlocks.MOSSY_CLIFF_STONE.get().defaultBlockState());
        SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
        SurfaceRules.RuleSource bedrock = SurfaceRules.state(Blocks.BEDROCK.defaultBlockState());

        SurfaceRules.ConditionSource aboveWater = SurfaceRules.waterBlockCheck(0, 0);
        SurfaceRules.ConditionSource steep = SurfaceRules.steep();
        SurfaceRules.ConditionSource lowShoal = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(67), 0));

        SurfaceRules.RuleSource bedrockFloor = SurfaceRules.ifTrue(
                SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.absolute(0), VerticalAnchor.absolute(4)),
                bedrock
        );

        SurfaceRules.RuleSource shallowsSurface = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.MIST_SHALLOWS),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(59), 0), sand),
                        SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(54), 0), gravel),
                        clay
                )
        );

        // 陡崖露岩、缓坡留土，避免高海拔山峰一刀切全白岩
        SurfaceRules.RuleSource jadePeakSurface = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.INNER_JADE_PEAKS),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(
                                SurfaceRules.yBlockCheck(VerticalAnchor.absolute(116), 0),
                                SurfaceRules.ifTrue(steep, immortalJadeRock)
                        ),
                        SurfaceRules.ifTrue(
                                SurfaceRules.yBlockCheck(VerticalAnchor.absolute(92), 0),
                                SurfaceRules.ifTrue(steep, andesite)
                        ),
                        SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(132), 0), immortalJadeRock)
                )
        );

        SurfaceRules.RuleSource palaceSurface = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.CORE_IMMORTAL_PALACE),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(steep, immortalJadeRock),
                        SurfaceRules.ifTrue(aboveWater, grass),
                        immortalJadeRock
                )
        );

        SurfaceRules.RuleSource poolSurface = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.CORE_TRANSCENDENCE_POOL),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(steep, immortalJadeRock),
                        SurfaceRules.ifTrue(aboveWater, spiritMossSoil),
                        sand
                )
        );

        // 近水浅滩铺潮沙承接芦苇，高出水位 4 格的岸坡保留草面供岸边垂柳存活
        SurfaceRules.RuleSource reedShoalsSurface = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.OUTER_REED_SHOALS),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(lowShoal, coastalSiltSand),
                        SurfaceRules.ifTrue(aboveWater, grass),
                        coastalSiltSand
                )
        );

        SurfaceRules.RuleSource reedShoalsUnder = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.OUTER_REED_SHOALS),
                SurfaceRules.ifTrue(lowShoal, coastalSiltSand)
        );

        SurfaceRules.RuleSource mistyGlenSurface = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.INNER_MISTY_GLEN),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(steep, mossyCliffStone),
                        SurfaceRules.ifTrue(aboveWater, grass),
                        coastalSiltSand
                )
        );

        SurfaceRules.RuleSource mistyGlenUnder = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.INNER_MISTY_GLEN),
                SurfaceRules.ifTrue(steep, mossyCliffStone)
        );

        SurfaceRules.RuleSource jadeGroveSurface = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(PenglaiBiomes.CORE_JADE_GROVE),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(steep, immortalJadeRock),
                        SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(88), 0), immortalJadeRock),
                        SurfaceRules.ifTrue(aboveWater, spiritMossSoil),
                        sand
                )
        );

        SurfaceRules.RuleSource islandTop = SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(78), 0),
                        SurfaceRules.ifTrue(steep, andesite)
                ),
                SurfaceRules.ifTrue(aboveWater, grass),
                sand
        );

        SurfaceRules.RuleSource ground = SurfaceRules.ifTrue(
                SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                                shallowsSurface, reedShoalsSurface, jadePeakSurface, mistyGlenSurface,
                                palaceSurface, poolSurface, jadeGroveSurface, islandTop)),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                                shallowsSurface, reedShoalsUnder, mistyGlenUnder, dirt))
                )
        );

        return SurfaceRules.sequence(bedrockFloor, ground);
    }
}
