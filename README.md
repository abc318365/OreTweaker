# Ore Tweaker 3 for Forge 1.20.1

[简体中文](README.zh-CN.md) · [Preview download and checksum](docs/PREVIEW.md) · [Configuration](docs/CONFIGURATION.md) · [Porting notes](docs/PORTING.md) · [Validation](docs/VALIDATION.md)

Ore Tweaker lets pack authors change where ores spawn, disable one mod's duplicates or add a deposit to a particular block or biome. This unofficial community port keeps [EwyBoy's 1.18.2 release](https://github.com/EwyBoy/OreTweaker/tree/186d3e1ad83ba53e58f65b826e4d7772b3abefed) and its 3.x JSON format as the reference.

**Community preview 3.5.0-community.3** targets Minecraft Java 1.20.1, Forge 47.2.0 or later in the 47.x line, and Java 17. Single-player world generation has been exercised. Dedicated server and online multiplayer testing remain open. Try the mod in a separate instance and back up existing saves.

**Moving from Minecraft 1.16.5?** Use the [offline converter](docs/MIGRATING-1165.md) on a copy. A misplaced biome list could previously be ignored, allowing deposits in unintended biomes. This preview skips affected files and reports the entry. Check the log before using a live world.

**Moving a 3.x pack?** Earlier previews could skip an entire rule file when `spawnRate` exceeded 256. This build accepts values up to 1,024. Review any workarounds that split one rule across files before upgrading. You can [check JSON files offline](docs/CHECKING-PACKS.md) using the mod's parser.

## Install and configure

1. Put `OreTweaker-1.20.1-3.5.0-community.3.jar` in `mods/`. Keep only one Ore Tweaker JAR. The file ending in `-unobfuscated.jar` is for development.
2. Launch Forge once. Look inside `config/oretweaker/`. The first launch writes 22 active default files under `data/`, 32 examples under `templates/` and the generator switches in `OreTweaker.toml`.
3. Close the world before editing. Move superseded files outside `data/`, including backups with a `.json` extension. All JSON files in that directory and its subdirectories contribute rules.
4. Open the world and explore fresh chunks. Existing chunks keep their blocks. Reopen the world after editing JSON. A server needs a restart. Ordinary `/reload` does not rebuild the world generation registries.

Coming from 3.x? Copy the old `data/` directory **in place of** the new defaults after the first launch. Bring over the generator settings you use. Check that referenced mods and block IDs exist on 1.20.1. See the [migration checklist](docs/CONFIGURATION.md#moving-an-existing-pack).

### Disable a duplicate ore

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

### Build from source

Run `./gradlew clean build` or `gradlew.bat clean build`. The JAR is in `build/libs/`. See [toolchains and mappings](docs/PORTING.md) for JDK requirements.

Original code and design by Eivind Norling (Ewy / EwyBoy), [MIT](LICENSE.md). This branch is independently maintained. Please keep reports about the port separate from the original project. The [upstream wiki](https://github.com/EwyBoy/OreTweaker/wiki) describes the original releases. Information in `.github/wiki/` is historical.
