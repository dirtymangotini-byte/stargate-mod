# Chevron test guide

This guide lists every test step for Chevron v0.27.0. The automatic client suite runs the real game client under Xvfb with software OpenGL and covers 362 checks across old and new features (see below). The full **manual client checklist has not been run by a person yet**. Run it on a PC with a display and report what breaks.

## One client test only (permanent rule)

The single client test suite for Chevron is `tools/run_client_test.sh` + `src/main/java/com/chevron/mod/client/ClientSelfTest.java` + `tools/build_gallery.py` in this repository. **This is the only client test for the mod.** Do not create a second client test harness. Add every new feature and bug check to this one suite, then rebuild the gallery in `docs/gallery.html`. The headless server self-test (`tools/run_fe_selftest.sh`) stays separate for the FE server checks.

## What the build machine checks

| Check | Command | Result for v0.26.0 |
| --- | --- | --- |
| Build and jar | `./gradlew build` | Pass. `build/libs/chevron-0.26.0.jar` |
| Registry and resource audit | `python3 tools/audit_registry.py` | Pass. 78 blocks, 174 items, 18 entities, 155 recipe results, 705 JSON files |
| Headless self-test | `bash tools/run_fe_selftest.sh` | Pass. 133 of 133 checks (108 old + 16 new for v0.26.0) |
| Cross-mod FE test | `bash tools/run_crossmod_fe_test.sh` | Pass. 31 of 31 checks with Powah 6.2.10: generator to Powah cell and Powah cell to generator |
| Server smoke | `./gradlew runServer` | Reaches `Done` with no errors |
| Headless client suite (Xvfb, software OpenGL) | `bash tools/run_client_test.sh` | **362 checks: 362 PASS, 0 FAIL**. 117 screenshots in `docs/screenshots/client/`, gallery in `docs/gallery.html`. No audio (OpenAL failed). |

