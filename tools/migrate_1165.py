#!/usr/bin/env python3
"""Review Ore Tweaker 2 (Minecraft 1.16.5) rules and prepare an offline 3.x draft."""

import argparse
import io
import json
import os
from pathlib import Path
import re
import stat
import struct
import sys
import zipfile

ID = re.compile(r"[a-z0-9_.-]+:[a-z0-9_./-]+")
DICTIONARY = re.compile(r"[A-Za-z0-9_]+")
NUMBERS = ("minY", "maxY", "maxVeinSize", "spawnRate")
LISTS = ("biomeWhitelist", "biomeBlacklist")
KEYS = {"ore", "filler", *NUMBERS, *LISTS}


def unique_keys(pairs):
    obj = {}
    for name, value in pairs:
        if name in obj:
            raise ValueError(f"duplicate key {name!r}")
        obj[name] = value
    return obj


def identifier(value, name):
    if not isinstance(value, str) or not ID.fullmatch(value):
        raise ValueError(f"{name} needs an explicit namespace:block ID")
    return value


def convert(rule):
    if not isinstance(rule, dict):
        raise ValueError("expected a 1.16.5 ore object")
    extra = rule.keys() - KEYS
    if extra:
        raise ValueError(f"unexpected 1.16.5 keys {sorted(extra)} (already 3.x or mixed formats?)")
    ore = identifier(rule.get("ore"), "ore")
    if any(type(rule.get(k)) is not int for k in NUMBERS[:3]):
        raise ValueError("minY, maxY and maxVeinSize must be integers")
    low, high, size, rate = (rule.get(k) for k in NUMBERS)
    if type(rate) not in (int, float):
        raise ValueError("spawnRate must be a number")
    if low == high == size == rate == -1:
        if rule.get("filler") is not None or any(rule.get(k) not in (None, []) for k in LISTS):
            raise ValueError("review a removal with a filler or biome restrictions manually")
        return {"ore": ore, **dict.fromkeys(NUMBERS, -1), "replace": True}
    if -1 in (low, high, size, rate):
        raise ValueError("mixed -1 sentinels need manual review")
    filler = identifier(rule.get("filler"), "filler")
    if not 0 <= low < high <= 256:
        raise ValueError("expected a vanilla 1.16.5 range of 0 <= minY < maxY <= 256")
    if not 1 <= size <= 63:
        raise ValueError("expected size 1..63 (a 1.16.5 size of 64 needs 65 in 3.x)")
    if not 0 < rate <= 1024 or struct.unpack("f", struct.pack("f", rate))[0] == 0:
        raise ValueError("spawnRate must be positive as a float and at most 1024")
    filters = {}
    for name in LISTS:
        selectors = rule.get(name)
        if not isinstance(selectors, list):
            raise ValueError(f"missing or invalid {name}, expected an array")
        for selector in selectors:
            if not isinstance(selector, str) or not (ID.fullmatch(selector) or DICTIONARY.fullmatch(selector)):
                raise ValueError(f"invalid 1.16.5 {name} selector {selector!r}")
        filters[name] = selectors
    # In 1.16.5 the upper endpoint was exclusive. The v2 code adjusted size
    # before calling the game and removed matched old features for each ID.
    return {
        "ore": ore, "fillers": [filler], "distribution": "UNIFORM",
        "minY": low, "maxY": high - 1, "maxVeinSize": max(3, size + 1),
        "spawnRate": rate, "discardChanceOnAirExposure": 0.0,
        "biomeFilters": filters, "replace": True,
    }


def walk_error(error):
    raise error


