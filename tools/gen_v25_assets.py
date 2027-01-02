#!/usr/bin/env python3
"""Generate v0.25.0 worlds and life assets: dimensions, biomes, models, textures, recipes, loot and lang."""
import json, pathlib, zlib, struct, random

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
A = RES / 'assets/chevron'
D = RES / 'data/chevron'
for p in ['blockstates', 'models/block', 'models/item', 'textures/block', 'textures/item', 'textures/entity']:
    (A / p).mkdir(parents=True, exist_ok=True)
for p in ['recipe', 'loot_table/blocks', 'dimension', 'dimension_type', 'worldgen/biome']:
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


# ---- Textures ----
png(A / 'textures/item/star_shard.png',
    {'base': (238, 206, 92), 'border': (130, 94, 30), 'accent': (255, 244, 170), 'accent2': (196, 148, 48), 'shade': (94, 64, 24)}, 51)
png(A / 'textures/item/galaxy_record.png',
    {'base': (42, 76, 112), 'border': (196, 168, 92), 'accent': (128, 208, 214), 'accent2': (236, 214, 140), 'shade': (26, 46, 70)}, 52)
png(A / 'textures/block/ignis_treasure.png',
    {'base': (92, 38, 24), 'border': (220, 170, 62), 'accent': (248, 112, 36), 'accent2': (164, 62, 30), 'shade': (50, 22, 16)}, 53)
for i, name in enumerate(['pack_beast_spawn_egg', 'sand_lizard_spawn_egg', 'pyramid_warden_spawn_egg', 'arena_boss_spawn_egg']):
    png(A / f'textures/item/{name}.png',
        {'base': (198, 160, 106), 'border': (94, 68, 42), 'accent': (224, 142, 66), 'accent2': (120, 148, 176), 'shade': (140, 104, 66)}, 60 + i)
for i, kind in enumerate(['pack_beast', 'sand_lizard', 'pyramid_warden', 'arena_boss']):
    png(A / f'textures/entity/{kind}.png',
        {'base': (200, 170, 120), 'border': (120, 90, 60), 'accent': (240, 200, 110), 'accent2': (140, 100, 60), 'shade': (90, 64, 40)}, 70 + i)

# ---- Models and blockstate ----
write_json(A / 'blockstates/ignis_treasure.json', {'variants': {'': {'model': 'chevron:block/ignis_treasure'}}})
write_json(A / 'models/block/ignis_treasure.json', {
    'parent': 'minecraft:block/cube_all',
    'textures': {'all': 'chevron:block/ignis_treasure'}
})
write_json(A / 'models/item/ignis_treasure.json', {'parent': 'chevron:block/ignis_treasure'})
for name in ['star_shard', 'galaxy_record']:
    item_model(name)
for name in ['pack_beast_spawn_egg', 'sand_lizard_spawn_egg', 'pyramid_warden_spawn_egg', 'arena_boss_spawn_egg']:
    item_model(name)

# ---- Spawn eggs, loot and recipes ----
write_json(D / 'loot_table/blocks/ignis_treasure.json', {
    'type': 'minecraft:block',
    'pools': [{
        'bonus_rolls': 0.0,
        'conditions': [{'condition': 'minecraft:survives_explosion'}],
        'entries': [{'type': 'minecraft:item', 'name': 'chevron:ignis_treasure'}],
        'rolls': 1.0
    }],
    'random_sequence': 'chevron:blocks/ignis_treasure'
})

write_json(D / 'recipe/ignis_treasure.json', {
    'type': 'minecraft:crafting_shaped',
    'category': 'misc',
    'pattern': ['GFG', 'FMF', 'GFG'],
    'key': {
        'G': {'item': 'minecraft:glowstone'},
        'F': {'item': 'minecraft:magma_cream'},
        'M': {'item': 'minecraft:gilded_blackstone'}
    },
    'result': {'count': 1, 'id': 'chevron:ignis_treasure'}
})
write_json(D / 'recipe/star_shard.json', {
    'type': 'minecraft:crafting_shaped',
    'category': 'misc',
    'pattern': ['NGN', 'GCG', 'NGN'],
    'key': {
        'N': {'item': 'chevron:naquadah_ingot'},
        'G': {'item': 'minecraft:gold_ingot'},
        'C': {'item': 'chevron:crystal'}
    },
    'result': {'count': 2, 'id': 'chevron:star_shard'}
})
write_json(D / 'recipe/galaxy_record.json', {
    'type': 'minecraft:crafting_shapeless',
    'category': 'misc',
    'ingredients': [
        {'item': 'minecraft:book'},
        {'item': 'chevron:naquadah_ingot'},
        {'item': 'chevron:cartouche_page'}
    ],
    'result': {'count': 1, 'id': 'chevron:galaxy_record'}
})

