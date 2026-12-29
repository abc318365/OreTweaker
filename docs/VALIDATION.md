# Verification on Minecraft 1.21.1

## Legacy filter migration

Forge 1.20.1 community.3 and NeoForge 1.21.1 community.5 include the same parser change and [optional 1.16.5 converter](MIGRATING-1165.md). Previous JARs (Forge community.2, NeoForge community.4) accepted a synthetic 3.x file containing a top-level `biomeWhitelist` in one entry and singular `biomeFilter` in another. Both entries read back with empty filters. They could place outside the requested biomes. The new previews skip that file, name the first misplaced key and keep unrelated valid files.

Run `python3 -I verification/test_migrate_1165.py` for the six offline converter tests. Each preview also passed 43 `JSONHandlerTest` cases including misplaced filters, removal-only examples, unrelated pack metadata and file isolation. The [73-file 3.x sample](CHECKING-PACKS.md#migration-sample) still parsed all 122 entries. This was a focused parser run.

| Public 1.16.5 data directory | Files | Entries | Accepted by prior JAR without conversion | Accepted after conversion | Removal-only |
| --- | ---: | ---: | ---: | ---: | ---: |
| [Create Above and Beyond](https://github.com/simibubi/Above-and-Beyond/tree/f551e984ee2a11c20b9aa3d10b670d4589fa34b2/config/oretweaker/data) | 21 | 21 | 9 | 21 | 9 |
| [EMCWorld](https://github.com/BiggestXuan/EMCWorld/tree/d0e295b8c0b8c8657ddcf9e5f72aec414fa65220/config/oretweaker/data) | 19 | 23 | 0 | 23 | 0 |

The input was limited to the pinned JSON files. The unconverted active files lacked `fillers`. Both new JARs returned the expected ore, removal flag, active state, exact filler, height bounds, distribution, size, rate, air exposure and both filter lists for all 44 drafts. The three restricted entries kept one explicit moon biome ID and two mountain filters. This does not verify those biomes or mods on current versions. No third-party pack or configuration is bundled.

### In-game sample

1. Use the [converter](MIGRATING-1165.md) on [the synthetic data folder](../verification/migration-1165/data/). It sets the old exclusive upper bound to 73, sizes to 1 or 2 and an `END` whitelist. Extract `data/markers.json` into an otherwise empty test data directory. Also add the deliberately invalid [mixed.json](../verification/migration-1165/invalid/mixed.json). Never use these fixtures in a regular world.
2. Use the same settings, seed, command and End grid as the [high-count comparison](#high-count-placements). Check the log for `mixed.json oreConfig[1]: Misplaced biomeWhitelist`. The file contains a valid first entry for black and an invalid second entry for red. Expect three accepted placements and three replacement IDs from the other file.
3. The two distribution JARs each ran from `mods/` in a separate development client using its integrated server (Forge 47.4.32 and NeoForge 21.1.269). In each saved 16-chunk End grid, black and red were both absent. Yellow, magenta and lime counts were 1,038, 539 and 539. The per-color position hashes matched the 1.18.2 reference below. The hash input is the sorted list of absolute (x, y, z) coordinates as signed big-endian 32-bit integers.
4. With the independent test mod adding an Overworld scattered magenta feature, the earlier `replace: false` sample and the converted `replace: true` sample gave the following counts in 16 full Overworld chunks at X and Z from -2 to 1. The control uses a separate brown ore placement.

| Client | Magenta before | Magenta after | Brown before | Brown after |
| --- | ---: | ---: | ---: | ---: |
| Forge | 884 | 0 | 1,818 | 1,818 |
| NeoForge | 893 | 0 | 1,744 | 1,747 |

The NeoForge command reported zero magenta placements in `minecraft:plains` and one in `minecraft:end_highlands`. The samples document removal and continued control generation. Other positions and yields can change. The 1.16.5 height calculation was checked against the original implementation. No 1.16.5 world, complete modpack, dedicated server or network session was run for this comparison.

## High-count placements

A published [DeceasedCraft rule](https://github.com/TqLxQuanZ/DeceasedCraft/blob/ff675e9524c0aef371e2c9e8e0735f6b6d269dde/config/oretweaker/data/abyss/magma_block.json) uses 500 attempts. The [original generator](https://github.com/EwyBoy/OreTweaker/blob/186d3e1ad83ba53e58f65b826e4d7772b3abefed/src/main/java/com/ewyboy/oretweaker/tweaking/construction/OreReconstruction.java#L263-L277) constructed modifiers directly. Earlier previews rejected the entire file because the modern `minecraft:count` codec accepts at most 256. The [offline parser check](CHECKING-PACKS.md) reproduces that failure without loading the pack.

For larger integer counts the port now uses the vanilla `minecraft:noise_threshold_count` modifier with **the same value in both branches**. Either outcome therefore repeats the same origin the specified number of times. Its threshold calculation uses biome noise and takes no draws from the placement random stream. Using one modifier on one placement also avoids introducing another placed feature and shifting subsequent feature seeds. Rates below 1 still use the original reciprocal rarity filter. Counts up to 256 still use the ordinary count modifier. The 1,024 ceiling is a precaution in these previews, independent of the vanilla threshold codec.

### Controlled sample

1. Create a disposable instance with only [high-count.json](../verification/high-count.json) in `config/oretweaker/data/`. Remove the stock rules and turn off both template switches, automatic deepslate and the giant vein disable switch. Never install this fixture in a regular world. These markers are deliberately dense.
2. Create a new world with commands, normal terrain and seed `314159265`. Confirm with `/seed`. Run `/execute in minecraft:the_end run forceload add 4032 4032 4095 4095`. Wait for generation, save and quit.
3. Compare marker positions in the 16 full End chunks with both X and Z in 252 through 255. Read the Anvil section palettes, expand each packed block index in Y, Z, X order and compare the absolute coordinate sets for each color. The rules use End stone, uniform height 24 through 72 and vein size 3. The 256-attempt control follows the two larger rules.

The comparison used the 1.18.2 original sources on Forge 40.2.2 and the distribution JARs installed from `mods/` for Forge 47.4.32 (community.2) and NeoForge 21.1.269 (community.4). All three clients used integrated servers. The other mod in each modern test instance registers test features only in the Overworld.

| Marker | Attempts | Blocks per sample | Y range | Different positions on 1.20.1 | Different positions on 1.21.1 |
| --- | ---: | ---: | ---: | ---: | ---: |
| Yellow | 500 | 1,038 | 22–59 | 0 | 0 |
| Magenta | 257 | 539 | 22–59 | 0 | 0 |
| Lime | 256 | 539 | 22–58 | 0 | 0 |

All 2,116 marker positions matched separately by color. The same number of magenta and lime blocks appeared at different locations. To verify the result against a single world, sort each color's absolute integer `(x,y,z)` tuples lexicographically and stream their big-endian signed 32-bit components into SHA-256 in that order.

```text
38c33bff2a982750533e30cc42f8ad404723a8a15d175653a884fcf809529f7d  yellow_concrete
970009dd632552c0d75921aace1d3d7e20f80ec18684cbe649378c717ffffb85  magenta_concrete
00c21366bf7c2c44382f2b74e0041282c04468da9d60192fcca6ea9302164022  lime_concrete
```

The Forge debug log showed both high counts in the two branches of each threshold modifier and a regular count of 256 for lime. The NeoForge client reported one placement for the 500-attempt rule via `/oretweaker inspect minecraft:yellow_concrete minecraft:end_highlands`. In a development client with an INFO log threshold, turning on the mod's debug setting alone may leave the detailed placement JSON hidden.

Each modern build passed 12 focused parser cases, including both sides of the original 256 limit and the new upper limit. A static check against the corresponding installed dedicated libraries found no missing field or method references. Each library list lacked a compile-time nullable annotation. No dedicated server started for this comparison. The old client's first launch logged a duplicate `maxThreads` entry during Forge's own configuration setup. It continued through world creation, generation and save. The client runs used offline development environments with no external asset downloads. The measurements are confined to this sample. They cannot guarantee unchanged terrain or performance elsewhere.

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
