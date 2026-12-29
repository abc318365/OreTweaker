# Check a pack without starting the game

Run [RuleAudit.java](../verification/RuleAudit.java) against a copy of `config/oretweaker/data/` before upgrading. The check uses the actual parser in the mod JAR. It reads nested JSON files and prints the number of parsed entries, disabled entries, active entries with at least 257 attempts and diagnostics. A rejected file makes the process exit with code 1. No files are changed in the pack.

It cannot validate registered block IDs, biome tags or missing mods. A syntactically valid typo may still produce a warning when the world loads. Check `logs/latest.log` and enter a disposable world before making changes to a live pack.

**Legacy formats.** If you see `Found 2.x filler`, check the original Minecraft version before converting a [1.16.5 copy](MIGRATING-1165.md). If you see `Misplaced biomeWhitelist` or `Misplaced biomeBlacklist`, move that list into the relevant entry's `biomeFilters` object. Use the current preview JAR. Older JARs can silently drop these restrictions.

## Run the check

Use JDK 21, the preview JAR, and the Gson 2.10.1 JAR already in your installation's `libraries/com/google/code/gson/gson/` folder. From the source root, set the three paths to point to local files. The class directory can be outside the instance.

```sh
mod=/path/to/OreTweaker.jar
gson=/path/to/gson.jar
rules=/path/to/config/oretweaker/data
javac -proc:none -cp "$mod:$gson" -d build/audit verification/RuleAudit.java
java -cp "build/audit:$mod:$gson" com.ewyboy.oretweaker.json.RuleAudit "$rules"
```

In Windows PowerShell use these commands.

```powershell
$mod = 'C:\path\to\OreTweaker.jar'
$gson = 'C:\path\to\gson.jar'
$rules = 'C:\path\to\config\oretweaker\data'
javac -proc:none -cp "$mod;$gson" -d build/audit verification/RuleAudit.java
java -cp "build/audit;$mod;$gson" com.ewyboy.oretweaker.json.RuleAudit "$rules"
```

### 中文说明

这是给整合包作者的离线排查工具。使用对应版本的 JDK、成品 JAR 和本机 Minecraft 已安装的 Gson。从源码目录按系统选择一组命令，把示例路径替换成自己的文件位置。可以传入多个配置目录。脚本只读取配置，不写入游戏目录。

- `files` 是扫描的 JSON 数，`parsed` 是通过结构检查的条目数，包含 `disabled` 所列的停用条目。
- `high_count` 表示每种填充方块的尝试次数至少为 257 的生效条目数。请核对这些规则是否符合整合包设计。尝试次数过高会增加新区块生成开销。
- `messages` 不为零时查看后面的文件名和数组下标。解析成功后还要看游戏日志是否存在未安装的方块或错误的群系 ID。工具不会启动游戏或检查注册表。

## Migration sample

Each row covers only the linked public Ore Tweaker data directory at the pinned commit. The same test used the Forge 1.20.1 and NeoForge 1.21.1 preview JARs. The earlier Forge community.1 and NeoForge community.3 both rejected one rule. The updated parsers accepted all 122 entries. The packs and their assets are not included.

| Source | Files | Parsed before | Parsed now | Of these, disabled |
| --- | ---: | ---: | ---: | ---: |
| [DeceasedCraft](https://github.com/TqLxQuanZ/DeceasedCraft/tree/ff675e9524c0aef371e2c9e8e0735f6b6d269dde/config/oretweaker/data) | 43 | 58 | 59 | 0 |
| [Ragnamod VII](https://github.com/MLDEG/Ragnamod_VII/tree/91a7557ca17b2ef4836427b382ab833bf9d5b773/config/oretweaker/data) | 24 | 49 | 49 | 8 |
| [Create Above and Beyond Community Refresh](https://github.com/Keyxel/Create-Above-and-Beyond-Community-Refresh/tree/8e6cd2f13e6858873945081868e0b24880b5c1d4/config/oretweaker/data) | 6 | 14 | 14 | 4 |

For in-game results, see the [controlled comparison](VALIDATION.md#high-count-placements). These checks do not establish whole-pack compatibility.