# Landmark loot: add star shard and galaxy record.
landmark = D / 'loot_table/chests/landmark.json'
if landmark.exists():
    data = json.loads(landmark.read_text())
    entries = data['pools'][0]['entries']
    names = {e.get('name') for e in entries}
    if 'chevron:star_shard' not in names:
        entries.append({'type': 'minecraft:item', 'name': 'chevron:star_shard', 'weight': 4})
    if 'chevron:galaxy_record' not in names:
        entries.append({'type': 'minecraft:item', 'name': 'chevron:galaxy_record', 'weight': 4})
    write_json(landmark, data)

# ---- Dimensions and biomes ----
BASE_DIM_TYPE = {
    'ambient_light': 0.12, 'bed_works': False, 'coordinate_scale': 1.0,
    'effects': 'minecraft:overworld', 'fixed_time': 6000, 'has_ceiling': False,
    'has_raids': False, 'has_skylight': True, 'height': 384,
    'infiniburn': '#minecraft:infiniburn_overworld', 'logical_height': 384, 'min_y': -64,
    'monster_spawn_block_light_limit': 0,
    'monster_spawn_light_level': {'type': 'minecraft:uniform', 'max_inclusive': 7, 'min_inclusive': 0},
    'natural': False, 'piglin_safe': False, 'respawn_anchor_works': False, 'ultrawarm': False
}

ignis_type = dict(BASE_DIM_TYPE)
ignis_type.update({
    'ambient_light': 0.35, 'effects': 'minecraft:the_nether', 'fixed_time': 6000,
    'infiniburn': '#minecraft:infiniburn_nether', 'piglin_safe': True, 'ultrawarm': True
})
write_json(D / 'dimension_type/ignis.json', ignis_type)
tempest_type = dict(BASE_DIM_TYPE)
tempest_type.update({'ambient_light': 0.2, 'fixed_time': 18000})
write_json(D / 'dimension_type/tempest.json', tempest_type)


def set_settings(world, settings):
    path = D / 'dimension' / f'{world}.json'
    if path.exists():
        data = json.loads(path.read_text())
        data['generator']['settings'] = settings
        write_json(path, data)


for world, settings in {
    'abydos': 'minecraft:overworld', 'chulak': 'minecraft:large_biomes',
    'lantea': 'minecraft:overworld', 'destiny': 'minecraft:large_biomes',
    'celestis': 'minecraft:overworld', 'dakara': 'minecraft:large_biomes',
    'cimmeria': 'minecraft:overworld', 'langara': 'minecraft:large_biomes',
    'othala': 'minecraft:overworld'
}.items():
    set_settings(world, settings)

for world in ['ignis', 'tempest']:
    write_json(D / 'dimension' / f'{world}.json', {
        'type': f'chevron:{world}',
        'generator': {
            'type': 'minecraft:noise',
            'settings': 'minecraft:large_biomes',
            'biome_source': {'type': 'minecraft:fixed', 'biome': f'chevron:{world}_{"ash" if world == "ignis" else "storm"}'}
        }
    })

# Dark sky and fog for Destiny by dimension effects.
destiny_type = D / 'dimension_type/destiny.json'
if destiny_type.exists():
    data = json.loads(destiny_type.read_text())
    data['effects'] = 'minecraft:the_end'
    write_json(destiny_type, data)

for old in ['abydos_desert.json', 'ignis_ash.json', 'tempest_storm.json']:
    pass

abydos_biome = json.loads((D / 'worldgen/biome/abydos_desert.json').read_text())
creatures = abydos_biome.get('spawners', {}).get('creature', [])
if not any(c.get('type') == 'chevron:pack_beast' for c in creatures):
    creatures.append({'type': 'chevron:pack_beast', 'weight': 8, 'minCount': 1, 'maxCount': 2})
