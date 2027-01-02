#!/usr/bin/env python3
"""Builds the GitHub Pages site for Chevron into docs/.

The site uses only original project assets: real mod textures, real recipe files
and the two original concept-art images in docs/assets/art. Run after
tools/generate_assets.py and before publishing.
"""
import json
import pathlib
import re
import shutil

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
DOCS = ROOT / "docs"
ASSETS = DOCS / "assets"

LANG = json.loads((RES / "assets/chevron/lang/en_us.json").read_text())
ITEM_TEX = RES / "assets/chevron/textures/item"
BLOCK_TEX = RES / "assets/chevron/textures/block"
RECIPE_DIR = RES / "data/chevron/recipe"
MODEL_ITEM_DIR = RES / "assets/chevron/models/item"

MOD_VERSION = re.search(r"mod_version=(.+)", (ROOT / "gradle.properties").read_text()).group(1).strip()


def pretty(name):
    return name.replace("_", " ").title()


def label_for(name):
    for key in (f"item.chevron.{name}", f"block.chevron.{name}"):
        if key in LANG:
            return LANG[key]
    return pretty(name)


SPECIAL_BLOCK_TEXTURES = {
    "naquadah_generator": "generator_top",
    "sgc_blast_door": "blast_door",
    "transport_rings": "transport_rings_off",
    "generator_top": "generator_top",
}


def block_icon_file(name):
    candidates = [name, f"{name}_top", f"{name}_side", f"{name}_front", f"{name}_base"]
    if name in SPECIAL_BLOCK_TEXTURES:
        candidates.insert(0, SPECIAL_BLOCK_TEXTURES[name])
    for candidate in candidates:
        if (BLOCK_TEX / f"{candidate}.png").exists():
            return f"{candidate}.png"
    return None


def icon_for_chevron(name):
    if (ITEM_TEX / f"{name}.png").exists():
        return f"items/{name}.png"
    block = block_icon_file(name)
    if block:
        return f"blocks/{block}"
    return None


def ingredient_label(raw):
    if raw.startswith("#"):
        tag = raw[1:]
        tag = tag.split(":", 1)[-1]
        return "Any " + pretty(tag.split("/")[-1])
    if raw.startswith("chevron:"):
        return label_for(raw.split(":", 1)[1])
    return pretty(raw.split(":", 1)[-1])


def ingredient_icon(raw):
    if raw.startswith("chevron:"):
        icon = icon_for_chevron(raw.split(":", 1)[1])
        return f"assets/icons/{icon}" if icon else None
    return None


def recipe_category(name):
    if name.endswith("_core") and name not in ("reactor_core", "city_shield_core"):
        return "Ships"
    if name.endswith("_spawn_egg"):
        return "Mobs"
    if name.startswith("sgc_") and name not in ("sgc_blast_door", "sgc_wall", "sgc_floor", "sgc_light"):
        return "Armour" if name != "sgc_blast_door" else "Building blocks"
    groups = {
        "Gates & travel": {"stargate", "pegasus_stargate", "dhd", "address_book", "iris_control", "transport_rings"},
        "Power & machines": {"naquadah_generator", "reactor_casing", "reactor_core", "reactor_controller",
                             "city_shield_core", "crystal", "control_crystal", "zpm"},
        "Weapons & devices": {"p90", "mp5", "p90_magazine", "mp5_magazine", "staff_weapon", "zat", "ribbon_device",
                              "healing_device", "asgard_beaming_device"},
        "Armour": {"sgc_helmet", "sgc_chestplate", "sgc_leggings", "sgc_boots", "ship_hull"},
        "Building blocks": {"sgc_wall", "sgc_floor", "sgc_light", "sgc_blast_door", "atlantis_wall",
                            "atlantis_floor", "atlantis_light"},
        "Materials": {"naquadah_block", "naquadria_block", "trinium_block", "raw_naquadah_block",
                      "naquadah_ingot_from_blasting", "naquadah_ingot_from_block", "naquadah_ingot_from_smelting",
                      "naquadria_ingot_from_blasting", "naquadria_ingot_from_block", "naquadria_ingot_from_smelting",
                      "trinium_ingot_from_blasting", "trinium_ingot_from_block", "trinium_ingot_from_smelting",
                      "raw_naquadah_from_block"},
    }
    for category, members in groups.items():
        if name in members:
            return category
    return "Building blocks"


def result_name_from_file(name, data):
    result = data.get("result", {})
    rid = result.get("id") if isinstance(result, dict) else result
    if not isinstance(rid, str):
        return None
    return rid.split(":", 1)[-1]


def build_recipes():
    recipes = []
    for path in sorted(RECIPE_DIR.glob("*.json")):
        data = json.loads(path.read_text())
        name = path.stem
        rname = result_name_from_file(name, data) or name
        icon = icon_for_chevron(rname)
        rtype = data.get("type", "")
        entry = {
            "file": name,
            "category": recipe_category(name),
            "resultName": label_for(rname),
            "resultIcon": f"assets/icons/{icon}" if icon else None,
            "resultCount": data.get("result", {}).get("count", 1) if isinstance(data.get("result"), dict) else 1,
            "resultRaw": rname,
        }
        if rtype == "minecraft:crafting_shaped":
            entry["kind"] = "shaped"
            key = data.get("key", {})
            cells = []
            for row in data.get("pattern", []):
                for ch in row:
                    if ch == " ":
                        cells.append(None)
                    else:
                        raw = key.get(ch)
                        if isinstance(raw, dict):
                            raw = raw.get("item") or raw.get("tag") or ""
                        cells.append({"raw": raw, "label": ingredient_label(raw), "icon": ingredient_icon(raw)})
            entry["cells"] = cells
        elif rtype == "minecraft:crafting_shapeless":
            entry["kind"] = "shapeless"
            cells = []
            for ing in data.get("ingredients", []):
                raw = ing.get("item") or ing.get("tag") or "" if isinstance(ing, dict) else str(ing)
                cells.append({"raw": raw, "label": ingredient_label(raw), "icon": ingredient_icon(raw)})
            entry["cells"] = cells
        elif rtype in ("minecraft:smelting", "minecraft:blasting"):
            entry["kind"] = "smelting" if rtype.endswith("smelting") else "blasting"
            raw = data["ingredient"].get("item") or data["ingredient"].get("tag")
            entry["cells"] = [{"raw": raw, "label": ingredient_label(raw), "icon": ingredient_icon(raw)}]
            entry["time"] = data.get("cookingtime")
            entry["xp"] = data.get("experience")
        else:
            entry["kind"] = "other"
            entry["cells"] = []
        recipes.append(entry)
    return recipes


def parse_world_info():
    """Reads real dimension files and gate address lengths."""
    addr_src = (ROOT / "src/main/java/com/chevron/mod/gate/GateAddresses.java").read_text()
    lengths = {}
    for match in re.finditer(r'new GateAddress\("(\w+)",[^;]*?new int\[\]\{([^}]*)\}', addr_src, re.S):
        lengths[match.group(1)] = len([s for s in match.group(2).split(",") if s.strip()])

    material_names = {
        "minecraft:bedrock": None, "minecraft:stone": "stone", "minecraft:dirt": "dirt",
        "minecraft:grass_block": "grass", "chevron:abydos_sandstone": "sandstone",
        "chevron:abydos_sand": "sand", "minecraft:deepslate_tiles": "deepslate tile",
        "minecraft:stone_bricks": "stone brick", "minecraft:sandstone": "sandstone",
        "minecraft:red_sand": "red sand", "minecraft:coarse_dirt": "coarse dirt",
        "minecraft:ice": "ice", "minecraft:snow_block": "snow", "minecraft:gravel": "gravel",
        "minecraft:prismarine": "prismarine", "minecraft:moss_block": "moss",
        "minecraft:grass": "grass", "minecraft:stone_brick": "stone brick",
        "minecraft:podzol": "podzol", "minecraft:clay": "clay",
    }
    info = {}
    for world_id in ("abydos", "chulak", "dakara", "cimmeria", "langara", "lantea", "othala", "celestis", "destiny"):
        path = RES / f"data/chevron/dimension/{world_id}.json"
        surface = []
        if path.exists():
            data = json.loads(path.read_text())
            settings = data.get("generator", {}).get("settings", {})
            if isinstance(settings, dict):
                for layer in settings.get("layers", []):
                    block = layer.get("block", "")
                    readable = material_names.get(block)
                    if readable and readable not in surface:
                        surface.append(readable)
            else:
                surface = ["hills", "trees", "water"]
        sky = ""
        biome = {"abydos": "abydos_desert", "chulak": "chulak_highlands", "dakara": "dakara", "cimmeria": "cimmeria",
                 "langara": "langara", "lantea": "lantea", "othala": "othala_highlands",
                 "celestis": "celestis_city", "destiny": "destiny_hull"}.get(world_id)
        if biome:
            bp = RES / f"data/chevron/worldgen/biome/{biome}.json"
            if bp.exists():
                sky = json.loads(bp.read_text()).get("effects", {}).get("sky_color", "")
        info[world_id] = {"symbols": lengths.get(world_id, 7), "terrain": ", ".join(surface) or "stone", "sky": sky}
    return info


