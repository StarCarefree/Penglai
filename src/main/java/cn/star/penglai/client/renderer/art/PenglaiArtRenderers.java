package cn.star.penglai.client.renderer.art;

import cn.star.penglai.art.PenglaiArtEntities;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class PenglaiArtRenderers {
    private PenglaiArtRenderers() {
    }

    public static void registerClientRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PenglaiArtEntities.ART_EFFECT.get(), ArtEffectRenderer::new);
    }
}
