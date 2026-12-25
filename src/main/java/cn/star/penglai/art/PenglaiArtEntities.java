package cn.star.penglai.art;

import cn.star.penglai.Penglai;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class PenglaiArtEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Penglai.MODID);

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Penglai.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ArtEffectEntity>> ART_EFFECT =
            ENTITIES.register(
                    "art_effect",
                    () -> EntityType.Builder.<ArtEffectEntity>of(ArtEffectEntity::new, MobCategory.MISC)
                            .sized(0.6F, 0.6F)
                            .clientTrackingRange(16)
                            .updateInterval(1)
                            .fireImmune()
                            .noSave()
                            .build(Penglai.id("art_effect").toString())
            );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ArtPlayerState>> ART_PLAYER_STATE =
            ATTACHMENT_TYPES.register(
                    "art_player_state",
                    () -> AttachmentType.serializable(ArtPlayerState::new).copyOnDeath().build()
            );

    private PenglaiArtEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        ATTACHMENT_TYPES.register(modEventBus);
    }

    public static ArtPlayerState getState(Player player) {
        return player.getData(ART_PLAYER_STATE.get());
    }
}
