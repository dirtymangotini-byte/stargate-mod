#!/usr/bin/env python3
"""Generate v0.24.0 transit assets: textures, blockstates, models, recipes, loot, lang and ring sounds."""
import json, pathlib, zlib, struct, random, subprocess, shutil

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
A = RES / 'assets/chevron'
D = RES / 'data/chevron'
for p in ['blockstates', 'models/block', 'models/item', 'textures/block', 'textures/item', 'sounds']:
    (A / p).mkdir(parents=True, exist_ok=True)
for p in ['recipe', 'loot_table/blocks']:
    (D / p).mkdir(parents=True, exist_ok=True)


def png(path, colors, seed=1, size=(16, 16)):
    w, h = size
    rnd = random.Random(seed)
    rows = []
    for y in range(h):
        row = bytearray([0])
        for x in range(w):
            edge = x in (0, w - 1) or y in (0, h - 1)
            c = colors['border'] if edge else colors['base']
            if not edge:
                if (x + y) % 7 == 0:
                    c = colors.get('accent', c)
                if (x * 3 + y * 5) % 11 == 0:
                    c = colors.get('accent2', c)
                if rnd.random() < 0.08:
                    c = colors.get('shade', c)
            row += bytes((*c, 255))
        rows.append(bytes(row))
    raw = b''.join(rows)

    def chunk(tag, data):
        return struct.pack('>I', len(data)) + tag + data + struct.pack('>I', zlib.crc32(tag + data) & 0xffffffff)
    out = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)) + \
        chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b'')
    path.write_bytes(out)


def pal(base, accent=None, border=None, accent2=None, shade=None):
    def c(h):
        return ((h >> 16) & 255, (h >> 8) & 255, h & 255)
    return {'base': c(base), 'accent': c(accent if accent is not None else base),
            'border': c(border if border is not None else base),
            'accent2': c(accent2 if accent2 is not None else (accent if accent is not None else base)),
            'shade': c(shade if shade is not None else base)}


def wjson(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + '\n')


block_textures = {
    'supergate': pal(0x24313f, 0x62d7ff, 0x0d141c, 0xffd166, 0x1c2835),
    'supergate_frame': pal(0x4d6b7a, 0xbfefff, 0x182a33, 0xffd166, 0x3c5664),
    'ancient_rings_off': pal(0x566d7c, 0xbfe9f2, 0x1d2d38, 0x9fd8e8, 0x425560),
    'ancient_rings_on': pal(0x6fa9bb, 0xffffff, 0x235069, 0x7fe6ff, 0x4f8ea3),
    'goauld_rings_off': pal(0x7a5e2f, 0xd8b56a, 0x2e2210, 0xa88442, 0x5f4924),
    'goauld_rings_on': pal(0xb08636, 0xffe6a0, 0x513a12, 0xffc94d, 0x8e6b28),
    'ring_panel': pal(0x2f5866, 0x8fe8ff, 0x11242d, 0xffd166, 0x244652),
    'puddle_jumper_dhd': pal(0x486b78, 0xaef0ff, 0x18303a, 0xffd166, 0x395663),
}
for i, (name, p) in enumerate(block_textures.items()):
    png(A / 'textures/block' / f'{name}.png', p, seed=len(name) * 17 + i * 31)

item_colors = {
    'ring_remote': pal(0x4a6b8f, 0x9fd0ff, 0x1f3044, 0xffd166, 0x395575),
    'ring_dimensional_module': pal(0x6a4fb0, 0xe0c8ff, 0x2b1e4a, 0x7fe6ff, 0x523b8a),
    'ship_cloak': pal(0x2f6f8a, 0x9ff0ff, 0x102c3a, 0xffffff, 0x23596f),
}
for i, (name, p) in enumerate(item_colors.items()):
    png(A / 'textures/item' / f'{name}.png', p, seed=len(name) * 29 + i * 13)

for name in ['supergate_frame', 'ring_panel', 'puddle_jumper_dhd']:
    wjson(A / 'models/block' / f'{name}.json',
          {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'chevron:block/{name}'}})
    wjson(A / 'blockstates' / f'{name}.json', {'variants': {'': {'model': f'chevron:block/{name}'}}})
    wjson(A / 'models/item' / f'{name}.json', {'parent': f'chevron:block/{name}'})

for name in ['ancient_rings', 'goauld_rings']:
    for active in ('off', 'on'):
        wjson(A / 'models/block' / f'{name}_{active}.json',
              {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'chevron:block/{name}_{active}'}})
    wjson(A / 'blockstates' / f'{name}.json', {'variants': {
        'active=false': {'model': f'chevron:block/{name}_off'},
        'active=true': {'model': f'chevron:block/{name}_on'}}})
    wjson(A / 'models/item' / f'{name}.json', {'parent': f'chevron:block/{name}_off'})

