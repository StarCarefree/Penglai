package cn.star.penglai.item.compass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record CompassTarget(BlockPos pos, ResourceKey<Level> dimension, boolean stable) {
    public static final Codec<CompassTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(CompassTarget::pos),
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(CompassTarget::dimension),
            Codec.BOOL.fieldOf("stable").forGetter(CompassTarget::stable)
    ).apply(instance, CompassTarget::new));

    public static final StreamCodec<ByteBuf, CompassTarget> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CompassTarget::pos,
            ResourceKey.streamCodec(Registries.DIMENSION), CompassTarget::dimension,
            ByteBufCodecs.BOOL, CompassTarget::stable,
            CompassTarget::new
    );
}
