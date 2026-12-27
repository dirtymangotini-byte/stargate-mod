# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). All code, textures and sounds are original works made for this project. No assets are copied from the shows, films or other mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Latest jar: see the [Releases](https://github.com/dirtymangotini-byte/stargate-mod/releases) page.
- Changelog: [CHANGELOG.md](CHANGELOG.md)

## Current release: v0.1.0 (project foundation)

v0.1.0 is the project skeleton. It has no gameplay content yet. The mod loads its metadata and logo; the first gate arrives in v0.2.0.

## Requirements

- Minecraft Java Edition **1.21.1**
- NeoForge **21.1.269** (the mod requires 21.1.269 or a newer 21.1.x build)
- Java **21** (Minecraft 1.21.1 already needs Java 21)
- A PC with a display to play. A phone cannot run this Java Edition mod.

## Install

1. Install NeoForge 21.1.269 for Minecraft 1.21.1. The [NeoForge downloads page](https://neoforged.net/) and the official installer are the safe source. Run the installer and choose **Install client**.
2. Open the Minecraft launcher and start the NeoForge 1.21.1 profile once. Close the game.
3. Open your Minecraft folder (`%APPDATA%\.minecraft` on Windows, `~/Library/Application Support/minecraft` on macOS, `~/.minecraft` on Linux).
4. Put the release jar (for example `chevron-0.1.0.jar`) in the `mods` folder. Make sure it is the jar, not the sources jar.
5. Start the NeoForge 1.21.1 profile again. In **Mods**, you should see **Chevron 0.1.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## What was tested

The cloud build machine has no display. Each release is compiled and packaged with `./gradlew build`, and the jar is checked for the expected files. The game is **not** started in a client on the build machine. Textures, sounds, models, menus, animations and gameplay feel must be tested on a PC. Each release note in [CHANGELOG.md](CHANGELOG.md) lists exactly what was not tested in game and the short steps to try it.

## Build from source

You need JDK 21 and network access for the first build.

```bash
./gradlew build
```

The jar is written to `build/libs/chevron-<version>.jar`. The sources jar next to it is not needed in the `mods` folder.

Useful development commands:

```bash
./gradlew runClient   # needs a display
./gradlew runServer   # headless server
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
