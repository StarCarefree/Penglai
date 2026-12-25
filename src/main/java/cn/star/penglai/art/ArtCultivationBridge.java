package cn.star.penglai.art;

import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;
import java.util.function.BiConsumer;

// 并行开发期间工人1可能尚未合并新增契约方法，通过缓存Method保持独立编译与零改动对接
public final class ArtCultivationBridge {
    private static final Method REGISTER_ART_EXECUTOR;
    private static final Method ADD_LEARNED_ART;
    private static final Method IS_XUSHEN_LEARNED;
    private static final Method SET_XUSHEN_LEARNED;
    private static final Method GET_BOUND_SAINT_ID;
    private static final Method SET_BOUND_SAINT_ID;

    static {
        REGISTER_ART_EXECUTOR = findMethod(CultivationService.class, "registerArtExecutor", BiConsumer.class);
        ADD_LEARNED_ART = findMethod(CultivationService.class, "addLearnedArt", ServerPlayer.class, ResourceLocation.class);
        IS_XUSHEN_LEARNED = findMethod(CultivationData.class, "xushenLearned");
        SET_XUSHEN_LEARNED = findMethod(CultivationData.class, "setXushenLearned", boolean.class);
        GET_BOUND_SAINT_ID = findMethod(CultivationData.class, "boundSaintId");
        SET_BOUND_SAINT_ID = findMethod(CultivationData.class, "setBoundSaintId", String.class);
    }

    private ArtCultivationBridge() {
    }

    public static void bindArtExecutor(BiConsumer<ServerPlayer, Integer> handler) {
        if (REGISTER_ART_EXECUTOR != null) {
            try {
                REGISTER_ART_EXECUTOR.invoke(null, handler);
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }

    public static boolean addLearnedArt(ServerPlayer player, ResourceLocation artId) {
        if (ADD_LEARNED_ART != null) {
            try {
                Object result = ADD_LEARNED_ART.invoke(null, player, artId);
                return Boolean.TRUE.equals(result);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        CultivationData data = PenglaiAttachments.get(player);
        boolean added = data.learnedArts().add(artId);
        if (added) {
            CultivationService.sync(player, data);
        }
        return added;
    }

    public static boolean isXushenLearned(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        if (IS_XUSHEN_LEARNED != null) {
            try {
                return Boolean.TRUE.equals(IS_XUSHEN_LEARNED.invoke(data));
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return data.learnedArts().contains(PenglaiArtRegistry.XUSHEN_SHU);
    }

    public static void setXushenLearned(ServerPlayer player, boolean learned) {
        CultivationData data = PenglaiAttachments.get(player);
        if (SET_XUSHEN_LEARNED != null) {
            try {
                SET_XUSHEN_LEARNED.invoke(data, learned);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        if (learned) {
            data.learnedArts().add(PenglaiArtRegistry.XUSHEN_SHU);
        }
        CultivationService.sync(player, data);
    }

    public static String getBoundSaintId(ServerPlayer player) {
        CultivationData data = PenglaiAttachments.get(player);
        if (GET_BOUND_SAINT_ID != null) {
            try {
                Object v = GET_BOUND_SAINT_ID.invoke(data);
                return v instanceof String s ? s : "";
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return player.getPersistentData().getString("penglai_bound_saint_id");
    }

    public static void setBoundSaintId(ServerPlayer player, String saintId) {
        String normalized = saintId == null ? "" : saintId;
        CultivationData data = PenglaiAttachments.get(player);
        if (SET_BOUND_SAINT_ID != null) {
            try {
                SET_BOUND_SAINT_ID.invoke(data, normalized);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        player.getPersistentData().putString("penglai_bound_saint_id", normalized);
        CultivationService.sync(player, data);
    }

    private static Method findMethod(Class<?> owner, String name, Class<?>... params) {
        try {
            return owner.getMethod(name, params);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }
}
