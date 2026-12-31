# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Website: <https://dirtymangotini-byte.github.io/stargate-mod/>
- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Latest release: v0.16.0 — ammo, ship weapons and cargo, natural spawns and a proven cross-mod FE link

v0.16.0 adds gun magazines and reload, ship weapons and cargo holds, gate travel for every ship, city shield projectile blocking, natural mob spawns in gate worlds, original landmarks in gate worlds, an FE config file, optional JEI info pages, admin test helpers and a written test guide.

- **Gun ammo and reload**: the P90 and MP5 now hold 30 rounds and start empty. Each shot uses one round. Craft a **P90 Magazine** (iron ingots and gunpowder, 2 per craft) or **MP5 Magazine** (iron ingots, gunpowder and flint, 2 per craft), hold the matching gun and press **R** to reload. A wrong magazine does not load. The gun tooltip shows the rounds.
- **Ship weapons**: while piloting any ship, press **G** to fire a forward shot. Damage by ship: Death Glider and Puddle Jumper 6, Wraith Dart 7, Al'kesh 8, Ha'tak and Daedalus 12, Hive Ship 14. Cooldown is 8 ticks.
- **Ship cargo holds**: every ship has a 27-slot cargo hold, saved with the ship. Shift-right-click a ship you are not riding to open the **Ship Cargo** screen. Boarding a ship now shows a controls message with the fire key and cargo hint.
- **Gate travel for all ships**: every piloted Chevron ship can pass through an open gate (Death Glider, Al'kesh, Ha'tak, Puddle Jumper, Wraith Dart, Hive Ship, Daedalus-class). Entry and exit size scale with the ship's width.
- **City shield blocks projectiles**: a raised City Shield Core now stops arrows and bullets inside its 24-block zone, with particles, and removes projectiles already inside the zone once per second. It still damages hostile mobs and gives players resistance.
- **Natural mob spawns**: Chulak now spawns Jaffa and rare First Primes; Dakara spawns Jaffa and a rare System Lord; Lantea spawns Wraith and a rare Wraith Queen. Spawn placements are registered for all five mobs so they spawn only on the ground in darkness.
- **Gate world landmarks**: each gate world now builds a small original landmark near its gate once: Abydos sandstone ruin, Chulak stone hall, Dakara temple arch, Cimmeria timber hall, Langara lab ruin, Lantea Atlantis tower, Othala quartz hall, Celestis priory hall and Destiny hull corridor. The landmarks use only Chevron and vanilla blocks and are guarded by a marker block.
- **FE config file**: `config/chevron-common.toml` sets generator and reactor output, buffer sizes, push and receive rates, ZPM cost per 0.1%, rings and iris costs and buffers, and shield buffer, raise cost and drain per second. Defaults are unchanged. Tooltips, messages and machines read the configured values.
- **Optional JEI info pages**: when JEI is installed, the info page for the generator, reactor controller, ZPM, rings, iris console, shield core, guns, magazines and Ship Hull lists the FE costs and rules. JEI is optional; Chevron compiles against the JEI API only and does not bundle it.
- **Admin test helpers**: `/chevron rig` builds a fuelled generator, reactor controller, two rings platforms, an iris console and a shield core on a stone floor. `/chevron fe <amount>` sets the FE buffer of Chevron machines within 8 blocks. `/chevron zpm` fills the held ZPM. `/chevron rig_model` places one landmark for structure checks.
- **Self-test, 16 checks**: `tools/run_fe_selftest.sh` now checks 16 items: the original 9 FE checks plus config defaults, gun ammo and magazine reload, ship cargo saving and ship weapon values, city shield projectile blocking, natural mob spawn lists, gate-world landmark building and the admin helpers. All 16 pass.
- **Cross-mod FE proof (17th check)**: `tools/run_crossmod_fe_test.sh` downloads **Powah 6.2.10** with its libraries (cloth-config 15.0.166 and GuideME 21.1.22) and runs the self-test with them. Check 17, `cross_mod_fe_transfer`, confirms that a fuelled Chevron generator pushed **200 FE in 5 ticks into a real Powah energy cell**. The downloaded jars are removed after the run; Chevron does not bundle Powah. Mekanism 10.7.20 also loads beside Chevron without errors, but its machines accept FE only after a player sets their side settings, so Powah is used for the automated proof.
- **Written test guide**: [TESTING.md](TESTING.md) lists every client step, the headless checks and the admin commands.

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

### Known limits in v0.16.0

