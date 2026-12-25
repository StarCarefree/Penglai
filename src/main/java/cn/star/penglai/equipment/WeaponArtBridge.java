package cn.star.penglai.equipment;

import cn.star.penglai.Penglai;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;

public final class WeaponArtBridge {
    public static final ResourceLocation WEAPON_ART_COMPONENT_ID = Penglai.id("weapon_art");

    private static volatile BiPredicate<ServerPlayer, ItemStack> weaponArtTrigger = (player, stack) -> false;
    private static volatile Function<ItemStack, ResourceLocation> weaponArtIdReader = WeaponArtBridge::defaultReadArtId;
    private static volatile DataComponentType<?> cachedWeaponArtComponent;

    private WeaponArtBridge() {
    }

    public static void registerWeaponArtTrigger(BiPredicate<ServerPlayer, ItemStack> handler) {
        weaponArtTrigger = handler == null ? (player, stack) -> false : handler;
    }

    public static void registerWeaponArtIdReader(Function<ItemStack, ResourceLocation> reader) {
        weaponArtIdReader = reader == null ? WeaponArtBridge::defaultReadArtId : reader;
    }

    private static DataComponentType<?> resolveWeaponArtComponent() {
        DataComponentType<?> cached = cachedWeaponArtComponent;
        if (cached != null) {
            return cached;
        }
        Optional<DataComponentType<?>> type = BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(WEAPON_ART_COMPONENT_ID);
        if (type.isPresent()) {
            cached = type.get();
            cachedWeaponArtComponent = cached;
            return cached;
        }
        return null;
    }

    public static boolean hasWeaponArt(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        DataComponentType<?> type = resolveWeaponArtComponent();
        return type != null && stack.has(type);
    }

    public static ResourceLocation getWeaponArtId(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return weaponArtIdReader.apply(stack);
    }

    public static boolean tryTriggerWeaponArt(ServerPlayer player, ItemStack stack) {
        if (!hasWeaponArt(stack)) {
            return false;
        }
        return weaponArtTrigger.test(player, stack);
    }

    private static ResourceLocation defaultReadArtId(ItemStack stack) {
        DataComponentType<?> type = resolveWeaponArtComponent();
        if (type == null) {
            return null;
        }
        Object value = stack.get(type);
        if (value instanceof ResourceLocation id) {
            return id;
        }
        return null;
    }
}
