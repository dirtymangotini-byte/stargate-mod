# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). All code, textures and sounds are original works made for this project. No assets are copied from the shows, films or other mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)

## Current release: v0.2.0 (Gate and Abydos)

This release adds the first playable Stargate system:

- **Stargate** block with an original round four-block ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. Shift-right-click the gate base to open or close the iris.
- **DHD** and **Address Book**. Right-click the DHD, or use the book near a gate, to open the dialling computer. It has 39 glyph keys, seven address slots, two saved addresses, Clear, Back and Dial.
- **Seven-symbol dialling** with a spinning ring and chevrons that lock one by one, then the kawoosh and the open event horizon. A wormhole stays open for 30 seconds.
- **Abydos**, a new gate world with warm sky, flat sand terrain, its own blocks and a return gate with a DHD. The return gate is built the first time someone dials Abydos.
- **Naquadah, naquadria and trinium**: ores, raw items, ingots and metal blocks, with crafting, smelting, blasting, loot and Overworld ore generation.
- Original 16x16 block and item textures, 64x64 gate ring art, gate and chevron art, five original sound effects, recipes, loot tables, advancements and English names.
- Commands for testing: `/chevron dial <abydos|overworld>`, `/chevron close`, `/chevron iris`, `/chevron tp <abydos|overworld>`.

### Known limits in v0.2.0

- The Stargate is one base block with a four-block-tall ring drawn around it. It is placed from the Chevron creative tab.
- A DHD finds a gate within 6 blocks. The Address Book finds a gate within 8 blocks of the player.
- Only two addresses exist so far: Abydos and Overworld. An Overworld address opens the first registered gate in the Overworld.
- Abydos is a flat sand world. Ore generation and more varied terrain are planned for later phases.
- Iron tools cannot mine naquadria. Use a diamond pickaxe or better.

## Requirements

- Minecraft Java Edition **1.21.1**
- NeoForge **21.1.269** (the mod requires 21.1.269 or a newer 21.1.x build)
- Java **21** (Minecraft 1.21.1 already needs Java 21)
- A PC with a display to play. A phone cannot run this Java Edition mod.

## Install

1. Install NeoForge 21.1.269 for Minecraft 1.21.1. Use the official installer from <https://neoforged.net/> and choose **Install client**.
2. Start the NeoForge 1.21.1 profile once, then close the game.
3. Open your Minecraft folder (`%APPDATA%\.minecraft` on Windows, `~/Library/Application Support/minecraft` on macOS, `~/.minecraft` on Linux).
4. Put `chevron-0.2.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 1.21.1 profile. Open **Mods** and check for **Chevron 0.2.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.2.0 on a PC

1. Start a new world or open an existing one.
2. In the **Chevron** creative tab, take a **Stargate**, a **DHD** and an **Address Book**. Put the Stargate on flat ground and the DHD within six blocks of it.
3. Right-click the DHD. Press **Abydos**, then **Dial**. The ring should spin and the chevrons should light one by one. After about ten seconds the kawoosh should play and the blue event horizon should stay open for 30 seconds.
4. Walk into the event horizon. You should arrive in Abydos in front of the return gate. Look at the warm sky and sand, then use the return DHD, press **Overworld**, **Dial**, and walk through to come home.
5. Shift-right-click the gate base to close or open the iris. Try `/chevron tp abydos` and `/chevron tp overworld` as a fallback. Type `/chevron dial abydos` near a gate if you want to skip the DHD screen.
6. Mine naquadah and trinium ore in new Overworld chunks below Y 72, and naquadria ore below Y 24. Test the ingot, block, DHD, Stargate and Address Book recipes.

## What was tested

The cloud build machine has no display. For v0.2.0:

- `./gradlew build` compiles the mod and packages the jar.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod and reached **Done** with no data-pack or registration errors. It was stopped by timeout after the test.
- The server test did **not** cover the client renderer, models, textures, sounds, the DHD screen, dialling, the kawoosh animation, teleporting, the iris or Abydos landing. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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
