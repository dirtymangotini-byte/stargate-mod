# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). All code, textures and sounds are original works made for this project. No assets are copied from the shows, films or other mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)

## Current release: v0.3.0 (SGC Base, Power and Machines)

This release adds the SGC base set and the first power and transport machines:

- **SGC building set**: SGC Wall Panel, SGC Floor Panel, SGC Ceiling Light, SGC Blast Door and Iris Control Console. Right-click a blast door to open or close it. Right-click the iris console to toggle the iris of a Stargate within 12 blocks.
- **Crystals**: Naquadah Crystal and Control Crystal, crafted items used in machines, the ZPM and the iris console.
- **Naquadah Generator**: right-click with a naquadah ingot, raw naquadah or naquadah block to fuel it. It glows, sends a redstone signal of 15 while fuelled and powers a reactor controller. One ingot gives 60 seconds, raw naquadah 30 seconds and a naquadah block 540 seconds.
- **Naquadah Reactor multiblock**: build a 3x3 wall of reactor casings with a reactor core in the centre, on the ground. Place the reactor controller on the ground directly in front of the bottom-centre casing. Fuel a generator within 6 blocks and right-click the controller to bring it online. Hold a ZPM and right-click the online controller to add 10% charge per use.
- **Zero Point Module (ZPM)**: a 1000-charge item with a charge bar and tooltip. It is needed by later phases and can be recharged at an online reactor.
- **Transport Rings Platform**: place two platforms within 64 blocks. Right-click one and stay on it. After a 2-second charge, every entity on the platform moves to the other platform. The block glows while charging.
- **MALP rover**: a peaceful, non-despawning scout rover with 40 health. Its spawn egg is craftable. It can walk through a Stargate wormhole.
- New recipes, loot tables, block tags, two advancements, original textures and one new original sound effect (`rings_teleport`).

### Also in v0.3.0 (from v0.2.0)

- Stargate with original round ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. Shift-right-click the gate base to toggle the iris.
- DHD and Address Book dialling screen with 39 glyph keys, seven slots, saved addresses (Abydos and Overworld), Clear, Back and Dial.
- Seven-symbol dialling, chevron lock sequence, kawoosh, 30-second wormhole, two-way gate linking.
- Abydos dimension with warm sky, flat sand terrain, and a return gate with DHD built on first dial.
- Naquadah, naquadria and trinium ores, raw items, ingots and blocks with Overworld ore generation.

### Known limits in v0.3.0

- The Stargate is one base block with a four-block-tall ring drawn around it.
- A DHD finds a gate within 6 blocks. The Address Book finds a gate within 8 blocks of the player. The iris console finds a gate within 12 blocks.
- Only two gate addresses exist so far: Abydos and Overworld. An Overworld address opens the first registered gate in the Overworld.
- Transport rings move entities between platforms in the same dimension only. They need two platforms.
- The reactor multiblock only has to be assembled correctly when it is switched on. It shuts down if the wall is broken or the generator runs out.
- The MALP rover has no storage or remote control yet. It wanders, looks at players and can go through a gate.
- Abydos is flat sand. Iron tools cannot mine naquadria; use a diamond pickaxe or better.

## Requirements

- Minecraft Java Edition **1.21.1**
- NeoForge **21.1.269** (the mod requires 21.1.269 or a newer 21.1.x build)
- Java **21** (Minecraft 1.21.1 already needs Java 21)
- A PC with a display to play. A phone cannot run this Java Edition mod.

## Install

1. Install NeoForge 21.1.269 for Minecraft 1.21.1. Use the official installer from <https://neoforged.net/> and choose **Install client**.
2. Start the NeoForge 1.21.1 profile once, then close the game.
3. Open your Minecraft folder (`%APPDATA%\.minecraft` on Windows, `~/Library/Application Support/minecraft` on macOS, `~/.minecraft` on Linux).
4. Put `chevron-0.3.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 1.21.1 profile. Open **Mods** and check for **Chevron 0.3.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.3.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Place an **SGC Wall Panel**, **SGC Floor Panel** and **SGC Ceiling Light** to check the base blocks.
2. Place an **SGC Blast Door** and right-click it. It should open and close. Place an **Iris Control Console** within 12 blocks of a Stargate and right-click it. The gate iris should toggle.
3. Place a **Naquadah Generator** and right-click it with naquadah ingots. It should light up and show fuel left. Then build the reactor: make a 3x3 wall on the ground from **Reactor Casings** and one **Reactor Core** in the centre. Place the **Reactor Controller** on the ground directly in front of the bottom-centre casing. Right-click the controller. It should come online and glow.
4. Put a **ZPM** in your main hand, right-click the online controller, and check the ZPM charge bar and tooltip go up.
5. Place two **Transport Rings Platforms** within 64 blocks. Stand on one and right-click it. After about two seconds you should move to the other platform.
6. Use the **MALP Spawn Egg** and watch the rover walk around. Send it through an open Stargate if you want.
7. Check the Stargate and DHD from v0.2.0: place a Stargate and DHD within six blocks, dial Abydos, watch the ring, chevrons, kawoosh and horizon, then walk through and return.

## What was tested

The cloud build machine has no display. For v0.3.0:

- `./gradlew build` compiles the mod and packages `chevron-0.3.0.jar`.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack and reached **Done** with no errors. It was stopped by timeout after the test.
- The server test did **not** cover the client renderer, models, textures, sounds, the DHD screen, dialling, the kawoosh, teleporting, the iris, the blast door, the reactor structure check, generator fuelling, ZPM recharge, transport rings, the MALP model or AI, or the new recipes and advancements in play. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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

Code and original assets: MIT. See [LICENSE](LICENSE). Stargate is a trademark of its respective owners. This is a non-commercial fan project.
