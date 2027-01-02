#!/usr/bin/env python3
"""Generate v0.22.0 industry and power assets: textures, blockstates, models, recipes, lang and loot."""
import json, pathlib, zlib, struct, random

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
A = RES / 'assets/chevron'
D = RES / 'data/chevron'
for p in ['blockstates', 'models/block', 'models/item', 'textures/block', 'textures/item']:
    (A / p).mkdir(parents=True, exist_ok=True)
for p in ['recipe', 'loot_table/blocks', 'loot_table/chests']:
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
    'liquidizer': pal(0x4f8f9c, 0x8fe0e2, 0x24464d, 0xffd166, 0x3b747f),
    'crystallizer': pal(0x6a9ec9, 0xb8e6ff, 0x27445e, 0xffffff, 0x4f84ad),
    'arc_furnace': pal(0x5b6068, 0x9aa3ae, 0x2b2e33, 0xffb347, 0x444950),
    'zpm_hub': pal(0x2f6f7a, 0x7fe6ff, 0x15353c, 0xffd166, 0x255a63),
    'crystal_geode': pal(0x5fbfd6, 0xd8ffff, 0x285a68, 0xffffff, 0x48a5bb),
    'liquid_naquadah': pal(0x2bb8b0, 0x7fe6ff, 0x166b66, 0xa8fff4, 0x21958f),
}
for name, p in block_textures.items():
    png(A / 'textures/block' / f'{name}.png', p, seed=len(name) * 13 + sum(map(ord, name)))

item_colors = {
    'liquid_naquadah_bucket': pal(0x9aa3ae, 0x2bb8b0, 0x4a4f56, 0x7fe6ff),
    'naquadah_alloy': pal(0x7b8a92, 0xc6d6dd, 0x3b464c, 0x8fe0e2, 0x66757d),
    'trinium_alloy': pal(0x62b3b8, 0xa0eef0, 0x274e52, 0xffffff, 0x4d999e),
    'naquadria_alloy': pal(0x8a5cff, 0xd0b8ff, 0x2e1a6e, 0xffd166, 0x7045d9),
    'naquadah_plate': pal(0x8a989f, 0xd0dde3, 0x3b464c, 0xb8c9d0, 0x6f7f87),
    'trinium_plate': pal(0x6fc0c5, 0xc0f8fa, 0x274e52, 0xa0eef0, 0x589fa4),
    'naquadah_rod': pal(0x7b8a92, 0xc6d6dd, 0x3b464c, 0xa9b8c0, 0x66757d),
    'trinium_rod': pal(0x62b3b8, 0xb8f4f6, 0x274e52, 0x92dfe2, 0x4d999e),
    'naquadah_nugget': pal(0x9aa8af, 0xe0edf2, 0x3b464c, 0xc6d6dd, 0x7d8d95),
    'trinium_nugget': pal(0x7ac8cd, 0xd8ffff, 0x274e52, 0xa0eef0, 0x62a9ae),
    'iris_plate': pal(0x8a5cff, 0xffd166, 0x2e1a6e, 0xd0b8ff, 0x7045d9),
    'spent_zpm': pal(0x6b5b4a, 0xa3927b, 0x2f2820, 0x8a7660, 0x564739),
}
for name, p in item_colors.items():
    png(A / 'textures/item' / f'{name}.png', p, seed=len(name) * 17 + sum(map(ord, name)))

blocks = ['liquidizer', 'crystallizer', 'arc_furnace', 'zpm_hub', 'crystal_geode', 'liquid_naquadah']
for name in blocks:
    wjson(A / 'models/block' / f'{name}.json',
          {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'chevron:block/{name}'}})
    wjson(A / 'blockstates' / f'{name}.json', {'variants': {'': {'model': f'chevron:block/{name}'}}})
    wjson(A / 'models/item' / f'{name}.json', {'parent': f'chevron:block/{name}'})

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


# Machines.
shaped('liquidizer', ['P P', 'PGP', 'IRI'], {'P': 'chevron:naquadah_plate', 'G': 'chevron:crystal',
                                              'I': 'minecraft:iron_ingot', 'R': 'minecraft:redstone'})
