# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Website: <https://dirtymangotini-byte.github.io/stargate-mod/>
- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)
- Addon API guide: [API.md](API.md)

## Latest release: v0.27.0 — follow-up bundle leftovers

v0.27.0 closes the last optional pieces from the six follow-up bundles planned after v0.26.0. The main features of those bundles (world gate discovery, gate frames and families, iris and GDO defence, FE gate power and ZPM hubs, liquid naquadah and alloys, the Gate Interface and computer bridge, optional integrations, naquadah armour, medical kit and Egyptian decor) already shipped in v0.21.0 to v0.23.0. This release adds a craftable FE **Defence Turret** (32,000 FE buffer, pulls FE from neighbours, fires every 20 ticks at the nearest hostile mob within 12 blocks for 6 damage and 200 FE per shot, lit state, particles and right-click status) and three **Lantean decor** blocks: pillar, lit glass panel and floor tile, each with a recipe and loot table.

- **Defence Turret (v0.27.0)**: `defence_turret` block and block entity with 32,000 FE capacity, 200 FE shot cost, 6 damage, 12-block range and 20-tick cooldown. It pulls up to 500 FE per tick from adjacent FE blocks (limited by the source), refuses to fire at 0 FE, and shows its status on right-click. Recipe uses refined naquadah, trinium alloy, redstone block and control crystal.
- **Lantean decor (v0.27.0)**: `lantean_pillar`, `lantean_glass` and `lantean_tile` with original textures, recipes, loot tables, block tags and creative-tab entries.
- **Tests (v0.27.0)**: 6 new headless `v27_*` checks (total 138) and 2 new client records (total 362) with 117 screenshots. Registry audit: 82 blocks, 178 items, 18 entities, 159 recipe results, 725 JSON files.

## Previous release: v0.26.0 — endgame and API

v0.26.0 closes Gap 12 (endgame chain) and the rest of Gap 11 (addon API). A rare Ancient gene trait rolls once per player, stays on the player through respawn and shows in the Field Manual. A craftable gene scanner reads a player, and a craftable gene therapy lets a non-carrier pass gene locks for 2:00, then wears off; the tooltip states the time. Two gene-locked sites exist in the world: an Ancient outpost with a control chair that dials the hidden expedition address from its own power supply, and a dormant ship that only a gene carrier can wake; once awake it flies and passes gates like any ship. Both sites appear in the Address Book once found. A three-piece address hunt places fragments in the Abydos and Lantea landmark chests and the Chulak Arena Champion drop; all three combine into one hidden address and progress shows in the Field Manual. The hidden address dials the expedition site, with three enemy waves, a rest point between waves, two reward rooms and a deepest cache whose loot starts a collapse hazard the player must escape. A seeded dungeon-run block generates the same run from the same address and seed and opens a title and result screen. One small public API package registers worlds, gates, trades and galaxy record lines and documents six events; a working example addon builds in CI, and nothing changes when no addon is registered.

