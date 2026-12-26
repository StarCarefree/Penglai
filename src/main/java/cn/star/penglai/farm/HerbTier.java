package cn.star.penglai.farm;

public enum HerbTier {
    COMMON(6_000L, 240_000L, 25, 24),
    SPIRIT_INCOMPLETE(36_000L, 24_000_000L, 55, 28),
    SPIRIT_COMPLETE(24_000L, 24_000_000L, 110, 32),
    SPIRIT_RARE_COMPLETE(36_000L, 24_000_000L, 180, 36),
    IMMORTAL_MINOR_INCOMPLETE(72_000L, 240_000_000L, 280, 40),
    IMMORTAL_MAJOR_INCOMPLETE(90_000L, 240_000_000L, 520, 40),
    IMMORTAL_SUPREME_INCOMPLETE(108_000L, 240_000_000L, 900, 40),
    IMMORTAL_MINOR_COMPLETE(72_000L, 240_000_000L, 600, 48),
    IMMORTAL_MAJOR_COMPLETE(90_000L, 240_000_000L, 1150, 48),
    IMMORTAL_SUPREME_COMPLETE(108_000L, 240_000_000L, 2000, 48),
    SAINT_1_INCOMPLETE(144_000L, 240_000_000L, 3200, 60),
    SAINT_2_INCOMPLETE(144_000L, 240_000_000L, 5500, 60),
    SAINT_1_COMPLETE(144_000L, 240_000_000L, 7500, 72),
    SAINT_2_COMPLETE(144_000L, 240_000_000L, 12000, 72);

    private final long playableBaseTicks;
    private final long loreBaseTicks;
    private final int expGain;
    private final int useTicks;

    HerbTier(long playableBaseTicks, long loreBaseTicks, int expGain, int useTicks) {
        this.playableBaseTicks = playableBaseTicks;
        this.loreBaseTicks = loreBaseTicks;
        this.expGain = expGain;
        this.useTicks = useTicks;
    }

    public long requiredTicks() {
        return FarmGrowthConfig.isLoreThousandDayGrowth() ? loreBaseTicks : playableBaseTicks;
    }

    public int expGain() {
        return expGain;
    }

    public int useTicks() {
        return useTicks;
    }

    public boolean isIncomplete() {
        return this == SPIRIT_INCOMPLETE
                || this == IMMORTAL_MINOR_INCOMPLETE
                || this == IMMORTAL_MAJOR_INCOMPLETE
                || this == IMMORTAL_SUPREME_INCOMPLETE
                || this == SAINT_1_INCOMPLETE
                || this == SAINT_2_INCOMPLETE;
    }

    public boolean isImmortal() {
        return this == IMMORTAL_MINOR_INCOMPLETE
                || this == IMMORTAL_MAJOR_INCOMPLETE
                || this == IMMORTAL_SUPREME_INCOMPLETE
                || this == IMMORTAL_MINOR_COMPLETE
                || this == IMMORTAL_MAJOR_COMPLETE
                || this == IMMORTAL_SUPREME_COMPLETE;
    }

    public boolean isSaint() {
        return this == SAINT_1_INCOMPLETE
                || this == SAINT_2_INCOMPLETE
                || this == SAINT_1_COMPLETE
                || this == SAINT_2_COMPLETE;
    }

    public boolean isSpirit() {
        return this == SPIRIT_INCOMPLETE || this == SPIRIT_COMPLETE || this == SPIRIT_RARE_COMPLETE;
    }

    public boolean isRareSpirit() {
        return this == SPIRIT_RARE_COMPLETE;
    }
}
