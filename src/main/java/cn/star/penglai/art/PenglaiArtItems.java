package cn.star.penglai.art;

import cn.star.penglai.Penglai;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.network.PenglaiNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiConsumer;

public final class PenglaiArtItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Penglai.MODID);

    public static final DeferredItem<ArtScrollItem> ART_SCROLL = ITEMS.register(
            "art_scroll",
            () -> new ArtScrollItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE))
    );

    public static final DeferredItem<WeaponArtSealItem> WEAPON_ART_SEAL = ITEMS.register(
            "weapon_art_seal",
            () -> new WeaponArtSealItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE))
    );

    public static final DeferredItem<XushenJadeSlipItem> XUSHEN_JADE_SLIP = ITEMS.register(
            "xushen_jade_slip",
            () -> new XushenJadeSlipItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))
    );

    private static final List<DeferredItem<? extends Item>> ALL_ITEMS = List.of(
            ART_SCROLL,
            WEAPON_ART_SEAL,
            XUSHEN_JADE_SLIP
    );

    private PenglaiArtItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<DeferredItem<? extends Item>> allItems() {
        return ALL_ITEMS;
    }

    public static ItemStack createScroll(ResourceLocation artId) {
        ItemStack stack = new ItemStack(ART_SCROLL.get());
        if (artId != null) {
            stack.set(PenglaiArtDataComponents.ART_SCROLL_ID.get(), artId);
        }
        return stack;
    }

    public static ItemStack createSeal(ResourceLocation artId) {
        ItemStack stack = new ItemStack(WEAPON_ART_SEAL.get());
        if (artId != null) {
            stack.set(PenglaiArtDataComponents.ART_SCROLL_ID.get(), artId);
        }
        return stack;
    }

    public static boolean isImprintableWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (cn.star.penglai.equipment.PenglaiEquipmentItems.isImprintableWeapon(item)
                || item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem) {
            return true;
        }
        String path = stack.getItemHolder().unwrapKey().map(k -> k.location().getPath()).orElse("");
        return path.contains("sword") || path.contains("blade") || path.contains("axe")
                || path.contains("halberd") || path.contains("spear") || path.contains("branch")
                || path.contains("staff") || path.contains("greatsword")
                || path.contains("bow") || path.contains("shield");
    }

    static String formatSeconds(int ticks) {
        double secs = ticks / 20.0;
        if (Math.abs(secs - Math.rint(secs)) < 0.05) {
            return String.format(Locale.ROOT, "%.0f", Math.rint(secs));
        }
        return String.format(Locale.ROOT, "%.1f", secs);
    }

    public static void addTranslations(BiConsumer<String, String> zh, BiConsumer<String, String> en) {
        zh.accept("item.penglai.art_scroll", "术法玉卷");
        en.accept("item.penglai.art_scroll", "Art Jade Scroll");

        zh.accept("item.penglai.weapon_art_seal", "神通烙印玉印");
        en.accept("item.penglai.weapon_art_seal", "Weapon Art Seal");

        zh.accept("item.penglai.xushen_jade_slip", "虚神术玉简");
        en.accept("item.penglai.xushen_jade_slip", "Void-Spirit Jade Slip");

        zh.accept("tooltip.penglai.weapon_art_prefix", "烙印：");
        en.accept("tooltip.penglai.weapon_art_prefix", "Imprint: ");

        zh.accept("tooltip.penglai.weapon_art_imprintable_hint", "可烙印四极神通（右键释放）");
        en.accept("tooltip.penglai.weapon_art_imprintable_hint", "Can imprint a Siji Weapon Art (Right-Click)");

        zh.accept("tooltip.penglai.art_header", "%s · 冷却 %ss");
        en.accept("tooltip.penglai.art_header", "%s · CD %ss");

        zh.accept("tooltip.penglai.weapon_art_seal.hint", "副手或快捷栏持近战兵器/灵弓/玄盾，手持玉印右键烙印");
        en.accept("tooltip.penglai.weapon_art_seal.hint", "Hold a melee weapon, bow, or shield in offhand/hotbar and right-click");

        zh.accept("tooltip.penglai.art_scroll.hint", "手持右键参悟，随后按 K 在修炼界面装配至术法槽");
        en.accept("tooltip.penglai.art_scroll.hint", "Right-click to learn, then press K to equip into an art slot");

        zh.accept("tooltip.penglai.xushen_slip.header", "仙殿秘术 · 冷却 20s");
        en.accept("tooltip.penglai.xushen_slip.header", "Palace Secret · CD 20s");

        zh.accept("tooltip.penglai.xushen_slip.summary", "收服残血仙二圣药，或献祭抗劫");
        en.accept("tooltip.penglai.xushen_slip.summary", "Bind <=20% HP Saint-II or sacrifice");

        zh.accept("tooltip.penglai.xushen_slip.hint", "右键参悟《虚神术》；仙二境对≤20%血真龙/神柳施放奴役");
        en.accept("tooltip.penglai.xushen_slip.hint", "Right-click to learn; Xiantai-II binds <=20% HP Zhenlong/Shenliu");

        zh.accept("notice.penglai.art.learned", "已参悟术法：《%s》");
        en.accept("notice.penglai.art.learned", "Learned art: %s");

        zh.accept("notice.penglai.art.already_learned", "你早已参悟《%s》");
        en.accept("notice.penglai.art.already_learned", "Already learned: %s");

        zh.accept("notice.penglai.art.realm_too_low", "境界不足，难以参悟《%s》");
        en.accept("notice.penglai.art.realm_too_low", "Realm too low to learn %s");

        zh.accept("notice.penglai.art.unknown", "玉卷灵纹残缺，无法辨认");
        en.accept("notice.penglai.art.unknown", "The scroll runes are incomplete");

        zh.accept("notice.penglai.art.no_target", "附近无有效目标");
        en.accept("notice.penglai.art.no_target", "No valid target nearby");

        zh.accept("notice.penglai.seal.imprinted", "已将《%s》烙印至 %s");
        en.accept("notice.penglai.seal.imprinted", "Imprinted %s onto %s");

        zh.accept("notice.penglai.seal.no_weapon", "请在副手或快捷栏携带近战兵器");
        en.accept("notice.penglai.seal.no_weapon", "Hold a melee weapon in offhand or hotbar");

        zh.accept("notice.penglai.immortal_art.awakened", "道韵共鸣！觉醒全服唯一仙术：《%s》");
        en.accept("notice.penglai.immortal_art.awakened", "Awakened unique immortal art: %s");

        zh.accept("notice.penglai.stele.claimed", "石碑嗡鸣，赐下四极神通玉印：《%s》");
        en.accept("notice.penglai.stele.claimed", "Stele resonates and grants seal: %s");

        zh.accept("notice.penglai.stele.already", "此碑道韵你已参悟");
        en.accept("notice.penglai.stele.already", "You have already comprehended this stele");

        zh.accept("notice.penglai.stele.need_siji", "需达四极境方可引动传承石碑");
        en.accept("notice.penglai.stele.need_siji", "Reach Siji realm to comprehend the inheritance stele");

        zh.accept("notice.penglai.palace_wall.boss_alive", "帝威尚存，须先击败真龙方可参悟剑痕");
        en.accept("notice.penglai.palace_wall.boss_alive", "Defeat the True Dragon before comprehending the sword scars");

        zh.accept("notice.penglai.palace_wall.already", "你已彻底参悟北壁《虚神术》");
        en.accept("notice.penglai.palace_wall.already", "You have already comprehended the Void-Spirit Art");

        zh.accept("notice.penglai.xushen.learned", "观剑痕悟道！已习得秘术《虚神术》");
        en.accept("notice.penglai.xushen.learned", "Comprehended secret art: Void-Spirit Art");

        zh.accept("notice.penglai.xushen.need_xiantai2", "需达仙二（大能）方可驱动虚神术");
        en.accept("notice.penglai.xushen.need_xiantai2", "Reach Xiantai-II to channel Void-Spirit Art");

        zh.accept("notice.penglai.xushen.no_target", "准星范围内无符合条件的残血仙二圣药（HP≤20%）");
        en.accept("notice.penglai.xushen.no_target", "No eligible Xiantai-II Saint herb (HP <= 20%) in sight");

        zh.accept("notice.penglai.xushen.interrupted", "虚神锁链被中断");
        en.accept("notice.penglai.xushen.interrupted", "Void-Spirit chain interrupted");

        zh.accept("notice.penglai.xushen.too_far", "目标距离过远，虚神锁链溃散");
        en.accept("notice.penglai.xushen.too_far", "Target too far; Void-Spirit chain dissolved");

        zh.accept("notice.penglai.xushen.bound", "虚神烙印成！已收服护道圣药：%s");
        en.accept("notice.penglai.xushen.bound", "Void-Spirit seal complete! Bound guardian saint: %s");

        zh.accept("notice.penglai.xushen.sacrifice", "圣药化道护主！金身吸收与天劫免伤已开启");
        en.accept("notice.penglai.xushen.sacrifice", "Saint sacrificed! Golden ward and tribulation reduction active");
    }

    public static final class ArtScrollItem extends Item {
        public ArtScrollItem(Properties properties) {
            super(properties);
        }

        @Override
        public Component getName(ItemStack stack) {
            ResourceLocation id = stack.get(PenglaiArtDataComponents.ART_SCROLL_ID.get());
            Optional<AbstractPenglaiArt> art = PenglaiArtRegistry.get(id);
            if (art.isPresent()) {
                return Component.translatable("item.penglai.art_scroll").append(" · ").append(art.get().displayName());
            }
            return super.getName(stack);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }
            ResourceLocation id = stack.get(PenglaiArtDataComponents.ART_SCROLL_ID.get());
            Optional<AbstractPenglaiArt> artOpt = PenglaiArtRegistry.get(id);
            if (artOpt.isEmpty()) {
                CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.art.unknown"));
                return InteractionResultHolder.fail(stack);
            }
            AbstractPenglaiArt art = artOpt.get();
            CultivationData data = PenglaiAttachments.get(serverPlayer);
            if (data.stageIndex() < art.minStageIndex()) {
                CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.art.realm_too_low", art.displayName()));
                return InteractionResultHolder.fail(stack);
            }
            if (!ArtCultivationBridge.addLearnedArt(serverPlayer, art.id())) {
                CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.art.already_learned", art.displayName()));
                return InteractionResultHolder.pass(stack);
            }
            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.85F, 1.2F);
            CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.UNLOCK,
                    Component.translatable("notice.penglai.art.learned", art.displayName()));
            return InteractionResultHolder.consume(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            ResourceLocation id = stack.get(PenglaiArtDataComponents.ART_SCROLL_ID.get());
            PenglaiArtRegistry.get(id).ifPresent(art -> {
                tooltip.add(Component.translatable("tooltip.penglai.art_header",
                        Component.translatable(art.tier().translationKey()),
                        formatSeconds(art.cooldownTicks())).withStyle(ChatFormatting.AQUA));
                tooltip.add(Component.translatable(art.descTranslationKey()).withStyle(ChatFormatting.GRAY));
            });
            if (flag.hasShiftDown()) {
                tooltip.add(Component.translatable("tooltip.penglai.art_scroll.hint").withStyle(ChatFormatting.DARK_AQUA));
            } else {
                tooltip.add(Component.translatableWithFallback("tooltip.penglai.hold_shift", "[按住 Shift 查看详情]")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }

    public static final class WeaponArtSealItem extends Item {
        public WeaponArtSealItem(Properties properties) {
            super(properties);
        }

        @Override
        public Component getName(ItemStack stack) {
            ResourceLocation id = stack.get(PenglaiArtDataComponents.ART_SCROLL_ID.get());
            Optional<AbstractPenglaiArt> art = PenglaiArtRegistry.get(id);
            if (art.isPresent()) {
                return Component.translatable("item.penglai.weapon_art_seal").append(" · ").append(art.get().displayName());
            }
            return super.getName(stack);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack sealStack = player.getItemInHand(hand);
            if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.sidedSuccess(sealStack, level.isClientSide());
            }
            ResourceLocation id = sealStack.get(PenglaiArtDataComponents.ART_SCROLL_ID.get());
            Optional<AbstractPenglaiArt> artOpt = PenglaiArtRegistry.get(id);
            if (artOpt.isEmpty() || artOpt.get().tier() != ArtTier.SIJI_WEAPON) {
                CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.art.unknown"));
                return InteractionResultHolder.fail(sealStack);
            }
            AbstractPenglaiArt art = artOpt.get();
            if (PenglaiAttachments.get(serverPlayer).stageIndex() < art.minStageIndex()) {
                CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.art.realm_too_low", art.displayName()));
                return InteractionResultHolder.fail(sealStack);
            }
            ItemStack targetWeapon = findTargetWeapon(serverPlayer, hand);
            if (targetWeapon.isEmpty()) {
                CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.WARNING,
                        Component.translatable("notice.penglai.seal.no_weapon"));
                return InteractionResultHolder.fail(sealStack);
            }
            targetWeapon.set(PenglaiArtDataComponents.WEAPON_ART.get(), new WeaponArtComponent(art.id(), art.cooldownTicks()));
            if (!serverPlayer.getAbilities().instabuild) {
                sealStack.shrink(1);
            }
            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                    SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.9F, 1.15F);
            CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.UNLOCK,
                    Component.translatable("notice.penglai.seal.imprinted", art.displayName(), targetWeapon.getHoverName()));
            return InteractionResultHolder.consume(sealStack);
        }

        private static ItemStack findTargetWeapon(ServerPlayer player, InteractionHand sealHand) {
            ItemStack off = player.getItemInHand(sealHand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (isImprintableWeapon(off)) {
                return off;
            }
            for (int i = 0; i < 9; i++) {
                ItemStack slot = player.getInventory().getItem(i);
                if (isImprintableWeapon(slot)) {
                    return slot;
                }
            }
            return ItemStack.EMPTY;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            ResourceLocation id = stack.get(PenglaiArtDataComponents.ART_SCROLL_ID.get());
            PenglaiArtRegistry.get(id).ifPresent(art -> {
                tooltip.add(Component.translatable("tooltip.penglai.art_header",
                        Component.translatable(art.tier().translationKey()),
                        formatSeconds(art.cooldownTicks())).withStyle(ChatFormatting.GOLD));
                tooltip.add(Component.translatable(art.descTranslationKey()).withStyle(ChatFormatting.GRAY));
            });
            if (flag.hasShiftDown()) {
                tooltip.add(Component.translatable("tooltip.penglai.weapon_art_seal.hint").withStyle(ChatFormatting.DARK_AQUA));
            } else {
                tooltip.add(Component.translatableWithFallback("tooltip.penglai.hold_shift", "[按住 Shift 查看详情]")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }

    public static final class XushenJadeSlipItem extends Item {
        public XushenJadeSlipItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }
            if (ArtCultivationBridge.isXushenLearned(serverPlayer)) {
                CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.INFO,
                        Component.translatable("notice.penglai.palace_wall.already"));
                return InteractionResultHolder.pass(stack);
            }
            ArtCultivationBridge.setXushenLearned(serverPlayer, true);
            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                    SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.55F, 1.5F);
            CultivationService.sendNotice(serverPlayer, PenglaiNetwork.NoticeKind.UNLOCK,
                    Component.translatable("notice.penglai.xushen.learned"));
            return InteractionResultHolder.consume(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("tooltip.penglai.xushen_slip.header").withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.translatable("tooltip.penglai.xushen_slip.summary").withStyle(ChatFormatting.GRAY));
            if (flag.hasShiftDown()) {
                tooltip.add(Component.translatable("tooltip.penglai.xushen_slip.hint").withStyle(ChatFormatting.DARK_AQUA));
            } else {
                tooltip.add(Component.translatableWithFallback("tooltip.penglai.hold_shift", "[按住 Shift 查看详情]")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }
}
