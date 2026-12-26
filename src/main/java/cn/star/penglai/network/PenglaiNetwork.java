package cn.star.penglai.network;

import cn.star.penglai.Penglai;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class PenglaiNetwork {
    public static final String PROTOCOL_VERSION = "1";

    private static volatile ClientPayloadHandler clientHandler = new ClientPayloadHandler() {
    };

    public enum NoticeKind {
        BREAKTHROUGH,
        UNLOCK,
        WARNING,
        INFO
    }

    public interface ClientPayloadHandler {
        default void onSyncCultivation(CultivationData snapshot) {
        }

        default void onNotice(NoticeKind kind, Component title) {
        }
    }

    private PenglaiNetwork() {
    }

    public static void setClientHandler(ClientPayloadHandler handler) {
        clientHandler = handler == null ? new ClientPayloadHandler() {
        } : handler;
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(PenglaiNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(Penglai.MODID).versioned(PROTOCOL_VERSION);

        registrar.playToClient(
                SyncCultivationPayload.TYPE,
                SyncCultivationPayload.STREAM_CODEC,
                PenglaiNetwork::handleSyncCultivation
        );
        registrar.playToClient(
                CultivationNoticePayload.TYPE,
                CultivationNoticePayload.STREAM_CODEC,
                PenglaiNetwork::handleNotice
        );
        registrar.playToClient(
                S2CVfxBurstPayload.TYPE,
                S2CVfxBurstPayload.STREAM_CODEC,
                S2CVfxBurstPayload::handleClient
        );
        registrar.playToClient(
                S2CCelestialEventPayload.TYPE,
                S2CCelestialEventPayload.STREAM_CODEC,
                S2CCelestialEventPayload::handleClient
        );

        registrar.playToServer(
                AttemptBreakthroughPayload.TYPE,
                AttemptBreakthroughPayload.STREAM_CODEC,
                PenglaiNetwork::handleAttemptBreakthrough
        );
        registrar.playToServer(
                CastArtPayload.TYPE,
                CastArtPayload.STREAM_CODEC,
                PenglaiNetwork::handleCastArt
        );
        registrar.playToServer(
                TriggerAlchemyPayload.TYPE,
                TriggerAlchemyPayload.STREAM_CODEC,
                PenglaiNetwork::handleTriggerAlchemy
        );
        registrar.playToServer(
                EquipArtPayload.TYPE,
                EquipArtPayload.STREAM_CODEC,
                PenglaiNetwork::handleEquipArt
        );
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (player == null || player instanceof FakePlayer || player.connection == null
                || !player.connection.hasChannel(payload)) {
            return;
        }
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    private static void handleSyncCultivation(SyncCultivationPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHandler.onSyncCultivation(payload.snapshot()));
    }

    private static void handleNotice(CultivationNoticePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHandler.onNotice(payload.kind(), payload.title()));
    }

    private static void handleAttemptBreakthrough(AttemptBreakthroughPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                CultivationService.attemptBreakthrough(player);
            }
        });
    }

    private static void handleCastArt(CastArtPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                CultivationService.handleCastArt(player, payload.slotIndex());
            }
        });
    }

    private static void handleTriggerAlchemy(TriggerAlchemyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                CultivationService.handleTriggerAlchemy(player);
            }
        });
    }

    private static void handleEquipArt(EquipArtPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                CultivationService.handleEquipArt(player, payload.slotIndex(), payload.artId());
            }
        });
    }

    public record SyncCultivationPayload(CultivationData snapshot) implements CustomPacketPayload {
        public static final Type<SyncCultivationPayload> TYPE = new Type<>(Penglai.id("sync_cultivation"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncCultivationPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, payload) -> payload.snapshot().writeToBuf(buf),
                        buf -> new SyncCultivationPayload(CultivationData.readFromBuf(buf))
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record CultivationNoticePayload(NoticeKind kind, Component title) implements CustomPacketPayload {
        public static final Type<CultivationNoticePayload> TYPE = new Type<>(Penglai.id("cultivation_notice"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CultivationNoticePayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, payload) -> {
                            buf.writeEnum(payload.kind());
                            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, payload.title());
                        },
                        buf -> new CultivationNoticePayload(
                                buf.readEnum(NoticeKind.class),
                                ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf)
                        )
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record AttemptBreakthroughPayload() implements CustomPacketPayload {
        public static final Type<AttemptBreakthroughPayload> TYPE = new Type<>(Penglai.id("attempt_breakthrough"));
        public static final StreamCodec<RegistryFriendlyByteBuf, AttemptBreakthroughPayload> STREAM_CODEC =
                StreamCodec.unit(new AttemptBreakthroughPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record CastArtPayload(int slotIndex) implements CustomPacketPayload {
        public static final Type<CastArtPayload> TYPE = new Type<>(Penglai.id("cast_art"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CastArtPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, payload) -> buf.writeVarInt(payload.slotIndex()),
                        buf -> new CastArtPayload(buf.readVarInt())
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record TriggerAlchemyPayload() implements CustomPacketPayload {
        public static final Type<TriggerAlchemyPayload> TYPE = new Type<>(Penglai.id("trigger_alchemy"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TriggerAlchemyPayload> STREAM_CODEC =
                StreamCodec.unit(new TriggerAlchemyPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record EquipArtPayload(int slotIndex, ResourceLocation artId) implements CustomPacketPayload {
        public static final Type<EquipArtPayload> TYPE = new Type<>(Penglai.id("equip_art"));
        public static final StreamCodec<RegistryFriendlyByteBuf, EquipArtPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, payload) -> {
                            buf.writeVarInt(payload.slotIndex());
                            buf.writeResourceLocation(payload.artId());
                        },
                        buf -> new EquipArtPayload(buf.readVarInt(), buf.readResourceLocation())
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
