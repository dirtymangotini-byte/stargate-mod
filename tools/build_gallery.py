#!/usr/bin/env python3
"""Build the single-link client screenshot gallery under docs/."""
from __future__ import annotations

import html
import re
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MOD_VERSION = re.search(r"mod_version=(.+)", (ROOT / "gradle.properties").read_text()).group(1).strip()
SHOTS = ROOT / "build" / "chevron-client-shots" / "screenshots"
DOCS = ROOT / "docs"
OUT_DIR = DOCS / "screenshots" / "client"
RESULT = ROOT / "build" / "chevron-clienttest.txt"

CAPTIONS = {
    "title_screen.png": ("Title screen", "The game client starts with Chevron loaded."),
    "dhd_screen.png": ("DHD screen", "Address buttons, 39 glyph keys, access row and dial controls all in one screen."),
    "dhd_address.png": ("DHD address", "Clicking Abydos fills all 7 symbol slots."),
    "dhd_manual_7_symbols.png": ("DHD manual entry", "Seven glyphs entered by hand before pressing Dial."),
    "dhd_manual_dialing.png": ("DHD dialling", "Manual 7-symbol entry starts the gate; chevrons begin to lock."),
    "gate_kawoosh.png": ("Gate kawoosh", "The Abydos gate opens with the kawoosh."),
    "gate_active.png": ("Gate open", "The Abydos gate is active with a blue event horizon."),
    "gate_arrival_abydos.png": ("Arrival in Abydos", "The player travels through the open gate and arrives in the Abydos gate world."),
    "gate_iris_closed.png": ("Iris closed", "The iris closes over the active event horizon and blocks travel."),
    "dhd_othala.png": ("Othala address", "An 8-symbol Othala address fills eight slots and leaves the ninth empty."),
    "dhd_othala_active.png": ("Othala gate active", "The Othala gate is open after the 8-symbol dial."),
    "dhd_othala_closed.png": ("DHD Close", "The DHD Close button returns the gate to idle."),
    "dhd_destiny.png": ("Destiny address", "A 9-symbol Destiny address with a charged ZPM in the hotbar."),
    "dhd_destiny_active.png": ("Destiny gate active", "The Destiny gate opens after the 9-symbol dial spends 100 ZPM units."),
    "dhd_history.png": ("DHD history", "Recent-address buttons show addresses from earlier dials."),
    "dhd_access_allowed.png": ("DHD Allow", "Allow adds the typed player name; the name box keeps the text."),
    "dhd_access_removed.png": ("DHD Remove", "Remove drops the name without retyping it."),
    "dhd_access_locked.png": ("DHD Lock", "Lock closes the gate to guests; the button now reads Unlock."),
    "dhd_access_unlocked.png": ("DHD Unlock", "Unlock reopens the gate; the name box still keeps the text."),
    "dhd_default_gui.png": ("DHD default GUI", "At the default GUI scale (3) the whole DHD screen fits on screen."),
    "dhd_default_dialing.png": ("DHD physical click", "A real mouse click on Dial at default GUI scale starts a 7-symbol dial."),
    "dialing_computer.png": ("Dialing Computer", "The Dialing Computer block opens the same dial screen."),
    "dhd_planet_named.png": ("Named world on the DHD", "A discovered generated world renamed to New Camelot, shown on the DHD."),
    "address_book.png": ("Address Book", "The Address Book lists only discovered worlds, including the named generated world."),
    "manual_page1.png": ("Field Manual page 1", "The Field Manual opens on page 1 with Previous disabled."),
    "manual_page2.png": ("Field Manual page 2", "Pressing Next turns to page 2 and enables Previous."),
    "config_screen.png": ("Config screen", "The Chevron configuration screen opens from the mod list."),
    "weapon_staff_weapon_held.png": ("Staff Weapon held", "The Staff Weapon in first person before firing."),
    "weapon_staff_weapon_firing.png": ("Staff Weapon firing", "The Staff Weapon mid-fire with a flame and smoke muzzle effect."),
    "weapon_zat_held.png": ("Zat'nik'tel held", "The Zat'nik'tel in first person before firing."),
    "weapon_zat_firing.png": ("Zat'nik'tel firing", "The Zat'nik'tel mid-fire with electric spark particles."),
    "weapon_p90_held.png": ("P90 held", "The P90 in first person before firing."),
    "weapon_p90_firing.png": ("P90 firing", "The P90 mid-fire with a muzzle flash and bullet."),
    "weapon_mp5_held.png": ("MP5 held", "The MP5 in first person before firing."),
    "weapon_mp5_firing.png": ("MP5 firing", "The MP5 mid-fire with a muzzle flash and bullet."),
    "p90_first_person.png": ("P90 first person", "The P90 in first person with its lowered arm pose."),
    "p90_third_person.png": ("P90 third person back", "The P90 held in third person from behind."),
    "p90_third_person_front.png": ("P90 third person front", "The P90 held in third person from the front."),
    "generator.png": ("Naquadah Generator", "A Naquadah Generator placed on the test platform."),
    "reactor.png": ("Naquadah Reactor", "An online 3x3 Naquadah Reactor and controller."),
    "rig.png": ("Admin rig", "Machines built by the /chevron rig admin command."),
    "mobs_jaffa.png": ("Jaffa and allies", "Jaffa, First Prime, System Lord, Tok'ra and Replicator."),
    "mobs_wraith.png": ("Wraith and Ori", "Wraith, Wraith Queen, Asgard and Ori Prior."),
    "mobs_asgard_ori_malp.png": ("Asgard, Ori Prior and MALP", "The remaining mobs posed on the test platform."),
    "mob_jaffa.png": ("Jaffa close-up", "Jaffa: armour, gold forehead tattoo and staff weapon."),
    "mob_first_prime.png": ("First Prime close-up", "First Prime with gold armour and crest."),
    "mob_system_lord.png": ("System Lord close-up", "System Lord in a dark robe with a gold crown and staff."),
    "mob_tokra.png": ("Tok'ra close-up", "Tok'ra in a plain tan tunic, no armour or tattoo."),
    "mob_replicator.png": ("Replicator close-up", "Replicator bug model with metal plates and glowing eyes."),
    "mob_wraith.png": ("Wraith close-up", "Wraith with a pale face, white hair and the feeding hand."),
    "mob_wraith_queen.png": ("Wraith Queen close-up", "Wraith Queen with long white hair, crown spikes and the feeding hand."),
    "mob_asgard.png": ("Asgard close-up", "Asgard: short and slight, thin neck, large pale head and big eyes."),
    "mob_ori_prior.png": ("Ori Prior close-up", "Ori Prior in a dark hooded robe with gold trim and staff."),
    "mob_malp.png": ("MALP close-up", "The MALP rover model with its camera arm and antenna."),
    "ship_cargo.png": ("Ship cargo", "The 27-slot ship cargo screen with test items."),
    "ships.png": ("All ships", "All seven ship kinds flying over the test platform."),
    "ship_death_glider.png": ("Death Glider in flight", "Close-up of the Death Glider filling the shot."),
    "ship_al_kesh.png": ("Al'kesh in flight", "Close-up of the Al'kesh bomber filling the shot."),
    "ship_ha_tak.png": ("Ha'tak in flight", "Close-up of the Ha'tak pyramid ship filling the shot."),
    "ship_puddle_jumper.png": ("Puddle Jumper in flight", "Close-up of the Puddle Jumper filling the shot."),
    "ship_wraith_dart.png": ("Wraith Dart in flight", "Close-up of the Wraith Dart filling the shot."),
    "ship_hive_ship.png": ("Hive Ship in flight", "Close-up of the Wraith Hive Ship filling the shot."),
    "ship_daedalus.png": ("Daedalus in flight", "Close-up of the Daedalus-class ship filling the shot."),
    "ship_shield_hit.png": ("Ship shield hit", "A Puddle Jumper with its shield bubble visible after a hit."),
    "ship_shield_message.png": ("Ship shield message", "A piloted ship takes a hit and shows the shield message."),
    "ship_enemy_combat.png": ("Ship combat", "A friendly ship and a hostile Death Glider in combat, both close in frame."),
    "malp_screen.png": ("MALP Remote screen", "Forward, Back, Turn left, Turn right, Stop, Scan and Done buttons."),
    "malp_scan_chat.png": ("MALP scan", "Scan prints health, position, blocks below, body block and light in chat."),
    "ores.png": ("Ore tool tiers", "Naquadah, trinium and naquadria ore blocks placed for the tool-tier check."),
    "gate_ripple.png": ("Gate ripple", "The short arrival ripple on the Abydos event horizon after travel."),
    "gate_list_log_chat.png": ("Gate list and log", "Chat output from /chevron gate list and /chevron gate log."),
    "selftest_chat.png": ("Live self-test", "Chat output from /chevron selftest with five live PASS lines and a summary."),
    "dhd_inventory.png": ("DHD crystals and fuel", "Sneak-use the DHD to open its crystal slots and fuel slot, with FE made from fuel fed into the gate."),
    "dhd_helper.png": ("Dialing helper", "The helper highlights the next symbol; glyph 27 was just pressed for Abydos and the next target is highlighted."),
    "dhd_gate_settings.png": ("Per-gate settings", "One-way and address filter toggles for this gate, plus link range and crystal status."),
    "dhd_abort_dialing.png": ("DHD dialling before abort", "A dial is in progress on the DHD screen while the quick Abort button is ready."),
    "dhd_portable_dialer.png": ("Portable Dialer", "The Portable Dialer opens the dialing screen with its saved address list and Save address button."),
    "dhd_feedback.png": ("DHD feedback code", "A failed dial shows the iris_closed feedback code and message on the DHD screen."),
    "v20_commands_chat.png": ("Network, power and gate commands", "Chat output from /chevron network query/list/rebuild, power audit, gate scan/nearest/teleport and debug givebook."),
    "v20_dial_feedback_chat.png": ("Chat feedback codes", "Failed dials print feedback in chat, here same_world and gate_busy."),
    "v21_gate_site.png": ("Generated gate site", "A rare pedestal gate site with DHD, cartouche, loot chest, gate-keeper and a chalk mark on the gate."),
    "v21_cartouche_notebook.png": ("Cartouches and notebook", "6, 7-missing and 8 symbol cartouches; the player holds the Address Notebook after recording a line."),
    "v21_gate_frame.png": ("Gate frame multiblock", "A 5x5 gate frame ring and core block before the screwdriver merges it into a gate."),
    "v21_gate_families.png": ("Gate families", "Milky Way, Pegasus, Universe, Tollan, Classic and the one-use Orlin gate side by side."),
    "v21_orlin_gate.png": ("One-use Orlin gate", "Close-up of the craftable survival fallback gate before its single wormhole."),
    "v21_decor.png": ("Naquadah, trinium and Egyptian decor", "Chiselled block, stairs, slab, pillar and lamp for both metals, plus statue, brazier, sarcophagus and gate camouflage."),
    "v21_tools_armor.png": ("Tools, armour and medical kit", "Inventory with the full naquadah-trinium armour set, tool items, locator items and the Medical Kit."),
    "v22_industry.png": ("Industry row (v0.22.0)", "Liquidizer, Crystallizer, Arc Furnace, crystal geode, ZPM Hub and Iris Control in a row."),
    "v22_alloys.png": ("Alloys, plates, rods and ZPMs (v0.22.0)", "Inventory with liquid naquadah bucket, three alloys, plates, rods, nuggets, iris plate, crystals, a low-charge ZPM, a spent ZPM and the new machines."),
    "v22_zpm_hub.png": ("ZPM Hub (v0.22.0)", "ZPM Hub holding three ZPMs with shared charge next to the industry machines."),
    "v22_power_gate_screen.png": ("Gate energy audit on the DHD screen (v0.22.0)", "DHD gate screen showing the live power audit line with model state, gate and hub FE, open and sustain cost, and the ZPM-only setting."),
    "v23_defence.png": ("Defence scene (v0.23.0)", "Stargate with a tier 2 iris, Gate Interface, City Shield Core and the new defence items in the hotbar."),
    "v23_interface.png": ("Gate Interface mode cycle (v0.23.0)", "Gate Interface facing the gate after a right-click; the action bar shows the new mode and signal."),
    "v23_gdo_reply.png": ("GDO reply (v0.23.0)", "Client clicked the gate with a GDO; the accept reply shows on screen while the iris opens."),
    "v23_shield.png": ("Gate shield (v0.23.0)", "Gate shield raised by the shield emitter; dials and travel need a shield bypass transponder."),
    "v23_city_shield.png": ("City Shield Core (v0.23.0)", "City Shield Core with an owner, guest list and keep-chunk-loaded option."),
    "v23_items.png": ("Defence and interface items (v0.23.0)", "Inventory with iris basic and advanced emitters, GDO, transceiver, gate shield emitter, shield bypass, gate interface and city shield core."),
    "v24_supergate.png": ("Supergate open (v0.24.0)", "The large Supergate frame multiblock with its 9-chevron core and open event horizon, built at the default radius 5 (40 frame blocks)."),
    "v24_pj_dhd.png": ("Puddle Jumper DHD (v0.24.0)", "The Puddle Jumper DHD screen opened from 10 blocks away; its dial range is 32 blocks so it works from inside the ship."),
    "v24_cloak.png": ("Ship cloak (v0.24.0)", "A normal Puddle Jumper next to a cloaked one, which is hidden to a faint blue shimmer and pays ZPM charge each second."),
    "v24_rings.png": ("Ancient and Goa'uld rings (v0.24.0)", "Ancient rings, Goa'uld rings and the Ring Panel, with a Ring Remote holding an address and a Ring Dimensional Module in the hotbar."),
    "v24_ring_screen.png": ("Transport Rings pairing screen (v0.24.0)", "The Ring Panel pairing screen with the linked ring row, owner, address, link limit, guest list and guest add/remove controls."),
    "v25_world_landmarks.png": ("World landmark blocks (v0.25.0)", "Abydos sandstone and gold, Chulak deepslate, Atlantis floor, wall and light, Destiny hull, Celestis quartz, purpur and end rods in a row."),
    "mob_pack_beast.png": ("Desert Pack Beast close-up (v0.25.0)", "Close-up of the passive feedable desert pack animal."),
    "mob_sand_lizard.png": ("Sand Lizard close-up (v0.25.0)", "Close-up of the small passive feedable desert lizard."),
    "mob_pyramid_warden.png": ("Pyramid Warden close-up (v0.25.0)", "Close-up of the unique Abydos landmark boss with crown and staff."),
    "mob_arena_boss.png": ("Arena Champion close-up (v0.25.0)", "Close-up of the Chulak arena boss in black and gold armour with a red crest."),
    "mob_gate_keeper.png": ("Gate-keeper close-up (v0.25.0)", "Close-up of the gate-keeper villager profession placed at world structures."),
    "mob_traveler.png": ("Traveler close-up (v0.25.0)", "Close-up of the traveler villager profession with Stargate trades."),
    "v25_rules_worlds.png": ("Rule worlds raid and hazard (v0.25.0)", "Ignis treasure taken: the world turns hostile, Jaffa raid and Tempest lightning strikes nearby."),
    "v25_galaxy_record.png": ("Galaxy Record screen (v0.25.0)", "The readable Galaxy Record screen with gates used, treasures taken, System Lords angered and raids."),
    "v27_turret_decor.png": ("FE Defence Turret and Lantean decor (v0.27.0)", "The FE Defence Turret beside the new Lantean pillar, lit glass panel and floor tile decor blocks. The client check also confirms the turret shot a zombie (health dropped from 20 to 13)."),
    "v26_manual_endgame.png": ("Field Manual with gene and address hunt (v0.26.0)", "The Field Manual page showing the Ancient gene line (temporary therapy active) and the address hunt line (3 of 3 fragments, hidden address learned)."),
    "v26_gene_sites.png": ("Gene-locked sites (v0.26.0)", "The Ancient outpost building and the dormant ship above its landing dock in the test area."),
    "v26_expedition.png": ("Expedition site wave one (v0.26.0)", "Expedition wave beacon, rest point and wave enemies in the gate-reached expedition site."),
    "v26_api_record.png": ("Galaxy Record with addon line (v0.26.0)", "The Galaxy Record screen showing an addon record line registered through the public API."),
    "v26_dungeon_run.png": ("Seeded Dungeon Run screen (v0.26.0)", "The seeded dungeon run result screen with run title, address, seed, room plan and result."),
}

