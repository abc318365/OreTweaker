# Community port for Minecraft 1.20.1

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