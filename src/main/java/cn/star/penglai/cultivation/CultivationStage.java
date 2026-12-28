package cn.star.penglai.cultivation;

public enum CultivationStage {
    MORTAL(0, CultivationMajorRealm.MORTAL, "mortal", 100, 0.0, 0.0, 0.0, 0.0, false, 0.00, false, 0),

    LUNHAI_KUHAI(1, CultivationMajorRealm.LUNHAI, "lunhai_kuhai", 180, 0.4, 0.5, 0.0, 0.0, false, 0.00, false, 0),
    LUNHAI_MINGQUAN(2, CultivationMajorRealm.LUNHAI, "lunhai_mingquan", 300, 0.8, 1.0, 0.0, 0.0, false, 0.00, false, 0),
    LUNHAI_SHENQIAO(3, CultivationMajorRealm.LUNHAI, "lunhai_shenqiao", 460, 1.1, 1.5, 0.0, 0.0, false, 0.00, false, 0),
    LUNHAI_BIAN(4, CultivationMajorRealm.LUNHAI, "lunhai_bian", 700, 1.5, 2.0, 0.0, 0.0, true, 0.18, false, 0),

    DAOGONG_HEART(5, CultivationMajorRealm.DAOGONG, "daogong_heart", 1000, 1.8, 2.4, 0.2, 1.0, false, 0.00, false, 40),
    DAOGONG_LIVER(6, CultivationMajorRealm.DAOGONG, "daogong_liver", 1350, 2.1, 2.8, 0.4, 2.0, false, 0.00, false, 43),
    DAOGONG_SPLEEN(7, CultivationMajorRealm.DAOGONG, "daogong_spleen", 1750, 2.4, 3.2, 0.6, 2.0, false, 0.00, false, 46),
    DAOGONG_LUNG(8, CultivationMajorRealm.DAOGONG, "daogong_lung", 2250, 2.7, 3.6, 0.8, 3.0, false, 0.00, false, 49),
    DAOGONG_KIDNEY(9, CultivationMajorRealm.DAOGONG, "daogong_kidney", 2900, 3.0, 4.0, 1.0, 4.0, true, 0.42, false, 52),

    SIJI_1(10, CultivationMajorRealm.SIJI, "siji_1", 3800, 3.4, 4.5, 1.2, 5.0, false, 0.00, false, 57),
    SIJI_2(11, CultivationMajorRealm.SIJI, "siji_2", 4800, 3.8, 5.0, 1.5, 6.0, false, 0.00, false, 62),
    SIJI_3(12, CultivationMajorRealm.SIJI, "siji_3", 6000, 4.1, 5.5, 1.8, 7.0, false, 0.00, false, 67),
    SIJI_4(13, CultivationMajorRealm.SIJI, "siji_4", 7500, 4.5, 6.0, 2.0, 8.0, true, 0.62, false, 72),

    HUALONG_1(14, CultivationMajorRealm.HUALONG, "hualong_1", 9200, 4.7, 6.2, 2.2, 9.0, false, 0.00, false, 80),
    HUALONG_2(15, CultivationMajorRealm.HUALONG, "hualong_2", 11000, 4.9, 6.4, 2.4, 10.0, false, 0.00, false, 81),
    HUALONG_3(16, CultivationMajorRealm.HUALONG, "hualong_3", 13000, 5.1, 6.7, 2.6, 11.0, false, 0.00, false, 82),
    HUALONG_4(17, CultivationMajorRealm.HUALONG, "hualong_4", 15200, 5.3, 7.0, 2.8, 12.0, false, 0.00, false, 83),
    HUALONG_5(18, CultivationMajorRealm.HUALONG, "hualong_5", 17600, 5.6, 7.2, 3.0, 13.0, false, 0.00, false, 84),
    HUALONG_6(19, CultivationMajorRealm.HUALONG, "hualong_6", 20200, 5.8, 7.4, 3.2, 14.0, false, 0.00, false, 85),
    HUALONG_7(20, CultivationMajorRealm.HUALONG, "hualong_7", 23000, 6.0, 7.6, 3.5, 15.0, false, 0.00, false, 86),
    HUALONG_8(21, CultivationMajorRealm.HUALONG, "hualong_8", 26000, 6.2, 7.8, 3.8, 15.0, false, 0.00, false, 87),
    HUALONG_9(22, CultivationMajorRealm.HUALONG, "hualong_9", 30000, 6.5, 8.0, 4.0, 16.0, true, 0.82, false, 88),

