# Stargate mods review for Minecraft 1.21.1 NeoForge: feature breakdown and merged gap list

Date: 2027-01-01
Chevron baseline: `main` at v0.18.0 (`5b61f45`, repo `dirtymangotini-byte/stargate-mod`)
Stargate Journey section: kept unchanged in `docs/sgj-gap-analysis.md`; the summary and links are in section 1 below.
Deep-dive files: `docs/stargate-mods-review/just-stargate-mod.md`, `lanteacraft.md`, `lantea-stargates.md`, `stargate-mobs.md`, `stargate-network-sgcraft.md`, `stargate-wellspring.md`.

This report is for planning only. It changes no game code.

**Licence rule:** Every mod below is used for ideas and feature comparison only. Chevron must not copy code, models, textures, sounds, structure files, lang text or data files from any of them. Several mods are All Rights Reserved or non-commercial. All Chevron code and assets must stay original. See the licence table in Part III.

**Scope note:** Chevron's planet discovery system (random addresses dial generated worlds with civ, era and biome; show worlds have hardcoded TV addresses and start unknown) is already designed. It is excluded from the gap list. Where a gap touches addresses, the text says what is left after that design.

## How to read this file

- **Section 1** is the Stargate Journey section: summary, key ideas and a link to the full evaluation in `docs/sgj-gap-analysis.md` (kept unchanged).
- **Per-mod deep dives** live in `docs/stargate-mods-review/`. Each uses the same 11 aspects and says for each one whether Chevron has it (**Present**), lacks it (**Absent**), or has a version that works differently (**Different**), then lists what Chevron should take from that mod.
- **Part III** (below) has the licence table, one merged gap list ranked by player value across all mods (each gap with size and what Chevron should do), a list of what Chevron already leads on, and the top ten gaps.

The doc artifact "Stargate mods review: all 1.21.1 NeoForge Stargate mods and merged gap list" contains this overview, the Stargate Journey summary, all six deep dives and Part III in one readable page. The verbatim Stargate Journey evaluation stays in `docs/sgj-gap-analysis.md` and in the earlier artifact "Stargate Journey evaluation and Chevron gap analysis".

Confidence notes: JSG facts come from the official docs tree (docs.tauridev.eu, 82 pages crawled plus the GitHub org pages), JSG store pages and the public 1.12.2 repo. LanteaCraft facts come from the public repo (`PC-Logix/LanteaCraft`, default branch, files read in September 2026 state) and the README; its README's "not implemented" list is older than parts of its own source, and this is called out where it matters. Lantea: Stargates facts come from the CurseForge page, the 0.8.4.0 changelog and lantea.site. Stargate Mobs facts come from the CurseForge page and the 1.0.11L changelog; third-party catalogue claims are marked unverified because the wiki blocked automated reads and the jar was not opened. SGCraft facts come from its GitHub repo wiki (2.3.x line) and MIT licence file; the 3.0 line is noted where known. Stargate: Wellspring facts come from its Modrinth page.

---

## 1. Stargate Journey — kept Stargate Journey section

- **Licence:** CC-BY-NC-SA-4.0 (Modrinth; custom label on CurseForge).
- **Version reviewed:** v0.6.56 line. **Target:** 1.21.1 NeoForge, 1.20.1 Forge, and older versions.
- **Full section:** the complete Stargate Journey evaluation and gap analysis is kept unchanged in [`docs/sgj-gap-analysis.md`](sgj-gap-analysis.md). It covers method and sources, the full feature audit (gates, address rules, feedback codes, DHD crystals/power, iris/GDO/transceiver, interfaces and ComputerCraft, crystals and naquadah processing, archaeology and structures, nine dimensions, commands/config/datapacks), the Chevron baseline, its 15 ranked gaps with sizes and recommended work, what Chevron leads on, licence rules, suggested order and the Stargate Journey top ten. The same section appears in full in the earlier doc artifact "Stargate Journey evaluation and Chevron gap analysis".

