#!/usr/bin/env python3
"""Generate v0.23.0 defence, interface and computer assets: textures, blockstates, models, recipes, lang and loot."""
import json, pathlib, zlib, struct, random

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
A = RES / 'assets/chevron'
D = RES / 'data/chevron'
for p in ['blockstates', 'models/block', 'models/item', 'textures/block', 'textures/item']:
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
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(out)


def pal(base, accent=None, border=None, accent2=None, shade=None):
    def c(h):
        return ((h >> 16) & 255, (h >> 8) & 255, h & 255)
    accent = accent if accent is not None else base
    border = border if border is not None else base
    return {'base': c(base), 'accent': c(accent), 'border': c(border),
            'accent2': c(accent2 if accent2 is not None else accent),
            'shade': c(shade if shade is not None else base)}


def wjson(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + '\n')


block_textures = {
    'gate_interface': pal(0x386b7a, 0x7fe6ff, 0x16303a, 0xffd166, 0x2d5764),
}
for name, p in block_textures.items():
    png(A / 'textures/block' / f'{name}.png', p, seed=len(name) * 19 + sum(map(ord, name)))

item_colors = {
    'iris_basic': pal(0x7a8b99, 0xc6d6dd, 0x35414a, 0x8fe0e2, 0x60717c),
    'iris_advanced': pal(0x7a55e0, 0xffd166, 0x2e1a6e, 0xd0b8ff, 0x6040c0),
    'gdo': pal(0x4c8b6a, 0xa8f0c0, 0x1e3d2c, 0xffd166, 0x3b7054),
    'transceiver': pal(0x4a6b8f, 0x9fd0ff, 0x1f3044, 0xffd166, 0x395575),
    'gate_shield_emitter': pal(0x3f8fa8, 0xb8f4ff, 0x183d4a, 0xffd166, 0x316f84),
    'shield_bypass': pal(0x8f7a4a, 0xffe6a0, 0x3d311e, 0x7fe6ff, 0x756238),
}
for name, p in item_colors.items():
    png(A / 'textures/item' / f'{name}.png', p, seed=len(name) * 23 + sum(map(ord, name)))

wjson(A / 'models/block/gate_interface.json',
      {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'chevron:block/gate_interface'}})
wjson(A / 'blockstates/gate_interface.json', {'variants': {
    'facing=north': {'model': 'chevron:block/gate_interface', 'y': 0},
    'facing=east': {'model': 'chevron:block/gate_interface', 'y': 90},
    'facing=south': {'model': 'chevron:block/gate_interface', 'y': 180},
    'facing=west': {'model': 'chevron:block/gate_interface', 'y': 270},
}})
wjson(A / 'models/item/gate_interface.json', {'parent': 'chevron:block/gate_interface'})
for name in item_colors:
    wjson(A / 'models/item' / f'{name}.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'chevron:item/{name}'}})


def I(x):
    return {'item': x}


def shaped(name, pattern, key):
    wjson(D / 'recipe' / f'{name}.json', {
        'type': 'minecraft:crafting_shaped', 'category': 'misc',
        'pattern': pattern, 'key': {k: I(v) for k, v in key.items()},
        'result': {'count': 1, 'id': f'chevron:{name}'},
    })


def shapeless(name, inputs, count=1):
    wjson(D / 'recipe' / f'{name}.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': [I(v) for v in inputs],
        'result': {'count': count, 'id': f'chevron:{name}'},
    })


shaped('iris_basic', ['PRP', 'RCR', 'PRP'],
       {'P': 'chevron:naquadah_plate', 'R': 'minecraft:redstone', 'C': 'chevron:crystal'})
shaped('iris_advanced', ['NAM', 'MSM', 'NAM'],
       {'N': 'chevron:naquadah_plate', 'A': 'chevron:trinium_alloy', 'M': 'chevron:naquadria_alloy',
        'S': 'chevron:control_crystal'})
shaped('gdo', ['  R', ' C ', 'I  '],
       {'R': 'minecraft:redstone', 'C': 'chevron:crystal', 'I': 'chevron:naquadah_rod'})
shapeless('transceiver', ['chevron:gdo', 'chevron:naquadah_plate'])
shaped('gate_shield_emitter', ['PAP', 'ACA', 'PAP'],
       {'P': 'chevron:trinium_plate', 'A': 'chevron:naquadria_alloy', 'C': 'chevron:control_crystal'})
