package cn.star.penglai.combat.refining;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RefiningState {
    public static final int TELEGRAPH_TICKS = 24;
    public static final int IMPRISON_PROTECT_TICKS = 30;
    public static final int REFINING_DURATION_TICKS = 160;
    public static final int PLAYER_IMMUNE_TICKS = 900;
    public static final int CASTER_COOLDOWN_TICKS = 1800;
    public static final int BACKLASH_STUN_TICKS = 50;
    public static final float TRIGGER_HP_RATIO = 0.15F;
    public static final float CANCEL_HP_RATIO = 0.25F;
    public static final float ESCAPE_HP_RATIO = 0.50F;
    public static final double MAX_RANGE = 14.0;
    public static final double CAGE_MOVE_RADIUS = 1.8;
    public static final double ORB_ORBIT_RADIUS = 2.45;
    public static final float PROTECT_MIN_HP = 2.0F;

    public enum Phase {
        TELEGRAPH,
        IMPRISON_PROTECT,
        REFINING
    }

    public enum Style {
        FURNACE(0),
        LOTUS_BUD(1),
        WILLOW_COCOON(2);

        private final int id;

        Style(int id) {
            this.id = id;
        }

        public int id() {
            return id;
        }

        public static Style byId(int id) {
            return switch (id) {
                case 1 -> LOTUS_BUD;
                case 2 -> WILLOW_COCOON;
                default -> FURNACE;
            };
        }
    }

    public enum Tier {
        MINOR(1.5F, 25.0F),
        MAJOR(1.8F, 45.0F),
        SUPREME(2.2F, 70.0F),
        SAINT(3.0F, 110.0F);

        private final float burnPerSecond;
        private final float coreOrbHp;

        Tier(float burnPerSecond, float coreOrbHp) {
            this.burnPerSecond = burnPerSecond;
            this.coreOrbHp = coreOrbHp;
        }

        public float burnPerSecond() {
            return burnPerSecond;
        }

        public float coreOrbHp() {
            return coreOrbHp;
        }
    }

    public final UUID playerId;
    public final UUID casterId;
    public final Tier tier;
    public final Style style;
    public final int casterEquivalentStage;
    public final int initialPlayerStage;
    public Vec3 anchorPos;
    public Phase phase;
    public int phaseTicks;
    public UUID cageEntityId;
    public final List<UUID> orbEntityIds = new ArrayList<>(3);

    public RefiningState(UUID playerId,
                         UUID casterId,
                         Tier tier,
                         Style style,
                         int casterEquivalentStage,
                         int initialPlayerStage,
                         Vec3 anchorPos) {
        this.playerId = playerId;
        this.casterId = casterId;
        this.tier = tier;
        this.style = style;
        this.casterEquivalentStage = casterEquivalentStage;
        this.initialPlayerStage = initialPlayerStage;
        this.anchorPos = anchorPos;
        this.phase = Phase.TELEGRAPH;
        this.phaseTicks = 0;
    }

    public int totalImprisonedTicks() {
        return phase == Phase.TELEGRAPH ? 0 : (phase == Phase.IMPRISON_PROTECT ? phaseTicks : IMPRISON_PROTECT_TICKS + phaseTicks);
    }
}
