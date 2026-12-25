package cn.star.penglai.rift;

import cn.star.penglai.Penglai;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;

public final class PenglaiRiftAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Penglai.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BlockPos>> RIFT_RETURN_ANCHOR =
            ATTACHMENT_TYPES.register(
                    "rift_return_anchor",
                    () -> AttachmentType.builder(() -> BlockPos.ZERO)
                            .serialize(BlockPos.CODEC)
                            .copyOnDeath()
                            .build()
            );

    private PenglaiRiftAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    public static void setReturnAnchor(Player player, BlockPos pos) {
        player.setData(RIFT_RETURN_ANCHOR.get(), pos.immutable());
    }

    public static Optional<BlockPos> getReturnAnchor(Player player) {
        if (!player.hasData(RIFT_RETURN_ANCHOR.get())) {
            return Optional.empty();
        }
        return Optional.of(player.getData(RIFT_RETURN_ANCHOR.get()));
    }
}
