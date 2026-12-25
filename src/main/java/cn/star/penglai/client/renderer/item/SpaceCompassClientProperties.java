package cn.star.penglai.client.renderer.item;

import cn.star.penglai.Penglai;
import cn.star.penglai.item.compass.CompassTarget;
import cn.star.penglai.item.compass.PenglaiCompassItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public final class SpaceCompassClientProperties {
    private SpaceCompassClientProperties() {
    }

    public static void register() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isSameThread()) {
            registerInternal();
        } else {
            minecraft.execute(SpaceCompassClientProperties::registerInternal);
        }
    }

    private static void registerInternal() {
        // 使用未截断的 ItemPropertyFunction，避免 2.0F 被 ClampedItemPropertyFunction 钳制为 1.0F
        ItemProperties.register(
                PenglaiCompassItems.SPACE_COMPASS.get(),
                Penglai.id("rift_mode"),
                (stack, level, entity, seed) -> {
                    CompassTarget target = stack.get(PenglaiCompassItems.COMPASS_TARGET.get());
                    if (target == null) {
                        return 0.0F;
                    }
                    return target.stable() ? 2.0F : 1.0F;
                }
        );

        ItemProperties.register(
                PenglaiCompassItems.SPACE_COMPASS.get(),
                Penglai.id("angle"),
                new SpaceCompassAngleProperty()
        );
    }

    private static final class SpaceCompassAngleProperty implements ClampedItemPropertyFunction {
        private double rotation;
        private double deltaRotation;
        private long lastUpdateTick = Long.MIN_VALUE;

        @Override
        public float unclampedCall(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity livingEntity, int seed) {
            Entity entity = livingEntity != null ? livingEntity : stack.getEntityRepresentation();
            if (entity == null) {
                return 0.0F;
            }
            if (level == null && entity.level() instanceof ClientLevel clientLevel) {
                level = clientLevel;
            }
            if (level == null) {
                return 0.0F;
            }

            CompassTarget target = stack.get(PenglaiCompassItems.COMPASS_TARGET.get());
            boolean validTarget = target != null
                    && target.dimension().equals(level.dimension())
                    && target.pos().distToCenterSqr(entity.position()) >= 1.0E-5;

            if (entity instanceof Player player && player.isLocalPlayer() && level.tickRateManager().runsNormally()) {
                long gameTime = level.getGameTime();
                if (lastUpdateTick != gameTime) {
                    double desiredAngle = validTarget ? computeRelativeAngle(entity, target.pos()) : 0.0;
                    updateWobble(gameTime, desiredAngle, !validTarget);
                }
                return Mth.positiveModulo((float) rotation, 1.0F);
            }
            double desiredAngle = validTarget ? computeRelativeAngle(entity, target.pos()) : 0.0;
            return Mth.positiveModulo((float) desiredAngle, 1.0F);
        }

        private void updateWobble(long gameTime, double targetAngle, boolean snapZero) {
            lastUpdateTick = gameTime;
            double delta = Mth.positiveModulo(targetAngle - rotation + 0.5, 1.0) - 0.5;
            deltaRotation += delta * 0.1;
            deltaRotation *= 0.8;
            rotation = Mth.positiveModulo(rotation + deltaRotation, 1.0);
            if (snapZero && Math.abs(Mth.positiveModulo(rotation + 0.5, 1.0) - 0.5) < 1.0E-3 && Math.abs(deltaRotation) < 1.0E-3) {
                rotation = 0.0;
                deltaRotation = 0.0;
            }
        }

        private static double computeRelativeAngle(Entity entity, BlockPos targetPos) {
            Vec3 center = Vec3.atCenterOf(targetPos);
            double angleToTarget = Math.atan2(center.z() - entity.getZ(), center.x() - entity.getX()) / (Math.PI * 2.0);
            double entityRotation = Mth.positiveModulo((double) (entity.getVisualRotationYInDegrees() / 360.0F), 1.0);
            return Mth.positiveModulo(0.5 - (entityRotation - 0.25 - angleToTarget), 1.0);
        }
    }
}
