package cn.star.penglai.cultivation;

public enum CultivationMajorRealm {
    MORTAL("mortal", 0xFFB7ADA1, 0, 1),
    LUNHAI("lunhai", 0xFF62CED9, 1, 4),
    DAOGONG("daogong", 0xFF98D395, 5, 5),
    SIJI("siji", 0xFFABBAF2, 10, 4),
    HUALONG("hualong", 0xFFF2A56E, 14, 9),
    XIANTAI("xiantai", 0xFFD6B8F5, 23, 3);

    private final String key;
    private final int accentColor;
    private final int firstStageIndex;
    private final int stageCount;

    CultivationMajorRealm(String key, int accentColor, int firstStageIndex, int stageCount) {
        this.key = key;
        this.accentColor = accentColor;
        this.firstStageIndex = firstStageIndex;
        this.stageCount = stageCount;
    }

    public String key() {
        return key;
    }

    public int accentColor() {
        return accentColor;
    }

    public int firstStageIndex() {
        return firstStageIndex;
    }

    public int stageCount() {
        return stageCount;
    }

    public String translationKey() {
        return "realm.penglai.major." + key;
    }

    public String descTranslationKey() {
        return "realm.penglai.major." + key + ".desc";
    }
}
