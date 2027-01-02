#!/usr/bin/env python3
"""Generate v0.27.0 assets: the FE defence turret and Lantean decor blocks."""
import json, pathlib, zlib, struct, random

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
A = RES / 'assets/chevron'
D = RES / 'data/chevron'
for p in ['blockstates', 'models/block', 'models/item', 'textures/block']:
    (A / p).mkdir(parents=True, exist_ok=True)
for p in ['recipe', 'loot_table/blocks']:
    (D / p).mkdir(parents=True, exist_ok=True)


def png(path, colors, seed=1, size=(16, 16), glass=False):
    w, h = size
    rnd = random.Random(seed)
    rows = []
    for y in range(h):
        row = bytearray([0])
        for x in range(w):
            edge = x in (0, w - 1) or y in (0, h - 1)
            c = colors['border'] if edge else colors['base']
            alpha = 255
            if not edge:
                if (x + y) % 7 == 0:
                    c = colors.get('accent', c)
                if (x * 3 + y * 5) % 11 == 0:
                    c = colors.get('accent2', c)
                if rnd.random() < 0.08:
                    c = colors.get('shade', c)
                if glass and (x + y) % 3 != 0:
                    alpha = 170
            row += bytes((*c, alpha))
        rows.append(bytes(row))
    raw = b''.join(rows)

    def chunk(tag, data):
        return struct.pack('>I', len(data)) + tag + data + struct.pack('>I', zlib.crc32(tag + data) & 0xffffffff)
    path.write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)) +
                     chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n')


block_palettes = {
    'defence_turret': ({'base': (88, 104, 116), 'border': (34, 42, 50), 'accent': (196, 224, 236), 'accent2': (224, 164, 72), 'shade': (62, 76, 88)}, 201),
    'lantean_pillar': ({'base': (76, 150, 168), 'border': (28, 56, 68), 'accent': (140, 224, 236), 'accent2': (232, 204, 128), 'shade': (54, 108, 124)}, 202),
    'lantean_glass': ({'base': (150, 226, 232), 'border': (72, 146, 162), 'accent': (226, 252, 252), 'accent2': (112, 196, 208), 'shade': (126, 204, 214)}, 203),
    'lantean_tile': ({'base': (108, 124, 134), 'border': (42, 54, 62), 'accent': (168, 212, 222), 'accent2': (206, 178, 104), 'shade': (78, 94, 104)}, 204),
}
for name, (pal, seed) in block_palettes.items():
    png(A / f'textures/block/{name}.png', pal, seed, glass=(name == 'lantean_glass'))

# Models
write_json(A / 'models/block/defence_turret.json', {
    'parent': 'minecraft:block/cube_all', 'textures': {'all': 'chevron:block/defence_turret'}
})
write_json(A / 'models/block/lantean_pillar.json', {
    'parent': 'minecraft:block/cube_column',
    'textures': {'end': 'chevron:block/lantean_pillar', 'side': 'chevron:block/lantean_pillar'}
})
for name in ['lantean_glass', 'lantean_tile']:
    write_json(A / 'models/block' / f'{name}.json', {
        'parent': 'minecraft:block/cube_all', 'textures': {'all': f'chevron:block/{name}'}
    })
for name in ['defence_turret', 'lantean_pillar', 'lantean_glass', 'lantean_tile']:
    write_json(A / 'models/item' / f'{name}.json', {'parent': f'chevron:block/{name}'})

# Blockstates
variants = {}
for facing in ['north', 'south', 'east', 'west']:
    for lit in ['false', 'true']:
        variants[f'facing={facing},lit={lit}'] = {'model': 'chevron:block/defence_turret'}
write_json(A / 'blockstates/defence_turret.json', {'variants': variants})
write_json(A / 'blockstates/lantean_pillar.json', {'variants': {
    'axis=y': {'model': 'chevron:block/lantean_pillar'},
    'axis=z': {'model': 'chevron:block/lantean_pillar', 'x': 90},
    'axis=x': {'model': 'chevron:block/lantean_pillar', 'x': 90, 'y': 90},
}})
for name in ['lantean_glass', 'lantean_tile']:
    write_json(A / 'blockstates' / f'{name}.json', {'variants': {'': {'model': f'chevron:block/{name}'}}})