wjson(A / 'models/block/supergate.json',
      {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'chevron:block/supergate'}})
wjson(A / 'models/item/supergate.json', {'parent': 'chevron:block/supergate'})
wjson(A / 'blockstates/supergate.json', {'variants': {
    f'facing={f},lit={lit},variant={v}': {'model': 'chevron:block/supergate'}
    for f in ['north', 'east', 'south', 'west'] for lit in ['false', 'true'] for v in range(3)}})

for name in item_colors:
    wjson(A / 'models/item' / f'{name}.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'chevron:item/{name}'}})


def I(x):
    return {'item': x}


def shaped(name, pattern, key, count=1):
    wjson(D / 'recipe' / f'{name}.json', {
        'type': 'minecraft:crafting_shaped', 'category': 'misc',
        'pattern': pattern, 'key': {k: I(v) for k, v in key.items()},
        'result': {'count': count, 'id': f'chevron:{name}'},
    })


def shapeless(name, inputs, count=1):
    wjson(D / 'recipe' / f'{name}.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': [I(v) for v in inputs],
        'result': {'count': count, 'id': f'chevron:{name}'},
    })


shaped('supergate', ['AEA', 'ECE', 'AXA'],
       {'A': 'chevron:naquadria_alloy', 'E': 'chevron:naquadah_plate', 'C': 'chevron:control_crystal',
        'X': 'chevron:supergate_frame'})
shaped('supergate_frame', ['PPP', 'PCP', 'PPP'],
       {'P': 'chevron:trinium_plate', 'C': 'chevron:naquadria_alloy'}, count=8)
shaped('ancient_rings', [' C ', 'CIC', ' N '],
       {'C': 'chevron:crystal', 'I': 'chevron:iris_plate', 'N': 'chevron:naquadah_alloy'})
shaped('goauld_rings', [' G ', 'GIG', ' N '],
       {'G': 'minecraft:gold_ingot', 'I': 'chevron:iris_plate', 'N': 'chevron:naquadah_alloy'})
shaped('ring_panel', ['PPP', 'PCP', 'PRP'],
       {'P': 'chevron:naquadah_plate', 'C': 'chevron:control_crystal', 'R': 'minecraft:redstone'})
shaped('ring_remote', [' R ', ' C ', 'N  '],
       {'R': 'minecraft:redstone', 'C': 'chevron:control_crystal', 'N': 'chevron:naquadah_rod'})
shaped('ring_dimensional_module', ['GCG', 'CNC', 'GCG'],
       {'G': 'minecraft:gold_ingot', 'C': 'chevron:crystal', 'N': 'chevron:naquadria_alloy'})
shaped('ship_cloak', ['ACA', 'CZC', 'ACA'],
       {'A': 'chevron:trinium_alloy', 'C': 'chevron:control_crystal', 'Z': 'chevron:crystal'})
shaped('puddle_jumper_dhd', ['PCP', 'PDP', 'P P'],
       {'P': 'chevron:naquadah_plate', 'C': 'chevron:control_crystal', 'D': 'chevron:dhd'})
shapeless('puddle_jumper_dhd', ['chevron:dhd', 'chevron:naquadah_plate'])

for name in ['supergate', 'supergate_frame', 'ancient_rings', 'goauld_rings', 'ring_panel', 'puddle_jumper_dhd']:
    wjson(D / 'loot_table/blocks' / f'{name}.json', {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'chevron:{name}'}],
                   'conditions': [{'condition': 'minecraft:survives_explosion'}]}],
        'random_sequence': f'chevron:blocks/{name}',
    })