def copy_icons():
    items_out = ASSETS / "icons/items"
    blocks_out = ASSETS / "icons/blocks"
    for folder in (items_out, blocks_out):
        if folder.exists():
            shutil.rmtree(folder)
        folder.mkdir(parents=True, exist_ok=True)
    for png in ITEM_TEX.glob("*.png"):
        shutil.copy2(png, items_out / png.name)
    for png in BLOCK_TEX.glob("*.png"):
        shutil.copy2(png, blocks_out / png.name)


def build_item_gallery():
    items = []
    for model in sorted(MODEL_ITEM_DIR.glob("*.json")):
        name = model.stem
        icon = icon_for_chevron(name)
        if not icon:
            continue
        items.append({"id": name, "name": label_for(name), "icon": f"assets/icons/{icon}"})
    return items


WORLDS = [
    ("abydos", "Abydos", "Desert world of sand over sandstone. The first off-world address most players dial. A sandstone ruin stands near the gate."),
    ("chulak", "Chulak", "Grassy highland world of dirt and stone. Jaffa and First Primes spawn here. A stone hall stands near the gate."),
    ("dakara", "Dakara", "Ancient stone world. Jaffa and a rare System Lord spawn here. A temple arch stands near the gate."),
    ("cimmeria", "Cimmeria", "Highland home of the Tok'ra. Tok'ra spawn in this world. A timber hall stands near the gate."),
    ("langara", "Langara", "Replicator world. Replicators spawn near the gate and in the dark. A lab ruin stands near the gate."),
    ("lantea", "Lantea", "Ocean world with an Atlantis-style platform, city blocks and a tall Atlantis tower near the gate. Wraith and Wraith Queens spawn here."),
    ("othala", "Othala", "Highland home of the Asgard. Asgard wander near the gate. A quartz hall stands near the gate."),
    ("celestis", "Celestis", "Ancient stone-brick city world of the Ori. Ori Priors spawn in darkness. A priory hall stands near the gate."),
    ("destiny", "Destiny", "Dark ancient-hull world with a deepslate tile floor and a hull corridor near the gate. Needs a ZPM and a nine-symbol address."),
]


def html_escape(text):
    return (text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace('"', "&quot;"))


