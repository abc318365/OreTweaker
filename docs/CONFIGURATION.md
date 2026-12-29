# Configuring Ore Tweaker 3

## Moving an existing pack

1. Back up the world and `config/oretweaker`. Start the new instance once and close it.
2. Move the generated `data` directory to `backup`. Copy the whole old 3.x `data` directory into its place. Do not merge duplicate default sets. The directory is searched recursively in sorted path order.
3. Check the block IDs and tags of ported mods. NeoForge uses many common `c:` tags. Explicit `#forge:` names will still select that exact tag, which may be absent. Copy your `GENERATOR` settings. Keep both `TEMPLATES` switches false unless you intend to restore missing files. A true switch is reset after generation. Existing JSON files are preserved.
4. Use a disposable world first. In `logs/latest.log`, look for `Ore Tweaker loaded` and `Skipping`. With commands enabled, `/datapack list enabled` should include `oretweaker:generated`.
5. Reopen the world to apply JSON edits. Restart the instance after changing TOML. Only new chunks see new ore settings. Upgrading other mods or Minecraft can independently change a world.

### Shared features

Only want to disable a few ores? Start with an empty `data/` directory after moving the generated defaults to `backup/`. Store backup JSON outside `data/`. With the 3.x defaults still active, the mod also changes unrelated ores and stones.

For example, [AllTheOres 3.1.7](https://github.com/AllTheMods/AllTheOres/blob/b82085be8c8e3bc9ed3148d40514555638bac563/src/generated/resources/data/alltheores/worldgen/configured_feature/ore_tin.json) groups stone, deepslate, Nether, End and other tin targets with raw tin blocks in one configured feature. Its [Overworld modifier](https://github.com/AllTheMods/AllTheOres/blob/b82085be8c8e3bc9ed3148d40514555638bac563/src/generated/resources/data/alltheores/neoforge/biome_modifier/tin_overworld.json) adds the matching placement in the underground ores step. Using `alltheores:tin_ore` in a removal rule selects the **whole feature wherever it is installed**. Biome filters limit newly added placements only. For a single dimension, check the original mod's controls or override the relevant biome modifier in your pack. These observations come from its published data. The integration tests used a separate fixture mod.

## When a modded biome has no ore

Run `/neoforge tags minecraft:worldgen/biome query <biome_id>` in a test world with commands enabled. Check all pages for the relevant tag. A replacement rule can remove the original ore everywhere and leave a biome with no new placements if that biome is missing from the whitelist. An explicit ID and a tag can share one whitelist. A matching biome gets one placement per rule even if both selectors match.

For example, with Terralith 2.5.8, `["OVERWORLD", "terralith:deep_warm_ocean"]` adds the missing biome without changing any shared tags. This [optional preset](../examples/terralith-2.5.8/README.md) shows the exact changes. If a pack intentionally excludes the ocean, leave it out.

## Rules

Each file contains an object with one `oreConfig` array. Multiple entries may use the same ore. All entries that request replacement contribute to the removal set. Successful placements are then added in file and entry order.

| Key | Meaning |
| --- | --- |
| `ore` | Registry ID of the block to generate or remove. |
| `replace` | `true` removes matching old features in every biome before new placements. `false` adds placements alongside them. Set this explicitly. |
| `fillers` | One separate placement per filler. Use `minecraft:stone` for a single block, `#minecraft:base_stone_overworld` for a tag, or a legacy bare tag such as `STONE_ORE_REPLACEABLES`. |
| `distribution` | `UNIFORM` picks heights evenly. `TRIANGLE` concentrates near the middle. `NONE` omits the height placement step. |
| `minY`, `maxY` | Absolute endpoints for the origin of each placement. Either can be −1. Both at −1 mark a disabled entry. |
| `maxVeinSize` | Vanilla size parameter from 1 to 64. Shapes can produce fewer blocks than this value. |
| `spawnRate` | Above 0 through 256. Values at least 1 use the integer part as the attempt count. Below 1 the reciprocal is truncated for vanilla's one-in-N rarity filter. A value of 0.25 means one attempt every four chunks on average. |
| `discardChanceOnAirExposure` | Probability from 0 to 1 of discarding an exposed ore position. |
| `biomeFilters` | Optional object containing `biomeWhitelist` and `biomeBlacklist` arrays. A nonempty whitelist takes precedence. Empty lists allow all biomes. These lists restrict new placements only. |

To remove a feature without adding another, use the [disable template](../README.md#disable-a-duplicate-ore). The 3.x sentinels `spawnRate = -1`, `maxVeinSize = -1` or both heights at −1 suppress new placements. For legacy removal-only examples, omitted `replace` defaults to true. For active entries it defaults to false.

### Example with a custom filler

```json
{
  "oreConfig": [
    {
      "ore": "minecraft:diamond_ore",
      "fillers": ["minecraft:end_stone"],
      "distribution": "UNIFORM",
      "minY": 24,
      "maxY": 64,
      "maxVeinSize": 5,
      "spawnRate": 0.25,
      "discardChanceOnAirExposure": 0.5,
      "biomeFilters": {
        "biomeWhitelist": ["#minecraft:is_end"],
        "biomeBlacklist": []
      },
      "replace": false
    }
  ]
}
```

This adds an End placement while keeping the existing Overworld diamond features. An explicit End stone filler never adds a deepslate target.

## Tags, variants and limits

- A selector such as `minecraft:plains` matches one biome. A leading `#` selects a biome tag, including tags from external data packs. Missing tags match nothing. Check tag membership before setting `replace` on a filtered rule.
- Names like `OVERWORLD`, `MOUNTAIN` and `FOREST` use the former Forge biome dictionary conventions. For the original vanilla biomes the port accounts for classification changes in modern tags. Added biomes follow modern membership. For example, `MOUNTAIN` uses `#c:is_mountain` plus the old savanna plateau and wooded badlands membership. `WATER` uses `#c:is_aquatic`. `DENSE` and `SPARSE` map to vegetation tags. For exact control use an explicit tag or ID.
- `auto_generate_deepslate_variants` looks for a registered `deepslate_<ore>` in the same namespace only when using the stone ore replaceables tag. Use explicit entries for other pairs.
- `disable_large_veins` disables vanilla noise-based giant copper and iron veins. Standard ore placements remain controlled by JSON. The switch leaves the stored world generator settings intact.
- Removal covers normal and scattered ore features in the underground ores and underground decoration steps. A match removes the enclosing placed feature, including other targets. Custom features or later generation phases may require the source mod's controls.
- Use strict JSON. Syntax errors and invalid rule structures skip the whole file. An unavailable block or an invalid resource ID skips that entry before removal. The log names the source file and, where available, the zero-based entry index. A missing tag can be valid data and may simply produce no placement.
