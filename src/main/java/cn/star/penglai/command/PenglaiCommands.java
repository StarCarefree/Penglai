package cn.star.penglai.command;

import cn.star.penglai.Penglai;
import cn.star.penglai.art.AbstractPenglaiArt;
import cn.star.penglai.art.ArtCultivationBridge;
import cn.star.penglai.art.ArtExecutionHandler;
import cn.star.penglai.art.PenglaiArtRegistry;
import cn.star.penglai.config.PenglaiConfig;
import cn.star.penglai.cultivation.CultivationData;
import cn.star.penglai.cultivation.CultivationService;
import cn.star.penglai.cultivation.CultivationStage;
import cn.star.penglai.cultivation.PenglaiAttachments;
import cn.star.penglai.rift.RiftIndexSavedData;
import cn.star.penglai.rift.SpaceRiftEntity;
import cn.star.penglai.tribulation.PenglaiWorldStateSavedData;
import cn.star.penglai.tribulation.TribulationManager;
import cn.star.penglai.worldgen.dimension.PenglaiDimensions;
import cn.star.penglai.worldgen.dimension.PenglaiRingGeometry;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public final class PenglaiCommands {
    private static final List<String> TARGETS = List.of("outer", "inner", "core", "palace", "pool", "altar", "overworld");

    private PenglaiCommands() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        if (!PenglaiConfig.enableDebugCommands) {
            return;
        }
        event.getDispatcher().register(
                Commands.literal("penglai")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("info").executes(PenglaiCommands::showInfo))
                        .then(Commands.literal("tp")
                                .executes(ctx -> teleport(ctx, "outer"))
                                .then(Commands.argument("target", StringArgumentType.word())
                                        .suggests(PenglaiCommands::suggestTargets)
                                        .executes(ctx -> teleport(ctx, StringArgumentType.getString(ctx, "target")))))
                        .then(Commands.literal("realm")
                                .then(Commands.literal("info").executes(PenglaiCommands::realmInfo))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("stage", IntegerArgumentType.integer(0, CultivationStage.MAX_INDEX))
                                                .executes(ctx -> realmSet(ctx, IntegerArgumentType.getInteger(ctx, "stage")))))
                                .then(Commands.literal("exp")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(ctx -> realmAddExp(ctx, IntegerArgumentType.getInteger(ctx, "amount")))))
                                .then(Commands.literal("breakthrough").executes(PenglaiCommands::realmBreakthrough))
                                .then(Commands.literal("codex")
                                        .then(Commands.argument("learned", BoolArgumentType.bool())
                                                .executes(ctx -> realmCodex(ctx, BoolArgumentType.getBool(ctx, "learned")))))
                                .then(Commands.literal("cooldown")
                                        .then(Commands.argument("slot", IntegerArgumentType.integer(0, 2))
                                                .then(Commands.argument("ticks", IntegerArgumentType.integer(0, 6000))
                                                        .executes(ctx -> realmCooldown(ctx,
                                                                IntegerArgumentType.getInteger(ctx, "slot"),
                                                                IntegerArgumentType.getInteger(ctx, "ticks")))))))
                        .then(Commands.literal("rift")
                                .then(Commands.literal("list").executes(PenglaiCommands::riftList))
                                .then(Commands.literal("spawn")
                                        .then(Commands.argument("type", StringArgumentType.word())
                                                .suggests(PenglaiCommands::suggestRiftTypes)
                                                .executes(ctx -> riftSpawn(ctx, StringArgumentType.getString(ctx, "type"), -1))
                                                .then(Commands.argument("stage", IntegerArgumentType.integer(0, 2))
                                                        .executes(ctx -> riftSpawn(ctx,
                                                                StringArgumentType.getString(ctx, "type"),
                                                                IntegerArgumentType.getInteger(ctx, "stage")))))))
                        .then(Commands.literal("art")
                                .then(Commands.literal("learn")
                                        .then(Commands.argument("id", StringArgumentType.word())
                                                .suggests(PenglaiCommands::suggestArtIds)
                                                .executes(ctx -> artLearn(ctx, StringArgumentType.getString(ctx, "id")))))
                                .then(Commands.literal("learn_all").executes(PenglaiCommands::artLearnAll))
                                .then(Commands.literal("awaken").executes(PenglaiCommands::artAwaken)))
                        .then(Commands.literal("tribulation")
                                .then(Commands.literal("start").executes(PenglaiCommands::tribulationStart))
                                .then(Commands.literal("sacrifice").executes(PenglaiCommands::tribulationSacrifice)))
                        .then(Commands.literal("pool")
                                .then(Commands.literal("unseal").executes(PenglaiCommands::poolUnseal)))
                        .then(Commands.literal("bind")
                                .then(Commands.argument("saint", StringArgumentType.word())
                                        .suggests(PenglaiCommands::suggestSaints)
                                        .executes(ctx -> bindSaint(ctx, StringArgumentType.getString(ctx, "saint")))))
                        .then(Commands.literal("spawn")
                                .then(Commands.argument("entity_path", StringArgumentType.word())
                                        .suggests(PenglaiCommands::suggestEntityPaths)
                                        .executes(ctx -> spawnPenglaiEntity(ctx, StringArgumentType.getString(ctx, "entity_path")))))
        );
    }

    private static CompletableFuture<Suggestions> suggestArtIds(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(
                PenglaiArtRegistry.all().stream().map(art -> art.id().getPath()),
                builder
        );
    }

    private static CompletableFuture<Suggestions> suggestSaints(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(List.of("zhenlong", "shenliu", "none"), builder);
    }

    private static CompletableFuture<Suggestions> suggestEntityPaths(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(
                BuiltInRegistries.ENTITY_TYPE.entrySet().stream()
                        .filter(e -> Penglai.MODID.equals(e.getKey().location().getNamespace()) && e.getValue().canSummon())
                        .map(e -> e.getKey().location().getPath())
                        .sorted(),
                builder
        );
    }

    private static CompletableFuture<Suggestions> suggestTargets(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(TARGETS, builder);
    }

    private static CompletableFuture<Suggestions> suggestRiftTypes(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(List.of("unstable", "stable", "return"), builder);
    }

    private static int riftSpawn(CommandContext<CommandSourceStack> ctx, String typeKey, int stageArg) {
        CommandSourceStack source = ctx.getSource();
        SpaceRiftEntity.RiftType type = SpaceRiftEntity.RiftType.byKey(typeKey);
        if (type == null) {
            source.sendFailure(Component.translatable("command.penglai.rift.invalid_type", typeKey));
            return 0;
        }
        int stage = stageArg >= 0 ? stageArg : (type == SpaceRiftEntity.RiftType.RETURN ? 2 : 0);
        ServerLevel level = source.getLevel();
        Vec3 pos = source.getPosition();
        ServerPlayer player = source.getPlayer();
        if (player != null) {
            Vec3 look = player.getLookAngle();
            pos = player.position().add(look.x * 2.6, 0.25, look.z * 2.6);
        }
        SpaceRiftEntity rift = SpaceRiftEntity.spawnAt(level, pos, type, stage);
        BlockPos bp = rift.blockPosition();
        source.sendSuccess(() -> Component.translatable(
                "command.penglai.rift.spawned",
                rift.getName(),
                rift.getStage(),
                bp.getX() + ", " + bp.getY() + ", " + bp.getZ()
        ), true);
        return 1;
    }

    private static int riftList(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();
        BlockPos origin = BlockPos.containing(source.getPosition());
        int indexed = RiftIndexSavedData.get(level).size();
        int nearby = level.getEntitiesOfClass(
                SpaceRiftEntity.class,
                new net.minecraft.world.phys.AABB(origin).inflate(128.0)
        ).size();
        source.sendSuccess(() -> Component.translatable("command.penglai.rift.list", indexed, nearby), false);
        return 1;
    }

    private static int showInfo(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();
        BlockPos pos = BlockPos.containing(source.getPosition());
        double r = Math.hypot(pos.getX(), pos.getZ());
        String zone = PenglaiRingGeometry.getRingZone(pos.getX(), pos.getZ()).key();
        int spiritPct = (int) Math.round(PenglaiRingGeometry.getSpiritDensity(pos.getX(), pos.getZ()) * 100.0);
        ResourceLocation biomeId = level.registryAccess()
                .registryOrThrow(Registries.BIOME)
                .getKey(level.getBiome(pos).value());

        source.sendSuccess(() -> Component.translatable(
                "command.penglai.info",
                level.dimension().location().toString(),
                String.format("%.1f", r),
                zone,
                spiritPct,
                biomeId == null ? "unknown" : biomeId.toString()
        ), false);
        return 1;
    }

    private static int teleport(CommandContext<CommandSourceStack> ctx, String target) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("command.penglai.player_only"));
            return 0;
        }

        if ("overworld".equals(target)) {
            ServerLevel overworld = source.getServer().getLevel(Level.OVERWORLD);
            if (overworld == null) {
                return 0;
            }
            BlockPos spawn = overworld.getSharedSpawnPos();
            overworld.getChunk(spawn);
            int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
            movePlayer(player, overworld, spawn.getX() + 0.5, y + 1.0, spawn.getZ() + 0.5);
            source.sendSuccess(() -> Component.translatable("command.penglai.tp", target), true);
            return 1;
        }

        ServerLevel penglai = source.getServer().getLevel(PenglaiDimensions.PENGLAI_LEVEL);
        if (penglai == null) {
            source.sendFailure(Component.translatable("command.penglai.missing_dimension"));
            return 0;
        }

        int tx;
        int tz;
        switch (target) {
            case "outer" -> {
                tx = PenglaiRingGeometry.DEFAULT_SPAWN_X;
                tz = PenglaiRingGeometry.DEFAULT_SPAWN_Z;
            }
            case "inner" -> {
                tx = 1100;
                tz = 0;
            }
            case "core" -> {
                tx = 0;
                tz = 0;
            }
            case "palace" -> {
                tx = PenglaiRingGeometry.PALACE_CENTER_X;
                tz = PenglaiRingGeometry.PALACE_CENTER_Z + 12;
            }
            case "pool" -> {
                tx = PenglaiRingGeometry.POOL_CENTER_X;
                tz = PenglaiRingGeometry.POOL_CENTER_Z + 10;
            }
            case "altar" -> {
                tx = PenglaiRingGeometry.ALTAR_CENTER_X;
                tz = PenglaiRingGeometry.ALTAR_CENTER_Z + 8;
            }
            default -> {
                source.sendFailure(Component.translatable("command.penglai.unknown_target", target));
                return 0;
            }
        }

        penglai.getChunk(tx >> 4, tz >> 4);
        int y = penglai.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
        movePlayer(player, penglai, tx + 0.5, Math.max(y, PenglaiRingGeometry.SEA_LEVEL + 1) + 1.0, tz + 0.5);
        source.sendSuccess(() -> Component.translatable("command.penglai.tp", target), true);
        return 1;
    }

    private static int realmInfo(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        CultivationData data = PenglaiAttachments.get(player);
        CultivationStage stage = data.stage();
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "command.penglai.realm.info",
                Component.translatable(stage.translationKey()),
                data.stageIndex(),
                data.exp(),
                stage.requiredExp(),
                (int) Math.round(data.spiritDensity() * 100.0),
                data.breakthroughStatus().name()
        ), false);
        return 1;
    }

    private static int realmSet(CommandContext<CommandSourceStack> ctx, int stage) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        CultivationService.setStage(player, stage);
        CultivationStage s = CultivationStage.byIndex(stage);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "command.penglai.realm.set",
                Component.translatable(s.translationKey()),
                stage
        ), true);
        return 1;
    }

    private static int realmAddExp(CommandContext<CommandSourceStack> ctx, int amount) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        CultivationService.addExp(player, amount);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.realm.exp", amount), true);
        return 1;
    }

    private static int realmBreakthrough(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        CultivationService.attemptBreakthrough(player);
        return 1;
    }

    private static int realmCodex(CommandContext<CommandSourceStack> ctx, boolean learned) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        CultivationService.setAlchemyCodex(player, learned);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.realm.codex", String.valueOf(learned)), true);
        return 1;
    }

    private static int realmCooldown(CommandContext<CommandSourceStack> ctx, int slot, int ticks) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        CultivationService.setTestCooldown(player, slot, ticks);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.realm.cooldown", slot, ticks), true);
        return 1;
    }

    private static int artLearn(CommandContext<CommandSourceStack> ctx, String rawId) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        ResourceLocation id = rawId.contains(":") ? ResourceLocation.tryParse(rawId) : Penglai.id(rawId);
        Optional<AbstractPenglaiArt> artOpt = id == null ? Optional.empty() : PenglaiArtRegistry.get(id);
        if (artOpt.isEmpty()) {
            ctx.getSource().sendFailure(Component.translatable("command.penglai.art.unknown", rawId));
            return 0;
        }
        AbstractPenglaiArt art = artOpt.get();
        if (PenglaiArtRegistry.XUSHEN_SHU.equals(art.id())) {
            ArtCultivationBridge.setXushenLearned(player, true);
        } else {
            CultivationService.addLearnedArt(player, art.id());
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.art.learned", art.displayName()), true);
        return 1;
    }

    private static int artLearnAll(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        CultivationData data = PenglaiAttachments.get(player);
        for (AbstractPenglaiArt art : PenglaiArtRegistry.all()) {
            data.learnedArts().add(art.id());
        }
        data.setXushenLearned(true);
        CultivationService.sync(player, data);
        int count = PenglaiArtRegistry.size();
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.art.learned_all", count), true);
        return 1;
    }

    private static int artAwaken(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        ResourceLocation drawn = ArtExecutionHandler.awakenImmortalArt(player);
        Component name = PenglaiArtRegistry.get(drawn)
                .map(AbstractPenglaiArt::displayName)
                .orElse(Component.literal(drawn.toString()));
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.art.awakened", name), true);
        return 1;
    }

    private static int tribulationStart(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        if (!TribulationManager.startTribulation(player)) {
            ctx.getSource().sendFailure(Component.translatable("command.penglai.tribulation.cannot_start"));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.tribulation.started"), true);
        return 1;
    }

    private static int tribulationSacrifice(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        if (!TribulationManager.trySacrificeBoundSaint(player)) {
            ctx.getSource().sendFailure(Component.translatable("command.penglai.tribulation.cannot_sacrifice"));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.tribulation.sacrificed"), true);
        return 1;
    }

    private static int poolUnseal(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getLevel();
        PenglaiWorldStateSavedData.get(level).unsealPool(level.getGameTime());
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.pool.unsealed"), true);
        return 1;
    }

    private static int bindSaint(CommandContext<CommandSourceStack> ctx, String saint) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        if (!"zhenlong".equals(saint) && !"shenliu".equals(saint) && !"none".equals(saint)) {
            ctx.getSource().sendFailure(Component.translatable("command.penglai.bind.invalid", saint));
            return 0;
        }
        CultivationData data = PenglaiAttachments.get(player);
        String resolved = "none".equals(saint) ? "" : saint;
        data.setBoundSaintId(resolved);
        player.getPersistentData().putString("penglai_bound_saint_id", resolved);
        CultivationService.sync(player, data);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.penglai.bind.done", saint), true);
        return 1;
    }

    private static int spawnPenglaiEntity(CommandContext<CommandSourceStack> ctx, String entityPath) {
        CommandSourceStack source = ctx.getSource();
        ResourceLocation id = entityPath.contains(":") ? ResourceLocation.tryParse(entityPath) : Penglai.id(entityPath);
        Optional<EntityType<?>> opt = id == null ? Optional.empty() : BuiltInRegistries.ENTITY_TYPE.getOptional(id);
        if (opt.isEmpty() || !opt.get().canSummon()) {
            source.sendFailure(Component.translatable("command.penglai.spawn.unknown", entityPath));
            return 0;
        }
        ServerLevel level = source.getLevel();
        Vec3 pos = source.getPosition();
        ServerPlayer player = source.getPlayer();
        if (player != null) {
            Vec3 look = player.getLookAngle();
            pos = player.position().add(look.x * 3.0, 0.25, look.z * 3.0);
        }
        Entity entity = opt.get().create(level);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.penglai.spawn.failed", entityPath));
            return 0;
        }
        entity.moveTo(pos.x, pos.y, pos.z, player != null ? player.getYRot() + 180.0F : 0.0F, 0.0F);
        if (entity instanceof Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.COMMAND, null);
        }
        level.addFreshEntity(entity);
        BlockPos bp = entity.blockPosition();
        Entity created = entity;
        source.sendSuccess(() -> Component.translatable(
                "command.penglai.spawn.done",
                created.getDisplayName(),
                bp.getX() + ", " + bp.getY() + ", " + bp.getZ()
        ), true);
        return 1;
    }

    private static ServerPlayer requirePlayer(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            ctx.getSource().sendFailure(Component.translatable("command.penglai.player_only"));
        }
        return player;
    }

    private static void movePlayer(ServerPlayer player, ServerLevel target, double x, double y, double z) {
        DimensionTransition transition = new DimensionTransition(
                target,
                new Vec3(x, y, z),
                Vec3.ZERO,
                player.getYRot(),
                player.getXRot(),
                DimensionTransition.DO_NOTHING
        );
        player.changeDimension(transition);
    }
}
