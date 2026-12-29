# Terralith 2.5.8 · Ore Tweaker 3

Optional JSON preset for **Minecraft Java 1.21.1, NeoForge and Ore Tweaker 3.5.0-community.2**. Tested with [Terralith 2.5.8](https://modrinth.com/datapack/terralith/version/MuJMtPGQ) on NeoForge 21.1.122. Download the two mods separately. No additional mod or data pack is needed to apply these files. 中文说明见下方。

## When to use it

In this combination, `terralith:deep_warm_ocean` is missing from both `#minecraft:is_overworld` and `#c:is_overworld`. Rules that replace ordinary ore features then add them back only in `OVERWORLD` miss that biome. The preset adds the ocean to 24 default whitelists. It also extends the first gold rule to the badlands tag, which includes six Terralith biomes in this version. The other two gold rules still use the Overworld selection with the added ocean.

## Installation with stock defaults

1. Launch the [NeoForge port](https://github.com/abc318365/OreTweaker/tree/preview/neoforge-1.21.1) once. Close the game. Back up your save and the entire `config/oretweaker` folder **outside** the active `data` folder.
2. Copy the **13 JSON files inside** this preset's `data` folder directly into `config/oretweaker/data/`. Replace those 13 default files by name. Keep the other 9 active files. Check that there is only one `gold_ore.json`. Do not create a second `data` subfolder or put this ZIP in `mods` or `datapacks`.
3. Reopen the world and visit fresh chunks. To undo the change, restore the backed-up configuration. Generated blocks stay in the world. Restore a world backup if those chunks also need to be reverted.

## Customized packs

Edit only the intended whitelist entries in your own files. For stock Overworld rules change `["OVERWORLD"]` to `["OVERWORLD", "terralith:deep_warm_ocean"]`. For the extra high-altitude gold rule, use `["#minecraft:is_badlands"]` only if you want all biomes in that tag to receive the bonus. Other mods can extend this tag. Leave existing ore rates, heights, fillers, custom exclusions and removal rules intact. A nonempty whitelist takes precedence over the blacklist. Do not add a whitelist to a blacklist-only rule without reviewing its meaning.

The preset changes only Ore Tweaker configuration. Base game and other mods' tags are untouched. Other Terralith versions and larger packs can have different tag membership. Check it with `/neoforge tags minecraft:worldgen/biome query terralith:deep_warm_ocean` in a commands-enabled test world.

## 中文安装说明

适用组合为 Minecraft Java 1.21.1、NeoForge、Ore Tweaker 社区预览版 3.5.0-community.2 和 Terralith 2.5.8。本次实测使用 NeoForge 21.1.122。请单独安装两个模组。本压缩包只提供可选配置。

在实测版本中，`terralith:deep_warm_ocean` 缺少两个常用主世界标签。默认规则移除原矿脉后，靠 `OVERWORLD` 白名单补回时会漏掉它。这里给 24 条普通主世界规则补上这个群系，并把第一条额外金矿规则改为 `#minecraft:is_badlands`。这样还会覆盖这个版本里列入恶地标签的 6 个 Terralith 群系。没有改变生成次数、范围、矿脉大小或公共标签。

1. 使用默认配置时，先启动到标题页并关闭游戏。备份存档和整个 `config/oretweaker`，备份放在 `data` 之外。
2. 把本包 `data` 里的 **13 份 JSON** 复制进 `config/oretweaker/data/`，替换同名的 13 份文件，其余 9 份保留。不要复制出第二层 `data`。不要把 ZIP 放进 `mods` 或存档的 `datapacks`。
3. 重开世界，前往新生成的区块。恢复原配置只能撤销后续生成规则。如需撤销已生成区块，请恢复存档备份。

**已有自定义配置时请手动改名单。** 按需把 `["OVERWORLD"]` 改成 `["OVERWORLD", "terralith:deep_warm_ocean"]`。希望给所有恶地标签成员增加高处金矿时，再把第一条金矿规则的白名单改成 `["#minecraft:is_badlands"]`。其他模组也可能向这个标签加入群系。保留自己的高度、频率、替换方块与移除规则。非空白名单优先于黑名单，勿盲目给只有黑名单的规则添加白名单。

The JSON files are adapted from Eivind Norling's Ore Tweaker 3 defaults under the MIT license. This community example includes no Terralith files, game assets or executable code.
