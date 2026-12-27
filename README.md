# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Current release: v0.6.0 (Tok'ra, Replicators, Cimmeria and Langara)

This release adds two new mobs and two new gate worlds:

- **Tok'ra**: a peaceful humanoid ally with an original skin. Right-click a Tok'ra with an empty hand while hurt to heal 4 health, with a 10-second cooldown. Tok'ra spawn naturally in Cimmeria and have a craftable spawn egg.
- **Replicator**: a fast hostile bug with an original flat-shaded renderer and skin. It attacks players on sight, has 18 health and 3 attack damage. Replicators spawn naturally in Langara and have a craftable spawn egg.
- **Cimmeria**: a new gate world with a cool green sky, grass floor, fixed gate and DHD. Dial it with the **Cimmeria** button on the DHD, `/chevron dial cimmeria` near a gate, or `/chevron tp cimmeria`.
- **Langara**: a new gate world with a dark teal sky, stone floor, fixed gate and DHD. Replicators spawn here at night or in the dark. Dial it with the **Langara** button on the DHD, `/chevron dial langara`, or `/chevron tp langara`.
- The DHD and Address Book screen is wider and now holds six addresses in one row: Abydos, Chulak, Dakara, Cimmeria, Langara and Overworld.
- Two new spawn eggs, two new spawn egg recipes, two advancements (**Cimmeria** and **Langara**), and original entity and item textures.
- **Reuse**: v0.6.0 adds no new third-party code. It reuses the projects recorded in [CREDITS.md](CREDITS.md): Bren-Reforged Unofficial (MIT) for gun patterns and Simple Planes (LGPL-3.0, adapted portion stays LGPL-3.0) for seat and pilot input patterns.

### Also in v0.6.0 (from earlier phases)

- Stargate with original round ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. DHD and Address Book dialling screen with six saved addresses.
- Abydos, Chulak, Dakara, Cimmeria and Langara gate worlds with fixed return gates and DHDs.
- Naquadah, naquadria and trinium ores, raw items, ingots and blocks with Overworld ore generation.
- SGC building set: wall, floor, ceiling light, blast door and iris control console.
- Naquadah Generator, Naquadah Reactor multiblock, ZPM, Transport Rings Platform and MALP rover.
- Jaffa Warrior, First Prime and System Lord mobs; Staff Weapon, Zat'nik'tel, Ribbon Device and Goa'uld Healing Device.
- Buildable Death Glider, Al'kesh and Ha'tak ships; P90 and MP5; SGC armour set.

### Known limits in v0.6.0

- Tok'ra only heal the player on right-click. They do not fight, trade or dial gates.
- Replicators are simple melee mobs. They do not swarm, climb walls, break blocks or replicate yet.
- Cimmeria and Langara are flat worlds. They have no special structures yet.
- Jaffa and Goa'uld still do not spawn naturally. Use spawn eggs or `/summon`.
- Ships have no weapons, storage, custom sounds or colour variants. The P90 and MP5 have no ammo system.
- Mobs only spawn in Cimmeria and Langara. Tok'ra spawn on the surface; Replicators spawn in darkness.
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
4. Put `chevron-0.6.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.6.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.6.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and open the DHD. Check that six address buttons fit in one row: Abydos, Chulak, Dakara, Cimmeria, Langara and Overworld. Dial **Cimmeria**, walk through, and check the green sky, grass floor and return DHD. Look for Tok'ra walking around, or use the **Tok'ra Spawn Egg**. Hurt yourself and right-click a Tok'ra with an empty hand: check the 4 health heal and the cooldown.
2. Return to the Overworld, then dial **Langara**. Check the dark teal sky, stone floor and return DHD. Wait for night or find a dark spot to see Replicators spawn, or use the **Replicator Spawn Egg**. Check their look, that they run at you and hit for 3 damage.
3. Use `/chevron tp cimmeria` and `/chevron tp langara` as a fallback, and `/chevron dial cimmeria` near a gate.
4. Try the two new spawn egg recipes and check the **Cimmeria** and **Langara** advancements.
5. Quickly re-check a v0.5.0 feature (Dakara button, ship assembly, P90) after the DHD screen width change.

## What was tested

The cloud build machine has no display. For v0.6.0:

- `./gradlew build` compiles the mod and packages `chevron-0.6.0.jar`.
- All 227 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Twelve Ogg sound files and ten entity textures are present.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack, including the Cimmeria and Langara dimensions and their spawn entries, and reached **Done** with no errors. It was stopped by timeout after the test. The first server run reported missing spawn placements for the new mobs; spawn placements were added, and the rerun had no errors.
- The server test did **not** cover the client, so the Tok'ra and Replicator renderers, skins, animations and sounds, natural spawning, the Tok'ra heal on right-click, Replicator attacks, the Cimmeria and Langara skies and terrain, the wider DHD screen with six addresses, the new recipes and advancements, or any earlier gameplay were **not seen or exercised in a running game**. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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
