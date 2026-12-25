package cn.star.penglai.worldgen.structure.palace;

import java.util.List;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class PalaceLayout {
    public static final int HALF_X = 60;
    public static final int HALF_Z = 76;
    public static final int HEIGHT = 54;
    public static final int DEPTH = 16;

    public record Zone(String id, int x0, int z0, int x1, int z1, int y0, int y1) {
        public BoundingBox worldBox(int cx, int baseY, int cz) {
            return new BoundingBox(cx + x0, baseY + y0, cz + z0, cx + x1, baseY + y1, cz + z1);
        }

        public BoundingBox worldBoxWithFoundation(int cx, int baseY, int cz) {
            return new BoundingBox(cx + x0, baseY - DEPTH, cz + z0, cx + x1, baseY + y1, cz + z1);
        }

        public boolean containsLocal(int lx, int ly, int lz) {
            return lx >= x0 && lx <= x1 && ly >= y0 && ly <= y1 && lz >= z0 && lz <= z1;
        }
    }

    public static final Zone T_NW = new Zone("T-NW", -60, -76, -48, -64, 0, 35);
    public static final Zone N_GALLERY = new Zone("N", -47, -76, 47, -64, 0, 13);
    public static final Zone T_NE = new Zone("T-NE", 48, -76, 60, -64, 0, 35);
    public static final Zone L_W = new Zone("L-W", -60, -63, -48, 63, 0, 13);
    public static final Zone L_E = new Zone("L-E", 48, -63, 60, 63, 0, 13);
    public static final Zone B_BACK_GARDEN = new Zone("B", -47, -63, 47, -55, 0, 9);
    public static final Zone E_W = new Zone("E-W", -47, -54, -31, -34, 0, 22);
    public static final Zone E_E = new Zone("E-E", 31, -54, 47, -34, 0, 22);
    public static final Zone M_MAIN_HALL = new Zone("M", -30, -54, 30, -20, 0, HEIGHT);
    public static final Zone K_N_W = new Zone("K-N-W", -47, -33, -31, -25, 0, 13);
    public static final Zone K_N_E = new Zone("K-N-E", 31, -33, 47, -25, 0, 13);
    public static final Zone R_STONE_W = new Zone("R-W", -47, -24, -31, -20, 0, 3);
    public static final Zone R_STONE_E = new Zone("R-E", 31, -24, 47, -20, 0, 3);
    public static final Zone H_W = new Zone("H-W", -47, -19, -23, 21, 0, 33);
    public static final Zone H_E = new Zone("H-E", 23, -19, 47, 21, 0, 33);
    public static final Zone C_N = new Zone("C-N", -22, -19, 22, -8, 0, 3);
    public static final Zone C_W = new Zone("C-W", -22, -7, -9, 9, 0, 0);
    public static final Zone A_DING = new Zone("A", -8, -7, 8, 9, 0, 12);
    public static final Zone C_E = new Zone("C-E", 9, -7, 22, 9, 0, 0);
    public static final Zone C_S = new Zone("C-S", -22, 10, 22, 21, 0, 0);
    public static final Zone K_S_W = new Zone("K-S-W", -47, 22, -23, 30, 0, 13);
    public static final Zone K_S_E = new Zone("K-S-E", 23, 22, 47, 30, 0, 13);
    public static final Zone P_FRONT = new Zone("P", -22, 22, 22, 63, 0, 2);
    public static final Zone F_PINE_W = new Zone("F-W", -47, 31, -23, 63, 0, 10);
    public static final Zone F_PINE_E = new Zone("F-E", 23, 31, 47, 63, 0, 10);
    public static final Zone T_SW = new Zone("T-SW", -60, 64, -48, 76, 0, 35);
    public static final Zone S_GALLERY_W = new Zone("S-W", -47, 64, -17, 76, 0, 13);
    public static final Zone S_GALLERY_E = new Zone("S-E", 17, 64, 47, 76, 0, 13);
    public static final Zone G_GATE = new Zone("G", -16, 64, 16, 76, 0, 24);
    public static final Zone T_SE = new Zone("T-SE", 48, 64, 60, 76, 0, 35);

    private static final List<Zone> ZONES = List.of(
            T_NW, N_GALLERY, T_NE, L_W, L_E, B_BACK_GARDEN, E_W, E_E, M_MAIN_HALL,
            K_N_W, K_N_E, R_STONE_W, R_STONE_E, H_W, H_E, C_N, C_W, A_DING, C_E, C_S,
            K_S_W, K_S_E, P_FRONT, F_PINE_W, F_PINE_E, T_SW, S_GALLERY_W, S_GALLERY_E, G_GATE, T_SE);

    static {
        int area = 0;
        for (int i = 0; i < ZONES.size(); i++) {
            Zone a = ZONES.get(i);
            if (a.x0() < -HALF_X || a.x1() > HALF_X || a.x0() > a.x1()
                    || a.z0() < -HALF_Z || a.z1() > HALF_Z || a.z0() > a.z1()
                    || a.y0() != 0 || a.y1() < 0 || a.y1() > HEIGHT) {
                throw new IllegalStateException("Invalid palace zone: " + a.id());
            }
            for (int j = 0; j < i; j++) {
                Zone b = ZONES.get(j);
                if (a.x0() <= b.x1() && b.x0() <= a.x1() && a.z0() <= b.z1() && b.z0() <= a.z1()) {
                    throw new IllegalStateException("Overlapping palace zones: " + a.id() + ", " + b.id());
                }
            }
            area += (a.x1() - a.x0() + 1) * (a.z1() - a.z0() + 1);
        }
        if (ZONES.size() != 30 || area != (2 * HALF_X + 1) * (2 * HALF_Z + 1)) {
            throw new IllegalStateException("Incomplete palace layout: " + area);
        }
    }

    private PalaceLayout() {
    }

    public static List<Zone> allZones() {
        return ZONES;
    }
}
