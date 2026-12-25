package cn.star.penglai.art;

public enum ArtTier {
    DAOGONG_MINOR("daogong_minor", 5, 0xFF7FD4C6),
    SIJI_WEAPON("siji_weapon", 10, 0xFFE8E2CE),
    HUALONG_HIGH("hualong_high", 14, 0xFFE8BE6A),
    XIANTAI_IMMORTAL("xiantai_immortal", 23, 0xFFBCA8FF),
    SPECIAL_SECRET("special_secret", 24, 0xFFD98CEB);

    private final String key;
    private final int minStageIndex;
    private final int accentColor;

    ArtTier(String key, int minStageIndex, int accentColor) {
        this.key = key;
        this.minStageIndex = minStageIndex;
        this.accentColor = accentColor;
    }

    public String key() {
        return key;
    }

    public int minStageIndex() {
        return minStageIndex;
    }

    public int accentColor() {
        return accentColor;
    }

    public String translationKey() {
        return "art_tier.penglai." + key;
    }
}
