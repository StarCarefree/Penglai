package cn.star.penglai.client.particle;

import cn.star.penglai.particle.PenglaiVfxParticleOptions;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PenglaiVfxParticle extends TextureSheetParticle {
    private static final float ADDITIVE_SAFE_ALPHA = 0.95F;
    private static final double CULL_DIST_SQR = 128.0 * 128.0;
    private static final float INV_SAFE_ALPHA = 1.0F / ADDITIVE_SAFE_ALPHA;

    private static final ThreadLocal<Quaternionf> SCRATCH_QUAT = ThreadLocal.withInitial(Quaternionf::new);
    private static final ThreadLocal<Vector3f> SCRATCH_VEC = ThreadLocal.withInitial(Vector3f::new);

    public enum Kind {
        SPIRIT_MOTE(true, false),
        SWORD_SPARK(true, false),
        INK_MIST(false, false),
        LOTUS_PETAL(false, false),
        FROST_SHARD(true, false),
        LIGHTNING_SPARK(true, true),
        STAR_GLINT(true, false),
        FLAME_WISP(true, true),
        WATER_SPRAY(false, false),
        RUNE_WISP(true, false);

        public final boolean additive;
        public final boolean animatedByAge;

        Kind(boolean additive, boolean animatedByAge) {
            this.additive = additive;
            this.animatedByAge = animatedByAge;
        }
    }

    private final SpriteSet sprites;
    private final Kind kind;
    private final int motionMode;
    private final float baseR;
    private final float baseG;
    private final float baseB;
    private final float baseAlpha;
    private final float baseSize;
    private final float phase;
    private final float spinSpeed;
    private final double originX;
    private final double originY;
    private final double originZ;
    private boolean stasisReleased;

    protected PenglaiVfxParticle(ClientLevel level,
                                 double x, double y, double z,
                                 double xd, double yd, double zd,
                                 SpriteSet sprites,
                                 Kind kind,
                                 PenglaiVfxParticleOptions options) {
        super(level, x, y, z, xd, yd, zd);
        this.sprites = sprites;
        this.kind = kind;
        this.motionMode = options.getMotionMode();
        float r = options.getRed();
        float g = options.getGreen();
        float b = options.getBlue();
        if (kind == Kind.INK_MIST) {
            // 水墨云气/扬尘明度下限 >= 0.38，杜绝暗色发黑成脏泥烟
            float lum = 0.2126F * r + 0.7152F * g + 0.0722F * b;
            if (lum < 0.38F) {
                float blend = (0.38F - lum) / Math.max(0.01F, 0.50F - lum);
                r = Mth.clamp(Mth.lerp(Mth.clamp(blend, 0.0F, 1.0F), r, 0.48F), 0.0F, 1.0F);
                g = Mth.clamp(Mth.lerp(Mth.clamp(blend, 0.0F, 1.0F), g, 0.50F), 0.0F, 1.0F);
                b = Mth.clamp(Mth.lerp(Mth.clamp(blend, 0.0F, 1.0F), b, 0.54F), 0.0F, 1.0F);
            }
        }
        this.baseR = r;
        this.baseG = g;
        this.baseB = b;
        this.baseAlpha = kind == Kind.INK_MIST
                ? Mth.clamp(options.getAlpha(), 0.0F, 0.26F)
                : options.getAlpha();
        this.baseSize = options.getScale();
        this.quadSize = this.baseSize;
        this.lifetime = options.getLifetime();
        this.phase = this.random.nextFloat() * Mth.TWO_PI;
        this.originX = x;
        this.originY = y;
        this.originZ = z;

        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.friction = 0.96F;
        this.spinSpeed = (this.random.nextFloat() - 0.5F) * 0.08F;

        configureInitialState();

        if (this.kind.animatedByAge) {
            this.setSpriteFromAge(this.sprites);
        } else {
            this.pickSprite(this.sprites);
        }

        if (this.kind.additive) {
            this.alpha = ADDITIVE_SAFE_ALPHA;
        }
        applyVisualCurve(0.0F);
    }

    private void configureInitialState() {
        switch (this.kind) {
            case SPIRIT_MOTE -> {
                this.friction = 0.95F;
                this.gravity = -0.008F;
            }
            case SWORD_SPARK -> {
                this.friction = 0.84F;
                this.gravity = 0.0F;
            }
            case INK_MIST -> {
                this.friction = 0.93F;
                this.gravity = 0.002F;
                this.roll = this.random.nextFloat() * Mth.TWO_PI;
                this.oRoll = this.roll;
                this.quadSize = this.baseSize * 0.7F;
            }
            case LOTUS_PETAL -> {
                this.friction = 0.96F;
                this.gravity = this.motionMode == PenglaiVfxParticleOptions.MODE_RISE_SPIRAL ? -0.005F : 0.022F;
                this.roll = (this.random.nextFloat() - 0.5F) * 0.8F;
                this.oRoll = this.roll;
            }
            case FROST_SHARD -> {
                this.friction = 0.95F;
                this.gravity = 0.018F;
                this.roll = this.random.nextFloat() * Mth.TWO_PI;
                this.oRoll = this.roll;
            }
            case LIGHTNING_SPARK -> {
                this.friction = 0.88F;
                this.gravity = 0.0F;
                this.lifetime = Mth.clamp(this.lifetime, 5, 14);
                this.roll = this.random.nextFloat() * Mth.TWO_PI;
                this.oRoll = this.roll;
            }
            case STAR_GLINT -> {
                this.friction = 0.97F;
                this.gravity = 0.0F;
                if (this.motionMode == PenglaiVfxParticleOptions.MODE_STASIS) {
                    this.xd = 0.0;
                    this.yd = 0.0;
                    this.zd = 0.0;
                }
            }
            case FLAME_WISP -> {
                this.friction = 0.94F;
                this.gravity = -0.025F;
                this.roll = (this.random.nextFloat() - 0.5F) * 0.4F;
                this.oRoll = this.roll;
            }
            case WATER_SPRAY -> {
                this.friction = 0.97F;
                this.gravity = 0.06F;
                this.hasPhysics = true;
            }
            case RUNE_WISP -> {
                // 古韵微符保持端庄竖立，不旋转
                this.friction = 0.96F;
                this.gravity = -0.006F;
                this.roll = 0.0F;
                this.oRoll = 0.0F;
            }
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return this.kind.additive
                ? PenglaiParticleRenderTypes.PENGLAI_ADDITIVE_GLOW
                : PenglaiParticleRenderTypes.PENGLAI_SOFT_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        if (this.kind.additive) {
            return LightTexture.FULL_BRIGHT;
        }
        int baseLight = super.getLightColor(partialTick);
        int block = Math.max(9, LightTexture.block(baseLight));
        int sky = Math.max(10, LightTexture.sky(baseLight));
        return LightTexture.pack(block, sky);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.oRoll = this.roll;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        if ((this.age & 3) == 0 && isBeyondCullDistance()) {
            this.remove();
            return;
        }

        if (this.kind.animatedByAge) {
            this.setSpriteFromAge(this.sprites);
        }

        float t = (float) this.age / (float) this.lifetime;

        if (this.motionMode == PenglaiVfxParticleOptions.MODE_STASIS) {
            if (t < 0.75F) {
                this.xd *= 0.6;
                this.yd *= 0.6;
                this.zd *= 0.6;
                applyVisualCurve(t);
                return;
            }
            if (!this.stasisReleased) {
                this.stasisReleased = true;
                double ang = this.phase;
                double spd = 0.045 + this.random.nextDouble() * 0.055;
                this.xd = Math.cos(ang) * spd;
                this.yd = 0.025 + this.random.nextDouble() * 0.045;
                this.zd = Math.sin(ang) * spd;
            }
        }

        applyKindMotion(t);

        if (this.motionMode == PenglaiVfxParticleOptions.MODE_CONVERGE) {
            this.xd -= (this.x - this.originX) * 0.015;
            this.zd -= (this.z - this.originZ) * 0.015;
        } else if (this.motionMode == PenglaiVfxParticleOptions.MODE_SWIRL) {
            double rx = this.x - this.originX;
            double rz = this.z - this.originZ;
            double len = Math.sqrt(rx * rx + rz * rz);
            if (len > 0.05) {
                this.xd += (-rz / len) * 0.008;
                this.zd += (rx / len) * 0.008;
            }
        } else if (this.motionMode == PenglaiVfxParticleOptions.MODE_RISE_SPIRAL) {
            float swirl = this.age * 0.16F + this.phase;
            this.xd += Mth.cos(swirl) * 0.0035;
            this.zd += Mth.sin(swirl) * 0.0035;
            this.yd += 0.0025;
        } else if (this.motionMode == PenglaiVfxParticleOptions.MODE_FALL) {
            this.yd -= 0.006;
        }

        this.yd -= 0.04D * this.gravity;
        this.move(this.xd, this.yd, this.zd);
        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;

        if (this.onGround && this.kind == Kind.WATER_SPRAY) {
            this.age = Math.max(this.age, (int) (this.lifetime * 0.82F));
            this.xd *= 0.5;
            this.zd *= 0.5;
        }

        applyVisualCurve(t);
    }

    private void applyKindMotion(float t) {
        switch (this.kind) {
            case SPIRIT_MOTE -> {
                float sway = this.age * 0.11F + this.phase;
                this.xd += Mth.sin(sway) * 0.0018;
                this.zd += Mth.cos(sway * 0.9F) * 0.0018;
            }
            case INK_MIST -> this.roll += this.spinSpeed * 0.35F;
            case LOTUS_PETAL -> {
                float sway = this.age * 0.2F + this.phase;
                this.roll += Mth.sin(sway) * 0.035F;
                this.xd += Mth.cos(sway * 0.7F) * 0.0026;
                this.zd += Mth.sin(sway * 0.65F) * 0.0026;
            }
            case FROST_SHARD -> this.roll += this.spinSpeed * 1.15F;
            case LIGHTNING_SPARK -> {
                if ((this.age & 1) == 0) {
                    this.xd += (this.random.nextDouble() - 0.5) * 0.09;
                    this.yd += (this.random.nextDouble() - 0.5) * 0.09;
                    this.zd += (this.random.nextDouble() - 0.5) * 0.09;
                    this.roll = this.random.nextFloat() * Mth.TWO_PI;
                }
            }
            case FLAME_WISP -> {
                float curl = this.age * 0.25F + this.phase;
                this.xd += Mth.sin(curl) * 0.0032;
                this.zd += Mth.cos(curl * 1.05F) * 0.0032;
                this.xd *= 0.985;
                this.zd *= 0.985;
                this.roll += this.spinSpeed * 0.4F;
            }
            case SWORD_SPARK, STAR_GLINT, WATER_SPRAY, RUNE_WISP -> {
                // SWORD_SPARK 由渲染层按速度对齐；RUNE_WISP 保持端庄竖立
            }
        }
    }

    private void applyVisualCurve(float t) {
        float fadeInEnd = (this.kind == Kind.LIGHTNING_SPARK || this.kind == Kind.SWORD_SPARK) ? 0.08F : 0.16F;
        float fadeOutStart = this.kind == Kind.INK_MIST ? 0.65F : 0.62F;

        float fadeIn = smoothstep(0.0F, fadeInEnd, t);
        float outProgress = Mth.clamp((t - fadeOutStart) / (1.0F - fadeOutStart), 0.0F, 1.0F);
        float fadeOut = (this.kind == Kind.INK_MIST)
                ? (1.0F - smoothstep(0.0F, 1.0F, outProgress))
                : (1.0F - outProgress) * (1.0F - outProgress);
        float env = fadeIn * fadeOut;

        float r = this.baseR;
        float g = this.baseG;
        float b = this.baseB;

        switch (this.kind) {
            case SPIRIT_MOTE -> {
                float breath = 0.72F + 0.28F * Mth.sin(this.age * 0.28F + this.phase);
                env *= breath;
                this.quadSize = this.baseSize * (0.75F + 0.25F * fadeIn) * (0.65F + 0.35F * fadeOut);
            }
            case SWORD_SPARK -> this.quadSize = this.baseSize * (0.65F + 0.35F * fadeOut);
            case INK_MIST -> {
                // 0~65% 柔扩铺展，末期 65~100% 平滑收细伴随缓降 alpha，消除整块闪灭
                if (t <= 0.65F) {
                    this.quadSize = this.baseSize * Mth.lerp(easeOutCubic(t / 0.65F), 0.70F, 1.48F);
                } else {
                    float shrink = smoothstep(0.65F, 1.0F, t);
                    this.quadSize = this.baseSize * Mth.lerp(shrink, 1.48F, 0.50F);
                }
            }
            case LOTUS_PETAL -> this.quadSize = this.baseSize * (0.85F + 0.15F * fadeIn) * (0.35F + 0.65F * fadeOut);
            case FROST_SHARD -> {
                float glint = 0.6F + 0.4F * Mth.sin(this.age * 0.55F + this.phase);
                env *= glint;
                this.quadSize = this.baseSize * (0.7F + 0.3F * fadeOut);
            }
            case LIGHTNING_SPARK -> {
                float flicker = (this.age & 1) == 0 ? 1.0F : 0.58F;
                env *= flicker;
                this.quadSize = this.baseSize * (0.6F + 0.4F * fadeOut);
            }
            case STAR_GLINT -> {
                float pulse = 0.48F + 0.52F * Mth.abs(Mth.sin(this.age * 0.24F + this.phase));
                env = (this.motionMode == PenglaiVfxParticleOptions.MODE_STASIS ? fadeIn * fadeOut : env) * pulse;
                this.quadSize = this.baseSize * (0.72F + 0.38F * pulse);
            }
            case FLAME_WISP -> {
                // 朱雀流焰由炽白金平滑过渡至赤霞红后熄灭
                float heat = 1.0F - Mth.clamp(t * 1.15F, 0.0F, 1.0F);
                r = Mth.lerp(heat, this.baseR * 0.85F, Math.min(1.0F, this.baseR * 0.9F + 0.25F));
                g = Mth.lerp(heat, this.baseG * 0.22F, Math.min(1.0F, this.baseG * 0.95F + 0.2F));
                b = Mth.lerp(heat, this.baseB * 0.08F, Math.min(1.0F, this.baseB * 0.7F + 0.12F));
                this.quadSize = this.baseSize * Mth.lerp(t, 0.85F, 1.25F) * (0.45F + 0.55F * fadeOut);
            }
            case WATER_SPRAY -> this.quadSize = this.baseSize * (0.28F + 0.72F * fadeOut);
            case RUNE_WISP -> this.quadSize = this.baseSize * (0.85F + 0.15F * fadeIn) * (0.82F + 0.18F * fadeOut);
        }

        if (this.kind.additive) {
            // 加法模式下通过 RGB 预乘衰减到 0，保持固定 alpha 绕开 particle.fsh alpha < 0.1 闪灭
            float gain = Mth.clamp(this.baseAlpha * env * INV_SAFE_ALPHA, 0.0F, 1.0F);
            this.rCol = Mth.clamp(r * gain, 0.0F, 1.0F);
            this.gCol = Mth.clamp(g * gain, 0.0F, 1.0F);
            this.bCol = Mth.clamp(b * gain, 0.0F, 1.0F);
            this.alpha = ADDITIVE_SAFE_ALPHA;
        } else {
            this.rCol = r;
            this.gCol = g;
            this.bCol = b;
            this.alpha = Mth.clamp(this.baseAlpha * env, 0.0F, 1.0F);
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        if (!this.kind.additive) {
            renderSoftEntityQuad(buffer, camera, partialTick);
            return;
        }
        if (this.kind != Kind.SWORD_SPARK) {
            super.render(buffer, camera, partialTick);
            return;
        }

        Vec3 camPos = camera.getPosition();
        float cx = (float) (Mth.lerp(partialTick, this.xo, this.x) - camPos.x);
        float cy = (float) (Mth.lerp(partialTick, this.yo, this.y) - camPos.y);
        float cz = (float) (Mth.lerp(partialTick, this.zo, this.z) - camPos.z);

        Vector3f left = camera.getLeftVector();
        Vector3f up = camera.getUpVector();
        // MC 广告牌局部 +X 朝相机右侧（-left），此处对齐屏幕投影速度方向
        float vx = (float) -(this.xd * left.x + this.yd * left.y + this.zd * left.z);
        float vy = (float) (this.xd * up.x + this.yd * up.y + this.zd * up.z);
        float speed = (float) Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
        float angle = (vx * vx + vy * vy) > 1.0E-7F ? (float) Mth.atan2(vy, vx) : this.roll;

        Quaternionf rot = SCRATCH_QUAT.get().set(camera.rotation()).rotateZ(angle);
        float size = this.getQuadSize(partialTick);
        float halfLen = size * Mth.clamp(1.4F + speed * 3.0F, 1.4F, 3.6F);
        float halfWid = size * 0.55F;
        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        int light = this.getLightColor(partialTick);

        emitOrientedVertex(buffer, rot, cx, cy, cz, halfLen, -halfWid, u1, v1, light);
        emitOrientedVertex(buffer, rot, cx, cy, cz, halfLen, halfWid, u1, v0, light);
        emitOrientedVertex(buffer, rot, cx, cy, cz, -halfLen, halfWid, u0, v0, light);
        emitOrientedVertex(buffer, rot, cx, cy, cz, -halfLen, -halfWid, u0, v1, light);
    }

    private void renderSoftEntityQuad(VertexConsumer buffer, Camera camera, float partialTick) {
        Vec3 camPos = camera.getPosition();
        float cx = (float) (Mth.lerp(partialTick, this.xo, this.x) - camPos.x);
        float cy = (float) (Mth.lerp(partialTick, this.yo, this.y) - camPos.y);
        float cz = (float) (Mth.lerp(partialTick, this.zo, this.z) - camPos.z);

        Quaternionf rot = SCRATCH_QUAT.get().set(camera.rotation());
        if (this.roll != 0.0F) {
            rot.rotateZ(Mth.lerp(partialTick, this.oRoll, this.roll));
        }

        // rendertype_eyes 不采样 lightmap，此处按方块/天光与昼夜衰减在顶点色端补回环境光
        int light = this.getLightColor(partialTick);
        float skyFactor = LightTexture.sky(light) * Mth.lerp(this.level.getSkyDarken() / 11.0F, 1.0F, 0.38F);
        float lightMul = Mth.clamp(Math.max(LightTexture.block(light), skyFactor) / 15.0F, 0.32F, 1.0F);
        float lr = this.rCol * lightMul;
        float lg = this.gCol * lightMul;
        float lb = this.bCol * lightMul;

        float size = this.getQuadSize(partialTick);
        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();

        emitSoftEntityVertex(buffer, rot, cx, cy, cz, size, -size, u1, v1, lr, lg, lb, this.alpha, light);
        emitSoftEntityVertex(buffer, rot, cx, cy, cz, size, size, u1, v0, lr, lg, lb, this.alpha, light);
        emitSoftEntityVertex(buffer, rot, cx, cy, cz, -size, size, u0, v0, lr, lg, lb, this.alpha, light);
        emitSoftEntityVertex(buffer, rot, cx, cy, cz, -size, -size, u0, v1, lr, lg, lb, this.alpha, light);
    }

    private void emitSoftEntityVertex(VertexConsumer buffer, Quaternionf rot,
                                      float cx, float cy, float cz,
                                      float lx, float ly,
                                      float u, float v,
                                      float r, float g, float b, float a, int light) {
        Vector3f p = SCRATCH_VEC.get().set(lx, ly, 0.0F).rotate(rot).add(cx, cy, cz);
        buffer.addVertex(p.x, p.y, p.z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    private void emitOrientedVertex(VertexConsumer buffer, Quaternionf rot,
                                    float cx, float cy, float cz,
                                    float lx, float ly,
                                    float u, float v, int light) {
        Vector3f p = SCRATCH_VEC.get().set(lx, ly, 0.0F).rotate(rot).add(cx, cy, cz);
        buffer.addVertex(p.x, p.y, p.z)
                .setUv(u, v)
                .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
                .setLight(light);
    }

    @Override
    public AABB getRenderBoundingBox(float partialTicks) {
        float pad = this.kind == Kind.SWORD_SPARK ? this.quadSize * 3.8F : this.quadSize;
        return new AABB(this.x - pad, this.y - pad, this.z - pad, this.x + pad, this.y + pad, this.z + pad);
    }

    private boolean isBeyondCullDistance() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null) {
            return false;
        }
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        double dx = this.x - cam.x;
        double dy = this.y - cam.y;
        double dz = this.z - cam.z;
        return dx * dx + dy * dy + dz * dz > CULL_DIST_SQR;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float v = Mth.clamp((x - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return v * v * (3.0F - 2.0F * v);
    }

    private static float easeOutCubic(float x) {
        float inv = 1.0F - Mth.clamp(x, 0.0F, 1.0F);
        return 1.0F - inv * inv * inv;
    }

    public static final class Provider implements ParticleProvider<PenglaiVfxParticleOptions> {
        private final SpriteSet sprites;
        private final Kind kind;

        public Provider(SpriteSet sprites, Kind kind) {
            this.sprites = sprites;
            this.kind = kind;
        }

        @Override
        public Particle createParticle(PenglaiVfxParticleOptions options,
                                       ClientLevel level,
                                       double x, double y, double z,
                                       double xd, double yd, double zd) {
            return new PenglaiVfxParticle(level, x, y, z, xd, yd, zd, this.sprites, this.kind, options);
        }
    }
}
