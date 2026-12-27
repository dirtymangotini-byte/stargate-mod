# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Current release: v0.8.0 (Wraith, Wraith Queen, Wraith Dart and Hive Ship)

This release adds the Wraith and two Pegasus ships:

- **Wraith**: a hostile humanoid with 40 health, 5 attack damage and an original flat-shaded renderer and skin. It attacks players on sight. Craftable **Wraith Spawn Egg**.
- **Wraith Queen**: a stronger hostile humanoid with 100 health, 8 attack damage, a crown and shoulder spikes in the renderer. Craftable **Wraith Queen Spawn Egg**.
- **Wraith Dart**: a fast buildable ship with its own core, model and skin. Put a **Wraith Dart Core** in a 3x2x5 box with at least 10 **Ship Hull** blocks and right-click the core. It flies with W/A/S/D and Shift like other ships.
- **Hive Ship**: a large buildable ship with its own core, model and skin. Put a **Hive Ship Core** in a 7x6x9 box with at least 56 **Ship Hull** blocks and right-click the core. It flies slowly and turns slowly.
- Four new recipes (two ship cores and two spawn eggs), the **Wraith Hunter** advancement (defeat a Wraith), and original textures.
- **Reuse**: v0.8.0 adds no new third-party code. It reuses the projects in [CREDITS.md](CREDITS.md): Bren-Reforged Unofficial (MIT) for gun patterns and Simple Planes (LGPL-3.0, adapted portion stays LGPL-3.0) for seat and pilot input patterns.

### Also in v0.8.0 (from earlier phases)

- Stargate and Pegasus Stargate with original round ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. DHD and Address Book screen with seven saved addresses.
- Abydos, Chulak, Dakara, Cimmeria, Langara and Lantea gate worlds with fixed return gates and DHDs.
- Naquadah, naquadria and trinium ores, raw items, ingots and blocks with Overworld ore generation.
- SGC building set: wall, floor, ceiling light, blast door and iris control console. Atlantis wall, floor and light blocks, and the City Shield Core.
- Naquadah Generator, Naquadah Reactor multiblock, ZPM, Transport Rings Platform and MALP rover.
- Jaffa Warrior, First Prime and System Lord mobs; Tok'ra and Replicator mobs; Staff Weapon, Zat'nik'tel, Ribbon Device and Goa'uld Healing Device.
- Buildable Death Glider, Al'kesh, Ha'tak and Puddle Jumper (gate-capable); P90 and MP5; SGC armour set.

### Known limits in v0.8.0

- Wraith and Wraith Queens do not spawn naturally yet. Use spawn eggs or `/summon chevron:wraith` and `/summon chevron:wraith_queen`.
- Wraith and Wraith Queens have melee AI only. They do not use stun weapons or feed yet.
- The Wraith Dart and Hive Ship are normal flyable ships. They do not use gates, shoot or launch darts yet.
- The Wraith Dart and Hive Ship use the same Ship Hull blocks as other ships and have no custom sounds.
- The Pegasus gate uses seven symbols, not eight. Eight-chevron addresses are planned for a later phase.
- Lantea is a flat ocean world with one stone platform. There is no full Atlantis city yet.
- The city shield is an area effect around the core block. It has no dome model and does not block projectiles.
- Puddle Jumper gate travel only works when a player pilots the ship into an open gate.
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
4. Put `chevron-0.8.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.8.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.8.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Spawn a **Wraith** and a **Wraith Queen** with their spawn eggs. Check their look, that they walk towards you and attack, and their health and damage.
2. Build a **Wraith Dart**: put a Wraith Dart Core in the middle of at least 10 Ship Hull blocks inside a 3x2x5 box and right-click the core. Check that it spawns, that you board it, and that W/A/S/D and Shift fly it. It should be fast and turn quickly.
3. Build a **Hive Ship**: put a Hive Ship Core in a 7x6x9 box with at least 56 Ship Hull blocks and right-click the core. Check that it spawns, that you board it, and that it flies slowly.
4. Defeat a Wraith with the P90 or another weapon and check the **Wraith Hunter** advancement. Try the four new recipes.
5. Quickly re-check a v0.7.0 feature (Pegasus Stargate, Lantea button, Puddle Jumper gate travel) to make sure nothing regressed.

## What was tested

The cloud build machine has no display. For v0.8.0:

- `./gradlew build` compiles the mod and packages `chevron-0.8.0.jar`.
- All 272 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Twelve Ogg sound files and fifteen entity textures are present.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack and reached **Done** with no errors. It was stopped by timeout after the test.
- The server test did **not** cover the client, so the Wraith and Wraith Queen renderers, skins and animations, the Wraith Dart and Hive Ship models and skins, their assembly, boarding and flight, the new recipes and advancement, or any earlier gameplay were **not seen or exercised in a running game**. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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
