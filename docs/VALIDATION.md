# Validation and reproduction

Use a disposable profile. The [fixtures](../verification/) deliberately include exaggerated rates and non-ore marker blocks to expose generation mistakes. Keep them outside normal modpacks.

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
