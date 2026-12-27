# Changelog

All notable changes to Chevron are listed here. Releases use tags `v0.x.0`.

## [v0.4.0] - 2026-12-27

### Added
- Chulak gate dimension with a warm dusk sky, flat grass highlands, and a fixed return gate and DHD prepared on first dial. Address glyphs are original Chevron choices.
- Chulak address on the DHD and Address Book screens (the address buttons now fit three addresses), `/chevron dial chulak`, and `/chevron tp chulak`.
- Jaffa Warrior, First Prime and System Lord entities with melee AI, target selection, distinct health and damage values, original box renderers and original skins.
- Craftable spawn eggs for the Jaffa, First Prime and System Lord. All three attack players on sight.
- Staff Weapon item with hitscan plasma blast (24 blocks, 6 damage, 2 seconds of fire, flame and smoke trail, 14-tick cooldown).
- Zat'nik'tel item with hitscan blast (14 blocks). First hit hurts, second hit within 8 seconds stuns (slowness, mining fatigue, weakness, glowing for 5 seconds), third hit within 8 seconds disintegrates. Creative players are protected.
- Ribbon Device item: heals the user for 4 health with regeneration, heals hurt nearby living entities for 2 health, 80-tick cooldown.
- Goa'uld Healing Device item: heals the user for 10 health with regeneration, 300-tick cooldown.
- Four new original sound effects (`staff_fire`, `zat_fire`, `zat_disintegrate`, `healing`), six new item textures and three humanoid entity skins.
- Seven new crafting recipes and the Chulak advancement.

