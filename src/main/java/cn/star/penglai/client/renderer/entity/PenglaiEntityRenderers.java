package cn.star.penglai.client.renderer.entity;

import cn.star.penglai.combat.refining.PenglaiRefiningEntities;
import cn.star.penglai.entity.PenglaiEntities;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class PenglaiEntityRenderers {
    private PenglaiEntityRenderers() {
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var holder : PenglaiEntities.SPIRIT_HERBS.values()) {
            event.registerEntityRenderer(holder.get(), SpiritHerbMobRenderer::new);
        }
        for (var holder : PenglaiEntities.IMMORTAL_HERBS.values()) {
            event.registerEntityRenderer(holder.get(), ImmortalHerbMobRenderer::new);
        }

        event.registerEntityRenderer(PenglaiEntities.QIANHE_XIANYAO.get(),
                ctx -> new SaintBossRenderer<>(ctx, e -> "qianhe_xianyao"));
        event.registerEntityRenderer(PenglaiEntities.SHENHUANG_XIANYAO.get(),
                ctx -> new SaintBossRenderer<>(ctx, e -> "shenhuang_xianyao"));
        event.registerEntityRenderer(PenglaiEntities.ZHENLONG_BOSS.get(), ZhenlongBossRenderer::new);
        event.registerEntityRenderer(PenglaiEntities.ZHENLONG_YOUTH.get(),
                ctx -> new SaintBossRenderer<>(ctx, e -> "zhenlong_youth"));
        event.registerEntityRenderer(PenglaiEntities.SHENLIU_SHENGYAO.get(),
                ctx -> new SaintBossRenderer<>(ctx, e -> "shenliu_shengyao"));
        event.registerEntityRenderer(PenglaiEntities.WUSHANG_SHENGYAO.get(),
                ctx -> new SaintBossRenderer<>(ctx, e -> "wushang_shengyao"));
        event.registerEntityRenderer(PenglaiEntities.QILIN_SHENGYAO.get(),
                ctx -> new SaintBossRenderer<>(ctx, e -> "qilin_shengyao"));
        event.registerEntityRenderer(PenglaiEntities.PUTI_SHENGYAO.get(),
                ctx -> new SaintBossRenderer<>(ctx, e -> "puti_shengyao"));
        event.registerEntityRenderer(PenglaiEntities.YUTU_SHENGYAO.get(),
                ctx -> new SaintBossRenderer<>(ctx, e -> "yutu_shengyao"));
        event.registerEntityRenderer(PenglaiEntities.WILLOW_HEART.get(), WillowHeartRenderer::new);

        event.registerEntityRenderer(PenglaiRefiningEntities.REFINING_CAGE.get(), RefiningCageRenderer::new);
        event.registerEntityRenderer(PenglaiRefiningEntities.REFINING_CORE_ORB.get(), RefiningCoreOrbRenderer::new);
    }
}