def build_index(recipes, items, world_info, json_count):
    world_cards = []
    for world_id, name, blurb in WORLDS:
        info = world_info.get(world_id, {})
        count = info.get("symbols", 9 if world_id == "destiny" else 8 if world_id == "othala" else 7)
        badges = [f"{count} symbols"]
        if world_id == "destiny":
            badges.append("needs ZPM")
        if info.get("terrain"):
            badges.append(info["terrain"])
        world_cards.append(f"""
        <article class="world-card" id="world-{world_id}">
          <div class="world-top">
            <h3>{html_escape(name)}</h3>
            <span class="world-id">chevron:{world_id}</span>
          </div>
          <p>{html_escape(blurb)}</p>
          <div class="chips">{''.join(f'<span class="chip">{html_escape(b)}</span>' for b in badges)}</div>
          <p class="world-how">DHD button: <b>{html_escape(name)}</b> · Command: <code>/chevron tp {world_id}</code></p>
        </article>""")

    item_tiles = []
    for item in items:
        item_tiles.append(f"""
        <div class="icon-tile" title="{html_escape(item['id'])}">
          <img src="{item['icon']}" alt="{html_escape(item['name'])} icon" loading="lazy" width="64" height="64">
          <span>{html_escape(item['name'])}</span>
        </div>""")

    world_counts = {c: sum(1 for r in recipes if r["category"] == c) for c in sorted({r["category"] for r in recipes})}
    category_order = ["Gates & travel", "Power & machines", "Weapons & devices", "Ships", "Armour",
                      "Building blocks", "Materials", "Mobs"]
    counts_text = ", ".join(f"{c} ({world_counts.get(c, 0)})" for c in category_order if world_counts.get(c))

    page = f"""<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Chevron — Stargate mod for Minecraft 1.21.1 (NeoForge)</title>
  <meta name="description" content="Chevron is an unofficial Stargate mod for Minecraft 1.21.1 on NeoForge. Gates, nine gate worlds, ships, mobs, machines, 70 recipes and full tutorials.">
  <meta property="og:title" content="Chevron — Stargate mod for Minecraft 1.21.1">
  <meta property="og:description" content="Dial the gate. Visit twelve worlds. Fly ships. Build the SGC. Download v{MOD_VERSION}.">
  <meta property="og:image" content="assets/art/hero.png">
  <meta property="og:type" content="website">
  <link rel="stylesheet" href="assets/style.css">
  <link rel="icon" type="image/png" href="assets/icons/items/zpm.png">
</head>
<body>
<a class="skip" href="#main">Skip to content</a>
<header class="nav" id="top">
  <a class="brand" href="#top"><span class="brand-mark"></span> CHEVRON</a>
  <nav aria-label="Main">
    <a href="#about">About</a>
    <a href="#gallery">Gallery</a>
    <a href="api.html">Addon API</a>
    <a href="gallery.html">All screenshots</a>
    <a href="#worlds">Worlds</a>
    <a href="#power">Power</a>
    <a href="#items">Items</a>
    <a href="#recipes">Recipes</a>
    <a href="#tutorials">Tutorials</a>
    <a href="#guide">Test guide</a>
    <a href="#testing">Testing</a>
    <a href="#download">Download</a>
  </nav>
</header>

<main id="main">
  <section class="hero">
    <div class="hero-bg" role="img" aria-label="Concept art of a Stargate with a blue event horizon in a bunker"></div>
    <div class="hero-inner">
      <p class="overline">Minecraft 1.21.1 · NeoForge 21.1.269 · Java 21</p>
      <h1>Dial the gate.</h1>
      <p class="lede">Chevron is an unofficial Stargate mod for Minecraft. Build a Stargate and a DHD. Enter a seven-, eight- or nine-symbol address. Step through to another world. Then build ships, meet the Asgard, fight the Wraith and raise the Atlantis shield.</p>
      <div class="cta-row">
        <a class="btn primary" href="https://github.com/dirtymangotini-byte/stargate-mod/releases/download/v{MOD_VERSION}/chevron-{MOD_VERSION}.jar">Download v{MOD_VERSION} jar</a>
        <a class="btn ghost" href="#tutorials">Start the tutorial</a>
        <a class="btn ghost" href="https://github.com/dirtymangotini-byte/stargate-mod">Source on GitHub</a>
      </div>
      <p class="fine">Concept art below and in the gallery is original art for this project. It is not an in-game screenshot. The full automatic client test suite ran under Xvfb with software OpenGL; screenshots are in the gallery. <a href="#testing">Read what was tested.</a></p>
    </div>
    <div class="stats" aria-label="Mod content numbers">
      <div><b>82</b><span>blocks</span></div>
      <div><b>{len(items)}</b><span>items</span></div>
      <div><b>18</b><span>mobs &amp; entities</span></div>
      <div><b>12</b><span>gate worlds</span></div>
      <div><b>7</b><span>ships</span></div>
      <div><b>{len(recipes)}</b><span>recipes</span></div>
    </div>
  </section>

  <section id="about" class="section">
    <div class="split">
      <div class="split-text">
        <p class="eyebrow">The mod</p>
        <h2>A whole Stargate programme in one jar</h2>
        <p>Chevron grows from a working gate and DHD into a full tech tree. Mine naquadah and trinium. Power the SGC base. Dial twelve worlds, from Abydos and Destiny to the rule worlds Ignis and Tempest and the hidden expedition site. Fight Jaffa, Replicators, Wraith and Ori Priors. Build Death Gliders, Ha'taks and a Daedalus-class cruiser.</p>
        <p>Every address is real in the mod: the DHD and Address Book have buttons for the known destinations, travelers sell address tablets for the rule worlds Ignis and Tempest, and a three-piece address hunt opens the hidden expedition site. You can also type symbols by hand. Nine-chevron addresses (Destiny) need a charged ZPM. The mod adds {len(recipes)} recipes, loot tables and advancements.</p>
        <ul class="check-list">
          <li><b>Gates:</b> Stargate, Pegasus Stargate, DHD, Address Book, Iris, Iris Control.</li>
          <li><b>Worlds:</b> Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala, Celestis, Destiny plus rule worlds Ignis (lava, turns hostile when its treasure is taken) and Tempest (one hazard: lightning under open sky).</li>
          <li><b>Mobs:</b> MALP, Jaffa, First Prime, System Lord, Tok'ra, Replicator, Wraith, Wraith Queen, Asgard, Ori Prior, Desert Pack Beast, Sand Lizard, Pyramid Warden, Arena Champion. Gate-keeper and traveler villagers have Stargate trades.</li>
          <li><b>v0.27.0 follow-up leftovers:</b> FE Defence Turret with 32,000 FE buffer that pulls FE from neighbours and fires at hostile mobs within 12 blocks for 200 FE and 6 damage, plus Lantean pillar, lit glass panel and floor tile decor blocks with recipes and loot. The main features of the six follow-up bundles already shipped in v0.21.0 to v0.23.0.</li>
          <li><b>v0.26.0 endgame and API:</b> rare Ancient gene trait rolled once per player and kept on respawn, shown in the Field Manual; craftable gene scanner and 2-minute gene therapy with a tooltip; gene-locked Ancient outpost control chair with its own power supply that dials the expedition address; dormant ship that only a gene carrier can wake; three-piece address hunt across Abydos, Lantea and Chulak with hidden address; expedition site with three enemy waves, rest point, two reward rooms and a cache hazard to escape; seeded dungeon-run block with title and result screen; public addon API for worlds, gates, trades, galaxy record lines and events, with a doc page and a working example addon that builds in CI.</li>
          <li><b>v0.25.0 worlds and life:</b> own terrain setting, sky and fog per world; large original landmark structure and chest per world (Abydos pyramid and spires, Chulak arena, Lantea Atlantis-block ocean platform, Destiny corridors, Celestis Ori hall); two rule worlds; unique Pyramid Warden and three-phase Arena Champion with Jaffa adds; passive feedable desert pack beast and sand lizard; gate-keeper and traveler professions at structures; galaxy record saved data with raids and a readable Galaxy Record book screen.</li>
          <li><b>Ships:</b> Death Glider, Al'kesh, Ha'tak, Puddle Jumper, Wraith Dart, Hive Ship, Daedalus-class.</li>
          <li><b>v0.24.0 transit:</b> any Chevron ship or another mod's vehicle with a player rider passes an open gate by its bounding box at the event horizon and arrives far side with its riders; Puddle Jumper DHD with a 32-block dial range; ship cloak module that hides the ship to a faint shimmer for ZPM charge each second and turns off with no power; ship cabins keep air on no-air worlds, also with Ad Astra absent; config <code>puddleJumperDhdRange</code>, <code>shipCloakEnabled</code>, <code>shipCloakChargePerSecond</code>.</li>
          <li><b>v0.24.0 transport rings:</b> Ring Panel and Ring Remote with stored glyph address; Ancient and Goa'uld ring styles with own textures and sounds; link limit, owner and guest access list and pairing screen; optional glyph-address dialing off by default so basic use needs no address; Ring Dimensional Module for cross-dimension ring pairs; config <code>ringsLinkLimit</code>, <code>ringsGlyphDialing</code>.</li>
          <li><b>v0.24.0 supergates:</b> large square ring multiblock at configurable <code>supergateRadius</code>, 9-chevron addresses only, ZPM-only cost <code>supergateZpmCost</code>, slow close <code>supergateCloseTicks</code> and a larger horizon that ships pass through, reused from the existing gate code.</li>
          <li><b>v0.23.0 defence:</b> basic and advanced Iris Emitter items with heat and burn-out; iris openness 0 to 15 with redstone control; GDO and transceiver with code, accept/deny/close replies; Gate Shield Emitter and Shield Bypass Transponder; server options return to previous position and preserve inventory; City Shield Core owner, guest list and keep-loaded chunk; <code>/chevron gate return</code> and <code>/chevron shield guest|keep</code>.</li>
          <li><b>v0.23.0 interfaces and computers:</b> Gate Interface block facing a gate, holding FE and giving seven redstone/comparator modes (segment, chevron, wormhole, iris, rotation, incoming, power); ComputerCraft peripheral with address, status, energy, iris, dial and disconnect, events and cooldown rate limits; optional OpenComputers module loaded only when present; short Lua example in the docs.</li>
          <li><b>v0.23.0 integrations:</b> optional Ad Astra bridge for ship cabin air on no-air worlds and world mapping; optional FTB Quests entry points and hooks; FE compatibility unchanged; all optional mods are soft and off with no crash when absent.</li>
          <li><b>v0.22.0 industry:</b> liquid naquadah fluid, bucket and Liquidizer; Crystallizer and crystal geodes; naquadah, trinium and naquadria alloys with uses in range/efficiency crystals, gate upgrade crystal and iris plate; Arc Furnace plates, rods and nugget-efficient ingots; Iris Control tiers 0 to 3.</li>
          <li><b>v0.22.0 power and ZPMs:</b> optional gate energy model (open cost, sustain cost, distance tiers, cross-dimension and 8/9 symbol multipliers, origin/destination/both payment, close on no power) off and cheap by default; ZPM Hub with six slots, charge sharing and 8-block gate range; ZPM-only route setting; low-charge and spent ZPM loot; gate screen audit and <code>/chevron power audit</code>.</li>
          <li><b>v0.21.0 survival start:</b> rare buried and pedestal gate sites in the Overworld, Abydos, Chulak and Lantea with DHD, cartouche, loot chest and some gate-keepers; 6, 7 and 8 symbol cartouches with origin and missing symbols; Address Notebook, Chalk, Chipping Hammer, Address Tablet, Locator Eye, Gate Compass and Gate Map; gate-keeper villager trades.</li>
          <li><b>v0.21.0 gate building and decor:</b> Milky Way, Pegasus, Universe, Tollan and Classic gate families with own limits and flags; six-way Gate Frame multiblock and screwdriver merge; Upgrade Crystal; three look variants, destination-colour glow and particles; one-use Orlin gate; naquadah, trinium and Egyptian decor; gate camouflage; Gate Configurator; naquadah-trinium armour with set bonus; Medical Kit.</li>
          <li><b>v0.20.0 network:</b> galaxies and regions (Milky Way, Pegasus, Ori, Universe), seven/eight/nine symbol rules by gate type and dimension, preferred gate, one-way option, configurable open time, feedback codes, destination chunk load, and config switches for every rule.</li>
          <li><b>v0.20.0 DHD depth:</b> DHD crystal and fuel inventory (sneak + use), 6-to-16 block link range, FE feed into the gate, range, efficiency, extended-address and auto-close crystals, dialing helper highlight, quick Abort button, and the Portable Dialer with a saved address list.</li>
          <li><b>v0.20.0 tools and data packs:</b> <code>/chevron network query|list|rebuild</code>, <code>/chevron power audit</code>, <code>/chevron gate scan|nearest|teleport</code>, <code>/chevron debug givebook</code>, the <code>chevronRandomDialing</code> game rule, data pack files for galaxy, region, symbols, point of origin, address tables, variants and gate generation, block and biome tags, and per-gate one-way and filter settings on the gate screen.</li>
        </ul>
        <p class="small">Third-party work is listed in <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/CREDITS.md">CREDITS.md</a>. Chevron is a non-commercial fan project and is not affiliated with the owners of Stargate.</p>
      </div>
      <figure class="split-art">
        <img src="assets/art/lantea.png" alt="Concept art of a small craft flying over the ocean toward a city on the water" loading="lazy">
        <figcaption>Concept art: a Puddle Jumper on approach to Lantea. Not an in-game screenshot.</figcaption>
      </figure>
    </div>
  </section>

  <section id="gallery" class="section alt">
    <div class="section-head">
      <p class="eyebrow">Gallery</p>
      <h2>Client test screenshots, concept art and real mod textures</h2>
      <p class="section-sub">The first block holds real game-client screenshots from the v0.27.0 test. The large pictures below are original concept art, made for this page. The icon wall uses the real textures shipped in the mod jar.</p>
    </div>
    <div class="gallery-grid">
      <figure class="gallery-card wide">
        <img src="assets/art/hero.png" alt="Concept art of a ring gate with a blue event horizon in a bunker" loading="lazy">
        <figcaption><b>The gate room.</b> Concept art. Not an in-game screenshot.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="assets/art/lantea.png" alt="Concept art of a Puddle Jumper over the ocean near a city" loading="lazy">
        <figcaption><b>Lantea.</b> Concept art. Not an in-game screenshot.</figcaption>
      </figure>
    </div>
    <h3>v0.27.0 client test screenshots</h3>
    <div class="shot-grid">
      <figure><img src="screenshots/client/v27_turret_decor.png" alt="FE Defence Turret firing at a zombie beside Lantean decor blocks" loading="lazy"><figcaption>FE Defence Turret firing at a zombie, beside Lantean pillar, lit glass and floor tile blocks</figcaption></figure>
    </div>
    <h3>v0.26.0 client test screenshots</h3>
    <div class="shot-grid">
      <figure><img src="screenshots/client/v26_manual_endgame.png" alt="Field Manual with gene therapy and address hunt lines" loading="lazy"><figcaption>Field Manual: Ancient gene therapy line and address hunt 3 of 3, hidden address learned</figcaption></figure>
      <figure><img src="screenshots/client/v26_gene_sites.png" alt="Ancient outpost control chair and dormant ship dock" loading="lazy"><figcaption>Ancient outpost building and the dormant ship above its dock</figcaption></figure>
      <figure><img src="screenshots/client/v26_expedition.png" alt="Expedition site wave beacon, rest point and wave enemies" loading="lazy"><figcaption>Expedition site: wave beacon, rest point and first wave enemies</figcaption></figure>
      <figure><img src="screenshots/client/v26_dungeon_run.png" alt="Seeded Dungeon Run result screen" loading="lazy"><figcaption>Seeded Dungeon Run screen: title, address, seed, rooms and result</figcaption></figure>
      <figure><img src="screenshots/client/v26_api_record.png" alt="Galaxy Record screen with addon record line" loading="lazy"><figcaption>Galaxy Record screen with an addon line from the public API</figcaption></figure>
    </div>
    <h3>v0.25.0 client test screenshots</h3>
    <div class="shot-grid">
      <figure><img src="screenshots/client/v25_world_landmarks.png" alt="World landmark blocks row" loading="lazy"><figcaption>World landmark blocks: Abydos, Chulak, Atlantis, Destiny and Ori materials</figcaption></figure>
      <figure><img src="screenshots/client/mob_pack_beast.png" alt="Desert Pack Beast close-up" loading="lazy"><figcaption>Desert Pack Beast, a passive feedable desert animal</figcaption></figure>
      <figure><img src="screenshots/client/mob_sand_lizard.png" alt="Sand Lizard close-up" loading="lazy"><figcaption>Sand Lizard, a small passive feedable desert lizard</figcaption></figure>
      <figure><img src="screenshots/client/mob_pyramid_warden.png" alt="Pyramid Warden close-up" loading="lazy"><figcaption>Pyramid Warden, the unique Abydos landmark boss</figcaption></figure>
      <figure><img src="screenshots/client/mob_arena_boss.png" alt="Arena Champion close-up" loading="lazy"><figcaption>Arena Champion, the three-phase Chulak arena boss</figcaption></figure>
      <figure><img src="screenshots/client/mob_gate_keeper.png" alt="Gate-keeper villager close-up" loading="lazy"><figcaption>Gate-keeper villager at a world structure</figcaption></figure>
      <figure><img src="screenshots/client/mob_traveler.png" alt="Traveler villager close-up" loading="lazy"><figcaption>Traveler villager with Stargate trades</figcaption></figure>
      <figure><img src="screenshots/client/v25_rules_worlds.png" alt="Rule worlds raid and lightning hazard" loading="lazy"><figcaption>Ignis turns hostile with Jaffa raiders; Tempest lightning strikes</figcaption></figure>
      <figure><img src="screenshots/client/v25_galaxy_record.png" alt="Galaxy Record book screen" loading="lazy"><figcaption>Galaxy Record screen with gates, treasures, System Lords and raids</figcaption></figure>
    </div>
    <h3>v0.24.0 client test screenshots</h3>
    <div class="shot-grid">
      <figure><img src="screenshots/client/v24_supergate.png" alt="Supergate frame multiblock with open event horizon" loading="lazy"><figcaption>Supergate open: 40 frame blocks, 9-chevron core and event horizon</figcaption></figure>
      <figure><img src="screenshots/client/v24_pj_dhd.png" alt="Puddle Jumper DHD screen opened from 10 blocks away" loading="lazy"><figcaption>Puddle Jumper DHD screen with a 32-block dial range</figcaption></figure>
      <figure><img src="screenshots/client/v24_cloak.png" alt="Normal ship beside a cloaked ship shimmer" loading="lazy"><figcaption>Normal Puddle Jumper beside a cloaked one</figcaption></figure>
      <figure><img src="screenshots/client/v24_rings.png" alt="Ancient and Goa'uld rings, Ring Panel, Ring Remote and dimensional module" loading="lazy"><figcaption>Ancient and Goa'uld rings, Ring Panel and new items</figcaption></figure>
      <figure><img src="screenshots/client/v24_ring_screen.png" alt="Transport Rings pairing screen with link row and guest controls" loading="lazy"><figcaption>Transport Rings pairing screen from the Ring Panel</figcaption></figure>
    </div>
    <h3>v0.23.0 client test screenshots</h3>
    <p class="small center">Real client under Xvfb with software OpenGL, joined to a local test server. Captions say which feature each picture shows. <a href="gallery.html"><b>Open the full single-link screenshot gallery of every feature →</b></a></p>
    <div class="gallery-grid">
      <figure class="gallery-card">
        <img src="screenshots/client/v23_defence.png" alt="Stargate with tier 2 iris, Gate Interface and City Shield Core" loading="lazy">
        <figcaption><b>Defence scene.</b> Stargate with iris, Gate Interface and City Shield Core.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/client/v23_interface.png" alt="Gate Interface after a right-click showing the new mode in the action bar" loading="lazy">
        <figcaption><b>Gate Interface.</b> Right-click cycles the mode; action bar shows mode, signal and gate.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/client/v23_gdo_reply.png" alt="GDO accept reply on screen after clicking the gate" loading="lazy">
        <figcaption><b>GDO reply.</b> GDO accepted; the iris opens and the reply shows on screen.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/client/v23_shield.png" alt="Gate shield raised by the shield emitter" loading="lazy">
        <figcaption><b>Gate shield.</b> Raised shield blocks dials and travel until a bypass is carried.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/client/v23_city_shield.png" alt="City Shield Core with owner, guests and keep-loaded option" loading="lazy">
        <figcaption><b>City Shield Core.</b> Owner, guest list and keep-chunk-loaded option.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/client/v23_items.png" alt="Inventory with iris emitters, GDO, transceiver, shield emitter, bypass, interface and core" loading="lazy">
        <figcaption><b>New items.</b> Iris basic and advanced, GDO, transceiver, shield emitter, bypass, interface and core.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/01_malp_screen.png" alt="MALP remote screen in the game client with seven control buttons" loading="lazy">
        <figcaption><b>MALP remote screen.</b> All seven buttons fit inside the screen.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/overlay_1.png" alt="MALP remote screen with the MALP stopped overlay" loading="lazy">
        <figcaption><b>MALP remote screen.</b> The Stop button shows the &quot;MALP stopped.&quot; overlay.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/02_malp_scan_chat.png" alt="Chat output from the MALP remote Scan button" loading="lazy">
        <figcaption><b>MALP remote screen.</b> Scan prints health, position and light in chat.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/03_dhd_screen.png" alt="DHD screen with address buttons and the access row" loading="lazy">
        <figcaption><b>DHD access buttons.</b> The screen fits and the &quot;Overworld&quot; label is visible.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/04_dhd_allowed.png" alt="DHD screen after the Allow button was clicked" loading="lazy">
        <figcaption><b>DHD access buttons.</b> Allow adds the typed player, here Guest.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/05_dhd_removed.png" alt="DHD screen after the Remove button was clicked" loading="lazy">
        <figcaption><b>DHD access buttons.</b> Remove works without retyping the name.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/06_dhd_locked.png" alt="DHD screen after the Lock button was clicked" loading="lazy">
        <figcaption><b>DHD access buttons.</b> Lock turns lockdown on and becomes Unlock.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/07_dhd_unlocked.png" alt="DHD screen after the Unlock button was clicked" loading="lazy">
        <figcaption><b>DHD access buttons.</b> Unlock turns lockdown off again.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/08_dhd_dialing.png" alt="DHD screen dialling Abydos" loading="lazy">
        <figcaption><b>Gate ripple.</b> Dialling Abydos from the DHD; chevron one is encoded.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/09_gate_open_no_ripple.png" alt="Open Abydos gate before the ripple test" loading="lazy">
        <figcaption><b>Gate ripple.</b> The open Abydos gate before the ripple test.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/11_ripple_abydos_b.png" alt="Ripple overlay on the open Abydos gate" loading="lazy">
        <figcaption><b>Gate ripple.</b> Ripple on the open gate, 16 ticks left.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/12_ripple_abydos_c.png" alt="Ripple overlay on the open Abydos gate" loading="lazy">
        <figcaption><b>Gate ripple.</b> Ripple on the open gate, 12 ticks left.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/13_ripple_abydos_late.png" alt="Late ripple overlay on the open Abydos gate" loading="lazy">
        <figcaption><b>Gate ripple.</b> Ripple on the open gate, 8 ticks left.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/14_after_ripple.png" alt="Open Abydos gate after the ripple cleared" loading="lazy">
        <figcaption><b>Gate ripple.</b> The ripple is gone at 0 ticks; the gate stays open.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/20_ship_shield_message.png" alt="Ship shield actionbar message in the game client" loading="lazy">
        <figcaption><b>Ship shield messages.</b> A hit shows the shield message, here 24 of 30.</figcaption>
      </figure>
      <figure class="gallery-card">
        <img src="screenshots/v0.18.0/21_ship_shield_down.png" alt="Ship shield down actionbar message in the game client" loading="lazy">
        <figcaption><b>Ship shield messages.</b> The last hit shows &quot;Ship shield down!&quot;.</figcaption>
      </figure>
    </div>
    <p class="small center">The rest of the game still needs a person to play it on a PC and check the remaining screens, keys, sounds, particles, mobs, ships and tooltips.</p>
  </section>

  <section id="worlds" class="section">
    <div class="section-head">
      <p class="eyebrow">Gate worlds</p>
      <h2>Nine worlds through the gate</h2>
      <p class="section-sub">Every gate world has a fixed return gate and DHD at its landing site. Gate worlds are flat preset worlds. The Overworld is the tenth button, for the gate you build yourself.</p>
    </div>
    <div class="world-grid">{''.join(world_cards)}</div>
    <div class="callout">
      <b>How to dial a world:</b> press the world button on the DHD and then <b>Dial</b>. Or stand within 16 blocks of a gate and run <code>/chevron dial &lt;world id&gt;</code>. To visit without dialling, use <code>/chevron tp &lt;world id&gt;</code>. Destiny needs a ZPM with at least 10% charge in your inventory.
    </div>
  </section>

  <section id="power" class="section alt">
    <div class="section-head">
      <p class="eyebrow">Tech mod power</p>
      <h2>Works with NeoForge Energy (FE)</h2>
      <p class="section-sub">Chevron uses the built-in NeoForge Energy capability. Any mod with FE cables, batteries or machines can pull power from our generator and reactor. Any FE source can fill them and charge your ZPM. No tech mod is required to install Chevron.</p>
    </div>
    <div class="world-grid">
      <article class="world-card">
        <div class="world-top"><h3>Naquadah Generator</h3><span class="world-id">40 FE per tick</span></div>
        <p>Burns naquadah fuel to make FE. It keeps the redstone signal and fuels the reactor as before. Buffer: 100,000 FE. Pushes up to 80 FE per tick to adjacent FE blocks. Accepts up to 1,000 FE per tick from other mods.</p>
        <div class="chips"><span class="chip">Naquadah ingot: 48,000 FE</span><span class="chip">Raw naquadah: 24,000 FE</span><span class="chip">Naquadah block: 432,000 FE</span></div>
      </article>
      <article class="world-card">
        <div class="world-top"><h3>Naquadah Reactor</h3><span class="world-id">400 FE per tick</span></div>
        <p>While online, the reactor controller makes 400 FE per tick. Buffer: 1,000,000 FE. Pushes up to 400 FE per tick to adjacent FE blocks. Accepts up to 4,000 FE per tick from other mods. It still needs the 3×3 casing wall, the core and a fuelled generator within 6 blocks to start.</p>
        <div class="chips"><span class="chip">Buffer: 1,000,000 FE</span><span class="chip">Push: 400 FE/t</span><span class="chip">Standard FE capability</span></div>
      </article>
      <article class="world-card">
        <div class="world-top"><h3>ZPM charging</h3><span class="world-id">200 FE per 0.1%</span></div>
        <p>Hold a ZPM and right-click a generator or an online reactor. It charges from that block's FE buffer at 200 FE for each 0.1% of charge. One Destiny dial costs 10%, so 20,000 FE. A full charge from empty costs 200,000 FE.</p>
        <div class="chips"><span class="chip">10% = 20,000 FE</span><span class="chip">Full = 200,000 FE</span><span class="chip">Works with stored FE</span></div>
      </article>
    </div>
    <div class="callout">
      <b>FE mods to try:</b> Mekanism, Powah, Applied Energistics 2, Extreme Reactors, Flux Networks, Immersive Engineering, Ender IO, and Create: Crafts &amp; Additions or Create: New Age. Base Create uses rotation (stress), not FE, so connect it through an FE bridge addon. Chevron also publishes common material tags (<code>c:ingots/naquadah</code>, <code>c:ingots/trinium</code>, <code>c:ingots/naquadria</code>, raw materials, ores and storage blocks) so other mods' machines and recipes can use our metals.<br><br>
      <b>Machines on FE:</b> when an FE source is next to them, the <b>Transport Rings</b>, <b>Iris Control</b> and <b>City Shield Core</b> each fill their own FE buffer by one pull per tick, at the source's transfer rate. Costs come from the buffer: rings 5,000 FE per teleport (buffer 20,000 FE), iris 1,000 FE per move (buffer 5,000 FE), city shield 10,000 FE to raise plus 100 FE per second while raised (buffer 100,000 FE). If the buffer is too low, the action fails with a message that says how much FE it holds and that it is charging. A raised shield whose buffer runs empty lowers and tells nearby players. With no adjacent FE source, these blocks work free as before.<br><br>
      <b>In-game info:</b> hover over the rings, iris control, city shield core, generator, reactor controller or a ZPM to see its FE buffer, charging rule and costs in the item tooltip.<br><br>
      <b>Config file:</b> server owners can change FE rates, buffer sizes, costs, gate open time, ship hull and crash damage, reactor max heat and relay values in <code>config/chevron-common.toml</code> or the in-game config screen (Options &gt; Mods &gt; Chevron &gt; Config). Tooltips and messages read the configured values. Defaults are the values shown on this page.<br><br>
      <b>Automated check:</b> <code>tools/run_fe_selftest.sh</code> starts a headless server and checks 138 items, including the v0.21.0 checks, the v0.22.0 checks for industry, alloys and ZPM power, the v0.23.0 checks for defence, interfaces and optional integrations, the v0.24.0 checks for ships and vehicles through gates, Puddle Jumper DHD range, ship cloak power, cabin air, ring styles, access list and link limit, ring transport, glyph mode and Ring Remote, dimensional module, supergate multiblock, ZPM-only 9-chevron dial and slow close with ships, the v0.25.0 checks for world profiles, landmark structures, Ignis and Tempest rules, passive wildlife, bosses, villagers, galaxy record and raids, and the v0.26.0 checks for the gene trait, therapy, control chair, dormant ship, address hunt, expedition waves, rest point and cache hazard, seeded dungeon runs, addon registry, events and no-addon baseline. All 138 pass. <code>tools/run_crossmod_fe_test.sh</code> loads <b>Powah 6.2.10</b> and its libraries and passes 31 of 31 checks: Chevron generator to Powah cell (200 FE in 5 ticks) and Powah cell to Chevron generator (40 FE).<br><br>
      <b>Client smoke test (Xvfb, software OpenGL):</b> a real client joined a local test server and checked the MALP remote screen (all 7 buttons, Forward/Stop/Scan, link), DHD access buttons (Allow, Remove, Lock, Unlock with mouse clicks), dialling Abydos and the ripple on the open gate, and ship shield actionbar messages down to &quot;Ship shield down!&quot;. It found and fixed DHD scale-to-fit and mouse mapping, DHD name persistence, 7/8-symbol dial prefix, a clipped address label, and ship shield message, recharge-delay and close-range bullet issues. The run used no audio (OpenAL failed).<br><br>
      <b>Still not tested in a game client:</b> the rest of the screens, key bindings, the field manual, config screen, JEI/Jade/EMI plugins, tooltips, sounds, particles, terrain in play, mob AI beyond the hostile ship stand-off and ship flight have only been compiled and checked on a headless server or not viewed. No person played the game manually. Jade and EMI were compiled against their APIs but not run with those mods installed. The held-gun arm pose has not been seen in a game client.
    </div>
  </section>

  <section id="items" class="section">
    <div class="section-head">
      <p class="eyebrow">Items</p>
      <h2>{len(items)} items, real jar textures</h2>
      <p class="section-sub">These are the actual 16×16 item textures from the mod, scaled up. Blocks also have block items.</p>
    </div>
    <div class="icon-grid">{''.join(item_tiles)}</div>
    <p class="small center">Need the full block catalogue? Open the <b>Chevron</b> creative tab in game, or read the <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/README.md">README</a>.</p>
  </section>

  <section id="recipes" class="section alt">
    <div class="section-head">
      <p class="eyebrow">Crafting</p>
      <h2>Every recipe in the mod</h2>
      <p class="section-sub">All {len(recipes)} recipe files, drawn from the real recipe data. Use the search box or the category buttons. {html_escape(counts_text)}.</p>
    </div>
    <div class="recipe-controls">
      <label class="search-wrap">
        <span class="sr-only">Search recipes</span>
        <input id="recipe-search" type="search" placeholder="Search: stargate, zpm, puddle jumper, naquadah…" autocomplete="off">
      </label>
      <div class="filter-row" id="recipe-filters" role="group" aria-label="Recipe categories">
        <button class="filter active" data-filter="All">All <span>{len(recipes)}</span></button>
        {''.join(f'<button class="filter" data-filter="{html_escape(c)}">{html_escape(c)} <span>{world_counts[c]}</span></button>' for c in category_order if c in world_counts)}
      </div>
    </div>
    <p class="small" id="recipe-count" aria-live="polite"></p>
    <div class="recipe-grid" id="recipe-grid"></div>
    <p class="empty" id="recipe-empty" hidden>No recipe matches that search. Try another word.</p>
    <div class="callout">
      <b>How to read a card:</b> a 3×3 grid is a crafting table pattern. Rows and columns do not have to line up with the table edge; put the shape anywhere in the grid. A flat row means a shapeless recipe. Smelting uses a furnace and blasting uses a blast furnace. Grey text chips are vanilla Minecraft items. Icon chips are Chevron items.
    </div>
  </section>

  <section id="tutorials" class="section">
    <div class="section-head">
      <p class="eyebrow">Tutorials</p>
      <h2>From first launch to your first fleet</h2>
      <p class="section-sub">Short, plain steps for each part of the mod. Commands need cheats or operator rights unless you are the server owner.</p>
    </div>

    <div class="tutorial-grid">
      <article class="tutorial-card">
        <span class="step">01</span>
        <h3>Install and start</h3>
        <ol>
          <li>Install NeoForge 21.1.269 for Minecraft 1.21.1. Use Minecraft Java Edition on a PC. Phones cannot run Java Edition mods.</li>
          <li>Start the NeoForge 1.21.1 profile once, then close the game.</li>
          <li>Put <code>chevron-{MOD_VERSION}.jar</code> in your <code>mods</code> folder. On Windows that is <code>%APPDATA%\\.minecraft\\mods</code>.</li>
          <li>Start the profile with Java 21. Open <b>Mods</b> and check for <b>Chevron {MOD_VERSION}</b>.</li>
          <li>Find the <b>Chevron</b> creative tab. For survival, read the materials step below.</li>
        </ol>
      </article>

      <article class="tutorial-card">
        <span class="step">02</span>
        <h3>Build and dial a Stargate</h3>
        <ol>
          <li>Craft a <b>Stargate</b> from naquadah blocks and a <b>DHD</b>. Naquadah ingots come from smelting raw naquadah, which you mine from naquadah ore.</li>
          <li>Place the Stargate on flat ground. Place the DHD within six blocks of the gate. The DHD searches up to six blocks for the nearest gate.</li>
          <li>Right-click the DHD. Press an address button, then <b>Dial</b>. You can also pick symbols by hand: the dial screen has nine symbol slots.</li>
          <li>Wait for the chevrons to lock. Walk into the blue event horizon to travel.</li>
          <li>Right-click the DHD and press <b>Close</b> to shut the wormhole. <code>/chevron close</code> also works when you stand near a gate.</li>
        </ol>
        <p class="tip"><b>Iris:</b> place an <b>Iris Control</b> block within 12 blocks of the gate and right-click it to open or close the iris. <code>/chevron iris</code> does the same. A closed iris blocks travel.</p>
      </article>

      <article class="tutorial-card">
        <span class="step">03</span>
        <h3>Nine chevrons and Destiny</h3>
        <ol>
          <li>Craft a <b>ZPM</b>. Charge it to full. A fresh ZPM in the creative tab is ready. To charge one in survival, hold it and right-click an online reactor or a generator with FE stored (200 FE per 0.1%), or let an FE mod fill the machine first.</li>
          <li>Keep the ZPM in your inventory. Dial <b>Destiny</b> from the DHD, or stand near a gate and run <code>/chevron dial destiny</code>.</li>
          <li>Check that the ZPM loses 10% charge. Each successful nine-chevron dial costs 10%.</li>
          <li>Walk through to the dark Destiny world. Use the return DHD there to get home. <code>/chevron tp destiny</code> jumps there directly for operators.</li>
        </ol>
        <p class="tip"><b>Messages:</b> a wrong nine-symbol address shows “That nine-chevron address is wrong.” No charged ZPM shows “A nine-chevron address needs a ZPM with at least 10% charge.”</p>
      </article>

      <article class="tutorial-card">
        <span class="step">04</span>
        <h3>Survive and gather</h3>
        <ol>
          <li>Mine <b>naquadah ore</b>, <b>trinium ore</b> and <b>naquadria ore</b> in the Overworld. Naquadah and trinium need an iron pickaxe or better. Naquadria needs a diamond pickaxe or better.</li>
          <li>Smelt or blast raw ore into ingots. Nine ingots make a block; a block gives nine ingots back.</li>
          <li>Raw naquadah also makes a <b>Block of Raw Naquadah</b>: nine raw naquadah, and nine back.</li>
          <li>Abydos gives <b>Abydos Sand</b> and <b>Abydos Sandstone</b> by mining. Those two blocks have no crafting recipe.</li>
          <li>Craft <b>crystals</b> and a <b>Control Crystal</b> for machines. Craft a <b>ZPM</b> for nine-chevron dialling.</li>
        </ol>
      </article>

      <article class="tutorial-card">
        <span class="step">05</span>
        <h3>Power: generator, reactor and FE</h3>
        <ol>
          <li>Place a <b>Naquadah Generator</b>. Right-click it with a fuel item: a naquadah ingot adds 60 seconds (48,000 FE), raw naquadah adds 30 seconds (24,000 FE), and a naquadah block adds 9 minutes (432,000 FE).</li>
          <li>The generator makes 40 FE per tick, holds 100,000 FE, and pushes up to 80 FE per tick into adjacent FE cables, batteries or machines. It still sends a redstone signal while fuelled.</li>
          <li>Build a <b>3×3 wall</b> with eight <b>Reactor Casings</b> around one <b>Reactor Core</b> in the centre. Place a <b>Reactor Controller</b> on the ground in front of the centre block, with a fuelled generator within six blocks.</li>
          <li>Right-click the controller to start the reactor. While online it makes 400 FE per tick, holds 1,000,000 FE, and pushes up to 400 FE per tick to adjacent FE blocks.</li>
          <li><b>FE from other mods:</b> the generator, reactor, relay and dialing computer accept FE from cables and expose the standard FE capability on all sides. The ZPM has an FE item capability, so other mods' cables and chargers can fill it.</li>
          <li><b>Power Relay:</b> stores 5,000 FE and pushes 200 FE per tick to neighbours. Sneak + right-click empty hand within 16 blocks of another relay to link them; linked relays balance FE. Reactor heat rises while online, halves output at 75% and overheats at 100% until it cools to 50%.</li>
          <li><b>Charge a ZPM:</b> hold a ZPM and right-click a generator or an online reactor. It takes 200 FE from the block's buffer for each 0.1% of ZPM charge (20,000 FE for 10%, 200,000 FE from empty to full).</li>
        </ol>
        <p class="tip">Base Create uses rotation, not FE. Use Create: Crafts &amp; Additions or Create: New Age as the FE bridge. Mekanism, Powah, AE2, Extreme Reactors, Flux Networks, Immersive Engineering and Ender IO all speak FE.</p>
      </article>

      <article class="tutorial-card">
        <span class="step">06</span>
        <h3>Rings, iris and city shield</h3>
        <ol>
          <li><b>Transport Rings:</b> place two <b>Transport Rings Platforms</b> within 64 blocks of each other, in the same dimension. Stand on one and right-click it. After a two-second charge, every living entity on the platform moves to the other one. The other platform must be within 32 blocks left/right and 32 blocks up of the first. With an FE source next to the platform, the platform charges its 20,000 FE buffer from the source once per tick (at the source's transfer rate) and each jump costs 5,000 FE from the buffer. If the buffer has less, you get a clear message and nothing happens; wait for it to charge. With no FE source it is free. Hover over the item to see these numbers.</li>
          <li><b>Iris Control:</b> place it within 12 blocks of a Stargate and right-click to toggle the iris. The chat message says if the iris is open or closed. With an FE source next to the console, the console charges its 5,000 FE buffer once per tick and each move costs 1,000 FE from the buffer; if the buffer has less, you get a clear message and the iris does not move. With no FE source it is free.</li>
          <li><b>City Shield Core:</b> right-click to raise a 24-block shield zone. Hostile mobs inside it take damage. Right-click again to lower it. It has no dome model and does not stop projectiles. With an FE source next to the core, the core charges its 100,000 FE buffer once per tick. Raising costs 10,000 FE from the buffer and the raised shield drains 100 FE per second from it. If the buffer cannot pay, the shield does not raise, or lowers and tells nearby players when it runs out. With no FE source it is free.</li>
          <li><b>SGC Blast Door:</b> craft it from SGC blocks to close off your base.</li>
        </ol>
      </article>

      <article class="tutorial-card wide">
        <span class="step">07</span>
        <h3>Ships: build the hull, launch the core</h3>
        <ol>
          <li>Craft a <b>ship core</b> and a stack of <b>Ship Hull</b> blocks. Place the core where you want the ship to sit.</li>
          <li>Fill a box around the core with Ship Hull blocks. The box is centred on the core left and right, goes forward and back from the core, and starts at the core's height. You need at least the minimum number of hull blocks shown in the table.</li>
          <li>Right-click the core. If there is enough hull, the hull and core are used up and the ship spawns. You are placed in the pilot seat. If there is not enough hull, the chat tells you how many it found and how many it needs.</li>
          <li>Pilot controls: <b>W / S</b> thrust, <b>A / D</b> turn, <b>Shift</b> descends while flying. Right-click the ship to board it again.</li>
          <li><b>Puddle Jumper gate travel:</b> fly a piloted Puddle Jumper into an open, active, linked Stargate. The pilot and riders go through to the other gate.</li>
        </ol>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Ship</th><th>Core block</th><th>Hull needed</th><th>Build box (width × height × length)</th><th>Notes</th></tr></thead>
            <tbody>
              <tr><td>Death Glider</td><td>Death Glider Core</td><td>10</td><td>3 × 2 × 5</td><td>Fast small fighter</td></tr>
              <tr><td>Al'kesh</td><td>Al'kesh Core</td><td>24</td><td>5 × 4 × 7</td><td>Mid-size bomber</td></tr>
              <tr><td>Ha'tak</td><td>Ha'tak Core</td><td>48</td><td>7 × 6 × 9</td><td>Large mothership</td></tr>
              <tr><td>Puddle Jumper</td><td>Puddle Jumper Core</td><td>12</td><td>3 × 2 × 5</td><td>Can fly through gates</td></tr>
              <tr><td>Wraith Dart</td><td>Wraith Dart Core</td><td>10</td><td>3 × 2 × 5</td><td>Fast Wraith fighter</td></tr>
              <tr><td>Hive Ship</td><td>Hive Ship Core</td><td>56</td><td>7 × 6 × 9</td><td>Largest Wraith ship</td></tr>
              <tr><td>Daedalus-class</td><td>Daedalus Core</td><td>44</td><td>7 × 5 × 9</td><td>Earth cruiser</td></tr>
            </tbody>
          </table>
        </div>
        <p class="tip">Every ship can use a Stargate when piloted. Press <b>G</b> to fire the ship weapon (damage 6 to 14 by ship). Ships have hull health: crashes hurt the hull, right-click with a Ship Hull block repairs 25 points, and large ships carry 2-4 players. Shift-right-click opens the 27-slot cargo hold. Use <code>/chevron ship recall</code> to bring the nearest ship to you.</p>
      </article>

      <article class="tutorial-card">
        <span class="step">08</span>
        <h3>Weapons, armour and devices</h3>
        <ol>
          <li><b>P90 and MP5:</b> hold right-click to fire bullets. Each gun holds 30 rounds and starts empty. Craft a normal or AP magazine and press <b>R</b> to reload. Attach a Gun Scope or Gun Suppressor by holding it in one hand, the gun in the other, sneaking and right-clicking. Throw a Grenade, fire the Staff Weapon plasma bolt, use the Zat three-hit stun combo, and wear the full SGC armour set for 20% damage reduction plus a small speed boost.</li>
          <li><b>Staff Weapon, Zat'nik'tel, Ribbon Device, Goa'uld Healing Device:</b> craft and right-click to use. The P90 and MP5 have no ammo system yet.</li>
          <li><b>Asgard Beaming Device:</b> right-click to beam yourself to the block you are looking at, up to 32 blocks away. Sneak and right-click a mob within 16 blocks to beam that mob to the block you look at.</li>
          <li>Beaming fails with a message when the target chunk is not loaded, the line of sight is blocked, or there is no room to stand (it needs a solid floor below and two empty blocks of space).</li>
          <li>The device has a 10-second cooldown (200 ticks). It works within one dimension.</li>
        </ol>
      </article>

      <article class="tutorial-card">
        <span class="step">09</span>
        <h3>Mobs and where to find them</h3>
        <ul class="plain-list">
          <li><b>MALP</b> — peaceful rover.</li>
          <li><b>Jaffa, First Prime, System Lord</b> — hostile. Use spawn eggs or <code>/summon</code>.</li>
          <li><b>Tok'ra</b> — peaceful healer. Spawns in Cimmeria.</li>
          <li><b>Replicator</b> — hostile. Spawns in Langara, in light level 7 or less.</li>
          <li><b>Wraith and Wraith Queen</b> — hostile. Use spawn eggs or <code>/summon</code>.</li>
          <li><b>Asgard</b> — peaceful. Spawn in Othala.</li>
          <li><b>Ori Prior</b> — hostile, melee only. Spawns in Celestis, in light level 7 or less.</li>
        </ul>
        <p class="tip">Wraith, Wraith Queens, Jaffa and Goa'uld do not spawn naturally yet. Every mob has a spawn egg, and the spawn egg recipes are in the recipe grid above.</p>
      </article>

      <article class="tutorial-card">
        <span class="step">10</span>
        <h3>Commands</h3>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Command</th><th>What it does</th></tr></thead>
            <tbody>
              <tr><td><code>/chevron dial &lt;address&gt;</code></td><td>Dials from the gate within 16 blocks of you. Addresses: abydos, chulak, dakara, cimmeria, langara, lantea, othala, celestis, destiny, overworld. Destiny needs a charged ZPM in your inventory.</td></tr>
              <tr><td><code>/chevron close</code></td><td>Closes the nearby gate.</td></tr>
              <tr><td><code>/chevron iris</code></td><td>Opens or closes the nearby gate's iris.</td></tr>
              <tr><td><code>/chevron tp &lt;world&gt;</code></td><td>Teleports you to the landing site of that gate world: abydos, chulak, dakara, cimmeria, langara, lantea, othala, celestis, destiny or overworld.</td></tr>
            </tbody>
          </table>
        </div>
      </article>
    </div>
  </section>

  <section id="guide" class="section">
    <div class="section-head">
      <p class="eyebrow">Test guide</p>
      <h2>Check the build on your PC</h2>
      <p class="section-sub">The full automatic client test suite ran under Xvfb with software OpenGL; screenshots are in the gallery. The full client checklist still needs a person on a PC. A full written guide is in <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/TESTING.md">TESTING.md</a>.</p>
    </div>
    <div class="two-col">
      <div class="panel">
        <h3>Client checklist (PC with a display)</h3>
        <ol>
          <li>Install the jar, start Minecraft 1.21.1 with NeoForge 21.1.269, and check <b>Mods</b> for Chevron {MOD_VERSION}. Check the new config screen under Options &gt; Mods &gt; Chevron &gt; Config.</li>
          <li><b>Living gate:</b> dial from a DHD. On the far side check the incoming warning sound/light, vortex particles, the 30-second open time, the shutdown warning and sound, the DHD Close and Recent buttons, and sneak + right-click on a DHD to close.</li>
          <li><b>Access:</b> try <code>/chevron gate allow</code>, <code>/chevron gate lockdown on</code> and <code>/chevron gate info</code>. As another player check you cannot dial, travel or break blocks within 8 blocks of a locked gate. Check the owner, allowed players, team and operators can.</li>
          <li><b>Dialing Computer:</b> place one near a gate, feed it FE and apply redstone. Check it dials the stored address for 500 FE and closes the gate when power drops.</li>
          <li><b>Worlds:</b> dial all nine existing worlds plus Ignis and Tempest. Check own terrain profile, sky and fog, the large landmark structure and chest per world, Ignis turning hostile when its forge treasure is taken, Tempest lightning under open sky, the rule-world addresses, and that a revisit does not rebuild. Read an Address Note and dial its random symbols.</li>
          <li><b>Field Manual and advancements:</b> open the manual, turn all 8 pages, and check the new advancement path. Craft Refined Naquadah and check the upgraded Stargate/DHD/ZPM/ship core recipes.</li>
          <li><b>Guns and gear:</b> hold a P90 or MP5 and check the third-person forward arm hold and the first-person lowered, tilted angle. Try AP magazines, scope and suppressor attachment, grenade, staff bolt, zat combo, healing device cure, and full SGC armour damage reduction.</li>
          <li><b>Mobs:</b> check Jaffa fireballs and squad alerts, Wraith feeding and Queen enrage, Ori Prior bolts/debuffs, Replicator split, and Asgard blind/teleport defence.</li>
          <li><b>Ships:</b> crash for hull damage, repair with Ship Hull, carry 2-4 players in a large ship, hear engine sound, and try <code>/chevron ship recall</code> and <code>/chevron ship repair</code>.</li>
          <li><b>Power:</b> take the reactor past 75% and 100% heat, fuel the generator with Refined Naquadah, link two Power Relays, charge a ZPM through an FE cable and relay, and test redstone on the Iris Control.</li>
          <li>Check the JEI info pages. If Jade or EMI is installed, check their Chevron info. Full steps are in TESTING.md.</li>
        </ol>
      </div>
      <div class="panel">
        <h3>Admin test helpers and scripts</h3>
        <ul>
          <li><code>/chevron rig</code>, <code>/chevron fe &lt;amount&gt;</code>, <code>/chevron zpm</code>, <code>/chevron rig_model</code>.</li>
          <li><code>/chevron gate allow &lt;player&gt;</code>, <code>/chevron gate remove &lt;player&gt;</code>, <code>/chevron gate lockdown &lt;on|off&gt;</code>, <code>/chevron gate info</code>.</li>
          <li><code>/chevron ship recall</code>, <code>/chevron ship repair</code>.</li>
          <li><code>tools/run_fe_selftest.sh</code>: 30 headless checks without other mods.</li>
          <li><code>tools/run_crossmod_fe_test.sh</code>: 31 checks with Powah 6.2.10 loaded; checks FE transfer in both directions.</li>
          <li><code>python3 tools/audit_registry.py</code>: registry and resource audit.</li>
          <li>Config values are in <code>config/chevron-common.toml</code> or the in-game config screen.</li>
        </ul>
      </div>
    </div>
  </section>

  <section id="testing" class="section alt">
    <div class="section-head">
      <p class="eyebrow">Honest status</p>
      <h2>What was tested, and what was not</h2>
    </div>
    <div class="two-col">
      <div class="panel good">
        <h3>Checked on the build machine</h3>
        <ul>
          <li><code>./gradlew build</code> passes and makes <code>chevron-{MOD_VERSION}.jar</code>.</li>
          <li>The audit script passes for all 63 blocks, {len(items)} items, 13 entities, {len(recipes)} recipe files and {json_count} JSON files. Every block has a loot table, blockstate and block item. Every item has a recipe or a world source. Every mob has a spawn egg.</li>
          <li>The FE energy capability is registered on the generator, reactor, power relay and dialing computer, plus an FE item capability for the ZPM.</li>
          <li><code>tools/run_fe_selftest.sh</code> passes 138 headless checks: the base checks, the v0.17 to v0.21.0 checks, the v0.22.0 checks for industry and ZPM power, the v0.23.0 checks for defence and interfaces, the v0.24.0 checks for ship and vehicle gate travel, Puddle Jumper DHD range, ship cloak, cabin air, ring styles and assets, access list and link limit, ring transport, glyph mode, dimensional module, supergate multiblock, ZPM cost and slow close, the v0.25.0 checks for world profiles and sky/fog, landmark structures, rule worlds, Tempest hazard, Ignis treasure hostility and raid, passive feedable wildlife, bosses with phases and adds, gate-keeper and traveler NPCs, galaxy record tracking and raids, and the v0.26.0 checks for gene trait, gene therapy, outpost control chair, dormant ship, Address Book sites, address hunt, fragment loot sources, expedition site, waves and rest, cache hazard, seeded dungeon runs, addon API registry, events, record line and no-addon baseline, and the v0.27.0 checks for the FE defence turret (registration, firing, cooldown, no-power, FE pull) and Lantean decor registry and resources.</li>
          <li><code>tools/run_crossmod_fe_test.sh</code> loads Chevron with <b>Powah 6.2.10</b> (plus cloth-config and GuideME) and passes 31 of 31 checks, including <b>cross_mod_fe_transfer</b>: a fuelled Chevron generator pushed 200 FE into a real Powah energy cell in 5 ticks, and FE moved back from the Powah cell into a Chevron generator (40 FE). The downloaded jars are removed after the test; Chevron does not bundle Powah.</li>
          <li>A headless 1.21.1 NeoForge server loaded the mod, the data pack and the noise gate worlds, and reached <b>Done</b> with no errors. The test stopped the server by timeout.</li>
        </ul>
      </div>
      <div class="panel warn">
        <h3>Never tested in a game client</h3>
        <ul>
          <li>A real client ran under Xvfb with software OpenGL and joined a local test server, but no person played manually. The 362-check suite passed all 362 checks, including screens, DHD flows, gate travel into Abydos, planet discovery, Cartouche and MALP reading, generated worlds and villages, world naming, mob and ship close-ups, weapon shots, TaCZ optional fallback, MALP remote, ships, shields, tools, commands, the v0.25.0 worlds, wildlife, bosses, rule worlds and galaxy record, and the v0.26.0 Field Manual gene and hunt lines, gene items, gene-locked sites, expedition site, seeded dungeon run screen and addon API record line, and the v0.27.0 FE defence turret firing at a zombie beside Lantean decor blocks. Audio was not available (OpenAL failed).</li>
          <li>Most blocks, items, mobs, ships, worlds, recipes, advancements, sounds, textures, models, screens and actions from v0.1.0 to v0.27.0 have not been seen or used in play. The four optional mods (ComputerCraft, OpenComputers, Ad Astra, FTB Quests) were not installed; the tests only prove the game loads and runs with each absent and every integration off.</li>
          <li>Living gate behaviour beyond dial and ripple, the dialing computer, noise terrain, loot chests, random addresses, the field manual, config screen, mob AI beyond the hostile ship stand-off, ship hull, combat gear, reactor heat, relays, redstone iris, ship shield effects and ore tooltips all need a real play test on a PC.</li>
          <li>Jade and EMI plugins were compiled against their APIs but not run with those mods installed. Cross-mod FE is proven with Powah in both directions; other FE mods need a play test.</li>
          <li>Held-gun arm pose was compiled only and has not been seen in a game client.</li>
          <li>No full manual client play test has been done. Use the client checklist in the test guide above.</li>
        </ul>
      </div>
    </div>
  </section>

  <section id="download" class="section">
    <div class="download-card">
      <div>
        <p class="eyebrow">Download</p>
        <h2>Chevron v{MOD_VERSION}</h2>
        <p>Minecraft Java 1.21.1 · NeoForge 21.1.269 or newer 21.1.x · Java 21 · PC only.</p>
        <div class="cta-row">
          <a class="btn primary" href="https://github.com/dirtymangotini-byte/stargate-mod/releases/download/v{MOD_VERSION}/chevron-{MOD_VERSION}.jar">Download chevron-{MOD_VERSION}.jar</a>
          <a class="btn ghost" href="https://github.com/dirtymangotini-byte/stargate-mod/releases">All releases</a>
          <a class="btn ghost" href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/CHANGELOG.md">Changelog</a>
        </div>
      </div>
      <div class="release-notes">
        <h3>Release notes</h3>
        <p>v0.19.0 adds planet discovery (show worlds start unknown, manual DHD entry, hardcoded show addresses, generated worlds with civilization, era, biome and village, Cartouche stones, DHD history, MALP Cartouche reading and world naming), rebuilt show-style mob models, retaken ship close-ups with a shield-hit shot and combat shot, weapon held and firing shots, and an optional TaCZ dependency with a safe plain-item fallback. v0.18.1 fixes destination gate loading so gate travel opens the far gate without `/chevron tp`. v0.18.0 adds the MALP remote (link, control screen and scan), gate logs plus DHD access buttons and `/chevron gate list|log`, the live `/chevron selftest` command, ship shields and hostile ship AI with `/chevron ship enemy`, event-horizon travel ripples, comparator output on gates and dialling blocks, and clear pickaxe tiers with tooltips, with 30 base checks and 31 Powah checks. It includes all v0.17.0 content: the living Stargate (incoming warning, vortex, timer, shutdown, DHD Close and history), gate access control and room protection, the Dialing Computer, noise terrain for all nine gate worlds, landmark loot chests and random Address Notes, Refined Naquadah progression and ten advancements, the 8-page Field Manual, faction AI, ship hull and repair, AP ammo and gun attachments, grenades, staff bolts, Zat combos, armour set bonus, reactor heat, wireless Power Relays, ZPM FE charging, redstone iris, data-pack gate addresses, six new sounds, optional Jade/EMI/JEI info, an in-game config screen and the two-way Powah FE test.</p>
        <p>v0.16.0 added gun ammo and reload (R), ship weapons (G) and cargo holds, gate travel for all ships, city shield projectile blocking, natural mob spawns, gate-world landmarks, FE config values, optional JEI info pages, admin helpers and the test guide. v0.15.0 added FE tooltips and the 9-check FE self-test. v0.14.0 added FE buffers and costs for the rings, iris console and city shield core. v0.13.0 connected Chevron to NeoForge Energy.</p>
        <p class="small">The automatic client suite passed 344 of 344 checks under Xvfb with 111 screenshots. No person has played the full manual checklist yet, and the real TaCZ path was not run without TaCZ installed. The release notes and changelog say this plainly.</p>
      </div>
    </div>
  </section>
</main>

<footer class="footer">
  <div class="footer-inner">
    <div>
      <a class="brand" href="#top"><span class="brand-mark"></span> CHEVRON</a>
      <p>Unofficial Stargate mod for Minecraft 1.21.1 on NeoForge. Made as a non-commercial fan project. Stargate and its names belong to their owners.</p>
    </div>
    <div class="footer-links">
      <a href="https://github.com/dirtymangotini-byte/stargate-mod">GitHub</a>
      <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/README.md">README</a>
      <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/CHANGELOG.md">Changelog</a>
      <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/CREDITS.md">Credits</a>
      <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/LICENSE">Licence</a>
    </div>
    <p class="footer-fine">Code and original assets are MIT. Third-party work and its licences are in CREDITS.md. The adapted Simple Planes portion remains LGPL-3.0. Concept art on this page is original art, not in-game screenshots.</p>
  </div>
</footer>
<script src="assets/recipes.js"></script>
<script src="assets/app.js"></script>
</body>
</html>
"""
    return page


def main():
    copy_icons()
    items = build_item_gallery()
    recipes = build_recipes()
    world_info = parse_world_info()
    ASSETS.mkdir(parents=True, exist_ok=True)
    json_count = len(list((RES / "assets").rglob("*.json"))) + len(list((RES / "data").rglob("*.json")))
    (DOCS / "index.html").write_text(build_index(recipes, items, world_info, json_count))
    (ASSETS / "recipes.js").write_text("window.CHEVRON_RECIPES = " + json.dumps(recipes, indent=1) + ";\n")
    (DOCS / ".nojekyll").write_text("")
    unresolved = [r["file"] for r in recipes if not r["resultIcon"]]
    print(f"Site generated: {len(items)} item icons, {len(recipes)} recipes, version {MOD_VERSION}")
    if unresolved:
        print("Recipes without a Chevron result icon:", ", ".join(unresolved))


if __name__ == "__main__":
    main()
