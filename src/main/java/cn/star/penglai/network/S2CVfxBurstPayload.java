package cn.star.penglai.network;

import cn.star.penglai.Penglai;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Consumer;

public record S2CVfxBurstPayload(
        int burstKind,
        float x,
        float y,
        float z,
        int primaryRgb,
        int secondaryRgb,
        float radius,
        int count
) implements CustomPacketPayload {
    public static final int BURST_IMPACT_RING = 0;
    public static final int BURST_SWORD_SLASH = 1;
    public static final int BURST_LIGHTNING_STRIKE = 2;
    public static final int BURST_LOTUS_BLOOM = 3;
    public static final int BURST_FROST_SHATTER = 4;
    public static final int BURST_FLAME_ERUPT = 5;
    public static final int BURST_WATER_SPLASH = 6;
    public static final int BURST_STAR_BURST = 7;
    public static final int BURST_RUNE_PULSE = 8;
    public static final int BURST_INK_DISPERSE = 9;
    public static final int BURST_RIFT_TEAR = 10;
    public static final int BURST_REFINING_BREAK = 11;

    public static final CustomPacketPayload.Type<S2CVfxBurstPayload> TYPE =
            new CustomPacketPayload.Type<>(Penglai.id("vfx_burst"));

    // 固定 24 字节紧凑编码：kind(1) + xyz(12) + primaryRgb(3) + secondaryRgb(3) + radius(4) + count(1)
    public static final StreamCodec<ByteBuf, S2CVfxBurstPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeByte(payload.burstKind & 0xFF);
                buf.writeFloat(payload.x);
                buf.writeFloat(payload.y);
                buf.writeFloat(payload.z);
                buf.writeMedium(payload.primaryRgb & 0x00FFFFFF);
                buf.writeMedium(payload.secondaryRgb & 0x00FFFFFF);
                buf.writeFloat(payload.radius);
                buf.writeByte(Math.min(255, Math.max(0, payload.count)));
            },
            buf -> new S2CVfxBurstPayload(
                    buf.readUnsignedByte(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readUnsignedMedium(),
                    buf.readUnsignedMedium(),
                    buf.readFloat(),
                    buf.readUnsignedByte()
            )
    );

    private static volatile Consumer<S2CVfxBurstPayload> clientHandler = payload -> {
    };

    public S2CVfxBurstPayload {
        burstKind &= 0xFF;
        primaryRgb &= 0x00FFFFFF;
        secondaryRgb &= 0x00FFFFFF;
        radius = Math.max(0.1F, radius);
        count = Math.min(255, Math.max(0, count));
    }

    @Override
    public Type<S2CVfxBurstPayload> type() {
        return TYPE;
    }

    public static void setClientHandler(Consumer<S2CVfxBurstPayload> handler) {
        clientHandler = handler == null ? payload -> {
        } : handler;
    }

    public static void handleClient(S2CVfxBurstPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHandler.accept(payload));
    }

    public static void sendNear(ServerLevel level, double x, double y, double z, double range, S2CVfxBurstPayload payload) {
        double maxDistSqr = range * range;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= maxDistSqr) {
                PenglaiNetwork.sendToPlayer(player, payload);
            }
        }
    }
}
