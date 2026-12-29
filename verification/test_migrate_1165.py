"""Offline checks for the 1.16.5 converter. Run with python3 -I verification/test_migrate_1165.py."""

import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
import zipfile

TOOL = Path(__file__).resolve().parents[1] / "tools" / "migrate_1165.py"
ACTIVE = {
    "ore": "minecraft:emerald_ore", "filler": "minecraft:stone",
    "minY": 4, "maxY": 32, "maxVeinSize": 1, "spawnRate": 0.25,
    "biomeWhitelist": ["MOUNTAIN", "example:ridge"], "biomeBlacklist": ["END"],
}
REMOVE = {"ore": "example:duplicate", "minY": -1, "maxY": -1, "maxVeinSize": -1, "spawnRate": -1}


class MigrationTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.base = Path(temp.name)
        self.data = self.base / "input"
        self.sample = self.data / "nested" / "ore.json"
        self.sample.parent.mkdir(parents=True)
        self.output = self.base / "draft.zip"
        self.write(ACTIVE, REMOVE)

    def write(self, *rules):
        self.sample.write_text(json.dumps({"oreConfig": rules}), encoding="utf-8")

    def call(self, *args, status=0):
        result = subprocess.run([sys.executable, "-I", TOOL, self.data, *args], capture_output=True, text=True)
        self.assertEqual(result.returncode, status, result.stdout + result.stderr)
        return result

    def test_dry_run_and_archive(self):
        original = self.sample.read_bytes()
        self.assertIn("rules=2 remove_only=1", self.call().stdout)
        self.assertEqual(list(self.base.iterdir()), [self.data])
        self.call("--write", self.output)
        self.assertEqual(self.sample.read_bytes(), original)
        with zipfile.ZipFile(self.output) as archive:
            self.assertEqual(archive.namelist(), ["data/nested/ore.json", "REVIEW.txt"])
            self.assertIn(b"example:ridge", archive.read("REVIEW.txt"))
            active, removed = json.loads(archive.read("data/nested/ore.json"))["oreConfig"]
        self.assertEqual(active, {
            "ore": "minecraft:emerald_ore", "fillers": ["minecraft:stone"], "distribution": "UNIFORM",
            "minY": 4, "maxY": 31, "maxVeinSize": 3, "spawnRate": 0.25, "discardChanceOnAirExposure": 0,
            "biomeFilters": {"biomeWhitelist": ["MOUNTAIN", "example:ridge"], "biomeBlacklist": ["END"]},
            "replace": True,
        })
        self.assertEqual(removed, dict(REMOVE, replace=True))

    def test_bounds_and_blacklist(self):
        self.write(dict(ACTIVE, minY=255, maxY=256, maxVeinSize=63, spawnRate=1024, biomeWhitelist=[]))
        self.call("--write", self.output)
        with zipfile.ZipFile(self.output) as archive:
            rule, = json.loads(archive.read("data/nested/ore.json"))["oreConfig"]
        self.assertEqual((rule["minY"], rule["maxY"], rule["maxVeinSize"]), (255, 255, 64))
        self.assertEqual(rule["biomeFilters"], {"biomeWhitelist": [], "biomeBlacklist": ["END"]})

    def test_existing_file_and_inside_source_are_protected(self):
        self.output.write_text("original", encoding="utf-8")
        self.call("--write", self.output, status=1)
        self.assertEqual(self.output.read_text(encoding="utf-8"), "original")
        inside = self.data / "draft.zip"
        self.call("--write", inside, status=1)
        self.assertFalse(inside.exists())

    def test_invalid_rule_stops_the_entire_export(self):
        invalid = [dict(ACTIVE, **change) for change in (
            {"maxY": 4}, {"minY": -1}, {"maxVeinSize": 64}, {"ore": "ore"},
            {"spawnRate": True}, {"spawnRate": 0}, {"biomeWhitelist": None},
            {"biomeBlacklist": ["#example:tag"]}, {"replace": False},
        )]
        self.write(REMOVE, *invalid)
        (self.data / "valid.json").write_text(json.dumps({"oreConfig": [ACTIVE]}), encoding="utf-8")
        result = self.call("--write", self.output, status=1)
        for index in range(1, len(invalid) + 1):
            self.assertIn(f"ore.json oreConfig[{index}]", result.stderr)
        self.assertFalse(self.output.exists())

    def test_duplicate_keys_are_not_overwritten(self):
        self.sample.write_text('{"oreConfig":[],"oreConfig":[]}', encoding="utf-8")
        result = self.call("--write", self.output, status=1)
        self.assertIn("duplicate key", result.stderr)
        self.assertFalse(self.output.exists())

    def test_linked_input_is_not_followed(self):
        try:
            (self.data / "alias.json").symlink_to(self.sample)
        except OSError:
            self.skipTest("symbolic links unavailable")
        self.call("--write", self.output, status=1)
        self.assertFalse(self.output.exists())


if __name__ == "__main__":
    unittest.main()
