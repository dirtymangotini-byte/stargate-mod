# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Website: <https://dirtymangotini-byte.github.io/stargate-mod/>
- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Latest release: v0.15.0 — FE tooltips and a 9-check FE self-test

v0.15.0 adds in-game FE tooltips for Chevron machines and ZPMs, and extends the headless FE self-test to 9 checks with shield drain and power message checks. v0.14.0 added FE buffers for the Transport Rings, Iris Control and City Shield Core and respects each source's transfer rate.

v0.13.0 connected Chevron power to the standard power system of NeoForge tech mods: **NeoForge Energy (FE)**. FE is the common power unit used by Mekanism, Powah, Applied Energistics 2, Extreme Reactors, Flux Networks, Immersive Engineering, Ender IO and many others. Chevron uses only NeoForge's own energy API, so no tech mod is required to install or run Chevron.

- **Naquadah Generator** now makes **40 FE per tick** while fuelled. Buffer: 100,000 FE. It pushes up to 80 FE per tick into adjacent FE blocks and accepts up to 1,000 FE per tick from other mods. Fuel values are unchanged: naquadah ingot 48,000 FE, raw naquadah 24,000 FE, naquadah block 432,000 FE. It still sends a redstone signal and still powers the reactor.
- **Naquadah Reactor** (controller) now makes **400 FE per tick** while online. Buffer: 1,000,000 FE. It pushes up to 400 FE per tick into adjacent FE blocks and accepts up to 4,000 FE per tick from other mods. It still needs the 3×3 casing wall, core and a fuelled generator within six blocks to start.
- **ZPM charging with FE**: hold a ZPM and right-click a generator or an online reactor. It charges from that block's FE buffer at **200 FE per 0.1% charge**. One Destiny dial (10%) costs 20,000 FE. A full charge from empty costs 200,000 FE. If the buffer is too low, the chat shows a clear message.
- **Common material tags**: ingots, raw materials, ores, ore-in-ground tags and storage blocks for naquadah, naquadria and trinium are published under `c:` tags (`c:ingots/naquadah`, `c:raw_materials/trinium`, `c:ores/naquadria`, `c:storage_blocks/naquadah` and more), so other mods' machines and recipes can use our metals.
- **Create note**: base Create uses rotation (stress), not FE. Connect it with Create: Crafts & Additions or Create: New Age, which bridge rotation to FE. Chevron then works with those bridges through the normal FE capability.
- **Machines on FE**: when an FE source (cable, battery, generator) is next to them, **Transport Rings**, **Iris Control** and the **City Shield Core** each charge their own FE buffer by one pull per tick, at the source's transfer rate. Costs are paid from that buffer: **Transport Rings** 5,000 FE per teleport (buffer 20,000 FE), **Iris Control** 1,000 FE per iris move (buffer 5,000 FE), and the **City Shield Core** 10,000 FE to raise plus 100 FE per second while raised (buffer 100,000 FE). If the buffer is too low, the action fails with a clear message that says how much FE the buffer has and that it is charging; a raised shield whose buffer runs empty lowers and tells nearby players. With no adjacent FE source these blocks work free as before.
- **FE transfer rate respected**: a single FE pull never calls `extractEnergy` more than once per source, so a source or cable with a low transfer rate sets the charging speed. A 5,000 FE jump from an 80 FE/t generator takes about 63 ticks to fill the buffer.
- **Tooltips in game**: hover over the Transport Rings, Iris Control, City Shield Core, Naquadah Generator, Reactor Controller or a ZPM to see its FE buffer, output or charging rule and costs. The tooltip text is in `en_us.json` and can be translated.
- **Automated FE check (v0.15.0, 9 checks)**: `tools/run_fe_selftest.sh` runs a headless server and checks: generator pushes 40 FE/t to a neighbour, online reactor pushes 400 FE/t, ZPM charging takes 200 FE per 0.1% (with the 199 FE edge case), a single consumer pull respects the source's per-call limit, the rings buffer charges at the source rate, the iris console buffer charges and pays its 1,000 FE cost, the shield core buffer charges, pays its 10,000 FE raise cost and refills further, an active shield drains 100 FE per second and lowers when the buffer cannot pay, and the four power failure messages use the right language text with the right numbers. It writes `build/chevron-selftest.txt` and exits non-zero on failure.
- **Not tested with another mod yet**: the FE layer compiles and loads on the headless server, but no cable or machine from another mod has been connected in a running game.

## v0.12.0 (complete content set, v0.1.0 to v0.12.0)

This is the full v1.0 content set built across twelve phases. It adds 9-chevron addresses, the Destiny gate world and a full registry and survival-reachability audit.