### Changed
- Updated README with v0.4.0 install and testing steps.
- Version bumped to 0.4.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.4.0.jar`.
- All 178 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Ten Ogg sound files and four entity textures are present.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.4.0, loaded the data pack including the Chulak dimension, and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The cloud machine has no display, so no client was started. The Chulak sky, grass and fog, the DHD screen with three address buttons, the Jaffa/First Prime/System Lord renderers and skins, the staff weapon and Zat particles, all new item textures and the four new sounds were **not seen in game**.
- No player joined the test server. Dialling Chulak from a real gate, landing in Chulak, using its return DHD, the `tp chulak` command, Jaffa and Goa'uld spawning, AI, attacks, health and damage, staff weapon hitscan and range, Zat first hit, second-hit stun, third-hit disintegration, creative protection, ribbon and healing device heals and cooldowns, and the new recipes and advancement were **not exercised** in play.
- Stargate dialling and travel were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.4.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.4.0, then open the **Chevron** creative tab.
3. Place a Stargate and DHD within six blocks on flat ground, open the DHD and press **Chulak**, then **Dial**. Watch the ring and horizon, walk through, and check the Chulak sky, grass and return DHD. Press **Overworld** and **Dial** to come home. Try `/chevron tp chulak` as a fallback.
4. Spawn a Jaffa, a First Prime and a System Lord with their spawn eggs. Check their models and that they walk towards you and attack.
5. Use the Staff Weapon on a mob. Check the particle trail, 6 damage, the short fire and that blocks stop the blast.
6. Use the Zat on a mob three times within 8 seconds: first hit hurts, second stuns, third disintegrates. Check that a creative player is not disintegrated.
7. Use the Ribbon Device near a hurt player or mob, then use the Goa'uld Healing Device. Check the healing, particles and cooldowns. Try the new crafting recipes.

## [v0.3.0] - 2026-12-27

### Added
- SGC building set: SGC Wall Panel, SGC Floor Panel, SGC Ceiling Light, SGC Blast Door and Iris Control Console. Blast doors open and close on right-click. The iris console toggles a Stargate iris within 12 blocks.
- Naquadah Crystal and Control Crystal items with crafting recipes.
- Naquadah Generator with fuel storage, glow state, redstone output of 15 while lit, and fuel from naquadah ingots, raw naquadah or naquadah blocks.
- Naquadah Reactor multiblock: Reactor Casing, Reactor Core and Reactor Controller blocks. The controller checks the 3x3 casing wall with a central core, requires a lit generator within 6 blocks, glows while online and shuts down when the structure or power is lost.
- ZPM item with 1000 charge, charge bar, tooltip, and recharge at an online reactor controller (10% per use).
- Transport Rings Platform block and block entity: pairs with the nearest other platform within 64 blocks, charges for 40 ticks, then teleports every entity on the platform with particles and the new `rings_teleport` sound.
- MALP rover entity with 40 health, wandering and look-at-player goals, a custom flat-shaded renderer, an original skin, and a craftable spawn egg.
- Thirteen new crafting recipes, block tags for the new blocks, loot tables, two advancements (SGC Engineer and Zero Point Power), and one new original sound effect.

### Changed
- Updated README with v0.3.0 install and testing steps.
- Version bumped to 0.3.0 in Gradle and mod metadata. The startup log now reads the version from the mod container.

### Tested
- `./gradlew build` passes and produces `chevron-0.3.0.jar`.
- All 160 generated JSON files parse. Every texture and model parent referenced by Chevron models exists.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.3.0, loaded the data pack and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The cloud machine has no display, so no client was started. The block and item models, textures, textures of the new machines, the SGC blocks, blast door open model, iris console, generator glow, reactor controller faces and glow, transport rings active model, ZPM bar and tooltip, MALP renderer and skin, sounds and particles were **not seen in game**.
- No player joined the test server. Fuelling the generator, the reactor structure check, reactor shutdown on broken casing or empty generator, ZPM recharge, blast door collision, iris console range, transport rings pairing and teleport, MALP spawning and movement, and sending a MALP through a gate were **not exercised**. The new recipes and advancements were **not tested in a crafting table or in play**.
- Stargate dialling and travel were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.3.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.3.0, then open the **Chevron** creative tab.
3. Place SGC wall, floor and light blocks. Place a blast door and right-click it to open and close it. Place an iris console within 12 blocks of a Stargate and right-click it to toggle the iris.
4. Place a generator and right-click it with naquadah ingots. Build a 3x3 wall of reactor casings with a reactor core in the centre, on the ground, and put the reactor controller on the ground in front of the bottom-centre casing. Right-click the controller to bring it online.
5. Hold a ZPM, right-click the online controller, and check that the ZPM charge goes up.
6. Place two transport rings platforms within 64 blocks, stand on one and right-click it. Check that you move to the other platform after about two seconds.
7. Use the MALP spawn egg, watch the rover, and try sending it through an open Stargate. Try the recipes for crystals, control crystals, the generator, reactor parts, rings, ZPM and the spawn egg.

## [v0.2.0] - 2026-12-27

### Added
- Registered Stargate, DHD, naquadah ore, deepslate naquadah ore, naquadria ore, trinium ore, deepslate trinium ore, raw naquadah block, naquadah block, naquadria block, trinium block, Abydos sand and Abydos sandstone, with block items.
- Added raw naquadah, naquadah ingot, raw naquadria, naquadria ingot, raw trinium, trinium ingot and Address Book items, plus a Chevron creative tab.
- Added the Stargate block entity with seven-symbol dialling, chevron lock timing, kawoosh, 30-second wormhole, iris and two-way gate linking.
- Added the original round gate renderer: 39-plate ring, nine chevrons, event horizon, unstable vortex and iris.
- Added the DHD and Address Book dialling computer screen with 39 glyph keys, seven slots, saved addresses, Clear, Back and Dial.
- Added Abydos: a custom dimension with warm custom biome sky and fog, flat sand/sandstone terrain, and a fixed return gate and DHD built on first dial.
- Added Overworld ore generation for naquadah, trinium and naquadria, with configured features, placed features and NeoForge biome modifiers.
- Added 27 original textures (blocks, items, gate parts) and five original Ogg Vorbis sounds.
- Added crafting, smelting and blasting recipes, block loot tables (silk touch and fortune for ores), block tags and four advancements.
- Added `/chevron dial`, `/chevron close`, `/chevron iris` and `/chevron tp` commands.
- Added an automatic Gradle build workflow that attaches the matching jar to GitHub releases.

### Changed
- Switched to NeoForge's binary-patched development jar (`disableRecompilation = true`) so `./gradlew build` works without the memory-heavy decompile step.
- Updated README with v0.2.0 install and testing steps.

### Tested
- `./gradlew build` passes and produces `chevron-0.2.0.jar`.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.2.0, loaded the data pack and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The test machine has no display, so no client was started. The block and item models, textures, ring renderer, chevron animation, horizon, kawoosh, iris, DHD screen, buttons, sounds, particles, tooltips and creative tab were **not seen in game**.
- No player joined the test server. Dialling from the DHD or commands, chevron timing, the wormhole link, walking through the horizon, landing in Abydos, returning to the Overworld, the iris blocking travel, gate registration after placing or breaking a gate, and `/chevron tp` were **not exercised**.
- Ore generation in newly generated Overworld chunks and the Abydos biome/dimension beyond server startup were **not walked through in game**.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.2.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** and check for Chevron 0.2.0. Open the **Chevron** creative tab.
3. Place a **Stargate** and a **DHD** within six blocks on flat ground. Right-click the DHD, press **Abydos**, then **Dial**. Check the spinning ring, the seven chevrons, the kawoosh and the horizon.
4. Walk into the horizon. Check that you arrive in Abydos, look at the sky and sand, then press **Overworld** and **Dial** on the return DHD and walk back.
5. Shift-right-click the gate base to test the iris. Try `/chevron tp abydos`, `/chevron tp overworld` and `/chevron dial abydos` near a gate if a screen control does not work.
6. Mine the new ores in fresh chunks and try the recipes.

## [v0.1.0] - 2026-12-27

### Added
- NeoForge 21.1.269 project for Minecraft 1.21.1, built with the official ModDevGradle setup and Gradle 9.2.1.
- Java 21 toolchain and reproducible Gradle wrapper (`./gradlew build`).
- Mod entry point, mod metadata, original logo, README, MIT licence and GitHub build workflow.
- First release jar attached to the GitHub release.

### Not tested in game
- No game content existed in this phase. The jar was compiled and packaged, but it was not started in a Minecraft client or server.
