# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Current release: v0.10.0 (Ori Priors and Celestis)

This release adds the Ori Priors and their home world:

- **Ori Prior**: a robed hostile humanoid with 80 health and 6 attack damage. It has an original flat-shaded renderer and skin with a hood, pale face, gold trim, glowing eyes and an Ori staff. It attacks players on sight. Craftable **Ori Prior Spawn Egg**.
- **Celestis**: a new gate world with a warm red-gold sky, stone brick floor, fixed gate and DHD. Ori Priors spawn naturally in darkness here. Dial it with the **Celestis** button on the DHD, `/chevron dial celestis` near a gate, or `/chevron tp celestis`.
- The DHD and Address Book screen is wider and holds nine addresses in one row: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala, Celestis and Overworld.
- One new recipe, the **Celestis** advancement, and original entity and item textures.
- **Reuse**: v0.10.0 adds no new third-party code. It reuses the projects in [CREDITS.md](CREDITS.md): Bren-Reforged Unofficial (MIT) for gun patterns and Simple Planes (LGPL-3.0, adapted portion stays LGPL-3.0) for seat and pilot input patterns.

### Also in v0.10.0 (from earlier phases)

- Stargate and Pegasus Stargate with original round ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. Seven- and eight-symbol addresses.
- Gate worlds: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala and Celestis.
- Ores, SGC building set, Atlantis blocks, City Shield Core, Naquadah Generator, Naquadah Reactor, ZPM, Transport Rings and MALP rover.
- Mobs: Jaffa, First Prime, System Lord, Tok'ra, Replicator, Wraith, Wraith Queen, Asgard and Ori Prior.
- Weapons and gear: Staff Weapon, Zat'nik'tel, Ribbon Device, Healing Device, P90, MP5, SGC armour and Asgard Beaming Device.
- Ships: Death Glider, Al'kesh, Ha'tak, Puddle Jumper (gate-capable), Wraith Dart, Hive Ship and Daedalus-class.

### Known limits in v0.10.0

- The Ori Prior has melee AI only. It does not use ranged powers, shields or conversion yet.
- Celestis is a flat stone brick world with a fixed gate. There is no Ori city or Prior temple yet.
- Ori Priors spawn in darkness in Celestis. Use the spawn egg or `/summon chevron:ori_prior` elsewhere.
- The Asgard are peaceful and wander only. The Asgard Beaming Device works within one dimension and needs a clear line of sight.
- The Daedalus-class and other ships have no weapons. Wraith and Jaffa mobs do not spawn naturally.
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
4. Put `chevron-0.10.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.10.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.10.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and open the DHD. Check that nine address buttons fit in one row.
2. Press **Celestis** and **Dial**, walk through, and check the warm red-gold sky, stone brick floor and return DHD. Look for Ori Priors at night or in a dark spot, or use the **Ori Prior Spawn Egg**. Check their look, that they walk towards you and attack, and their health and damage. Try `/chevron tp celestis`.
3. Try the Ori Prior spawn egg recipe and check the **Celestis** advancement.
4. Quickly re-check v0.9.0 features (eight-chevron Othala dial, Asgard Beaming Device, Daedalus) after the DHD screen width change.

## What was tested

The cloud build machine has no display. For v0.10.0:

- `./gradlew build` compiles the mod and packages `chevron-0.10.0.jar`.
- All 291 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Thirteen Ogg sound files and eighteen entity textures are present.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack, including the Celestis dimension and Ori Prior spawn entry, and reached **Done** with no errors. It was stopped by timeout after the test. The first server run logged a missing spawn placement error for the Ori Prior; the spawn placement was added and the rerun had no errors.
- The server test did **not** cover the client, so the Ori Prior renderer and skin, Celestis sky and terrain, nine-button DHD screen, natural spawning, Ori Prior attacks and stats, the new recipe and advancement, or any earlier gameplay were **not seen or exercised in a running game**. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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
