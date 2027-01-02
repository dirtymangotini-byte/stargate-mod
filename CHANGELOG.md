# Changelog

All notable changes to Chevron are listed here. Releases use tags `v0.x.0`.

## [v0.27.0] - 2027-01-02

### Added
- **Follow-up bundle leftovers**: the six follow-up bundles (first gate and discovery, gate building and looks, gate control and security, power and crystal industry, computer control and modpack links, gear and decor extras) were already shipped in v0.21.0 to v0.23.0. v0.27.0 adds the two optional pieces that were still missing.
- **FE Defence Turret**: a new `defence_turret` block with a 32,000 FE buffer. It pulls FE from adjacent blocks (up to the source transfer rate), fires every 20 ticks at the nearest hostile mob within 12 blocks for 6 damage and 200 FE per shot, shows a lit state and particles, and reports its FE on right-click. Recipe: refined naquadah, trinium alloy, redstone block and control crystal.
- **Lantean decor**: three new building blocks with original textures: `lantean_pillar` (rotatable pillar), `lantean_glass` (lit translucent panel) and `lantean_tile` (floor tile). Each has a recipe, loot table, language key, block tags and a place in the Chevron creative tab.
- **Checks and docs (v0.27.0)**: 6 new headless `v27_*` checks (total 138) cover turret registration and FE buffer, firing and cooldown, no-power refusal, pulling FE from a neighbour, Lantean decor registry and recipes/language keys. 2 new client records (total 362, with 117 screenshots) add the turret firing at a zombie beside the Lantean decor blocks. Registry audit: 82 blocks, 178 items, 18 entities, 159 recipe results, 725 JSON files. CHANGELOG, README, TESTING, CREDITS, the site and the gallery are updated.

### Tested
- `./gradlew build` passes and makes `chevron-0.27.0.jar`.
- `python3 tools/audit_registry.py` passes: 82 blocks, 178 items, 18 entities, 159 recipe results, 725 JSON files.
- `tools/run_fe_selftest.sh` passes 138 of 138 checks (133 old + 6 new for v0.27.0: turret registration, firing and cooldown, no power, FE pull, Lantean decor registry, recipes and language keys).
- `tools/run_client_test.sh` passes all 362 checks with 117 screenshots.

## [v0.26.0] - 2027-01-02

### Added
- **Gene trait (Gap 12)**: rare Ancient gene trait rolled once per player on first join or first gate use, stored on the player and copied on respawn. The Field Manual shows the plain gene line on every page. Craftable gene scanner reads a player in chat. Craftable gene therapy lets a non-carrier pass gene locks for 2:00 (2400 ticks), shows the remaining time and wears off; the tooltip states the 2:00 time.
- **Gene-locked places**: Ancient outpost with a control chair in Abydos. The chair has its own 4000 FE power supply (recharges 10 FE/tick), refuses non-carriers, spends 500 FE of its own buffer and dials the hidden expedition address. Dormant Ancient ship above a dock in Lantea: only a gene carrier can wake it; once awake it uses the normal ship flight and gate travel. Both sites are found in the world and both appear in the Address Book once discovered.
- **Address hunt**: three fragments in three worlds. Abydos landmark chest holds fragment one, Lantea landmark chest holds fragment two, and the Chulak Arena Champion drops fragment three. All three combine (craft the Hidden Address Slate or use it) into the hidden expedition address; the Field Manual shows progress.
- **Expedition site**: the new `chevron:expedition` dimension is reached by the hidden address. One site holds three wave beacons (three enemies per wave, next wave locked), a rest point that heals between waves, a reward chest room and a deepest room whose cache loot starts a 160-tick hazard: stay within 14 blocks and take 8 damage, or escape and stay safe.
- **Seeded dungeon runs**: `dungeon_run` block stores an address and seed, generates a repeatable deterministic run with title, rooms and result, and opens the clear `DungeonRunScreen`. Same address and seed give the same run.
- **Addon API (rest of Gap 11)**: public package `com.chevron.mod.api` with `ChevronApi` and `ChevronAddon`. Register worlds, gates, villager trades and galaxy record lines; listen to `GATE_TRAVEL`, `TREASURE_TAKEN`, `RAID_STARTED`, `GENE_ROLLED`, `DUNGEON_RUN_STARTED` and `GALAXY_RECORD_READ`. Doc page `API.md` and `docs/api.html`; working example addon in `examples/example-addon`, built in the release workflow. With nothing registered, addresses, trades, galaxy record text and behaviour are unchanged.
- **Tests and docs (v0.26.0)**: 16 new `v26_*` headless checks (total 133) and 16 new client steps (7 explicit checks, 4 wait checks and 5 screenshots), so the total is 360 with 116 screenshots. Registry audit: 78 blocks, 174 items, 18 entities, 155 recipe results, 705 JSON files. CHANGELOG, README, TESTING, CREDITS, the site and the gallery are updated.

## [v0.25.0] - 2027-01-02

### Added
- **Worlds, terrain profiles and skies (Gap 9)**: every existing world keeps its own biome sky and fog colours and gains its own dimension terrain setting. Abydos has a huge stepped pyramid and four tall spires, Chulak a temple arena, Lantea an ocean city platform built from Atlantis wall, floor and light blocks, Destiny long dark corridors under an End-dimension dark sky, and Celestis an Ori hall with quartz pillars, purpur trim and end rods. Dakara, Cimmeria, Langara, Othala and Celestis are kept and each gains a large original landmark structure with a landmark chest.
- **Rule worlds**: two new dialable worlds with one rule each. **Ignis** is a lava world: taking the forge treasure (`ignis_treasure`) gives a Star Shard, marks Ignis hostile in the galaxy record and starts a Jaffa raid at once; hostile patrols continue while the world stays hostile. **Tempest** is a storm world with one clear hazard: lightning strikes on any player who stands under open sky. Both have own dimension types, biomes, addresses (`GateAddresses.IGNIS`, `GateAddresses.TEMPEST`), gateway structures and landmark buildings.
- **Unique landmark bosses**: the **Pyramid Warden** guards the Abydos pyramid chamber and enrages into a second phase with two Jaffa adds; the **Arena Champion** guards the Chulak arena and has three phases (above 66%, below 66%, below 33% health) with two then three Jaffa adds. Both drop a Star Shard.
- **Life (Gap 10 rest)**: passive feedable **Desert Pack Beast** and **Sand Lizard** wander the desert worlds, spawn in Abydos and can be fed with food or wheat (the lizard also takes spider eyes); they never attack. New **traveler** villager profession with Stargate trades (Ignis and Tempest address tablets, notebooks, Galaxy Record, Star Shard) next to the existing **gate-keeper** profession. Gate-keepers and travelers are placed at world landmark structures.
- **Galaxy record**: new saved data tracks gates used, treasures taken, System Lords angered, raids sent, Ignis hostility and Tempest lightning strikes. It drives occasional Jaffa raids on worlds and gate sites when anger rises. The **Galaxy Record** book item opens a readable screen with the full record; System Lord kills add anger through the living death event.
- **Assets and tests**: new original textures, models, blockstates, recipes, loot table entries and language keys, all generated by `tools/gen_v25_assets.py`. Headless checks cover world profiles, landmark structures, rule worlds, Tempest hazard, Ignis treasure, wildlife feeding, both bosses, NPCs and trades, galaxy record raids and the record item. Client checks add close-up screenshots for every new mob plus landmark blocks, rules, bosses and the galaxy record screen.
- **Scope**: closes Gap 9 (worlds, terrain and large structures) and the rest of Gap 10 (mobs, villagers, wildlife, a boss and a galaxy record) from `docs/stargate-mods-review.md`. All code, art and data are new.

### Tested
- `./gradlew build` passes and makes `chevron-0.25.0.jar`.
- `python3 tools/audit_registry.py` passes: 71 blocks, 161 items, 17 entities, 145 recipe results, 654 JSON files.
- `tools/run_fe_selftest.sh` passes 117 of 117 checks (106 old + 11 new for v0.25.0).
- `tools/run_client_test.sh` passes 344 of 344 checks with 111 screenshots (16 new checks for v0.25.0).
- Gallery rebuilt at `docs/gallery.html`; site rebuilt at `docs/index.html`.

## [v0.24.0] - 2027-01-02

