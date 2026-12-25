package cn.star.penglai.equipment;

import cn.star.penglai.Penglai;
import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public class SpiritWeaponItem extends Item implements GeoItem {
    private static final ResourceLocation REACH_MOD_ID = Penglai.id("weapon_reach");

    private final String skillKey;
    private final String tooltipKey;
    private final boolean heavyAxe;
    private final int enchantValue;
    private final String geoModelId;
    private final RawAnimation idleAnim;
    private final RawAnimation useAnim;
    private final AnimatableInstanceCache animCache;

    public SpiritWeaponItem(Properties properties,
                            double totalAttackDamage,
                            double attackSpeed,
                            double bonusReach,
                            String skillKey,
                            String tooltipKey,
                            boolean heavyAxe,
                            int enchantValue) {
        this(properties, totalAttackDamage, attackSpeed, bonusReach, skillKey, tooltipKey, heavyAxe, enchantValue, null);
    }

    public SpiritWeaponItem(Properties properties,
                            double totalAttackDamage,
                            double attackSpeed,
                            double bonusReach,
                            String skillKey,
                            String tooltipKey,
                            boolean heavyAxe,
                            int enchantValue,
                            String geoModelId) {
        super(properties.attributes(createModifiers(totalAttackDamage, attackSpeed, bonusReach)));
        this.skillKey = skillKey;
        this.tooltipKey = tooltipKey;
        this.heavyAxe = heavyAxe;
        this.enchantValue = enchantValue;
        this.geoModelId = geoModelId;
        if (geoModelId != null) {
            this.idleAnim = RawAnimation.begin().thenLoop("animation." + geoModelId + ".idle");
            this.useAnim = RawAnimation.begin().thenPlay("animation." + geoModelId + ".use");
            this.animCache = GeckoLibUtil.createInstanceCache(this);
            SingletonGeoAnimatable.registerSyncedAnimatable(this);
        } else {
            this.idleAnim = null;
            this.useAnim = null;
            this.animCache = null;
        }
    }

    private static ItemAttributeModifiers createModifiers(double totalAttackDamage, double attackSpeed, double bonusReach) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(BASE_ATTACK_DAMAGE_ID, totalAttackDamage - 1.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(BASE_ATTACK_SPEED_ID, attackSpeed - 4.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                );
        if (bonusReach > 0.0) {
            builder.add(
                    Attributes.ENTITY_INTERACTION_RANGE,
                    new AttributeModifier(REACH_MOD_ID, bonusReach, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND
            );
        }
        return builder.build();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        // Shift + 右键恒触发兵器固有主动技，避免与四极烙印神通冲突
        if (player.isShiftKeyDown() && skillKey != null) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                if (EquipmentActiveSkills.triggerInherentSkill(serverPlayer, stack, skillKey)) {
                    triggerUseAnim(serverPlayer, stack);
                    return InteractionResultHolder.success(stack);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        if (WeaponArtBridge.hasWeaponArt(stack)) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                if (WeaponArtBridge.tryTriggerWeaponArt(serverPlayer, stack)) {
                    triggerUseAnim(serverPlayer, stack);
                    return InteractionResultHolder.success(stack);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        if (skillKey != null) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                if (EquipmentActiveSkills.triggerInherentSkill(serverPlayer, stack, skillKey)) {
                    triggerUseAnim(serverPlayer, stack);
                    return InteractionResultHolder.success(stack);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    private void triggerUseAnim(ServerPlayer player, ItemStack stack) {
        if (geoModelId != null && player.level() instanceof ServerLevel serverLevel) {
            triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "item_main", "use");
        }
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        EquipmentClientRenderBridge.accept(consumer, geoModelId);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        if (geoModelId == null) {
            return;
        }
        controllers.add(new AnimationController<>(this, "item_main", 0, state -> state.setAndContinue(idleAnim))
                .triggerableAnim("use", useAnim));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    @Override
    public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return heavyAxe || super.canDisableShield(stack, shield, entity, attacker);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return enchantValue;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(PenglaiSpiritItems.SPIRIT_STONE.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
        if (skillKey != null) {
            tooltip.add(Component.translatable("tooltip.penglai.equip.imprint_hint").withStyle(ChatFormatting.DARK_AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.penglai.equip.imprint_simple").withStyle(ChatFormatting.DARK_AQUA));
        }
        if (WeaponArtBridge.hasWeaponArt(stack)) {
            ResourceLocation artId = WeaponArtBridge.getWeaponArtId(stack);
            if (artId != null) {
                tooltip.add(Component.translatable("tooltip.penglai.equip.imprinted_art",
                        Component.translatable("art.penglai." + artId.getPath())).withStyle(ChatFormatting.GOLD));
            } else {
                tooltip.add(Component.translatable("tooltip.penglai.equip.imprinted_generic").withStyle(ChatFormatting.GOLD));
            }
        }
    }
}