- **9-chevron addresses**: gate addresses accept 7, 8 or 9 symbols. The dial screen has nine symbol slots. A wrong nine-symbol address shows a clear error message.
- **ZPM requirement**: dialling a nine-chevron address needs a ZPM with at least 10% charge in the dialler's inventory. Dialling uses 10% charge. Without a suitable ZPM it shows a clear message and does not dial.
- **Destiny**: a new gate world with a dark ancient-hull sky, deepslate tile floor, fixed gate and DHD. Dial it with the **Destiny** button on the DHD, `/chevron dial destiny` near a gate, or `/chevron tp destiny`.
- **Website**: <https://dirtymangotini-byte.github.io/stargate-mod/> shows the mod with original concept art, real jar item textures, all 64 recipe files, world guides and step-by-step tutorials. The site is built from `tools/generate_site.py` into `docs/`.
- **Audit pass**: `tools/audit_registry.py` checks all 36 blocks, 67 items and 12 entities. Every block has a loot table, blockstate and block item. Every item has a recipe or a world mining source. Every mob has a spawn egg. Every item and entity has a language key. All 325 JSON files parse and every model reference exists.
- **Audit fixes**: added recipes for Block of Raw Naquadah and Raw Naquadah, a block model and blockstate for the Pegasus Stargate, and blockstates for the Puddle Jumper, Wraith Dart, Hive Ship and Daedalus cores.
- DHD and Address Book screen holds ten addresses in one row: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala, Celestis, Destiny and Overworld.
- **Reuse**: v0.11.0 and v0.12.0 add no new third-party code. Reuse is unchanged from v0.5.0: Bren-Reforged Unofficial (MIT) for gun patterns and Simple Planes (LGPL-3.0; adapted portion stays LGPL-3.0) for seat and pilot input patterns.

### Complete content list

- **Gates**: Stargate, Pegasus Stargate, DHD, Address Book, Iris. Seven-, eight- and nine-symbol addresses. Off-world dialling, iris, kawoosh and travel.
- **Gate worlds**: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea (ocean platform), Othala, Celestis, Destiny. Each has a fixed return gate and DHD.
- **Blocks**: naquadah, naquadria and trinium ores and blocks, Abydos sand and sandstone, Ship Hull, SGC wall/floor/light/blast door/iris console, Atlantis wall/floor/light, City Shield Core, Naquadah Generator, Naquadah Reactor multiblock, Transport Rings Platform, Stargate, Pegasus Stargate, DHD, ship cores (Death Glider, Al'kesh, Ha'tak, Puddle Jumper, Wraith Dart, Hive Ship, Daedalus).
- **Items**: crystals and control crystal, ZPM, P90, MP5, SGC armour set, Staff Weapon, Zat'nik'tel, Ribbon Device, Goa'uld Healing Device, Asgard Beaming Device, spawn eggs for every mob, raw metals and ingots.
- **Mobs**: MALP rover (peaceful), Jaffa, First Prime, System Lord, Tok'ra (peaceful healer), Replicator, Wraith, Wraith Queen, Asgard (peaceful), Ori Prior.
- **Ships**: Death Glider, Al'kesh, Ha'tak, Puddle Jumper (gate-capable), Wraith Dart, Hive Ship, Daedalus-class.
- **Recipes and advancements**: 64 recipe files (58 results), loot tables, block tags and advancements for gate building, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala, Celestis, Destiny, ships, ZPM and the Sheppard-style milestones.
- **Sounds**: 13 original Ogg sound effects.

### Known limits in v0.12.0

- The Ori Prior has melee AI only. It does not use ranged powers or conversion.
- Wraith, Wraith Queens, Jaffa and Goa'uld do not spawn naturally. Use spawn eggs or `/summon`. Tok'ra spawn in Cimmeria, Replicators in Langara, Asgard in Othala and Ori Priors in Celestis.
- The Asgard are peaceful and wander only. The Asgard Beaming Device works within one dimension and needs a clear line of sight.
- Ships have no weapons or storage. The Daedalus-class and Wraith Dart have no extra systems yet. Only a piloted Puddle Jumper uses gates.
- The city shield is an area effect around the core block. It has no dome model and does not block projectiles.
- Gate worlds are flat preset worlds. Each fixed site has a gate, DHD and prepared floor.
- The P90 and MP5 have no ammo system. The MALP rover has no storage or remote control.
- Iron tools cannot mine naquadria; use a diamond pickaxe or better.

## Requirements

- Minecraft Java Edition **1.21.1**
- NeoForge **21.1.269** (the mod requires 21.1.269 or a newer 21.1.x build)
- Java **21** (Minecraft 1.21.1 already needs Java 21)
- A PC with a display to play. A phone cannot run this Java Edition mod.

## Install

