package cn.star.penglai.config;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class PenglaiConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue ENABLE_DEBUG_COMMANDS = BUILDER
            .comment("Enable /penglai debug commands for dimension teleportation and inspection.")
            .define("enableDebugCommands", true);

    private static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_FOG = BUILDER
            .comment("Enable calm cyan-tinted day/night fog curve in Penglai dimension.")
            .define("enableCustomFog", true);

    private static final ModConfigSpec.DoubleValue COMBAT_DAMAGE_SCALE = BUILDER
            .comment("Global outgoing damage multiplier for Penglai mobs and bosses.")
            .defineInRange("combatDamageScale", 1.0, 0.25, 4.0);

    private static final ModConfigSpec.DoubleValue COMBAT_HEALTH_SCALE = BUILDER
            .comment("Global max health multiplier for Penglai mobs and bosses.")
            .defineInRange("combatHealthScale", 1.0, 0.25, 5.0);

    private static final ModConfigSpec.DoubleValue BOSS_HEALTH_SCALE = BUILDER
            .comment("Additional max health multiplier applied to Penglai bosses.")
            .defineInRange("bossHealthScale", 1.0, 0.25, 5.0);

    private static final ModConfigSpec.DoubleValue TRIBULATION_DAMAGE_SCALE = BUILDER
            .comment("Multiplier applied to Xiantai-3 Zixiao lightning tribulation damage.")
            .defineInRange("tribulationDamageScale", 1.0, 0.25, 4.0);

    private static final ModConfigSpec.DoubleValue CULTIVATION_EXP_GAIN_MULTIPLIER = BUILDER
            .comment("Global multiplier for passive, stone, and herb cultivation exp.")
            .defineInRange("cultivationExpGainMultiplier", 1.0, 0.1, 10.0);

    private static final ModConfigSpec.DoubleValue HERB_FARM_GROWTH_SPEED_MULTIPLIER = BUILDER
            .comment("Growth speed multiplier for player herb farms.")
            .defineInRange("herbFarmGrowthSpeedMultiplier", 1.0, 0.01, 100.0);

    private static final ModConfigSpec.BooleanValue ENABLE_LORE_THOUSAND_DAY_GROWTH = BUILDER
            .comment("Use strict 1000/10000 MC-day lore growth cycle instead of playable real-time cycle.")
            .define("enableLoreThousandDayGrowth", false);

    private static final ModConfigSpec.DoubleValue PENGLAI_DIMENSION_FARM_BONUS = BUILDER
            .comment("Growth speed ratio in Penglai relative to non-Penglai dimensions.")
            .defineInRange("penglaiDimensionFarmBonus", 5.0, 1.0, 20.0);

    private static final ModConfigSpec.DoubleValue LIVE_REFINE_TRIGGER_HP_RATIO = BUILDER
            .comment("Player HP ratio threshold below which Immortal/Saint herbs trigger Live Refining.")
            .defineInRange("liveRefineTriggerHpRatio", 0.15, 0.05, 0.40);

    private static final ModConfigSpec.DoubleValue LIVE_REFINE_ESCAPE_HP_RATIO = BUILDER
            .comment("Player HP ratio required to break free from Live Refining prison.")
            .defineInRange("liveRefineEscapeHpRatio", 0.50, 0.25, 0.90);

    private static final ModConfigSpec.BooleanValue ENABLE_TARGET_RETICLE_HUD = BUILDER
            .comment("Enable minimal jade target-lock reticle HUD around the crosshair.")
            .define("enableTargetReticleHud", true);

    private static final ModConfigSpec.BooleanValue SHOW_TARGET_RETICLE_DETAILS = BUILDER
            .comment("Show compact target health bar and name beneath the lock reticle.")
            .define("showTargetReticleDetails", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean enableDebugCommands = true;
    public static boolean enableCustomFog = true;
    public static double combatDamageScale = 1.0;
    public static double combatHealthScale = 1.0;
    public static double bossHealthScale = 1.0;
    public static double tribulationDamageScale = 1.0;
    public static double cultivationExpGainMultiplier = 1.0;
    public static double herbFarmGrowthSpeedMultiplier = 1.0;
    public static boolean enableLoreThousandDayGrowth = false;
    public static double penglaiDimensionFarmBonus = 5.0;
    public static double liveRefineTriggerHpRatio = 0.15;
    public static double liveRefineEscapeHpRatio = 0.50;
    public static boolean enableTargetReticleHud = true;
    public static boolean showTargetReticleDetails = true;

    private PenglaiConfig() {
    }

    public static void onLoad(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            enableDebugCommands = ENABLE_DEBUG_COMMANDS.get();
            enableCustomFog = ENABLE_CUSTOM_FOG.get();
            combatDamageScale = COMBAT_DAMAGE_SCALE.get();
            combatHealthScale = COMBAT_HEALTH_SCALE.get();
            bossHealthScale = BOSS_HEALTH_SCALE.get();
            tribulationDamageScale = TRIBULATION_DAMAGE_SCALE.get();
            cultivationExpGainMultiplier = CULTIVATION_EXP_GAIN_MULTIPLIER.get();
            herbFarmGrowthSpeedMultiplier = HERB_FARM_GROWTH_SPEED_MULTIPLIER.get();
            enableLoreThousandDayGrowth = ENABLE_LORE_THOUSAND_DAY_GROWTH.get();
            penglaiDimensionFarmBonus = PENGLAI_DIMENSION_FARM_BONUS.get();
            liveRefineTriggerHpRatio = LIVE_REFINE_TRIGGER_HP_RATIO.get();
            liveRefineEscapeHpRatio = LIVE_REFINE_ESCAPE_HP_RATIO.get();
            enableTargetReticleHud = ENABLE_TARGET_RETICLE_HUD.get();
            showTargetReticleDetails = SHOW_TARGET_RETICLE_DETAILS.get();
        }
    }
}
