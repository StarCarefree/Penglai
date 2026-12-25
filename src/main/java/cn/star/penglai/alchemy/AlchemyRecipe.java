package cn.star.penglai.alchemy;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class AlchemyRecipe {
    public record IngredientSlot(String label, Predicate<Item> matcher, int count, boolean rarePrimary) {
        public static IngredientSlot exact(Item item, int count) {
            return exact(item, count, false);
        }

        public static IngredientSlot exact(Item item, int count, boolean rarePrimary) {
            return new IngredientSlot(item.getDescriptionId(), i -> i == item, count, rarePrimary);
        }

        public static IngredientSlot tagged(String label, Predicate<Item> matcher, int count, boolean rarePrimary) {
            return new IngredientSlot(label, matcher, count, rarePrimary);
        }
    }

    private final String id;
    private final int priority;
    private final Supplier<Item> outputItem;
    private final List<IngredientSlot> ingredients;
    private final int successExpBonus;

    public AlchemyRecipe(String id,
                         int priority,
                         Supplier<Item> outputItem,
                         List<IngredientSlot> ingredients,
                         int successExpBonus) {
        this.id = id;
        this.priority = priority;
        this.outputItem = outputItem;
        this.ingredients = ingredients;
        this.successExpBonus = successExpBonus;
    }

    public String id() {
        return id;
    }

    public int priority() {
        return priority;
    }

    public ItemStack createOutput(int count) {
        return new ItemStack(outputItem.get(), count);
    }

    public List<IngredientSlot> ingredients() {
        return ingredients;
    }

    public int successExpBonus() {
        return successExpBonus;
    }

    /**
     * 计算精确的消耗映射，不匹配时返回 null；绝不修改输入 counts。
     */
    public @Nullable Map<Item, Integer> computeConsumption(Map<Item, Integer> availableCounts) {
        Map<Item, Integer> remaining = new LinkedHashMap<>(availableCounts);
        Map<Item, Integer> plan = new LinkedHashMap<>();

        for (IngredientSlot slot : ingredients) {
            int needed = slot.count();
            for (Map.Entry<Item, Integer> entry : remaining.entrySet()) {
                if (needed <= 0) {
                    break;
                }
                int have = entry.getValue();
                if (have > 0 && slot.matcher().test(entry.getKey())) {
                    int take = Math.min(needed, have);
                    entry.setValue(have - take);
                    plan.merge(entry.getKey(), take, Integer::sum);
                    needed -= take;
                }
            }
            if (needed > 0) {
                return null;
            }
        }
        return plan;
    }

    public boolean isRarePrimary(Item item) {
        for (IngredientSlot slot : ingredients) {
            if (slot.rarePrimary() && slot.matcher().test(item)) {
                return true;
            }
        }
        return false;
    }
}