1. Install NeoForge 21.1.269 for Minecraft 1.21.1. Use the official installer from <https://neoforged.net/> and choose **Install client**.
2. Start the NeoForge 1.21.1 profile once, then close the game.
3. Open your Minecraft folder (`%APPDATA%\.minecraft` on Windows, `~/Library/Application Support/minecraft` on macOS, `~/.minecraft` on Linux).
4. Put `chevron-0.15.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.15.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.15.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and open the DHD. Check that ten address buttons fit in one row.
2. Enter a wrong nine-symbol address and check the clear error message. Press **Destiny** with no ZPM in your inventory and check the ZPM message.
3. Put a charged **ZPM** in your inventory. Press **Destiny** and **Dial**. Check that 10% charge is used, nine chevrons lock, and walking through lands you in the dark Destiny world with deepslate tiles. Check the return DHD and `/chevron tp destiny`.
4. Check the new **Block of Raw Naquadah** recipe (9 raw naquadah, and 9 back) and the **Pegasus Stargate** base model.
5. **FE check:** with an FE tech mod installed, put an FE cable or battery next to a fuelled **Naquadah Generator** and check that it receives 40 FE per tick. Start the **reactor** and check that it outputs 400 FE per tick. Hold a **ZPM** and right-click the generator or online reactor. Check that it charges (200 FE per 0.1%) and that a ZPM with 0% charge drains 20,000 FE to reach 10%.
6. **Machine FE check (v0.15.0):** put an FE cable or battery next to a **Transport Rings** platform, an **Iris Control** console, and a **City Shield Core**. Check that each fills its buffer at the source's transfer rate, that rings cost 5,000 FE per jump, iris 1,000 FE per move, and the shield 10,000 FE to raise plus 100 FE per second. Try a low source and check the clear charging message and dropped shield message. Hover over the items and check the FE tooltip lines. Run `tools/run_fe_selftest.sh` to repeat the 9 headless checks.
7. Do a full pass over earlier phases: dial each gate world, craft each ship core and fly each ship, use the P90/MP5, SGC armour, staff weapons, devices, beaming, city shield and mobs. Check that every creative tab item has a recipe or a world source. The included `python3 tools/audit_registry.py` repeats the registry and resource audit.

## What was tested

The cloud build machine has no display. For v0.12.0:

- `./gradlew build` compiles the mod and packages `chevron-0.15.0.jar`.
- `python3 tools/audit_registry.py` passes: 36 blocks, 67 items, 12 entities, 58 recipe results, 325 JSON files. All loot tables, blockstates, recipes, language keys and model references exist.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack, including the Destiny dimension, and reached **Done** with no errors. It was stopped by timeout after the test.
- `tools/run_fe_selftest.sh` passes 9 of 9 checks. The FE tooltips compile and load, but they were **not viewed in a game client**.
- **No game client was started and no player joined the test server.** No block, item, mob, ship, world, recipe, advancement, sound, texture, model, screen or gameplay action from **any version, v0.1.0 to v0.12.0**, has been seen or exercised in a running game. The mod has only been compiled, resource-audited and loaded on a headless server. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

## Build from source

You need JDK 21 and network access for the first build.

```bash
./gradlew build
```

The jar is written to `build/libs/chevron-<version>.jar`.

The build uses NeoForge's binary development jar (`disableRecompilation = true` in `build.gradle`), so it does not decompile Minecraft. This keeps builds fast and works on small build machines.

To edit generated assets, install Pillow and ffmpeg, then run:

```bash
python3 tools/generate_assets.py
python3 tools/audit_registry.py
```

## Planned phases

| Phase | Version | Content |
| --- | --- | --- |
| 0 | v0.1.0 | Project foundation and first jar |
| 1 | v0.2.0 | Milky Way gate, DHD, dialling, Abydos world, ores |
| 2 | v0.3.0 | SGC base, power, crystals, transport rings, MALP |
| 3 | v0.4.0 | Chulak, Jaffa, Goa'uld, staff weapon, Zat, devices |
| 4 | v0.5.0 | Death Glider, Al'kesh, Ha'tak, P90, MP5, SGC armour, Dakara |
| 5 | v0.6.0 | Tok'ra, Replicators, Cimmeria, Langara |
| 6 | v0.7.0 | Pegasus gate, Lantea/Atlantis, city blocks, shield, Puddle Jumper |
| 7 | v0.8.0 | Wraith, Wraith Queen, Wraith Dart, Hive ship |
| 8 | v0.9.0 | Asgard, Othala, beaming, Daedalus-class, 8-chevron addresses |
| 9 | v0.10.0 | Ori Priors and Celestis |
| 10 | v0.11.0 | 9-chevron addresses and Destiny |
| 11 | v0.12.0 | Final audit, fixes, full docs and release |

## Licence

Code and original assets: MIT. Third-party work and its licences are listed in [CREDITS.md](CREDITS.md); the adapted Simple Planes portion remains LGPL-3.0. See [LICENSE](LICENSE). Stargate is a trademark of its respective owners. This is a non-commercial fan project.
