# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Website: <https://dirtymangotini-byte.github.io/stargate-mod/>
- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Latest release: v0.19.0 — planet discovery, rebuilt mobs, ship and weapon shots, TaCZ optional

v0.19.0 adds planet discovery. Show worlds start unknown, and the Address Book lists a world only after the player finds its address or dials it. Players can type any address by hand on the DHD: show addresses travel there at once, and any other valid address dials a generated world with its own civilization, era, biome and village. Show addresses are hardcoded from the TV show. Addresses are found in the world: a **Cartouche** stone in villages lists the show addresses, the DHD keeps a readable dial history, and the **MALP Remote** can read a Cartouche from a distance. Players can name a discovered world, and the name shows on the DHD and in the Address Book.

- **Rebuilt mob models (v0.19.0)**: Jaffa, First Prime, System Lord, Tok'ra, Wraith, Wraith Queen, Asgard, Ori Prior and Replicator use custom flat-shaded Java models with no villager base and no golem shapes. Jaffa have gold forehead tattoos, armour and a staff weapon; the Asgard is short and slight with a pale head, big eyes and a thin neck; the Wraith has a pale face and a feeding hand; the Ori Prior is robed with a staff. Each mob has a close-up screenshot.
- **Ship and weapon screenshots (v0.19.0)**: one close-up per ship kind in flight, a shield-hit shot with the ship and shield bubble together, a ship combat shot, and held plus firing shots for the Staff Weapon, Zat'nik'tel, P90 and MP5.
- **TaCZ optional dependency (v0.19.0)**: TaCZ is declared as an optional dependency. When it is installed, the P90 and MP5 look up a matching TaCZ gun for fire interval through reflection. Without TaCZ they still work as plain Chevron items and the game does not crash. No TaCZ code or assets are copied; Chevron keeps its own models and textures, and the Staff Weapon and Zat'nik'tel stay Chevron items.

v0.18.1 fixed destination gate loading so gate travel opens the far gate without `/chevron tp`. v0.18.0 adds the MALP remote, gate logs and DHD access buttons, ship shields and hostile ship AI, comparator outputs, gate travel ripples and clear tool tiers for ores. It includes all v0.17.1 content:

- **MALP remote (v0.18.0)**: a new item links to a MALP by right-clicking it. Use it to open a control screen with Forward, Back, Turn left, Turn right, Stop and Scan. Sneak + use scans the linked MALP and prints its health, position, world, blocks around it and light level to chat. Recipe: iron, gold, control crystal and redstone.
- **Gate tools (v0.18.0)**: the DHD screen now has an access row with a player-name box and Allow, Remove and Lock/Unlock buttons. Gate activity is logged. `/chevron gate list` lists Stargates with owners, locks and states, and `/chevron gate log` shows the last lines. `/chevron selftest` runs five live checks on the server without stopping it.
- **Ship shields and combat (v0.18.0)**: every ship has a shield that absorbs damage before the hull and recharges after a delay. Ship shots damage other ships. Operators can spawn a hostile ship with `/chevron ship enemy <kind>`; an empty hostile ship chases and fires at piloted ships.
- **Gate look and redstone (v0.18.0)**: gate travel and `/chevron tp` make a short ripple on the event horizon, and open gates emit ambient particles. DHD, Dialing Computer and Stargate blocks give comparator output: 0 idle, 3 dialling, 5 incoming, 6 opening, 10 open, 15 open with iris closed.
- **Tool tiers (v0.18.0)**: ores and machines now have pickaxe tags and required tiers. Naquadah needs a stone pickaxe, trinium needs iron, and naquadria needs diamond. Block tooltips show the required pickaxe.

- **Held-gun arm pose (v0.17.1)**: the P90 and MP5 now use a client arm pose. In third person, the arm holding the gun points forward. In first person, the gun sits slightly lower and tilts down 4 degrees.
- **Gate self-tests (v0.17.1)**: three new headless checks cover gate lockdown access, gate-room block protection and the living-gate incoming warning and timer flow.