shaped('shield_bypass', [' P ', 'PRP', ' P '],
       {'P': 'chevron:trinium_plate', 'R': 'chevron:crystal'})
shaped('gate_interface', ['PRP', 'RCR', 'PIP'],
       {'P': 'chevron:naquadah_plate', 'R': 'minecraft:redstone', 'C': 'chevron:control_crystal',
        'I': 'minecraft:iron_ingot'})

wjson(D / 'loot_table/blocks/gate_interface.json', {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'chevron:gate_interface'}],
               'conditions': [{'condition': 'minecraft:survives_explosion'}]}],
    'random_sequence': 'chevron:blocks/gate_interface',
})

lang_path = A / 'lang/en_us.json'
lang = json.loads(lang_path.read_text())
lang.update({
    'block.chevron.gate_interface': 'Gate Interface',
    'item.chevron.iris_basic': 'Iris Emitter (Basic)',
    'item.chevron.iris_advanced': 'Iris Emitter (Advanced)',
    'item.chevron.gdo': 'Garage Door Opener (GDO)',
    'item.chevron.transceiver': 'Field Transceiver',
    'item.chevron.gate_shield_emitter': 'Gate Shield Emitter',
    'item.chevron.shield_bypass': 'Shield Bypass Transponder',
    'tooltip.chevron.iris_emitter': 'Iris tier %s, heat limit %s. Each move adds heat; burns out at the limit.',
    'tooltip.chevron.gdo': 'Iris code: %s. Use on a gate to open; sneak-use to close.',
    'tooltip.chevron.gate_shield': 'Use on a Stargate to raise or lower its shield.',
    'tooltip.chevron.shield_bypass': 'Carry to dial and travel through a raised gate shield.',
    'message.chevron.iris_emitter_installed': 'Iris emitter installed: tier %s, heat limit %s.',
    'message.chevron.iris_emitter_worse': 'This iris is already the same tier or better.',
    'message.chevron.gdo_accept': 'GDO accepted (%s). Iris open.',
    'message.chevron.gdo_close': 'GDO close (%s). Iris closed.',
    'message.chevron.gdo_deny': 'GDO denied (%s). Wrong code.',
    'message.chevron.gdo_code': 'GDO code: %s.',
    'message.chevron.transceiver_code': 'Transceiver code: %s.',
    'message.chevron.gate_shield_on': 'Gate shield raised. Travel and dials need a bypass.',
    'message.chevron.gate_shield_off': 'Gate shield lowered.',
    'message.chevron.shield_blocked': 'The gate shield blocks you. Carry a shield bypass transponder.',
    'message.chevron.interface_mode': 'Interface mode: %s, signal=%s, gate=%s.',
    'message.chevron.shield_guest_denied': 'Only the shield owner, a guest or an operator can use this core.',
    'message.chevron.shield_keep_on': 'City shield core will keep its chunk loaded while raised.',
    'message.chevron.shield_keep_off': 'City shield core will not keep its chunk loaded.',
    'message.chevron.shield_guest_added': 'Added shield guest %s.',
    'message.chevron.shield_guest_removed': 'Removed shield guest %s.',
    'message.chevron.shield_guest_missing': 'Shield guest %s was not on the list.',
    'message.chevron.shield_not_found': 'No City Shield Core within 8 blocks.',
    'message.chevron.gate_returned': 'Returned to your previous position.',
    'message.chevron.gate_no_previous': 'No previous gate position is saved.',
    'jei.chevron.gate_interface': 'Gate Interface: place facing a gate. Holds FE. Right-click cycles seven modes: segment, chevron, wormhole, iris, rotation, incoming and power. Gives a redstone and comparator signal 0 to 15.',
    'jei.chevron.iris_emitter': 'Iris Emitter: use on a Stargate to install or upgrade its iris. Tier 1 has low heat and wears out; tier 2 holds more heat. Redstone signal 0 to 15 sets iris openness.',
    'jei.chevron.gdo': 'GDO and Transceiver: carry a code and use on a gate to open the iris; sneak-use to close. The gate accepts, denies or closes and replies to the traveller.',
    'jei.chevron.gate_shield': 'Gate Shield Emitter: use on a gate to toggle its shield. A Shield Bypass Transponder lets the carrier dial and travel through.',
})
lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
print('v0.23.0 assets generated')