ORDER = list(CAPTIONS.keys())


def summary():
    if not RESULT.exists():
        return "No client test result file was found.", "", []
    lines = RESULT.read_text(encoding="utf-8", errors="replace").splitlines()
    passed = [line for line in lines if line.startswith("PASS ")]
    failed = [line for line in lines if line.startswith("FAIL ")]
    summary_line = next((line for line in lines if line.startswith("SUMMARY ")), "")
    head = f"{summary_line or 'No summary line'} - {len(passed)} passed, {len(failed)} failed."
    fail_html = ""
    if failed:
        items = "".join(f"<li><code>{html.escape(line[5:].split(' - ', 1)[0])}</code> {html.escape(line[5:].split(' - ', 1)[1] if ' - ' in line else '')}</li>" for line in failed)
        fail_html = f"<details open><summary>{len(failed)} failing check(s)</summary><ul>{items}</ul></details>"
    return head, fail_html, failed


def build():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    for old in OUT_DIR.glob("*.png"):
        old.unlink()
    pngs = sorted(SHOTS.glob("*.png")) if SHOTS.exists() else []
    present = {p.name for p in pngs}
    names = [name for name in ORDER if name in present] + sorted(present - set(ORDER))
    for name in names:
        shutil.copy2(SHOTS / name, OUT_DIR / name)
    if RESULT.exists():
        shutil.copy2(RESULT, OUT_DIR / "result.txt")
    head, fail_html, _failed = summary()
    cards = []
    for name in names:
        title, caption = CAPTIONS.get(name, (name[:-4].replace("_", " ").title(), "Client test screenshot."))
        cards.append(
            '      <figure class="shot-card">\n'
            f'        <a href="screenshots/client/{html.escape(name)}"><img src="screenshots/client/{html.escape(name)}" alt="{html.escape(title)}"{"" if True else ""} loading="lazy"></a>\n'
            f'        <figcaption><b>{html.escape(title)}.</b> {html.escape(caption)}</figcaption>\n'
            '      </figure>'
        )
    page = f"""<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Chevron — Client screenshot gallery (v{MOD_VERSION})</title>
  <meta name="description" content="Phone-readable screenshots from the Chevron headless client self-test: every feature, old and new, with a one-line caption.">
  <link rel="stylesheet" href="assets/style.css">
  <link rel="icon" type="image/png" href="assets/icons/items/zpm.png">
  <style>
    .shot-page {{ max-width: 1180px; margin: 0 auto; padding: 96px 18px 40px; }}
    .shot-page h1 {{ font-family: var(--serif); font-size: clamp(2rem, 5vw, 3.2rem); margin: 0 0 8px; }}
    .shot-page .lede {{ max-width: 820px; }}
    .shot-summary {{ margin: 18px 0; padding: 14px 18px; border-radius: 12px; background: #111b26; border: 1px solid var(--line); }}
    .shot-grid {{ display: grid; grid-template-columns: repeat(auto-fit, minmax(360px, 1fr)); gap: 22px; margin-top: 24px; }}
    .shot-card {{ margin: 0; background: var(--panel); border: 1px solid var(--line); border-radius: var(--radius); overflow: hidden; }}
    .shot-card a {{ display: block; background: #06111d; }}
    .shot-card img {{ display: block; width: 100%; height: auto; aspect-ratio: 16 / 9; object-fit: contain; }}
    .shot-card figcaption {{ padding: 12px 16px 14px; font-size: 0.95rem; line-height: 1.45; }}
    .shot-card figcaption b {{ color: var(--text); }}
    .shot-back {{ display: inline-block; margin-bottom: 18px; }}
    @media (max-width: 640px) {{
      .shot-page {{ padding: 84px 12px 28px; }}
      .shot-grid {{ grid-template-columns: 1fr; gap: 16px; }}
      .shot-card figcaption {{ font-size: 1rem; }}
    }}
  </style>
</head>
<body>
<header class="nav" id="top">
  <a class="brand" href="index.html#top"><span class="brand-mark"></span> CHEVRON</a>
  <nav aria-label="Main">
    <a href="index.html">Home</a>
    <a href="gallery.html">Gallery</a>
    <a href="index.html#testing">Testing</a>
    <a href="index.html#download">Download</a>
  </nav>
</header>
<main class="shot-page">
  <a class="shot-back" href="index.html#gallery">← Back to the Chevron site</a>
  <p class="eyebrow">Client screenshot gallery</p>
  <h1>Every feature, one caption each</h1>
  <p class="lede">Real game-client screenshots from the Chevron headless client self-test (<code>tools/run_client_test.sh</code> and <code>ClientSelfTest.java</code>) on v{MOD_VERSION} under Xvfb with Mesa software OpenGL. Tap any picture to open the full 1280×720 PNG. The complete PASS/FAIL log is in <a href="screenshots/client/result.txt">result.txt</a> and the guide is in <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/TESTING.md">TESTING.md</a>.</p>
  <div class="shot-summary">
    <strong>Automated client suite:</strong> {html.escape(head)}
    {fail_html}
  </div>
  <div class="shot-grid">
{chr(10).join(cards)}
  </div>
</main>
<footer class="footer">
  <div class="footer-inner">
    <div>
      <a class="brand" href="index.html#top"><span class="brand-mark"></span> CHEVRON</a>
      <p>Unofficial Stargate mod for Minecraft 1.21.1 on NeoForge. Made as a non-commercial fan project.</p>
    </div>
    <div class="footer-links">
      <a href="https://github.com/dirtymangotini-byte/stargate-mod">GitHub</a>
      <a href="index.html">Site</a>
      <a href="https://github.com/dirtymangotini-byte/stargate-mod/blob/main/TESTING.md">Testing</a>
    </div>
  </div>
</footer>
</body>
</html>
"""
    (DOCS / "gallery.html").write_text(page, encoding="utf-8")
    print(f"Gallery: {len(names)} screenshots -> {OUT_DIR.relative_to(ROOT)}")
    print(head)


if __name__ == "__main__":
    build()
