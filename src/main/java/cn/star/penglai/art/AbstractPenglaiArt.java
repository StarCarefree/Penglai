package cn.star.penglai.art;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractPenglaiArt {
    private final ResourceLocation id;
    private final ArtTier tier;
    private final int cooldownTicks;
    private final int durabilityCost;
    private final int accentColor;
    private final String zhName;
    private final String enName;
    private final String zhDesc;
    private final String enDesc;

    protected AbstractPenglaiArt(ResourceLocation id,
                                 ArtTier tier,
                                 int cooldownTicks,
                                 int durabilityCost,
                                 int accentColor,
                                 String zhName,
                                 String enName,
                                 String zhDesc,
                                 String enDesc) {
        this.id = id;
        this.tier = tier;
        this.cooldownTicks = cooldownTicks;
        this.durabilityCost = durabilityCost;
        this.accentColor = accentColor;
        this.zhName = zhName;
        this.enName = enName;
        this.zhDesc = zhDesc;
        this.enDesc = enDesc;
    }

    public ResourceLocation id() {
        return id;
    }

    public ArtTier tier() {
        return tier;
    }

    public int cooldownTicks() {
        return cooldownTicks;
    }

    public int durabilityCost() {
        return durabilityCost;
    }

    public int minStageIndex() {
        return tier.minStageIndex();
    }

    public int accentColor() {
        return accentColor;
    }

    public String zhName() {
        return zhName;
    }

    public String enName() {
        return enName;
    }

    public String zhDesc() {
        return zhDesc;
    }

    public String enDesc() {
        return enDesc;
    }

    public String translationKey() {
        return "art.penglai." + id.getPath();
    }

    public String descTranslationKey() {
        return "art.penglai." + id.getPath() + ".desc";
    }

    public Component displayName() {
        return Component.translatable(translationKey());
    }

    public abstract boolean execute(ServerPlayer caster);
}
