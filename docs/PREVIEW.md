# NeoForge 1.21.1 · Single-player preview

[Download OreTweaker-1.21.1-neoforge-3.5.0-community.2.jar](https://raw.githubusercontent.com/abc318365/OreTweaker/refs/heads/preview/neoforge-1.21.1/preview/OreTweaker-1.21.1-neoforge-3.5.0-community.2.jar)

Use **Minecraft Java 1.21.1, NeoForge 21.1.122 or a newer 21.1 build, and Java 21**. The JAR is 94,553 bytes. Its SHA-256 is

```text
ef6efa773fc895950e9ecb6a931136288e88b046c35dd64702956b0f1192db0f
```

Check the file with `Get-FileHash -Algorithm SHA256` in PowerShell, `sha256sum` on Linux or `shasum -a 256` on macOS. Use one Ore Tweaker JAR in a separate instance's `mods/` folder. If upgrading, remove community.1 first and keep your configuration. For Minecraft 1.20.1 use the [Forge preview](https://github.com/abc318365/OreTweaker/tree/preview/forge-1.20.1).

**Back up your world and configuration.** First launch generates 22 active rule files. Move them to `config/oretweaker/backup/` before adding your own if you want to change only one ore. Read the [configuration guide](CONFIGURATION.md).

## Optional Terralith 2.5.8 preset

[Download the optional 13 JSON files](https://raw.githubusercontent.com/abc318365/OreTweaker/refs/heads/preview/neoforge-1.21.1/preview/OreTweaker-1.21.1-Terralith-2.5.8-config.zip) · [English and Chinese instructions](../examples/terralith-2.5.8/README.md)

This preset addresses missing ores in one deep ocean biome. It also extends the extra gold rule to the badlands tag. It is intended for stock defaults. If you have customized the defaults, edit only the selected whitelists. Never put the ZIP in `mods/` or `datapacks/`. Its SHA-256 is

```text
71b7cf71fefe61e871730e1f9ec17d7b299f6623bfd84c0e34ad9f7ac8ed6092
```

## What ran

A separate NeoForge 21.1.122 development client loaded community.2 from `mods/` alongside Terralith 2.5.8. Two fresh worlds confirmed biome selection and the effect of the optional preset. The [previous preview](https://github.com/abc318365/OreTweaker/tree/fc7c3aede6eddebe9815f635fcd15a33efae27a3) ran on 21.1.269. All 59 class files are identical across the two JARs. Only the version and NeoForge dependency range changed. The older JAR remains available for existing links.

The earlier run covered all three dimensions, external ore features, configuration changes, a save reopen and conversion of a copy of a Forge 1.20.1 world. Read the [validation record](VALIDATION.md) for measurements and migration warnings. No standard launcher, dedicated server, online multiplayer or complete modpack has been verified.
