# Porting Ore Tweaker 3 to NeoForge 1.21.1

The reference is [EwyBoy's 1.18.2-3.4.1](https://github.com/EwyBoy/OreTweaker/commit/186d3e1ad83ba53e58f65b826e4d7772b3abefed). The [upstream discussion](https://github.com/EwyBoy/OreTweaker/discussions/106) outlines a different configuration format for a future major version. This community branch keeps the 3.x pack-author workflow. The [Forge 1.20.1 port](https://github.com/abc318365/OreTweaker/tree/64fa1bed9b2064c8698c6f07e5766a0517f6b680) provided a tested transition to data-driven registries before this loader change.

## Build

Use JDK 21 and run `./gradlew clean build` or `gradlew.bat clean build`. Install the JAR under `build/libs/`. The developer client task is `./gradlew runClient`. The project uses Gradle 9.8.2, ModDevGradle 2.0.152, NeoForge 21.1.269 and the Mojang names for Minecraft 1.21.1. NeoForm 1.21.1-20240808.144430 merges the official mappings. The old Forge SRG remapper and refmap are no longer used. The project has no gameplay dependencies beyond NeoForge.

The [official 1.21.1 MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle/tree/90b2b51b593c2dd1f03c6267000d2dd9c1f3cf66) and the [versioned developer guide](https://docs.neoforged.net/docs/1.21.1/gettingstarted/modfiles/) describe the build model and metadata. This branch retains the checksum-pinned Gradle wrapper used during the Forge port, including its [license](../gradle/wrapper/LICENSE) and [notice](../gradle/wrapper/NOTICE). Original MIT attribution is included in the mod JAR. The build bundles no game assets, loader libraries or test mods.

## Runtime version range

The build continues to compile against 21.1.269. The first preview also required that exact build or newer in the 21.1 series. That prevented loading on earlier 1.21.1 packs, including versions listed in the [Enigmatica 10 changelog](https://github.com/EnigmaticaModpacks/Enigmatica10/blob/9c3497fd678a56ef3e7eee22ac898c09e9950e84/CHANGELOG.md).

The [NeoForge biome tag update](https://github.com/neoforged/NeoForge/commit/45bfd65f19a38e584b3197bb394ed04b4739b192) shipped in 21.1.122. The 21.1.121 data classified swamps differently. The sets of referenced IDs in all 80 common biome tags in the source artifacts for 21.1.122, 21.1.170, 21.1.209 and 21.1.252 match 21.1.269. This comparison does not establish binary compatibility. See [the measurements](VALIDATION.md) for the two builds actually started.

## Lifecycle

1. NeoForge injects the mod event bus and container. Register the modifier's `MapCodec` on the mod bus. Register the [common config](https://docs.neoforged.net/docs/1.21.1/misc/config/) at the old path. At load completion, generate only missing files and save the one-shot switches together. In this loader, setting a config value alone does not persist it.
2. Use the [1.20.5 pack and codec changes](https://github.com/NeoForged/.github/blob/ba86b7d6aedc348f3af36d0d3a0b5302ef104403/primers/1.20.5/index.md) and [1.21 migration notes](https://github.com/NeoForged/.github/blob/ba86b7d6aedc348f3af36d0d3a0b5302ef104403/primers/1.21/index.md). A required server data pack takes a fresh JSON snapshot on discovery. The generated pack has no known-pack identity. The trusted client repository must not assume two installations have identical configs.
3. Encode the complete placement through the vanilla codec, then split each filler into a configured and a placed feature. Keep stable file and entry order. [Mekanism's 1.21 provider](https://github.com/mekanism/Mekanism/blob/bc6b1f0458500a696efffc1cee165329140b7038/src/datagen/main/java/mekanism/common/registries/MekanismDatapackRegistryProvider.java) illustrates the registry split. Here the user chooses the actual ore blocks at runtime.
4. A [biome modifier](https://docs.neoforged.net/docs/1.21.1/worldgen/biomemodifier/) in `neoforge/biome_modifier/` sees prior additions during REMOVE. It removes matching normal and scattered ore placements from the two original underground steps. In MODIFY it appends replacements in a common order so a removal cannot consume its own replacement. Later additions and custom algorithms can bypass this mechanism.
5. The common Mixin intercepts `OreVeinifier.create`. With giant veins disabled, the returned filler supplies the normal no-match result. The world settings accessor is left untouched because the generation codec also reads it. The Mixin is declared in `neoforge.mods.toml`.

## Reading current placements

Use [NeoForge's game event bus](https://docs.neoforged.net/docs/1.21.1/concepts/events/) for `RegisterCommandsEvent`. See the [source archive for 21.1.269](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.269/neoforge-21.1.269-sources.jar), in particular `event/RegisterCommandsEvent.java` and `server/command/TagsCommand.java` under `net/neoforged/neoforge/`. The command tree is rebuilt with the server resources. Resolve block and biome arguments from the event's build context. Read the command source's current level at execution time.

[OreInspection](../src/main/java/com/ewyboy/oretweaker/tweaking/construction/OreInspection.java) reuses the exact decoration steps and predicate in [OreDeconstruction](../src/main/java/com/ewyboy/oretweaker/tweaking/construction/OreDeconstruction.java). A query caches target checks by placed feature identity only for its own lifetime. Coverage uses the biome source's possible set and never loads distant chunks to count blocks. The command reports placements remaining after biome modifiers. It cannot reconstruct a feature that the pack already removed.

## Compatibility

- [Common tags](https://docs.neoforged.net/docs/1.21.1/resources/server/tags/) now use the `c` namespace and block tag paths are singular. The original 37 dictionary names need eight special tag-name translations. Corrections cover 48 membership differences on the 61 old vanilla biomes. Explicit tags and newer biomes keep their pack-defined meaning. The test fixture records membership facts from Forge 40.2.2's BiomeDictionary. The test resolves nested tags directly from the pinned target SDK.
- [#77](https://github.com/EwyBoy/OreTweaker/issues/77) and [#107](https://github.com/EwyBoy/OreTweaker/issues/107) require optional registry lookup. A missing block in the defaulted registry would otherwise resolve to air. Only pair the stone ore replaceables tag with a registered non-air deep variant.
- [#79](https://github.com/EwyBoy/OreTweaker/issues/79) and [#93](https://github.com/EwyBoy/OreTweaker/issues/93) cover the −1 endpoint and explicit biome tags. The legacy disable sentinels, whitelist precedence and distribution math stay in the loader-independent path.
- [Validation](VALIDATION.md) separates the tested behavior from remaining upgrade risks. No production server or multiplayer claim is made here.
