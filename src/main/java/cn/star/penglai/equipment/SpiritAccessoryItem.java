package cn.star.penglai.equipment;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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

public class SpiritAccessoryItem extends Item implements GeoItem {
    private final String activeSkillKey;
    private final String tooltipKey;
    private final String geoModelId;
    private final RawAnimation idleAnim;
    private final RawAnimation useAnim;
    private final AnimatableInstanceCache animCache;

    public SpiritAccessoryItem(Properties properties, String activeSkillKey, String tooltipKey) {
        this(properties, activeSkillKey, tooltipKey, null);
    }

    public SpiritAccessoryItem(Properties properties, String activeSkillKey, String tooltipKey, String geoModelId) {
        super(properties.stacksTo(1));
        this.activeSkillKey = activeSkillKey;
        this.tooltipKey = tooltipKey;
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
        if (activeSkillKey == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            if (EquipmentActiveSkills.triggerInherentSkill(serverPlayer, stack, activeSkillKey)) {
                if (geoModelId != null && level instanceof ServerLevel serverLevel) {
                    triggerAnim(serverPlayer, GeoItem.getOrAssignId(stack, serverLevel), "item_main", "use");
                }
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable(tooltipKey + ".shift").withStyle(ChatFormatting.DARK_GREEN));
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
