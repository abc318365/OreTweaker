# 3.5.0-community.3 · Single-player preview

[Download OreTweaker-1.20.1-3.5.0-community.3.jar](https://raw.githubusercontent.com/abc318365/OreTweaker/refs/heads/preview/forge-1.20.1/preview/OreTweaker-1.20.1-3.5.0-community.3.jar) from the `preview/forge-1.20.1` distribution branch. This community build is intended for **Minecraft Java 1.20.1 single-player testing on Forge**. Dedicated servers, online multiplayer, arbitrary modpack upgrades and ordinary launcher profiles have not been verified. Make a backup first.

| File | SHA-256 |
| --- | --- |
| `OreTweaker-1.20.1-3.5.0-community.3.jar` | `aa7b637136860a2811c230820595dc070d1d5ce24b5d4601019547958de39070` |

Use `sha256sum` on Linux, `shasum -a 256` on macOS or `Get-FileHash -Algorithm SHA256` on Windows. Compare the digest before putting the JAR in an isolated instance.

**3.5.0-community.3** catches misplaced biome whitelist and blacklist fields. Inspect your pack with the [same parser](CHECKING-PACKS.md) before generating new chunks. An invalid file is skipped in full. The [1.16.5 conversion tool](MIGRATING-1165.md) is optional and independent of the game. The distribution JAR ran in a Forge 47.4.32 development client using Java 17. See the [new comparison](VALIDATION.md#legacy-filter-migration).

[3.5.0-community.2](https://github.com/abc318365/OreTweaker/tree/acdaacffd5de3b433993f2c58996733f4042d41f) restored support for legacy rules above 256 attempts. Before updating, check whether you had split those rules into smaller ones. Old files that were skipped can now take effect. See the [offline check](CHECKING-PACKS.md) and [comparison with 1.18.2](VALIDATION.md#high-count-placements). This JAR ran in a Forge 47.4.32 development client with Java 17. Prior testing on 47.2.0 used earlier JARs.

## Earlier preview

The following measurements are for [community.1](https://github.com/abc318365/OreTweaker/tree/64fa1bed9b2064c8698c6f07e5766a0517f6b680).

The Java 17 build passed all 65 unit tests with no skips. A separate ForgeGradle test project used the SRG mapping channel so the unmodified, distributable JAR could be loaded directly from `mods/`. This project had no Ore Tweaker source classes and no extra Mixin launch argument. Forge discovered the JAR and its manifest. The debug log confirmed that the common Mixin was applied to `OreVeinifier`. A test mod supplied the [independent feature and tag data](../verification/foreign-ores/data).

Both clients opened Create World, started the integrated server, joined, confirmed the same seed and data packs, and saved normally. The sample was 64 fully generated Overworld chunks at the origin using seed `314159265`. The two profiles intentionally exercised different switches. The counts describe these profiles only.

| Observation | Forge 47.2.0 | Forge 47.4.32 |
| --- | ---: | ---: |
| Auto deepslate variants | off | on |
| Disable giant veins | false | true |
| Additional foreign ore removals | none | both |
| External normal ore marker | 7,481 | 0 |
| External scattered ore marker | 3,757 | 0 |
| Marker selected by external biome and block tags | 10,793 | 10,677 |
| Marker selected by a nonexistent biome tag | 0 | 0 |
| Copper ore | 5,744 | 5,763 |
| Deep copper ore | 1,251 | 1,246 |
| Iron ore | 3,338 | 3,336 |
| Raw iron blocks | 34 | 0 |
| Deep gold generated from the stone pairing rule | 0 | 27,957 |

On Forge 47.4.32 the previous control build without the two foreign removal rules produced 7,477 normal markers and 3,754 scattered markers. The preview also loaded with a deliberately broken JSON file alongside the valid rules. It identified the bad entry, skipped the file and retained copper. Both profiles had a separate rule referring to a missing optional filler block.

See the [scenario guide](VALIDATION.md) for configuration details and the earlier 1.18.2 comparisons. Use the [configuration guide](CONFIGURATION.md) before moving a pack.
