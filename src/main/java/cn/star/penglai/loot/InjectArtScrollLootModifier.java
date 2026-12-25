package cn.star.penglai.loot;

import cn.star.penglai.Penglai;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

public final class InjectArtScrollLootModifier extends LootModifier {
    public static final MapCodec<InjectArtScrollLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            codecStart(inst).and(inst.group(
                    Codec.STRING.fieldOf("pool_tier").forGetter(m -> m.poolTier),
                    Codec.FLOAT.fieldOf("scroll_chance").forGetter(m -> m.scrollChance),
                    ResourceLocation.CODEC.fieldOf("bonus_item").forGetter(m -> m.bonusItemId),
                    Codec.INT.fieldOf("bonus_min").forGetter(m -> m.bonusMin),
                    Codec.INT.fieldOf("bonus_max").forGetter(m -> m.bonusMax),
                    Codec.FLOAT.fieldOf("bonus_chance").forGetter(m -> m.bonusChance)
            )).apply(inst, InjectArtScrollLootModifier::new)
    );

    public static final List<ResourceLocation> DAOGONG_ARTS = List.of(
            Penglai.id("yulei_shu"),
            Penglai.id("shenhuo_jue"),
            Penglai.id("luoshui_fu"),
            Penglai.id("qingfeng_ren"),
            Penglai.id("huichun_lu"),
            Penglai.id("xuanshi_zhang")
    );

    public static final List<ResourceLocation> HUALONG_ARTS = List.of(
            Penglai.id("douzhan_shengfa"),
            Penglai.id("liangyi_sword_array"),
            Penglai.id("qiutian_finger"),
            Penglai.id("wanxian_laichao"),
            Penglai.id("xuanbing_fengchuan"),
            Penglai.id("lihuo_fenkong")
    );

    // 供 art 模块或 Wave 2 注入精确的术法玉卷 DataComponent 写入器
    private static volatile BiConsumer<ItemStack, ResourceLocation> scrollWriter = InjectArtScrollLootModifier::defaultWriteScroll;

    private final String poolTier;
    private final float scrollChance;
    private final ResourceLocation bonusItemId;
    private final int bonusMin;
    private final int bonusMax;
    private final float bonusChance;

    public InjectArtScrollLootModifier(LootItemCondition[] conditions,
                                       String poolTier,
                                       float scrollChance,
                                       ResourceLocation bonusItemId,
                                       int bonusMin,
                                       int bonusMax,
                                       float bonusChance) {
        super(conditions);
        this.poolTier = poolTier;
        this.scrollChance = scrollChance;
        this.bonusItemId = bonusItemId;
        this.bonusMin = bonusMin;
        this.bonusMax = bonusMax;
        this.bonusChance = bonusChance;
    }

    public static void setScrollWriter(BiConsumer<ItemStack, ResourceLocation> writer) {
        scrollWriter = writer == null ? InjectArtScrollLootModifier::defaultWriteScroll : writer;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RandomSource random = context.getRandom();

        if (scrollChance > 0.0F && random.nextFloat() < scrollChance) {
            Optional<Item> scrollItem = BuiltInRegistries.ITEM.getOptional(Penglai.id("art_scroll"));
            if (scrollItem.isPresent()) {
                List<ResourceLocation> pool = "hualong".equalsIgnoreCase(poolTier) ? HUALONG_ARTS : DAOGONG_ARTS;
                ResourceLocation artId = pool.get(random.nextInt(pool.size()));
                ItemStack stack = new ItemStack(scrollItem.get());
                scrollWriter.accept(stack, artId);
                generatedLoot.add(stack);
            }
        }

        if (bonusChance > 0.0F && bonusMax >= bonusMin && bonusMax > 0 && random.nextFloat() < bonusChance) {
            Optional<Item> bonusItem = BuiltInRegistries.ITEM.getOptional(bonusItemId);
            if (bonusItem.isPresent()) {
                int count = bonusMin == bonusMax ? bonusMin : (bonusMin + random.nextInt(bonusMax - bonusMin + 1));
                generatedLoot.add(new ItemStack(bonusItem.get(), count));
            }
        }

        return generatedLoot;
    }

    private static void defaultWriteScroll(ItemStack stack, ResourceLocation artId) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString("ArtId", artId.toString()));
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