- **Gene trait and therapy (v0.26.0)**: `GeneTrait` rolls a 35% carrier chance once on first join or first gate use, stores it on the player, copies it on respawn and syncs it to the Field Manual. Craftable `gene_scanner` reads a player in chat. Craftable `gene_therapy` grants gene access for 2:00 (2400 ticks), shows the remaining time and wears off; the tooltip says "Grants gene access for 2:00. Then it wears off." The Field Manual shows the plain gene line and address hunt line on every page.
- **Gene-locked places (v0.26.0)**: Abydos gains an Ancient outpost with `control_chair`, a block entity with its own 4000 FE supply (recharges 10 FE/tick) that dials the hidden expedition address for 500 FE, gene carriers only. Lantea gains a dock with a dormant Ancient ship; only a gene carrier can wake it, and the woken ship flies and passes gates. Both `ancient_outpost` and `dormant_ship` addresses appear in the Address Book once discovered.
- **Address hunt (v0.26.0)**: three fragments in three worlds: Abydos landmark chest (`address_fragment_one`), Lantea landmark chest (`address_fragment_two`) and the Chulak Arena Champion drop (`address_fragment_three`). Combine all three (craft the Hidden Address Slate or use it) to learn the hidden `expedition` address. The Field Manual shows progress as `Address hunt: n/3 fragments`.
- **Expedition site (v0.26.0)**: the new `chevron:expedition` world holds one gate-reached site with three wave beacons (three enemies per wave, next wave locked until the last is cleared), a rest point that heals between waves, a reward chest room and a deepest room with `expedition_cache`. Looting the cache gives the relic loot and starts a 160-tick escape hazard: stay inside 14 blocks and take 8 damage; leave and you are safe.
- **Seeded dungeon runs (v0.26.0)**: `dungeon_run` block stores an address and seed; right-click with an address tablet sets the address, right-click with an empty hand generates the run and opens the `DungeonRunScreen` with title, seed, rooms and result. Same address and seed always give the same run.
- **Addon API (v0.26.0)**: one package, `com.chevron.mod.api`, with `ChevronApi` and `ChevronAddon`. Register worlds, gates, villager trades and galaxy record lines; listen to `GATE_TRAVEL`, `TREASURE_TAKEN`, `RAID_STARTED`, `GENE_ROLLED`, `DUNGEON_RUN_STARTED` and `GALAXY_RECORD_READ`. Guide in [API.md](API.md) and on the site. Working example in `examples/example-addon`; the release workflow builds it with `./gradlew -p examples/example-addon build`. With nothing registered, addresses, trades, galaxy record text and events stay at the base behaviour.
- **Tests (v0.26.0)**: 16 new headless `v26_*` checks (total 133) and 16 new client steps (7 explicit checks, 4 wait checks and 5 screenshots), so the total is 360 with 116 screenshots. Registry audit: 78 blocks, 174 items, 18 entities, 155 recipe results, 705 JSON files.

### ComputerCraft Lua example

```lua
local gate = peripheral.find("chevron_gate")
if gate then
  print("Address: " .. gate.address())
  print("Status: " .. gate.status())
  print("Energy: " .. tostring(gate.energy()))
  print("Iris open: " .. gate.iris("open"))
  local ok, why = gate.dial("abydos")
  print("Dial: " .. tostring(ok) .. " " .. tostring(why))
  os.sleep(2)
  print("Disconnect: " .. gate.disconnect())
end
```

- **Scope (v0.23.0)**: closes Gap 6, Gap 5 and Gap 18 from `docs/stargate-mods-review.md`. All code and art are new.

## v0.12.0 (complete content set, v0.1.0 to v0.12.0)

This is the full v1.0 content set built across twelve phases. It adds 9-chevron addresses, the Destiny gate world and a full registry and survival-reachability audit.

- **9-chevron addresses**: gate addresses accept 7, 8 or 9 symbols. The dial screen has nine symbol slots. A wrong nine-symbol address shows a clear error message.
- **ZPM requirement**: dialling a nine-chevron address needs a ZPM with at least 10% charge in the dialler's inventory. Dialling uses 10% charge. Without a suitable ZPM it shows a clear message and does not dial.
- **Destiny**: a new gate world with a dark ancient-hull sky, deepslate tile floor, fixed gate and DHD. Dial it with the **Destiny** button on the DHD, `/chevron dial destiny` near a gate, or `/chevron tp destiny`.
- **Website**: <https://dirtymangotini-byte.github.io/stargate-mod/> shows the mod with v0.19.0 client test screenshots, original concept art, real jar item textures, all 64 recipe files, world guides and step-by-step tutorials. The full single-link client gallery is <https://dirtymangotini-byte.github.io/stargate-mod/gallery.html>. The site is built from `tools/generate_site.py` into `docs/`.
- **Audit pass**: `tools/audit_registry.py` checks all 71 blocks, 161 items and 17 entities. Every block has a loot table, blockstate and block item. Every item has a recipe or a world mining source. Every mob has a spawn egg. Every item and entity has a language key. All 654 JSON files parse and every model reference exists.
- **Audit fixes**: added recipes for Block of Raw Naquadah and Raw Naquadah, a block model and blockstate for the Pegasus Stargate, and blockstates for the Puddle Jumper, Wraith Dart, Hive Ship and Daedalus cores.
- DHD and Address Book screen holds ten addresses in one row: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala, Celestis, Destiny and Overworld.
- **Reuse**: v0.11.0 and v0.12.0 add no new third-party code. Reuse is unchanged from v0.5.0: Bren-Reforged Unofficial (MIT) for gun patterns and Simple Planes (LGPL-3.0; adapted portion stays LGPL-3.0) for seat and pilot input patterns.