def scan(root):
    paths = []
    seen = set()
    for directory, folders, files in os.walk(root, onerror=walk_error):
        for name in folders + files:
            path = Path(directory) / name
            attrs = getattr(path.lstat(), "st_file_attributes", 0)
            if path.is_symlink() or attrs & stat.FILE_ATTRIBUTE_REPARSE_POINT:
                raise ValueError(f"linked path {path.relative_to(root)} needs manual review")
        for name in files:
            if not name.endswith(".json"):
                continue
            path = Path(directory) / name
            rel = path.relative_to(root).as_posix()
            if not path.is_file() or re.search(r'[\\:*?"<>|\x00-\x1f]', rel):
                raise ValueError(f"unsafe or non-regular file {rel!r}")
            if rel.casefold() in seen:
                raise ValueError(f"case-insensitive filename collision at {rel!r}")
            seen.add(rel.casefold())
            paths.append(path)
    if not paths:
        raise ValueError("no lowercase .json files found")
    return sorted(paths)


def plan(root):
    outputs, notes, errors = {}, [], []
    total = disabled = 0
    for path in scan(root):
        rel = path.relative_to(root).as_posix()
        try:
            obj = json.loads(path.read_text(encoding="utf-8-sig"), object_pairs_hook=unique_keys)
            if not isinstance(obj, dict) or set(obj) != {"oreConfig"} or not isinstance(obj["oreConfig"], list):
                raise ValueError("expected an object with just an oreConfig array")
        except (ValueError, RecursionError) as error:
            errors.append(f"{rel}: {error}")
            continue
        rules = []
        for index, entry in enumerate(obj["oreConfig"]):
            source = f"{rel} oreConfig[{index}]"
            try:
                new = convert(entry)
            except ValueError as error:
                errors.append(f"{source}: {error}")
                continue
            rules.append(new)
            total += 1
            if new["spawnRate"] == -1:
                disabled += 1
                details = "REMOVE ONLY"
            else:
                details = (f"filler={entry['filler']} Y={new['minY']}..{new['maxY']} inclusive "
                           f"size={new['maxVeinSize']} rate={new['spawnRate']}")
                for key, values in new["biomeFilters"].items():
                    if values:
                        details += f" {key}={values}"
            notes.append(f"{source} {new['ore']} {details}")
        outputs["data/" + rel] = json.dumps({"oreConfig": rules}, indent=2, allow_nan=False) + "\n"
    if errors:
        raise ValueError("\n".join(errors))
    if not total:
        raise ValueError("no ore rules found")
    report = [
        f"1.16.5 -> Ore Tweaker 3 draft. files={len(outputs)} rules={total} remove_only={disabled}",
        "Review before use. Every rule removes matching old features in ALL biomes.",
        "Check IDs, shared targets, biome membership and world heights in a disposable instance.",
        "Only the exact filler is used. Stone does not include deepslate. Whitelist wins over blacklist.",
        "Keep backups and move the existing data directory out before installing reviewed rules.",
        "", *notes, "",
    ]
    outputs["REVIEW.txt"] = "\n".join(report)
    return outputs


def write_archive(root, destination, outputs):
    if destination.suffix.lower() != ".zip":
        raise ValueError("choose a new .zip file outside the source directory")
    target = destination.parent.resolve(strict=True) / destination.name
    if root in target.parents:
        raise ValueError("refusing to write inside the source directory")
    # Prepare the complete archive before opening a new output file exclusively.
    archive = io.BytesIO()
    with zipfile.ZipFile(archive, "w") as z:
        for name, data in outputs.items():
            z.writestr(zipfile.ZipInfo(name), data.encode("utf-8"))
    with target.open("xb") as stream:
        stream.write(archive.getbuffer())


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("data", type=Path, help="copy of config/oretweaker/data from Minecraft 1.16.5 only")
    parser.add_argument("--write", type=Path, metavar="DRAFT.zip", help="create a new archive outside data/")
    args = parser.parse_args()
    try:
        root = args.data.resolve(strict=True)
        if not root.is_dir():
            raise ValueError("pass a directory")
        outputs = plan(root)
        print(outputs["REVIEW.txt"], end="")
        if args.write is None:
            print("Dry run. No files written.")
        else:
            write_archive(root, args.write, outputs)
            print(f"Created {args.write}")
    except (OSError, ValueError, RuntimeError, OverflowError) as error:
        print(f"Migration stopped: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
