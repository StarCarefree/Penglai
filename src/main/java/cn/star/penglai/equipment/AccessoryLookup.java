package cn.star.penglai.equipment;

import cn.star.penglai.Penglai;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiPredicate;

public final class AccessoryLookup {
    private static final ResourceLocation ART_LUANGU_AXE = Penglai.id("luangu_axe");
    private static final ResourceLocation ART_LIUYUN_CI = Penglai.id("liuyun_ci");

    // 预留 Curios 或其他饰品栏 Mod 扩展查询入口
    private static final List<BiPredicate<Player, Item>> EXTRA_PROVIDERS = new CopyOnWriteArrayList<>();

    private AccessoryLookup() {
    }

    public static void registerExtraAccessoryProvider(BiPredicate<Player, Item> provider) {
        if (provider != null) {
            EXTRA_PROVIDERS.add(provider);
        }
    }

    public static void clearPlayer(UUID uuid) {
    }

    public static void clearAll() {
    }

    public static boolean hasAccessory(Player player, Item target) {
        if (player == null || target == null) {
            return false;
        }
        // F 键主副手切换与直接改槽不触发 Inventory.timesChanged，直接比对副手+快捷栏 10 槽引用零脏读
        if (player.getOffhandItem().getItem() == target) {
            return true;
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < 9; i++) {
            if (inv.items.get(i).getItem() == target) {
                return true;
            }
        }
        if (!EXTRA_PROVIDERS.isEmpty()) {
            for (BiPredicate<Player, Item> provider : EXTRA_PROVIDERS) {
                if (provider.test(player, target)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isWearingLingcanRobe(Player player) {
        return player != null && player.getItemBySlot(EquipmentSlot.CHEST).is(PenglaiEquipmentItems.LINGCAN_ROBE.get());
    }

    public static double getPassiveExpMultiplier(Player player) {
        return hasAccessory(player, PenglaiEquipmentItems.JULING_JADE_PENDANT.get()) ? 1.25 : 1.0;
    }

    public static double getLiveRefineDrainMultiplier(Player player) {
        return hasAccessory(player, PenglaiEquipmentItems.BIXIE_JADE_TALISMAN.get()) ? 0.80 : 1.0;
    }

    public static double getArtCooldownMultiplier(Player player) {
        double mult = 1.0;
        if (isWearingLingcanRobe(player)) {
            mult -= 0.10;
        }
        if (hasAccessory(player, PenglaiEquipmentItems.QINGMING_IMMORTAL_BELL.get())) {
            mult -= 0.15;
        }
        return Math.max(0.50, mult);
    }

    public static double getArtDamageMultiplier(Player player, String element) {
        if (player == null) {
            return 1.0;
        }
        double bonus = 0.0;
        ItemStack main = player.getMainHandItem();
        if (main.is(PenglaiEquipmentItems.QIANHE_FEATHER_FAN.get())
                && ("wind".equalsIgnoreCase(element) || "water".equalsIgnoreCase(element))) {
            bonus += 0.15;
        }
        if (main.is(PenglaiEquipmentItems.HUANGYAN_SPIRIT_SWORD.get())
                && "fire".equalsIgnoreCase(element)) {
            bonus += 0.15;
        }
        if (main.is(PenglaiEquipmentItems.SHENLIU_BRANCH_STAFF.get())) {
            bonus += 0.25;
        }
        return 1.0 + bonus;
    }

    public static double getWeaponArtDamageMultiplier(Player player, ResourceLocation artId) {
        if (player == null) {
            return 1.0;
        }
        double bonus = 0.0;
        ItemStack main = player.getMainHandItem();
        if (main.is(PenglaiEquipmentItems.LIEKONG_HEAVY_AXE.get()) && ART_LUANGU_AXE.equals(artId)) {
            bonus += 0.12;
        }
        if (main.is(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get())) {
            bonus += 0.25;
        }
        return 1.0 + bonus;
    }

    public static double getWeaponArtCooldownMultiplier(Player player, ResourceLocation artId) {
        if (player == null) {
            return 1.0;
        }
        double mult = getArtCooldownMultiplier(player);
        if (player.getMainHandItem().is(PenglaiEquipmentItems.LIUYUN_HALBERD.get()) && ART_LIUYUN_CI.equals(artId)) {
            mult *= 0.85;
        }
        return Math.max(0.45, mult);
    }

    public static double getHealingBonusMultiplier(Player player) {
        if (player != null && player.getMainHandItem().is(PenglaiEquipmentItems.SHENLIU_BRANCH_STAFF.get())) {
            return 1.30;
        }
        return 1.0;
    }

    public static double getRefiningCoreDamageMultiplier(Player player) {
        if (player != null && player.getMainHandItem().is(PenglaiEquipmentItems.WUSHANG_BIAN_BLADE.get())) {
            return 2.0;
        }
        return 1.0;
    }

    public static double getTribulationLightningMultiplier(Player player) {
        return EquipmentActiveSkills.isBellGuardActive(player) ? 0.65 : 1.0;
    }

    public static boolean isWushangPiercingWeapon(ItemStack stack) {
        return stack.is(PenglaiEquipmentItems.ZHENLONG_YUANGU_SWORD.get())
                || stack.is(PenglaiEquipmentItems.SHENLIU_BRANCH_STAFF.get())
                || stack.is(PenglaiEquipmentItems.WUSHANG_BIAN_BLADE.get());
    }
}
