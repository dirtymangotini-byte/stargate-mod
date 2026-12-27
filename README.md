# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Current release: v0.7.0 (Pegasus Gate, Lantea, Atlantis, City Shield and Puddle Jumper)

This release adds the Pegasus gate, the Lantea world, Atlantis blocks, a city shield and the Puddle Jumper:

- **Pegasus Stargate**: a second gate block with blue chevrons. It uses the same dialling, iris and travel code as the Milky Way gate. A DHD or Address Book finds it like a normal gate.
- **Lantea**: a new gate world with an ocean, a stone platform, a fixed gate and a DHD. Dial it with the **Lantea** button on the DHD, `/chevron dial lantea` near a gate, or `/chevron tp lantea`.
- **Atlantis city blocks**: **Atlantis Wall Panel**, **Atlantis Floor Panel** and **Atlantis Ceiling Light**.
- **City Shield Core**: right-click to raise or lower the city shield. While active, it hurts hostile mobs within 24 blocks for 2 damage each second and gives players damage resistance. It glows brighter while active.
- **Puddle Jumper**: a fourth buildable ship with its own core, model and skin. Build it from at least 12 **Ship Hull** blocks in a 3x2x5 box around a **Puddle Jumper Core**, then right-click the core. It flies like the other ships and is **gate-capable**: when a player pilots it into an open, active gate, the ship and its rider move to the linked gate on the other side. If the exit gate is closed or has an active iris, the ship does not travel.
- The DHD and Address Book screen is wider and holds seven addresses in one row: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea and Overworld.
- Six new recipes, two advancements (**Lantea** and **Puddle Jumper**), and original block, item, entity and shield textures.
- **Reuse**: v0.7.0 adds no new third-party code. It reuses the projects in [CREDITS.md](CREDITS.md): Bren-Reforged Unofficial (MIT) for gun patterns and Simple Planes (LGPL-3.0, adapted portion stays LGPL-3.0) for seat and pilot input patterns. The Puddle Jumper gate travel code is our own.

### Also in v0.7.0 (from earlier phases)

- Stargate and Pegasus Stargate with original round ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. DHD and Address Book screen with seven saved addresses.
- Abydos, Chulak, Dakara, Cimmeria, Langara and Lantea gate worlds with fixed return gates and DHDs.
- Naquadah, naquadria and trinium ores, raw items, ingots and blocks with Overworld ore generation.
- SGC building set: wall, floor, ceiling light, blast door and iris control console. Atlantis wall, floor and light blocks.
- Naquadah Generator, Naquadah Reactor multiblock, ZPM, Transport Rings Platform and MALP rover.
- Jaffa Warrior, First Prime and System Lord mobs; Tok'ra and Replicator mobs; Staff Weapon, Zat'nik'tel, Ribbon Device and Goa'uld Healing Device.
- Buildable Death Glider, Al'kesh, Ha'tak and Puddle Jumper; P90 and MP5; SGC armour set.

### Known limits in v0.7.0

- The Pegasus gate uses seven symbols like the Milky Way gate, not eight. Eight-chevron addresses are planned for a later phase.
- Lantea is a flat ocean world with one stone platform. There is no full Atlantis city or ocean monument yet.
- The city shield is an area effect around the core block. It has no dome model and does not block projectiles.
- Puddle Jumper gate travel only works when a player pilots the ship into an open gate. Empty ships and other ship types do not travel through gates. The ship exits in front of the linked gate.
- The Puddle Jumper has no weapons, cloaking or drones yet.
- Jaffa and Goa'uld still do not spawn naturally. Tok'ra spawn in Cimmeria and Replicators in Langara.
- Ships have no storage or custom sounds. The P90 and MP5 have no ammo system.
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
4. Put `chevron-0.7.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.7.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.7.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and open the DHD. Check that seven address buttons fit in one row. Dial **Lantea**, walk through, and check the ocean, stone platform and return DHD. Use `/chevron tp lantea` as a fallback.
2. Place a **Pegasus Stargate** and a **DHD** on flat ground. Check the blue chevrons and that the DHD finds it. Dial **Overworld** or **Lantea** from it, and check the iris with Shift-right-click.
3. Place **Atlantis Wall Panel**, **Atlantis Floor Panel** and **Atlantis Ceiling Light** blocks. Place a **City Shield Core** and right-click it. Check that it glows, shows particles and hurts nearby hostile mobs. Right-click again to lower it.
4. Build a **Puddle Jumper**: put a **Puddle Jumper Core** in the middle of at least 12 **Ship Hull** blocks inside a 3x2x5 box, then right-click the core. Check that it spawns, that you board it, and that W/S/A/D and Shift fly it. With a gate open and active, fly the Puddle Jumper into the horizon. Check that you and the ship arrive in front of the linked gate, and that a closed gate or iris stops travel. Try `/chevron tp lantea` and `/chevron dial lantea`.
5. Try the new recipes for the Pegasus Stargate, Atlantis blocks, City Shield Core and Puddle Jumper Core, and check the **Lantea** and **Puddle Jumper** advancements.

## What was tested

The cloud build machine has no display. For v0.7.0:

- `./gradlew build` compiles the mod and packages `chevron-0.7.0.jar`.
- All 259 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Twelve Ogg sound files and eleven entity textures are present.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack, including the Lantea dimension, and reached **Done** with no errors. It was stopped by timeout after the test.
- The server test did **not** cover the client, so the Pegasus gate blue chevrons, the Lantea ocean and platform, the seven-address DHD screen, the Atlantis blocks, the City Shield Core look, particles, glow and area damage, the Puddle Jumper model, boarding, flight, gate travel with a rider, the new recipes and advancements, or any earlier gameplay were **not seen or exercised in a running game**. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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
