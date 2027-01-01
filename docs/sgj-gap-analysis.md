# Stargate Journey evaluation and Chevron gap analysis

Date: 2027-01-01
Chevron baseline: `main` at v0.18.0 (`5b61f45`, repo `dirtymangotini-byte/stargate-mod`)
Stargate Journey reference: docs site <https://povstalec.github.io/StargateJourney/>, repo `Povstalec/StargateJourney` (`main`, 0.6.x line), CurseForge and Modrinth pages.

This report is for planning only. It does not change any game code.

**Licence rule:** Stargate Journey is CC-BY-NC-SA-4.0. Chevron does not copy code, models, textures, sounds or data files from Stargate Journey or any other Stargate mod. This report uses Stargate Journey for ideas and feature comparison only. Everything Chevron builds from it must be original code and original or properly licensed art and sound.

**Scope note:** Chevron's planet discovery system (random addresses dial generated worlds with civ, era and biome; show worlds have hardcoded TV addresses and start unknown) is already designed. It is excluded from the gap list below. Where a gap touches addresses, the text says what is left after that design.

---

## 1. Method and sources

### 1.1 Stargate Journey documentation pages read

The full documentation tree was crawled from the site index (98 pages fetched). Pages with real content:

- Overview / home, What's that Stargate thing anyway?, FAQ, Troubleshooting
- Survival Guide: Finding a Stargate, Dialing, Finding addresses, Naquadah, End game
- Stargate Technology: Stargate, Stargate Network, Galaxy, Solar System, DHD, Iris, Interface, Crystals, Stargate variant crystals, Stargate upgrade crystals, Energy Target, Transceiver & GDO, Antic (ATA) Gene, Universe Stargate Chevron
- Blocks: index, Technological Blocks, Ores, Building Blocks, Cartouche, Symbol Block, Archeology Table, Golden Idol
- Items: index, Functional Items (child pages are empty stubs)
- Structures: index, Stargates, Goa'uld temples (child pages are heading stubs)
- Commands, Datapacks: index, Address Region, Galaxy, Space Location, Randomizable Address, Stargate Variant, and the older "outdated" datapack guide (Space Location, Address Region, Galaxy, Symbols, Symbol sets, Point of Origin, Solar System, Stargate pedestal generation)
- ComputerCraft: Events, Interface, Transceiver, Ring Transporter Interface (function list is a stub)
- Modpacks: All the Mods 9, Stargate Re-Leveled
- Others: Sparse Structures, Structure Essentials

Pages that exist but have **no written content** (empty or only a heading): Configuration (client, common, for servers), Dimensions (Abydos, Athos, Chulak, Cavum Tenebrae, Glacio, Lantea, Rima, Unitas, vanilla pages), Items (Naquadah, Weapons, Armor, and every Functional Item child), all Technological Block child pages, Structures child pages, prerequisite datapack stub pages (Address Table, Point of Origin, Point of Origin Table, Symbol Set, Symbol Table, Symbols), and Ring Transporter Interface functions. For those subjects this report relies on the GitHub repo (source, registries, lang file), the CurseForge/Modrinth descriptions, and the GitHub wiki index. Where the repo and the docs disagree (for example Andromeda Stargate exists in the repo and lang file but is missing from the docs block list), the report says so.

### 1.2 Stargate Journey repo and store facts

