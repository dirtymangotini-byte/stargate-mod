# Changelog

All notable changes to Chevron are listed here. Releases use tags `v0.x.0`.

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
