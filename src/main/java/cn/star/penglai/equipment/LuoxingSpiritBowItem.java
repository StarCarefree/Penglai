package cn.star.penglai.equipment;

import cn.star.penglai.item.spirit.PenglaiSpiritItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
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

public class LuoxingSpiritBowItem extends BowItem implements GeoItem {
    private final String geoModelId;
    private final RawAnimation idleAnim;
    private final RawAnimation useAnim;
    private final AnimatableInstanceCache animCache;

    public LuoxingSpiritBowItem(Properties properties) {
        this(properties, "luoxing_spirit_bow");
    }

    public LuoxingSpiritBowItem(Properties properties, String geoModelId) {
        super(properties);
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

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                if (WeaponArtBridge.hasWeaponArt(stack) && WeaponArtBridge.tryTriggerWeaponArt(serverPlayer, stack)) {
                    return InteractionResultHolder.success(stack);
                }
                if (EquipmentActiveSkills.triggerInherentSkill(serverPlayer, stack, "luoxing_spirit_bow")) {
                    return InteractionResultHolder.success(stack);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        // 落星灵弓无需箭矢即可直接拉弓凝聚星矢
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (!(living instanceof Player player)) {
            return;
        }
        int draw = getUseDuration(stack, living) - timeLeft;
        float power = getPowerForTime(draw);
        if (power < 0.15F) {
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            ArrowItem arrowItem = (ArrowItem) Items.ARROW;
            AbstractArrow arrow = arrowItem.createArrow(serverLevel, new ItemStack(Items.ARROW), player, stack);
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            arrow.setBaseDamage(4.2);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 3.2F, 0.5F);
            if (power >= 1.0F) {
                arrow.setCritArrow(true);
                arrow.getPersistentData().putBoolean("penglai_luoxing_full", true);
            }
            serverLevel.addFreshEntity(arrow);
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            if (geoModelId != null) {
                triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "item_main", "use");
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
                1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(PenglaiSpiritItems.SPIRIT_STONE.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.penglai.luoxing_spirit_bow").withStyle(ChatFormatting.GRAY));
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.penglai.luoxing_spirit_bow.shift").withStyle(ChatFormatting.DARK_AQUA));
        } else {
            tooltip.add(Component.translatableWithFallback("tooltip.penglai.hold_shift", "[按住 Shift 查看详情]")
                    .withStyle(ChatFormatting.DARK_GRAY));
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
}
