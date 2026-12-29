# Community port for Minecraft 1.21.1 on NeoForge

## 3.5.0-community.5 (preview)

- Prevent misplaced biome lists from silently becoming unrestricted deposits. Check the log before using an existing world. Invalid files are skipped as a unit.
- Add an [offline tool for 1.16.5](docs/MIGRATING-1165.md). It creates a draft ZIP only on request. No pack files are modified.
- Document [parser and in-game comparisons](docs/VALIDATION.md#legacy-filter-migration) including a deliberately mixed configuration.

## 3.5.0-community.4 (preview)

- Restore dense legacy ore rules, including 500 attempts per filler. Keep a single placement for each filler and reject rates over 1,024.
- Review any files previously skipped for exceeding 256 before upgrading. All valid entries in them can now take effect.
- Include a [read-only pack check](docs/CHECKING-PACKS.md) and [position comparison with the original](docs/VALIDATION.md#high-count-placements).

## 3.5.0-community.3 (preview)

- Add `/oretweaker coverage <block> [page]` to find biomes without matching underground ore placements in the current dimension.
- Add `/oretweaker inspect <block> [biome]` to check active features, shared targets and Overworld tags. Both commands require permission level 2 and support Simplified Chinese and English.
- Keep existing ore rules and default files unchanged. See the [in-game comparison](docs/VALIDATION.md#command-inspection) before using these results to change a pack.

## 3.5.0-community.2 (preview)

- Lower the NeoForge dependency floor from 21.1.269 to 21.1.122. The Java classes are unchanged.
- Add an [optional set of whitelists](examples/terralith-2.5.8/README.md) for the missing deep warm ocean and bonus gold in badlands. Existing configurations remain untouched.
- Record a [controlled comparison](docs/VALIDATION.md#terralith-258) in the same 64 chunks of two new worlds with Terralith 2.5.8.

## 3.5.0-community.1 (preview)

- Keep the 3.x JSON schema, template values and TOML generator switches.
- Supply named configured and placed features through an in-memory data pack.
- Interpret explicit biome tags and preserve legacy classifications for the original biomes.
- Allow one endpoint at Y = −1. Avoid placing air or stray deepslate variants for custom fillers.
- Apply the large vein switch only at generation time. Skip structurally invalid files with a diagnostic.
- See [validation and limitations](docs/VALIDATION.md) before using a world you care about.

## Upstream history

**v3.4.0**
* Now validates the json files and gives better error messages when malformed.

**v3.3.0**  
* You can now disable the large ore veins from spawning in the config.  
* Fixed a bug where the game would try to read all files in the data folder.  
  
**v3.2.0 - 1.18.2**
* Fixed game breaking bug where the game would crash when the same ore was registered twice with the same properties.  
  
**v3.1.0 - 1.18.2**  
* Breaking BETA.  
* Fixed an issue where ores could potentially spawn in wrong dimension.  
* Bumped to latest and greatest forge, so we can use updated MOUNTAIN tag.  
  
  
-Ewy