- 5,247 files in `src/main`. 294 block names and 128 item names in `en_us.json`; 80 advancements; 17 biomes; 7 galaxies and 12 solar systems named in lang; dozens of structures (buried gate, Beta gate, pedestals, Abydos and great pyramids, Nether temple, Goa'uld temples, Lantean outpost, Destiny gate room, End pedestals).
- Supported game versions: 1.18.2, 1.19.2–1.19.4, 1.20.1 and 1.21.1; Forge and NeoForge; no Fabric build.
- Licence: CC-BY-NC-SA-4.0 on Modrinth, "Custom License" label on CurseForge; repo has `LICENSE.txt` and `CREDITS.txt`.
- Release line at the time of review: 0.6.x (0.6.56 listed). The mod says it is still in development and some content is creative-only or unfinished.
- Official compatibility: CC:Tweaked, Ad Astra, Stellar View, Stellaris, JEI, the Common Stargates datapack, Sparse Structures, Structure Essentials (the last two as known conflicts that need config workarounds). Used by the ATM9 and Stargate Re-Leveled modpacks.

---

## 2. What Stargate Journey is

Stargate Journey is a survival exploration and technology mod. Its core idea is the opposite of a crafting-table gate: Stargates are ancient machines you **find** in the world, learn to use, and only build yourself at the end of the tech tree. The Stargate network is a first-class system of galaxies, solar systems (address regions), dimensions (space locations), symbols and points of origin, and nearly all of it is data-driven.

### 2.1 Stargate and dialing

- **Stargate types:** Classic (gen 0, 38 symbols, rotates), Universe (gen 1, 35 symbols, whole gate rotates), Milky Way (gen 2, 38 symbols, inner ring rotates), Tollan (gen 2, no physical symbols, no moving parts, cannot use redstone or rotation dialing, cannot take an iris), Pegasus (gen 3, digital, 36 symbols, no moving parts, no redstone, re-picks galaxy symbols on placement), Andromeda (present in the repo and lang file, absent from the docs block list).
- **Building a gate:** place 1 Classic Stargate Base Block, 9 Classic Stargate Chevron Blocks and 14 Classic Stargate Ring Blocks, then right-click the base block with an empty hand. The Classic gate can be upgraded once to another type with an upgrade crystal. A variant crystal changes only the look and sound.
- **Dialing methods:** DHD; redstone on the gate (Classic, Universe, Milky Way only: signal 1–6 rotates anticlockwise, 7–14 clockwise, 15 opens chevron, 15→0 closes it); ComputerCraft through an interface (rotate or direct-engage). Pegasus and Tollan cannot be dialed by redstone or rotation.
- **Address rules:** 7-chevron = solar system in the current galaxy; 8-chevron = solar system in another galaxy; 9-chevron = one specific gate, unique and fixed. The Point of Origin is symbol 0 and ends every address. PoO is a separate button on the DHD.
- **Network rules:** Preferred Stargate selection (has DHD, then newer generation, then most used). Network restrictions (gate belongs to generation network 0–3; a control crystal can restrict connections to matching networks). Symbol remapping (large control crystal in the DHD maps missing symbols, e.g. symbol 38 onto Universe's 35-symbol ring). Address whitelist and blacklist per gate. Same-solar-system dialing needs a 9-chevron address (allowed by default). 8-chevron in the same galaxy is rejected by default. One-way travel by default (config). Max connection time 228 s by default. Optional connection energy costs (disabled by default): 50,000 FE system-wide, 100,000 FE interstellar, 100,000,000,000 FE intergalactic. Stargate capacity is 1 TFE.
- **Feedback system:** around 40 numbered feedback codes and descriptions printed by PDA, shown on the DHD, returned to computers and readable on the gate (incomplete address, symbol already encoded, out of bounds, target obstructed, self obstructed, not enough power, already connected, no stargates, restricted, whitelisted/blacklisted, exceeded connection time, wrong side, and more).
- **Kawoosh:** the unstable burst destroys blocks and kills entities within 7 blocks in front of the gate.
- **Visuals and sound:** animated event horizon, unstable horizon, kawoosh, strudel, disconnect animation, per-chevron sounds, rotation sounds, wormhole loop and fail sounds. The whole look and sound set is a datapack (variant) plus resource pack pair. Built-in variants include Movie, Promo, SG-1 and Atlantis.
- **Natural generation:** buried Alpha gate in the Overworld with a seal and Abydos cartouche; Beta gate in a cave; one gate in the Nether, The End and Glacio (obstructed); gates in all Stargate Journey dimensions; many pedestal styles by biome (stone, sandstone, red sandstone, deepslate, jungle vines, mushroom, snow, Chulak); pedestals can be datapacked into any dimension. Extra gates need the Common Stargates datapack or a custom datapack.

### 2.2 DHD

- DHD types: Classic, Milky Way, Pegasus, Universe, Andromeda, Crystal DHD. Generates with each gate except the End gate.
- Top face opens the symbol screen; Shift shows numbers (client config `dhd_symbols_numbers`); center button encodes the PoO.
- Side face (or Shift + top with empty hand) opens a crystal inventory: a crystal slot and a power-source slot. Crystals change range, transfer rate, energy target, protocols, networks, etc. A large control crystal enables advanced protocols and the gate auto-closes 10 seconds after the last traveler.
- Power: internal buffer pushes FE to the connected gate up to an Energy Target. Powered by FE cable or by an item in the power slot: Fusion Core (default in generated DHDs, no fuel, wears out), Naquadah Generator Core (needs Naquadah Fuel Rod), Naquadah Power Cell, or a creative ZPM. A DHD without a communication crystal reaches a gate within 16 blocks.

### 2.3 Iris, GDO, transceiver

- Iris is an **item** crafted from a Stargate Shielding Ring (4 iron + 4 redstone) plus a material: copper, iron, gold, diamond, netherite, naquadah, naquadah-copper, naquadah-iron, trinium, bronze, steel. Right-click a gate to install. One iris per gate; remove only by breaking the gate; not on Tollan.
- Iris is controlled by a Stargate Interface in iris mode with redstone signal strength: 1–7 closes, 8–15 opens, 0 holds; 0–15 also reports openness. The docs include full redstone circuits for auto-close on incoming, auto-open on outgoing, auto-open when idle, and manual override.
- GDO + Transceiver send an IDC on a frequency through an active wormhole. Right-click with the GDO checks the other side's iris state. The transceiver raises a redstone signal through a comparator on a correct IDC, raises a ComputerCraft event, and can also transmit.

### 2.4 Interface and ComputerCraft

- Three interface blocks: Basic, Crystal, Advanced Crystal. Must face the gate and touch it; gets FE from any side; has a settable Energy Target; can be read/written by redstone comparators through any side or even through a block.
- Redstone modes (Shift + right-click): Default, Segment (5/10/15 by third of the ring), Rotation (signal by symbol position), Chevron (0–9 for locked chevrons), Wormhole (0 idle, 7 incoming, 15 outgoing), Iris (signal = openness; input below 8 closes, 8+ opens), Shielding (advanced only, reserved for a future shield, no current use).
- ComputerCraft: interfaces are peripherals; events for chevron engaged, incoming connection, incoming/outgoing wormhole, disconnected, reset, deconstructing/reconstructing entity, and stargate message received. Full function set for rotation, chevrons, address, feedback, energy, network, whitelist/blacklist, PoO, symbols. Transceiver is a separate peripheral with frequency and IDC functions and a transmission event. Ring transporter interface exists (functions page empty).

### 2.5 Crystals and naquadah processing

- Naquadah chain: raw naquadah, pure naquadah (rare drop, Fortune boosts), naquadah-copper and naquadah-iron mixtures and alloys, weapons-grade naquadah (blast furnace), refined naquadah, liquid naquadah and heavy liquid naquadah (fluid), nuggets, rods, blocks, plus Naquadria Ore and Trinium Ore (normal, deepslate, Nether variants).
- Machines: Naquadah Liquidizer and Heavy Naquadah Liquidizer, Crystallizer and Advanced Crystallizer (every recipe uses 200 mb liquid naquadah or heavy liquid naquadah), Naquadah Generator Mark I and Mark II, Naquadah Reactor, cables, Small Naquadah Battery, Naquadah Power Cell, ZPM Holder, ZPM Hub, ZPM Plug, ZPM Port, Ancient Gene Detector, Transport Rings (Ancient and Goa'uld) with Ring Panel and Goa'uld Ring Remote.
- Crystals: crystal base, advanced crystal base, crystal adapter, control and large control, materialization, energy, transfer, communication, memory, plus an Advanced version of each; Stargate Upgrade Crystal and Stargate Variant Crystal.
- Energy items: Fusion Core, Naquadah Generator Core, Liquid Naquadah Reactor Core, Naquadah Fuel Rod. ZPM (creative only, 10,000,000,000,000 FE stated in FAQ) and personal shield emitter / hand device / gene detector are partly unimplemented or unobtainable in survival.
- Other items: gravers (wood to trinium), symbol paper, archeologist notebook, PDA, pocket crystal computer, Schrodinger's Map, Charcoal Stick, Vial, Syringe, Auto-Dialer, Call Forwarding Device, GDO, irises, armor (naquadah, trinium, Jaffa, System Lord, plus Jackal, Falcon, Anubis and Horus helmets), tools (naquadah and trinium), Ma'Tok staff weapon, Jaffa staff head, Trinium Arrow, foods (Goa'uld, Jaffa burger, Jaffa cake), spawn egg for Goa'uld.

### 2.6 Blocks, archaeology and structures

- Building families: naquadah, cut/polished/chiseled/smooth naquadah, naquadah-copper and naquadah-iron (with weathering and waxed copper-style oxidation stages), trinium, pillars, stairs, slabs, lamps; sandstone with hieroglyphs/lapis/gold, sandstone switch (hidden lever), sandstone and stone symbol blocks, cartouches (double block, engrave an address, click to copy in chat), Fire Pit, Budding Unity / Unity Cluster / Unity buds, Golden Idol, Archeology Table.
- Archeologist villager: workstation is the Archeology Table; sells an Archeologist's Map (Goa'uld temple) at Novice and the Map to Chappa'ai (buried Stargate) at Master; buys Golden Idol; full trade table documented.
- Structures: buried Alpha gate with seal and cartouche, Beta gate in ice/cave, pedestals in several styles, Goa'uld temples (badlands ziggurat, abandoned desert pyramid, jungle pyramid) with a Golden Idol and Transport Rings connected to six other temples, Abydos cartouche rock formations (five addresses each: Earth, Ra's worlds, vanilla/mod worlds) and Chulak cartouche circles, Abydos pyramid, great pyramid, Nether temple, Lantean ocean outpost, Pegasus gate, Destiny gate room, End universe pedestals.

### 2.7 Dimensions and world generation

- Nine own dimensions in the repo: Abydos, Chulak, Rima, Unitas, Cavum Tenebrae, Lantea, Athos, Tollan, Destiny. Vanilla Overworld, Nether and End are in the network. Ad Astra dimensions (Earth orbit/Moon/Mars/Mercury/Venus and Glacio) are mapped into the Terra solar system / Glacio.
- 17 biomes (Abydos desert/oasis/spires, Chulak forest/plains, Rima cracks/shattered plains, Unitas desert, Athos forest, Cavum Tenebrae shattered crust, Lantea deep ocean, Destiny, Tollan wasteland/volcanic mountains/basalt deltas, two generic Milky Way biomes).
- Custom noise settings per dimension, custom sky renderer with per-dimension sky config (also Stellar View compatibility), naquadah spires on Abydos, trinium ore, naquadria, lava, rock features.
- Survival loop: find Gate (villager map) → dial Abydos → mine naquadah → read cartouches → find more addresses → process naquadah into liquid → make crystals → build Classic Stargate → upgrade with crystals. The FAQ says 8-chevron addresses cannot currently be found in survival, so other galaxies are command-only for now.

### 2.8 Commands and config

- Commands: `/sgjourney stargateNetwork address <dimension>`, `extragalacticAddress <dimension>`, `getAllStargates <dimension>`, `dial <gate> <address>`, `disconnect <gate>`, `version`, `forceStellarUpdate`, `settings get` and `settings ... set` (randomizeAddresses, generateRandomSolarSystems, randomAddressFromSeed, primaryStargatePriority); `/sgjourney ringsNetwork getAllRings <dimension>`; protected block set/unset. Most need permission level 2.
- Config classes in the repo: Common (Stargate, Generation, DHD, Iris, Crystal, NaquadahGenerator, Permission, Interface, Cable, Genetic), Client (DHD, Sky, Stargate). Documented examples: `dhd_symbols_numbers`, `unique_symbols`, `enable_address_choice`, gate generation center chunk offsets and bounds, `common_stargate_generation`, two-way travel (off by default), connection energy cost (off by default), address randomisation from seed, max connection time, system-wide connection allowed, and a config GUI.

### 2.9 Datapacks

- Registry-style JSON for `galaxy`, `address_region` (solar system), `space_location` (one per dimension, path must match the dimension), `point_of_origin`, `symbols`, `symbol_set`, address tables, point-of-origin tables, and `stargate_variant` (data side) with a matching resource-pack visual definition.
- Addresses can be fixed or marked `randomizable`. Common Stargates datapack adds unlimited gate structures. Stellar update rebuilds the network (also done by deleting `sgjourney-stargate_network.dat` or `/sgjourney stargateNetwork forceStellarUpdate`).
- Stargate variant resource definition covers full model, chevron, event horizon (front/back, rows, columns, frames, colour), unstable horizon, kawoosh, strudel, disconnect animation and timings, symbol colours per state, chevron and wormhole sounds, fail sound, rotation sounds.

### 2.10 What Stargate Journey does not have

- No ships or vehicles of any kind. No P90, MP5, Zat'nik'tel, Stargate SG-1 SGC gear, grenades, scopes or suppressors.
- No Wraith, Replicators, Ori Priors, Tok'ra, Asgard, System Lord or First Prime entities (only armor sets). Entities are Goa'uld, Human, Jaffa, Unas, Abydos Lizard, Mastadge plus projectiles.
- No MALP or remote rover. No city shield block, no Atlantis building set, no power relay, no reactor heat model, no gate ownership/lockdown/log system, no field manual, no JEI info pages (JEI recipes only).
- Many late features are unfinished: ATA gene is only a random join roll, ZPM and several items are creative-only, shielding mode has no shield, the docs say 8-chevron survival progression and ring redstone are not done yet.

---

## 3. Chevron at v0.18.0 (factual baseline)

From README.md, CHANGELOG.md, TESTING.md and the source tree (123 Java files; 38 blocks, 80 items, 13 entities, 71 recipe results, 372 JSON files; 28 advancement files):

- **Gates:** one-block Stargate and Pegasus Stargate items, crafted from recipes. 7-, 8- and 9-symbol addresses with 39 symbols. Known addresses: Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala (8 symbols), Celestis, Destiny (9 symbols) and Overworld. Unknown valid 7/8-symbol addresses hash to one of the eight gate worlds; data packs can add addresses (`data/<ns>/chevron/gate_address/*.json`). 9-symbol dial needs a ZPM with at least 10% charge and uses 10%.
- **Gate behaviour:** states IDLE/DIALING/INCOMING/OPENING/ACTIVE, 10-tick start, 25 ticks per chevron, 30-tick kawoosh (visual only, no block destruction), active ripple, ambient particles, incoming warning sound/colour, shutdown warning and sound. Gate stays open 30 s (`gateOpenSeconds`, 0 = never). Travel works both ways with no one-way setting. Destination gate must be loaded and active (known bug: unloaded destination stays in DIALING; 2 client tests fail because of it). Gates remember owner, allowed players, lockdown and a gate log; locked gates block dial/travel and protect the 8-block room from block breaking. DHD has Close, Recent history and access buttons. Comparator output 0/3/5/6/10/15.
- **DHD and dialing:** single DHD block. DHD screen with 39 glyph buttons, nine slots, ten fixed address buttons, name-box access row, Recent and Close. No crystal inventory, no power source, no FE requirement, no DHD variants, no range rule. Dialing Computer block (FE buffer, stored address, redstone dials for 500 FE, signal loss closes, comparator). Address Book item opens the same dial screen. No ComputerCraft or interface blocks; no `/sgjourney`-style network API.
- **Iris:** part of the gate state, toggled by right-clicking the gate, `/chevron iris`, or an Iris Control console (FE buffer, 1,000 FE per move, redstone closes/opens). No iris items, no material tiers, no partial openness, no GDO/transceiver, no external redstone signal-strength control, no circuits.
- **Worlds:** nine own dimensions (Abydos, Chulak, Dakara, Cimmeria, Langara, Lantea, Othala, Celestis, Destiny), each with one biome and overworld-style noise terrain plus a landmark (ruin/hall/temple/tower/corridor) with a loot chest (`chevron:chests/landmark`: ingots, crystals, refined naquadah, Address Notes). No Overworld/Nether/End gates generated; no structures or templates; no bespoke terrain shapes, custom skies (Destiny has a dark sky) or dimension-specific noise settings. No custom dimension list beyond those nine.
- **Mobs:** Jaffa, First Prime, System Lord, Tok'ra (healer), Replicator (splits), Wraith (heals on hit), Wraith Queen (rage), Asgard (passive, blinds and beams), Ori Prior, MALP rover (new remote control item with scan/move) plus hostile ship AI. Faction combat behaviour and natural spawns in gate worlds. Spawn eggs for each mob. No humans, Unas, Abydos lizard, Mastadge or Goa'uld entities; no villager or trading.
- **Weapons and gear:** P90 and MP5 (magazines, AP magazines, scope, suppressor, held-gun arm pose), Grenade, Staff Weapon (plasma bolt + ignite), Zat (stun → slow → disintegrate), Ribbon Device and Healing Device, Asgard Beaming Device, SGC armor (full-set bonus), SGC wall/floor/light/blast door, Atlantis wall/floor/light and City Shield Core. No Zat-like third hit in SJ, no tools/armor tiers beyond SGC kit, no gravers.
- **Ships:** seven buildable ships (Death Glider, Al'kesh, Ha'tak, Puddle Jumper gate-capable, Wraith Dart, Hive Ship, Daedalus), hull, shields, crash damage, repair with Ship Hull, seats, cargo, ship weapons, engine/shield/smoke particles and sounds, hostile ships, `/chevron ship recall|repair|enemy`.
- **Machines and power:** Naquadah Generator (40 FE/t, fuel items, buffer, ZPM charging), Naquadah Reactor 3x3 multiblock (400 FE/t, heat and overheat, ZPM charging), Power Relay (buffer, push, pair link within 16 blocks, ZPM charging), Transport Rings platform (5,000 FE per jump), Iris Control, City Shield Core (raise 10,000 FE + 100 FE/s, blocks projectiles), Dialing Computer. ZPM item with FE capability so other mods can charge it. FE capability on machines for cross-mod cables; tested both ways with Powah 6.2.10. No cables of its own, no machines for liquid naquadah or crystals, no battery items, no ZPM hub/port/plug.
- **Recipes, loot and progression:** 71 recipe results covering all items/blocks including Refined Naquadah gate; 28 advancements forming a path from Field Guide to Atlantis; landmark loot; vanilla data-driven recipes, loot, advancements, spawn rules and biomes. No smelting/blasting chains for naquadah-copper/iron alloys, no liquid naquadah fluid, no crystal growing.
- **Commands:** `/chevron dial <address>`, `close`, `iris`, `tp <world>`, `gate allow|remove|lockdown|info|list|log`, `fe`, `zpm`, `rig`, `rig_model`, `selftest`, `ship recall|repair|enemy <kind>`. No operator command to query network addresses or rebuild the network, no dimension-address lookup, no ring listing.
- **Config:** one common config with 30 values (generator, reactor, ZPM FE ratio, rings, iris, shield, gate open time, ship hull/crash/shield, reactor heat, relay capacity/transfer, computer dial cost). In-game NeoForge config screen. No client config beyond keybinds.
- **Datapacks / add-ons:** only custom gate addresses. JEI info pages, optional Jade/WTHIT and EMI plugins (compile-only, not bundled). No network/galaxy/address-region/symbol/variant data packs, no ComputerCraft, no Ad Astra or Stellar View integration, no Common Stargates support.
- **Testing and docs:** 30 headless checks (31 with Powah), `/chevron selftest` 5 live checks, a 161-check client suite under Xvfb (159 pass, 2 fail from the destination-chunk bug), 44 screenshots, a website, gallery, TESTING.md and a detailed CHANGELOG. No human playthrough yet.

---

## 4. Side-by-side comparison

| Area | Stargate Journey | Chevron v0.18.0 | Verdict |
| --- | --- | --- | --- |
| Gate types | Classic, Universe, Milky Way, Tollan, Pegasus, Andromeda (repo) | Milky Way-style Stargate, Pegasus Stargate | Chevron lacks 4–5 types |
| Gate construction | 24-block multiblock, forms by hand, upgrade crystals | Crafted single item | Chevron simpler |
| Variant system | Data+resource pack variants, variant crystals, Movie/Promo/SG-1/Atlantis | None | Gap |
| Address model | Galaxies, solar systems/regions, 7/8/9 chevron, unique gate 9-chevron, PoO 0, symbol sets, unique symbols, remapping | 39 symbols, 10 fixed addresses, unknown 7/8 hash to 8 worlds, 9-symbol ZPM rule, PoO implied | Gap (discovery system already designed separately) |
| Dialing inputs | DHD, redstone gate dialing, CC interface | DHD, Dialing Computer redstone, commands | Chevron lacks redstone-on-gate and computers |
| Network rules | Preferred gate, restrictions, feedback codes, one-way default, 228 s, connection energy costs, chunk loading, stellar update | Basic two-way link, 30 s, few error messages, known destination-chunk bug | Gap (and a bug) |
| DHD | 6 variants, crystal inventory, power slot, Energy Target, advanced protocols, 16-block range, number/symbol toggle | 1 variant, no inventory or power, fixed range/screen | Gap |
| Iris | 11 item irises, signal-strength control, partial open, GDO/transceiver IDC | One toggle iris per gate + FE console + redstone | Gap |
| Automation | 3 interfaces with 6 redstone modes, CC API/events, whitelist/blacklist, transceiver peripheral | Dialing Computer redstone, comparator outputs, FE | Gap |
| Crystals / naquadah chain | Liquid naquadah, liquidizers, 2 crystallizers, 8 core crystals + 8 advanced, upgrade/variant crystals, alloy chain | Crystal and Control Crystal items, Refined Naquadah only | Gap |
| Power machines | Generator I/II, Reactor, cables, batteries, ZPM hub/plug/port, fuel rods, energy items | Generator, 3x3 reactor with heat, relay, ZPM, FE capability | Mixed: Chevron has relay/heat; SJ has much wider chain |
| Transport rings | Ancient/Goa'uld, ring panel, ring remote, CC | One platform, FE cost | Minor gap |
| Mobs | Goa'uld, Human, Jaffa, Unas, Abydos Lizard, Mastadge, projectiles | 10 factions + MALP, with rich AI | Chevron ahead |
| Weapons / armor | Ma'Tok staff, trinium arrow, naquadah/trinium tools, 8 armor sets/helmets, hand device | P90, MP5, Zat, grenade, scope/suppressor, Staff bolt, devices, SGC armor | Chevron ahead (different kit) |
| Ships | None | 7 ships with shields, weapons, cargo | Chevron leads a whole category |
| World gen | 9 dimensions, bespoke noise/biomes/skies, many structures, generated gates, temples, cartouches | 9 dimensions, generic noise, 1 biome each, 1 landmark each, no generated gates or structures | Gap (largest world-building gap) |
| Survival start | Find gate, archaeologist villager, cartouche addresses, naquadah to gate | Craft gate + DHD, fixed address list, Address Notes | Gap |
| Commands | Full network query/dial/disconnect/version/settings/rings commands | Gate control, ship, admin, selftest | Partial gap |
| Config | Broad common + client configs, config GUI | 30 common values, config screen | Partial gap |
| Datapacks | Galaxies, regions, space locations, symbols, POO, tables, variants, Common Stargates | Gate addresses only | Gap |
| Compat | CC, Ad Astra, Stellar View, Stellaris, Common Stargates | JEI, Jade, EMI, FE/Powah | Mixed |
| Testing | No comparable public automated suite | 30 headless + 31 cross-mod + 161 client checks | Chevron ahead |
| Licence | CC-BY-NC-SA-4.0 | MIT | Different; do not copy |

---

## 5. Gap analysis, ranked by player value

Size key: **Small** = a focused item or tweak (days), **Medium** = a system touching several classes, assets and data (1–2 weeks), **Large** = new engine-level systems, many assets and screens (multi-week).

Each item says what it is, why players care, the size and what Chevron should do.

### Gap 1 — Stargate network and address rules (Large) — value: very high

**What:** SJ has a real network: galaxies (Milky Way, Pegasus, …), solar systems/address regions holding one or more dimensions, unique 9-chevron per-gate addresses, preferred gate selection (DHD → newer generation → most used), network restrictions, symbol remapping, address whitelist/blacklist, one-way travel by default, 228 s default connection, optional FE connection costs, ~40 numbered feedback codes, and automatic chunk loading of the destination gate. Chevron has fixed per-world addresses, a two-way wormhole, 30 s open time, a few chat errors, and a known bug where an unloaded destination gate never finishes dialing (`target_abydos_gate_active` and `gate_travel_to_abydos` fail).

**Why it matters:** This is the difference between "walk into a portal" and a Stargate. Different feedback messages tell a player what went wrong (obstructed, wrong galaxy, gate busy, no gate). Preferred-gate rule explains why a second gate is chosen. Destination chunk loading is also the one real bug the test suite found. 7/8/9-chevron use with galaxies gives the dialing screen a reason to matter.

**What to do:** Introduce a small network model (galaxy → address region → space location → registered gates) with a saved network index, preferred-gate scoring, inbound/outbound state, one-way travel option, configurable connection time, an address-filter flag, and a feedback code enum with translated messages. Fix destination chunk loading first (force-load destination during dial and release on close). Keep Chevron's 39-symbol scheme; make 9-symbol addresses per-gate IDs and 7/8-symbol addresses region addresses. This is the base for Gaps 2, 3, 4, 5 and 8.

**Excluded overlap:** Unknown-address → generated world mapping is part of the planet discovery design and is not repeated here.

### Gap 2 — Finding the first gate (world generation + survival start) (Large) — value: very high

**What:** SJ generates buried gates in the Overworld (Alpha with seal and cartouche; Beta in a cave), one gate in the Nether, the End and Glacio, pedestals in every own dimension, plus Goa'uld temples with Golden Idols, transport rings and loot. An Archeologist villager (Archeology Table workstation) sells temple maps and a "Map to Chappa'ai" at Master level. Cartouches on Abydos and Chulak hand out addresses. Gates are found first and crafted only late.

**Why it matters:** Chevron's current loop starts at a crafting table: craft Stargate and DHD, then dial a known list. Players who come for the Stargate fantasy expect to dig up a gate in Egypt/desert, decode a cartouche and be led to Abydos. Finding a gate is the most memorable first hour of the mod. It also gives a use to exploration, maps and villagers. (Chevron's planet discovery design covers *new* random addresses; this gap is about the starting gate and the world structures that lead to it.)

**What to do:** Add buried gate and pedestal structures to the Overworld (and one each to the Nether/End), with a generated gate that registers in the network. Add cartouche blocks with stored address tables, spawned around Abydos and Chulak. Add an Archeologist villager with an Archeology Table and data-driven trades (temple map, Chappa'ai map). Add an overworld Gate worldgen option (on/off) so existing packs can keep crafted gates. Keep Chevron's original textures and structure code.

### Gap 3 — Stargate types, building and variant crystals (Large) — value: high

**What:** SJ has Classic, Universe, Milky Way, Tollan, Pegasus and Andromeda (repo) gates, each with different symbol limits, physical behavior (ring rotation, whole-gate rotation, no moving parts), dialing restrictions (Pegasus/Tollan: no redstone or rotation; Tollan: no iris), a 24-block build structure for the Classic gate, one-time upgrade crystals and look/sound variant crystals. Only visuals and sounds change with variants; variants can be added by datapacks + resource packs. Chevron has a Milky Way-style Stargate and a Pegasus Stargate as two crafted items with no difference in dialing rules, no rotation animation, no upgrade path and no variants.

**Why it matters:** Choosing or earning a gate type is a visible progression goal. The ring rotation is the single most recognizable Stargate animation. "Pegasus gates cannot be dialed with redstone" and "Universe has 35 symbols" are the kind of rules players remember. Variant crystals let builders and modpack authors change the look without new code.

**What to do:** Add gate type as a property of the gate block entity (Milky Way, Pegasus, Classic, Universe, Tollan, and Andromeda if assets allow), with per-type symbol limits, dialing flags (redstone, rotation, iris) and model/render states. Add a Classic gate base/chevron/ring multiblock that forms a gate, then upgrade crystals for the other types, and variant crystals that swap a variant ID (data + resource pack definition). Start with the visual variant (movie chevron locking, SG-1 / Atlantis look, sounds) on the existing Milky Way and Pegasus gates before the multiblock. This can follow Gap 1's type-aware dialing.

### Gap 4 — DHD depth: crystals, power and protocols (Medium–Large) — value: high

**What:** SJ DHDs have a crystal inventory (control, communication, energy, transfer, materialization, memory, advanced versions and a large control crystal), a power-source slot (FE cable, Fusion Core, Naquadah Generator Core with fuel, Naquadah Power Cell, creative ZPM), an Energy Target for how much power to push into the gate, 16-block range without a communication crystal, variants per gate type, number/symbol display toggle, and advanced protocols (large control crystal → auto-close 10 s after the last traveler). Chevron's DHD is a free dialing terminal with no power, no inventory and no upgrades.

**Why it matters:** The DHD is the block players touch most. Crystals make it a progression object: a fresh gate has limited range and basic dialing; finding a communication or control crystal changes what you can do. It also gives a sink for power and a tie-in to the electricity system, and the 10-second auto-close is a quality-of-life rule (the gate does not stay open forever).

**What to do:** Add a DHD inventory menu with crystal slots and a power slot, a DHD buffer that feeds the connected gate up to an Energy Target, and item-based power sources (Fusion Core with durability, fuel-burning generator core, power cell). Add control/communication/energy/transfer crystals with concrete effects (range, transfer rate, target, protocol, network) as a first subset; leave materialization/memory/advanced crystals for later. Add the number/symbol client toggle and a 16-block default link range. DHD variants can follow gate types from Gap 3.

### Gap 5 — Interface blocks and ComputerCraft integration (Large) — value: high

**What:** SJ's Basic, Crystal and Advanced Crystal Interfaces are placed against the gate, take FE, have a settable Energy Target, act as a comparator source, and expose seven redstone modes (Default, Segment, Rotation, Chevron, Wormhole, Iris, Shielding). With CC:Tweaked they are full peripherals with events (chevron engaged, incoming/outgoing wormhole, disconnect, reset, entity de/reconstruct, message) and functions for dialing, feedback, energy, symbols, PoOs, networks, whitelists and blacklists. A Transceiver is a separate CC peripheral. Chevron has only comparator outputs on the gate/DHD/Dialing Computer and no computer API.

**Why it matters:** For technical players and modpack authors, computer control is the centrepiece of SJ automation: auto-dialers, iris circuits, status panels, remote control rooms. Redstone modes also make the gate a redstone component (chevron count, incoming/outgoing, rotation position) that works without computers. Chevron's comparator output is a small subset of that. A CC bridge also brings a large built-in audience and a reason for servers to install Chevron.

**What to do:** Add an interface block family (start with Basic + Crystal) that faces the gate, holds FE, has an Energy Target, and exposes the mode set via Shift + right-click, with comparator signal per mode. Implement the Redstone side first (it is cheap and self-contained), then add the CC:Tweaked peripheral API and events as an optional compile-only integration (same pattern as the JEI/Jade/EMI plugins), with a small documented Lua example. Add whitelist/blacklist to the gate and expose it through the interface. Add the Transceiver block later with the GDO work in Gap 6.

### Gap 6 — Iris depth, GDO and transceiver (Medium) — value: high

**What:** SJ irises are craftable items in 11 materials that install onto a gate; control is progressive (signal 1–7 closes, 8–15 opens, 0 holds) with partial openness reported, and the GDO + Transceiver let a traveler send an IDC through an active wormhole to open the iris on the far side. The docs give full redstone circuits and an in-game structure file. Chevron's iris is a single toggle on the gate state, controlled by right-click, command, or an FE console; there is no iris item, no material, no remote opening and no "I am friendly" signal.

**Why it matters:** In-between mounting an iris and letting friends through is the classic Stargate dilemma: an iris that cannot be opened from the other side locks out your own team. A GDO is the iconic solution, and a transceiver + comparator makes automatic "open for correct code" airlocks work. Material tiers also give an upgrade path (a trinium iris feels earned). Chevron's iris currently has no visual depth and no social rule.

**What to do:** Turn the iris into an item installed by right-clicking a gate (one per gate, removed by breaking the gate), with material tiers that set durability or blast resistance and an iris model by material. Make openness a 0–15 value driven by a redstone signal level on the Iris Control or an interface, and keep the existing console as a simple controller. Add a GDO item (frequency + numeric IDC, right-click checks the far-side iris state) and a Transceiver block (comparator pulse on matching IDC, CC event later). Add an "incoming/outgoing" comparator mode on the Iris Control so players can build auto-closing irises.

### Gap 7 — Naquadah processing chain and crystals (Medium) — value: high

**What:** SJ processes naquadah: liquid naquadah and heavy liquid naquadah fluids, Naquadah Liquidizer and Heavy Liquidizer, Crystallizer and Advanced Crystallizer (200 mb liquid naquadah per recipe), plus pure and weapons-grade naquadah, naquadah-copper and naquadah-iron mixtures/alloys, nuggets and rods. Crystals are crafted in those machines and used for DHDs, interfaces, gate upgrades and variants. Chevron has raw ore → ingot → Refined Naquadah, plus Crystal and Control Crystal items, with no processing machines and no fluid.

**Why it matters:** The naquadah chain is SJ's tech spine: it gives ore a long use, gives machines a reason to exist, and produces the crystals that drive DHDs and interfaces. For Chevron it would turn two item types (Crystal, Control Crystal) into a whole progression ladder and give the Naquadah Generator/Reactor a use beyond FE. It also makes gate building feel like engineering rather than a recipe.

**What to do:** Add liquid naquadah and heavy liquid naquadah fluids with buckets, a Naquadah Liquidizer and a Crystallizer (one tier each first), and recipes for the crystal types introduced in Gaps 4–6 (control, communication, energy, transfer, plus advanced and upgrade/variant crystals). Add naquadah-copper and naquadah-iron mixtures/alloys and pure/weapons-grade naquadah as optional steps with uses in gate and crystal recipes. Keep Chevron's existing smelting and Refined Naquadah recipes working.

### Gap 8 — Symbols, points of origin, cartouches and datapack address data (Large) — value: high

**What:** SJ has per-galaxy symbol sets, optional unique symbols per solar system, 58 points of origin, symbol and cartouche blocks, graver tools, and a complete datapack surface: galaxy, address_region, space_location, point_of_origin, symbols, symbol_set, address tables, randomizable addresses, stargate variants. The network rebuilds with a stellar update; commands query the address of any dimension; the Common Stargates datapack changes gate density. Chevron has 39 hardcoded glyphs, one glyph set, hardcoded points of origin, and one datapack file type (`chevron/gate_address`) that maps symbol arrays to a dimension.

**Why it matters:** Modpack authors and custom-world servers are a large part of the Stargate audience. They want to map their own dimensions (Twilight Forest, Ad Astra, Create worlds) into galaxies and address regions without code. For players, symbol sets make Milky Way and Pegasus gates look different, cartouches and symbol blocks make ruins readable, and a dimension-address command helps server owners. The Common Stargates datapack changes the world from "one gate" to "many gates", which many players prefer.

**What to do:** Generalise the address datapack: `chevron/galaxy/*.json`, `chevron/address_region/*.json` (dimensions, 7-chevron and 8-chevron addresses, PoO, symbol set), `chevron/symbols/*.json` (texture, size), `chevron/point_of_origin/*.json`, `chevron/galaxy_address_table/*.json` for cartouches/loot. Make the existing hardcoded addresses data files in the mod. Add symbol set and PoO selection per galaxy/region, optional unique symbols, and a `/chevron network address <dimension>` / `extragalacticAddress` / `forceStellarUpdate` command group. Add cartouche and symbol blocks (click to copy address) plus a graver tool, and a datapack option for multiple gates per world.

### Gap 9 — World content: dimensions, terrain, skies and large structures (Large) — value: high

**What:** SJ has nine own dimensions (Abydos, Chulak, Rima, Unitas, Cavum Tenebrae, Lantea, Athos, Tollan, Destiny) with 17 biomes, per-dimension noise settings (spires, shattered plains, volcanic mountains, basalt deltas, deep oceans, lava lakes), custom sky rendering and per-dimension client sky settings, plus large structures (Abydos pyramid, great pyramid, Nether temple, Lantean ocean outpost, Goa'uld ziggurats/pyramids, Destiny gate room). Chevron has nine dimensions too but each uses overworld-style noise with one fixed Chevron biome and one small landmark. Chevron's worlds are Dakara, Cimmeria, Langara, Othala and Celestis instead of Rima, Unitas, Cavum Tenebrae, Athos and Tollan (Abydos, Chulak, Lantea and Destiny overlap).

**Why it matters:** The destination is the reward for dialing. Right now Chevron's nine worlds play similarly; different terrain shapes, skies and a real landmark (a pyramid you can walk into, a city platform over the ocean) are what makes a traveler say "let's dial Othala again". Chevron's own dimensions that SJ lacks are a strength to keep; the missing SJ planets are optional but show what a "planet identity" looks like.

**What to do:** Give each existing Chevron world a distinct terrain profile (noise settings or custom placement) and an identity: e.g. Abydos desert with spires and pyramids, Chulak forest with Goa'uld temple, Lantea ocean with a real Atlantis platform + city shield, Destiny with corridors and a darker sky, Celestis with Ori architecture, etc. Add 2–3 large structures built by Chevron with original blocks. Add per-dimension sky colours/fog to client config. Add Rima and Cavum Tenebrae (or equivalents) only if they add a new terrain rule (shattered/black-hole gravity) — otherwise improve the existing nine first. Extend the structure/landmark loot tables to the new structures.

### Gap 10 — Commands, config and operator tools (Small–Medium) — value: medium–high

**What:** SJ exposes `/sgjourney stargateNetwork address|extragalacticAddress|getAllStargates|dial|disconnect|version|forceStellarUpdate|settings`, `/sgjourney ringsNetwork getAllRings`, protected-block commands, and a broad common + client config (one-way travel, connection energy cost, max connection time, address choice for built gates, generation bounds/centre, gate loading, unique symbols, DHD display, sky and visual toggles). Chevron has solid gate/ship/admin commands and a 30-key common config, but no way to query a world's address, list gates in a dimension, rebuild the network, set dialing rules, or tune client visuals.

**Why it matters:** Server owners need these to run events and debug (find a lost gate, rebuild the network after adding a dimension, turn on two-way travel, change gate open time). Players need the address query to use custom worlds. Config options for travel rules let Chevron match SJ's canon feel (one-way default) without hardcoding it.

**What to do:** Add `/chevron network address <dimension>`, `extragalacticAddress`, `list`, `forceStellarUpdate`, `version`; `/chevron rings list`; and `/chevron protected set|unset` if protected blocks are added. Expand the common config with one-way travel, connection energy cost multipliers, max connection time, 8-chevron same-galaxy rule, feature flags for generated gates/pedestals, and random address settings. Add a client config (DHD symbol/number default, gate variant, vortex on/off, sky colours, sound distances) and surface it in the existing config screen.

### Gap 11 — Crystals and crystal machines as a full system (Medium) — value: medium–high

**What:** SJ has crystal bases, adapters, core crystals, advanced crystals, upgrade and variant crystals, made in a Crystallizer/Advanced Crystallizer with liquid naquadah. Chevron has only `crystal` and `control_crystal` items, used as generic ingredients. The crystal system is what connects the DHD, interfaces, gate upgrades and variants.

**Why it matters:** Crystals are the Stargate tech identity: the DHD is a crystal machine, the iris cable is a crystal circuit, upgrading a gate uses a crystal. Without a crystal system, Chevron's crystal item is just another ingot.

**What to do:** Couple this with Gaps 4, 6 and 7: define crystal types (control, communication, energy, transfer, materialization, memory, upgrade, variant, advanced) as data-driven items with tooltip and NBT state, recipe them in the Crystallizer, and give each a concrete effect. Avoid copying SJ's exact names/values where they are SJ-specific; keep Chevron's own flavour and numbers.

### Gap 12 — Transport rings depth (Small–Medium) — value: medium

**What:** SJ has Ancient and Goa'uld ring platforms, a Ring Panel, a Goa'uld Ring Remote, paired-ring linking (six nearby rings from temples), a CC ring interface and a network command. Chevron has one Transport Rings block with an FE teleport cost and a pairing/link sound; the README describes rings jumping for 5,000 FE, but there is no ring panel, remote item, style variant, CC interface or ring listing command.

**Why it matters:** Rings are a fun second travel network, used in temples and ships. A remote and a panel make them usable without re-placing a block, and a Goa'uld style gives the Chulak/Goa'uld content a matching transport.

**What to do:** Add a Ring Panel block (choose destination / activate) and a Ring Remote item that targets a nearby platform, add an Ancient vs Goa'uld visual variant, expose ring linking as data or a paired block, and add `/chevron rings list` and a CC interface later.

### Gap 13 — Mobs and factions from SJ (Small–Medium) — value: medium

**What:** SJ's repo adds Goa'uld (a mob that can inhabit a host), Human, Jaffa, Unas, Abydos Lizard and Mastadge entities, faction data and goals (evacuate host, nearest host/threat, staff attack). Chevron has a much larger and smarter roster (Jaffa, First Prime, System Lord, Tok'ra, Replicator, Wraith, Wraith Queen, Asgard, Ori Prior, MALP) but none of SJ's creatures: no Humans, Unas, Abydos lizards, Mastadges, or Goa'uld as an entity.

**Why it matters:** Planets feel alive with passive creatures and local wildlife. Humans also give friendly villagers/travelers a face, Unas are a classic Abydos threat, and the Goa'uld host mechanic is a distinct enemy type. Chevron's faction AI is ahead, so this is a content add-on, not a rework.

**What to do:** Add a passive Abydos Lizard and Mastadge (original models/textures) to Abydos and other sand worlds, a human villager-like traveler (or use vanilla villagers with trades from Gap 2), and an Unas brute. Consider a Goa'uld symbiote/host mechanic only if it adds clear gameplay; otherwise leave it. Keep the existing Chevron mobs and AI.

### Gap 14 — Stargate crafting, build structure and gate audio/visual fidelity (Medium) — value: medium

**What:** SJ builds a Classic gate from base/chevron/ring blocks, rotates the ring during dialing, plays per-chevron, rotation, kawoosh, wormhole open/idle/close and fail sounds, and defines all visuals in variants. Chevron's gate is one crafted block; dialing locks chevrons with a single sound set, the kawoosh is visual only, and the gate has no ring rotation.

**Why it matters:** Crafting a ring from parts and watching it turn is the "I built a Stargate" moment. Chevron's current gate jumps straight from item to working portal, and its dialing animation is a light/particle change. Sound and motion are the cheapest large improvement to the feel of the mod.

**What to do:** Start with the animation and sound layer on the existing gates (ring rotation tick state, chevron-by-chevron open/close, vortex/strudel with original textures, open/idle/close/fail sounds), then add the Classic gate multiblock and upgrade crystals from Gap 3. Consider a config toggle for a damaging kawoosh (default off for safety on servers) with a clear warning.

### Gap 15 — Datapack and modpack support beyond addresses (Large) — value: medium–high for pack authors

**What:** SJ's datapack surface (galaxies, regions, space locations, symbols, PoOs, address tables, variants), Common Stargates support, Ad Astra mapping, Stellar View/Stellaris compatibility, JEI and structure-mod notes. Chevron has `chevron/gate_address` only, plus optional JEI/Jade/EMI info pages.

**Why it matters:** A mod's long life comes from modpacks. Creating a new galaxy or mapping an existing mod's dimensions should not need Java. This gap overlaps Gap 8 (address data) and Gap 10 (config); what is unique here is the **space location / galaxy** layer for other mods' dimensions, the Common Stargates-style "many gates" option, and Ad Astra/Stellar View compatibility.

**What to do:** Once Gap 8's data schema exists, add `in_stargate_network`, `parent_gravity`, sky/ambient overrides, and `generate_in_address_tables` fields; ship small example datapacks in `docs/` (not copied from SJ). Add an Ad Astra dimension mapping if the mod is installed (optional integration, no hard dependency), and a "many gates" worldgen option. Stellar View/Stellaris can wait until custom skies exist.

### Smaller gaps (bundle into nearby work)

- **Protected blocks** (SJ lets operators mark blocks as protected in-world, permission-checked): Small. Add if servers ask; Chevron already has gate-room protection.
- **Auto-Dialer, Call Forwarding Device, PDA, Pocket Crystal Computer, Schrodinger's Map, Archeologist Notebook, Symbol Paper, Charcoal Stick, Vials, Syringe, genetic items (ATA gene):** Small each. PDA and Auto-Dialer are the useful ones (PDA prints address/feedback/iris state; Auto-Dialer ties to redstone). Add PDA first after Gaps 1 and 4. SJ's ATA gene is only a random join roll and gene therapy is unimplemented; do not copy an unfinished mechanic. If gene access is wanted, make a complete Ancient-gene perk with a clear source.
- **Naquadah/trinium tools and armor sets, Jaffa/System Lord armor, ceremonial helmets (Jackal/Falcon/Anubis/Horus):** Small–Medium. Chevron has SGC armor only; adding naquadah/trinium gear and Jaffa armor gives a crafting progression and a reward from temples. Use original models.
- **Building block families** (cut/polished/chiseled/smooth naquadah, naquadah-copper and naquadah-iron with oxidation/waxing, trinium stairs/slabs/pillars/lamps, sandstone hieroglyphs, sandstone switch, fire pit, lamps): Medium total, Small per block family. A large part of SJ's 294 blocks is decorative. Add core naquadah/trinium variants first; weathering copper is optional.
- **Unity crystals / budding unity:** Small. Decorative/growing crystal ore; low priority unless a Pegasus resource chain is wanted.
- **Foods (Goa'uld, Jaffa burger, Jaffa cake, cooked Goa'uld), goauld carcass/fossil:** Small, low priority.
- **Archeologist villager and trades, archeology table, golden idol:** Medium. Covered by Gap 2.

---

## 6. What Chevron has that Stargate Journey does not

Chevron should protect and advertise these; they are its identity and its advantage.

1. **Ships**: seven buildable, flyable ships (Death Glider, Al'kesh, Ha'tak, Puddle Jumper, Wraith Dart, Hive Ship, Daedalus) with hull, shields, crash damage, repair, seats, cargo, weapons, engine effects and hostile AI. SJ has no ships at all.
2. **SG-1 firearms and gear**: P90 and MP5 with magazines, AP ammo, scope, suppressor and arm pose; grenades; SGC armor set bonus; SGC and Atlantis building sets; blast door.
3. **Zat'nik'tel** with the three-hit stun/disable/disintegrate combo, staff weapon plasma bolt with ignition, ribbon and healing devices, Asgard beaming device.
4. **Broader enemy roster and AI**: Jaffa, First Prime, System Lord, Tok'ra healer, Replicator splitting, Wraith feeding, Wraith Queen rage, Asgard defence/beam, Ori Prior; all with spawn eggs and world spawns. SJ has no Wraith, Replicator, Ori, Tok'ra, Asgard or System Lord entities.
5. **MALP rover + remote**: mobile camera/scan rover with a control screen (Forward/Back/Turn/Stop/Scan). SJ has no MALP.
6. **Gate ownership and protection**: per-gate owner, allowed list, lockdown, block protection in an 8-block room, gate activity log, `/chevron gate` tools, DHD access row. SJ has network-level permission configs but no per-gate ownership/lockdown/log.
7. **Power systems with depth**: reactor heat/overheat model, Power Relay pairing and balancing, ZPM FE item capability for other mods, cross-mod FE proof with Powah both ways, comparator outputs on gate/DHD/computer. SJ's energy system is broader in items but simpler in heat/relay behaviour.
8. **City Shield Core** that raises over a city area, drains FE, blocks projectiles and damages hostile mobs. SJ's shielding mode is reserved and has no shield.
9. **Field Manual**, Address Book item, Address Notes, Refined Naquadah gating and a clean 28-advancement path. SJ has 80 advancements and a longer tech tree, but Chevron has an in-game manual and a tighter survival curve.
10. **Quality and tests**: 30 headless checks, 31 cross-mod FE checks, a 161-check real-client suite with screenshots, `/chevron selftest`, a detailed TESTING guide, an automated registry/resource audit, and a config screen. SJ has no comparable public test suite.
11. **Custom worlds that SJ lacks**: Dakara, Cimmeria, Langara, Othala and Celestis, each with a landmark and loot. Keep them when adding SJ-style planets.
12. **JEI info pages, optional Jade/WTHIT and EMI plugins**. SJ has JEI recipe support only.
13. **Original assets and MIT licence**: every texture, model and sound is original; the mod is MIT. This is a distribution advantage over CC-BY-NC-SA (no NonCommercial/ShareAlike obligations), as long as no SJ files are ever copied.

Chevron should also fix its **two failing client checks** (destination gate stuck in DIALING when its chunk is unloaded) as part of Gap 1 before any new gate work; it is the highest-visibility correctness bug in the current release.

---

## 7. Licence and copying rules for implementation

- Stargate Journey is **CC-BY-NC-SA-4.0**. Its code, models, textures, sounds, structures (`.nbt`), lang strings and JSON data are under that licence. Chevron must not copy, port or lightly edit any of them.
- Ideas, mechanics, rules and documented behaviours (for example "an iris can be opened by a GDO code", "7 chevrons reach the same galaxy") are not copyrightable and can be reimplemented. All Chevron code must be written fresh in Chevron's own style.
- All text, textures, models, sounds and structure files must be original or come from a compatible source already listed in `CREDITS.md`. If a new library or asset pack is used, add its licence to `CREDITS.md` and `LICENSE`.
- Do not reuse SJ names where they are SJ-specific identifiers (`sgjourney:*`, `povstalec`, its custom crystal names or its structure files). Use Chevron names (`chevron:*`) and Chevron's own values.
- Do not use SJ's docs text verbatim in Chevron's site or Test Guide. Rewrite in Chevron's own words.
- No NonCommercial obligation applies to Chevron because none of SJ's licensed material is used. Still, keep Chevron a non-commercial fan project as stated in README.

---

## 8. Suggested order of work

1. **Fix the destination-chunk bug** (small, immediate).
2. **Gap 1: network and address model** (foundation).
3. **Gap 2: buried gate, cartouches, archaeologist villager** (survival start; can run beside Gap 1).
4. **Gap 4: DHD crystals and power** and **Gap 7: liquid naquadah, liquidizer, crystallizer** (these reinforce each other).
5. **Gap 6: iris items and GDO/transceiver**, then **Gap 5: interfaces and CC**.
6. **Gap 3: gate types, variants and build multiblock**, with **Gap 14** animation/sound polish.
7. **Gap 8/15: datapack schema and space-location layer** (unlocks modpacks).
8. **Gap 9: world identity and large structures**.
9. **Gap 10: commands and config** (do the config pieces as each feature lands).
10. **Gaps 11–13 and small bundle** as content updates.

Each new system should add checks to the single client suite (`ClientSelfTest.java`) and the headless self-test as described in TESTING.md, and the README/CHANGELOG should be updated when the feature lands.

---

## 9. Top ten gaps (by player value)

1. **Stargate network and address rules** — galaxies/regions, 7/8/9-chevron rules, preferred gate, one-way travel, connection time, feedback codes, destination chunk loading fix. (Large)
2. **Finding the first gate** — buried/pedestal gate worldgen, cartouches, archaeologist villager, temples with Golden Idol. (Large)
3. **Stargate types, building and variant crystals** — Classic/Universe/Tollan/Andromeda gates, ring build multiblock, upgrade and look/sound variants. (Large)
4. **DHD depth** — crystal inventory, power slot, Energy Target, 16-block range, advanced protocols auto-close, DHD variants. (Medium–Large)
5. **Interfaces and ComputerCraft** — Basic/Crystal/Advanced interfaces, seven redstone modes, CC peripheral API and events, energy target, whitelist/blacklist. (Large)
6. **Iris depth with GDO and transceiver** — material iris items, signal-strength control and partial open, IDC remote open, automatic circuits. (Medium)
7. **Naquadah processing and crystals** — liquid/heavy liquid naquadah, liquidizers, crystallizer, alloy chain, crystal types that feed DHD/interface/gate upgrades. (Medium)
8. **Symbols, points of origin and datapack address data** — symbol sets, unique symbols, PoO selection, cartouche/symbol blocks, galaxy/region/space-location JSON, stellar update and network commands. (Large)
9. **World identity and large structures** — distinct terrain and skies per world, big original structures (pyramids, temples, city platform), extra planets only where they add a new rule. (Large)
10. **Commands and config breadth** — network address query, gate/ring listing, stellar update, travel-rule options, generation flags, client display/sky config. (Small–Medium)

**Honourable mentions:** transport ring depth, SJ passive mobs, gate build structure and audio/visual fidelity, decorative block families, header items (PDA, Auto-Dialer), naquadah/trinium tools and armour sets.