shaped('crystallizer', ['PRP', 'RCR', 'TIT'], {'P': 'chevron:trinium_plate', 'R': 'chevron:naquadah_rod',
                                               'C': 'chevron:crystal', 'T': 'chevron:trinium_rod',
                                               'I': 'minecraft:iron_ingot'})
shaped('arc_furnace', ['PPP', 'PCP', 'IRI'], {'P': 'chevron:naquadah_plate', 'C': 'chevron:crystal',
                                               'I': 'minecraft:iron_ingot', 'R': 'minecraft:redstone'})
shaped('zpm_hub', ['PAP', 'PCP', 'TRT'], {'P': 'chevron:trinium_plate', 'A': 'chevron:naquadria_alloy',
                                           'C': 'chevron:crystal', 'T': 'chevron:trinium_plate',
                                           'R': 'chevron:naquadah_rod'})

# Alloy chain and component recipes.
shapeless('naquadah_alloy', ['minecraft:iron_ingot', 'chevron:naquadah_ingot'], 2)
shapeless('trinium_alloy', ['minecraft:iron_ingot', 'chevron:trinium_ingot'], 2)
shapeless('naquadria_alloy', ['chevron:naquadah_alloy', 'chevron:naquadria_ingot'], 2)
shapeless('naquadah_plate', ['chevron:naquadah_ingot'])
shapeless('trinium_plate', ['chevron:trinium_ingot'])
shapeless('naquadah_rod', ['chevron:naquadah_plate'], 2)
shapeless('trinium_rod', ['chevron:trinium_plate'], 2)
shapeless('naquadah_nugget', ['chevron:naquadah_ingot'], 9)
shapeless('trinium_nugget', ['chevron:trinium_ingot'], 9)
shapeless('iris_plate', ['chevron:naquadria_alloy', 'chevron:trinium_plate', 'chevron:naquadah_plate'], 2)

# Every alloy has a concrete use.
wjson(D / 'recipe/range_crystal.json', {
    'type': 'minecraft:crafting_shapeless', 'category': 'misc',
    'ingredients': [I('chevron:crystal'), I('chevron:trinium_ingot'), I('chevron:naquadah_alloy')],
    'result': {'count': 1, 'id': 'chevron:range_crystal'}})
wjson(D / 'recipe/efficiency_crystal.json', {
    'type': 'minecraft:crafting_shapeless', 'category': 'misc',
    'ingredients': [I('chevron:crystal'), I('chevron:naquadah_ingot'), I('chevron:naquadah_alloy')],
    'result': {'count': 1, 'id': 'chevron:efficiency_crystal'}})
wjson(D / 'recipe/gate_upgrade_crystal.json', {
    'type': 'minecraft:crafting_shapeless', 'category': 'misc',
    'ingredients': [I('chevron:crystal'), I('chevron:naquadah_alloy'), I('chevron:trinium_alloy')],
    'result': {'count': 1, 'id': 'chevron:gate_upgrade_crystal'}})

# Lang keys.
lang_path = A / 'lang/en_us.json'
lang = json.loads(lang_path.read_text())
block_names = {
    'liquidizer': 'Liquidizer', 'crystallizer': 'Crystallizer', 'arc_furnace': 'Arc Furnace',
    'zpm_hub': 'ZPM Hub', 'crystal_geode': 'Crystal Geode', 'liquid_naquadah': 'Liquid Naquadah',
}
item_names = {
    'liquid_naquadah_bucket': 'Liquid Naquadah Bucket', 'naquadah_alloy': 'Naquadah Alloy',
    'trinium_alloy': 'Trinium Alloy', 'naquadria_alloy': 'Naquadria Alloy',
    'naquadah_plate': 'Naquadah Plate', 'trinium_plate': 'Trinium Plate',
    'naquadah_rod': 'Naquadah Rod', 'trinium_rod': 'Trinium Rod',
    'naquadah_nugget': 'Naquadah Nugget', 'trinium_nugget': 'Trinium Nugget',
    'iris_plate': 'Naquadria Iris Plate', 'spent_zpm': 'Spent ZPM',
}
for k, v in block_names.items():
    lang[f'block.chevron.{k}'] = v
