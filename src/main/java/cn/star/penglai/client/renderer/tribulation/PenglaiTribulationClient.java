package cn.star.penglai.client.renderer.tribulation;

import cn.star.penglai.tribulation.PenglaiTribulationEntities;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class PenglaiTribulationClient {
    private PenglaiTribulationClient() {
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                PenglaiTribulationEntities.TRIBULATION_LIGHTNING.get(),
                TribulationLightningRenderer::new
        );
    }
}
