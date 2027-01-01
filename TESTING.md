# Chevron test guide

This guide lists every test step for Chevron v0.17.1. The cloud build machine has no display, so the **client checklist has not been run yet**. Run it on a PC with a display and report what breaks.

## What the build machine checks

| Check | Command | Result for v0.17.1 |
| --- | --- | --- |
| Build and jar | `./gradlew build` | Pass. `build/libs/chevron-0.17.1.jar` |
| Registry and resource audit | `python3 tools/audit_registry.py` | Pass. 38 blocks, 79 items, 13 entities, 70 recipe results, 366 JSON files |
| Headless self-test | `bash tools/run_fe_selftest.sh` | Pass. 25 of 25 checks |
| Cross-mod FE test | `bash tools/run_crossmod_fe_test.sh` | Pass. 26 of 26 checks with Powah 6.2.10: generator to Powah cell and Powah cell to generator |
| Server smoke | `./gradlew runServer` | Reaches `Done` with no errors |
| Game client | (not possible on the build machine) | Not run |

The 25 base self-test checks are:

1. `generator_pushes_fe` - 40 FE per tick to a neighbour.
2. `reactor_pushes_fe_while_online` - 400 FE per tick.
3. `zpm_charge_cost_200_fe_per_tenth_percent`.
4. `consumer_pull_respects_source_transfer_limit`.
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
17. `v17_config_defaults` - gate open time, ship hull, reactor heat, relay and computer values.
18. `reactor_heat_rises_cools_and_overheats`.
19. `power_relay_transfers_and_links`.
20. `ship_hull_repairs_and_saves`.
21. `random_and_datapack_gate_addresses` - hash-mapped random addresses and data-pack addresses resolve.
22. `dialing_computer_state` - FE buffer and stored address save.
23. `gate_lockdown_access` - owner, allowed list, redstone and locked target rules.
24. `gate_room_protection` - nearby block breaks by non-allowed players are cancelled; the owner and far positions are not protected.
25. `living_gate_incoming_timer_flow` - dial starts, the target shows the incoming warning, opens, and both gates close at the 30-second timer.

With Powah 6.2.10, cloth-config 15.0.166 and GuideME 21.1.22 in `run/mods`, check 26 is `cross_mod_fe_transfer`. It tests both directions: a fuelled Chevron generator pushed 200 FE into a Powah energy cell in 5 ticks, and FE moved back from the Powah cell into a Chevron generator (40 FE). The downloaded jars are removed after the run; Chevron does not bundle Powah.

## Client checklist (PC with a display)

Use Minecraft Java Edition 1.21.1, NeoForge 21.1.269 and Java 21.

### 1. Install and start
1. Put `chevron-0.17.1.jar` in the `mods` folder.
2. Start the game. Open **Mods** and check for **Chevron 0.17.1**.
3. Open **Options > Mods > Chevron > Config** and check the new config screen shows the FE, gate, ship and relay values.
4. Open the **Chevron** creative tab. Check the new items: Refined Naquadah, Field Manual, Address Note, AP magazines, Gun Scope, Gun Suppressor, Grenade, Dialing Computer, Power Relay.

### 2. Living Stargate and access control
1. Build two gates in two worlds (or a gate and a DHD in each). Dial from one DHD. On the far side, check the incoming warning sound and colour before the gate opens, the vortex particles, and the shutdown warning before it closes after 30 seconds (config `gateOpenSeconds`).
2. Open the DHD screen. Check the **Close** button closes the gate and the **Recent** buttons redial the last addresses.
3. Sneak + right-click a DHD with an empty hand. Check the open gate closes.
4. Run `/chevron gate owner`, `/chevron gate lockdown on`, `/chevron gate allow <name>` and `/chevron gate info`. As a second player, check you cannot dial or walk through a locked gate, and cannot break blocks within 8 blocks of it. Check the owner, allowed players, team mates and operators can.
5. Place a **Dialing Computer** next to a gate and feed it FE. Right-click to dial, then apply redstone. Check it dials the stored address for 500 FE and closes the gate when power drops. Check the no-FE message.

### 3. Gate worlds, terrain and exploration
1. Dial each of the nine worlds. Check the terrain is no longer flat: hills, water and trees appear where expected, and each gate and DHD sit on a flattened platform on the ground.
2. Check each landmark near the gate: Abydos ruin, Chulak hall, Dakara temple, Cimmeria hall, Langara ruin, Lantea Atlantis tower, Othala hall, Celestis hall, Destiny corridor. Check each has a loot chest, and that a second dial or revisit does not rebuild the structure.
3. Open chests until you find an Address Note. Right-click the note to read the seven symbols. Dial that address and check it reaches an unknown destination (hash-mapped to a gate world).
4. Try a data pack file at `data/<namespace>/chevron/gate_address/<name>.json` with `{"dimension":"chevron:abydos","symbols":[1,2,3,4,5,6,7],"name":"Test"}`. Check the address dials.