### Complete content list

- **Gates**: Stargate, Pegasus Stargate, DHD, Address Book, Iris. Seven-, eight- and nine-symbol addresses. Off-world dialling, iris, kawoosh and travel.
- **Gate worlds**: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea (ocean platform), Othala, Celestis, Destiny, plus rule worlds Ignis (lava world, turns hostile when its forge treasure is taken) and Tempest (one clear hazard: lightning under open sky). Each has a fixed return gate, DHD and a large landmark structure with a landmark chest.
- **Blocks**: naquadah, naquadria and trinium ores and blocks, Abydos sand and sandstone, Ship Hull, SGC wall/floor/light/blast door/iris console, Atlantis wall/floor/light, City Shield Core, Naquadah Generator, Naquadah Reactor multiblock, Transport Rings Platform, Stargate, Pegasus Stargate, DHD, ship cores (Death Glider, Al'kesh, Ha'tak, Puddle Jumper, Wraith Dart, Hive Ship, Daedalus).
- **Items**: crystals and control crystal, ZPM, P90, MP5, SGC armour set, Staff Weapon, Zat'nik'tel, Ribbon Device, Goa'uld Healing Device, Asgard Beaming Device, spawn eggs for every mob, raw metals and ingots.
- **Mobs**: MALP rover (peaceful), Jaffa, First Prime, System Lord, Tok'ra (peaceful healer), Replicator, Wraith, Wraith Queen, Asgard (peaceful), Ori Prior.
- **Ships**: Death Glider, Al'kesh, Ha'tak, Puddle Jumper (gate-capable), Wraith Dart, Hive Ship, Daedalus-class.
- **Recipes and advancements**: 64 recipe files (58 results), loot tables, block tags and advancements for gate building, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala, Celestis, Destiny, ships, ZPM and the Sheppard-style milestones.
- **Sounds**: 13 original Ogg sound effects.

### Known limits in v0.19.0

- **Client tests used a virtual display.** The automatic client suite runs under Xvfb with software OpenGL, not on a physical GPU or with a person at a PC. It has 344 checks: all 344 pass. The suite covers the main screens, chat output, DHD flows, planet discovery, Cartouche and MALP reading, generated worlds and villages, world naming, mob close-ups, ship close-ups and shield flash, weapon shots, TaCZ optional presence, MALP remote, ships, shields, tools, commands and the v0.25.0 worlds, wildlife, bosses, rule worlds and galaxy record; key bindings in play, JEI/Jade/EMI plugins, sounds, particles in play, terrain exploration, mob AI beyond the hostile ship stand-off and ship flight still need a real PC play test. See [TESTING.md](TESTING.md).
- **TaCZ is not installed in the build environment.** The optional dependency is declared and the plain-item fallback is tested. The real TaCZ reflection path needs a PC with TaCZ installed.
- **Show worlds start unknown.** The DHD no longer lists a show world until the player discovers its address (for example from a Cartouche) or dials it by hand. Generated worlds are hash-mapped onto the eight gate dimensions and get a village, not a new dimension.
- Held-gun arm pose has automatic first-person and third-person client screenshots, but no person has judged it on a PC.
- Gate worlds use the overworld noise terrain with a fixed Chevron biome for each world. They are not bespoke terrain shapes.
- Unknown addresses map by hash onto the eight seven/eight-symbol gate worlds and build a generated village there. They do not create new dimensions. Destiny stays a nine-symbol address.
- Jade and EMI plugins were compiled against their APIs but not run with those mods installed.
- Cross-mod FE is proven automatically only with Powah 6.2.10 in both directions. Other FE mods and item chargers need a play test.
- The MALP rover has a remote control and scan, but no storage.
- Ship shields recharge over time and do not use FE.
- The client run did not play audio: OpenAL failed to open a device in the test environment. Ship shield particles and hand-play feel still need a real PC check.

## Requirements

- Minecraft Java Edition **1.21.1**
- NeoForge **21.1.269** (the mod requires 21.1.269 or a newer 21.1.x build)
- Java **21** (Minecraft 1.21.1 already needs Java 21)
- A PC with a display to play. A phone cannot run this Java Edition mod.

## Install

