# NeoForge 1.21.1 · Single-player preview

[Download OreTweaker-1.21.1-neoforge-3.5.0-community.5.jar](https://raw.githubusercontent.com/abc318365/OreTweaker/refs/heads/preview/neoforge-1.21.1/preview/OreTweaker-1.21.1-neoforge-3.5.0-community.5.jar)

Use **Minecraft Java 1.21.1, NeoForge 21.1.122 or a newer 21.1 build, and Java 21**. The JAR is 106,566 bytes. Its SHA-256 is

```text
759147132dc749d39dd0ab21bf8381f4265a4ba1c832f0aa58ddfa17f6111e82
```

Check the file with `Get-FileHash -Algorithm SHA256` in PowerShell, `sha256sum` on Linux or `shasum -a 256` on macOS. Use one Ore Tweaker JAR in a separate instance's `mods/` folder. If upgrading, remove the older JAR first and keep your configuration. For Minecraft 1.20.1 use the [Forge preview](https://github.com/abc318365/OreTweaker/tree/preview/forge-1.20.1).

**Back up your world and configuration.** First launch generates 22 active rule files. Move them to `config/oretweaker/backup/` before adding your own if you want to change only one ore. Read the [configuration guide](CONFIGURATION.md).

**3.5.0-community.5** catches misplaced biome whitelist and blacklist fields. Inspect your pack with the [same parser](CHECKING-PACKS.md) before generating new chunks. An invalid file is skipped in full. The [1.16.5 conversion tool](MIGRATING-1165.md) is optional and independent of the game. The distribution JAR ran in a NeoForge 21.1.269 development client using Java 21. See the [new comparison](VALIDATION.md#legacy-filter-migration).

[3.5.0-community.4](https://github.com/abc318365/OreTweaker/tree/d38991437c7c2230b456349c1fde7df76dce11b5) restored support for legacy rules above 256 attempts. Before updating, check whether you had split those rules into smaller ones. Old files that were skipped can now take effect. See the [offline check](CHECKING-PACKS.md) and [comparison with 1.18.2](VALIDATION.md#high-count-placements). This JAR ran in a NeoForge 21.1.269 development client with Java 21. Prior testing on 21.1.122 used earlier JARs.

## Optional Terralith 2.5.8 preset

[Download the optional 13 JSON files](https://raw.githubusercontent.com/abc318365/OreTweaker/refs/heads/preview/neoforge-1.21.1/preview/OreTweaker-1.21.1-Terralith-2.5.8-config.zip) · [English and Chinese instructions](../examples/terralith-2.5.8/README.md)

This preset addresses missing ores in one deep ocean biome. It also extends the extra gold rule to the badlands tag. It is intended for stock defaults. If you have customized the defaults, edit only the selected whitelists. Never put the ZIP in `mods/` or `datapacks/`. Its SHA-256 is

```text
71b7cf71fefe61e871730e1f9ec17d7b299f6623bfd84c0e34ad9f7ac8ed6092
```

## Earlier previews

[Community.3](https://github.com/abc318365/OreTweaker/tree/785069c3c5923cb74c568e7f18a14072b0f45556) added [two read-only commands](CONFIGURATION.md#inspecting-placements) without changing your ore rules. In a separate 21.1.122 development client with Terralith 2.5.8, the preview JAR loaded from `mods/`. The commands reported 147 of 148 possible Overworld biomes with iron placements. After applying the preset at the title screen and reopening the same save, all 148 had a match. See the [command results and limits](VALIDATION.md#command-inspection).

A separate NeoForge 21.1.122 development client loaded [community.2](https://github.com/abc318365/OreTweaker/tree/8533ffb9472c8eddcb7dc7f5fadb87c044af4846) from `mods/` alongside Terralith 2.5.8. Two fresh worlds confirmed biome selection and the effect of the optional preset. The [first preview](https://github.com/abc318365/OreTweaker/tree/fc7c3aede6eddebe9815f635fcd15a33efae27a3) ran on 21.1.269. All 59 class files are identical in community.1 and community.2. Only the version and NeoForge dependency range changed. All older JARs remain available for existing links.

The earlier run covered all three dimensions, external ore features, configuration changes, a save reopen and conversion of a copy of a Forge 1.20.1 world. Read the [validation record](VALIDATION.md) for measurements and migration warnings. No standard launcher, dedicated server, online multiplayer or complete modpack has been verified.