### 4. Field manual and advancements
1. Right-click the **Field Manual**. Check all 8 pages fit, the arrow keys and **Prev/Next/Done** buttons work, and the page sound plays.
2. Open the advancements screen and check the new path: Field Guide, Refined Naquadah, Hands-Free Dialling, Power Grid, Iris, Shield Up, Atlantis, Armour Piercing, Gunsmith, Demolitions.

### 5. Survival progression
1. Mine naquadah and naquadria ore, smelt ingots, and craft **Refined Naquadah** (naquadah ingot + naquadria ingot + crystal).
2. Check that the Stargate, DHD, ZPM, Reactor Core and all ship cores now need Refined Naquadah. Check the early recipes still work.

### 6. Weapons, ammo and gear
1. P90/MP5: check the third-person forward hold on the arm holding the gun, and the first-person lowered, tilted angle. Then check normal magazines and **AP magazines** (extra damage), **Gun Scope** (tighter spread) and **Gun Suppressor** (quieter, no muzzle flame). Attach scope/suppressor by holding the attachment in one hand, the gun in the other, sneaking and right-clicking. Check tooltips show ammo type and attachments.
2. Throw a **Grenade**. Check it bounces, explodes after two seconds, hurts mobs and not the thrower.
3. Fire the **Staff Weapon**. Check a fast plasma bolt travels, hits and sets the target on fire.
4. Hit a mob with the **Zat** three times. Check stun, then heavy slow, then disintegration.
5. Use the **Healing Device** near a poisoned or withered target. Check poison and wither are removed.
6. Wear all four SGC armour pieces and take a hit. Check you take 20% less damage.

### 7. Mobs
1. Chulak, Dakara, Lantea: at night check Jaffa/First Prime/System Lord fire small fireballs from range and nearby Jaffa join the attack.
2. Let a Wraith or Wraith Queen hit you. Check it heals and gives Hunger/Weakness. Drop a Wraith Queen below half health: check the rage message, Strength/Speed and two Wraith spawn.
3. Celestis: check the Ori Prior fires bolts and applies Glowing/Weakness.
4. Kill a Replicator near a group. Check it sometimes splits into 1-2 more (up to 8 nearby).
5. Hit an Asgard. Check it gives Slowness/Blindness and beams away up to 5 blocks.

### 8. Ships and gates
1. Build a ship. Check hull health in chat on boarding/repair. Crash into the ground at speed and check hull loss and smoke.
2. Right-click the ship with a **Ship Hull** block. Check 25 hull is restored.
3. Check larger ships (Al'kesh, Ha'tak, Hive, Daedalus) carry 2-4 players. Check engine sound and particles while flying. Try `/chevron ship recall` and `/chevron ship repair`.
4. Fly through a gate, including through a locked gate as a non-allowed player (must be blocked).

### 9. Power and automation
1. Run the reactor to 75% heat and above. Check output drops to half, check overheat shutdown at 100%, and that it will not restart until heat falls to 50% or lower.
2. Fuel the generator with Refined Naquadah and Naquadria. Check fuel values in the status message.
3. Place two **Power Relays** within 16 blocks. Sneak + right-click empty hand to link them. Check FE balances between them, and that a relay pushes FE to an adjacent machine. Check relay + ZPM right-click charging.
4. Connect an FE cable from another mod to the **ZPM** via the FE item capability. Check it fills the ZPM.
5. Place an **Iris Control** next to a gate and give it redstone. Check redstone closes the iris and loss of signal opens it (1,000 FE when an FE source is adjacent).

### 10. JEI, Jade, EMI (optional)
1. JEI: open info pages for the new machines, items and mechanics.
2. Jade or WTHIT: look at generator, reactor, relay, dialing computer and ships. Check FE/hull lines.
3. EMI: check Chevron info pages appear when JEI is not installed.

### 11. Admin commands
1. `/chevron rig`, `/chevron fe <amount>`, `/chevron zpm`, `/chevron rig_model`, `/chevron ship recall`, `/chevron ship repair`, `/chevron gate ...` all work.

## Known not tested
- No game client has been started for any version from v0.1.0 to v0.17.1.
- Key presses, screens, manual pages, config screen, JEI/Jade/EMI plugins, sounds and particles, terrain in play, mob AI, ship flight, and new commands are compiled and loaded on a headless server only.
- Held-gun arm pose (third-person forward hold on the gun arm, first-person lowered angle) was compiled only and not viewed in a game client.
