package cn.star.penglai.client.particle;

import cn.star.penglai.particle.PenglaiParticles;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

public final class PenglaiParticleRegistration {
    private PenglaiParticleRegistration() {
    }

    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(PenglaiParticles.SPIRIT_MOTE.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.SPIRIT_MOTE));
        event.registerSpriteSet(PenglaiParticles.SWORD_SPARK.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.SWORD_SPARK));
        event.registerSpriteSet(PenglaiParticles.INK_MIST.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.INK_MIST));
        event.registerSpriteSet(PenglaiParticles.LOTUS_PETAL.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.LOTUS_PETAL));
        event.registerSpriteSet(PenglaiParticles.FROST_SHARD.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.FROST_SHARD));
        event.registerSpriteSet(PenglaiParticles.LIGHTNING_SPARK.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.LIGHTNING_SPARK));
        event.registerSpriteSet(PenglaiParticles.STAR_GLINT.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.STAR_GLINT));
        event.registerSpriteSet(PenglaiParticles.FLAME_WISP.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.FLAME_WISP));
        event.registerSpriteSet(PenglaiParticles.WATER_SPRAY.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.WATER_SPRAY));
        event.registerSpriteSet(PenglaiParticles.RUNE_WISP.get(),
                sprites -> new PenglaiVfxParticle.Provider(sprites, PenglaiVfxParticle.Kind.RUNE_WISP));
    }
}