**Stargate Journey in one paragraph:** a survival exploration and technology mod built around a data-driven Stargate network (galaxies, address regions/solar systems, space locations, symbol sets, points of origin). Gates are founded in the world first (buried gate, pedestals, temples) and only built from base/ring/chevron blocks late. It has Classic, Universe, Milky Way, Tollan, Pegasus and Andromeda gates with different symbol limits and dialing rules; DHDs with crystal inventories and item power sources; 7/8/9-chevron rules, preferred gate, one-way option, ~40 feedback codes and a 1 TFE capacity; craftable multi-material irises with redstone signal-strength control; GDO + transceiver IDC; three interface tiers with seven redstone modes and a full ComputerCraft API; liquid naquadah, liquidizers, crystallizers and an alloy chain; crystal growing and a full crystal item family; nine dimensions with 17 biomes, custom skies and large structures; an archaeologist villager and cartouche/notebook archaeology loop; and a large datapack surface for galaxies, regions, symbols, PoOs, address tables and visual variants. It has no ships, no Puddle Jumper, no MALP and no SG-1 firearms; several late features (ZPM, ATA gene, shielding, 8-chevron survival) are unfinished.

**Stargate Journey's ten strongest ideas for Chevron** (full detail in `sgj-gap-analysis.md`):

1. Network and address rules — galaxies, address regions, 7/8/9 rules, preferred gate, one-way travel, connection time, feedback codes, destination chunk fix.
2. Finding the first gate — buried gates, pedestals, cartouches, archaeologist villager and map, temples.
3. Gate types, building and variant crystals — Classic/Universe/Tollan/Andromeda gates, ring multiblock, upgrade crystals, look/sound variants.
4. DHD depth — crystal inventory, power slot, Energy Target, 16-block range, advanced auto-close protocol.
5. Interfaces and ComputerCraft — three interface tiers, seven redstone modes, CC peripherals and events, whitelists/blacklists.
6. Iris depth with GDO and transceiver — material iris items, signal-strength control and partial open, IDC remote open.
7. Naquadah processing and crystals — liquid/heavy liquid naquadah, liquidizer, crystallizer, alloys, crystal families.
8. Symbols, points of origin and datapack address data — symbol sets, unique symbols, PoO selection, cartouche/symbol blocks, galaxy/region/space-location JSON, network rebuild command.
9. World identity and large structures — distinct terrain and skies, pyramids/temples/outposts, extra planets only where they add a rule.
10. Commands and config breadth — address query, listing, stellar update, travel rules, generation flags, client display/sky config.

**Overlap note:** the merged gap list in Part III absorbs these ten into broader gaps and adds what JSG, LanteaCraft, Lantea: Stargates, Stargate Mobs, SGCraft and Wellspring bring.

---

## Part III — Merged view across all mods

### 8. Licence table