for k, v in item_names.items():
    lang[f'item.chevron.{k}'] = v
lang.update({
    'fluid_type.chevron.liquid_naquadah': 'Liquid Naquadah',
    'tooltip.chevron.spent_zpm': 'No charge. It never refills.',
    'message.chevron.liquidizer_raw': 'Liquidizer: raw=%s, tank=%s/%s mB.',
    'message.chevron.liquidizer_status': 'Liquidizer: raw=%s, tank=%s/%s mB.',
    'message.chevron.tank_filled': 'Tank filled to %s/%s mB.',
    'message.chevron.tank_drained': 'Tank drained to %s/%s mB.',
    'message.chevron.tank_full': 'The tank is full.',
    'message.chevron.tank_empty': 'The tank has less than 1000 mB.',
    'message.chevron.crystallizer_status': 'Crystallizer: crystals=%s, tank=%s/%s mB.',
    'message.chevron.crystallizer_collected': 'Collected %s crystal(s), tank=%s/%s mB.',
    'message.chevron.arc_furnace_input': 'Arc furnace input=%s, progress=%s/%s ticks.',
    'message.chevron.arc_furnace_status': 'Arc furnace input=%s, progress=%s/%s ticks.',
    'message.chevron.arc_furnace_collected': 'Collected %s x %s.',
    'message.chevron.zpm_hub_stored': 'ZPM stored (%s/%s), hub charge=%s units.',
    'message.chevron.zpm_hub_full': 'The ZPM Hub is full.',
    'message.chevron.zpm_hub_status': 'ZPM Hub: %s/%s ZPMs, charge=%s units, %s FE available.',
    'message.chevron.zpm_hub_removed': 'Removed a ZPM with %s%% charge.',
    'message.chevron.zpm_hub_empty': 'The ZPM Hub is empty.',
    'message.chevron.iris_tier_up': 'Iris tier is now %s/%s. Move cost is %s FE.',
    'message.chevron.iris_tier_max': 'The iris is already at max tier.',
    'message.chevron.configurator_zpm_only': 'ZPM-only route: %s.',
    'message.chevron.zpm_required': 'This address demands a ZPM with charge.',
    'message.chevron.energy_model_on': 'Gate energy model is on.',
    'message.chevron.energy_model_off': 'Gate energy model is off.',
    'message.chevron.energy_no_power': 'The gate closed: power ran out.',
})
lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')

# Loot: low-charge ZPM and a spent ZPM in gate caches and temple landmarks.
low_zpm = {
    'type': 'minecraft:item', 'name': 'chevron:zpm', 'weight': 2,
    'functions': [{'function': 'minecraft:set_components', 'components': {'minecraft:damage': 900}}],
}
spent = {'type': 'minecraft:item', 'name': 'chevron:spent_zpm', 'weight': 3}
for f in ['gate_cache', 'landmark']:
    path = D / 'loot_table/chests' / f'{f}.json'
    data = json.loads(path.read_text())
    entries = data['pools'][0]['entries']
    entries = [e for e in entries if e.get('name') not in ('chevron:zpm', 'chevron:spent_zpm')]
    entries += [low_zpm, spent]
    data['pools'][0]['entries'] = entries
    path.write_text(json.dumps(data, indent=2) + '\n')

for name in ['liquidizer', 'crystallizer', 'arc_furnace', 'zpm_hub']:
    wjson(D / 'loot_table/blocks' / f'{name}.json', {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'chevron:{name}'}],
                   'conditions': [{'condition': 'minecraft:survives_explosion'}]}],
        'random_sequence': f'chevron:blocks/{name}',
    })
wjson(D / 'loot_table/blocks/crystal_geode.json', {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'chevron:crystal',
                                        'functions': [{'function': 'minecraft:set_count',
                                                       'count': {'type': 'minecraft:uniform', 'min': 2.0, 'max': 3.0}}]}],
               'conditions': [{'condition': 'minecraft:survives_explosion'}]}],
    'random_sequence': 'chevron:blocks/crystal_geode',
})
print('v0.22.0 assets generated')
