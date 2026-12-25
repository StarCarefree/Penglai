package cn.star.penglai.equipment;

import cn.star.penglai.Penglai;
import cn.star.penglai.herb.PenglaiHerbItems;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

public final class PenglaiArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Penglai.MODID);

    public static final Holder<ArmorMaterial> LINGCAN = ARMOR_MATERIALS.register("lingcan_robe", () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 2);
                map.put(ArmorItem.Type.LEGGINGS, 5);
                map.put(ArmorItem.Type.CHESTPLATE, 7);
                map.put(ArmorItem.Type.HELMET, 2);
                map.put(ArmorItem.Type.BODY, 7);
            }),
            18,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(PenglaiHerbItems.FROST_SILKWORM_HERB.get()),
            List.of(new ArmorMaterial.Layer(Penglai.id("lingcan_robe"))),
            2.0F,
            0.05F
    ));

    private PenglaiArmorMaterials() {
    }

    public static void register(IEventBus modEventBus) {
        ARMOR_MATERIALS.register(modEventBus);
    }
}