| Mod | Version reviewed | Licence | Copy rule for Chevron |
| --- | --- | --- | --- |
| Stargate Journey (Povstalec) | v0.6.56 line | CC-BY-NC-SA-4.0 (Modrinth); custom label on CurseForge | Ideas only. No code, art, sound, structure or data files. |
| Just Stargate Mod (Tau'ri Dev) | v7.0.0.3 | All Rights Reserved | Ideas only. Current source is closed; the public 1.12.2 repo and org helpers carry no recognised licence. |
| LanteaCraft (PC-Logix) | v0.2.5 | Custom licence (all rights reserved by default) | Ideas only. Do not copy or port source, textures, models, sounds or data. |
| Lantea: Stargates (aqueoxx) | v0.8.4.0 | All Rights Reserved | Ideas only. Do not open or reuse its jar assets. |
| Stargate Mobs (mikemckeon007) | beta 1.0.11L | Custom License | Ideas only. Do not unpack or reuse its assets. |
| Stargate Network / SGCraft (AlmuraDev) | 2.3.x and 3.0.x lines | MIT (code); assets per CREDITS.md | MIT allows reuse with attribution, but Chevron should write fresh code and original art. Check CREDITS before using any model or texture. |
| Stargate: Wellspring (Wroud) | 1.12.7 (26.4.1) / 1.21.11 line | MIT | Ideas only; write fresh code and original art. |

Rules that apply to every mod in this report: mechanics and rules are ideas, not copied expression; Chevron item/block IDs always use `chevron:*`; no names, descriptions, lang strings, structure `.nbt` files, model files, textures or sounds are reused; any new library or asset must be added to `CREDITS.md` and `LICENSE`. Chevron stays a non-commercial fan project.

### 9. Merged gap list, ranked by value to a player

Deep-dive files behind this list:

- [Just Stargate Mod (JSG)](stargate-mods-review/just-stargate-mod.md)
- [LanteaCraft](stargate-mods-review/lanteacraft.md)
- [Lantea: Stargates](stargate-mods-review/lantea-stargates.md)
- [Stargate Mobs](stargate-mods-review/stargate-mobs.md)
- [Stargate Network / SGCraft](stargate-mods-review/stargate-network-sgcraft.md)
- [Stargate: Wellspring](stargate-mods-review/stargate-wellspring.md)
- [Stargate Journey full section](sgj-gap-analysis.md)

Each gap merges the Stargate Journey gaps from Part I with what the other six mods add. Size is the rough build size for Chevron. Value is the player's reason to care.

#### Gap 1 — Stargate network and address rules (Large) — value: very high
**Mods:** Stargate Journey (galaxies, regions, 7/8/9, preferred gate, one-way, 40 feedback codes, network rules), JSG (coordinate addresses, 7/8/9 rules by gate-type pair, config switches), LanteaCraft (7-glyph address with dimension glyph, one-way, timeout), SGCraft (chunk + world address, one gate per chunk, 300 s open time, close from either end), Wellspring (no symbols; books only).
**Chevron today:** hardcoded known addresses, 39 symbols, 7/8/9 by same-galaxy/specific gate, 9 symbols need a ZPM ≥10%, two-way travel, 30 s open time, destination must be loaded (known bug).
**What to do:** finish the network model (galaxies/regions, preferred gate, feedback codes, one-way option, configurable open time, destination chunk loading fix). Add the cross-type 7/8/9 rules and config switches. Add the feedback message shown on DHD, computer and chat. Keep the designed planet-discovery system as is and feed its worlds into this model. Later, support optional dimension-glyph or coordinate-style addresses only as a datapack mode.

#### Gap 2 — Finding the first gate and address discovery (Large) — value: very high
**Mods:** Stargate Journey (buried gate, pedestals, cartouches, archaeologist map, temples), JSG (buried gate in desert, cartouche structures with missing symbols, cartographer map, notebook pages, printer, chalk/hammer), LanteaCraft (address tablets: generic, Abydos, Atlantis, expedition; scan/nearest commands), SGCraft (generated gates in seven vanilla structures, repairable, EDD list, Tok'ra trader), Wellspring (Stargate Eye, map/compass, books in loot), Lantea (address pieces, location plates).
**Chevron today:** no world-generated gates or structures outside worlds; only known addresses and your designed discovery system; no locator.
**What to do:** add buried/pedestal gates in the Overworld (and a few other worlds) with DHDs; add cartouche blocks (6/7/8, ± PoO, missing symbols) and a notebook/hammer/chalk loop; add an address-book/tablet loot item and a craftable locator eye plus map/compass helpers. Place a trading NPC or a cartographer-style map at some gates. This is the difference between "I loaded Chevron and found nothing" and "I found a gate".

#### Gap 3 — Gate types, multiblock building and looks (Large) — value: very high
**Mods:** Stargate Journey (Classic/Universe/Milky Way/Tollan/Pegasus/Andromeda, ring build), JSG (5 gates + Orlin's, base/ring/chevron build, click-to-place, 6-way facing, 5 overlays, PoO selection), LanteaCraft (7x7 frame, 4 dye looks, auto-assemble, camouflage), SGCraft (5x5 and flat frames, type upgrade crystals, Ori gate), Lantea (Milky Way/Pegasus/Universe + Gate Drive), Wellspring (destination-colour glow, supply chest).
**Chevron today:** two one-block gate items; no building, no types with rules, no variants/overlays, no camouflage.
**What to do:** make gate type a gate property with its own symbol limit and dialing flags; add a buildable gate frame that merges, can face six ways, and can be upgraded by crystal; add 2–3 visual variants per family that only change look/sound; add a Decorator/camouflage option and a destination-colour glow with particles. Add a craftable one-use gate (Orlin-style) as a survival fallback.

#### Gap 4 — DHD depth: assembly, crystals, power, dialing aids (Medium–Large) — value: very high
**Mods:** Stargate Journey (crystal inventory, power slot, Energy Target, 16-block range, advanced protocol auto-close), JSG (assembleable DHD with main control crystal, liquid fuel cold fusion, upgrades, dialing helper, quick abort, Universe dialer), LanteaCraft (typed/paste dialing, search radius, blank=disconnect), SGCraft (DHD fuel slots, 10-block dialing, PDD/EDD dialers), Lantea (crystal slots reported).
**Chevron today:** one DHD block with 39 buttons, 9 slots, 10 fixed addresses, history, Close and access row; no fuel, upgrades, range rule or portable dialer.
**What to do:** add a DHD inventory (crystals + power/fuel slot), a link range, fuel/energy feed into the gate, upgrade crystals (range, efficiency, extended address, auto-close), a dialing helper highlight and a portable dialer item with an address list. Keep the existing DHD screen as the zero-setup path; deeper features are upgrades, not chores.

#### Gap 5 — Interface blocks, redstone modes and ComputerCraft/OpenComputers (Large) — value: very high
**Mods:** Stargate Journey (3 interface tiers, 7 redstone modes, CC peripherals/events), JSG (large `stargate` CC API and OC2 via its Core, address/energy/nearby-gate queries, shutdown/abort/spin), LanteaCraft (CC peripheral + OC component, events, iris/GDO methods, wormhole wireless relay, OC API loot disk), SGCraft (CC/OC interface, sendMessage, rate limits, OC network relay, events).
**Chevron today:** comparator outputs and the Dialing Computer only; no computer API.
**What to do:** add an Interface block that faces the gate, holds FE, exposes mode-based comparator output (segment, chevron, wormhole, iris, rotation) and later a CC:Tweaked/OpenComputers peripheral with the common core of methods and events. Add rate limiting and a small documented Lua example. Redstone modes first (cheap, no dependency), computer bridge second. Keep the API small and stable; cover addressing, status, energy, iris, dial/disconnect and events.

#### Gap 6 — Iris depth, GDO/IDC, shields and bypasses (Medium–Large) — value: high
**Mods:** Stargate Journey (11 iris materials, signal-strength control, GDO + transceiver, circuits), JSG (titanium/trinium/creative iris + shield, five modes, IDC, heat, collapse), LanteaCraft (mechanical vs energy iris, FE cost, GDO pairing/code/locked-down/deny, redstone lock), SGCraft (iris and shield upgrades, preserve inventory, return-to-previous, phase-shift device, city dome shield), Lantea (shield generator with guest list).
**Chevron today:** single gate-state iris toggled by right-click, command or Iris Control console.
**What to do:** turn the iris into craftable items in tiers with durability/heat, make openness a 0–15 value with redstone control, add GDO + transceiver with IDC accept/deny/close and feedback, add a shield tier and bypass item, and add "return to previous state" and preserve-inventory server options. Extend the City Shield Core with owner/guest lists and optional chunk loading.

#### Gap 7 — Power rules and ZPMs: dial cost, sustain, distance, hubs (Medium–Large) — value: high
**Mods:** Stargate Journey (connection energy costs off by default, ZPM creative-only, ZPM holder/hub/plug/port), JSG (gate buffer 71M FE, open/sustain costs, 8/9-symbol multipliers, instability, capacitors, lightning, energy calculator), LanteaCraft (dial/sustain/distance tiers, origin/destination/both payment, generated-gate allowance, 8th chevron crystal, ZPM hub, 1M FE energy crystal, 1B FE ZPM), Lantea (ZPM in DHD/hub, load sharing, never refills, entropy, vial generator), SGCraft (open 320k FE + 1.6k FE/s, distance ×15, supergate 3 ZPM, ZPM-only routes, tainted ZPM), Wellspring (no power).
**Chevron today:** free dialing; Naquadah Generator, Naquadah Reactor, Power Relay, ZPM with FE capability, City Shield Core; 9 symbols consume 10% ZPM.
**What to do:** add an optional gate energy model (open cost + sustain/tick, same-dimension distance tiers, cross-dimension multiplier, symbol-length multiplier, pay from origin/destination/both, close on power loss) that is off or cheap by default like SJ, with a clear config screen. Add ZPM hub/console and charge-sharing; keep ZPMs FE-compatible; add a "ZPM-only route" option and a low-charge ZPM loot table. Show a power audit command.

#### Gap 8 — Naquadah, alloys, crystals and processing machines (Medium) — value: high
**Mods:** Stargate Journey (liquid/heavy liquid naquadah, liquidizers, crystallizer, naquadah-copper/iron, weapons-grade, crystal types), JSG (cauldron melting/alloying/casting/dipping, crystal geodes and seeded crystalling with 6 types, budding blocks), LanteaCraft (naquadah/trinium ore/raw/ingot/block, blank/control/core/energy/eighth-chevron crystals), Lantea (liquefier, vials, Arc Furnace, Metal Press, alloys, plates, rods, nugget recipes), SGCraft (naquadah alloy, ore retrogen, fuel values), Stargate Mobs (reported pipes/tanks/liquidizer).
**Chevron today:** ore → ingot → Refined Naquadah, Crystal and Control Crystal items, 71 recipes; no fluids or processing machines.
**What to do:** add liquid naquadah and a liquidizer, a crystallizer, and a short alloy chain (iron/naquadah, trinium, etc.) with concrete uses in DHD crystals, gate upgrades and tiered iris materials. Add a compact Arc Furnace/Metal Press pair (or one multifunction machine) for plates, rods and nugget-efficient recipes. Add crystal growing or geode generation so crystals are a resource with a place in the world, not only a craft. Keep it lean: one machine per job.

#### Gap 9 — Worlds, terrain identity and large structures (Large) — value: high
**Mods:** Stargate Journey (nine dimensions, 17 biomes, custom noise/skies, pyramids, temples, outposts), JSG (Abydos: unique pyramid, spires, boulders, village, dungeon, cartouche cave, campfires), LanteaCraft (Abydos, Atlantis city, expedition sites with spawners/reward doors), Lantea (Praclarush Taonas lava world, Earth outpost under ice, Ancient archive, Abydos refresh), SGCraft (vanilla structures), Wellspring (eight world kinds with one hazard each, colossal heart trees, giant pyramid clusters, arena bosses).
**Chevron today:** nine worlds, overworld-style noise, one fixed biome and one small landmark each; no custom sky or big structures.
**What to do:** give each existing world a terrain profile, a sky/fog setting and one large original structure worth dialing for: Abydos pyramid + spires, Chulak temple, Lantea ocean city platform (using existing Atlantis blocks), Destiny corridors and dark sky, Celestis Ori architecture. Add 1–2 new worlds only for a new rule (e.g. a Praclarush-like lava world that turns hostile when looted; a Wellspring-like world with a single clear hazard). Add a unique landmark boss to one or two worlds. Keep Chevron's unique worlds Dakara, Cimmeria, Langara, Othala and Celestis.

#### Gap 10 — Mobs, bosses, villagers and NPCs (Large) — value: high
**Mods:** Stargate Journey (Goa'uld host, Human, Jaffa, Unas, Abydos lizard, Mastadge), JSG (Mastadge, Abydonian villagers, Priest profession, Slave-Miner, zombie priest), LanteaCraft (Tok'ra trader, Goa'uld soldier), SGCraft (Tok'ra trading villagers), Lantea (Wraith darts reported; hostile world reaction), Stargate Mobs (System Lord rivalries, raids, Kull Warriors, Priors, named bosses Ra/Doci/Adria, companions, Galaxy/Dungeon Director, seeded dungeons), Wellspring (Blubs, Mossy Guardians, Sun Pharaoh, Tomb Guardian/Archer, desert warriors).
**Chevron today:** Jaffa, First Prime, System Lord, Tok'ra healer, Replicator, Wraith, Wraith Queen, Asgard, Ori Prior, MALP, hostile ships; no villagers, traders, passive wildlife, bosses or raid/campaign state.
**What to do:** add passive wildlife (a desert pack animal and lizard for Abydos-like worlds), a human/traveler villager with Stargate-themed trades and a gate-keeper profession, and a trading NPC at some gates. Add one landmark arena boss with 2–3 phases and adds. Add a simple "galaxy record" that tracks player actions (gates used, treasures taken, System Lords angered) and drives occasional incoming raids; add a seeded dungeon-run block/chair only after the basics land. This is where Stargate Mobs has the most player pull; borrow the structure, not the assets.

#### Gap 11 — Commands, config, datapacks, tags and addon API (Medium–Large) — value: medium–high
**Mods:** Stargate Journey (network commands, galaxy/region/space-location/variant datapacks), JSG (per-gate GUI config, RIG wave datapacks, tags, addon API with Core, four official addons, CC/OC bridge), LanteaCraft (`/lanteacraft` gate scan/nearest/teleport, Atlantis/expedition tools, ZPM loot function, rich power config), SGCraft (`/sgpower`, `/sgspawn`, per-gate settings, Sponge permissions, zpm.yml/pdd.yml/generator.yml, Dynmap), Wellspring (`/locate`, debug givebook/createworld, gamerule).
**Chevron today:** `/chevron` gate/ship/admin commands, one 30-key common config (plus config screen), one datapack type (`chevron/gate_address`), optional JEI/Jade/EMI plugins.
**What to do:** add network query/list/rebuild commands, a `power` audit command, gate scan/nearest/teleport for operators, a debug gamerule for random dialing and a `givebook`-style debug command. Extend the datapack schema (galaxy, region, symbols, PoO, address tables, variants, gate generation, raid/dungeon waves) and add tags for biomes and blocks. Add per-gate settings in the gate UI. Leave a small addon entry point (an API jar or documented event/data hooks) once the systems above stabilize.

#### Gap 12 — Sites, endgame chains and scripted set pieces (Medium) — value: high
**Mods:** Lantea (Ancient outpost under ice, control chair, gene/trait + scanner + reagent + therapy, chair archive, Praclarush Taonas, split address, world turns hostile), LanteaCraft (Atlantis city, expeditions with spawner waves and reward doors, ancient gate protections), JSG (Abydos dungeon, pyramid treasury), SGCraft (city dome shield, supergate 3-ZPM network), Stargate Mobs (dungeons, boss chain), Wellspring (pyramid boss arenas).
**Chevron today:** landmark loot chests and the existing Atlantis/City Shield Core content; no chain quests, no gene trait, no outpost sites.
**What to do:** add one scripted endgame chain: a rare player trait (random roll on join, like SJ's ATA) plus a craftable scanner and temporary therapy, an outpost structure with a control chair that dials and pays from its own power, a dormant ship that only a gene carrier can wake, and a 3-piece address hunt to find it. Add a loot-triggered world hazard and one expedition site with waves + reward rooms. This gives the mod a "final quest" without copying any Lantea assets or text.

#### Gap 13 — Supergates and endgame transit (Large) — value: medium–high
**Mods:** SGCraft (supergate 9–61 blocks, 9 chevrons, 3 ZPMs each end, ZPM-only, 8× cost, Ori type), Stargate Mobs (Ori supergates reported up to 100 blocks, FE cost scaled by area, 10-minute close), JSG (9-glyph Milky Way↔Universe dialing), Lantea (Universe gate + Gate Drive).
**Chevron today:** no supergate; 9-symbol dial needs one ZPM ≥10%.
**What to do:** add one large ring structure as an endgame gate (size range configurable, 9 chevrons, ZPM-only cost, slow close) usable by ships too. Keep it simple: a second multiblock that reuses the gate code with larger bounds and higher costs. It pairs well with ship travel (Ha'tak through a supergate).

#### Gap 14 — Ships, vehicles and cross-mod transit (Medium) — value: medium–high
**Mods:** Lantea (Puddle Jumper flown through gates, cloak, drones, found dormant, Ad Astra Moon flight, breathable cabin), SGCraft 3.0 (Puddle Jumper, MALP), Stargate Mobs (Puddle Jumper DHD radius, Create/Aeronautics/Sable vehicle transit), LanteaCraft (separate Puddle Jumper mod), Wellspring (no ships).
**Chevron today:** **leads** with seven flyable ships, a Puddle Jumper that can use gates, a MALP rover and remote control.
**What to do:** let any Chevron ship or other mod's vehicle pass an open gate (simple bounding-box entry check), make ship cabins keep players safe on airless worlds (Ad Astra soft integration), add a Puddle Jumper DHD with a larger dial radius, and add a cloak as an optional ship mode. None of this needs another ship model.

#### Gap 15 — Weapons, armour, tools and equipment sets (Medium) — value: medium
**Mods:** Stargate Journey (naquadah/trinium tools and armour, Jaffa/System Lord armour, ceremonial helmets), JSG (screwdriver, hammer, black chalk, notebook, printer), LanteaCraft (P90 fire modes, staff weapon, decorator), SGCraft (Zat, phase-shift device, Configurator), Stargate Mobs (custom weapons/armour, turrets, medical kit reported), Wellspring (vanilla gear for hazards).
**Chevron today:** **leads** on firearms and gear: P90, MP5, magazines/AP, scope, suppressor, grenade, Zat, staff, ribbon/healing devices, SGC armour and the MALP.
**What to do:** add the small utility tools that gate-building and discovery need (screwdriver, chalk, hammer, notebook, Configurator-like gate tool), one higher armour tier (naquadah/trinium with a set bonus), a medical kit, and optionally 1–2 FE turrets as a home-defence sink. Do not chase Stargate Mobs' catalogue.

#### Gap 16 — Transport rings depth (Medium) — value: medium
**Mods:** Stargate Journey (Ancient/Goa'uld rings, panel, remote, network command, CC interface), JSG Transporters addon (Ancient/Goa'uld/Ori styles, glyph crystals + 4-symbol + PoO addresses, control panels, energy crystals, dimensional tunnelling crystal, overlay, 64-block same-dimension / 8 across dims, FE), SGCraft (paired floor/ceiling platforms up to 2,000 blocks, panel, remote, 20,000 FE + 20/block, access lists), LanteaCraft (prototype same-chunk rings).
**Chevron today:** one Transport Rings block with FE jump cost and pairing; no panel, remote, style or address.
**What to do:** add a Ring Panel and Ring Remote, Ancient vs Goa'uld styles, a pairing/link limit with access, optional glyph-address dialing (as a config/datapack mode, not required for basic use), and a simple dimensional module. Rings are a good small update after the gate work.

#### Gap 17 — Decoration, building families and camouflage (Medium total, small per family) — value: medium
**Mods:** Stargate Journey (naquadah/trinium building sets with steps, slabs, pillars, lamps, hieroglyph sandstone, switch), JSG Decor (Atlantis walls/glass, lemon trees, Abydos braziers), LanteaCraft (Egyptian statues, obelisk, sarcophagus, canopic jars, braziers; Lantean walls/panels/glass; banners; gate camouflage), Lantea (ruins/stelae), Wellspring (five new blocks).
**Chevron today:** SGC blocks (wall/floor/light/blast door) and Atlantis blocks (wall/floor/light) plus the City Shield Core.
**What to do:** add a naquadah/trinium building family (chiselled, stairs, slabs, pillar, lamp), one Egyptian decor family with a few statue/brazier/sarcophagus blocks (original art), and gate bottom-row camouflage. Keep decor additions tied to updates, not a standalone project.

#### Gap 18 — Mod compatibility and optional integrations (Small–Medium each) — value: medium for modpacks
**Mods:** Stargate Journey (CC:Tweaked, Ad Astra, Stellar View, Stellaris, JEI), JSG (FE mods, JEI, OC2), LanteaCraft (CC, OC, datapack loot function), SGCraft (CC, OC, IC2, Dynmap, Sponge), Lantea (TerraFirmaCraft panning, Ad Astra flight, reported Create Aeronautics/Sable), Stargate Mobs (MineColonies, Productive Bees, FTB Quests, JEI, CC, SG: Destiny), Wellspring (Worlds API).
**Chevron today:** optional JEI/Jade/EMI plugins, FE capability proven both ways with Powah.
**What to do:** keep FE compatibility; add an optional Ad Astra bridge (oxygen-safe ship cabins, world mapping), a terraforming/TFC-free sand-washing or filtration recipe if cheap, optional FTB Quests entry points and a soft CC/OC module from Gap 5. Do not add hard dependencies. Any integration stays compile-soft and off when the other mod is absent.

### 10. What Chevron already leads on across all seven mods

Chevron should protect and advertise these; they are its identity.

1. **Flyable ships**: seven buildable ships, including a gate-capable Puddle Jumper and a Ha'tak/Daedalus scale range that no reviewed mod has as flyable content (Lantea, SGCraft 3.0 and Stargate Mobs have only a Jumper or a Ha'tak dungeon).
2. **Firearms and gear**: P90 and MP5 with magazines, AP ammo, scope, suppressor and arm pose; grenades; Zat; staff weapon; ribbon/healing devices; SGC armour; MALP rover with remote scan/move.
3. **Enemy roster and AI**: Jaffa, First Prime, System Lord, Tok'ra, Replicator, Wraith, Wraith Queen, Asgard, Ori Prior, hostile ships. Stargate Mobs and Wellspring have more bosses/raids; none has the breadth of factions plus ship AI.
4. **Gate ownership and protection**: per-gate owner, allowed list, lockdown, block protection in an 8-block room, gate log; only SGCraft has per-gate access lists, and it has no gate-room protection.
5. **Machines with depth**: Naquadah Reactor heat/overheat, Power Relay pairing/balancing, ZPM FE capability, FE capability proven with another mod.
6. **City Shield Core** (area shield) - only SGCraft has a comparable shield, and it is a different dome design.
7. **Field Manual, Address Book and a clean 28-advancement path** (71 recipes) plus JEI info pages and Jade/WTHIT/EMI hooks.
8. **Quality and testing**: headless checks, cross-mod FE checks, real-client suite, `/chevron selftest`, TESTING guide, registry/resource audit, config screen.
9. **Original art and MIT licence**: no NonCommercial or ShareAlike obligations, and clean provenance compared with ARR/custom-licence mods.
10. **Custom worlds**: Dakara, Cimmeria, Langara, Othala and Celestis (wellspring-style world kinds and hazard identity are still a gap).

### 11. Suggested order of work

1. **Fix the destination-chunk bug** (small, immediate).
2. **Gap 1 network/address rules** (foundation).
3. **Gap 2 finding the first gate** and **Gap 4 DHD depth** (survival start; can run beside each other).
4. **Gap 8 naquadah/crystal chain** and **Gap 7 power rules + ZPM hubs** (they reinforce each other).
5. **Gap 6 iris/GDO/shields**, then **Gap 5 interfaces and CC/OC**, then **Gap 14 ship transit** (cheap, uses existing ships).
6. **Gap 3 gate types/multiblock/variants** and **Gap 17 decor/camouflage**.
7. **Gap 11 commands/config/datapacks/addon API** as each feature lands.
8. **Gap 9 worlds and structures**, then **Gap 10 mobs/bosses/villagers**.
9. **Gap 12 endgame chain** and **Gap 13 supergates**.
10. **Gap 15 tools/armour**, **Gap 16 rings depth**, **Gap 18 integrations** as content updates.

Each new system should add checks to the headless self-test and `ClientSelfTest.java` and update README/CHANGELOG when it lands, as described in TESTING.md.

### 12. Top ten gaps across all mods (by player value)

1. **Stargate network and address rules** — 7/8/9 rules by system and dimension, coordinate/address modes, preferred gate, one-way option, open time, feedback codes, destination chunk fix. (Large)
2. **Finding the first gate and address discovery** — buried/pedestal gates, cartouches and notebooks, locator eye + map/compass, address tablets/books in loot, trading gate-keeper. (Large)
3. **Gate types, multiblock building and looks** — buildable frame, six-way facing, upgrade crystals, Milky Way/Pegasus/Universe/Tollan/Classic/Orlin-style rules, visual variants, camouflage, destination-colour glow. (Large)
4. **DHD depth** — assembleable or upgradeable DHD with fuel/power feed, crystal upgrades, link range, dialing helper, quick abort and a portable dialer with saved addresses. (Large)
5. **Interfaces, redstone modes and ComputerCraft/OpenComputers** — FE interface, mode-based comparator outputs, CC/OC peripheral with events, rate limits and a documented Lua example. (Large)
6. **Iris depth, GDO/IDC, shields and bypasses** — tiered iris items, 0–15 openness, GDO accepted/denied/locked feedback, shield tier, return-to-previous and preserve-inventory options, city shield guest list. (Medium–Large)
7. **Power rules and ZPMs** — open cost + sustain/tick, distance and symbol-length multipliers, origin/destination/both payment, ZPM hub/console sharing, ZPM-only routes, low-charge loot ZPMs, power audit command. (Medium–Large)
8. **Naquadah, alloys, crystals and machines** — liquid naquadah and liquefier, crystallizer/growing, alloy chain, Arc Furnace/Metal Press-style plates and rods, crystal types that feed DHD, interfaces and gate upgrades. (Medium)
9. **Worlds, terrain and large structures** — a terrain profile, sky and one big original structure per world; one new world only for a new rule; landmark bosses. (Large)
10. **Mobs, bosses and NPCs** — passive wildlife, a traveler/gate-keeper villager and trader, one multi-phase arena boss, a "galaxy record" that drives incoming raids, then a seeded dungeon-run chair. (Large)

**Honourable mentions:** commands/config/datapack and addon API; supergates (3-ZPM, ship-capable); ship/vehicle gate transit and airless-world cabins; gate-building utility tools and one armour tier; transport rings depth (panel, remote, styles, address mode); decoration and camouflage; optional mod integrations (FTB Quests, Ad Astra, Worlds-style levels); the Lantea-style gene trait + outpost + split-address endgame chain.
