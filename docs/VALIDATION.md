# Validation and reproduction

Use a disposable profile. The [fixtures](../verification/) deliberately include exaggerated rates and non-ore marker blocks to expose generation mistakes. Keep them outside normal modpacks.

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

## Recorded behavior during the port

The reference was the unmodified mod source at [1.18.2-3.4.1](https://github.com/EwyBoy/OreTweaker/commit/186d3e1ad83ba53e58f65b826e4d7772b3abefed) with Forge 40.2.2. Initial port runs used Forge 47.4.32. The clients were ForgeGradle development clients, running offline on a virtual display. Both entered single-player worlds with their integrated servers. The comparison used seed `314159265`, default world type and 8 × 8 full chunks per sampled dimension. Exact counts can vary with the generation order. Compare the conditions and the affected blocks.

| Scenario | Reference | Observed on 1.20.1 |
| --- | --- | --- |
| First launch | 22 active JSON files, 32 templates | All 54 byte-identical to 3.4.1 |
| End stone as the only diamond filler | 32,738 deepslate diamonds in the Overworld | Zero Overworld diamond blocks of either ore type |
| Same rule in the End | 5,707 diamond ore blocks | Same count and positions |
| Yellow marker with `minY=-1` | 0 | 8,005 |
| Blue whitelist with `#minecraft:is_overworld` | 0 | 12,971 |
| Red blacklist with that tag | 13,511 | 0 |
| Missing deep variant, automatic pairing on versus off | 39,508 deepslate and 3,419 tuff positions became air | Zero deepslate or tuff positions became air |
| Change rules and reopen | The original requires restarting the client | Sampled ore and marker positions were unchanged across 192 existing chunks |
| Upgrade a copy of the reference save | Data version 2975 | Data version 3465, matching ore and marker positions for 192 existing chunks |

These observations come from successive development builds. Other terrain and decoration changed between some samples. In the 1.20.1 air comparison, 13 of 786,432 underground positions differed by block ID. Three plants or dripstone positions became air. No measured deep stone was lost to air. During the save upgrade Forge warned about old vanilla biome and point-of-interest mappings. The result does not guarantee compatibility with other saves.

## Reproduce a specific scenario

1. **Defaults and upgrades.** Let each instance write its defaults. Start a world and enable commands, enter spectator mode, travel to X=Z=0 in each of the Overworld, Nether and End, and save. Inspect chunks −4 through 3 on both axes. Keep a copy of the 1.18.2 save before opening it on 1.20.1.
2. **Legacy rules.** Move all JSON out of `config/oretweaker/data`. Put only [legacy.json](../verification/legacy.json) there. Keep automatic deep variants on and giant veins enabled. Reopen the save. Visit X=Z=4096 in all three dimensions and inspect chunks 252 through 259. The yellow and blue markers should appear in the Overworld, red should be absent, cyan should appear in the Nether, and new diamond placements should be confined to End stone.
3. **Missing variants.** Use only [air.json](../verification/air.json) in two fresh worlds with the same seed. Toggle `auto_generate_deepslate_variants` between the two launches. Inspect Y=−64 through −17 over the origin sample. Compare deepslate and tuff positions that turned into air. The deliberately nonexistent deep variant should have no effect.
4. **Cross-mod rules.** The [foreign-ores data pack](../verification/foreign-ores/) contributes two independent Forge ADD features and separate biome and block tags. Enable it in a test world using the Data Packs screen, or supply its data as the resources of another test mod. Use [extended.json](../verification/extended.json) alone in the mod's data directory. Brown and magenta concrete should appear. The orange marker requires both external tags. The green marker references an absent biome tag and should be absent. The missing optional copper filler should log a diagnostic while leaving copper intact. Add [disable-foreign.json](../verification/disable-foreign.json) alongside the extended file, reopen and sample fresh chunks. Both external markers should disappear while orange remains.
5. **Error isolation.** Add a separate JSON file containing `{"oreConfig":[{"ore":"minecraft:copper_ore","minY":-1,"maxY":-1},{}]}`. The earlier development snapshot crashed at Create World. The corrected behavior is to identify entry 1, skip the entire file, keep copper generation and continue processing valid files.
6. **Giant veins.** The sample at the origin with the default seed above includes raw iron blocks. Repeat in a fresh world with `disable_large_veins=true`. Normal iron ore should remain. Raw iron blocks from the noise veins should be absent.

## Scope

These tests cover offline client startup, integrated server generation and disk saves. They do not verify an ordinary dedicated server, online multiplayer, every custom modded generator or a full modpack upgrade. Initial dedicated startup stopped at the Minecraft EULA prompt. No successful dedicated boot is claimed. Missing launcher icons, external sounds and public authentication services in a development environment are outside this mod's functionality.
