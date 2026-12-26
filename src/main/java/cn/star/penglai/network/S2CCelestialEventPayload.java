package cn.star.penglai.network;

import cn.star.penglai.Penglai;
import cn.star.penglai.art.CelestialArchetype;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Consumer;

public record S2CCelestialEventPayload(
        int archetypeId,
        double x,
        double y,
        double z,
        float radius,
        int durationTicks,
        int primaryRgb,
        int accentRgb,
        float intensity
) implements CustomPacketPayload {
    public static final double BROADCAST_RANGE = 256.0;

    public static final CustomPacketPayload.Type<S2CCelestialEventPayload> TYPE =
            new CustomPacketPayload.Type<>(Penglai.id("celestial_event"));

    public static final StreamCodec<ByteBuf, S2CCelestialEventPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeByte(p.archetypeId & 0xFF);
                buf.writeDouble(p.x);
                buf.writeDouble(p.y);
                buf.writeDouble(p.z);
                buf.writeFloat(p.radius);
                buf.writeInt(Math.max(1, p.durationTicks));
                buf.writeMedium(p.primaryRgb & 0x00FFFFFF);
                buf.writeMedium(p.accentRgb & 0x00FFFFFF);
                buf.writeFloat(p.intensity);
            },
            buf -> new S2CCelestialEventPayload(
                    buf.readUnsignedByte(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readFloat(),
                    buf.readInt(),
                    buf.readUnsignedMedium(),
                    buf.readUnsignedMedium(),
                    buf.readFloat()
            )
    );

    public static volatile Consumer<S2CCelestialEventPayload> clientHandler = payload -> {
    };

    public S2CCelestialEventPayload {
        archetypeId = CelestialArchetype.byId(archetypeId).id();
        radius = Math.max(1.0F, radius);
        durationTicks = Math.max(1, durationTicks);
        primaryRgb &= 0x00FFFFFF;
        accentRgb &= 0x00FFFFFF;
        intensity = Math.max(0.05F, Math.min(1.5F, intensity));
    }

    @Override
    public Type<S2CCelestialEventPayload> type() {
        return TYPE;
    }

    public CelestialArchetype archetype() {
        return CelestialArchetype.byId(archetypeId);
    }

    public static void handleClient(S2CCelestialEventPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Consumer<S2CCelestialEventPayload> handler = clientHandler;
            if (handler != null) {
                handler.accept(payload);
            }
        });
    }

    public static void broadcast(ServerLevel level,
                                 CelestialArchetype arch,
                                 double x,
                                 double y,
                                 double z,
                                 float radius,
                                 int durationTicks,
                                 int primaryRgb,
                                 int accentRgb,
                                 float intensity) {
        if (level == null || arch == null || arch == CelestialArchetype.NONE) {
            return;
        }
        float effectiveRadius = radius > 0.0F ? radius : arch.defaultRadius();
        S2CCelestialEventPayload payload = new S2CCelestialEventPayload(
                arch.id(), x, y, z, effectiveRadius, durationTicks, primaryRgb, accentRgb, intensity);
        double maxDistSqr = BROADCAST_RANGE * BROADCAST_RANGE;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= maxDistSqr) {
                PenglaiNetwork.sendToPlayer(player, payload);
            }
        }
    }
}
