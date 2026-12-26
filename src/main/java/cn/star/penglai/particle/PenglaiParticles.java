package cn.star.penglai.particle;

import cn.star.penglai.Penglai;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public final class PenglaiParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, Penglai.MODID);

    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> SPIRIT_MOTE =
            registerVfx("spirit_mote");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> SWORD_SPARK =
            registerVfx("sword_spark");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> INK_MIST =
            registerVfx("ink_mist");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> LOTUS_PETAL =
            registerVfx("lotus_petal");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> FROST_SHARD =
            registerVfx("frost_shard");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> LIGHTNING_SPARK =
            registerVfx("lightning_spark");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> STAR_GLINT =
            registerVfx("star_glint");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> FLAME_WISP =
            registerVfx("flame_wisp");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> WATER_SPRAY =
            registerVfx("water_spray");
    public static final DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> RUNE_WISP =
            registerVfx("rune_wisp");

    private static final List<DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>>> ALL = List.of(
            SPIRIT_MOTE,
            SWORD_SPARK,
            INK_MIST,
            LOTUS_PETAL,
            FROST_SHARD,
            LIGHTNING_SPARK,
            STAR_GLINT,
            FLAME_WISP,
            WATER_SPRAY,
            RUNE_WISP
    );

    private PenglaiParticles() {
    }

    private static DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>> registerVfx(String name) {
        return PARTICLES.register(name, () -> new ParticleType<>(false) {
            private final MapCodec<PenglaiVfxParticleOptions> codec = PenglaiVfxParticleOptions.codec(this);
            private final StreamCodec<RegistryFriendlyByteBuf, PenglaiVfxParticleOptions> streamCodec =
                    PenglaiVfxParticleOptions.streamCodec(this).cast();

            @Override
            public MapCodec<PenglaiVfxParticleOptions> codec() {
                return this.codec;
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, PenglaiVfxParticleOptions> streamCodec() {
                return this.streamCodec;
            }
        });
    }

    public static List<DeferredHolder<ParticleType<?>, ParticleType<PenglaiVfxParticleOptions>>> all() {
        return ALL;
    }

    public static void register(IEventBus modEventBus) {
        PARTICLES.register(modEventBus);
    }
}
