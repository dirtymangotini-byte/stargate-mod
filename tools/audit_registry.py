#!/usr/bin/env python3
"""Full registry audit for Chevron.

Checks every registered block, item and entity against generated resources:
loot tables, blockstates, recipes, language keys and spawn eggs. Ores and Abydos
building blocks are allowed to have no recipe because they come from world mining.
Exits non-zero when a real gap is found.
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
JAVA = "\n".join(p.read_text() for p in (ROOT / "src/main/java").rglob("*.java"))
MOD_BLOCKS = (ROOT / "src/main/java/com/chevron/mod/registry/ModBlocks.java").read_text()
MOD_ITEMS = (ROOT / "src/main/java/com/chevron/mod/registry/ModItems.java").read_text()
RES = ROOT / "src/main/resources"

blocks = set(re.findall(r'BLOCKS\.register\("([a-z0-9_]+)"', MOD_BLOCKS))
for helper in ("metalBlock", "sgcBlock", "shipCore", "atlantisBlock"):
    blocks |= set(re.findall(helper + r'\("([a-z0-9_]+)"', MOD_BLOCKS))
items = set(re.findall(r'ITEMS\.register\("([a-z0-9_]+)"', MOD_ITEMS)) | set(
    re.findall(r'registerSimpleBlockItem\("([a-z0-9_]+)"', MOD_ITEMS)) | set(
    re.findall(r'registerSimpleItem\("([a-z0-9_]+)"', MOD_ITEMS))
entities = set(re.findall(r'ENTITY_TYPES\.register\("([a-z0-9_]+)"', JAVA))

NO_RECIPE_OK = {
    "naquadah_ore", "deepslate_naquadah_ore", "naquadria_ore", "trinium_ore",
    "deepslate_trinium_ore", "raw_naquadria", "raw_trinium", "abydos_sand", "abydos_sandstone",
    "liquid_naquadah_bucket", "spent_zpm", "crystal_geode",
    "address_fragment_one", "address_fragment_two", "address_fragment_three",
}
NOT_A_MOB = {"ship", "bullet", "grenade", "dormant_ship"}

recipes = set()
for path in (RES / "data/chevron/recipe").glob("*.json"):
    data = json.loads(path.read_text())
    result = data.get("result", {})
    rid = result.get("id") if isinstance(result, dict) else result
    if isinstance(rid, str):
        recipes.add(rid.split(":")[-1])

loot = {p.stem for p in (RES / "data/chevron/loot_table/blocks").glob("*.json")}
blockstates = {p.stem for p in (RES / "assets/chevron/blockstates").glob("*.json")}
lang = json.loads((RES / "assets/chevron/lang/en_us.json").read_text())

problems = []
problems += [f"block without loot table: {b}" for b in sorted(blocks - loot)]
problems += [f"block without blockstate: {b}" for b in sorted(blocks - blockstates)]
problems += [f"block without block item: {b}" for b in sorted(blocks - items)]
problems += [f"block without recipe (and not world-mined): {b}" for b in sorted(blocks - recipes - NO_RECIPE_OK)]
problems += [f"item without recipe: {i}" for i in sorted(
    i for i in items if i not in recipes and i not in blocks and i not in NO_RECIPE_OK and not i.endswith("_spawn_egg"))]
problems += [f"mob without spawn egg: {e}" for e in sorted(
    e for e in entities if e not in NOT_A_MOB and e + "_spawn_egg" not in items)]
problems += [f"item without language key: {i}" for i in sorted(
    i for i in items if f"item.chevron.{i}" not in lang and f"block.chevron.{i}" not in lang)]
problems += [f"entity without language key: {e}" for e in sorted(
    e for e in entities if f"entity.chevron.{e}" not in lang)]

json_files = list((RES / "assets").rglob("*.json")) + list((RES / "data").rglob("*.json"))
for path in json_files:
    try:
        json.loads(path.read_text())
    except Exception as exc:
        problems.append(f"bad JSON {path}: {exc}")

for path in (RES / "assets/chevron/models").rglob("*.json"):
    model = json.loads(path.read_text())
    for key in ("parent", "textures"):
        value = model.get(key)
        values = value.values() if isinstance(value, dict) else ([value] if isinstance(value, str) else [])
        for ref in values:
            if not isinstance(ref, str) or not ref.startswith("chevron:"):
                continue
            rel = ref.split(":", 1)[1]
            if key == "parent" and not (RES / "assets/chevron/models" / f"{rel}.json").exists():
                problems.append(f"missing model parent {ref} in {path.name}")
            if key == "textures" and not (RES / "assets/chevron/textures" / f"{rel}.png").exists():
                problems.append(f"missing texture {ref} in {path.name}")

print(f"blocks: {len(blocks)}, items: {len(items)}, entities: {len(entities)}, recipe results: "
      f"{len(recipes)}, JSON files: {len(json_files)}")
if problems:
    print("AUDIT FAILED:")
    for problem in problems:
        print(" -", problem)
    sys.exit(1)
print("AUDIT OK: every registered block, item and mob has its resources, recipe or world source, and language key.")