- **No game client test yet.** Every feature is compiled, resource-audited and loaded on a headless server only. Tooltips, key bindings (R reload, G ship fire), the ship cargo screen, JEI info pages, natural spawns in play and ship flight still need a real PC play test. See [TESTING.md](TESTING.md).
- The Ori Prior has melee AI only. It does not use ranged powers or conversion.
- The Asgard are peaceful and wander only. The Asgard Beaming Device works within one dimension and needs a clear line of sight.
- The city shield is an area effect around the core block. It has no dome model. It blocks projectiles in the zone and damages hostile mobs.
- Gate worlds are still flat preset worlds. Each world now has an original landmark near its gate, but the terrain is flat.
- The MALP rover has no storage or remote control.
- Iron tools cannot mine naquadria; use a diamond pickaxe or better.
- Cross-mod FE is proven automatically only in the direction generator to Powah energy cell. Other directions and other FE mods need a play test.

## Requirements

- Minecraft Java Edition **1.21.1**
- NeoForge **21.1.269** (the mod requires 21.1.269 or a newer 21.1.x build)
- Java **21** (Minecraft 1.21.1 already needs Java 21)
- A PC with a display to play. A phone cannot run this Java Edition mod.

## Install

1. Install NeoForge 21.1.269 for Minecraft 1.21.1. Use the official installer from <https://neoforged.net/> and choose **Install client**.
2. Start the NeoForge 1.21.1 profile once, then close the game.
3. Open your Minecraft folder (`%APPDATA%\.minecraft` on Windows, `~/Library/Application Support/minecraft` on macOS, `~/.minecraft` on Linux).
4. Put `chevron-0.16.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.16.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.16.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and open the DHD. Check that ten address buttons fit in one row.
2. Enter a wrong nine-symbol address and check the clear error message. Press **Destiny** with no ZPM in your inventory and check the ZPM message.
3. Put a charged **ZPM** in your inventory. Press **Destiny** and **Dial**. Check that 10% charge is used, nine chevrons lock, and walking through lands you in the dark Destiny world with deepslate tiles. Check the return DHD and `/chevron tp destiny`.
4. Check the new **Block of Raw Naquadah** recipe (9 raw naquadah, and 9 back) and the **Pegasus Stargate** base model.
5. **FE check:** with an FE tech mod installed, put an FE cable or battery next to a fuelled **Naquadah Generator** and check that it receives 40 FE per tick. Start the **reactor** and check that it outputs 400 FE per tick. Hold a **ZPM** and right-click the generator or online reactor. Check that it charges (200 FE per 0.1%) and that a ZPM with 0% charge drains 20,000 FE to reach 10%.
6. **Machine FE check (v0.15.0 and later):** put an FE cable or battery next to a **Transport Rings** platform, an **Iris Control** console, and a **City Shield Core**. Check that each fills its buffer at the source's transfer rate, that rings cost 5,000 FE per jump, iris 1,000 FE per move, and the shield 10,000 FE to raise plus 100 FE per second. Try a low source and check the clear charging message and dropped shield message. Hover over the items and check the FE tooltip lines. Run `tools/run_fe_selftest.sh` to repeat the 16 headless checks, or `tools/run_crossmod_fe_test.sh` for the 17-check Powah run.
7. **v0.16.0 checks:** craft and load magazines with **R**, shoot with a P90 and MP5, fire a ship weapon with **G**, open a ship's cargo with Shift-right-click, fly a non-Jumper ship through a gate, shoot an arrow into a raised city shield, wait for natural Jaffa/Wraith spawns, check a gate-world landmark, edit `config/chevron-common.toml`, try `/chevron rig`, `/chevron fe 5000` and `/chevron zpm`, and check JEI info pages if JEI is installed. Full steps are in [TESTING.md](TESTING.md).
8. Do a full pass over earlier phases: dial each gate world, craft each ship core and fly each ship, use the P90/MP5, SGC armour, staff weapons, devices, beaming, city shield and mobs. Check that every creative tab item has a recipe or a world source. The included `python3 tools/audit_registry.py` repeats the registry and resource audit.

## What was tested

The cloud build machine has no display. For v0.16.0:

- `./gradlew build` compiles the mod and packages `chevron-0.16.0.jar`.
- `python3 tools/audit_registry.py` passes: 36 blocks, 69 items, 12 entities, 60 recipe results, 329 JSON files. All loot tables, blockstates, recipes, language keys and model references exist.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack, including all nine gate worlds, and reached **Done** with no errors.
- `tools/run_fe_selftest.sh` passes 16 of 16 checks, including config defaults, gun ammo and reload, ship cargo and weapons, city shield projectile blocking, natural spawn lists, gate-world landmarks and the admin helpers.
- `tools/run_crossmod_fe_test.sh` passes 17 of 17 checks with **Powah 6.2.10**, cloth-config 15.0.166 and GuideME 21.1.22: a fuelled Chevron generator pushed 200 FE in 5 ticks into a real Powah energy cell.
- **No game client was started and no player joined the test server.** No block, item, mob, ship, world, recipe, advancement, sound, texture, model, screen, key binding or gameplay action from **any version, v0.1.0 to v0.16.0**, has been seen or exercised in a running game. The mod has only been compiled, resource-audited and loaded on a headless server, plus the automated self-tests above. The client checklist is in [TESTING.md](TESTING.md).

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
