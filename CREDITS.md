# Credits and third-party work

Chevron's own code and original assets are MIT licensed (see [LICENSE](LICENSE)). Chevron also includes or adapts work from the open source projects below. Each project was checked by reading its licence file in the repository before use. v0.6.0 through v0.12.0 added no new third-party work; they only reuse the two projects below for the same parts. The concept art on the project website (`docs/assets/art/`) is original art made for this project; the icon and recipe images on the site are copies of the mod's own textures and recipe files. v0.13.0 adds NeoForge Energy (FE) support and common `c:` material tags. It uses only NeoForge's own energy capability API (`net.neoforged.neoforge.energy`, `Capabilities.EnergyStorage`) and standard tag names. No code or assets were taken from Mekanism, Powah, Applied Energistics 2, Extreme Reactors, Flux Networks, Immersive Engineering, Ender IO or Create; those names are listed only to say which mods speak the same FE standard.

v0.25.0 and v0.26.0 add no new third-party work. All new code, models, textures, structures, run generation and the addon API example are original works made for this project. The addon API uses only the Java standard library (`java.util.ServiceLoader` and `java.util.function.Function`).

## Used in Chevron

### Bren-Reforged Unofficial
- Repository: <https://github.com/QmkrAcel/Bren-Reforged-NeoForge-1.21.1>
- Licence: MIT (`LICENSE` in the repository, "Copyright (c) 2026 QmkrAcel").
- Target: NeoForge 1.21.1, Java 21.
- What was used: gun shooting patterns from `GunItem.java`, `GunWithMagItem.java` and `BulletEntity.java`, adapted for our P90 and MP5. This covers fire cooldown, shot spread, muzzle position, projectile spawn and travel, and hit handling. The adapted code is in `src/main/java/com/chevron/mod/item/GunItem.java` and `src/main/java/com/chevron/mod/entity/BulletEntity.java`, with attribution comments.
- Changes made: removed the magazine and ammo system, used our own item sounds, models and textures, and added block-hit smoke particles.

### Simple Planes
- Repository: <https://github.com/przemykomo/simple-planes>
- Licence: LGPL-3.0 (`LICENSE` in the repository; `gradle.properties` shows Minecraft 1.21.1 and NeoForge 21.1.248).
- What was used: seat and passenger patterns from `entities/PlaneEntity.java` (`getControllingPassenger`, `positionRider`, `canAddPassenger`) and pilot input handling (`zza`/`xxa`), and the spawn-item pattern from `items/PlaneItem.java`. The adapted code is in `src/main/java/com/chevron/mod/entity/ShipEntity.java` and `src/main/java/com/chevron/mod/block/ShipCoreBlock.java`, with attribution comments.
- Licence note: the adapted portion of these files remains under LGPL-3.0. The rest of Chevron is MIT.
- Changes made: replaced the plane model, hull, controls and sounds with our own ship types (Death Glider, Al'kesh, Ha'tak), hull-block assembly with a ship core, and our own models and textures.

## Checked and rejected

| Project | Licence found | Reason not used |
| --- | --- | --- |
| Immersive Aircraft | GPL-3.0-only (`LICENSE`) | GPL-3.0 is not in the allowed licence list for reuse here. |
| Small Ships | All Rights Reserved (`LICENSE`) | Reuse is forbidden. |
| Valkyrien Skies 2 | Root `LICENSE` is LGPL-3.0, but `mods.toml` says Apache-2.0; official branches are for 1.20.1/main | Conflicting licence statements, no official NeoForge 1.21.1 build, and unofficial forks have Apache/GPL conflicts. |
| Create | Code MIT, assets All Rights Reserved | Assets cannot be reused and it is a heavy runtime dependency. |
| Vanilla Guns Mod / goldbocman/bren_port | CC0 1.0 (`LICENSE`) | CC0 is not in the allowed list; MIT Bren-Reforged Unofficial was used instead. |

## v0.27.0

All v0.27.0 code, textures, models, recipes and text are original work made for Chevron: the FE Defence Turret and the Lantean pillar, glass and tile decor blocks. No code, art, sound, text or data was copied from another Stargate mod.
