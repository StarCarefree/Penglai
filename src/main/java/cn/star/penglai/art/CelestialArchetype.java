package cn.star.penglai.art;

public enum CelestialArchetype {
    NONE(0, 0xFF87CEEB, 0xFFBFD9EE, 0.0F, 1.0F),
    THUNDER_CATACLYSM(1, 0xFF1A0D2E, 0xFF12091F, 36.0F, 0.50F),
    STAR_RIVER_DESCENT(2, 0xFF0A122B, 0xFF080F24, 38.0F, 0.82F),
    ABYSSAL_DELUGE(3, 0xFF1B4A5E, 0xFF143A4A, 34.0F, 0.46F),
    PURE_LOTUS_EPOCH(4, 0xFF7FD9C8, 0xFF6AC4B2, 32.0F, 0.78F),
    CHRONO_STASIS_REALM(5, 0xFF334252, 0xFF2A3644, 34.0F, 0.68F),
    CAUSAL_SKY_REND(6, 0xFF1F1630, 0xFF161224, 36.0F, 0.62F),
    SOLAR_INFERNO_SKY(7, 0xFF8A2E14, 0xFF6E2414, 36.0F, 0.56F),
    XUSHEN_SOUL_ECLIPSE(8, 0xFF26123D, 0xFF1C0E2E, 36.0F, 0.58F);

    private static final CelestialArchetype[] BY_ID = buildLookup();

    private final int id;
    private final int primarySkyRgb;
    private final int fogRgb;
    private final float defaultRadius;
    private final float fogDistanceScale;

    CelestialArchetype(int id, int primarySkyRgb, int fogRgb, float defaultRadius, float fogDistanceScale) {
        this.id = id;
        this.primarySkyRgb = primarySkyRgb;
        this.fogRgb = fogRgb;
        this.defaultRadius = defaultRadius;
        this.fogDistanceScale = fogDistanceScale;
    }

    private static CelestialArchetype[] buildLookup() {
        CelestialArchetype[] values = values();
        CelestialArchetype[] table = new CelestialArchetype[values.length];
        for (CelestialArchetype arch : values) {
            table[arch.id] = arch;
        }
        return table;
    }

    public int id() {
        return id;
    }

    public static CelestialArchetype byId(int id) {
        if (id < 0 || id >= BY_ID.length) {
            return NONE;
        }
        CelestialArchetype found = BY_ID[id];
        return found != null ? found : NONE;
    }

    public int primarySkyRgb() {
        return primarySkyRgb;
    }

    public int fogRgb() {
        return fogRgb;
    }

    public float defaultRadius() {
        return defaultRadius;
    }

    public float fogDistanceScale() {
        return fogDistanceScale;
    }
}