### Added
- **Ships and vehicles through gates (Gap 14)**: any Chevron ship or another mod's vehicle (boats, minecarts, mod vehicles) with a player rider passes an open gate when its bounding box touches the event horizon; the ship and all riders arrive on the far side. Gate travel checks the destination shield and clears a landing area sized for the vehicle. New config: `puddleJumperDhdRange` (default 32), `shipCloakEnabled` (true) and `shipCloakChargePerSecond` (1 ZPM charge unit, 200 FE each).
- **Puddle Jumper DHD**: new `puddle_jumper_dhd` block that reuses the DHD screen with a 32-block dial radius (normal DHD is 6 blocks), so it can dial from inside the ship.
- **Ship cloak**: new `ship_cloak` module item. Use it on a ship to toggle cloak mode. A cloaked ship is hidden to a faint blue shimmer, hostile ship AI ignores it, and the cloak drains ZPM charge every second from the pilot's inventory; it turns off when no charged ZPM remains.
- **Ship cabin safety**: `AdAstraCompat.isNoAirDimension` and `cabinLifeSupport` keep the pilot's air full in the ship cabin on no-air worlds (Ad Astra dimensions, the End and other airless paths). Cabin safety works with Ad Astra absent.
- **Transport rings depth (Gap 16)**: new Ring Panel block and Ring Remote item (sneak-use on a ring stores its glyph address; use opens the nearest ring pairing screen). New Ancient and Goa'uld ring styles (`ancient_rings`, `goauld_rings`) with original textures and separate sounds (`rings_ancient`, `rings_goauld`). Link limit with an access list (owner, guests, operators) and a pairing screen with link/unlink buttons and guest add/remove. Optional glyph-address dialing via `ringsGlyphDialing` (default false) so basic use needs no address. A Ring Dimensional Module (`ring_dimensional_module`) installed on both rings lets a pair link and travel across dimensions. New config: `ringsLinkLimit` (4), `ringsGlyphDialing` (false).
- **Supergates (Gap 13)**: new Supergate core block and frame block form a large square ring multiblock with configurable radius (`supergateRadius`, default 5 -> 40 frame blocks). It uses 9 chevrons only, pays `supergateZpmCost` (100 ZPM charge units) from a held ZPM or nearby ZPM hub, closes slowly over `supergateCloseTicks` (100), and passes ships through its larger event horizon. The gate reuse adds supergate bounds in `GateTravel` (`horizonHalfWidth`, `horizonHeight`, `prepareLanding` radius overload) and starves the frame check from `Supergate.isComplete`.
- **Scope**: closes Gap 14 (ships and vehicles through gates), Gap 16 (transport rings depth) and Gap 13 (supergates) from `docs/stargate-mods-review.md`. All code, textures, models and sounds are new.

### Tested
- `./gradlew build` passes and makes `chevron-0.24.0.jar`.
- `python3 tools/audit_registry.py` passes: 70 blocks, 154 items, 13 entities, 142 recipe results, 635 JSON files.
- `tools/run_fe_selftest.sh` passes 106 of 106 checks (93 old + 13 new for v0.24.0): ship through gate with rider, boat through gate by bounding box, Puddle Jumper DHD range, ship cloak ZPM drain and no-power off, cabin no-air safety, ring styles/assets, link limit and access list, Ancient to Goa'uld transport, glyph mode and Ring Remote address, dimensional module cross-dimension travel, supergate multiblock, 9-chevron ZPM dial, and supergate ship pass with slow close.
- `tools/run_client_test.sh` passes 328 of 328 checks with 102 screenshots (13 new checks including 5 screenshot checks for v0.24.0).
- Gallery rebuilt at `docs/gallery.html`; site rebuilt at `docs/index.html`.

## [v0.23.0] - 2027-01-02

### Added
- **Iris tiers and heat (Gap 6)**: craftable Iris Emitter items in two tiers (`iris_basic`, `iris_advanced`). Use one on a Stargate to install or upgrade its iris. Tier 1 has a heat limit of 16 and burns out after a few moves; tier 2 holds 64. Each iris move adds heat, idle gates cool every second, and a burned-out iris opens fully and removes its tier. Iris openness is now a 0 to 15 value; a redstone signal next to the gate sets openness directly. New config: `irisBasicMaxHeat`, `irisAdvancedMaxHeat`, `irisHeatPerMove`, `irisCoolPerSecond`, `irisOpenThreshold`.
- **GDO and transceiver**: craftable GDO and Field Transceiver items carry a code in item data (default `SGC-1`). Use on a gate to ask for the iris to open; sneak-use to ask for it to close. The gate accepts, denies or closes and sends a reply message to the traveller on each result. Use in air prints the stored code.
- **Gate shield and bypass**: craftable Gate Shield Emitter toggles a shield tier above the iris on a gate. A raised shield blocks dials from that gate and blocks travel through it (players and ships); the craftable Shield Bypass Transponder in the inventory or offhand lets the carrier dial and travel through.
- **Server options**: `returnToPrevious` (default true) remembers the traveller's last position and `/chevron gate return` sends them back. `preserveInventory` (default false) stores inventory on death and restores it on respawn. Both options are in the common config.
- **City Shield Core access and chunk keeping**: the core records its owner when placed. The owner, guests and operators can control it; other players are denied. `/chevron shield guest add|remove|list <name>` manages guests and `/chevron shield keep on|off` (or sneak-use on the core) sets keep-chunk-loaded. When raised with keep-loaded on, the core forces its chunk loaded and releases it when lowered or switched off. Owner, guests and keep-loaded save in NBT.
- **Gate Interface (Gap 5)**: a new block that faces a Stargate, holds FE and exposes seven redstone and comparator modes: `segment`, `chevron`, `wormhole`, `iris`, `rotation`, `incoming` and `power`. Right-click cycles the mode. The output is a redstone signal and a comparator value from 0 to 15. Config: `interfaceCapacity`, `interfaceRange`, `interfaceDialCooldown`, `interfaceIrisCooldown`, `interfaceDisconnectCooldown`.
- **Computer bridge**: `GateComputerBridge` with six stable methods (`address`, `status`, `energy`, `iris`, `dial`, `disconnect`), an event queue for peripheral polling and per-action cooldowns that return `rate_limited`. `ComputerCraftCompat` and `OpenComputersCompat` are soft guards that use runtime mod detection and reflection; the OpenComputers module loads only when OpenComputers is present. A short Lua example is in `README.md` and `TESTING.md`.
- **Optional integrations (Gap 18)**: `AdAstraCompat` keeps ship cabins safe on no-air worlds when Ad Astra is present and maps Chevron worlds to Ad Astra planets on request; `tickShipCabin` and `mapWorld` return 0/null when the mod is absent. `FtbQuestsCompat` exposes seven entry points and records gate, travel, iris and shield hooks only when FTB Quests is loaded (plus a test mode for the self-tests). FE compatibility and the existing generators, machines and ZPMs are unchanged.
- **Commands**: `/chevron gate return`, `/chevron shield guest add|remove|list`, `/chevron shield keep on|off`.
- **Scope**: closes Gap 6 (iris, GDO and shields), Gap 5 (interfaces, redstone and computers) and Gap 18 (integrations) from `docs/stargate-mods-review.md`. All code and art are new.

### Tested
- `./gradlew build` passes and makes `chevron-0.23.0.jar`.
- `python3 tools/audit_registry.py` passes: 64 blocks, 145 items, 13 entities, 133 recipe results, 597 JSON files.
- `tools/run_fe_selftest.sh` passes 93 of 93 checks (78 old + 15 new for v0.23.0): iris emitters and tiers, iris heat burn-out, iris openness and redstone, GDO/transceiver replies, gate shield and bypass, server options, City Shield Core owner/guest/keep-loaded, Interface gate link and FE, seven signal modes, computer bridge methods/events/rate limits, ComputerCraft absent, OpenComputers absent, Ad Astra absent, FTB Quests absent, and new lang/recipes.
- `tools/run_client_test.sh` passes 315 of 315 checks with 97 screenshots (19 new checks including 6 screenshot checks for v0.23.0).
- All four optional mods (ComputerCraft, OpenComputers, Ad Astra, FTB Quests) were absent in both test runs; the game loaded, ran and passed every check with the integrations off.
- Gallery rebuilt at `docs/gallery.html`; site rebuilt at `docs/index.html`.

## [v0.22.0] - 2027-01-02

### Added
- **Liquid naquadah fluid**: a new liquid naquadah fluid source and flowing block, a liquid naquadah bucket item, and a Liquidizer machine that turns raw naquadah into 250 mB liquid every 40 ticks. The Liquidizer tank holds 4000 mB and accepts or fills buckets.
- **Crystallizer and crystal geodes**: the Crystallizer grows one crystal per 250 mB of liquid naquadah every 60 ticks, up to 8 crystals. Crystal geodes now generate at gate sites as a world source of crystals and drop 2 to 3 crystals.
- **Alloy chain**: naquadah alloy (iron and naquadah ingot), trinium alloy (iron and trinium ingot) and naquadria alloy (naquadah alloy and naquadria ingot). Range and efficiency crystals require naquadah alloy, the gate upgrade crystal requires trinium alloy, and the new iris plate requires naquadria alloy.
- **Arc Furnace**: one machine makes plates (2 per ingot), rods (2 per plate) and compacting recipes (4 nuggets make 1 ingot). Right-click to load or collect.
- **Iris tiers**: the Iris Control console now has tiers 0 to 3. Each iris plate raises the tier by one and lowers the iris move cost by 250 FE, down to 250 FE at tier 3.
- **Gate energy model**: new `[gateEnergy]` config section with open cost, sustain cost per tick, close and far distance tiers with multipliers, cross-dimension multiplier, 8 and 9 symbol multipliers, payment from origin, destination or both, and hub range. Off by default, with cheap defaults when on (open 50 FE, sustain 1 FE/t, close 256, far 1024, x1/2/4, cross x2, 8 symbols x2, 9 symbols x4). The gate pays the open cost when dialling and closes when sustain power runs out.
- **ZPM Hub**: a block with six ZPM slots. It equalises ZPM charge every 20 ticks, shares charge between ZPMs, converts charge to FE at 200 FE per unit, and lets gates within 8 blocks draw from hub charge. ZPM items stay FE compatible.
- **ZPM-only routes**: sneak plus use with the Gate Configurator on a gate toggles the ZPM-only option for that address. Dialling a ZPM-only gate needs a charged ZPM in the dialler's inventory or a nearby ZPM Hub with charge, and drains 100 charge units.
- **ZPM loot and spent ZPM**: gate cache and landmark chests now include a low-charge ZPM (10% charge) and a spent ZPM item. A spent ZPM has no charge, never refills and cannot be charged by FE.
- **Power audit**: the gate screen shows a live power audit line with model state, pay mode, gate FE, hub FE and open/sustain costs. `/chevron power audit` now reports gates, gate buffer FE, linked DHD, dial cost, DHD capacity, ZPM hubs, hub charge units, ZPM-only gates and the model summary.
- **Scope**: closes Gap 8 and Gap 7 from `docs/stargate-mods-review.md`. All code and art are new.

