package cn.star.penglai.client.renderer.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class TerrainOverlayDecalManager {
    public enum DecalKind {
        SCORCH_CRACK,
        FROST_SHEET,
        LOTUS_BLOOM,
        STAR_DUST,
        TIDAL_FOAM,
        VOID_SLASH
    }

    private static final int MAX_DECALS = 16;

    private static final class DecalSlot {
        boolean active;
        double x, y, z;
        float radius;
        DecalKind kind = DecalKind.SCORCH_CRACK;
        int rgb;
        int age;
        int maxAge;
    }

    private static final DecalSlot[] SLOTS = initSlots();
    private static int cursor = 0;

    private TerrainOverlayDecalManager() {
    }

    private static DecalSlot[] initSlots() {
        DecalSlot[] arr = new DecalSlot[MAX_DECALS];
        for (int i = 0; i < MAX_DECALS; i++) {
            arr[i] = new DecalSlot();
        }
        return arr;
    }

    public static void spawnDecal(double x, double y, double z,
                                  float radius, DecalKind kind, int rgb, int durationTicks) {
        if (radius <= 0.5F || durationTicks <= 0) {
            return;
        }
        DecalSlot slot = acquireSlot();
        slot.active = true;
        slot.x = x;
        slot.y = y;
        slot.z = z;
        slot.radius = Mth.clamp(radius, 1.5F, 36.0F);
        slot.kind = kind != null ? kind : DecalKind.SCORCH_CRACK;
        slot.rgb = rgb & 0x00FFFFFF;
        slot.age = 0;
        slot.maxAge = Mth.clamp(durationTicks, 40, 220);
    }

    private static DecalSlot acquireSlot() {
        for (int i = 0; i < MAX_DECALS; i++) {
            int idx = (cursor + i) % MAX_DECALS;
            if (!SLOTS[idx].active) {
                cursor = (idx + 1) % MAX_DECALS;
                return SLOTS[idx];
            }
        }
        int idx = cursor;
        cursor = (cursor + 1) % MAX_DECALS;
        return SLOTS[idx];
    }

    public static void onClientTick() {
        for (int i = 0; i < MAX_DECALS; i++) {
            DecalSlot s = SLOTS[i];
            if (!s.active) {
                continue;
            }
            s.age++;
            if (s.age >= s.maxAge) {
                s.active = false;
            }
        }
    }

    public static void onRenderAfterTranslucent(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS
                && event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        if (ShaderPassDetector.isShadowPass()) {
            return;
        }
        boolean any = false;
        for (int i = 0; i < MAX_DECALS; i++) {
            if (SLOTS[i].active) {
                any = true;
                break;
            }
        }
        if (!any) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        PoseStack ps = event.getPoseStack();
        if (level == null || ps == null) {
            return;
        }
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        for (int i = 0; i < MAX_DECALS; i++) {
            DecalSlot s = SLOTS[i];
            if (!s.active) {
                continue;
            }
            float t = Mth.clamp((s.age + pt) / s.maxAge, 0.0F, 1.0F);
            float alphaFactor;
            if (t < 0.08F) {
                alphaFactor = t / 0.08F;
            } else if (t > 0.65F) {
                float out = (t - 0.65F) / 0.35F;
                alphaFactor = 1.0F - out * out;
            } else {
                alphaFactor = 1.0F;
            }
            int alpha = Mth.clamp((int) (alphaFactor * baseAlphaFor(s.kind)), 0, 255);
            if (alpha <= 2) {
                continue;
            }
            ResourceLocation tex = textureFor(s.kind);
            boolean additive = isAdditive(s.kind);
            RenderType rt = additive
                    ? PenglaiVfxRenderTypes.additiveGlow(tex)
                    : PenglaiVfxRenderTypes.softVeil(tex);
            VertexConsumer vc = buffers.getBuffer(rt);
            int argb = (alpha << 24) | (s.rgb & 0x00FFFFFF);
            float scroll = s.kind == DecalKind.TIDAL_FOAM ? (s.age + pt) * 0.025F : 0.0F;
            TerrainConformMesh.UvMode uvMode = switch (s.kind) {
                case LOTUS_BLOOM, VOID_SLASH -> TerrainConformMesh.UvMode.RADIAL_DISC;
                default -> TerrainConformMesh.UvMode.TILED_SURFACE;
            };

            ps.pushPose();
            ps.translate(s.x - cam.x, s.y - cam.y, s.z - cam.z);
            TerrainConformMesh.renderConformingOverlay(
                    level, ps, vc, s.x, s.y, s.z, s.radius,
                    argb, uvScaleFor(s.kind), scroll, uvMode, 0.0F);
            ps.popPose();
        }
        buffers.endBatch();
    }

    private static ResourceLocation textureFor(DecalKind kind) {
        return switch (kind) {
            case SCORCH_CRACK -> PenglaiVfxTextures.inkCloudTile();
            case FROST_SHEET -> PenglaiVfxTextures.frostCrystal();
            case LOTUS_BLOOM -> PenglaiVfxTextures.arrayOuterRing();
            case STAR_DUST -> PenglaiVfxTextures.starfieldNebula();
            case TIDAL_FOAM -> PenglaiVfxTextures.waterCausticTile();
            case VOID_SLASH -> PenglaiVfxTextures.slashArc();
        };
    }

    private static boolean isAdditive(DecalKind kind) {
        return kind == DecalKind.STAR_DUST || kind == DecalKind.VOID_SLASH || kind == DecalKind.LOTUS_BLOOM;
    }

    private static int baseAlphaFor(DecalKind kind) {
        return switch (kind) {
            case SCORCH_CRACK -> 175;
            case FROST_SHEET -> 160;
            case LOTUS_BLOOM -> 165;
            case STAR_DUST -> 180;
            case TIDAL_FOAM -> 150;
            case VOID_SLASH -> 195;
        };
    }

    private static float uvScaleFor(DecalKind kind) {
        return switch (kind) {
            case LOTUS_BLOOM -> 1.0F;
            case SCORCH_CRACK, FROST_SHEET -> 0.85F;
            case TIDAL_FOAM -> 1.1F;
            case STAR_DUST, VOID_SLASH -> 0.9F;
        };
    }

    public static void clearAll() {
        for (int i = 0; i < MAX_DECALS; i++) {
            SLOTS[i].active = false;
        }
        cursor = 0;
    }
}
