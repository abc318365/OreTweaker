# Verification on Minecraft 1.21.1

## Command inspection

The **community.3** JAR was built against NeoForge 21.1.269 with Java 21. A separate **21.1.122** development client loaded it from `mods/` with Terralith 2.5.8 and the [foreign ore fixtures](../verification/foreign-ores/data). The commands were entered through in-game chat. The integrated server loaded 40 placements and 23 replacement targets at both entries. No marker rules from the earlier ocean comparison were present.

1. In the Overworld with the 22 stock files, run `/oretweaker coverage minecraft:iron_ore`. The only unmatched biome was `terralith:deep_warm_ocean`. Pass that ID to `/oretweaker inspect minecraft:iron_ore terralith:deep_warm_ocean`. The command suggested checking `biomeWhitelist`.
2. Return to the title screen, install the [13 preset files](../examples/terralith-2.5.8/data) over the defaults, reopen the same world and repeat those two queries.

| Iron query | Stock | With preset |
| --- | ---: | ---: |
| Possible Overworld biomes with a match | 147 / 148 | 148 / 148 |
| Matching deep warm ocean placements | 0 | 3 |
| Vanilla and common Overworld tags for that biome | Both absent | Both absent |
| Whitelist hint | Shown | Absent |

The three iron placements each also targeted deepslate iron. The command exposed the shared brown concrete target when inspecting the fixture's deep tin in plains, and found the separate scattered magenta concrete placement. Page 999 produced a last-page message. File digests for all 22 rules and the TOML were unchanged by the commands in each profile. These checks measure rules. The separate community.2 test below counted actual blocks.

A test mod queried Brigadier's `canUse` predicate on synthetic command sources. Levels 0 and 1 were denied, 2 and 4 were allowed. This does not test permissions on a public server. The offline client had no external game assets. A local language definition and font subset enabled the visual Simplified Chinese check. All translated messages came from the preview JAR. The external font and test resources are excluded from it.

The initial candidate also exercised English fallback, implicit biome lookup in brushland (three diamond features), and the second page for emerald (23 of 148 covered, 125 missing, page 2 of 21). Nine targeted tests passed on that candidate. Only the command class and Chinese messages changed afterward to improve wording and add the hint. The changed message test passed again and the final JAR produced the Chinese results above. Earlier world generation and migration runs were not repeated.

A separate static comparison with an installed 21.1.269 dedicated runtime found no unresolved referenced methods or fields in the inspected libraries and one matching large-vein injection target. The JetBrains `Nullable` annotation was absent from that library list. Static inspection cannot verify loader behavior, networking, startup or saving on a dedicated server.

## Terralith 2.5.8

