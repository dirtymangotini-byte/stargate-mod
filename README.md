# Chevron

**Chevron is the Stargate mod for Minecraft 1.21.1 on NeoForge 21.1.269 with Java 21.**

Chevron is an unofficial fan project. It adds Stargate gates, worlds, people, weapons, ships and machines from the Stargate films and series (SG-1, Atlantis and Universe). All code, textures and sounds are original works made for this project. No assets are copied from the shows, films or other mods.

- Repository: <https://github.com/dirtymangotini-byte/stargate-mod>
- Releases and jars: <https://github.com/dirtymangotini-byte/stargate-mod/releases>
- Changelog: [CHANGELOG.md](CHANGELOG.md)

## Current release: v0.4.0 (Chulak, Jaffa, Goa'uld and Weapons)

This release adds the Chulak gate world, the Jaffa and Goa'uld, and the first weapons and healing devices:

- **Chulak**: a new gate world with a warm dusk sky, flat grass highlands, and a fixed gate with DHD. Dial it from a DHD with the **Chulak** button, `/chevron dial chulak` near a gate, or `/chevron tp chulak`.
- **Jaffa Warrior**, **First Prime** and **System Lord**: hostile humanoid mobs with original box renderers and skins. Jaffa have 30 health, First Primes 46, System Lords 100. Each has a craftable spawn egg. They attack players on sight.
- **Staff Weapon**: right-click fires an instant plasma blast up to 24 blocks. It deals 6 damage, sets the target on fire for 2 seconds, leaves flame and smoke particles and has a short cooldown.
- **Zat'nik'tel**: right-click fires a short electric blast up to 14 blocks. The first hit on a target deals 1 damage, the second within 8 seconds stuns it (heavy slowness, mining fatigue, weakness and glowing for 5 seconds), and the third within 8 seconds disintegrates it with particles. Creative players cannot be disintegrated.
- **Ribbon Device**: heals the user for 4 health, gives short regeneration, and heals hurt nearby living entities for 2 health. It has an 80-tick cooldown.
- **Goa'uld Healing Device**: heals the user for 10 health with regeneration, with a 300-tick cooldown.
- Four new original sound effects (`staff_fire`, `zat_fire`, `zat_disintegrate`, `healing`), original item and entity textures, seven new recipes, and the **Chulak** advancement.

### Also in v0.4.0 (from earlier phases)

- Stargate with original round ring, nine chevrons, event horizon, kawoosh, iris and wormhole link. DHD and Address Book dialling screen with three saved addresses: Abydos, Chulak and Overworld.
- Abydos and Chulak gate worlds with fixed return gates and DHDs.
- Naquadah, naquadria and trinium ores, raw items, ingots and blocks with Overworld ore generation.
- SGC building set: wall, floor, ceiling light, blast door and iris control console.
- Naquadah Generator, Naquadah Reactor multiblock, ZPM, Transport Rings Platform and MALP rover.

### Known limits in v0.4.0

- Chulak is flat grass highlands. Jaffa, First Primes and System Lords do not spawn naturally there yet. Use their spawn eggs or `/summon chevron:jaffa`, `/summon chevron:first_prime` or `/summon chevron:system_lord`.
- The Jaffa and Goa'uld have melee AI only. They do not use staff weapons themselves yet.
- The staff weapon and Zat are hitscan items with cooldowns. They have no ammo system.
- Zat hit counts are stored per target in NBT. They reset after 8 seconds without a hit.
- A DHD finds a gate within 6 blocks. The Address Book finds a gate within 8 blocks. The iris console finds a gate within 12 blocks.
- The MALP rover has no storage or remote control yet.
- Abydos and Chulak are flat worlds. Ore generation and more varied terrain are planned for later phases.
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
4. Put `chevron-0.4.0.jar` (not `-sources.jar`) in the `mods` folder.
5. Start the NeoForge 21.1.269 profile. Open **Mods** and check for **Chevron 0.4.0**.

For a server, install NeoForge 21.1.269 for the server and put the same jar in its `mods` folder.

## Try v0.4.0 on a PC

1. Start a new world and open the **Chevron** creative tab. Take a **Stargate** and a **DHD**, place them within six blocks on flat ground, and dial **Chulak** from the DHD. Watch the ring, chevrons, kawoosh and horizon, then walk through. Check the Chulak sky, grass and return DHD. Dial **Overworld** to come back, or use `/chevron tp chulak` and `/chevron tp overworld` as a fallback.
2. Spawn a **Jaffa**, a **First Prime** and a **System Lord** with their spawn eggs. Check their look, that they walk towards you and attack, and their health and damage.
3. Use the **Staff Weapon** on a mob from several blocks away. Check the flash, flame and smoke particles, the 6 damage and the short fire. Check that blocks stop the blast.
4. Use the **Zat'nik'tel** on a mob three times within 8 seconds. First hit should hurt a little, second hit should stun it, third hit should disintegrate it with particles. Check that a creative player is not disintegrated.
5. Hurt yourself, then use the **Ribbon Device** near another hurt player or mob. Check the healing and cooldown. Use the **Goa'uld Healing Device** and check the larger heal and the longer cooldown.
6. Try the new recipes for the staff weapon, Zat, ribbon device, healing device and the three spawn eggs.

## What was tested

The cloud build machine has no display. For v0.4.0:

- `./gradlew build` compiles the mod and packages `chevron-0.4.0.jar`.
- All 178 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Ten sound files are present.
- A headless dedicated server for 1.21.1 with NeoForge 21.1.269 loaded the mod's data pack, including the Chulak dimension, and reached **Done** with no errors. It was stopped by timeout after the test.
- The server test did **not** cover the client renderer, models, textures, sounds, the DHD screen, dialling, the kawoosh, teleporting, the Chulak landing, the Jaffa/First Prime/System Lord renderers, skins or AI, the staff weapon, Zat hit counting, stun, disintegration, healing devices, or the new recipes and advancement in play. Those need a real client on a PC. The release notes and [CHANGELOG.md](CHANGELOG.md) say this plainly.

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
