# Ore Tweaker 3 社区移植版

[English](README.md) · [预览版下载与校验](docs/PREVIEW.md) · [配置参数](docs/CONFIGURATION.md) · [开发说明](docs/PORTING.md) · [验证记录](docs/VALIDATION.md)

当整合包里有几个模组同时生成同一种矿石时，你可以只保留其中一种，也可以调整矿脉大小、生成高度、替换方块和适用群系。本分支以 [EwyBoy 的 1.18.2 原版 3.4.1](https://github.com/EwyBoy/OreTweaker/tree/186d3e1ad83ba53e58f65b826e4d7772b3abefed) 为基线，沿用 3.x 配置格式。

**3.5.0-community.3 为非官方预览版。** 目标环境为 Minecraft Java 1.20.1、Forge 47.2.0 及以上的 47.x 系列、Java 17。已实际进入单人世界检查生成。普通专用服务器和在线多人尚未验证。建议先用独立实例和存档副本，切勿直接覆盖主存档。

**从 1.16.5 迁移时**，先在配置副本上使用[离线转换工具](docs/MIGRATING-1165.md#中文说明)。旧预览版会忽略放错位置的群系名单，可能让矿脉出现在所有群系。本版会跳过对应的整份文件，并在日志中指出出错条目。请先在测试世界核对。

**迁移旧整合包时请留意高频规则。** 此前版本会跳过 `spawnRate` 大于 256 的整份文件。现在每条规则、每种填充方块最多支持 1,024 次尝试。之前若为兼容而拆分过规则，请检查是否重复。升级后原先被跳过的其他条目也可能一同生效。可以用[离线检查工具](docs/CHECKING-PACKS.md)排查，不必每改一份 JSON 就启动游戏。

## 开始使用

1. 把 `OreTweaker-1.20.1-3.5.0-community.3.jar` 放入 `mods/`，只保留一个版本。文件名带 `-unobfuscated` 的包供开发使用。
2. 启动一次游戏。打开 `config/oretweaker/`。初次启动会在 `data/` 生成 22 份生效的默认配置，在 `templates/` 生成 32 份示例，并写入 `OreTweaker.toml`。
3. 回到标题页，在 `data/` 下编辑 JSON。该目录及子目录里的所有 `.json` 都会生效。备份请移到外面的 `backup/`。从旧版迁入时，用原来的 `data/` 整体替换默认目录，检查模组和方块 ID 是否变化。需要保留的开关另行迁移到 TOML。
4. 重新进入世界后到未探索区域查看。已有区块的方块会保留。普通 `/reload` 无法重建世界生成注册表，改完 JSON 需要重开存档，服务器需要重启。

## 示例

下面的规则会关闭原有的青金石矿特征，只在主世界标签对应的群系中尝试生成一组新矿脉。把原来有关青金石的 JSON 移出 `data/` 后，把这份规则保存为 `data/lapis_custom.json`。

```json
{
  "oreConfig": [
    {
      "ore": "minecraft:lapis_ore",
      "fillers": ["STONE_ORE_REPLACEABLES"],
      "distribution": "UNIFORM",
      "minY": -1,
      "maxY": 16,
      "maxVeinSize": 5,
      "spawnRate": 4,
      "discardChanceOnAirExposure": 0.0,
      "biomeFilters": {
        "biomeWhitelist": ["#minecraft:is_overworld"],
        "biomeBlacklist": []
      },
      "replace": true
    }
  ]
}
```

- 高度范围约束矿脉的生成起点，边缘方块可以超出范围。每区块尝试 4 次，矿脉大小参数为 5，实际数量取决于地形。
- 关闭重复矿可参考[英文页的禁用规则](README.md#disable-a-duplicate-ore)。`replace` 针对所有群系移除整条旧生成特征。如果一条特征同时含普通和深层矿，命中任何一项都会移除整条。由不同特征分别生成的变体要另写规则。
- 当白名单非空时优先使用白名单。可填写群系 ID、`#命名空间:标签` 或旧版 `MOUNTAIN` 等字典名。群系标签的实际范围由当前数据包决定。
- `auto_generate_deepslate_variants` 只给普通石头替换标签寻找深层变体，找不到就不添加。大型铁铜矿脉是另一套生成机制，需要时可把 `disable_large_veins` 设为 `true` 并重启实例。
- 遇到无效文件，请按 `logs/latest.log` 里的文件名和数组下标修正。语法或结构错误会跳过整份文件。未安装的可选方块只跳过相应条目。模组自定义生成器、建筑、地表替换和已生成的方块不属于常规矿石特征。

原始设计与代码归 Eivind Norling（Ewy / EwyBoy）所有，遵循 [MIT 许可](LICENSE.md)。这是独立维护的社区分支。请把本分支的问题与原仓库分开处理。
