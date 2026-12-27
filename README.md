# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). Most code, textures and sounds are original works made for this project. Chevron also includes third-party open source work under compatible licences. See [CREDITS.md](CREDITS.md) for each project, its licence and exactly what was used. No assets are copied from the shows, films or other Stargate mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)
- Third-party credits and licences: [CREDITS.md](CREDITS.md)

## Current release: v0.9.0 (Asgard, Othala, Beaming, Daedalus-class and 8-chevron Addresses)

This release adds the Asgard, their home world, beaming, the Daedalus-class ship and eight-chevron addresses:

- **Asgard**: a peaceful, short grey alien with 20 health, an original flat-shaded renderer and skin, a craftable **Asgard Spawn Egg**, and natural spawns in Othala.
- **Othala**: a new gate world with a cool violet sky, grass floor, fixed gate and DHD. Othala uses an **eight-symbol address**. Dial it with the **Othala** button on the DHD, `/chevron dial othala` near a gate, or `/chevron tp othala`.
- **8-chevron addresses**: the dial screen now has eight symbol slots and accepts seven-symbol and eight-symbol addresses. The Othala address needs eight chevrons. A wrong address shows an error message. Dialling fails with a message when the destination gate is missing or busy.
- **Asgard Beaming Device**: right-click to beam yourself to the block you look at within **32 blocks**. Sneak-right-click to beam a mob you look at within **16 blocks** to that spot. Cooldown: **10 seconds**. Beaming fails with a message when the target is in an unloaded chunk, has no room to stand, or the beam path is blocked by a solid block.
- **Daedalus-class**: a new buildable ship with its own core, model and skin. Put a **Daedalus Core** in a 7x5x9 box with at least 44 **Ship Hull** blocks and right-click the core.
- The DHD and Address Book screen is wider and holds eight addresses in one row: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala and Overworld.
- Three new recipes, two advancements (**Othala** and **Daedalus**), one new sound (`asgard_beam`), and original textures.
- **Reuse**: v0.9.0 adds no new third-party code. It reuses the projects in [CREDITS.md](CREDITS.md): Bren-Reforged Unofficial (MIT) for gun patterns and Simple Planes (LGPL-3.0, adapted portion stays LGPL-3.0) for seat and pilot input patterns.

### Also in v0.9.0 (from earlier phases)

- Stargate and Pegasus Stargate with original round ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. DHD and Address Book with eight saved addresses.
- Gate worlds: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea and Othala.
- Ores, SGC building set, Atlantis blocks, City Shield Core, Naquadah Generator, Naquadah Reactor, ZPM, Transport Rings and MALP rover.
- Mobs: Jaffa, First Prime, System Lord, Tok'ra, Replicator, Wraith and Wraith Queen.
- Weapons and gear: Staff Weapon, Zat'nik'tel, Ribbon Device, Healing Device, P90, MP5 and SGC armour.
- Ships: Death Glider, Al'kesh, Ha'tak, Puddle Jumper (gate-capable), Wraith Dart and Hive Ship.

### Known limits in v0.9.0

- The Asgard are peaceful and wander only. They do not trade, fight or beam players by themselves.
- The Asgard Beaming Device moves only the user or one mob that the user looks at. It works within one dimension and needs a clear line of sight. It cannot beam through walls or into unloaded chunks.
- Beaming has a cooldown only. It does not use fuel or power.
- The Daedalus-class has no weapons, fighters or beaming room yet. It is a normal flyable ship.
- Othala is a flat grass world with a fixed gate. There is no Asgard city or protected planet site yet.
- The Othala address is the only eight-symbol address so far.
- Wraith and Wraith Queens do not spawn naturally. Jaffa and Goa'uld do not spawn naturally either.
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
4. Put `chevron-0.9.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.9.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.9.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and open the DHD. Check that eight address buttons fit in one row.
2. Press **Othala** and **Dial**. Check that the gate locks eight chevrons and opens. Walk through and check the violet sky, grass floor, return DHD and Asgard walking around. Spawn an Asgard with its spawn egg and check its look. Try `/chevron tp othala`.
3. On the DHD, clear the address and enter a wrong address of eight symbols. Check the error message. Try `/chevron dial othala` when the Othala gate is busy and check the message.
4. Take the **Asgard Beaming Device**. Look at a block within 32 blocks and right-click. Check that you appear on top of it with particles, that the 10-second cooldown starts, and that using it again during the cooldown does nothing. Look at a wall with a room behind it and check that beaming through it fails with a message. Sneak-right-click a mob you look at within 16 blocks and check that the mob moves to the target spot.
5. Build a **Daedalus-class**: put a Daedalus Core in a 7x5x9 box with at least 44 Ship Hull blocks and right-click the core. Check that it spawns, that you board it, and that W/A/S/D and Shift fly it.
6. Try the three new recipes and check the **Othala** and **Daedalus** advancements.

## What was tested

The cloud build machine has no display. For v0.9.0:

- `./gradlew build` compiles the mod and packages `chevron-0.9.0.jar`.
- All 285 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Thirteen Ogg sound files and seventeen entity textures are present.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack, including the Othala dimension and Asgard spawn entry, and reached **Done** with no errors. It was stopped by timeout after the test.
- The server test did **not** cover the client, so the Asgard renderer and skin, Othala sky and terrain, eight-button DHD screen, eight-chevron dial sequence, beaming particles, sound and safety checks, Daedalus model, boarding and flight, new recipes and advancements, or any earlier gameplay were **not seen or exercised in a running game**. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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
