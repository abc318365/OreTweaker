# NeoForge 1.21.1 · Single-player preview

[Download OreTweaker-1.21.1-neoforge-3.5.0-community.1.jar](https://raw.githubusercontent.com/abc318365/OreTweaker/refs/heads/preview/neoforge-1.21.1/preview/OreTweaker-1.21.1-neoforge-3.5.0-community.1.jar)

Use **Minecraft Java 1.21.1, NeoForge 21.1.269 and Java 21**. The JAR is 94,557 bytes. Its SHA-256 is

```text
abfa6c5363d2ac479546fa1b253e46e84c89126596062c520e8fd689c9cf6fdd
```

Check the file with `Get-FileHash -Algorithm SHA256` in PowerShell, `sha256sum` on Linux or `shasum -a 256` on macOS. Put one Ore Tweaker JAR in a separate instance's `mods/` folder. For Minecraft 1.20.1, use the [Forge preview](https://github.com/abc318365/OreTweaker/tree/preview/forge-1.20.1) instead.

**Back up your world and configuration.** First launch generates 22 active rule files. Move them to `config/oretweaker/backup/` before adding your own if you want to change only one ore. See [configuration](CONFIGURATION.md).

## What ran

A separate NeoForge development client loaded this JAR from `mods/`. It contained no Ore Tweaker sources on its development classpath. Single-player tests covered fresh worlds, all three dimensions, an independent test mod, settings changes, a save reopen and a copy of a Forge 1.20.1 world. The selected ore and marker positions survived the upgrade. Minecraft warned about missing Forge attributes and legacy pack names.

Dedicated servers, online multiplayer, standard launcher installations and arbitrary third-party packs remain unverified. Loader and Minecraft upgrades may remove other data. See the [validation record](VALIDATION.md) for exact samples and limitations.
