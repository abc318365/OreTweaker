package com.ewyboy.oretweaker.tweaking.construction;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;

/** Operator diagnostics. Never reload packs, evaluate placements or edit chunks. */
public final class OreCommands {
    private static final int MAX_PLACEMENTS = 8;
    private static final int MAX_TARGETS = 10;

    private OreCommands() {}

    public static void register(RegisterCommandsEvent event) {
        var build = event.getBuildContext();
        event.getDispatcher().register(Commands.literal("oretweaker")
                .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("inspect")
                        .then(Commands.argument("block", ResourceArgument.resource(build, Registries.BLOCK))
                                .executes(ctx -> inspect(ctx, ctx.getSource().getLevel()
                                        .getBiome(BlockPos.containing(ctx.getSource().getPosition()))))
                                .then(Commands.argument("biome", ResourceArgument.resource(build, Registries.BIOME))
                                        .executes(ctx -> inspect(ctx,
                                                ResourceArgument.getResource(ctx, "biome", Registries.BIOME))))))
                .then(Commands.literal("coverage")
                        .then(Commands.argument("block", ResourceArgument.resource(build, Registries.BLOCK))
                                .executes(ctx -> coverage(ctx, 1))
                                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                        .executes(ctx -> coverage(ctx, IntegerArgumentType.getInteger(ctx, "page")))))));
    }

    private static ResourceLocation block(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        return ResourceArgument.getResource(ctx, "block", Registries.BLOCK).key().location();
    }

    private static MutableComponent message(String key, String fallback, Object... args) {
        return Component.translatableWithFallback("commands.oretweaker." + key, fallback, args);
    }

    private static void reply(CommandSourceStack source, Component line) {
        source.sendSuccess(() -> line, false);
    }

    private static Component scope() {
        return message("scope", "Standard underground placements only. Custom generators, giant veins and existing blocks are excluded.")
                .withStyle(ChatFormatting.GRAY);
    }

    private static Component membership(boolean member) {
        return member ? message("yes", "yes").withStyle(ChatFormatting.GREEN)
                      : message("no", "no").withStyle(ChatFormatting.YELLOW);
    }

    private static int inspect(CommandContext<CommandSourceStack> ctx, Holder<Biome> biome) throws CommandSyntaxException {
        var source = ctx.getSource();
        ResourceLocation id = block(ctx);
        var inspection = new OreInspection(id);
        var placements = inspection.placements(biome).toList();
        reply(source, message("inspect", "Matching placements for %s in %s · %s",
                id.toString(), OreInspection.name(biome), placements.size()).withStyle(ChatFormatting.AQUA));
        boolean common = biome.is(Tags.Biomes.IS_OVERWORLD);
        reply(source, message("tags", "#minecraft:is_overworld %s · #c:is_overworld %s",
                membership(biome.is(BiomeTags.IS_OVERWORLD)), membership(common)));
        var level = source.getLevel();
        if (placements.isEmpty() && !common && Level.OVERWORLD.equals(level.dimension())
                && level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().contains(biome)) {
            reply(source, message("untagged", "OVERWORLD skips this biome. Check its ID in biomeWhitelist.")
                    .withStyle(ChatFormatting.YELLOW));
        }
        for (var holder : placements.stream().limit(MAX_PLACEMENTS).toList()) {
            List<String> other = inspection.otherTargets(holder.value());
            var line = Component.literal("• " + OreInspection.name(holder));
            if (!other.isEmpty()) {
                String shown = String.join(", ", other.subList(0, Math.min(MAX_TARGETS, other.size())));
                line.append(message("shared", " · also targets %s", shown).withStyle(ChatFormatting.YELLOW));
                if (other.size() > MAX_TARGETS) line.append(message("more", " (+%s more)", other.size() - MAX_TARGETS));
            }
            reply(source, line);
        }
        if (placements.size() > MAX_PLACEMENTS) {
            reply(source, message("more", " (+%s more)", placements.size() - MAX_PLACEMENTS));
        }
        reply(source, scope());
        return placements.size();
    }

    private static int coverage(CommandContext<CommandSourceStack> ctx, int page) throws CommandSyntaxException {
        var source = ctx.getSource();
        ResourceLocation id = block(ctx);
        var level = source.getLevel();
        var biomes = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
        var report = new OreInspection(id).coverage(biomes);
        if (page > report.pages()) {
            source.sendFailure(message("bad_page", "Page out of range. The last page is %s.", report.pages()));
            return 0;
        }
        reply(source, message("coverage", "%s in %s · matching placements in %s of %s possible biomes",
                id.toString(), level.dimension().location().toString(), report.covered(), report.total())
                .withStyle(ChatFormatting.AQUA));
        if (!report.missing().isEmpty()) {
            reply(source, message("missing", "Unmatched biomes · %s total · page %s/%s",
                    report.missing().size(), page, report.pages()).withStyle(ChatFormatting.YELLOW));
            reply(source, Component.literal(String.join(", ", report.page(page))));
        }
        reply(source, scope());
        return report.covered();
    }
}
