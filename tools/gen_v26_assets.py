#!/usr/bin/env python3
"""Generate v0.26.0 endgame and API assets: textures, models, recipes, loot, dimension and lang."""
import json, pathlib, zlib, struct, random, copy

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
A = RES / 'assets/chevron'
D = RES / 'data/chevron'
for p in ['blockstates', 'models/block', 'models/item', 'textures/block', 'textures/item']:
    (A / p).mkdir(parents=True, exist_ok=True)
for p in ['recipe', 'loot_table/blocks', 'loot_table/chests', 'dimension', 'dimension_type', 'worldgen/biome']:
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
    path.write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)) +
                     chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n')


def item_model(name, texture=None):
    write_json(A / 'models/item' / f'{name}.json', {
        'parent': 'minecraft:item/generated',
        'textures': {'layer0': f'chevron:item/{texture or name}'}
    })


BLOCK_NAMES = ['control_chair', 'expedition_beacon_one', 'expedition_beacon_two', 'expedition_beacon_three',
               'expedition_rest', 'expedition_cache', 'dungeon_run']

# ---- Textures ----
item_palettes = {
    'gene_scanner': ({'base': (72, 132, 164), 'border': (28, 52, 74), 'accent': (140, 224, 240), 'accent2': (232, 208, 120), 'shade': (40, 84, 108)}, 101),
    'gene_therapy': ({'base': (150, 214, 176), 'border': (40, 82, 60), 'accent': (230, 255, 238), 'accent2': (88, 170, 124), 'shade': (96, 148, 118)}, 102),
    'address_fragment_one': ({'base': (214, 184, 118), 'border': (104, 78, 36), 'accent': (250, 226, 166), 'accent2': (168, 126, 60), 'shade': (138, 102, 50)}, 103),
    'address_fragment_two': ({'base': (108, 170, 196), 'border': (36, 72, 92), 'accent': (198, 238, 248), 'accent2': (68, 122, 148), 'shade': (64, 108, 128)}, 104),
    'address_fragment_three': ({'base': (182, 92, 76), 'border': (78, 32, 26), 'accent': (248, 160, 128), 'accent2': (134, 56, 44), 'shade': (116, 54, 44)}, 105),
    'hidden_address': ({'base': (210, 178, 80), 'border': (94, 64, 22), 'accent': (255, 244, 176), 'accent2': (162, 118, 42), 'shade': (138, 98, 36)}, 106),
}
for name, (pal, seed) in item_palettes.items():
    png(A / f'textures/item/{name}.png', pal, seed)

block_palettes = {
    'control_chair': ({'base': (72, 112, 132), 'border': (30, 46, 58), 'accent': (120, 200, 220), 'accent2': (228, 198, 104), 'shade': (48, 74, 88)}, 111),
    'expedition_beacon': ({'base': (126, 88, 52), 'border': (46, 30, 18), 'accent': (248, 172, 66), 'accent2': (220, 110, 44), 'shade': (80, 54, 32)}, 112),
    'expedition_rest': ({'base': (96, 164, 156), 'border': (32, 62, 62), 'accent': (188, 244, 228), 'accent2': (62, 118, 112), 'shade': (66, 112, 108)}, 113),
    'expedition_cache': ({'base': (170, 132, 58), 'border': (64, 44, 18), 'accent': (255, 224, 122), 'accent2': (214, 96, 52), 'shade': (118, 86, 36)}, 114),
    'dungeon_run': ({'base': (104, 74, 132), 'border': (40, 26, 54), 'accent': (196, 152, 240), 'accent2': (230, 204, 122), 'shade': (66, 46, 88)}, 115),
}
for name, (pal, seed) in block_palettes.items():
    png(A / f'textures/block/{name}.png', pal, seed)
png(A / 'textures/item/dormant_ship_spawn_egg.png',
    {'base': (118, 158, 172), 'border': (44, 62, 74), 'accent': (232, 200, 120), 'accent2': (86, 124, 140), 'shade': (72, 104, 118)}, 118)