The **community.2** JAR was built with Java 21 and NeoForge 21.1.269. A separate development client on **21.1.122** loaded it from `mods/` with [Terralith 2.5.8](https://modrinth.com/datapack/terralith/version/MuJMtPGQ) and a read-only [test observer](../verification/terralith/Verification.java). The client ran offline with the same external asset limitations as the earlier session. No Terralith data is bundled here. The 22 default rule files matched community.1 byte for byte.

[Issue #93](https://github.com/EwyBoy/OreTweaker/issues/93) describes the need to maintain long whitelists manually. On this installation, both the vanilla and common Overworld tags covered **94 of 95** Terralith biomes. They missed `terralith:deep_warm_ocean`. The command `/execute if biome 7066 18 -462 terralith:deep_warm_ocean` succeeded. Both `/execute unless biome 7066 18 -462 #minecraft:is_overworld` and the equivalent check for `#c:is_overworld` succeeded there too. One extra ID is sufficient alongside `OVERWORLD` in this version.

### Method

1. Use fresh worlds with seed `314159265`, commands enabled and default terrain. Apply the stock rules plus the same [three marker rules](../verification/terralith/tag-probes.json) in both. These markers belong only in disposable test worlds. Change the first gold whitelist to `["#minecraft:is_badlands"]` in **both** worlds to isolate the ocean change. Leave all generator switches and numeric settings at defaults.
2. In the second world use the [13 preset files](../examples/terralith-2.5.8/data). Relative to step 1 this adds one ocean ID to 24 Overworld whitelists. Both runs loaded 43 placements and 23 replacements.
3. In each world use `/forceload add 6976 -512 7103 -385`. Save and quit. Inspect full chunks X 436 through 443 and Z −32 through −25. Count regular and deepslate ore blocks. Each 4 × 4 × 4 stored biome cell must have all 26 neighbors in the same biome inside the sample to count as interior. That excludes uncertain edges from Minecraft's block-level biome lookup. It cannot determine the origin of a vein.
4. The first world also sampled 64 origin chunks and 16 chunks around a modded badlands biome. It used the commands `/forceload add -64 -64 63 63` and `/forceload add 5792 1248 5855 1311`.

### Findings

The observer measured 14 feature selections per registered Terralith biome. In the first world all 1,330 comparisons agreed with tag membership. In the second, the observer still used the **original tag-only expectation**. Its nine differences were the three diamond placements, three iron placements, two ordinary gold placements and one ordinary copper placement, each increasing from 94 biomes to 95. The five controls retained their original totals. The explicit Overworld whitelist covered 94, its inverse covered one, the mountain rules covered 14 each, and the first gold rule covered six.

The biome identifier grids matched across the two 64-chunk samples. Of the 32,138 deep warm ocean cells, 23,524 were interior and 4,141 of those were below Y 32.

| Ore blocks in interior cells | Without ocean ID | With ocean ID |
| --- | ---: | ---: |
| Coal | 0 | 170 |
| Copper | 99 | 430 |
| Diamond | 0 | 69 |
| Emerald | 0 | 0 |
| Gold | 0 | 286 |
| Iron | 0 | 706 |
| Lapis | 0 | 309 |
| Redstone | 0 | 128 |
| **Total** | **99** | **2,098** |

These are fixed samples, not predictions of global ore rates. The origin sample contained 3,538 blue whitelist markers and no red markers in Terralith cells. Near the canyon the tag check failed at the exact point returned by `/locate biome`. F3 identified an adjacent volcanic biome. At `5814 150 1274` the game confirmed both the canyon biome and the badlands tag. Eight gold ore blocks at Y 40 or higher lay in canyon cells, all near the edge. This sample confirms feature selection for the tag but gives no reliable measure of bonus gold yield. Other Terralith releases and complete modpacks were not tested.

## Earlier coverage on NeoForge 21.1.269

The following results are for **community.1**. All 59 Java class files in community.2 are identical. Only the manifest version and the NeoForge dependency range changed. The build reused this evidence without repeating the unit suite or the earlier worlds.

The mod was built with Java 21 and NeoForge 21.1.269. Gradle ran 75 tests, with zero skipped or failed. One test checks 37 dictionary names across 61 original vanilla biomes. Its 2,257 pairs include all 235 positive memberships. It separately checks the unmodified meaning of explicit tags.

## Client setup

A separate ModDevGradle project contained a small test mod and the [fixture data](../verification/foreign-ores/data). The only Ore Tweaker code was the unmodified [community.1 JAR](https://github.com/abc318365/OreTweaker/blob/fc7c3aede6eddebe9815f635fcd15a33efae27a3/docs/PREVIEW.md) installed in `run/client/mods/`. The test mod registered `oreport_test:tin_ore`, `oreport_test:deepslate_tin_ore` and `oreport_test:silver_ore`. Its two standard features used brown and magenta concrete as visible targets in different underground decoration steps. This avoids needing another mod's artwork, ore distribution or license.

The client ran offline on a virtual display with an empty external asset index. There were missing icon, sound and authentication warnings. From the title screen, creation, entry, commands, exit, reopening and conversion of a disposable save were exercised in the same client session. The integrated server enabled `oretweaker:generated`. Neither a regular dedicated server nor a logged-in launcher or online multiplayer was tested.

## World generation

Use seed `314159265` and normal terrain. The origin sample covers chunks −4 through 3 on both axes in each dimension. The command `/execute in minecraft:overworld run forceload add -64 -64 63 63` selects that area. Use `minecraft:the_nether` and `minecraft:the_end` for the other dimensions. After saving and exiting, the Anvil samples contained 64 full chunks per dimension. Generating many chunks at once caused transient server tick warnings on the test machine. These runs do not benchmark performance.

- **Defaults.** First launch created 22 active files and 32 templates identical byte for byte to 3.4.1. The two one-shot switches were false on disk. There were 40 placements and 23 replacement targets.
- **Custom.** Move all defaults outside `data/`. Install [extended.json](../verification/extended.json), [disable-foreign.json](../verification/disable-foreign.json) and [extra-ores.json](../verification/extra-ores.json). Use `auto_generate_deepslate_variants = true` and `disable_large_veins = true`. Add a test file containing a valid copper removal followed by an empty object. The log skipped that entire file, an unavailable filler and an optional missing ore. Seventeen placements and seven replacement targets remained.

| Sampled blocks | Defaults | Custom |
| --- | ---: | ---: |
| Overworld, external normal feature | 7,628 | 0 |
| Overworld, external scattered feature | 3,733 | 0 |
| Overworld, ordinary and deep diamond combined | 1,149 | 0 |
| Overworld, raw iron blocks | 34 | 0 |
| Overworld, ordinary and deep copper | 6,438 / 1,707 | 5,764 / 1,249 |
| Overworld, external block and biome tag marker | 0 | 10,660 |
| Overworld, yellow marker with −1 minimum height | 0 | 8,394 |
| Overworld, blue whitelist and red blacklist | 0 / 0 | 12,347 / 0 |
| Overworld, normal and deep test tin | 0 / 0 | 7,734 / 12,627 |
| Overworld, test silver with no deep variant | 0 | 14,541 |
| Nether, ancient debris and cyan marker | 32 / 0 | 0 / 2,231 |
| End, diamond in End stone | 0 | 23,334 |

Silver occurred at Y 24 through 39. No silver appeared in the separate deep-only test range. Both profiles changed multiple rules, so the counts describe the complete profiles. For an isolated missing-variant comparison on earlier versions, see the [Forge validation record](https://github.com/abc318365/OreTweaker/blob/64fa1bed9b2064c8698c6f07e5766a0517f6b680/docs/VALIDATION.md).

In the second End sample, chunks 252 through 259 on both axes, the 5,707 diamond blocks had exactly the same position digest as the original 1.18.2 run and the 1.20.1 port. This is a comparison of the End stone rule at fixed coordinates. Other terrain and placements can change across game versions.

## Reopening and migration

After returning to the title screen, the custom profile changed the yellow marker to pink and disabled automatic deep variants. Reopening preserved all tracked ore and marker positions in the original 192 sampled chunks. In 64 fresh Overworld chunks at 252 through 259, 7,724 pink markers and 8,203 normal test tin blocks appeared. There were no yellow markers, deep tin or deep gold blocks there.

A separate copy of a Forge 1.20.1 test world was opened using **Create Backup and Load** with [legacy.json](../verification/legacy.json). The same 192 chunks at 252 through 259 transitioned from data version 3465 to 3955. Selected ore and marker counts, height bounds and position digests stayed identical. Minecraft warned about missing old pack names `mod:forge` and `mod:oretweaker`, changed mod versions and ignored Forge gravity and step height attributes. This check covers block placement only. It does not establish entity, inventory, structure or other mod compatibility. Always use a copy when changing loaders.
