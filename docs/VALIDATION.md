# Verification on Minecraft 1.21.1

The mod was built with Java 21 and NeoForge 21.1.269. Gradle ran 75 tests, with zero skipped or failed. One test checks 37 dictionary names across 61 original vanilla biomes. Its 2,257 pairs include all 235 positive memberships. It separately checks the unmodified meaning of explicit tags.

## Client setup

A separate ModDevGradle project contained a small test mod and the [fixture data](../verification/foreign-ores/data). The only Ore Tweaker code was the unmodified [preview JAR](PREVIEW.md) installed in `run/client/mods/`. The test mod registered `oreport_test:tin_ore`, `oreport_test:deepslate_tin_ore` and `oreport_test:silver_ore`. Its two standard features used brown and magenta concrete as visible targets in different underground decoration steps. This avoids needing another mod's artwork, ore distribution or license.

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