### Tested
- `./gradlew build` passes and makes `chevron-0.22.0.jar`.
- `python3 tools/audit_registry.py` passes: 63 blocks, 138 items, 13 entities, 126 recipe results, 580 JSON files.
- `tools/run_fe_selftest.sh` passes 78 of 78 checks (64 old + 14 new for v0.22.0).
- `tools/run_client_test.sh` passes 296 of 296 checks with 91 screenshots (19 new checks, including 4 screenshot checks, for v0.22.0).
- Gallery rebuilt at `docs/gallery.html`; site rebuilt at `docs/index.html`.

## [v0.21.0] - 2027-01-02

### Added
- **World gate sites**: buried and pedestal gate sites spawn rarely (about one site in 180 chunks) in the Overworld, Abydos, Chulak and Lantea. Each site has a gate, a DHD, a cartouche and a loot chest. Some sites also have a gate-keeper villager.
- **Cartouche forms**: cartouche blocks now have blockstates for 6, 7 and 8 symbols, with or without a point of origin mark, and with or without a missing last symbol. Missing symbols show as `??` until the player works them out or buys them.
- **Discovery tools**: the Address Notebook records lines read from a cartouche, Black Chalk marks a gate, and the Chipping Hammer breaks a cartouche into a Cartouche Page item.
- **Address tablet and loot**: Address Tablets are loot in generated gate chests and in the existing temple landmarks, together with notebooks, books, chalk and cartouche pages. Using a tablet adds its world to the address book.
- **Locator items**: the Gate Locator Eye points to the nearest gate, the Gate Compass gives a bearing and distance, and the Gate Map gives the gate coordinates. All three are craftable.
- **Gate-keeper villager**: a new `gate_keeper` villager profession with a cartouche point of interest. It trades address tablets, notebooks, cartouche pages, chalk and address books. Gate-keepers stand at some generated sites.
- **Gate families**: Milky Way, Pegasus, Universe, Tollan and Classic gates are now real gate types, each with its own symbol limit and dialing flags. New craftable blocks for Universe, Tollan and Classic gates, and an upgrade crystal that moves a gate to the next family.
- **Gate frame multiblock**: a 5x5 gate frame ring with a core block. A screwdriver merges a complete frame into a gate. Frame blocks face all six directions.
- **Visual variants and glow**: each gate has three look variants, controlled by a screwdriver; variant changes ring and chevron colour and dial sound pitch. The active ring horizon, kawoosh and particles now take the destination galaxy colour (cyan, teal, amber, gold).
- **One-use Orlin gate**: a craftable survival fallback gate that works for one wormhole and removes itself when that wormhole closes.
- **Naquadah and trinium decor**: chiselled block, stairs, slab, pillar and lamp for both naquadah and trinium.
- **Egyptian decor**: original Egyptian statue, brazier and sarcophagus blocks.
- **Gate camouflage**: the Gate Configurator click cycles one-way, address filter and camouflage on a gate, and a Gate Camouflage block covers the bottom row.
- **Tools and gear**: Notebook, Chalk, Hammer, Screwdriver, Gate Configurator, Locator Eye, Gate Compass, Gate Map, Cartouche Page, Address Tablet, Gate Upgrade Crystal and Medical Kit.
- **Armour tier**: naquadah and trinium helmet, chestplate, leggings and boots with a full set bonus (fire resistance).
- **Medical kit**: heals 8 health, clears poison and wither, and has four uses.
- **Scope**: closes the rest of Gap 2, all of Gap 3, Gap 17 and the tool and armour part of Gap 15 from `docs/stargate-mods-review.md`. All code and art are new.

### Tested
- `./gradlew build` passes and makes `chevron-0.21.0.jar`.
- `python3 tools/audit_registry.py` passes: 58 blocks, 121 items, 13 entities, 112 recipe results, 531 JSON files.
- `tools/run_fe_selftest.sh` passes 64 of 64 checks (47 old + 17 new for v0.21.0).
- `tools/run_client_test.sh` passes 277 of 277 checks with 87 screenshots (18 new checks and 7 new screenshots for v0.21.0).
- Gallery rebuilt at `docs/gallery.html`; site rebuilt at `docs/index.html`.

## [v0.20.0] - 2027-01-02

### Added
- **Network model**: galaxies (Milky Way, Pegasus, Ori Galaxy, Universe) and regions, with every world, generated world and gate placed in one. New `GateNetwork` resolves the galaxy and region of any dimension.
- **Address rules**: seven, eight and nine symbol rules now check the gate type pair and both dimensions, not only same-galaxy. Seven symbols stay in one galaxy (Earth can still dial Lantea), eight symbols mean another galaxy, nine symbols reach Universe and need a ZPM. Every rule has a config switch in `chevron-common.toml`.
- **Preferred gate**: when several gates share an address, the gate with a DHD nearby and the most usage wins (`preferredGate`).
- **One-way option**: global `oneWayTravel` config and a per-gate One-way setting. A one-way wormhole only travels from dialler to target.
- **Configurable open time**: `gateOpenSeconds` already sets the open time; an Auto-Close crystal shortens it for that gate.
- **Feedback codes**: 22 `DialFeedback` codes (no gate at address, gate busy, destination busy, not enough power, iris closed, unknown symbol, wrong galaxy, eight same galaxy, nine-chevron only, gate type mismatch, out of range, and more). Each has one message and shows on the DHD screen, the dialing computer and in chat.
- **Destination chunk load**: the destination gate chunk loads before travel starts and stays forced while the link is active (`chunkLoadDestination`).
- **Generated worlds in the network**: v0.19.0 generated worlds resolve to the same dimension, name and galaxy every time; the saved planet record feeds the network model.
- **DHD depth**: sneak + right-click a DHD opens its inventory: four crystal slots (range, efficiency, extended address, auto-close) and one fuel slot (Naquadah Ingot, Refined Naquadah, Naquadria Ingot, Naquadah Block). The DHD makes FE from fuel and feeds it into its linked gate. Link range is 6 blocks, 16 with a Range Crystal. Efficiency doubles transfer and halves the dial FE cost. Extended Address lets the DHD dial nine symbols without a ZPM. Auto-Close keeps the wormhole open 10 seconds. New items and recipes for all four crystals and the Portable Dialer.
- **DHD screen upgrades**: the plain screen stays the easy path and adds a dialing helper button that highlights the next required symbol, a quick Abort button, per-gate One-way and Filter toggle buttons, and a link status line. The Portable Dialer opens the same screen in portable mode with a saved address list (up to 5) and a Save address button.
- **Commands**: `/chevron network query`, `/chevron network list`, `/chevron network rebuild`, `/chevron power audit`, `/chevron gate scan`, `/chevron gate nearest`, `/chevron gate teleport [world]`, `/chevron debug givebook`, and `/chevron dial random` when the rule is on.
- **Game rule**: `chevronRandomDialing` makes a redstone dial with no stored address pick a random unknown seven-symbol address.
- **Data pack schema**: new folders `chevron/galaxy`, `chevron/address_region`, `chevron/symbols`, `chevron/point_of_origin`, `chevron/address_table`, `chevron/variant` and `chevron/gate_generation`, each with an example file in the jar.
- **Tags**: block tags `chevron:stargates` and `chevron:dhd_link`, biome tag `chevron:gate_worlds`.
- **Per-gate settings**: one-way and address filter are saved per gate and can be toggled from the gate screen.
- **Experimental examples**: `docs/stargate-mods-review.md` Gap 1, Gap 4 and the first part of Gap 11 are covered. No code, art, sound, text or data was copied from another Stargate mod.

### Tested
- `./gradlew build` passes and makes `chevron-0.20.0.jar`.
- `python3 tools/audit_registry.py` passes: 39 blocks, 86 items, 13 entities, 77 recipe results, 397 JSON files.
- `tools/run_fe_selftest.sh` passes 47 of 47 checks (30 old + 17 new for v0.20.0).
- `tools/run_client_test.sh` passes 252 of 252 checks with 80 screenshots (29 new checks and 8 new screenshots for v0.20.0).
- Gallery rebuilt at `docs/gallery.html`; site rebuilt at `docs/index.html`.

## [v0.19.0] - 2027-01-01

