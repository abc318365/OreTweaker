package check;

import com.mojang.logging.LogUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/** Read-only probe of resolved biome tags and placed features. Contains no mod dependency. */
@Mod("oreport_test")
public final class Verification {
    public Verification() {
        NeoForge.EVENT_BUS.addListener(this::inspect);
    }

    private static boolean tagged(Holder<Biome> biome, String id) {
        return biome.is(TagKey.create(Registries.BIOME, ResourceLocation.parse(id)));
    }

    private void inspect(ServerStartedEvent event) {
        var biomes = event.getServer().registryAccess().registryOrThrow(Registries.BIOME);
        Map<String,Integer> totals = new TreeMap<>();
        for (var biome : biomes.holders().toList()) {
            if (!biome.key().location().getNamespace().equals("terralith")) continue;
            totals.merge("biomes", 1, Integer::sum);
            Map<String,Integer> actual = new HashMap<>();
            for (var stage : biome.value().getGenerationSettings().features()) {
                for (var feature : stage) {
                    feature.unwrapKey().ifPresent(key -> {
                        var id = key.location();
                        String prefix = "generated/minecraft/";
                        if (id.getNamespace().equals("oretweaker") && id.getPath().startsWith(prefix)) {
                            actual.merge(id.getPath().substring(prefix.length()), 1, Integer::sum);
                        }
                    });
                }
            }
            boolean overworld = tagged(biome, "minecraft:is_overworld");
            boolean common = tagged(biome, "c:is_overworld");
            boolean mountain = tagged(biome, "c:is_mountain");
            boolean vanillaMountain = tagged(biome, "minecraft:is_mountain");
            boolean badlands = tagged(biome, "minecraft:is_badlands");
            compare(totals, actual, "blue_concrete/1", overworld);
            compare(totals, actual, "red_concrete/1", !overworld);
            compare(totals, actual, "orange_concrete/1", vanillaMountain);
            compare(totals, actual, "emerald_ore/1", mountain);
            compare(totals, actual, "gold_ore/1", badlands);
            for (int i = 1; i <= 3; i++) {
                compare(totals, actual, "diamond_ore/" + i, common);
                compare(totals, actual, "iron_ore/" + i, common);
            }
            compare(totals, actual, "copper_ore/1", common);
            compare(totals, actual, "gold_ore/2", common);
            compare(totals, actual, "gold_ore/3", common);
        }
        LogUtils.getLogger().info("ORE_BIOME_AUDIT {}", totals);
    }

    private static void compare(Map<String,Integer> totals, Map<String,Integer> actual, String id, boolean expected) {
        int count = actual.getOrDefault(id, 0);
        totals.merge(id, count, Integer::sum);
        totals.merge("comparisons", 1, Integer::sum);
        totals.merge("mismatches", count == (expected ? 1 : 0) ? 0 : 1, Integer::sum);
    }
}
