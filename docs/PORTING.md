# Porting Ore Tweaker 3.4.1 to Forge 1.20.1

This branch starts from [1.18.2-3.4.1](https://github.com/EwyBoy/OreTweaker/commit/186d3e1ad83ba53e58f65b826e4d7772b3abefed). The upstream [port discussion](https://github.com/EwyBoy/OreTweaker/discussions/106) explored data packs and a new format. This independent 3.x line keeps existing pack configurations. The target preserves Java 17, Forge and Mojang mappings while moving to data-driven registries in one step.

## Toolchains and mappings

- Compile the mod for Java 17 against Minecraft 1.20.1 and Forge 47.4.32 using Mojang's official mappings. The lower runtime target is Forge 47.2.0.
- Use the included Gradle 9.8.2 wrapper. The project pins ForgeGradle 7.0.42 and Renamer Gradle 1.2.0. The Mavenizer tool runs separately on JDK 25. Have both JDKs installed or allow Gradle's configured toolchain resolver to supply the missing JDK. The game still runs with Java 17.
- Run `./gradlew clean build`. On Windows use `gradlew.bat clean build`. Use `./gradlew runClient` to develop with mapped classes. A normal installation uses the unclassified JAR from `build/libs`.
- The Gradle distribution's SHA-256 is pinned in `gradle-wrapper.properties`. The wrapper is distributed under [Apache-2.0](../gradle/wrapper/LICENSE) with its [notice](../gradle/wrapper/NOTICE). The mod includes the original MIT notice. Minecraft, Forge, the development test mod, and test dependencies are excluded from the mod JAR.
- The original development-only WorldStripper dependency is not used by the generator. The runtime has no required add-on beyond Forge. The port does not publish to any mod hosting service as part of the build.

## Registry lifecycle

The original `BiomeLoadingEvent` and `BiomeDictionary` are gone. The relevant [1.19.3 migration primer](https://docs.neoforged.net/primer/docs/1.19.3/) describes dynamic registry loading. [Forge's porting index](https://docs.minecraftforge.net/en/1.20.x/legacy/porting/), the [Forge 1.20.1 documentation](https://github.com/MinecraftForge/Documentation/tree/2bd2b1e3cfdc899057ba57b992e157cdc2094ded/docs) and the exact Forge SDK are the references for this branch.

1. Register the biome modifier codec on the mod bus. Forge 47.2.0 invokes a no-argument constructor. Newer versions still support it. The common config retains the 3.x path. Template creation runs after config loading and creates missing files only.
2. [AddPackFindersEvent](https://github.com/MinecraftForge/MinecraftForge/blob/1.20.1/src/test/java/net/minecraftforge/debug/AddPackFinderEventTest.java) supplies a required, in-memory server data pack. Pack discovery takes a fresh snapshot of the JSON directory. The snapshot is immutable for that pack instance. Rule IDs are deterministic within each ore. No generated files are written to the save.
3. Each filler creates one placed feature in 3.x order. The vanilla placement codec encodes the inline configured feature and placement. Each is then assigned a registry ID, with the placement referencing its configuration. This is the same registry split used by [Mekanism's world generation data provider](https://github.com/mekanism/Mekanism/blob/1.20.x/src/datagen/main/java/mekanism/common/registries/MekanismDatapackRegistryProvider.java). Here the user chooses the blocks at runtime, so the pack must be assembled when the world opens.
4. [Biome modifiers](https://github.com/MinecraftForge/MinecraftForge/blob/1.20.1/src/test/java/net/minecraftforge/debug/world/BiomeModifierTest.java) handle the two old underground steps. The REMOVE phase sees prior ADD contributions. The MODIFY phase appends replacements in a consistent order. There is no cross-world static cache of features, biomes or removed holders.
5. The common Mixin intercepts the factory that generates noise veins. When disabled it supplies the usual no-match result. The world settings accessor remains unmodified because the serialization codec also reads it. Renamer emits the SRG refmap included with the JAR.

## Compatibility checks

- Compare the old Forge 40.2.2 biome dictionary with modern Forge and Minecraft tags. In particular, `MOUNTAIN` maps to `#forge:is_mountain`, the union of slopes and peaks. Explicit tags retain current membership.
- For [#77](https://github.com/EwyBoy/OreTweaker/issues/77) and [#107](https://github.com/EwyBoy/OreTweaker/issues/107), pair only the stone ore replaceables tag with a registered non-air deep variant. Do not substitute a fallback block.
- For [#79](https://github.com/EwyBoy/OreTweaker/issues/79), use both height sentinels together. Preserve the separate rate and size sentinels. For [#93](https://github.com/EwyBoy/OreTweaker/issues/93), accept explicit biome tags alongside IDs and dictionary names.
- The standard feature checks intentionally do not assume a registry name for a third-party ore generator. A custom algorithm or a modifier that adds ores after the removal phase can fall outside the supported cases. Check the other mod's own controls in that situation.

See [validation](VALIDATION.md) for exercised paths, observations and remaining risks.