### Added
- **Planet discovery**: show worlds now start unknown and the Address Book lists a world only after the player finds its address or dials it. Players can type any address by hand on the DHD: a show address travels there at once, and any other valid address dials a generated world. Show addresses are hardcoded from the TV show (`GateAddresses.SHOW_WORLDS`, nine worlds).
- **Finding addresses in the world**: a **Cartouche** block now sits in generated villages. Right-click it to reveal all show addresses and mark them discovered. The DHD keeps a dial history the player can read. The **MALP Remote** (sneak + use) also reads a Cartouche within 64 blocks.
- **Generated worlds**: each generated world gets a civilization (Wraith cull, Jaffa garrison, Goa'uld outpost, free humans, Ori), an era (stone, bronze, iron, gunpowder, industrial, WW2) and a biome, picked by a hash of the address. The era sets the village walls, tools, weapons and gear in the village chest, and the civilization sets the village mobs and Cartouche.
- **World naming**: discovered worlds can be named from the DHD screen. The name shows on the DHD button and in the Address Book, and is saved on the server.
- **TaCZ optional dependency**: `neoforge.mods.toml` now declares TaCZ (`tacz`) as an optional dependency. The P90 and MP5 look up a matching TaCZ gun for fire interval when TaCZ is installed, using reflection only. Without TaCZ the P90 and MP5 still work as plain Chevron items and the game does not crash. No TaCZ code or assets are copied; TaCZ is GPL-3.0 and its assets are CC BY-NC-ND, so it is a dependency only.

### Changed
- **Mob models rebuilt**: Jaffa, First Prime, System Lord, Tok'ra, Wraith, Wraith Queen, Asgard, Ori Prior and Replicator now use custom flat-shaded Java block models with no villager base and no golem shapes. Jaffa have gold forehead tattoos, armour and a staff weapon; the First Prime has gold armour; the System Lord is robed and crowned; the Asgard is short and slight with a pale head, big eyes and a thin neck; the Wraith has a pale face and a feeding hand with a palm slit; the Ori Prior is robed with a staff. One close-up screenshot per mob is now in the gallery.
- **Ship screenshots retaken**: one close-up per ship kind, whole ship in frame, plus a shield-hit shot with the ship and shield bubble visible together and a ship combat shot with two ships. The ship shield bubble now renders only for a short flash after a shield hit, scaled to the ship size. The missing Al'kesh texture name is fixed.
- **Weapon screenshots**: held and firing shots for the Staff Weapon, Zat'nik'tel, P90 and MP5 (first person holding it, then mid-fire with a muzzle effect). The Staff Weapon uses a handheld item model, and the P90/MP5 muzzle particles are larger and closer to the eye.

### Tested
- `./gradlew build` passes and makes `chevron-0.19.0.jar`.
- `python3 tools/audit_registry.py` passes: 39 blocks, 81 items, 13 entities, 72 recipe results, 377 JSON files.
- `tools/run_fe_selftest.sh` passes 30 of 30 checks.
- `tools/run_client_test.sh` passes 215 of 215 checks with 72 screenshots. New checks cover each mob close-up, each ship close-up, the ship shield bubble, combat, four weapons held and firing, planet discovery, manual DHD entry, the Cartouche, MALP Cartouche reading, generated worlds and villages, world naming, the TaCZ optional declaration and P90/MP5 firing without TaCZ. The gallery is rebuilt at `docs/gallery.html`.

### Not tested
- No person played the game manually. Audio was not available (OpenAL failed).
- TaCZ was not installed in the test environment, so the real TaCZ gun path (reflection lookup and TaCZ fire interval) was not run. Only the optional declaration, safe absence, and plain P90/MP5 behaviour were tested.
- The full manual client checklist still needs a PC pass.

## [v0.18.1] - 2027-01-01

### Fixed
- **Destination gate now opens when its chunk is not loaded**: when a wormhole opens, the source gate keeps the destination gate's chunk loaded until the wormhole closes. The destination gate now ticks through incoming, opening and active on its own, so normal gate travel works without `/chevron tp`. The forced-chunk state saves with the gate and is released when the gate closes or is broken.

### Tested
- `./gradlew build` passes and makes `chevron-0.18.1.jar`.
- `python3 tools/audit_registry.py` passes: 38 blocks, 80 items, 13 entities, 71 recipe results, 372 JSON files.
- `tools/run_fe_selftest.sh` passes 30 of 30 checks.
- `tools/run_client_test.sh` passes 162 of 162 checks with 45 screenshots, including `target_abydos_gate_active`, `gate_travel_to_abydos` and the new `gate_arrival_abydos.png` screenshot. The gallery is rebuilt at `docs/gallery.html`.

### Not tested
- No person played the game manually. Audio was not available (OpenAL failed). The full manual client checklist still needs a PC pass.

## [v0.18.0] - 2027-01-01

### Added
- **MALP remote**: new `malp_remote` item. Right-click a MALP to link it. Use to open a control screen (Forward, Back, Turn left, Turn right, Stop, Scan). Sneak + use scans the linked MALP and prints health, position, world, blocks around it and light level to chat. Recipe uses iron, gold, control crystal and redstone.
- **Gate tools**: DHD screen access row with a player-name box and Allow, Remove and Lock/Unlock buttons (server checks owner or operator). Gate activity log saved in `GateSavedData`. New commands `/chevron gate list` and `/chevron gate log`. New `/chevron selftest` command runs five live checks on the server without stopping it.
- **Ship shields and combat**: every ship has shield points that absorb damage before hull, recharge after a delay (`shipShieldBase`, `shipShieldRegenDelay`, `shipShieldRegenPerSecond` config), and save in NBT. Ship bullets damage other ships. New `/chevron ship enemy <kind>` (operator) spawns a hostile empty ship that chases and fires at piloted ships.
- **Gate visuals and redstone**: `ripple()` on `StargateBlockEntity` plays a short event-horizon ripple on entity, ship and `/chevron tp` travel; open gates emit ambient portal particles. Comparator output on DHD, Dialing Computer and Stargate: 0 idle, 3 dialling, 5 incoming, 6 opening, 10 active, 15 active with iris closed.
- **Tool tiers**: new block tags `mineable/pickaxe`, `needs_stone_tool` (naquadah ore and block), `needs_iron_tool` (trinium, machines, ship blocks) and `needs_diamond_tool` (naquadria ore and block). Block tooltips show the required pickaxe.
- **Tests**: five new headless checks (26 to 30): `malp_remote_links_scans_and_moves`, `gate_ripple_and_comparator_signal`, `gate_access_actions_and_log_save`, `ship_shield_absorbs_regenerates_and_saves`, `ore_tool_tier_tags`. Base count: 30. Cross-mod count with Powah 6.2.10: 31.

### Fixed (from client test)
- **DHD screen**: the 700x232 canvas now scales to fit small GUI sizes and mouse clicks map to the scaled widgets. The typed name stays after Allow/Remove/Lock/Unlock. 7- and 8-symbol addresses dial again (the dial check required all 9 slots). Address buttons are wide enough to show "Overworld" without clipping.
- **Ship shields**: a hit that removes the last shield point now reports "Ship shield down!" (float rounding left a tiny sliver before). The shield-down message is sent after the hull message so it is not overwritten. Hull hits reset the recharge delay. Hostile ships keep a 6 to 10 block stand-off and bullets spawn outside the ship at close range.

### Tested
- `./gradlew build` passes and makes `chevron-0.18.0.jar`.
- `python3 tools/audit_registry.py` passes: 38 blocks, 80 items, 13 entities, 71 recipe results, 372 JSON files.
- `tools/run_fe_selftest.sh` passes 30 of 30 checks.
- `tools/run_crossmod_fe_test.sh` passes 31 of 31 checks with Powah 6.2.10 (both directions).
- Headless dedicated server reaches `Done` with no errors.
- `/chevron selftest` ran on the live headless server through RCON and passed 5 of 5 checks.
- A real game client ran under Xvfb with software OpenGL and joined a local test server. It checked the MALP remote screen (all 7 buttons, Forward/Stop/Scan, link), DHD access buttons with real mouse clicks and state messages, dialling Abydos, the open-gate ripple for 19 ticks, and ship shield actionbar messages down to "Ship shield down!". Screenshots are in `run/chevron-clienttest/` on the build machine.

### Not tested
- No person played the game manually. Audio was not available (OpenAL failed to open a device). Ship shield visual effects, ore tooltips, held-gun arm pose, key bindings, manual pages, config screen, JEI/Jade/EMI plugins, particles, terrain, mob AI beyond the hostile ship stand-off and ship flight were not exercised in the client.

## [v0.17.1] - 2027-01-01

### Added
- **Held-gun arm pose**: the P90 and MP5 now use a client item extension. In third person, the arm holding the gun points forward (crossbow hold). In first person, the gun sits slightly lower and tilts 4 degrees down.

### Tests
- Three new headless self-test checks: `gate_lockdown_access` (owner, allowed list, redstone and locked target rules), `gate_room_protection` (nearby block breaks are blocked for non-allowed players only) and `living_gate_incoming_timer_flow` (dial start, incoming warning, target opens, both gates close at the timer).
- Base self-test count: 25. Cross-mod count with Powah 6.2.10: 26.

### Tested
- `./gradlew build` passes and makes `chevron-0.17.1.jar`.
- `python3 tools/audit_registry.py` passes: 38 blocks, 79 items, 13 entities, 70 recipe results, 366 JSON files.
- `tools/run_fe_selftest.sh` passes 25 of 25 checks.
- `tools/run_crossmod_fe_test.sh` passes 26 of 26 checks with Powah 6.2.10 (both directions).
- Headless dedicated server reaches `Done` with no errors.

### Not tested
- No game client was run. The held-gun arm pose is compiled only and has not been seen on screen.

## [v0.17.0] - 2027-01-01

### Added
- **Living Stargate**: incoming warning state and sound on the target gate, vortex particles, configurable `gateOpenSeconds` (default 30, 0 = never), shutdown warning and `gate_shutdown` sound, DHD Close button, recent-address history buttons, sneak + right-click DHD to close. DHD screen widened for history.
- **Gate access and protection**: per-gate owner, allowed names and lockdown in `GateSavedData`; `/chevron gate allow|remove|lockdown|info`; locked gates block dialling and travel for players and ships; owner, allowed names, owner's team and ops bypass; locked gate rooms block block breaking within 8 blocks.
- **Dialing Computer** block: FE buffer, DHD screen access, stored address, redstone rising edge dials for `computerDialCost` FE, signal loss closes the gate.
- **Terrain and worlds**: nine gate worlds moved from flat to noise terrain with fixed Chevron biomes and vanilla features; gate worlds find ground height and build platforms; landmarks adapt to terrain and get loot chests.
- **Exploration**: `chevron:chests/landmark` loot table; Address Note item with random non-known seven-symbol addresses; `GateAddresses.resolve` hash-maps unknown valid addresses to gate worlds; data-pack addresses via `data/<namespace>/chevron/gate_address/*.json` (`ExtraGateAddresses`, `ChevronDataReload`).
- **Survival progression**: `refined_naquadah` recipe; Stargate, DHD, ZPM, Reactor Core and all ship cores require Refined Naquadah; recipes for all new blocks/items; ten new advancements.
- **Field Manual** item and 8-page `ManualScreen` with Prev/Next/Done and page sound.
- **Faction AI**: Jaffa/First Prime/System Lord ranged fireballs and squad alerts; Wraith feeding and Queen enrage at low health; Ori Prior bolts with debuffs and aura; Replicator death split; Asgard defensive beam-away.
- **Ship depth**: hull health saved in NBT, crash damage with smoke, repair with Ship Hull (25 each), 2-4 passenger seats on large ships, engine sound/particles, wrecked state disables firing and ejects riders, `/chevron ship recall` and `/chevron ship repair`.
- **Combat gear**: `p90_ap_magazine` and `mp5_ap_magazine` with AP bonus; `gun_scope` (half spread) and `gun_suppressor` (quiet, no muzzle flame) attachments; `grenade` item and `GrenadeEntity`; Staff Weapon plasma bolt projectile with ignite; Zat stun/slow/disintegrate sequence; Healing Device cures Poison and Wither and adds Absorption; full SGC armour set gives 20% damage reduction and small speed boost.
- **Power and automation**: reactor heat, half output at 75%, overheat shutdown at 100% and restart block until 50%; Refined Naquadah and Naquadria generator fuel plus ZPM right-click charging and status; **Power Relay** block with FE push, 16-block wireless linking/balancing and ZPM charging; FE item capability for ZPM; Iris Control redstone automation.
- **Audio and visual**: six new original sounds (`gate_incoming`, `gate_shutdown`, `ship_engine`, `shield_hit`, `grenade_explode`, `manual_page`) and particles. Held-gun pose was not added.
- **Optional compatibility and config screen**: JEI info pages for new content; optional Jade/WTHIT plugin (FE buffers, ship hull); optional EMI info pages; NeoForge in-game config screen. Jade and EMI are compile-only and not bundled.
- **Tests**: base self-test extended to 22 checks (v17 config defaults, reactor heat, relay transfer/link, ship hull repair, random/data-pack addresses, dialing computer); cross-mod check extended to both FE directions (23 checks with Powah 6.2.10). `TESTING.md` updated for v0.17.0. Version 0.17.0.

### Tested
- `./gradlew build` passes and makes `chevron-0.17.0.jar`; `python3 tools/audit_registry.py` passes: 38 blocks, 79 items, 13 entities, 70 recipe results, 366 JSON files.
- `tools/run_fe_selftest.sh` passes 22 of 22 checks.
- `tools/run_crossmod_fe_test.sh` passes 23 of 23 checks with Powah 6.2.10 (both directions).
- Headless dedicated server reaches `Done` with no errors.

### Not tested
- No game client was run. Screens, manual pages, config screen, key bindings, JEI/Jade/EMI plugins, sounds, particles, terrain in play, mob AI, ship flight and new commands were not seen on screen. Jade and EMI were not run with those mods installed.
- Held-gun arm pose was not added.

## [v0.16.0] - 2026-12-31

### Added
- **Gun ammo and reload**: P90 and MP5 now hold 30 rounds and start empty. Each shot uses a round. New items **P90 Magazine** and **MP5 Magazine** refill the matching gun (30 rounds). Hold the gun and press **R** (key binding `key.chevron.reload`) to reload. New recipes: P90 Magazine (iron ingots and gunpowder, 2) and MP5 Magazine (iron ingots, gunpowder and flint, 2). Gun tooltips show rounds.
- **Ship weapons and cargo**: every ship fires a forward shot on **G** (`key.chevron.ship_fire`) with damage 6 to 14 by ship and an 8-tick cooldown. Every ship has a 27-slot cargo hold saved in NBT, opened with Shift-right-click through the new **Ship Cargo** screen (`ShipCargoMenu`, `ShipCargoScreen`).
- **Gate travel for every ship**: Death Glider, Al'kesh, Ha'tak, Puddle Jumper, Wraith Dart, Hive Ship and Daedalus-class ships can all pass through an open gate. Entry and exit size scale with the ship width.
- **City shield blocks projectiles**: a raised City Shield Core stops arrows and other projectiles that hit inside its 24-block zone (`ProjectileImpactEvent`) and clears projectiles inside the zone once per second.
- **Natural mob spawns**: Chulak spawns Jaffa and First Prime; Dakara spawns Jaffa and System Lord; Lantea spawns Wraith and Wraith Queen. Spawn placements registered for all five mobs.
- **Gate world landmarks**: `GateSites` builds one original structure near each gate world's gate (Abydos ruin, Chulak hall, Dakara temple, Cimmeria hall, Langara ruin, Lantea Atlantis tower, Othala hall, Celestis hall, Destiny corridor) and guards it with a marker block.
- **FE config file**: `ChevronConfig` (common config at `config/chevron-common.toml`) sets FE outputs, capacities, push and receive rates, ZPM unit cost, rings and iris costs and buffers, and shield capacity, raise cost and drain. Machines, tooltips, messages and the self-test read the configured values. Defaults are unchanged.
- **Optional JEI plugin**: `ChevronJeiPlugin` adds info pages for the generator, reactor controller, ZPM, rings, iris, shield core, guns, magazines and Ship Hull when JEI is installed. JEI is a compile-only optional dependency and is not bundled.
- **Admin helpers**: `/chevron rig` builds a test rig (fuelled generator, reactor controller, two ring platforms, iris console, city shield core) on a stone floor; `/chevron fe <amount>` sets FE buffers of Chevron machines within 8 blocks; `/chevron zpm` fills the held ZPM.
- **Test guide**: `TESTING.md` lists the client checklist, headless checks and admin commands.
- **Version 0.16.0** packages all of the above.

### Tested
- `./gradlew build` passes and makes `chevron-0.16.0.jar`. `python3 tools/audit_registry.py` passes: 36 blocks, 69 items, 12 entities, 60 recipe results, 329 JSON files.
- `tools/run_fe_selftest.sh` passes 16 of 16 checks: the original 9 FE checks plus config defaults, gun ammo and magazine reload, ship cargo saving and ship weapon values, city shield projectile blocking, natural spawn lists, gate-world landmark building and the admin helpers.
- `tools/run_crossmod_fe_test.sh` passes 17 of 17 checks with **Powah 6.2.10**, cloth-config 15.0.166 and GuideME 21.1.22 in `run/mods`: a fuelled Chevron generator pushed 200 FE in 5 ticks into a real Powah energy cell. The downloaded jars are removed after the test.
- Mekanism 10.7.20 also loads beside Chevron without errors. Its machines accept FE only after a player sets their side configuration, so Mekanism was not used for the automated check.
- A headless dedicated server reached `Done` with no errors.

### Not tested
- No game client was run. The tooltips, R and G key bindings, ship cargo screen, JEI info pages, ammo and reload in play, natural mob spawns in play, ship flight and city shield projectile blocking in play have not been seen on screen.
- No player joined the test server. The full client checklist in `TESTING.md` still needs to be run on a PC.

## [v0.15.0] - 2026-12-31

### Added
- **FE tooltips**: hovering over the Transport Rings, Iris Control, City Shield Core, Naquadah Generator, Reactor Controller or a ZPM now shows its FE buffer, charging rule and costs in game (client side, `FeTooltips`). All text uses translation keys in `en_us.json`.
- **Self-test checks 8 and 9**: the shield drain is now testable without waiting for a game tick (`CityShieldBlockEntity.drainSecond`). The self-test checks that an active shield drains 100 FE per second from its buffer and lowers at 50 FE with an adjacent empty source. It also checks the rings, iris and shield no-power messages and the shield out-of-power message against `en_us.json`, including the right numbers and the word buffer.
- **Version 0.15.0** packages the FE tooltips and the 9-check self-test.

### Tested
- `./gradlew build` passes and makes `chevron-0.15.0.jar`. `python3 tools/audit_registry.py` passes. `tools/run_fe_selftest.sh` passes 9 of 9 checks. The headless server smoke reaches `Done` with no errors.
- A headless dedicated server with **Mekanism 10.7.20** installed alongside Chevron 0.14.0 loaded both mods and reached `Done` with no errors.

### Not tested
- No game client was run. The FE tooltips were not viewed on screen, and no player joined the Mekanism test server.
- FE transfer with Mekanism did not happen in the server test: the test cubes' default side settings moved no FE in either direction, so real cross-mod FE transfer is still unverified.

## [v0.14.0] - 2026-12-29

### Added
- **Automated FE self-test**: `tools/run_fe_selftest.sh` (with `./gradlew runServer -PchevronSelfTest`) runs a headless server and checks 7 items: generator push (40 FE/t to a neighbour), online reactor push (400 FE/t), ZPM charge cost (200 FE per 0.1%, including the 199 FE edge case), a single consumer pull respecting the source's per-call transfer limit, the rings buffer charging over ticks at the source rate, the iris console buffer charging and paying its 1,000 FE cost, and the city shield core buffer charging, paying its 10,000 FE raise cost and refilling further. It writes `build/chevron-selftest.txt` and stops the server. All 7 checks pass.
- **Version 0.14.0** packages the machine FE buffers and the extended self-test.
- **FE costs for machines (buffer model)**: when an adjacent FE source is present, Transport Rings, Iris Control and the City Shield Core each charge their own FE buffer by one pull per tick, at the source's transfer rate. Costs are paid from the buffer: Transport Rings 5,000 FE per teleport (buffer 20,000 FE, new block entity energy), Iris Control 1,000 FE per iris move (buffer 5,000 FE, now a block entity), City Shield Core 10,000 FE to raise plus 100 FE per second while raised (buffer 100,000 FE). Clear messages say how much FE the buffer has and that it is charging. With no adjacent FE source these blocks work free as before.

### Fixed
- **FE push bug found by the new self-test**: `ChevronEnergy.push` simulated the receiver and drained the producer, but never deposited the FE. It now deposits the accepted FE and returns any remainder to the producer.
- **Transfer-rate bypass fixed**: consumer pulls no longer repeat `extractEnergy` inside one action. `consumeAdjacentFe` and `availableAdjacentFe` now make one call per source, so costs cannot bypass a source or cable transfer limit. Machines draw FE over time into buffers instead.

### Tested
- `./gradlew build` passes. `python3 tools/audit_registry.py` passes. `tools/run_fe_selftest.sh` passes 7 of 7 checks. Normal headless server smoke reaches `Done` with no errors.

### Not tested
- No other mod was installed for the tests. The rings, iris and shield buffer paths were built and compiled, but their block interactions, charging in play and messages were not exercised with a player in game.

## [v0.13.0] - 2026-12-29

### Added
- **NeoForge Energy (FE) output**: the Naquadah Generator makes 40 FE per tick (buffer 100,000 FE, pushes up to 80 FE/t, accepts up to 1,000 FE/t) and the online Naquadah Reactor makes 400 FE per tick (buffer 1,000,000 FE, pushes up to 400 FE/t, accepts up to 4,000 FE/t). Both expose the standard FE capability on all sides, so any FE cable, battery or machine from another mod works with them. No tech mod is required.
- **ZPM charging with FE**: hold a ZPM and right-click a generator or an online reactor to charge it from that block's FE buffer at 200 FE per 0.1% charge (20,000 FE per Destiny dial, 200,000 FE from empty to full). A clear message shows when the buffer has too little FE.
- **Common material tags**: `c:ingots/...`, `c:raw_materials/...`, `c:ores/...`, `c:ores_in_ground/...` and `c:storage_blocks/...` for naquadah, naquadria and trinium (22 files under `data/c/`), so other mods' machines and recipes can use Chevron metals.
- Website: new Power section and FE tutorial step.
- No new third-party code: integration uses only NeoForge's own energy capability API.

### Compatibility notes
- Works through FE with Mekanism, Powah, Applied Energistics 2, Extreme Reactors, Flux Networks, Immersive Engineering, Ender IO and other FE mods.
- Create itself uses rotation (stress), not FE. Use Create: Crafts & Additions or Create: New Age as an FE bridge.

### Changed
- Fuel values and redstone signal behaviour are unchanged. Reactor start conditions are unchanged.
- Version bumped to 0.13.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.13.0.jar`.
- `python3 tools/audit_registry.py` passes: 36 blocks, 67 items, 12 entities, 58 recipe results, 325 JSON files.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.13.0 and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- No game client was started and no player joined the test server.
- No other mod was installed for the test. FE transfer to and from real cables and machines (Mekanism, Powah, AE2 and others), the ZPM charging costs in play, and the common material tags in other mods' recipes were **not exercised**.
- Earlier gameplay items remain untested in a client, as stated for v0.12.0.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1 and put `chevron-0.13.0.jar` in `mods`. Add an FE tech mod if you want to test integration.
2. Place a fuelled Naquadah Generator next to an FE cable, battery or machine. Check that the receiver gets 40 FE per tick.
3. Build and start the reactor. Check that it outputs 400 FE per tick.
4. Hold a ZPM and right-click the generator or online reactor. Check charging and the messages for a full ZPM or a low FE buffer.
5. Check that other mods' machines accept Chevron ingots through the `c:` tags.

## [v0.12.0] - 2026-12-27

### Added
- `tools/audit_registry.py`: repeatable full audit of every registered block, item, mob, recipe, loot table, blockstate, language key, model reference and JSON file.
- GitHub Pages website in `docs/`, built by `tools/generate_site.py`: original concept art, real jar item textures, all 64 recipe cards, world guides and step-by-step tutorials. Live at <https://dirtymangotini-byte.github.io/stargate-mod/>.
- Complete final README, CHANGELOG and CREDITS for the full mod, v0.1.0 to v0.12.0.

### Changed
- Final registry and survival pass over all versions: verified all 36 blocks have a loot table, blockstate and block item; all 67 items have a recipe or a world mining source (ores and Abydos sand/sandstone); all 12 entities include 10 mobs with spawn eggs; every item and entity has a language key.
- Fixed blockstates for the Puddle Jumper, Wraith Dart, Hive Ship and Daedalus cores (the audit now checks helper-registered blocks and items too).
- Version bumped to 0.12.0. This is the final release in the twelve-phase plan.

### Tested
- `./gradlew build` passes and produces `chevron-0.12.0.jar`.
- `python3 tools/audit_registry.py` passes: 36 blocks, 67 items, 12 entities, 58 recipe results, 303 JSON files; all loot tables, blockstates, recipes, language keys and model references exist.
- Site checked in a browser preview: 64 recipe cards render, all 67 item icons load, no broken images, and recipe search and category filters work.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.12.0, loaded the data pack including the Destiny dimension, and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The cloud machine has no display. **No game client was started and no player joined the test server.** No block, item, mob, ship, world, recipe, advancement, sound, texture, model, screen or gameplay action from any version, v0.1.0 to v0.12.0, has been seen or exercised in a running game.
- Specifically not exercised in play: gate dialling (7, 8 and 9 chevrons), wrong-address and ZPM messages, ZPM charge drain, travel to any gate world, all mob AI and attacks, all ship assembly, flight and Puddle Jumper gate travel, all machines and multiblocks, beaming and its safety checks, the city shield, all recipes, advancements and sounds.
- The full audit checks registration and resource presence, not in-game behaviour or balance.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.12.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.12.0, then open the **Chevron** creative tab.
3. Place a Stargate and DHD within six blocks, open the DHD and check ten address buttons fit. Enter a wrong nine-symbol address and check the message. Try **Destiny** without a ZPM and check the message.
4. Put a charged ZPM in your inventory, press **Destiny** and **Dial**, check the 10% charge use and nine chevrons, then walk through and check the dark Destiny world. Check the return DHD and `/chevron tp destiny`.
5. Do a full pass over earlier phases: dial each world, craft ships and fly them, try the guns, armour, staff weapons, devices, beaming, shield and mobs.
6. Try the new Block of Raw Naquadah recipe and check the Pegasus Stargate base model.

## [v0.11.0] - 2026-12-27

### Added
- **9-chevron addresses**: gate addresses now accept 7, 8 or 9 symbols. The dial screen has nine symbol slots. Destiny uses a nine-symbol address.
- **ZPM requirement**: dialling a nine-chevron address needs a ZPM with at least 10% charge in the dialler's inventory and uses 10% charge on success. Without one, dialling fails with a clear message.
- **Wrong nine-chevron message**: a wrong nine-symbol address shows its own error message. Destination missing or busy errors still show a message.
- **Destiny** gate world: dark ancient-hull dimension and biome with deepslate tile floor, fixed gate and DHD. New address on the DHD and Address Book screens, `/chevron dial destiny`, `/chevron tp destiny`, and the **Destiny** advancement.
- DHD and Address Book screen widened to 586 pixels so ten addresses fit in one row.
- Audit fixes: added recipes for Block of Raw Naquadah and Raw Naquadah, and a block model and blockstate for the Pegasus Stargate.
- No new third-party code in this phase; reuse is unchanged from v0.5.0 (see `CREDITS.md`).

### Changed
- Version bumped to 0.11.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.11.0.jar`.
- All 299 generated JSON files parse. Every texture and model parent referenced by Chevron models exists.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.11.0, loaded the data pack including the Destiny dimension, and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The cloud machine has no display, so no client was started. The nine-slot selected address row, ten-button address row, Destiny sky and terrain, ZPM drain bar and all new messages were **not seen in game**.
- No player joined the test server. Wrong nine-chevron message, ZPM missing message, ZPM charge drain, dialling Destiny, walking through and landing in Destiny, `/chevron tp destiny`, and the Destiny advancement were **not exercised** in play.
- Earlier features were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.11.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.11.0, then open the **Chevron** creative tab.
3. Place a Stargate and DHD within six blocks, open the DHD and check ten address buttons fit. Enter a wrong nine-symbol address and check the message. Try **Destiny** without a ZPM and check the ZPM message.
4. Put a charged ZPM in your inventory, press **Destiny** and **Dial**. Check that 10% charge is used, nine chevrons lock, and walking through lands you in the dark Destiny world. Check the return DHD and `/chevron tp destiny`.
5. Check the new Block of Raw Naquadah recipe and the Pegasus Stargate base model.

## [v0.10.0] - 2026-12-27

### Added
- **Ori Prior** entity: robed hostile humanoid with 80 health, 6 attack damage, original flat-shaded renderer and skin with hood, pale face, gold trim, glowing eyes and staff, craftable spawn egg, and natural spawn in Celestis darkness.
- **Celestis** gate world: custom dimension and biome with a warm red-gold sky, stone brick floor, fixed gate and DHD, and Ori Prior spawns. New address on the DHD and Address Book screens, `/chevron dial celestis` and `/chevron tp celestis`, plus the **Celestis** advancement.
- DHD and Address Book screen widened to 528 pixels so nine addresses fit in one row.
- One new recipe, original entity and item textures, and a spawn placement for the Ori Prior.
- No new third-party code in this phase; reuse is unchanged from v0.5.0 (see `CREDITS.md`).

### Changed
- Version bumped to 0.10.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.10.0.jar`.
- All 291 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Thirteen Ogg sound files and eighteen entity textures are present.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.10.0, loaded the data pack including the Celestis dimension and Ori Prior spawn entry, and reached `Done` with no errors. The test stopped the server by timeout.
- The first v0.10.0 server run logged an error because the Ori Prior had no spawn placement. The spawn placement was registered and the rerun was clean.

### Not tested in game
- The cloud machine has no display, so no client was started. The Ori Prior renderer and skin, Celestis sky and terrain, and the nine-button DHD screen were **not seen in game**.
- No player joined the test server. Natural spawning of Ori Priors in Celestis, their AI, attacks, health and damage, dialling Celestis, walking through and landing there, `/chevron tp celestis`, the new recipe and the Celestis advancement were **not exercised** in play.
- Earlier features were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.10.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.10.0, then open the **Chevron** creative tab.
3. Place a Stargate and DHD within six blocks, open the DHD and check that nine address buttons fit. Press **Celestis** and **Dial**, walk through and check the warm red-gold sky, stone brick floor and return DHD. Look for Ori Priors in the dark, or use the Ori Prior Spawn Egg. Check their look, speed and attacks. Try `/chevron tp celestis`.
4. Try the Ori Prior spawn egg recipe and check the Celestis advancement.
5. Quickly re-check v0.9.0 features (eight-chevron Othala dial, Asgard Beaming Device, Daedalus) after the DHD screen width change.

## [v0.9.0] - 2026-12-27

### Added
- **Asgard** entity: peaceful grey alien with 20 health, original flat-shaded renderer and skin, craftable Asgard Spawn Egg, and natural spawn in Othala.
- **Othala** gate world: custom dimension and biome with a cool violet sky, grass floor, fixed gate and DHD, and Asgard spawns. Othala uses an eight-symbol address.
- **8-chevron addresses**: gate addresses now accept 7 or 8 symbols. Gate dialling, save data, DHD and Address Book screen support eight chevrons. The DHD screen has eight symbol slots and eight address buttons in one row.
- **Asgard Beaming Device**: right-click beams the user to a looked-at block within 32 blocks; sneak-right-click beams a looked-at mob within 16 blocks to that spot. Cooldown 10 seconds. Fails with a message when the target is in an unloaded chunk, has no room to stand, the path is blocked by a solid block, or no target is in range.
- **Daedalus Core** and **Daedalus-class** ship kind: buildable from 44 Ship Hull blocks in a 7x5x9 box, with an original flat-shaded model and skin.
- `/chevron tp othala`, `/chevron dial othala`, new `address.chevron.othala` entry, three new recipes, the **Othala** and **Daedalus** advancements, and one new original sound (`asgard_beam`).
- No new third-party code in this phase; reuse is unchanged from v0.5.0 (see `CREDITS.md`).

### Changed
- Version bumped to 0.9.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.9.0.jar`.
- All 285 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Thirteen Ogg sound files and seventeen entity textures are present.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.9.0, loaded the data pack including the Othala dimension and Asgard spawn entry, and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The cloud machine has no display, so no client was started. The Asgard renderer and skin, Othala sky and terrain, eight-button DHD screen, eight-chevron dial sequence and Daedalus model and skin were **not seen in game**.
- No player joined the test server. Dialling Othala with eight chevrons, wrong-address messages, busy-destination messages, beaming yourself or a mob and its safety checks, building and flying the Daedalus-class, the new recipes and advancements were **not exercised** in play.
- Earlier features were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.9.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.9.0, then open the **Chevron** creative tab.
3. Place a Stargate and DHD within six blocks, open the DHD and check that eight address buttons fit. Press **Othala** and **Dial**, watch the eight chevrons lock, walk through and check the violet sky, grass floor, return DHD and Asgard. Try `/chevron tp othala`.
4. Enter a wrong eight-symbol address and check the error message. Try `/chevron dial othala` while the destination gate is busy.
5. Use the Asgard Beaming Device on a block within 32 blocks, on a wall to check the blocked message, and sneak-right-click a mob within 16 blocks. Check the 10-second cooldown.
6. Put a Daedalus Core in a 7x5x9 box with at least 44 Ship Hull blocks and right-click the core. Check the ship, boarding and flight. Try the new recipes and advancements.

## [v0.8.0] - 2026-12-27

### Added
- **Wraith** entity: hostile humanoid with 40 health, 5 attack damage, original flat-shaded renderer and skin, and a craftable spawn egg. Attacks players on sight.
- **Wraith Queen** entity: stronger hostile humanoid with 100 health, 8 attack damage, crown and shoulder spikes in the renderer, and a craftable spawn egg.
- **Wraith Dart Core** and **Wraith Dart** ship kind: buildable from 10 Ship Hull blocks in a 3x2x5 box. Fast speed and turn rate, with an original flat-shaded model and skin.
- **Hive Ship Core** and **Hive Ship** ship kind: buildable from 56 Ship Hull blocks in a 7x6x9 box. Large, slow and slow-turning, with an original flat-shaded model and skin.
- Four new recipes, the **Wraith Hunter** advancement (defeat a Wraith), block tags and loot tables for the new cores, and original item, block and entity textures.
- No new third-party code in this phase; reuse is unchanged from v0.5.0 (see `CREDITS.md`).

### Changed
- Version bumped to 0.8.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.8.0.jar`.
- All 272 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Twelve Ogg sound files and fifteen entity textures are present.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.8.0, loaded the data pack, and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The cloud machine has no display, so no client was started. The Wraith and Wraith Queen renderers, skins and animations, and the Wraith Dart and Hive Ship models and skins were **not seen in game**.
- No player joined the test server. Spawning Wraith and Wraith Queens, their AI, attacks, health and damage, assembling the Wraith Dart and Hive Ship, boarding and flying them, the new recipes and the Wraith Hunter advancement were **not exercised** in play.
- Earlier features were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.8.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.8.0, then open the **Chevron** creative tab.
3. Spawn a Wraith and a Wraith Queen with their spawn eggs. Check their look, that they walk towards you and attack, and their health and damage.
4. Put a Wraith Dart Core in the middle of at least 10 Ship Hull blocks inside a 3x2x5 box and right-click the core. Check the spawned ship, boarding and flight speed. Try the Hive Ship the same way with 56 hull blocks in a 7x6x9 box.
5. Defeat a Wraith and check the Wraith Hunter advancement. Try the four new recipes.
6. Quickly re-check a v0.7.0 feature (Pegasus Stargate, Lantea button, Puddle Jumper gate travel).

## [v0.7.0] - 2026-12-27

### Added
- **Pegasus Stargate** block with blue chevrons, shared dialling, iris and travel logic, and support in the DHD, Address Book and iris console gate search.
- **Lantea** gate world: custom ocean dimension and biome with a stone platform, fixed gate and DHD. New address on the DHD and Address Book screens, `/chevron dial lantea` and `/chevron tp lantea`, plus the **Lantea** advancement.
- **Atlantis city blocks**: Atlantis Wall Panel, Atlantis Floor Panel and Atlantis Ceiling Light.
- **City Shield Core** block and block entity: right-click toggles a 24-block shield zone. While active it hurts hostile mobs in the zone for 2 damage each second, gives players damage resistance, and glows brighter.
- **Puddle Jumper Core** and Puddle Jumper ship kind, with an original flat-shaded model, skin and block textures. Built like other ships from Ship Hull blocks: 12 hull in a 3x2x5 box.
- Puddle Jumper gate travel: when a player pilots it into an open, active gate, the ship and rider move to the linked gate. An iris or closed exit gate stops travel. Other ships and empty ships do not use gate travel.
- Six new recipes, the **Puddle Jumper** advancement, block tags and loot tables.
- No new third-party code in this phase; the Puddle Jumper gate travel code is our own. Reuse is unchanged from v0.5.0 (see `CREDITS.md`).

### Changed
- DHD and Address Book screen widened to 420 pixels so seven addresses fit in one row.
- Version bumped to 0.7.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.7.0.jar`.
- All 259 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Twelve Ogg sound files and eleven entity textures are present.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.7.0, loaded the data pack including the Lantea dimension, and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The cloud machine has no display, so no client was started. The Pegasus Stargate blue chevrons, the Lantea ocean and platform, the seven-address DHD screen, the Atlantis blocks, the City Shield Core look, glow, particles and area effect, and the Puddle Jumper model and skin were **not seen in game**.
- No player joined the test server. Dialling the Pegasus Stargate, dialling Lantea, walking through and landing on the platform, the city shield toggle and area effect, building and boarding the Puddle Jumper, flying it, and **Puddle Jumper gate travel with a rider** were **not exercised** in play. The gate travel code compiles and loads, but it has not been seen to move a ship.
- Crafting the new recipes and earning the new advancements were **not exercised**.
- Earlier features were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.7.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.7.0, then open the **Chevron** creative tab.
3. Place a Stargate and DHD within six blocks on flat ground, open the DHD, check the seven address buttons, press **Lantea** and **Dial**, then walk through. Check the ocean, stone platform and return DHD. Try `/chevron tp lantea`.
4. Place a Pegasus Stargate and a DHD. Check the blue chevrons, dial **Overworld** or **Lantea**, and test the iris with Shift-right-click.
5. Build with Atlantis Wall Panel, Atlantis Floor Panel and Atlantis Ceiling Light. Place a City Shield Core, right-click it, and check the glow, particles and damage to nearby hostile mobs. Right-click again to lower it.
6. Put a Puddle Jumper Core in the middle of at least 12 Ship Hull blocks inside a 3x2x5 box and right-click the core. Fly the Puddle Jumper into an open, active gate and check that you and the ship arrive in front of the linked gate. Check that a closed gate or iris stops travel.
7. Try the new recipes and check the Lantea and Puddle Jumper advancements.

## [v0.6.0] - 2026-12-27

### Added
- **Tok'ra** entity: peaceful humanoid ally with an original skin. Right-click with an empty hand while hurt to heal 4 health (10-second cooldown). Natural spawn in Cimmeria and craftable spawn egg.
- **Replicator** entity: fast hostile bug with an original flat-shaded renderer and skin. 18 health, 3 attack damage, attacks players on sight. Natural spawn in Langara in darkness and craftable spawn egg.
- **Cimmeria** gate world: custom dimension and biome with a cool green sky, grass floor, fixed gate and DHD, and Tok'ra spawns. New address on the DHD and Address Book screens, `/chevron dial cimmeria` and `/chevron tp cimmeria`, plus the **Cimmeria** advancement.
- **Langara** gate world: custom dimension and biome with a dark teal sky, stone floor, fixed gate and DHD, and Replicator spawns. New address, `/chevron dial langara` and `/chevron tp langara`, plus the **Langara** advancement.
- Two new spawn eggs, two recipes, original entity and item textures, and spawn placements for the new mobs.
- No new third-party code in this phase; reuse is unchanged from v0.5.0 (see `CREDITS.md`).

### Changed
- DHD and Address Book screen widened to 360 pixels so six addresses fit in one row.
- Version bumped to 0.6.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.6.0.jar`.
- All 227 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Twelve Ogg sound files and ten entity textures are present.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.6.0, loaded the data pack including the Cimmeria and Langara dimensions and spawn entries, and reached `Done` with no errors. The test stopped the server by timeout.
- The first v0.6.0 server run logged an error because the new mobs had no spawn placements. Spawn placements were registered and the rerun was clean.

### Not tested in game
- The cloud machine has no display, so no client was started. The Tok'ra and Replicator renderers and skins, the wider DHD screen with six address buttons, and the Cimmeria and Langara skies and terrain were **not seen in game**.
- No player joined the test server. Natural spawning of Tok'ra and Replicators, the Tok'ra right-click heal and cooldown, Replicator AI and attacks, dialling Cimmeria and Langara, walking through and landing in them, `/chevron tp cimmeria`, `/chevron tp langara`, and crafting the new recipes were **not exercised** in play.
- Earlier features were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.6.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.6.0, then open the **Chevron** creative tab.
3. Place a Stargate and DHD within six blocks on flat ground, open the DHD, and check that six address buttons fit in one row. Press **Cimmeria**, then **Dial**. Walk through and check the green sky, grass floor and return DHD. Look for Tok'ra, or spawn one with the Tok'ra Spawn Egg. Hurt yourself and right-click a Tok'ra with an empty hand to test the heal and cooldown.
4. Return to the Overworld and dial **Langara**. Check the dark teal sky, stone floor and return DHD. Wait for night or find a dark spot for Replicators to spawn, or use the Replicator Spawn Egg. Check their look, speed and 3 damage.
5. Try `/chevron tp cimmeria`, `/chevron tp langara`, `/chevron dial cimmeria`, the two new recipes, and the Cimmeria and Langara advancements.

## [v0.5.0] - 2026-12-27

### Added
- **Ship Hull** block and three ship core blocks: **Death Glider Core**, **Al'kesh Core** and **Ha'tak Core**. Right-click a core to assemble a ship from nearby hull blocks: Glider needs 10 hull in a 3x2x5 box, Al'kesh 24 in a 5x4x7 box, Ha'tak 48 in a 7x6x9 box. The hull and core are used up and the player boards the ship.
- Rideable flying **Ship** entity with three kinds (Death Glider, Al'kesh, Ha'tak), original flat-shaded models and skins, and pilot controls: W thrust and climb, S brake and descend, A/D turn, Shift descend faster. Right-click to board.
- **P90** and **MP5** firearms that fire a visible bullet projectile. P90: 4.5 damage, faster cooldown. MP5: 5.5 damage, slower cooldown. Both show a damage tooltip.
- **SGC Armour** set: SGC Helmet, SGC Chestplate, SGC Leggings and SGC Boots, with a custom armour material, trinium repair, item icons and camo armour layer textures.
- **Dakara** gate world: custom dimension and biome with a sandstone valley floor, fixed gate and DHD. New address on the DHD and Address Book screens (four addresses per row), `/chevron dial dakara` and `/chevron tp dakara`, plus the **Dakara** advancement.
- Two new original sound effects (`gun_p90`, `gun_mp5`), block, item, entity and armour textures, ten new recipes, the **Shipwright** advancement, and block tags and loot tables for the new blocks.
- Reuse of open source work with attribution: gun firing patterns from Bren-Reforged Unofficial (MIT) and seat/flight patterns from Simple Planes (LGPL-3.0; adapted portion stays LGPL-3.0). New `CREDITS.md` records licence checks, used projects and rejected candidates with reasons.

### Changed
- README now states that Chevron includes third-party work and links `CREDITS.md`.
- DHD screen address buttons are narrower so four addresses fit in one row.
- Version bumped to 0.5.0.

### Tested
- `./gradlew build` passes and produces `chevron-0.5.0.jar`.
- All 215 generated JSON files parse. Every texture and model parent referenced by Chevron models exists. Twelve Ogg sound files, eight entity textures and two armour layer textures are present.
- The headless dedicated server for Minecraft 1.21.1 with NeoForge 21.1.269 loaded Chevron 0.5.0, loaded the data pack including the Dakara dimension, and reached `Done` with no errors. The test stopped the server by timeout.

### Not tested in game
- The cloud machine has no display, so no client was started. The ship models, skins, riding position and flight controls, the hull assembly check and messages, bullet tracers, P90/MP5 models, sounds and tooltips, the SGC armour look and armour layer, the DHD screen with four address buttons, the Dakara sky and terrain, and the new advancement icons were **not seen in game**.
- No player joined the test server. Assembling ships from hull and cores, boarding, flying, leaving and re-boarding, shooting mobs and blocks with the P90 and MP5, wearing and repairing SGC armour, dialling Dakara, walking through and landing in Dakara, `/chevron tp dakara`, and crafting the new recipes were **not exercised** in play.
- Earlier features (gates, worlds, machines, Jaffa/Goa'uld, staff weapon, Zat, devices) were **not re-tested in a client** in this phase.

### Try it on a PC
1. Install NeoForge 21.1.269 for Minecraft 1.21.1, start its profile once, then put `chevron-0.5.0.jar` in `mods`.
2. Start the game with Java 21. Open **Mods** to check for Chevron 0.5.0, then open the **Chevron** creative tab.
3. Place a Stargate and DHD within six blocks on flat ground, open the DHD and press **Dakara**, then **Dial**. Check that the fourth button fits, walk through, and check the Dakara sandstone floor and return DHD. Press **Overworld** and **Dial** to come home. Try `/chevron tp dakara` as a fallback.
4. Put a Death Glider Core in the middle of at least 10 Ship Hull blocks inside a 3x2x5 box and right-click the core. Check the spawned ship, that you board it, and the W/S/A/D and Shift controls. Leave and right-click the ship to board again. Try the Al'kesh (24 hull, 5x4x7) and Ha'tak (48 hull, 7x6x9) the same way.
5. Shoot a mob with the P90 and MP5. Check the tracer, the sound, the damage tooltip, the fire rate and the impact smoke on blocks.
6. Craft and wear the SGC armour pieces. Check the look, the armour bar and trinium repair. Try the new recipes.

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