lang_path = A / 'lang/en_us.json'
lang = json.loads(lang_path.read_text())
lang.update({
    'block.chevron.supergate': 'Supergate',
    'block.chevron.supergate_frame': 'Supergate Frame',
    'block.chevron.ancient_rings': 'Ancient Transport Rings',
    'block.chevron.goauld_rings': "Goa'uld Transport Rings",
    'block.chevron.ring_panel': 'Ring Panel',
    'block.chevron.puddle_jumper_dhd': 'Puddle Jumper DHD',
    'item.chevron.ring_remote': 'Ring Remote',
    'item.chevron.ring_dimensional_module': 'Ring Dimensional Module',
    'item.chevron.ship_cloak': 'Ship Cloak Module',
    'container.chevron.rings_pairing': 'Transport Rings Pairing',
    'container.chevron.puddle_jumper_dhd': 'Puddle Jumper DHD',
    'tooltip.chevron.ring_remote': 'Stored ring address: %s. Sneak-use on a ring to store its address; use to open pairing.',
    'tooltip.chevron.ring_module': 'Install on a ring platform to allow links across dimensions.',
    'tooltip.chevron.ship_cloak': 'Use on a ship to toggle cloak mode. Each second cloaked drains ZPM charge.',
    'tooltip.chevron.supergate': 'Large ring multiblock with 9 chevrons. Needs a ZPM to dial and closes slowly.',
    'message.chevron.rings_started': 'Transport rings charging.',
    'message.chevron.rings_busy': 'Transport rings are busy.',
    'message.chevron.rings_no_pair': 'No linked ring platform found.',
    'message.chevron.rings_panel_none': 'No ring platform within range.',
    'message.chevron.rings_access_denied': 'The ring access list does not include you.',
    'message.chevron.rings_need_glyph': 'Glyph dialing is on. Store a ring address on a Ring Remote and hold it.',
    'message.chevron.rings_bad_glyph': 'That glyph address does not match a linked ring.',
    'message.chevron.rings_remote_stored': 'Ring address stored: %s.',
    'message.chevron.rings_module_installed': 'Dimensional module installed. Cross-dimension links are now allowed.',
    'message.chevron.rings_module_present': 'This ring already has a dimensional module.',
    'message.chevron.supergate_incomplete': 'The Supergate frame is incomplete. Build the full ring around the core.',
    'message.chevron.supergate_nine_only': 'A Supergate needs a 9-chevron address.',
    'message.chevron.supergate_zpm_required': 'A Supergate needs a charged ZPM to dial.',
    'message.chevron.ship_cloak_on': 'Ship cloak on. ZPM charge pays for every second.',
    'message.chevron.ship_cloak_off': 'Ship cloak off.',
    'message.chevron.ship_cloak_no_power': 'Ship cloak needs a charged ZPM.',
    'message.chevron.ship_cloak_disabled': 'Ship cloak is disabled on this server.',
    'subtitles.chevron.rings_ancient': 'Ancient rings activate',
    'subtitles.chevron.rings_goauld': "Goa'uld rings activate",
    'jei.chevron.supergate': 'Supergate: a large square ring multiblock around a Supergate core. Frame radius is configurable. It has 9 chevrons, needs a ZPM to dial, closes slowly and lets ships pass.',
    'jei.chevron.ancient_rings': 'Ancient Transport Rings: right-click to activate and move to a linked ring. Use a Ring Panel or Ring Remote for the pairing screen, access list and glyph mode.',
    'jei.chevron.goauld_rings': "Goa'uld Transport Rings: right-click to activate and move to a linked ring. Use a Ring Panel or Ring Remote for the pairing screen, access list and glyph mode.",
    'jei.chevron.ring_panel': 'Ring Panel: opens the Transport Rings pairing screen for the nearest ring platform.',
    'jei.chevron.puddle_jumper_dhd': 'Puddle Jumper DHD: a DHD with a much larger dial radius so it can dial from inside the ship.',
    'jei.chevron.ship_cloak': 'Ship Cloak Module: use on a ship to toggle cloak mode. A cloaked ship is hidden and costs ZPM charge each second.',
})
lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')

# Fresh ring sounds: ancient glassy chime, Goa'uld deep metal tomb.
ffmpeg = shutil.which('ffmpeg') or '/opt/freebuff/ffmpeg/b6.1.1/ffmpeg'
def sound(name, expr):
    out = A / 'sounds' / f'{name}.ogg'
    cmd = [ffmpeg, '-y', '-loglevel', 'error', '-f', 'lavfi', '-i', expr,
           '-c:a', 'libvorbis', '-q:a', '4', str(out)]
    try:
        subprocess.run(cmd, check=True)
    except Exception as e:
        print('sound failed', name, e)
        src = A / 'sounds' / 'rings_teleport.ogg'
        if src.exists():
            shutil.copyfile(src, out)

sound('rings_ancient', "sine=frequency=660:duration=1.4,volume=0.5,afade=t=out:st=0.3:d=1.1")
sound('rings_goauld', "sine=frequency=140:duration=1.6,volume=0.7,afade=t=out:st=0.4:d=1.2")

# Add the new blocks to the pickaxe mineable tag.
tag_path = D / 'tags/block/mineable/pickaxe.json'
try:
    tag = json.loads(tag_path.read_text())
    vals = tag.setdefault('values', [])
    for n in ['supergate', 'supergate_frame', 'ancient_rings', 'goauld_rings', 'ring_panel', 'puddle_jumper_dhd']:
        v = f'chevron:{n}'
        if v not in vals:
            vals.append(v)
    tag_path.write_text(json.dumps(tag, indent=2) + '\n')
except Exception as e:
    print('tag skip', e)

print('v0.24.0 assets generated')
