package cn.star.penglai.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

public final class PenglaiVfxParticleOptions implements ParticleOptions {
    public static final int MODE_DEFAULT = 0;
    public static final int MODE_RISE_SPIRAL = 1;
    public static final int MODE_STASIS = 2;
    public static final int MODE_CONVERGE = 3;
    public static final int MODE_SWIRL = 4;
    public static final int MODE_FALL = 5;

    private final ParticleType<PenglaiVfxParticleOptions> type;
    private final int colorRgb;
    private final float scale;
    private final int lifetime;
    private final int motionMode;
    private final float alpha;

    public PenglaiVfxParticleOptions(ParticleType<PenglaiVfxParticleOptions> type,
                                     int colorRgb,
                                     float scale,
                                     int lifetime,
                                     int motionMode,
                                     float alpha) {
        this.type = type;
        this.colorRgb = colorRgb & 0x00FFFFFF;
        this.scale = Mth.clamp(scale, 0.01F, 8.0F);
        this.lifetime = Math.max(1, lifetime);
        this.motionMode = motionMode;
        this.alpha = Mth.clamp(alpha, 0.0F, 1.0F);
    }

    public static PenglaiVfxParticleOptions of(ParticleType<PenglaiVfxParticleOptions> type,
                                               int colorRgb,
                                               float scale,
                                               int lifetime,
                                               int motionMode,
                                               float alpha) {
        return new PenglaiVfxParticleOptions(type, colorRgb, scale, lifetime, motionMode, alpha);
    }

    public static PenglaiVfxParticleOptions of(ParticleType<PenglaiVfxParticleOptions> type,
                                               int colorRgb,
                                               float scale,
                                               int lifetime) {
        return new PenglaiVfxParticleOptions(type, colorRgb, scale, lifetime, MODE_DEFAULT, 1.0F);
    }

    public static MapCodec<PenglaiVfxParticleOptions> codec(ParticleType<PenglaiVfxParticleOptions> type) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.INT.fieldOf("color").forGetter(PenglaiVfxParticleOptions::getColorRgb),
                Codec.FLOAT.fieldOf("scale").forGetter(PenglaiVfxParticleOptions::getScale),
                Codec.INT.fieldOf("lifetime").forGetter(PenglaiVfxParticleOptions::getLifetime),
                Codec.INT.optionalFieldOf("mode", MODE_DEFAULT).forGetter(PenglaiVfxParticleOptions::getMotionMode),
                Codec.FLOAT.optionalFieldOf("alpha", 1.0F).forGetter(PenglaiVfxParticleOptions::getAlpha)
        ).apply(instance, (color, scale, lifetime, mode, alpha) ->
                new PenglaiVfxParticleOptions(type, color, scale, lifetime, mode, alpha)));
    }

    public static StreamCodec<ByteBuf, PenglaiVfxParticleOptions> streamCodec(ParticleType<PenglaiVfxParticleOptions> type) {
        return StreamCodec.composite(
                ByteBufCodecs.INT, PenglaiVfxParticleOptions::getColorRgb,
                ByteBufCodecs.FLOAT, PenglaiVfxParticleOptions::getScale,
                ByteBufCodecs.VAR_INT, PenglaiVfxParticleOptions::getLifetime,
                ByteBufCodecs.VAR_INT, PenglaiVfxParticleOptions::getMotionMode,
                ByteBufCodecs.FLOAT, PenglaiVfxParticleOptions::getAlpha,
                (color, scale, lifetime, mode, alpha) ->
                        new PenglaiVfxParticleOptions(type, color, scale, lifetime, mode, alpha)
        );
    }

    @Override
    public ParticleType<PenglaiVfxParticleOptions> getType() {
        return this.type;
    }

    public int getColorRgb() {
        return this.colorRgb;
    }

    public float getRed() {
        return ((this.colorRgb >> 16) & 0xFF) / 255.0F;
    }

    public float getGreen() {
        return ((this.colorRgb >> 8) & 0xFF) / 255.0F;
    }

    public float getBlue() {
        return (this.colorRgb & 0xFF) / 255.0F;
    }

    public float getScale() {
        return this.scale;
    }

    public int getLifetime() {
        return this.lifetime;
    }

    public int getMotionMode() {
        return this.motionMode;
    }

    public float getAlpha() {
        return this.alpha;
    }
}