The 30 base self-test checks are listed first; 17 v0.20.0 checks follow in `v20_*` (network model, 7/8/9 rules, preferred gate, feedback codes, one-way travel, chunk load, iris feedback, DHD inventory, crystals, Portable Dialer, commands, gamerule, data pack schema, tags, per-gate settings, generated worlds, config switches, gate scan). 17 v0.21.0 checks follow in `v21_*` (generated gate sites, cartouche forms, notebook, chalk and hammer, loot tablets, locator eye/compass/map, gate-keeper trades, gate families, gate frame multiblock, variants and glow, Orlin gate, naquadah/trinium decor, Egyptian decor, gate camouflage, tools, armour bonus, medical kit). 14 v0.22.0 checks follow in `v22_*` (liquid naquadah fluid, Liquidizer, Crystallizer and crystal geode, alloy chain uses, Arc Furnace, iris tiers, energy config defaults, cost scaling, origin/destination/both payment, gate closes on no power, ZPM Hub, ZPM-only route, ZPM loot and spent ZPM, power audit). 15 v0.23.0 checks follow in `v23_*` (iris emitters and tiers, iris heat burn-out, iris openness and redstone, GDO and transceiver replies, gate shield and bypass, server options return and preserve inventory, City Shield Core owner/guest/keep-loaded, Interface gate link and FE, seven signal modes, computer bridge methods/events/rate limits, ComputerCraft absent, OpenComputers absent, Ad Astra absent, FTB Quests absent, new lang and recipes). 13 v0.24.0 checks follow in `v24_*` (ship through gate with rider, boat through gate by bounding box, Puddle Jumper DHD range, ship cloak ZPM drain and no-power off, cabin no-air safety, ring styles/assets, link limit and access list, Ancient to Goa'uld ring transport, glyph mode and Ring Remote address, dimensional module cross-dimension travel, supergate multiblock, 9-chevron ZPM dial, and supergate ship pass with slow close). 11 v0.25.0 checks follow in `v25_*` (world profiles and sky/fog, landmark structures, Ignis/Tempest gates and structures, Tempest lightning hazard, Ignis treasure hostility and raid, passive feedable wildlife, arena boss phases and adds, Pyramid Warden landmark boss, gate-keeper and traveler NPCs and trades, galaxy record tracking and raids, galaxy record book). 6 v0.27.0 checks follow in `v27_*` (turret registered and FE buffer; turret fires and cooldown; turret needs power; turret pulls FE from neighbour; Lantean decor registry; v27 recipes and lang). 16 v0.26.0 checks follow in `v26_*` (gene trait roll, scanner and respawn; gene therapy 2:00 and wear-off; outpost control chair own power and gene lock; dormant ship wake and gene lock; gene sites in the Address Book; address hunt fragments and combine; fragment loot sources; expedition site; three waves and rest point; cache hazard and escape; seeded dungeon run determinism; dungeon-run block; addon registry; addon events; addon galaxy record line; no-addon baseline). The 30 base checks are:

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
26. `malp_remote_links_scans_and_moves` - remote link finds the MALP; forward sets a target and stop clears it.
27. `gate_ripple_and_comparator_signal` - ripple ticks down and saves; comparator values 0/3/5/6/10/15 match gate states.
28. `gate_access_actions_and_log_save` - lock, allow and remove change use rights; log lines save.
29. `ship_shield_absorbs_regenerates_and_saves` - shield absorbs damage before hull, recharges after the delay, and saves with the hostile flag.
30. `ore_tool_tier_tags` - naquadah needs stone, trinium needs iron, naquadria needs diamond; ores are pickaxe-mineable.

With Powah 6.2.10, cloth-config 15.0.166 and GuideME 21.1.22 in `run/mods`, check 31 is `cross_mod_fe_transfer`. It tests both directions: a fuelled Chevron generator pushed 200 FE into a Powah energy cell in 5 ticks, and FE moved back from the Powah cell into a Chevron generator (40 FE). The downloaded jars are removed after the run; Chevron does not bundle Powah.

## Client checklist (PC with a display)

Use Minecraft Java Edition 1.21.1, NeoForge 21.1.269 and Java 21.

### 1. Install and start
1. Put `chevron-0.19.0.jar` in the `mods` folder.
2. Start the game. Open **Mods** and check for **Chevron 0.19.0**.
3. Open **Options > Mods > Chevron > Config** and check the new config screen shows the FE, gate, ship and relay values.
4. Open the **Chevron** creative tab. Check the new items: Refined Naquadah, Field Manual, Address Note, AP magazines, Gun Scope, Gun Suppressor, Grenade, Dialing Computer, Power Relay.

### 2. Living Stargate and access control
1. Build two gates in two worlds (or a gate and a DHD in each). Dial from one DHD. On the far side, check the incoming warning sound and colour before the gate opens, the vortex particles, and the shutdown warning before it closes after 30 seconds (config `gateOpenSeconds`).
2. Open the DHD screen. Check the **Close** button closes the gate and the **Recent** buttons redial the last addresses.
3. Sneak + right-click a DHD with an empty hand. Check the open gate closes.
4. Run `/chevron gate owner`, `/chevron gate lockdown on`, `/chevron gate allow <name>` and `/chevron gate info`. As a second player, check you cannot dial or walk through a locked gate, and cannot break blocks within 8 blocks of it. Check the owner, allowed players, team mates and operators can.
5. Place a **Dialing Computer** next to a gate and feed it FE. Right-click to dial, then apply redstone. Check it dials the stored address for 500 FE and closes the gate when power drops. Check the no-FE message.

### 3. Gate worlds, terrain and exploration
1. Dial each of the nine existing worlds plus Ignis and Tempest. Check the own terrain profile, sky and fog, the large landmark structure and chest per world, the rule-world addresses, and the gate and DHD on a flattened platform on the ground. Check that taking the Ignis forge treasure turns the world hostile, that Tempest lightning strikes players under open sky, and that the Pyramid Warden, Arena Champion, gate-keeper, traveler, pack beast and sand lizard appear as expected.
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

### 11. v0.19.0 checks
1. **Planet discovery:** start a new world. Open a DHD or Address Book and check that no show world is listed at first. Type the Abydos glyphs by hand and press Dial; check travel to Abydos and that Abydos now appears in the Address Book and DHD. Type another valid address by hand: check it dials and travels to a generated world with a village at the far gate.
2. **Cartouche and MALP:** in a generated village, find the Cartouche stone. Right-click it and check the chat list of show addresses and that the show worlds appear in the Address Book. Place a MALP near a Cartouche, link a MALP Remote to it, sneak + use the remote and check the Cartouche is read from a distance. Check the DHD dial history shows recent dials.
3. **World naming:** on the DHD, select a discovered world, type a name in the name box and press **Name world**. Check the name shows on the DHD button and in the Address Book, and stays after reopening.
4. **Mobs:** spawn each mob and check the new models: Jaffa gold tattoo, armour and staff; First Prime gold armour; robed crowned System Lord; plain Tok'ra; Asgard short with pale head, big eyes and thin neck; Wraith pale face and feeding hand; Queen crown; Ori Prior robe and staff.
5. **Ships:** view each ship in flight and check the whole ship fills the shot. Hit a ship and check the shield bubble flashes around the ship. Spawn a hostile ship and check combat.
6. **Weapons:** hold and fire the Staff Weapon, Zat'nik'tel, P90 and MP5 and check the held item and muzzle effect.
7. **TaCZ:** start the game without TaCZ and check the P90/MP5 still fire and nothing crashes. If TaCZ is installed, check the P90 and MP5 use the TaCZ gun fire behaviour while keeping Chevron models and textures.

### 11b. v0.20.0 checks
1. **Network and rules:** open a DHD; check Abydos (7 symbols, same galaxy) dials. Check a 7-symbol dial to Lantea from the Overworld works and a 7-symbol dial to Lantea from Abydos is rejected with a feedback code. Check Othala (8 symbols) dials from the Overworld and an 8-symbol address to Abydos is rejected as eight_same_galaxy. Check Destiny (9 symbols) needs a ZPM unless an Extended Address crystal is in the linked DHD. Change each rule switch in `chevron-common.toml` and check the rule follows it.
2. **Preferred gate and one-way:** register two gates in one dimension and use one twice, then dial its address; check the more used gate with a DHD nearby is picked. Toggle **One-way: ON** on the gate screen and dial; check travel back from the far gate is blocked. Check the destination chunk loads and stays forced while open.
3. **Feedback codes:** dial a busy gate, the same world, a gate with closed iris, and an unknown symbol; check chat and the DHD status line show the code and readable message.
4. **DHD depth:** sneak + right-click a DHD with an empty hand and check the crystal and fuel screen opens. Put a fuel item in the fuel slot and check the DHD makes FE and feeds the gate. Add a Range Crystal (link range 16), Efficiency Crystal (doubled transfer, half dial FE), Extended Address Crystal (9 symbols without ZPM) and Auto-Close Crystal (wormhole closes after 10 seconds).
5. **Helper, Abort and settings:** on the DHD load an address, press Clear, turn **Helper: ON** and check the next required glyph is highlighted. Press Dial and then **Abort** during dialling; check the gate returns to idle at once. Toggle **One-way** and **Filter** and check they stay after reopening the screen and reloading the world.
6. **Portable Dialer:** craft the Portable Dialer, use it near a gate, select an address and press **Save address**; check the saved button appears and stays after closing and reopening. Check the list caps at 5.
7. **Commands and gamerule:** run `/chevron network query`, `/chevron network list`, `/chevron network rebuild`, `/chevron power audit`, `/chevron gate scan`, `/chevron gate nearest`, `/chevron gate teleport [world]` and `/chevron debug givebook` as an operator; check the chat output and the given book, dialer, manual and nine notes. Run `/gamerule chevronRandomDialing true` and check `/chevron dial random` picks a generated world.
8. **Data packs and tags:** check the example files under `chevron/galaxy`, `chevron/address_region`, `chevron/symbols`, `chevron/point_of_origin`, `chevron/address_table`, `chevron/variant` and `chevron/gate_generation` load. Check the block tags `chevron:stargates` and `chevron:dhd_link` and the biome tag `chevron:gate_worlds`.

### 12. Admin commands
1. `/chevron rig`, `/chevron fe <amount>`, `/chevron zpm`, `/chevron rig_model`, `/chevron ship recall`, `/chevron ship repair`, `/chevron gate ...` all work.

### 12. v0.18.0 checks
1. Craft a **MALP Remote** (iron, gold, control crystal, redstone). Spawn a MALP, right-click it with the remote and check the link message. Use the remote, try Forward, Back, Turn left, Turn right, Stop and Scan. Check the scan message in chat. Sneak + use the remote to scan without opening the screen.
2. Open a DHD screen. Check the access row fits under the address buttons. Type a player name and press Allow, then Remove. Press Lock and Unlock. Check the owner/locked/allowed summary updates. As a second player, check you cannot change access. Run `/chevron gate list` and `/chevron gate log`.
3. Put a redstone comparator next to a DHD, Dialing Computer and Stargate. Check the output changes: 0 idle, 3 dialling, 5 incoming, 6 opening, 10 open, 15 open with iris closed.
4. Watch a gate during travel (player, ship and `/chevron tp`). Check the short ripple on the event horizon and the ambient particles on an open gate.
5. Hit a ship and check the shield message and shield particles; check the hull stays the same until the shield is empty. Wait without hits and check the shield recharges. Save and reload and check the shield value stays. Run `/chevron ship enemy wraith_dart` as an operator, pilot another ship nearby and check the hostile ship chases and fires.
6. Hover a naquadah, trinium and naquadria ore or block and check the pickaxe tier line. Try to mine naquadria with an iron pickaxe and check that it drops nothing.
7. Run `/chevron selftest` and check the five PASS lines and the summary. Check the temporary pad high in the sky is cleared.

## Live command check
`/chevron selftest` ran on a live headless server through RCON and passed 5 of 5 checks: `live_gate_access_and_log`, `live_gate_signal`, `live_ship_shield_and_hostile`, `live_ore_tool_tags` and `live_malp_remote`. The temporary pad at build height was cleared after the run.

## ComputerCraft Lua example

The Gate Interface is a ComputerCraft peripheral with type `chevron_gate`. It exposes `address()`, `status()`, `energy()`, `iris(action)` (`open`, `close`, `state`), `dial(id)` and `disconnect()`. Actions have cooldowns; a call during a cooldown returns `rate_limited`. Poll `os.pullEvent("peripheral")` or `gate.pollEvent()` for queued events.

```lua
local gate = peripheral.find("chevron_gate")
if gate then
  print("Address: " .. gate.address())
  print("Status: " .. gate.status())
  print("Energy: " .. tostring(gate.energy()))
  print("Iris open: " .. gate.iris("open"))
  local ok, why = gate.dial("abydos")
  print("Dial: " .. tostring(ok) .. " " .. tostring(why))
  os.sleep(2)
  print("Disconnect: " .. gate.disconnect())
end
```

The OpenComputers module is optional and loads only when OpenComputers is present. With either computer mod absent the game still loads and runs; those calls are no-ops or return `null`.

## Headless client suite (tools/run_client_test.sh)
`bash tools/run_client_test.sh` prepares a clean world with the server, copies it to `run/saves/chevron-clienttest`, starts the real game client under Xvfb with Mesa software OpenGL and runs `ClientSelfTest.java`. It writes `build/chevron-clienttest.txt`, `build/chevron-clienttest-client.log` and 1280x720 screenshots into `build/chevron-client-shots/screenshots/`. Run `python3 tools/build_gallery.py` to copy the screenshots to `docs/screenshots/client/` and rebuild `docs/gallery.html`.

**Latest v0.27.0 result:** `SUMMARY PASS checks=362` - **362 PASS, 0 FAIL**, **117 PNG screenshots**. Full log: `docs/screenshots/client/result.txt`. One-link gallery: <https://dirtymangotini-byte.github.io/stargate-mod/gallery.html> (local `docs/gallery.html`).

Coverage in the single suite:
- **v0.27.0 follow-up leftovers:** the FE Defence Turret registers, holds FE, fires at a zombie at 3 blocks for 200 FE and 6 damage, holds its 20-tick cooldown, refuses to fire with 0 FE, and pulls FE from an adjacent source at the source transfer rate; the Lantean pillar, glass and tile blocks and items register, place, and have recipes and language keys; the client sees the turret firing at a zombie beside the Lantean decor blocks. Screenshot: `v27_turret_decor.png`.
- **v0.26.0 endgame and API:** the Field Manual shows the gene line with temporary therapy and the hunt line with 3 of 3 fragments and the hidden address learned; client has the gene scanner and gene therapy and sees the therapy state; client has all three fragments and the hidden slate and the Address Book expedition entry; client sees the Ancient outpost control chair and the dormant ship; client sees the expedition wave beacons, rest point and wave enemies; the dungeon-run block opens the result screen with title, seed and result; the galaxy record screen shows an addon record line and the API lists its world, gate and trade. Screenshots: Field Manual endgame lines, gene-locked sites, expedition site, dungeon run screen and galaxy record with addon line.
- **v0.25.0 worlds and life:** client sees the landmark block row (Abydos sandstone and gold, Chulak deepslate, Atlantis floor/wall/light, Destiny hull, Celestis quartz, purpur and end rods) and the own sky/fog pair of all 11 worlds; close-up screenshots of the Desert Pack Beast, Sand Lizard, Pyramid Warden, Arena Champion, gate-keeper and traveler; sees the arena boss with phase adds; takes Ignis forge treasure, gets a Star Shard, sees the hostile state and Jaffa raid plus a Tempest lightning strike; uses the Galaxy Record book and reads the screen with gates used, treasures taken, System Lords angered and raids. Screenshots: world landmark blocks, six new mob close-ups, rule worlds and galaxy record screen.
- **v0.24.0 transit:** client sees the open Supergate core with 40 frame blocks; clicks a Puddle Jumper DHD placed 10 blocks from a gate and gets its own DHD screen title; sees a normal ship and a cloaked ship side by side with a faint blue shimmer; sees Ancient and Goa'uld rings, the Ring Panel, a Ring Remote with stored address and a Ring Dimensional Module; clicks the Ring Panel to open the pairing screen, clicks Add guest and the link button and the server records GuestTwo and the unlinked pair; glyph mode blocks plain start and accepts the stored address while dimensional modules install; the client player rides a boat through the open gate horizon and arrives in Abydos. Screenshots: supergate, Puddle Jumper DHD screen, cloak pair, ring scene and pairing screen.
- **v0.23.0 defence, interfaces, computers and integrations:** client sees the Stargate with tier 2 iris, Gate Interface, City Shield Core and the new items; right-click cycles Gate Interface mode and the action bar shows mode, signal and gate position (all seven modes and comparator output checked in the headless test); redstone block sets iris openness 15 and removing it sets 0; GDO client click accepts with code `SGC-1`, a wrong code is denied, transceiver click opens, and close replies; Gate Shield Emitter client click raises the shield, dial without bypass is blocked and dial with Shield Bypass succeeds; `/chevron shield guest add`, `/chevron shield keep on`, `/chevron shield guest list`, guest saved, keep-loaded forces the chunk while raised and releases when lowered; `/chevron gate return` returns to the marked position and preserve inventory stores and restores drops; computer bridge `iris`, `dial`, `disconnect` return `ok` then `rate_limited` and an event is queued; game runs with ComputerCraft, OpenComputers, Ad Astra and FTB Quests all absent and every integration off; new items and block names and recipes present. Screenshots: defence scene, interface mode, GDO reply, gate shield, City Shield Core and new items inventory. Optional-mod absence was also checked in the headless self-test for each of the four mods separately.
- **v0.22.0 industry and power:** Liquidizer takes raw naquadah by client click and a bucket fills or drains the tank; Crystallizer grows crystals and the client collects them; Arc Furnace collect gives naquadah plates; crystal geode block and 2-3 crystal loot; alloy, plate, rod, crystal, ZPM and spent ZPM items in the inventory, with alloy recipe uses; ZPM Hub accepts a third ZPM by client click and shares charge; DHD gate screen shows the live audit line and ZPM-only setting; gate energy config defaults, cost scaling and origin/destination/both payment; model on makes a gate close when sustain power runs out; ZPM-only route refuses without a ZPM and dials with one, draining 100 units; low-charge and spent ZPM loot, and spent ZPM never refills; `/chevron power audit` result and gate audit text. Screenshots: industry row, alloys and items, ZPM Hub, and gate power audit screen.
- **v0.21.0 survival start and gate building:** rare buried and pedestal gate sites in the Overworld, Abydos, Chulak and Lantea with gate, DHD, cartouche, chest and some gate-keepers; cartouche blockstates for 6, 7 and 8 symbols with origin and missing symbol options; notebook recording; chalk gate mark; hammer chipping a cartouche page; address tablets and books in gate and temple loot; locator eye, gate compass and gate map; gate-keeper villager and five trades; five gate families with limits and flags; six-way gate frame multiblock merged by screwdriver; upgrade crystal and variant cycling; destination-colour glow and particles; one-use Orlin gate; naquadah, trinium and Egyptian decor; Configurator cache and camouflage; tool items; naquadah-trinium armour set bonus; medical kit.
- **v0.20.0 foundation:** network model with galaxies and regions; 7/8/9 rules by gate type pair and dimension with config switches; preferred gate by usage and DHD; one-way travel; dial feedback codes in chat and on the DHD screen; destination chunk load check; DHD crystal and fuel inventory screen; range/efficiency/extended/auto-close crystals; dialing helper highlight screenshot; quick Abort screenshot; Portable Dialer screen with saved address; per-gate One-way and Filter toggles; `/chevron network query/list/rebuild`, power audit, gate scan/nearest/teleport, debug givebook; `chevronRandomDialing` gamerule; data pack schema and block/biome tags.
- **v0.19.0 planet discovery:** show worlds start unknown and the Address Book lists only discovered worlds; manual Abydos glyph entry dials and discovers it; Cartouche block reveals show addresses; MALP Remote reads a Cartouche within 64 blocks; generated worlds get a village, Cartouche, era blocks, chest and civilization mobs; world naming on the DHD reaches the server and shows in the DHD and Address Book; address book lists discovered worlds only.
- **v0.19.0 visuals and compatibility:** close-up screenshots per mob; close-up screenshots per ship kind in flight; shield-hit screenshot with ship and bubble; ship combat screenshot; held and firing screenshots for Staff Weapon, Zat'nik'tel, P90 and MP5; TaCZ optional dependency declaration; P90/MP5 fire without TaCZ and do not crash.
- **Client and screens:** title screen, keybinds, DHD screen with 56 widgets, address clicks, manual 7-symbol glyph entry with Back/Clear, 8-symbol Othala, 9-symbol Destiny with ZPM drain, recent history, DHD Close, physical mouse click at default GUI scale 3 with no clipped widgets, Dialing Computer, Address Book, Field Manual page 1/2/last and buttons, config screen, P90 first-person and third-person poses.
- **DHD v0.18 flow:** name box entry, Allow, Remove without retyping, Lock/Unlock, name box kept after every access change, server allow list and lock state.
- **Gate, iris and travel:** Abydos dial and open, kawoosh and active screenshots, destination gate opens with its chunk unloaded, travel through the gate to Abydos and arrival screenshot, iris control block, iris close/open and travel block, travel attempt, comparator outputs 0/3/5/6/10/15 on Stargate, DHD and Dialing Computer, target chunk load after `/chevron tp`, ripple ticks on arrival and decay.
- **MALP remote:** right-click link, item sync, screen with all 7 buttons inside, Turn left/right (-30/+30 degrees), Forward, Stop, Back, Scan and chat message, Done.
- **Ships:** all 7 kinds, cargo screen, ship bullet, shield absorbs damage before hull, shield break and hull damage, pilot shield actionbar message, `/chevron ship enemy death_glider` hostile spawn and attack on a piloted ship.
- **Power, mobs and data:** Naquadah Generator FE, online 3x3 Reactor FE, 10 mobs including Jaffa/First Prime/System Lord/Tok'ra/Replicator/Wraith/Wraith Queen/Asgard/Ori Prior/MALP, 77 Chevron recipes, machine/MALP/ore tooltips, ore tool tiers (wood/stone/iron/diamond), `/chevron rig`, `/chevron fe`, `/chevron gate info/allow/remove/lockdown`, `/chevron iris`, `/chevron dial`, `/chevron close`, `/chevron tp`, `/chevron gate list`, `/chevron gate log`, `/chevron selftest` (five live checks), and server self-test compatibility.

**Fixed in v0.18.1:** the source gate now forces the destination gate's chunk to load while the wormhole is open, and releases it when the gate closes or is broken. `target_abydos_gate_active` and `gate_travel_to_abydos` now pass without `/chevron tp`.

Earlier v0.18.0 client smoke issues fixed by the other chat: DHD scale-to-fit and mouse mapping, DHD name box persistence, DHD 7/8-symbol dial prefix, clipped address button label, ship shield-zero rounding, shield-down message order, shield recharge delay reset on hull hits, and hostile ship close-range bullet spawn.

## Known not tested
- No person has played the game manually through the full client checklist for any version from v0.1.0 to v0.27.0.
- The optional mods ComputerCraft, OpenComputers, Ad Astra and FTB Quests were not installed for any test. The tests prove the game loads and runs with each one absent and every integration off. The live behaviour with each mod present (peripheral calls from Lua, OpenComputers module loading, Ad Astra cabin air and world mapping, FTB Quests entry points and hooks) has not been exercised with the mod installed.
- The computer bridge is exercised through `GateComputerBridge` in the self-tests; the ComputerCraft peripheral registration and the OpenComputers reflection loader were not called from a real computer block in game.
- TaCZ was not installed in the test environment, so the real TaCZ gun path was not run. Only the optional declaration, safe absence, and plain P90/MP5 firing were tested.
- The automatic suite does not test audio (OpenAL failed in the VM), key bindings in play, JEI/Jade/EMI plugins, particles in play, terrain exploration, ship flight controls, or mob AI beyond the hostile ship stand-off.
- The config screen screenshot shows truncated config key labels from the NeoForge config UI; the values and buttons are visible, but the labels need a PC pass.
