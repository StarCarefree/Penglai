package cn.star.penglai.item.compass;

import cn.star.penglai.cultivation.PenglaiAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.Set;

public record RealmLootCondition(int minStage) implements LootItemCondition {
    public static final MapCodec<RealmLootCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("min_stage").forGetter(RealmLootCondition::minStage)
    ).apply(instance, RealmLootCondition::new));

    public static LootItemCondition.Builder minStage(int minStage) {
        return () -> new RealmLootCondition(minStage);
    }

    @Override
    public LootItemConditionType getType() {
        return PenglaiCompassItems.MIN_REALM.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public boolean test(LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        return entity instanceof Player player && PenglaiAttachments.get(player).stageIndex() >= minStage;
    }
}
