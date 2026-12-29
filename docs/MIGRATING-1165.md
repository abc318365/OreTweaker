# Moving rules from Minecraft 1.16.5

[中文说明](#中文说明) · [Converter](../tools/migrate_1165.py) · [Evidence](VALIDATION.md#legacy-filter-migration)

Use this optional tool for **Ore Tweaker 2 rules from Minecraft 1.16.5 only**. A file with `filler` and two biome lists in each entry is a candidate. A 3.x rule already has `fillers` and `distribution`. Use the [3.x checklist](CONFIGURATION.md#moving-an-existing-pack) for those. Minecraft 1.17.1 has a similar JSON shape but a [different height helper](https://github.com/EwyBoy/OreTweaker/blob/f740b8a2bc051c07262fab2f8d46595e73a08262/src/main/java/com/ewyboy/oretweaker/util/FeatureUtils.java) and deepslate behavior. The file alone cannot identify its Minecraft version.

## Create a draft

1. Back up the entire instance. Make a copy of the old `config/oretweaker/data/` directory. Do not include `templates/` or backups. Download the [Python file](../tools/migrate_1165.py) using **Raw** or use this branch's source tree.
2. With Python 3.9 or newer, run the first command to review every entry. Replace the input path with your copy. The second command creates a new ZIP outside the input tree. In Windows PowerShell use `py -3` in place of `python3`.

```sh
python3 -I tools/migrate_1165.py "old/config/oretweaker/data"
python3 -I tools/migrate_1165.py "old/config/oretweaker/data" --write review.zip
```

3. Extract to an empty staging folder. Read `REVIEW.txt` and inspect the matching files in `data/`. **Every converted rule has `replace: true`.** A matching old placement can disappear in all biomes even if the new rule allows only one biome. If that biome ID no longer exists the ore may disappear entirely. Review shared targets before enabling a rule. If your intention is purely additive, explicitly set `replace` to `false`.
4. Run the [offline check](CHECKING-PACKS.md) on the extracted `data/` with your chosen mod JAR. Look up mod and biome IDs in your target instance. Start once, close it and move the 22 generated default files outside `data/`. Install only reviewed files. Do not install the ZIP as a mod or data pack.
5. Test in a disposable new world. Inspect `logs/latest.log` for skipped rules. On the NeoForge preview use `/oretweaker inspect <block> <biome>` to check the active placements. Keep the old save and configuration untouched.

The converter runs locally with the Python standard library. It reads lowercase `.json` files recursively, preserves their relative paths and rule order, and writes only on `--write`. It refuses existing output files, an output under the input directory, linked entries, duplicate JSON keys and mixed or unsupported rules. Review failures before trying again. There is no partial export for a validation error.

## What changes

| Source in 1.16.5 | Draft for Ore Tweaker 3 |
| --- | --- |
| Single block `filler` | One exact block in `fillers`. Stone stays stone. No deepslate or tag is inferred. |
| `minY` and exclusive `maxY` | `UNIFORM` from `minY` through `maxY - 1` inclusive. A 4 to 32 rule picks origins from 4 through 31. |
| Size 1 or 2 | The game receives size 3. A size of 3 through 63 becomes 4 through 64. |
| `spawnRate` | Kept. The 3.x preview supports positive rates up to 1,024. Air exposure discard is set to zero. |
| Both biome lists | Moved under `biomeFilters`. The whitelist has priority if nonempty. No selector is renamed. |
| Four -1 sentinels and no filler or restrictions | Remove only. An active rule also requests removal of the old feature before adding its replacement. |

A size of 64 formerly requested 65 from the game. The current ore codec stops at 64. The converter asks for manual review instead of clamping it. It also stops on ambiguous partial disable flags, a missing biome list, unqualified block names, unknown fields or heights outside the vanilla 0 through 255 origin range. Resolve these on a copy. The tool does not port block registrations, custom generators, biome dictionary membership, noise-based giant veins, world saves or terrain. Identical parameters cannot guarantee identical yields across Minecraft versions.

**Do not just rename `filler`.** Older previews could accept a hand-edited 3.x rule while ignoring a misplaced `biomeWhitelist`. The new parser rejects these mixed files and identifies the affected entry. A corrected filter belongs inside each active rule.

```json
{
  "biomeFilters": {
    "biomeWhitelist": ["MOUNTAIN"],
    "biomeBlacklist": []
  }
}
```

## Basis for the mapping

The reference is EwyBoy's [2.7.1 branch snapshot](https://github.com/EwyBoy/OreTweaker/tree/31545abb4ad32b1b6d90a5228b5d8348914cfb39). See [reconstruction and filtering](https://github.com/EwyBoy/OreTweaker/blob/31545abb4ad32b1b6d90a5228b5d8348914cfb39/src/main/java/com/ewyboy/oretweaker/tweaking/construction/OreReconstruction.java), [feature removal](https://github.com/EwyBoy/OreTweaker/blob/31545abb4ad32b1b6d90a5228b5d8348914cfb39/src/main/java/com/ewyboy/oretweaker/tweaking/construction/OreDeconstruction.java) and [height configuration](https://github.com/EwyBoy/OreTweaker/blob/31545abb4ad32b1b6d90a5228b5d8348914cfb39/src/main/java/com/ewyboy/oretweaker/util/FeatureUtils.java). The 1.16.5 `RangeDecorator` and `RangeDecoratorConfiguration` in Mojang's mapped server binary confirm that the upper bound is exclusive. Only the method behavior was inspected. No Minecraft binary or mappings are distributed.

## 中文说明

这份脚本只适合 **Minecraft 1.16.5 的 Ore Tweaker 2**。1.17.1 外观相似，高度和深层矿机制已有变化，请勿套用。3.x 配置按[现有说明](../README.zh-CN.md)迁移。转换脚本独立运行，游戏启动时不会自动改配置。

1. 备份存档和配置，复制一份旧实例的 `config/oretweaker/data/`。安装 Python 3.9 或更高版本。在本分支源码根目录执行上面的两行命令，Windows 可用 `py -3` 替换 `python3`。脚本只依赖标准库。
2. 第一行只在终端显示转换计划。第二行才会新建 `review.zip`。路径要在输入目录外，已有同名文件时脚本会停止。遇到重复键、格式混用或无法安全转换的参数时，按错误中的文件名与条目序号检查副本。序号从 0 开始。
3. 解压到空文件夹，逐项核对 `REVIEW.txt` 和 `data/`。原版高度上界减 1。矿脉大小 1 和 2 均变为 3，3 至 63 加 1。原值 64 需要人工取舍。单一石头方块不会自动扩大到深板岩。旧群系名单移入每条规则的 `biomeFilters`，请核对新版本的群系 ID 和字典含义。
4. 转换后每条规则都会请求全局移除相匹配的旧特征，白名单只限制新生成。若旧群系已消失，可能导致整种矿物不再生成。只想额外增加矿脉时，将对应 `replace` 改为 `false`。先用[离线检查](CHECKING-PACKS.md)查看结构，再进独立的新世界检查生成。
5. 首次启动新实例后退出，将 22 份默认配置移出 `data/`，只放入已审核的 JSON。不要把 ZIP 放入 `mods/` 或 `datapacks/`。不要直接转换主存档。工具不处理存档、方块注册、地形或其他模组的自定义生成器。
