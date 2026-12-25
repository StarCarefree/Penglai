package cn.star.penglai.cultivation;

import cn.star.penglai.Penglai;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class PenglaiAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Penglai.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CultivationData>> CULTIVATION_DATA =
            ATTACHMENT_TYPES.register(
                    "cultivation_data",
                    () -> AttachmentType.serializable(CultivationData::new).copyOnDeath().build()
            );

    private PenglaiAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    public static CultivationData get(Player player) {
        return player.getData(CULTIVATION_DATA.get());
    }
}