1. Install NeoForge 21.1.269 for Minecraft 1.21.1. Use the official installer from <https://neoforged.net/> and choose **Install client**.
2. Start the NeoForge 1.21.1 profile once, then close the game.
3. Open your Minecraft folder (`%APPDATA%\.minecraft` on Windows, `~/Library/Application Support/minecraft` on macOS, `~/.minecraft` on Linux).
4. Put `chevron-0.19.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.19.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.19.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and open the DHD. Check that the Address Book is empty at first (show worlds start unknown). Type the Abydos glyphs by hand and press Dial to discover it. Then open a **Cartouche** in a generated village and check the show addresses appear. Name a discovered world and check the name on the DHD and in the Address Book. Check the new mob models, ship close-ups, weapon held/firing shots and the optional TaCZ entry in the Mods list.
2. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and open the DHD. Check that ten address buttons fit in one row.
2. Enter a wrong nine-symbol address and check the clear error message. Press **Destiny** with no ZPM in your inventory and check the ZPM message.
3. Put a charged **ZPM** in your inventory. Press **Destiny** and **Dial**. Check that 10% charge is used, nine chevrons lock, and walking through lands you in the dark Destiny world with deepslate tiles. Check the return DHD and `/chevron tp destiny`.
4. Check the new **Block of Raw Naquadah** recipe (9 raw naquadah, and 9 back) and the **Pegasus Stargate** base model.
5. **FE check:** with an FE tech mod installed, put an FE cable or battery next to a fuelled **Naquadah Generator** and check that it receives 40 FE per tick. Start the **reactor** and check that it outputs 400 FE per tick. Hold a **ZPM** and right-click the generator or online reactor. Check that it charges (200 FE per 0.1%) and that a ZPM with 0% charge drains 20,000 FE to reach 10%.
6. **Machine FE check (v0.15.0 and later):** put an FE cable or battery next to a **Transport Rings** platform, an **Iris Control** console, and a **City Shield Core**. Check that each fills its buffer at the source's transfer rate, that rings cost 5,000 FE per jump, iris 1,000 FE per move, and the shield 10,000 FE to raise plus 100 FE per second. Try a low source and check the clear charging message and dropped shield message. Hover over the items and check the FE tooltip lines. Run `tools/run_fe_selftest.sh` to repeat the 30 headless checks, or `tools/run_crossmod_fe_test.sh` for the 31-check Powah run.
7. **v0.17.1 checks:** hold a P90 and an MP5 in third person and check the forward arm hold on the gun arm. Switch to first person and check the slightly lower, tilted gun angle.
8. **v0.18.1 gate travel check:** build a gate and DHD in the Overworld, dial Abydos and walk through without using `/chevron tp`. Check you arrive in Abydos and the destination gate is open. Then run `/chevron close` to check both gates close. **v0.18.0 checks:** spawn a MALP, craft a **MALP Remote**, right-click the MALP to link it, open the remote screen and try each button and Scan. Open a DHD and use the name box, Allow, Remove and Lock/Unlock; run `/chevron gate list` and `/chevron gate log`. Put a comparator next to a DHD and check the signal changes with gate state. Hit a ship and check the shield message; spawn a hostile ship with `/chevron ship enemy wraith_dart` and check it chases and fires. Hover an ore block and check the pickaxe tier line. Run `/chevron selftest`.
9. **v0.17.0 checks:** try the field manual, new config screen, living gate (incoming, vortex, close from DHD), locked gate room and `/chevron gate` commands, Dialing Computer with FE and redstone, noise terrain and loot chests on all nine worlds, an Address Note random dial, Refined Naquadah recipes, AP magazines/scope/suppressor/grenade, staff bolt, zat combo, hive-feeding Wraith, Replicator split, Asgard defence, ship hull and repair, reactor heat, linked Power Relays, redstone iris, JEI/Jade/EMI if installed, and `python3 tools/audit_registry.py`. Full steps are in [TESTING.md](TESTING.md).
10. **v0.16.0 checks:** craft and load magazines with **R**, shoot with a P90 and MP5, fire a ship weapon with **G**, open a ship's cargo with Shift-right-click, fly a non-Jumper ship through a gate, shoot an arrow into a raised city shield, wait for natural Jaffa/Wraith spawns, check a gate-world landmark, edit `config/chevron-common.toml`, try `/chevron rig`, `/chevron fe 5000` and `/chevron zpm`, and check JEI info pages if JEI is installed. Full steps are in [TESTING.md](TESTING.md).
11. Do a full pass over earlier phases: dial each gate world, craft each ship core and fly each ship, use the P90/MP5, SGC armour, staff weapons, devices, beaming, city shield and mobs. Check that every creative tab item has a recipe or a world source. The included `python3 tools/audit_registry.py` repeats the registry and resource audit.

## What was tested

The cloud build machine has no display. For v0.19.0:

- `./gradlew build` compiles the mod and packages `chevron-0.19.0.jar`.
- `python3 tools/audit_registry.py` passes: 39 blocks, 81 items, 13 entities, 72 recipe results, 377 JSON files.
- `tools/run_fe_selftest.sh` passes 138 of 138 checks, including all base checks and the v0.17.0 to v0.27.0 feature checks.
- `tools/run_crossmod_fe_test.sh` passes 31 of 31 checks with **Powah 6.2.10**: Chevron generator to Powah cell (200 FE in 5 ticks) and Powah cell to Chevron generator (40 FE).
- A headless dedicated server loads `Chevron 0.19.0`, generates the noise gate worlds and reaches **Done** with no errors.
- `/chevron selftest` ran on a live headless server through the server console and passed 5 of 5 checks.
- `bash tools/run_client_test.sh` starts the real game client under Xvfb with software OpenGL and runs the single client suite (`ClientSelfTest.java`). Result for v0.25.0: **344 checks, 344 PASS, 0 FAIL**, with **111 PNG screenshots at 1280x720**. The screenshots are tracked under `docs/screenshots/client/` and shown with one-line captions at <https://dirtymangotini-byte.github.io/stargate-mod/gallery.html> (local file `docs/gallery.html`). The full log is `docs/screenshots/client/result.txt`.
- v0.19.0 adds checks for: planet discovery (show worlds start unknown), manual DHD glyph entry, the Cartouche block, MALP remote Cartouche reading, generated worlds with civilization/era/biome and a village, world naming on the DHD and Address Book, one close-up screenshot per mob, one close-up screenshot per ship kind, the shield-hit bubble, ship combat, held and firing screenshots for the Staff Weapon, Zat'nik'tel, P90 and MP5, the TaCZ optional declaration, and P90/MP5 firing without TaCZ.
- The suite covers the old and new features: title screen, DHD screen and buttons, 7/8/9-symbol DHD dials (including a real mouse click at default GUI scale 3), glyph entry/backspace, recent history, DHD access name box with Allow/Remove/Lock/Unlock and name persistence, iris, Dialing Computer, Address Book, Field Manual pages, config screen, P90 first/third-person poses, Naquadah Generator and Reactor, 10 mobs/Jaffa, all 7 ships and cargo, ship weapons, ship shields/actionbar message and hostile enemy ship command/attack, MALP remote link/screen/all six buttons/scan, comparator outputs 0/3/5/6/10/15, gate ripple, ore tool tiers and tooltips, recipes and machine tooltips, admin rig/FE commands, gate access/iris/dial/tp commands, `/chevron gate list`, `/chevron gate log`, `/chevron selftest`, and the five live self-test checks.
- **v0.18.1 fixed the destination gate:** the source gate now keeps the destination gate's chunk loaded while the wormhole is open, and releases it on close. `target_abydos_gate_active` and `gate_travel_to_abydos` now pass, and `gate_arrival_abydos.png` shows the arrival in Abydos.
- The earlier client smoke test found and fixed these issues in v0.18.0: DHD screen overflowed the GUI at scale 3 (now scaled to fit and mouse clicks map correctly), the DHD name box cleared after each button, 7/8-symbol addresses could not dial because all 9 slots had to be filled, the "Overworld" label was clipped, a ship shield hit could leave a tiny shield sliver so "Ship shield down!" never showed, the shield-down message was overwritten by the hull message, hull hits did not reset the shield recharge delay, and hostile ships fired from inside their own hitbox at close range.
- **No person played the game manually.** The automatic client suite captures and checks the main screens and chat, but sound, key bindings in play, JEI/Jade/EMI plugins, particles in play, terrain exploration, ship flight, and mob AI beyond the hostile ship stand-off still need a PC play test. The client checklist is in [TESTING.md](TESTING.md).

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
