package cn.star.penglai.cultivation;

public enum BreakthroughStatus {
    CAN_BREAKTHROUGH,
    NEED_EXP,
    NEED_PENGLAI,
    NEED_HIGHER_SPIRIT,
    NEED_TRIBULATION,
    MAX_REALM;

    public static BreakthroughStatus evaluate(CultivationData data, boolean inPenglai, double spiritDensity) {
        return evaluate(data, inPenglai, spiritDensity, data != null && data.inUnsealedPool(), data == null ? 0L : data.gameTimeSnapshot());
    }

    public static BreakthroughStatus evaluate(CultivationData data,
                                              boolean inPenglai,
                                              double spiritDensity,
                                              boolean inUnsealedPool,
                                              long gameTime) {
        if (data == null) {
            return NEED_EXP;
        }
        CultivationStage stage = data.stage();
        if (stage.isMaxStage()) {
            return MAX_REALM;
        }
        if (data.exp() < stage.requiredExp()) {
            return NEED_EXP;
        }
        if (stage.requiresTribulationToAdvance()) {
            if (!inPenglai) {
                return NEED_PENGLAI;
            }
            if (spiritDensity + 1e-6 < stage.minSpiritDensityToAdvance()) {
                return NEED_HIGHER_SPIRIT;
            }
            return NEED_TRIBULATION;
        }
        if (stage.requiresPenglaiToAdvance()) {
            if (inUnsealedPool) {
                return CAN_BREAKTHROUGH;
            }
            if (!inPenglai) {
                return NEED_PENGLAI;
            }
            if (poeBuffBypassesDensity(stage, data, gameTime)) {
                return CAN_BREAKTHROUGH;
            }
            if (spiritDensity + 1e-6 < stage.minSpiritDensityToAdvance()) {
                return NEED_HIGHER_SPIRIT;
            }
        }
        return CAN_BREAKTHROUGH;
    }

    public static boolean poeBuffBypassesDensity(CultivationStage stage, CultivationData data, long gameTime) {
        int tier = data.activePoeBuffTier(gameTime);
        if (tier <= 0) {
            return false;
        }
        int idx = stage.index();
        if (tier >= 1 && idx < CultivationStage.HUALONG_1.index()) {
            return true;
        }
        if (tier >= 2 && idx == CultivationStage.HUALONG_9.index()) {
            return true;
        }
        return tier >= 3 && idx == CultivationStage.XIANTAI_1.index();
    }
}
