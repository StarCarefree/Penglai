package cn.star.penglai.art;

import cn.star.penglai.Penglai;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public record WeaponArtComponent(ResourceLocation artId, int cooldownTicks) {
    public static final WeaponArtComponent EMPTY = new WeaponArtComponent(Penglai.id("empty"), 0);

    public static final Codec<WeaponArtComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ResourceLocation.CODEC.fieldOf("art_id").forGetter(WeaponArtComponent::artId),
                    Codec.INT.optionalFieldOf("cooldown_ticks", 0).forGetter(WeaponArtComponent::cooldownTicks)
            ).apply(instance, WeaponArtComponent::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, WeaponArtComponent> STREAM_CODEC =
            StreamCodec.composite(
                    ResourceLocation.STREAM_CODEC, WeaponArtComponent::artId,
                    ByteBufCodecs.VAR_INT, WeaponArtComponent::cooldownTicks,
                    WeaponArtComponent::new
            );

    public boolean isEmpty() {
        return artId == null || Penglai.id("empty").equals(artId);
    }
}