    XIANTAI_1(23, CultivationMajorRealm.XIANTAI, "xiantai_1", 45000, 8.0, 10.0, 6.0, 20.0, true, 0.92, false, 92),
    XIANTAI_2(24, CultivationMajorRealm.XIANTAI, "xiantai_2", 72000, 9.5, 11.0, 7.0, 24.0, true, 0.95, true, 96),
    XIANTAI_3(25, CultivationMajorRealm.XIANTAI, "xiantai_3", 0, 11.0, 12.0, 8.0, 28.0, false, 0.00, false, 99);

    public static final int MAX_INDEX = 25;
    private static final CultivationStage[] BY_INDEX = values();

    private final int index;
    private final CultivationMajorRealm majorRealm;
    private final String key;
    private final int requiredExp;
    private final double attackBonus;
    private final double armorBonus;
    private final double armorToughnessBonus;
    private final double maxHealthBonus;
    private final boolean requiresPenglaiToAdvance;
    private final double minSpiritDensityToAdvance;
    private final boolean requiresTribulationToAdvance;
    private final int alchemySuccessPercent;

    CultivationStage(int index,
                     CultivationMajorRealm majorRealm,
                     String key,
                     int requiredExp,
                     double attackBonus,
                     double armorBonus,
                     double armorToughnessBonus,
                     double maxHealthBonus,
                     boolean requiresPenglaiToAdvance,
                     double minSpiritDensityToAdvance,
                     boolean requiresTribulationToAdvance,
                     int alchemySuccessPercent) {
        this.index = index;
        this.majorRealm = majorRealm;
        this.key = key;
        this.requiredExp = requiredExp;
        this.attackBonus = attackBonus;
        this.armorBonus = armorBonus;
        this.armorToughnessBonus = armorToughnessBonus;
        this.maxHealthBonus = maxHealthBonus;
        this.requiresPenglaiToAdvance = requiresPenglaiToAdvance;
        this.minSpiritDensityToAdvance = minSpiritDensityToAdvance;
        this.requiresTribulationToAdvance = requiresTribulationToAdvance;
        this.alchemySuccessPercent = alchemySuccessPercent;
    }

    public static CultivationStage byIndex(int index) {
        if (index < 0) {
            return BY_INDEX[0];
        }
        if (index >= BY_INDEX.length) {
            return BY_INDEX[BY_INDEX.length - 1];
        }
        return BY_INDEX[index];
    }

    public int index() {
        return index;
    }

    public CultivationMajorRealm majorRealm() {
        return majorRealm;
    }

    public String key() {
        return key;
    }

    public String translationKey() {
        return "realm.penglai.stage." + key;
    }

    public String shortTranslationKey() {
        return "realm.penglai.stage." + key + ".short";
    }

    public int requiredExp() {
        return requiredExp;
    }

    public double attackBonus() {
        return attackBonus;
    }

    public double armorBonus() {
        return armorBonus;
    }

    public double armorToughnessBonus() {
        return armorToughnessBonus;
    }

    public double maxHealthBonus() {
        return maxHealthBonus;
    }

    public boolean requiresPenglaiToAdvance() {
        return requiresPenglaiToAdvance;
    }

    public double minSpiritDensityToAdvance() {
        return minSpiritDensityToAdvance;
    }

    public boolean requiresTribulationToAdvance() {
        return requiresTribulationToAdvance;
    }

    public int alchemySuccessPercent() {
        return alchemySuccessPercent;
    }

    public boolean isMaxStage() {
        return index >= MAX_INDEX;
    }

    public boolean canFlyOutsidePenglai() {
        return index >= 5;
    }

    public int unlockedArtSlots() {
        return index >= 5 ? CultivationData.ART_SLOTS : 0;
    }

    public boolean canImprintWeaponArt() {
        return index >= 10;
    }

    public boolean canLearnHighArts() {
        return index >= 14;
    }

    public boolean canAwakenImmortalArt() {
        return index >= 23;
    }

    public int passiveExpPerSecond(double spiritDensity) {
        if (isMaxStage() || spiritDensity <= 0.0) {
            return 0;
        }
        double clamped = Math.min(1.0, Math.max(0.0, spiritDensity));
        double stageFactor = 1.0 + this.index * 0.45;
        return Math.max(1, (int) Math.round(stageFactor * (1.2 + 4.8 * clamped)));
    }
}
