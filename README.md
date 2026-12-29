# Ore Tweaker 3 for NeoForge 1.21.1

[简体中文](README.zh-CN.md) · [Preview download and checksum](docs/PREVIEW.md) · [Configuration](docs/CONFIGURATION.md) · [Porting notes](docs/PORTING.md) · [Validation](docs/VALIDATION.md)

Ore Tweaker lets pack authors change where ores spawn, disable one mod's duplicates or add a deposit to a particular block or biome. This unofficial community port keeps [EwyBoy's 1.18.2 release](https://github.com/EwyBoy/OreTweaker/tree/186d3e1ad83ba53e58f65b826e4d7772b3abefed) and its 3.x JSON format as the reference.

**Community preview 3.5.0-community.5** targets Minecraft Java 1.21.1 on NeoForge 21.1.122 or a newer 21.1 build with Java 21. For Minecraft 1.20.1, use the [Forge branch](https://github.com/abc318365/OreTweaker/tree/preview/forge-1.20.1). Single-player world generation has been exercised. Dedicated server and online multiplayer testing remain open. Try the mod in a separate instance and back up existing saves.

**Using Terralith 2.5.8?** Its deep warm ocean lacks the Overworld tag. The [optional preset](examples/terralith-2.5.8/README.md) covers that biome and extends bonus gold to the badlands tag. It changes only Ore Tweaker whitelists. Upgrading the mod alone keeps your configuration.

**Moving from Minecraft 1.16.5?** Use the [offline converter](docs/MIGRATING-1165.md) on a copy. A misplaced biome list could previously be ignored, allowing deposits in unintended biomes. This preview skips affected files and reports the entry. Check the log before using a live world.

**Moving a 3.x pack?** Earlier previews could skip an entire rule file when `spawnRate` exceeded 256. This build accepts values up to 1,024. Review any workarounds that split one rule across files before upgrading. You can [check JSON files offline](docs/CHECKING-PACKS.md) using the mod's parser.

## Install and configure

1. Put `OreTweaker-1.21.1-neoforge-3.5.0-community.5.jar` in `mods/`. Keep only one Ore Tweaker JAR.
2. Launch NeoForge to the title screen once. Look inside `config/oretweaker/`. The first launch writes 22 active default files under `data/`, 32 examples under `templates/` and the generator switches in `OreTweaker.toml`.
3. Close the world before editing. Move superseded files outside `data/`, including backups with a `.json` extension. All JSON files in that directory and its subdirectories contribute rules.
4. Open the world and explore fresh chunks. Existing chunks keep their blocks. Reopen the world after editing JSON. A server needs a restart. Ordinary `/reload` does not rebuild the world generation registries.

Coming from 3.x? Copy the old `data/` directory **in place of** the new defaults after the first launch. Bring over the generator settings you use. Check that referenced mods, tags and block IDs exist on 1.21.1. When switching loaders, try a separate copy of the world and check for missing data. See the [migration checklist](docs/CONFIGURATION.md#moving-an-existing-pack).

### Check which biomes can generate an ore

Enable commands in a test world or use permission level 2. Run these before editing a pack, then reopen the world to compare your changes.

```text
/oretweaker coverage minecraft:iron_ore
/oretweaker inspect minecraft:iron_ore
/oretweaker inspect minecraft:iron_ore terralith:deep_warm_ocean
```

The first command lists biomes without a matching placement in the current dimension. The second checks your location. The third needs Terralith and checks a specific biome by ID. Look for shared targets before removing a feature. A placement can still fail due to height, terrain or chance. See [what the commands can detect](docs/CONFIGURATION.md#inspecting-placements).

### Disable a duplicate ore

**For a removal-only setup, move all 22 default files from `data/` into `backup/` first.** The defaults actively change world generation. Check that both `TEMPLATES` options were reset to `false` before restarting.

Replace the example block ID with the exact registry ID shown by the other mod. Save this as `config/oretweaker/data/disable_duplicate.json`. Leave the ore you want to keep out of the rule.

```json
{
  "oreConfig": [
    {
      "ore": "example:tin_ore",
      "minY": -1,
      "maxY": -1,
      "spawnRate": -1,
      "maxVeinSize": -1,
      "replace": true
    }
  ]
}
```

This removes matching standard and scattered ore features in the two underground generation steps. A feature can contain several targets, such as stone and deepslate variants. Selecting any target removes that entire feature. Independent features for other variants need separate rules. Custom generators, structures and previously generated blocks are outside this mechanism.

See [the AllTheOres example and the limits of replacement](docs/CONFIGURATION.md#shared-features) before changing a mod with several variants.

### Build from source

Run `./gradlew clean build` or `gradlew.bat clean build`. The JAR is in `build/libs/`. See [toolchains and mappings](docs/PORTING.md) for JDK requirements.

Original code and design by Eivind Norling (Ewy / EwyBoy), [MIT](LICENSE.md). This branch is independently maintained. Please keep reports about the port separate from the original project. The [upstream wiki](https://github.com/EwyBoy/OreTweaker/wiki) describes the original releases. Information in `.github/wiki/` is historical.