png(A / 'textures/block/expedition_beacon_two.png', block_palettes['expedition_beacon'][0], 116)
png(A / 'textures/block/expedition_beacon_three.png', block_palettes['expedition_beacon'][0], 117)

# ---- Models and blockstates ----
block_textures = {
    'control_chair': 'control_chair', 'expedition_beacon_one': 'expedition_beacon',
    'expedition_beacon_two': 'expedition_beacon_two', 'expedition_beacon_three': 'expedition_beacon_three',
    'expedition_rest': 'expedition_rest', 'expedition_cache': 'expedition_cache', 'dungeon_run': 'dungeon_run',
}
for name, tex in block_textures.items():
    write_json(A / 'models/block' / f'{name}.json', {
        'parent': 'minecraft:block/cube_all', 'textures': {'all': f'chevron:block/{tex}'}
    })
    write_json(A / 'models/item' / f'{name}.json', {'parent': f'chevron:block/{name}'})
    if name == 'expedition_cache':
        write_json(A / 'blockstates' / f'{name}.json', {'variants': {
            'open=false': {'model': f'chevron:block/{name}'},
            'open=true': {'model': f'chevron:block/{name}'}}})
    else:
        write_json(A / 'blockstates' / f'{name}.json', {'variants': {'': {'model': f'chevron:block/{name}'}}})

for name in ['gene_scanner', 'gene_therapy', 'address_fragment_one', 'address_fragment_two',
             'address_fragment_three', 'hidden_address', 'dormant_ship_spawn_egg']:
    item_model(name)

# ---- Recipes ----
def shaped(name, pattern, key, result):
    write_json(D / 'recipe' / f'{name}.json', {
        'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern,
        'key': {k: {'item': v} for k, v in key.items()},
        'result': {'count': 1, 'id': result}
    })


def shapeless(name, ingredients, result, count=1):
    write_json(D / 'recipe' / f'{name}.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': [{'item': i} for i in ingredients],
        'result': {'count': count, 'id': result}
    })


shaped('gene_scanner', ['IRI', 'RCR', 'IRI'], {'I': 'minecraft:iron_ingot', 'R': 'minecraft:redstone', 'C': 'chevron:crystal'}, 'chevron:gene_scanner')
shapeless('gene_therapy', ['chevron:crystal', 'minecraft:glowstone_dust', 'chevron:naquadah_nugget'], 'chevron:gene_therapy')
shapeless('hidden_address', ['chevron:address_fragment_one', 'chevron:address_fragment_two', 'chevron:address_fragment_three'], 'chevron:hidden_address')
shaped('control_chair', ['QQQ', 'QCQ', 'QNQ'], {'Q': 'minecraft:quartz_block', 'C': 'chevron:control_crystal', 'N': 'chevron:naquadah_ingot'}, 'chevron:control_chair')
shaped('dungeon_run', ['OSO', 'SRS', 'OSO'], {'O': 'minecraft:obsidian', 'S': 'chevron:naquadah_ingot', 'R': 'minecraft:redstone'}, 'chevron:dungeon_run')
for i, beacon in enumerate(['expedition_beacon_one', 'expedition_beacon_two', 'expedition_beacon_three']):
    shaped(beacon, [' T ', 'TGT', ' T '], {'T': 'chevron:trinium_ingot', 'G': 'minecraft:glowstone'}, f'chevron:{beacon}')
shaped('expedition_rest', [' S ', 'SCS', ' S '], {'S': 'chevron:abydos_sandstone', 'C': 'chevron:crystal'}, 'chevron:expedition_rest')
shapeless('expedition_cache', ['minecraft:chest', 'chevron:star_shard', 'chevron:trinium_ingot'], 'chevron:expedition_cache')