- **Living Stargate**: remote dials now warn the target gate with an incoming sound and lights, then open it. The opening has a vortex particle burst. Gates stay open for 30 seconds by default (`gateOpenSeconds` in config; 0 = never auto close), warn before shutdown and play a shutdown sound. The DHD screen has a Close button and Recent address buttons. Sneak + right-click a DHD closes its gate.
- **Gate access and protection**: gates remember an owner, an allowed-player list and a lockdown flag. Commands: `/chevron gate allow <player>`, `/chevron gate remove <player>`, `/chevron gate lockdown <on|off>`, `/chevron gate info`. A locked gate blocks dialling and travel for other players (owner, allowed names, the owner's scoreboard team and operators bypass). The 8-block room around a locked gate is protected from block breaking by players who may not use it.
- **Dialing Computer**: a new block with an FE buffer. Right-click opens the DHD screen. A redstone signal dials the stored address (500 FE by default, `computerDialCost`), and losing the signal closes the gate. Place it near a gate.
- **Terrain**: all nine gate worlds now use noise terrain with hills, water and trees instead of flat slabs, with the existing Chevron biomes and features. Gates, DHDs and landmarks find the ground and build a flattened platform. Destiny keeps a dark sky.
- **Exploration**: every landmark now has a loot chest (loot table `chevron:chests/landmark`) with ingots, crystals, refined naquadah and Address Notes. An Address Note holds a random seven-symbol address. Unknown valid addresses hash to one of the gate worlds, so notes lead to real new destinations.
- **Survival progression**: new **Refined Naquadah** item (2 naquadah ingots + naquadria ingot + crystal -> 2). The Stargate, DHD, ZPM, Reactor Core and all ship cores now need Refined Naquadah. New recipes for all v0.17.0 blocks and items. Ten new advancements form a clear path from the first gate to Atlantis.
- **Field Manual**: new item with an 8-page in-game guide (controls, gates, power, guns, ships, worlds, shield/admin commands, testing). Turn pages with the buttons or arrow keys. A page sound plays.
- **Faction AI**: Jaffa, First Primes and System Lords fire small fireballs from range and alert nearby allies. Wraith and Wraith Queens feed on melee hits to heal and apply Hunger/Weakness; a Wraith Queen enrages below half health, gains Strength/Speed and calls two Wraith. Ori Priors fire bolts and apply Glowing/Weakness, with a low-health aura. Replicators sometimes split into 1-2 more on death (up to 8 nearby). Asgard stay peaceful but blind/slow an attacker and beam up to 5 blocks away.
- **Ship depth**: ships now have hull health (scaled by size, saved in NBT), crash damage from fast impacts, and repair by right-clicking with a Ship Hull block (25 per block). Larger ships carry 2-4 players. Ships play engine sounds and particles while moving, show smoke on crashes, and cannot fire when wrecked. Commands `/chevron ship recall` and `/chevron ship repair` (operator).
- **Combat gear**: AP magazines for P90 and MP5 (extra damage), attachable Gun Scope (halves spread) and Gun Suppressor (quieter shot, no muzzle flame) with tooltips. Throwable Grenade with a two-second fuse and non-destructive blast. Staff Weapon now fires a fast plasma bolt that ignites for 2 seconds. Zat now stuns on the first hit, slows heavily on the second and disintegrates on the third. Healing Device cures Poison and Wither and adds Absorption. Wearing all four SGC armour pieces gives 20% damage reduction and a small speed boost.
- **Power and automation**: reactor heat rises while online, output halves at 75% heat, and at 100% the reactor overheats and shuts down until it cools to 50% or lower. The generator accepts Refined Naquadah and Naquadria as fuel and reports its buffer. New **Power Relay** block stores FE, pushes FE to neighbours, and two relays within 16 blocks can be linked (sneak + right-click) to balance FE. The ZPM has an FE item capability so other mods' cables and chargers can fill it; the generator, reactor and relay also charge a held ZPM on right-click.
- **Automation**: the Iris Control now responds to redstone (signal closes the iris, loss of signal opens it, paying 1,000 FE when an FE source is adjacent). The Dialing Computer gives redstone dialling and auto-close.
- **Data-pack support**: data packs can add gate addresses with JSON files at `data/<namespace>/chevron/gate_address/<name>.json`: `{"dimension":"chevron:abydos","symbols":[1,2,3,4,5,6,7],"name":"Optional"}`. Recipes, loot tables, advancements, spawn rules and biomes are already data-driven.
- **Audio and visual feedback**: six new original sounds (`gate_incoming`, `gate_shutdown`, `ship_engine`, `shield_hit`, `grenade_explode`, `manual_page`) with subtitles, plus vortex, engine, smoke and shield particles.
- **Optional compatibility**: JEI info pages cover the new machines, items and mechanics. Optional Jade/WTHIT plugin shows FE buffers and ship hull. Optional EMI plugin adds info pages. All three are compile-only and not bundled. New in-game config screen via Options > Mods > Chevron > Config.
- **Self-test, 30 checks**: `tools/run_fe_selftest.sh` passes 30 checks: the original 16, the v0.17 checks, the v0.17.1 gate checks, and five v0.18.0 checks (MALP remote, gate ripple and comparator signal, gate access log save, ship shield, ore tool tiers).
- **Cross-mod FE both ways**: `tools/run_crossmod_fe_test.sh` passes 31 of 31 checks with **Powah 6.2.10**: generator -> Powah cell (200 FE in 5 ticks) and Powah cell -> generator (40 FE). The downloaded jars are removed after the run.
- **Test guide**: [TESTING.md](TESTING.md) lists every client step, the 30/31 server checks, the 215-check client suite and the commands. The one-link client screenshot gallery is <https://dirtymangotini-byte.github.io/stargate-mod/gallery.html>.

## v0.12.0 (complete content set, v0.1.0 to v0.12.0)

This is the full v1.0 content set built across twelve phases. It adds 9-chevron addresses, the Destiny gate world and a full registry and survival-reachability audit.

- **9-chevron addresses**: gate addresses accept 7, 8 or 9 symbols. The dial screen has nine symbol slots. A wrong nine-symbol address shows a clear error message.
- **ZPM requirement**: dialling a nine-chevron address needs a ZPM with at least 10% charge in the dialler's inventory. Dialling uses 10% charge. Without a suitable ZPM it shows a clear message and does not dial.
- **Destiny**: a new gate world with a dark ancient-hull sky, deepslate tile floor, fixed gate and DHD. Dial it with the **Destiny** button on the DHD, `/chevron dial destiny` near a gate, or `/chevron tp destiny`.
- **Website**: <https://dirtymangotini-byte.github.io/stargate-mod/> shows the mod with v0.19.0 client test screenshots, original concept art, real jar item textures, all 64 recipe files, world guides and step-by-step tutorials. The full single-link client gallery is <https://dirtymangotini-byte.github.io/stargate-mod/gallery.html>. The site is built from `tools/generate_site.py` into `docs/`.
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

### Known limits in v0.19.0

- **Client tests used a virtual display.** The automatic client suite runs under Xvfb with software OpenGL, not on a physical GPU or with a person at a PC. It has 215 checks: all 215 pass. The suite covers the main screens, chat output, DHD flows, planet discovery, Cartouche and MALP reading, generated worlds and villages, world naming, mob close-ups, ship close-ups and shield flash, weapon shots, TaCZ optional presence, MALP remote, ships, shields, tools and commands; key bindings in play, JEI/Jade/EMI plugins, sounds, particles in play, terrain exploration, mob AI beyond the hostile ship stand-off and ship flight still need a real PC play test. See [TESTING.md](TESTING.md).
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
- `tools/run_fe_selftest.sh` passes 30 of 30 checks, including the five v0.18.0 checks for MALP remote, gate ripple and comparator signal, gate log save, ship shield and ore tool tiers.
- `tools/run_crossmod_fe_test.sh` passes 31 of 31 checks with **Powah 6.2.10**: Chevron generator to Powah cell (200 FE in 5 ticks) and Powah cell to Chevron generator (40 FE).
- A headless dedicated server loads `Chevron 0.19.0`, generates the noise gate worlds and reaches **Done** with no errors.
- `/chevron selftest` ran on a live headless server through the server console and passed 5 of 5 checks.
- `bash tools/run_client_test.sh` starts the real game client under Xvfb with software OpenGL and runs the single client suite (`ClientSelfTest.java`). Result for v0.19.0: **215 checks, 215 PASS, 0 FAIL**, with **72 PNG screenshots at 1280x720**. The screenshots are tracked under `docs/screenshots/client/` and shown with one-line captions at <https://dirtymangotini-byte.github.io/stargate-mod/gallery.html> (local file `docs/gallery.html`). The full log is `docs/screenshots/client/result.txt`.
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
