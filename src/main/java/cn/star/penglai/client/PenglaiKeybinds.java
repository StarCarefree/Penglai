package cn.star.penglai.client;

import cn.star.penglai.client.ui.PenglaiCultivationScreen;
import cn.star.penglai.network.PenglaiNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public final class PenglaiKeybinds {
    public static final String CATEGORY = "key.categories.penglai";

    public static final KeyMapping CAST_ART_1 = create("key.penglai.cast_art_1", GLFW.GLFW_KEY_X);
    public static final KeyMapping CAST_ART_2 = create("key.penglai.cast_art_2", GLFW.GLFW_KEY_C);
    public static final KeyMapping CAST_ART_3 = create("key.penglai.cast_art_3", GLFW.GLFW_KEY_V);
    public static final KeyMapping ALCHEMY = create("key.penglai.alchemy", GLFW.GLFW_KEY_L);
    public static final KeyMapping OPEN_CULTIVATION = create("key.penglai.open_cultivation", GLFW.GLFW_KEY_K);

    private PenglaiKeybinds() {
    }

    private static KeyMapping create(String translationKey, int keyCode) {
        return new KeyMapping(translationKey, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, keyCode, CATEGORY);
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(CAST_ART_1);
        event.register(CAST_ART_2);
        event.register(CAST_ART_3);
        event.register(ALCHEMY);
        event.register(OPEN_CULTIVATION);
    }

    public static KeyMapping artSlotKey(int slot) {
        return switch (slot) {
            case 0 -> CAST_ART_1;
            case 1 -> CAST_ART_2;
            default -> CAST_ART_3;
        };
    }

    public static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.screen != null) {
            return;
        }
        if (OPEN_CULTIVATION.consumeClick()) {
            while (OPEN_CULTIVATION.consumeClick()) {
            }
            mc.setScreen(new PenglaiCultivationScreen());
            return;
        }
        for (int i = 0; i < 3; i++) {
            KeyMapping km = artSlotKey(i);
            if (km.consumeClick()) {
                while (km.consumeClick()) {
                }
                PenglaiClientState.markInteraction();
                PenglaiNetwork.sendToServer(new PenglaiNetwork.CastArtPayload(i));
            }
        }
        if (ALCHEMY.consumeClick()) {
            while (ALCHEMY.consumeClick()) {
            }
            PenglaiClientState.markInteraction();
            PenglaiNetwork.sendToServer(new PenglaiNetwork.TriggerAlchemyPayload());
        }
    }

    public static String shortKeyLabel(KeyMapping mapping) {
        if (mapping == null || mapping.isUnbound()) {
            return "-";
        }
        String raw = mapping.getTranslatedKeyMessage().getString().trim();
        if (raw.isEmpty()) {
            return "?";
        }
        String upper = raw.toUpperCase(Locale.ROOT);
        if (upper.length() <= 2) {
            return upper;
        }
        if (upper.contains("LEFT") && upper.contains("CTRL")) {
            return "LC";
        }
        if (upper.contains("RIGHT") && upper.contains("CTRL")) {
            return "RC";
        }
        if (upper.contains("LEFT") && upper.contains("SHIFT")) {
            return "LS";
        }
        if (upper.contains("RIGHT") && upper.contains("SHIFT")) {
            return "RS";
        }
        if (upper.contains("SPACE")) {
            return "SP";
        }
        if (upper.contains("BUTTON")) {
            String digits = upper.replaceAll("[^0-9]", "");
            return digits.isEmpty() ? "M" : "M" + digits;
        }
        return upper.substring(0, 2);
    }
}
