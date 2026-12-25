package cn.star.penglai.entity.immortal;

import cn.star.penglai.combat.refining.RefiningState;

public enum ImmortalHerbTier {
    MINOR(0, "minor", 80.0, 8.0, 2.0, 11.0, 0.30, 0.40, 45, 0.85F, 5, RefiningState.Tier.MINOR),
    MAJOR(1, "major", 140.0, 11.0, 4.0, 14.0, 0.32, 0.55, 80, 1.15F, 10, RefiningState.Tier.MAJOR),
    SUPREME(2, "supreme", 220.0, 14.0, 6.0, 17.0, 0.33, 0.65, 140, 1.45F, 14, RefiningState.Tier.SUPREME);

    private static final ImmortalHerbTier[] BY_ID = values();

    public final int id;
    public final String key;
    public final double maxHp;
    public final double armor;
    public final double toughness;
    public final double attack;
    public final double moveSpeed;
    public final double knockbackRes;
    public final int xp;
    public final float renderScale;
    public final int equivalentStageIndex;
    public final RefiningState.Tier refiningTier;

    ImmortalHerbTier(int id,
                     String key,
                     double maxHp,
                     double armor,
                     double toughness,
                     double attack,
                     double moveSpeed,
                     double knockbackRes,
                     int xp,
                     float renderScale,
                     int equivalentStageIndex,
                     RefiningState.Tier refiningTier) {
        this.id = id;
        this.key = key;
        this.maxHp = maxHp;
        this.armor = armor;
        this.toughness = toughness;
        this.attack = attack;
        this.moveSpeed = moveSpeed;
        this.knockbackRes = knockbackRes;
        this.xp = xp;
        this.renderScale = renderScale;
        this.equivalentStageIndex = equivalentStageIndex;
        this.refiningTier = refiningTier;
    }

    public static ImmortalHerbTier byId(int id) {
        if (id < 0) {
            return MINOR;
        }
        if (id >= BY_ID.length) {
            return SUPREME;
        }
        return BY_ID[id];
    }
}
