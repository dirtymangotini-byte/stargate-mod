# Chevron test guide

This guide lists every test step for Chevron v0.16.0. The cloud build machine has no display, so the **client checklist has not been run yet**. Run it on a PC with a display and report what breaks.

## What the build machine checks

| Check | Command | Result for v0.16.0 |
| --- | --- | --- |
| Build and jar | `./gradlew build` | Pass. `build/libs/chevron-0.16.0.jar` |
| Registry and resource audit | `python3 tools/audit_registry.py` | Pass. 36 blocks, 69 items, 12 entities, 60 recipe results, 329 JSON files |
| Headless self-test | `bash tools/run_fe_selftest.sh` | Pass. 16 of 16 checks |
| Cross-mod FE test | `bash tools/run_crossmod_fe_test.sh` | Pass. 17 of 17 checks with Powah 6.2.10: generator pushed 200 FE into a Powah energy cell in 5 ticks |
| Server smoke | `./gradlew runServer` | Reaches `Done` with no errors |
| Game client | (not possible on the build machine) | Not run |

The 16 base self-test checks are:

1. `generator_pushes_fe` - 40 FE per tick to a neighbour.
2. `reactor_pushes_fe_while_online` - 400 FE per tick.
3. `zpm_charge_cost_200_fe_per_tenth_percent` - 200 FE per 0.1%, including the 199 FE edge case.
4. `consumer_pull_respects_source_transfer_limit` - one pull never exceeds the source limit.
5. `rings_buffer_charges_at_source_rate`.
6. `iris_buffer_charges_and_pays_1000_fe_cost`.
7. `shield_buffer_charges_and_pays_10000_fe_raise_cost`.
8. `shield_drains_100_fe_per_second_and_lowers_when_empty`.
9. `machine_power_messages_match_language_text`.
10. `config_defaults_match_documented_values`.
11. `gun_ammo_and_reload_from_magazine`.
12. `ship_cargo_saves_and_all_kinds_have_weapons`.
13. `city_shield_blocks_projectiles`.
14. `natural_mob_spawns_in_gate_worlds`.
15. `gate_world_landmark_builds_once`.
16. `admin_helpers_fill_fe_and_build_rig`.

The 17th check, `cross_mod_fe_transfer`, runs only when another mod with a known FE block is loaded. `tools/run_crossmod_fe_test.sh` downloads Powah 6.2.10, cloth-config 15.0.166 and GuideME 21.1.22 into `run/mods`, runs the self-test, and removes the jars again. Chevron does not bundle Powah.

## Client checklist (PC with a display)

Use Minecraft Java Edition 1.21.1, NeoForge 21.1.269 and Java 21.

### 1. Install and start
1. Put `chevron-0.16.0.jar` in the `mods` folder.
2. Start the game. Open **Mods** and check for **Chevron 0.16.0**.
3. Open the **Chevron** creative tab. Check the **P90 Magazine** and **MP5 Magazine** icons.

### 2. Gate worlds and landmarks
1. Start a new world. Place a Stargate and a DHD within six blocks on flat ground. Open the DHD and check that ten address buttons fit in one row.
2. Dial Abydos and walk through. Check the sandstone ruin to the east of the gate (floor, pillars, centre block and light).
3. Do the same for Chulak (stone hall), Dakara (temple arch), Cimmeria (timber hall), Langara (lab ruin), Lantea (Atlantis tower over the water), Othala (quartz hall), Celestis (priory hall) and Destiny (hull corridor). A second dial to the same world must not rebuild the structure.
4. Check the return DHD and `/chevron tp <world>` for all nine worlds.

### 3. Natural spawns
1. Travel to Chulak at night or in darkness. Check Jaffa and a rarer First Prime.
2. Travel to Dakara in darkness. Check Jaffa and a rare System Lord.
3. Travel to Lantea in darkness. Check Wraith and a rarer Wraith Queen.
4. Check that Tok'ra (Cimmeria), Replicators (Langara), Asgard (Othala) and Ori Priors (Celestis) still spawn.

### 4. Guns, ammo and reload
1. Take a P90 and an MP5. Right-click to fire. Both start empty and show "The gun is empty. Press R to reload."
2. Craft magazines: P90 Magazine (iron ingots and gunpowder) and MP5 Magazine (iron ingots, gunpowder and flint).
3. Hold the P90 and press **R** (key bindings: Chevron > Reload gun). Check the chat message, the tooltip "Rounds: 30 of 30" and that one magazine is used.
4. Fire 30 rounds. Check that the gun empties and that pressing R with no magazine shows "No matching magazine in your inventory."
5. Try the MP5 magazine in the P90. It must not load.
6. Check the key bindings menu shows the Chevron category with **Reload gun** (R) and **Fire ship weapon** (G).

### 5. FE machines, config and tooltips
1. Put an FE cable or battery next to a fuelled **Naquadah Generator**, a **Transport Rings** platform, an **Iris Control** console and a **City Shield Core**. Check that buffers fill and costs are paid (rings 5,000 FE, iris 1,000 FE, shield 10,000 FE raise plus 100 FE/s).
2. Hover each machine item and a ZPM. Check the FE tooltip lines.
3. Stop the server or client. Edit `config/chevron-common.toml` (for example set `generatorFePerTick` to 80) and restart. Check that the generator makes 80 FE per tick and the tooltip shows 80. Set it back to 40.
4. With **Powah**, **Mekanism** or another FE mod installed, check that a cable or battery can fill the Chevron machines and that the generator fills a battery. The automated Powah check proves generator-to-Powah transfer; check the other direction in play.

### 6. Ships
1. Build a Death Glider (10 Ship Hull blocks in a 3 x 2 x 5 box around the Death Glider Core). Right-click the core.
2. Board the ship. Press **G** to fire the ship weapon. Check the shot hits a mob or block and that the cooldown is short.
3. Dismount. Shift-right-click the ship to open its 27-slot **Ship Cargo** screen. Move items in and out, close the screen, and reopen it. Reload the world and check the items are still there.
4. Fly the ship through an open gate. Check that the ship and pilot arrive at the linked gate. Repeat with a Puddle Jumper, Al'kesh and Ha'tak.

### 7. City shield
1. Raise the City Shield Core (10,000 FE when an FE source is next to it).
2. Shoot an arrow or a bullet at the shield zone from inside or outside. Check that the projectile stops at the 24-block zone with particles.
3. Check that hostile mobs in the zone still take damage and that players get resistance.

### 8. JEI (optional)
1. Install JEI for 1.21.1 NeoForge. Hover the generator, reactor controller, ZPM, rings, iris console, shield core, P90, magazines and Ship Hull.
2. Open the JEI info page (U key or the info tab, depending on JEI version) and check that the FE costs and charging rules show. JEI is optional; the mod works without it.

### 9. Admin test helpers (cheats or operator)
1. `/chevron rig` - builds a stone floor with a fuelled generator, reactor controller, two ring platforms, an iris console and a city shield core.
2. `/chevron fe 5000` - sets the buffer of Chevron machines within 8 blocks to 5,000 FE.
3. `/chevron zpm` - fills the ZPM in your main hand.
4. `/chevron dial <world>`, `/chevron close`, `/chevron iris`, `/chevron tp <world>` still work.

## Known not tested
- No game client has been started for any version from v0.1.0 to v0.16.0.
- Key presses, the ship cargo screen, JEI info pages, tooltips, mob spawning in play, and ship flight are compiled and loaded on a headless server only.
- Mekanism 10.7.20 loads beside Chevron without errors, but its machines accept FE only after a player sets their side configuration. The automated cross-mod proof uses Powah 6.2.10.