# ---- Block loot tables ----
for name in BLOCK_NAMES:
    write_json(D / 'loot_table/blocks' / f'{name}.json', {
        'type': 'minecraft:block',
        'pools': [{'bonus_rolls': 0.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
                   'entries': [{'type': 'minecraft:item', 'name': f'chevron:{name}'}], 'rolls': 1.0}],
        'random_sequence': f'chevron:blocks/{name}'
    })

# ---- Chest loot ----
base_landmark = json.loads((D / 'loot_table/chests/landmark.json').read_text())
for world, fragment in [('abydos', 'address_fragment_one'), ('lantea', 'address_fragment_two')]:
    data = copy.deepcopy(base_landmark)
    data['pools'].append({
        'rolls': 1.0, 'bonus_rolls': 0.0,
        'entries': [{'type': 'minecraft:item', 'name': f'chevron:{fragment}', 'weight': 1}]
    })
    write_json(D / f'loot_table/chests/landmark_{world}.json', data)

write_json(D / 'loot_table/chests/expedition_reward.json', {
    'type': 'minecraft:chest',
    'pools': [{
        'rolls': {'type': 'minecraft:uniform', 'min': 2.0, 'max': 3.0}, 'bonus_rolls': 0.0,
        'entries': [
            {'type': 'minecraft:item', 'name': 'chevron:naquadah_ingot', 'weight': 8},
            {'type': 'minecraft:item', 'name': 'chevron:trinium_ingot', 'weight': 6},
            {'type': 'minecraft:item', 'name': 'chevron:crystal', 'weight': 5},
            {'type': 'minecraft:item', 'name': 'chevron:star_shard', 'weight': 3},
            {'type': 'minecraft:item', 'name': 'chevron:galaxy_record', 'weight': 2}
        ]
    }]
})

# ---- Expedition dimension, type and biome ----
write_json(D / 'dimension/expedition.json', {
    'type': 'chevron:expedition',
    'generator': {
        'type': 'minecraft:noise', 'settings': 'minecraft:large_biomes',
        'biome_source': {'type': 'minecraft:fixed', 'biome': 'chevron:expedition_ruins'}
    }
})
dim_type = json.loads((D / 'dimension_type/tempest.json').read_text())
dim_type.update({'fixed_time': 6000, 'ambient_light': 0.15, 'natural': True, 'effects': 'minecraft:overworld'})
write_json(D / 'dimension_type/expedition.json', dim_type)
biome = json.loads((D / 'worldgen/biome/tempest_storm.json').read_text())
biome['has_precipitation'] = False
biome['temperature'] = 0.8
biome['effects']['sky_color'] = 0x8FA6C8
biome['effects']['fog_color'] = 0x6D7C92
biome['effects']['water_color'] = 0x3F76E4
biome['effects']['water_fog_color'] = 0x50533
write_json(D / 'worldgen/biome/expedition_ruins.json', biome)

