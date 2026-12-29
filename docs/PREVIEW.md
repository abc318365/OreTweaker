# NeoForge 1.21.1 · Single-player preview

[Download OreTweaker-1.21.1-neoforge-3.5.0-community.3.jar](https://raw.githubusercontent.com/abc318365/OreTweaker/refs/heads/preview/neoforge-1.21.1/preview/OreTweaker-1.21.1-neoforge-3.5.0-community.3.jar)

Use **Minecraft Java 1.21.1, NeoForge 21.1.122 or a newer 21.1 build, and Java 21**. The JAR is 105,842 bytes. Its SHA-256 is

```text
82800fcadcc8f59d4005f21f2ac1d52fc646ebbb9ca4a9821d0bd8372f063765
```

Check the file with `Get-FileHash -Algorithm SHA256` in PowerShell, `sha256sum` on Linux or `shasum -a 256` on macOS. Use one Ore Tweaker JAR in a separate instance's `mods/` folder. If upgrading, remove the older JAR first and keep your configuration. For Minecraft 1.20.1 use the [Forge preview](https://github.com/abc318365/OreTweaker/tree/preview/forge-1.20.1).

**Back up your world and configuration.** First launch generates 22 active rule files. Move them to `config/oretweaker/backup/` before adding your own if you want to change only one ore. Read the [configuration guide](CONFIGURATION.md).

## Optional Terralith 2.5.8 preset

[Download the optional 13 JSON files](https://raw.githubusercontent.com/abc318365/OreTweaker/refs/heads/preview/neoforge-1.21.1/preview/OreTweaker-1.21.1-Terralith-2.5.8-config.zip) · [English and Chinese instructions](../examples/terralith-2.5.8/README.md)

This preset addresses missing ores in one deep ocean biome. It also extends the extra gold rule to the badlands tag. It is intended for stock defaults. If you have customized the defaults, edit only the selected whitelists. Never put the ZIP in `mods/` or `datapacks/`. Its SHA-256 is

```text
71b7cf71fefe61e871730e1f9ec17d7b299f6623bfd84c0e34ad9f7ac8ed6092
```

## What ran

Community.3 adds [two read-only commands](CONFIGURATION.md#inspecting-placements) without changing your ore rules. In a separate 21.1.122 development client with Terralith 2.5.8, the preview JAR loaded from `mods/`. The commands reported 147 of 148 possible Overworld biomes with iron placements. After applying the preset at the title screen and reopening the same save, all 148 had a match. See the [command results and limits](VALIDATION.md#command-inspection).

A separate NeoForge 21.1.122 development client loaded [community.2](https://github.com/abc318365/OreTweaker/tree/8533ffb9472c8eddcb7dc7f5fadb87c044af4846) from `mods/` alongside Terralith 2.5.8. Two fresh worlds confirmed biome selection and the effect of the optional preset. The [first preview](https://github.com/abc318365/OreTweaker/tree/fc7c3aede6eddebe9815f635fcd15a33efae27a3) ran on 21.1.269. All 59 class files are identical in community.1 and community.2. Only the version and NeoForge dependency range changed. Both older JARs remain available for existing links.

The earlier run covered all three dimensions, external ore features, configuration changes, a save reopen and conversion of a copy of a Forge 1.20.1 world. Read the [validation record](VALIDATION.md) for measurements and migration warnings. No standard launcher, dedicated server, online multiplayer or complete modpack has been verified.