if not any(c.get('type') == 'chevron:sand_lizard' for c in creatures):
    creatures.append({'type': 'chevron:sand_lizard', 'weight': 10, 'minCount': 1, 'maxCount': 3})
abydos_biome['spawners']['creature'] = creatures
write_json(D / 'worldgen/biome/abydos_desert.json', abydos_biome)

ignis_biome = json.loads(json.dumps(abydos_biome))
ignis_biome['has_precipitation'] = False
ignis_biome['temperature'] = 2.0
ignis_biome['downfall'] = 0.0
ignis_biome['effects'] = {
    'sky_color': 5905938, 'fog_color': 9182226, 'water_color': 4159204, 'water_fog_color': 329011,
    'mood_sound': {'block_search_extent': 8, 'offset': 2.0, 'sound': 'minecraft:ambient.cave', 'tick_delay': 6000}
}
ignis_biome['spawners'] = {'monster': [], 'creature': [], 'ambient': [], 'axolotls': [],
                           'underground_water_creature': [], 'water_creature': [], 'water_ambient': [], 'misc': []}
write_json(D / 'worldgen/biome/ignis_ash.json', ignis_biome)

tempest_biome = json.loads(json.dumps(abydos_biome))
tempest_biome['has_precipitation'] = True
tempest_biome['temperature'] = 0.3
tempest_biome['downfall'] = 0.9
tempest_biome['effects'] = {
    'sky_color': 1779251, 'fog_color': 2898506, 'water_color': 4159204, 'water_fog_color': 329011,
    'mood_sound': {'block_search_extent': 8, 'offset': 2.0, 'sound': 'minecraft:ambient.cave', 'tick_delay': 6000}
}
tempest_biome['spawners'] = {'monster': [], 'creature': [], 'ambient': [], 'axolotls': [],
                             'underground_water_creature': [], 'water_creature': [], 'water_ambient': [], 'misc': []}
write_json(D / 'worldgen/biome/tempest_storm.json', tempest_biome)

# ---- Language ----
lang_path = A / 'lang/en_us.json'
lang = json.loads(lang_path.read_text())
lang.update({
    'entity.chevron.pack_beast': 'Desert Pack Beast',
    'entity.chevron.sand_lizard': 'Sand Lizard',
    'entity.chevron.pyramid_warden': 'Pyramid Warden',
    'entity.chevron.arena_boss': 'Arena Champion',
    'entity.chevron.traveler': 'Traveler',
    'item.chevron.pack_beast_spawn_egg': 'Desert Pack Beast Spawn Egg',
    'item.chevron.sand_lizard_spawn_egg': 'Sand Lizard Spawn Egg',
    'item.chevron.pyramid_warden_spawn_egg': 'Pyramid Warden Spawn Egg',
    'item.chevron.arena_boss_spawn_egg': 'Arena Champion Spawn Egg',
    'item.chevron.star_shard': 'Star Shard',
    'item.chevron.galaxy_record': 'Galaxy Record',
    'block.chevron.ignis_treasure': 'Ignis Forge Treasure',
    'item.chevron.ignis_treasure': 'Ignis Forge Treasure',
    'tooltip.chevron.galaxy_record': 'Use to read your gates, treasures and System Lord anger.',
    'screen.chevron.galaxy_record': 'Galaxy Record',
    'message.chevron.pack_beast_fed': 'The pack beast eats from your hand.',
    'message.chevron.sand_lizard_fed': 'The sand lizard eats from your hand.',
    'message.chevron.warden_enraged': 'The Pyramid Warden enrages and calls Jaffa!',
    'message.chevron.arena_phase': 'Arena Champion enters phase %s!',
    'message.chevron.raid_incoming': 'A raid comes through the gate!',
    'message.chevron.ignis_angry': 'Ignis turns hostile! Jaffa are coming for the treasure.',
    'message.chevron.galaxy_record_open': 'Galaxy Record opened.',
    'message.chevron.traveler_hint': 'The traveler knows the rule worlds: Ignis and Tempest.',
    'biome.chevron.ignis_ash': 'Ignis Ashlands',
    'biome.chevron.tempest_storm': 'Tempest Storm Coast'
})
write_json(lang_path, lang)
print('v0.25.0 assets generated')