# ---- Language ----
lang_path = A / 'lang/en_us.json'
lang = json.loads(lang_path.read_text())
lang.update({
    'block.chevron.control_chair': 'Ancient Control Chair',
    'item.chevron.control_chair': 'Ancient Control Chair',
    'block.chevron.expedition_beacon_one': 'Expedition Wave Beacon I',
    'item.chevron.expedition_beacon_one': 'Expedition Wave Beacon I',
    'block.chevron.expedition_beacon_two': 'Expedition Wave Beacon II',
    'item.chevron.expedition_beacon_two': 'Expedition Wave Beacon II',
    'block.chevron.expedition_beacon_three': 'Expedition Wave Beacon III',
    'item.chevron.expedition_beacon_three': 'Expedition Wave Beacon III',
    'block.chevron.expedition_rest': 'Expedition Rest Point',
    'item.chevron.expedition_rest': 'Expedition Rest Point',
    'block.chevron.expedition_cache': 'Expedition Relic Cache',
    'item.chevron.expedition_cache': 'Expedition Relic Cache',
    'block.chevron.dungeon_run': 'Seeded Dungeon Run Block',
    'item.chevron.dungeon_run': 'Seeded Dungeon Run Block',
    'item.chevron.gene_scanner': 'Gene Scanner',
    'item.chevron.gene_therapy': 'Gene Therapy',
    'item.chevron.address_fragment_one': 'Address Fragment I (Abydos)',
    'item.chevron.address_fragment_two': 'Address Fragment II (Lantea)',
    'item.chevron.address_fragment_three': 'Address Fragment III (Chulak)',
    'item.chevron.hidden_address': 'Hidden Address Slate',
    'entity.chevron.dormant_ship': 'Dormant Ancient Ship',
    'item.chevron.dormant_ship_spawn_egg': 'Dormant Ancient Ship Spawn Egg',
    'tooltip.chevron.gene_scanner': 'Use on a player to read the Ancient gene trait.',
    'tooltip.chevron.gene_therapy': 'Grants gene access for %s. Then it wears off.',
    'tooltip.chevron.address_fragment': 'Address fragment %s of 3. Found at the %s.',
    'tooltip.chevron.fragment_abydos': 'Abydos pyramid landmark chest',
    'tooltip.chevron.fragment_lantea': 'Lantea Atlantis landmark chest',
    'tooltip.chevron.fragment_chulak': 'Chulak Arena Champion drop',
    'tooltip.chevron.hidden_address': 'Use or craft from all three fragments to learn the hidden address.',
    'screen.chevron.dungeon_run': 'Seeded Dungeon Run',
    'message.chevron.gene_locked': 'This place answers only to the Ancient gene.',
    'message.chevron.gene_therapy_on': 'Gene therapy active for %s.',
    'message.chevron.gene_therapy_over': 'Gene therapy wears off.',
    'message.chevron.gene_already_carrier': 'You already carry the Ancient gene.',
    'message.chevron.chair_no_gate': 'No Stargate is in range of the chair.',
    'message.chevron.chair_no_power': 'The chair power supply is empty.',
    'message.chevron.chair_dialled': 'The control chair dials the hidden address on its own power.',
    'message.chevron.dormant_ship_woken': 'The dormant ship wakes.',
    'message.chevron.hunt_fragment': 'Address fragment found: %s of %s.',
    'message.chevron.hunt_need_more': 'All three address fragments are needed.',
    'message.chevron.hunt_learned': 'Hidden address learned: %s.',
    'message.chevron.hunt_known': 'Hidden address: %s.',
    'message.chevron.expedition_wave_start': 'Expedition wave %s of %s starts.',
    'message.chevron.expedition_wave_done': 'Wave %s cleared. The rest point is open.',
    'message.chevron.expedition_all_waves': 'All three waves are cleared. The deepest room is open.',
    'message.chevron.expedition_wave_locked': 'Wave %s is locked. Clear the earlier wave first.',
    'message.chevron.expedition_rested': 'You rest and recover.',
    'message.chevron.expedition_rest_locked': 'The rest point opens after wave one and before wave three.',
    'message.chevron.expedition_cache_loot': 'You take the relic loot. The room starts to collapse - escape!',
    'message.chevron.expedition_cache_empty': 'The cache is empty.',
    'message.chevron.expedition_hazard': 'Escape the room in %s!',
    'message.chevron.expedition_hazard_hit': 'The collapse hits you!',
    'message.chevron.expedition_escaped': 'You escaped the collapse.',
    'message.chevron.dungeon_address_set': 'Dungeon run address set to %s.',
    'biome.chevron.expedition_ruins': 'Expedition Ruins',
    'address.chevron.ancient_outpost': 'Ancient Outpost',
    'address.chevron.dormant_ship': 'Dormant Ship Dock',
    'address.chevron.expedition': 'Lost Expedition Site'
})
write_json(lang_path, lang)
print('v0.26.0 assets generated')