def shaped(name, pattern, key, result, count=1, category='misc'):
    write_json(D / 'recipe' / f'{name}.json', {
        'type': 'minecraft:crafting_shaped', 'category': category, 'pattern': pattern,
        'key': {k: {'item': v} for k, v in key.items()},
        'result': {'count': count, 'id': result}
    })


def shapeless(name, ingredients, result, count=1, category='misc'):
    write_json(D / 'recipe' / f'{name}.json', {
        'type': 'minecraft:crafting_shapeless', 'category': category,
        'ingredients': [{'item': i} for i in ingredients],
        'result': {'count': count, 'id': result}
    })


shaped('defence_turret', ['NTN', 'RCR', 'NNN'],
       {'N': 'chevron:refined_naquadah', 'T': 'chevron:trinium_alloy',
        'R': 'minecraft:redstone_block', 'C': 'chevron:control_crystal'},
       'chevron:defence_turret')
shaped('lantean_pillar', ['A', 'A'], {'A': 'chevron:atlantis_wall'}, 'chevron:lantean_pillar', 4, 'building')
shaped('lantean_tile', ['FF', 'FF'], {'F': 'chevron:atlantis_floor'}, 'chevron:lantean_tile', 4, 'building')
shapeless('lantean_glass', ['chevron:atlantis_light', 'minecraft:glass'], 'chevron:lantean_glass', 2, 'building')

for name in ['defence_turret', 'lantean_pillar', 'lantean_glass', 'lantean_tile']:
    write_json(D / 'loot_table/blocks' / f'{name}.json', {
        'type': 'minecraft:block', 'pools': [{
            'rolls': 1, 'bonus_rolls': 0.0,
            'entries': [{'type': 'minecraft:item', 'name': f'chevron:{name}'}],
            'conditions': [{'condition': 'minecraft:survives_explosion'}]
        }], 'random_sequence': f'chevron:blocks/{name}'
    })

# Block tags
for tag_path in ['data/chevron/tags/block/mineable/pickaxe.json', 'data/minecraft/tags/block/mineable/pickaxe.json',
                 'data/chevron/tags/block/needs_iron_tool.json', 'data/minecraft/tags/block/needs_iron_tool.json',
                 'data/chevron/tags/block/needs_stone_tool.json', 'data/minecraft/tags/block/needs_stone_tool.json']:
    path = RES / tag_path
    if not path.exists():
        continue
    data = json.loads(path.read_text())
    add = ['chevron:defence_turret', 'chevron:lantean_pillar', 'chevron:lantean_tile']
    if 'needs_stone' in tag_path:
        add = ['chevron:lantean_glass']
    if 'needs_iron' in tag_path:
        add = ['chevron:defence_turret', 'chevron:lantean_pillar', 'chevron:lantean_tile']
    for value in add:
        if value not in data['values']:
            data['values'].append(value)
    write_json(path, data)

# Language
lang_path = A / 'lang/en_us.json'
lang = json.loads(lang_path.read_text())
lang.update({
    'block.chevron.defence_turret': 'Defence Turret',
    'item.chevron.defence_turret': 'Defence Turret',
    'block.chevron.lantean_pillar': 'Lantean Pillar',
    'item.chevron.lantean_pillar': 'Lantean Pillar',
    'block.chevron.lantean_glass': 'Lantean Glass Panel',
    'item.chevron.lantean_glass': 'Lantean Glass Panel',
    'block.chevron.lantean_tile': 'Lantean Floor Tile',
    'item.chevron.lantean_tile': 'Lantean Floor Tile',
    'message.chevron.turret_status': 'Defence Turret: %s/%s FE. Fires at hostile mobs within %s blocks for %s FE per shot.',
    'jei.chevron.defence_turret': 'Defence Turret: holds FE and fires at hostile mobs within 12 blocks for 200 FE per shot. Right-click to read its status.',
})
write_json(lang_path, lang)
print('v0.27.0 assets generated')
