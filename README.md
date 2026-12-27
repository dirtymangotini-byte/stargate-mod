# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Current release: v0.5.0 (Ships, Firearms, SGC Armour and Dakara)

This release adds buildable Goa'uld ships, two firearms, the SGC armour set and the Dakara gate world:

- **Ship Hull and ship cores**: craft **Ship Hull** blocks and three cores: **Death Glider Core**, **Al'kesh Core** and **Ha'tak Core**. Build a box of hull blocks with a core, then right-click the core to assemble a flyable ship. Required hull blocks: Glider 10 in a 3x2x5 box, Al'kesh 24 in a 5x4x7 box, Ha'tak 48 in a 7x6x9 box. The core and the hull blocks are used up, and you board the ship.
- **Ships**: Death Glider, Al'kesh and Ha'tak are rideable flying ships. Right-click to board. As pilot: W thrusts forward and climbs, S brakes and descends, A and D turn, and Shift descends faster. Right-click the ship to board again after leaving.
- **P90** and **MP5**: right-click firearms that fire a visible bullet projectile. The P90 fires faster for less damage; the MP5 fires slower for more damage. Both have a short cooldown and a damage tooltip.
- **SGC Armour**: **SGC Helmet**, **SGC Chestplate**, **SGC Leggings** and **SGC Boots** with a camo look, trinium repair and a dedicated armour layer.
- **Dakara**: a new gate world with a sandstone valley floor, a fixed gate and DHD. Dial it from a DHD with the **Dakara** button, `/chevron dial dakara` near a gate, or `/chevron tp dakara`. The DHD address row now holds four addresses.
- Two new original sound effects (`gun_p90`, `gun_mp5`), original block, item, entity and armour textures, ten new recipes, and two new advancements (**Dakara** and **Shipwright**).
- **Reuse**: gun firing patterns come from **Bren-Reforged Unofficial** (MIT) and seat/flight patterns come from **Simple Planes** (LGPL-3.0, adapted portion stays LGPL-3.0). Rejected: Immersive Aircraft (GPL-3.0), Small Ships (all rights reserved), Valkyrien Skies 2 (licence conflict and no official NeoForge 1.21.1 build), Create (assets all rights reserved), Vanilla Guns Mod / bren_port (CC0, not in the allowed list). Full details are in [CREDITS.md](CREDITS.md).

### Also in v0.5.0 (from earlier phases)

- Stargate with original round ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. DHD and Address Book dialling screen with four saved addresses: Abydos, Chulak, Dakara and Overworld.
- Abydos, Chulak and Dakara gate worlds with fixed return gates and DHDs.
- Naquadah, naquadria and trinium ores, raw items, ingots and blocks with Overworld ore generation.
- SGC building set: wall, floor, ceiling light, blast door and iris control console.
- Naquadah Generator, Naquadah Reactor multiblock, ZPM, Transport Rings Platform and MALP rover.
- Jaffa Warrior, First Prime and System Lord mobs; Staff Weapon, Zat'nik'tel, Ribbon Device and Goa'uld Healing Device.

### Known limits in v0.5.0

- Ships have no weapons, no storage, no custom sounds and no colour variants yet. They use flat-shaded box models and original simple textures.
- A ship core counts hull blocks in a fixed box around the core when you right-click it. Hull blocks above the minimum in the box are left in place. The box must be clear enough for the ship to spawn.
- The P90 and MP5 have no ammo, reload or magazine system. They use a cooldown only.
- Dakara is a flat sandstone valley. It has no special structures or mobs yet.
- Chulak and Dakara mobs do not spawn naturally. Use spawn eggs or `/summon`.
- Jaffa and Goa'uld have melee AI only. The staff weapon and Zat are hitscan items with cooldowns.
- The MALP rover has no storage or remote control yet.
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
4. Put `chevron-0.5.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.5.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.5.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and dial **Dakara** from the DHD. Check that the fourth address button fits on the screen, watch the gate, then walk through. Check the Dakara sandstone floor and return DHD. Dial **Overworld** to come back, or use `/chevron tp dakara` and `/chevron tp overworld` as a fallback.
2. Build a small ship in the air or on flat ground: put a **Death Glider Core** in the middle of at least 10 **Ship Hull** blocks inside a 3x2x5 box. Right-click the core. Check that the ship spawns, that you sit in it, and that W/S/A/D and Shift move and turn it. Leave and right-click the ship to board again. Try the Al'kesh (24 hull, 5x4x7) and Ha'tak (48 hull, 7x6x9) the same way.
3. Take the **P90** and the **MP5** and shoot a mob. Check the bullet tracer, the sound, the damage tooltip, that the P90 fires faster and the MP5 hits harder, and that blocks stop bullets with smoke.
4. Craft and wear the four **SGC Armour** pieces. Check the camo look on your character, the armour bar, and repair with trinium.
5. Try the new recipes for ship hull, the three ship cores, P90, MP5 and the four armour pieces.

## What was tested

The cloud build machine has no display. For v0.5.0:

- `./gradlew build` compiles the mod and packages `chevron-0.5.0.jar`.
- All 215 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Twelve Ogg sound files, eight entity textures and two armour layer textures are present.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack, including the Dakara dimension, and reached **Done** with no errors. It was stopped by timeout after the test.
- The server test did **not** cover the client, so the ship models and textures, ship flight and riding, hull assembly messages, bullets and tracers, P90/MP5 models, sounds and tooltips, SGC armour look and armour layer, the DHD screen with four addresses, the Dakara sky and landing, the new recipes and advancements, or any earlier gameplay were **not seen or exercised in a running game**. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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
| 9 | v0.10.0 | Ori priors and Celestis |
| 10 | v0.11.0 | 9-chevron addresses and Destiny |
| 11 | v0.12.0 | Balance, extra polish and full release |

## Licence

Code and original assets: MIT. Third-party work and its licences are listed in [CREDITS.md](CREDITS.md); the adapted Simple Planes portion remains LGPL-3.0. See [LICENSE](LICENSE). Stargate is a trademark of its respective owners. This is a non-commercial fan project.
