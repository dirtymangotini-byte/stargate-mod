import json, pathlib, zlib, struct, random, shutil
ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
A = RES / 'assets/chevron'
D = RES / 'data/chevron'
for p in ['blockstates','models/block','models/item','textures/block','textures/item','textures/models/armor']:
    (A / p).mkdir(parents=True, exist_ok=True)
for p in ['recipe','loot_table/blocks','loot_table/chests']:
    (D / p).mkdir(parents=True, exist_ok=True)

def png(path, colors, seed=1, size=(16,16)):
    w,h = size
    rnd = random.Random(seed)
    rows = []
    for y in range(h):
        row = bytearray([0])
        for x in range(w):
            edge = x in (0,w-1) or y in (0,h-1)
            c = colors['border'] if edge else colors['base']
            if not edge:
                if (x+y) % 7 == 0: c = colors.get('accent', c)
                if (x*3+y*5) % 11 == 0: c = colors.get('accent2', c)
                if rnd.random() < 0.08: c = colors.get('shade', c)
            row += bytes((*c, 255))
        rows.append(bytes(row))
    raw = b''.join(rows)
    def chunk(tag, data):
        return struct.pack('>I', len(data)) + tag + data + struct.pack('>I', zlib.crc32(tag+data) & 0xffffffff)
    out = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w,h,8,6,0,0,0)) + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b'')
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(out)

def pal(base, accent=None, border=None, accent2=None, shade=None):
    def c(h): return ((h>>16)&255, (h>>8)&255, h&255)
    accent = accent if accent is not None else base
    border = border if border is not None else base
    return {'base': c(base), 'accent': c(accent), 'border': c(border),
            'accent2': c(accent2 if accent2 is not None else accent), 'shade': c(shade if shade is not None else base)}

block_textures = {
 'naquadah_block': pal(0x7b8a92, 0xa9b8c0, 0x3b464c, 0xc6d6dd, 0x66757d),
 'naquadah_chiselled': pal(0x6b7a82, 0x99aab2, 0x3b464c, 0xc6d6dd, 0x556269),
 'naquadah_pillar': pal(0x7b8a92, 0xb0c0c8, 0x3b464c, 0x8fa3ac, 0x5e6f77),
 'naquadah_lamp': pal(0xffcf66, 0xfff2b0, 0x5a4a20, 0xffe18a, 0xe8b84a),
 'trinium_block': pal(0x62b3b8, 0x92dfe2, 0x274e52, 0xc9f6f6, 0x4d999e),
 'trinium_chiselled': pal(0x52a3a8, 0x8fe0e2, 0x274e52, 0xc9f6f6, 0x3d878c),
 'trinium_pillar': pal(0x62b3b8, 0xa0eef0, 0x274e52, 0x7ac8cd, 0x488e93),
 'trinium_lamp': pal(0x66e0e6, 0xd8ffff, 0x1f4f54, 0x9bf3f6, 0x45bcc2),
 'egyptian_statue': pal(0xd9b36c, 0xf0d491, 0x6e5226, 0xb98f4a, 0xc9a25c),
 'egyptian_brazier': pal(0x8a5a2b, 0xffb347, 0x3b2410, 0xffdd88, 0x6e4520),
 'egyptian_sarcophagus': pal(0xd8b24e, 0x3f7fb0, 0x5e4720, 0xf2d67e, 0xb99436),
 'gate_frame': pal(0x8a9199, 0xb7c2cc, 0x474d55, 0x6b737c, 0x757e87),
 'gate_camouflage': pal(0x8b8b7a, 0xa8a893, 0x56564a, 0x73735f, 0x7a7a69),
 'orlin_gate': pal(0xbfa87a, 0xe6d3a3, 0x6e5c3a, 0xd4bd8a, 0xa48d60),
 'universe_stargate': pal(0x8a6a3a, 0xc79a4e, 0x4a3620, 0xe0b56b, 0x74552c),
 'tollan_stargate': pal(0xa38a3a, 0xf0d470, 0x5a4a1c, 0xffe699, 0x8c7430),
 'classic_stargate': pal(0x8c8c8c, 0xc2c2c2, 0x4a4a4a, 0xd8d8d8, 0x747474),
}
for name, p in block_textures.items():
    png(A/'textures/block'/f'{name}.png', p, seed=len(name)*7 + sum(map(ord,name)))

item_colors = {
 'universe_stargate': pal(0xc79a4e, 0xffe0a0, 0x4a3620), 'tollan_stargate': pal(0xf0d470, 0xfff3b0, 0x5a4a1c),
 'classic_stargate': pal(0xc2c2c2, 0xf0f0f0, 0x4a4a4a), 'orlin_gate': pal(0xe6d3a3, 0xfff2cc, 0x6e5c3a),
 'gate_frame': pal(0x8a9199, 0xc4ced8, 0x474d55), 'gate_camouflage': pal(0x8b8b7a, 0xb5b59e, 0x56564a),
 'naquadah_chiselled': pal(0x6b7a82, 0xb0c0c8, 0x3b464c), 'naquadah_stairs': pal(0x7b8a92, 0xb0c0c8, 0x3b464c),
 'naquadah_slab': pal(0x7b8a92, 0xb0c0c8, 0x3b464c), 'naquadah_pillar': pal(0x9aa9b1, 0xd0dde3, 0x3b464c),
 'naquadah_lamp': pal(0xffcf66, 0xfff2b0, 0x5a4a20),
 'trinium_chiselled': pal(0x52a3a8, 0x9fe8ea, 0x274e52), 'trinium_stairs': pal(0x62b3b8, 0xa0eef0, 0x274e52),
 'trinium_slab': pal(0x62b3b8, 0xa0eef0, 0x274e52), 'trinium_pillar': pal(0x7ecdd2, 0xc0f8fa, 0x274e52),
 'trinium_lamp': pal(0x66e0e6, 0xd8ffff, 0x1f4f54),
 'egyptian_statue': pal(0xd9b36c, 0xf0d491, 0x6e5226), 'egyptian_brazier': pal(0x8a5a2b, 0xffb347, 0x3b2410),
 'egyptian_sarcophagus': pal(0xd8b24e, 0x3f7fb0, 0x5e4720),
 'notebook': pal(0x6b4a2b, 0xf2e6c8, 0x3b2816), 'chalk': pal(0xe8e8e0, 0xffffff, 0x7a7a72),
 'hammer': pal(0x7a7f86, 0x9aa0a8, 0x3b3d42), 'screwdriver': pal(0xc23b2a, 0x9aa0a8, 0x4a1a14),
 'gate_configurator': pal(0x3a7d8c, 0xffd166, 0x1d3f47), 'locator_eye': pal(0x7fe6ff, 0xffffff, 0x1d4a5c),
 'gate_compass': pal(0xb08a3c, 0xe8c96a, 0x4a3614), 'gate_map': pal(0xd8c08a, 0x8a6a3a, 0x5c4a2a),
 'address_tablet': pal(0xc9a25c, 0xf0d491, 0x5e4720), 'cartouche_page': pal(0xe6d2a8, 0x8a6a3a, 0x6e5c3a),
 'gate_upgrade_crystal': pal(0x8a5cff, 0xd0b8ff, 0x2e1a6e), 'medical_kit': pal(0xf0f0f0, 0xd12b2b, 0x6a6a6a),
 'naquadah_helmet': pal(0x7b8a92, 0xc6d6dd, 0x3b464c), 'naquadah_chestplate': pal(0x7b8a92, 0xc6d6dd, 0x3b464c),
 'naquadah_leggings': pal(0x7b8a92, 0xc6d6dd, 0x3b464c), 'naquadah_boots': pal(0x7b8a92, 0xc6d6dd, 0x3b464c),
}
for name, p in item_colors.items():
    png(A/'textures/item'/f'{name}.png', p, seed=len(name)*11 + sum(map(ord,name)))

V = A/'textures/entity/villager/profession'
V.mkdir(parents=True, exist_ok=True)
png(V/'gate_keeper.png', pal(0x3a7d8c, 0xd9b36c, 0x1d3f47, 0x7fe6ff, 0x2b606b), seed=9, size=(64,64))
png(A/'textures/models/armor/naquadah_layer_1.png', pal(0x7b8a92, 0xc6d6dd, 0x3b464c), seed=3, size=(64,32))
png(A/'textures/models/armor/naquadah_layer_2.png', pal(0x7b8a92, 0xc6d6dd, 0x3b464c), seed=4, size=(64,32))

def wjson(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + '\n')

for name in item_colors:
    wjson(A/'models/item'/f'{name}.json', {'parent':'minecraft:item/generated','textures':{'layer0':f'chevron:item/{name}'}})

for name in ['universe_stargate','tollan_stargate','classic_stargate','orlin_gate']:
    shutil.copyfile(A/'models/block/stargate.json', A/'models/block'/f'{name}.json')

for name in ['stargate','pegasus_stargate','universe_stargate','tollan_stargate','classic_stargate','orlin_gate']:
    variants = {}
    for facing in ['north','east','south','west']:
        for lit in ['false','true']:
            for var in range(3):
                variants[f'facing={facing},lit={lit},variant={var}'] = {'model':f'chevron:block/{name}'}
    wjson(A/'blockstates'/f'{name}.json', {'variants': variants})

variants = {}
for symbols in range(0, 9):
    for origin in ('false','true'):
        for missing in ('false','true'):
            variants[f'symbols={symbols},origin={origin},missing={missing}'] = {'model':'chevron:block/cartouche'}
wjson(A/'blockstates/cartouche.json', {'variants': variants})

cube_blocks = ['gate_frame','gate_camouflage','naquadah_chiselled','naquadah_lamp','trinium_chiselled','trinium_lamp',
               'egyptian_statue','egyptian_brazier','egyptian_sarcophagus']
for name in cube_blocks:
    wjson(A/'models/block'/f'{name}.json', {'parent':'minecraft:block/cube_all','textures':{'all':f'chevron:block/{name}'}})

variants = {}
for facing in ['north','east','south','west','up','down']:
    for core in ('false','true'):
        variants[f'facing={facing},core={core}'] = {'model':'chevron:block/gate_frame'}
wjson(A/'blockstates/gate_frame.json', {'variants': variants})

for name in ['gate_camouflage','naquadah_chiselled','naquadah_lamp','trinium_chiselled','trinium_lamp','egyptian_brazier']:
    wjson(A/'blockstates'/f'{name}.json', {'variants': {'': {'model':f'chevron:block/{name}'}}})

for name in ['egyptian_statue','egyptian_sarcophagus']:
    variants = {}
    for facing, y in [('north',0),('east',90),('south',180),('west',270)]:
        v = {'model':f'chevron:block/{name}'}
        if y: v['y'] = y
        variants[f'facing={facing}'] = v
    wjson(A/'blockstates'/f'{name}.json', {'variants': variants})

for fam in ['naquadah','trinium']:
    wjson(A/'models/block'/f'{fam}_pillar.json', {'parent':'minecraft:block/cube_column',
        'textures':{'end':f'chevron:block/{fam}_pillar','side':f'chevron:block/{fam}_pillar'}})
    wjson(A/'blockstates'/f'{fam}_pillar.json', {'variants': {
        'axis=y': {'model':f'chevron:block/{fam}_pillar'},
        'axis=z': {'model':f'chevron:block/{fam}_pillar','x':90},
        'axis=x': {'model':f'chevron:block/{fam}_pillar','x':90,'y':90},
    }})
    for suffix, parent in [('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')]:
        wjson(A/'models/block'/f'{fam}_stairs{suffix}.json', {'parent':f'minecraft:block/{parent}',
            'textures':{'bottom':f'chevron:block/{fam}_block','top':f'chevron:block/{fam}_block','side':f'chevron:block/{fam}_block'}})
    variants = {}
    for facing, y in [('north',0),('east',90),('south',180),('west',270)]:
        for half in ['bottom','top']:
            for shape, suffix in [('straight',''),('inner_left','_inner'),('inner_right','_inner'),('outer_left','_outer'),('outer_right','_outer')]:
                v = {'model':f'chevron:block/{fam}_stairs{suffix}','y':y}
                if half == 'top': v['x'] = 180
                if shape in ('inner_left','outer_left'): v['y'] = (y + 270) % 360
                if shape in ('inner_right','outer_right'): v['y'] = (y + 90) % 360
                v['uvlock'] = True
                variants[f'facing={facing},half={half},shape={shape}'] = v
    wjson(A/'blockstates'/f'{fam}_stairs.json', {'variants': variants})
    wjson(A/'models/block'/f'{fam}_slab.json', {'parent':'minecraft:block/slab',
        'textures':{'bottom':f'chevron:block/{fam}_block','top':f'chevron:block/{fam}_block','side':f'chevron:block/{fam}_block'}})
    wjson(A/'models/block'/f'{fam}_slab_top.json', {'parent':'minecraft:block/slab_top',
        'textures':{'bottom':f'chevron:block/{fam}_block','top':f'chevron:block/{fam}_block','side':f'chevron:block/{fam}_block'}})
    wjson(A/'blockstates'/f'{fam}_slab.json', {'variants': {
        'type=bottom': {'model':f'chevron:block/{fam}_slab'},
        'type=top': {'model':f'chevron:block/{fam}_slab_top'},
        'type=double': {'model':f'chevron:block/{fam}_block'},
    }})

new_blocks = ['universe_stargate','tollan_stargate','classic_stargate','orlin_gate','gate_frame','gate_camouflage',
 'naquadah_chiselled','naquadah_stairs','naquadah_slab','naquadah_pillar','naquadah_lamp',
 'trinium_chiselled','trinium_stairs','trinium_slab','trinium_pillar','trinium_lamp',
 'egyptian_statue','egyptian_brazier','egyptian_sarcophagus']
for name in new_blocks:
    wjson(D/'loot_table/blocks'/f'{name}.json', {
        'type':'minecraft:block','pools':[{'bonus_rolls':0.0,'conditions':[{'condition':'minecraft:survives_explosion'}],
        'entries':[{'type':'minecraft:item','name':f'chevron:{name}'}],'rolls':1.0}],
        'random_sequence':f'chevron:blocks/{name}'})

def shaped(name, pattern, key, count=1):
    wjson(D/'recipe'/f'{name}.json', {'type':'minecraft:crafting_shaped','category':'misc','key':key,'pattern':pattern,
        'result':{'count':count,'id':f'chevron:{name}'}})
def shapeless(name, ingredients, count=1):
    wjson(D/'recipe'/f'{name}.json', {'type':'minecraft:crafting_shapeless','category':'misc',
        'ingredients':[{'item':i} for i in ingredients],'result':{'count':count,'id':f'chevron:{name}'}})
def I(x): return {'item': x}

shaped('gate_frame', ['NNN','NTN','NNN'], {'N':I('chevron:naquadah_ingot'),'T':I('chevron:trinium_ingot')}, 4)
shaped('gate_camouflage', ['SS','SS'], {'S':I('minecraft:stone_bricks')}, 4)
shapeless('universe_stargate', ['chevron:stargate','chevron:naquadria_ingot','chevron:crystal'])
shapeless('tollan_stargate', ['chevron:stargate','minecraft:gold_ingot','chevron:crystal'])
shapeless('classic_stargate', ['chevron:stargate','minecraft:stone','chevron:naquadah_ingot'])
shaped('orlin_gate', [' C ','CAC',' C '], {'C':I('minecraft:clay_ball'),'A':I('chevron:crystal')})
for fam, ing, blk in [('naquadah','chevron:naquadah_ingot','chevron:naquadah_block'),('trinium','chevron:trinium_ingot','chevron:trinium_block')]:
    shaped(f'{fam}_chiselled', ['II','II'], {'I':I(ing)}, 4)
    shaped(f'{fam}_stairs', ['B  ','BB ','BBB'], {'B':I(blk)}, 4)
    shaped(f'{fam}_slab', ['BBB'], {'B':I(blk)}, 6)
    shaped(f'{fam}_pillar', ['B','B'], {'B':I(blk)}, 4)
    shapeless(f'{fam}_lamp', [ing,'minecraft:glowstone'])
shaped('egyptian_statue', [' S ','SGS','SSS'], {'S':I('minecraft:sandstone'),'G':I('minecraft:gold_ingot')})
shaped('egyptian_brazier', [' I ','STS','SSS'], {'I':I('minecraft:iron_ingot'),'T':I('minecraft:torch'),'S':I('minecraft:sandstone')})
shaped('egyptian_sarcophagus', ['GGG','SSS','SSS'], {'G':I('minecraft:gold_ingot'),'S':I('minecraft:sandstone')})
shapeless('notebook', ['minecraft:paper','minecraft:leather','minecraft:string'])
shapeless('chalk', ['minecraft:flint','minecraft:charcoal','chevron:abydos_sandstone'])
shaped('hammer', ['III','ISI',' S '], {'I':I('minecraft:iron_ingot'),'S':I('minecraft:stick')})
shaped('screwdriver', ['  I',' S ','S  '], {'I':I('minecraft:iron_ingot'),'S':I('minecraft:stick')})
shapeless('gate_configurator', ['chevron:crystal','minecraft:redstone','minecraft:gold_ingot'])
shapeless('locator_eye', ['minecraft:ender_eye','chevron:crystal','minecraft:amethyst_shard'])
shapeless('gate_compass', ['minecraft:compass','chevron:crystal'])
shapeless('gate_map', ['minecraft:map','chevron:crystal','minecraft:paper'])
shapeless('address_tablet', ['minecraft:smooth_sandstone','minecraft:gold_ingot','chevron:cartouche'])
shapeless('cartouche_page', ['minecraft:paper','minecraft:sandstone'])
shapeless('gate_upgrade_crystal', ['chevron:crystal','chevron:naquadah_ingot','chevron:trinium_ingot'])
shaped('medical_kit', ['WWW','WGW','WWW'], {'W':I('minecraft:white_wool'),'G':I('chevron:healing_device')})
shaped('naquadah_helmet', ['AAA','ABA'], {'A':I('chevron:naquadah_ingot'),'B':I('chevron:trinium_ingot')})
shaped('naquadah_chestplate', ['ABA','AAA','AAA'], {'A':I('chevron:naquadah_ingot'),'B':I('chevron:trinium_ingot')})
shaped('naquadah_leggings', ['AAA','ABA','A A'], {'A':I('chevron:naquadah_ingot'),'B':I('chevron:trinium_ingot')})
shaped('naquadah_boots', ['ABA','A A'], {'A':I('chevron:naquadah_ingot'),'B':I('chevron:trinium_ingot')})

def entry(name, weight, mn=1, mx=1):
    e = {'type':'minecraft:item','name':f'chevron:{name}','weight':weight}
    if mn == 1 and mx == 1:
        return e
    e['functions'] = [{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':float(mn),'max':float(mx)}}]
    return e
gate_cache = {'type':'minecraft:chest','pools':[{'rolls':{'type':'minecraft:uniform','min':3.0,'max':5.0},'bonus_rolls':0.0,
    'entries':[entry('address_tablet',6), entry('address_book',3), entry('notebook',6), entry('chalk',6),
               entry('cartouche_page',6), entry('address_note',4), entry('naquadah_ingot',6,1,3),
               entry('trinium_ingot',5,1,2), {'type':'minecraft:item','name':'minecraft:emerald','weight':5,
               'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':1.0,'max':4.0}}]}]}]}
wjson(D/'loot_table/chests/gate_cache.json', gate_cache)
landmark_path = D/'loot_table/chests/landmark.json'
landmark = json.loads(landmark_path.read_text())
pool = landmark['pools'][0]
existing = {e.get('name') for e in pool['entries']}
for nm in ['chevron:address_tablet','chevron:notebook','chevron:chalk','chevron:cartouche_page','chevron:address_book']:
    if nm not in existing:
        pool['entries'].append({'type':'minecraft:item','name':nm,'weight':4})
wjson(landmark_path, landmark)

lang_path = A/'lang/en_us.json'
lang = json.loads(lang_path.read_text())
names = {
 'universe_stargate':'Universe Stargate','tollan_stargate':'Tollan Stargate','classic_stargate':'Classic Stargate',
 'orlin_gate':'One-use Orlin Gate','gate_frame':'Gate Frame','gate_camouflage':'Gate Camouflage',
 'naquadah_chiselled':'Chiselled Naquadah Block','naquadah_stairs':'Naquadah Stairs','naquadah_slab':'Naquadah Slab',
 'naquadah_pillar':'Naquadah Pillar','naquadah_lamp':'Naquadah Lamp','trinium_chiselled':'Chiselled Trinium Block',
 'trinium_stairs':'Trinium Stairs','trinium_slab':'Trinium Slab','trinium_pillar':'Trinium Pillar','trinium_lamp':'Trinium Lamp',
 'egyptian_statue':'Egyptian Statue','egyptian_brazier':'Egyptian Brazier','egyptian_sarcophagus':'Egyptian Sarcophagus',
 'notebook':'Address Notebook','chalk':'Black Chalk','hammer':'Chipping Hammer','screwdriver':'Screwdriver',
 'gate_configurator':'Gate Configurator','locator_eye':'Gate Locator Eye','gate_compass':'Gate Compass','gate_map':'Gate Map',
 'address_tablet':'Address Tablet','cartouche_page':'Cartouche Page','gate_upgrade_crystal':'Gate Upgrade Crystal',
 'medical_kit':'Medical Kit','naquadah_helmet':'Naquadah-trinium Helmet','naquadah_chestplate':'Naquadah-trinium Chestplate',
 'naquadah_leggings':'Naquadah-trinium Leggings','naquadah_boots':'Naquadah-trinium Boots',
}
for name, title in names.items():
    lang[f'item.chevron.{name}'] = title
    if name in new_blocks:
        lang[f'block.chevron.{name}'] = title
lang.update({
 'entity.chevron.gate_keeper':'Gate-keeper',
 'gate.chevron.family.stargate':'Milky Way',
 'gate.chevron.family.pegasus_stargate':'Pegasus',
 'gate.chevron.family.universe_stargate':'Universe',
 'gate.chevron.family.tollan_stargate':'Tollan',
 'gate.chevron.family.classic_stargate':'Classic',
 'tooltip.chevron.address_tablet':'%s: %s',
 'tooltip.chevron.cartouche_page':'%s: %s',
 'tooltip.chevron.notebook':'Recorded addresses: %s',
 'tooltip.chevron.locator_locator':'Points to the nearest gate.',
 'tooltip.chevron.locator_compass':'Gives a compass bearing to the nearest gate.',
 'tooltip.chevron.locator_map':'Gives gate coordinates for a map.',
 'message.chevron.notebook_recorded':'Recorded %s address line(s) in the notebook.',
 'message.chevron.notebook_empty':'The notebook has no addresses.',
 'message.chevron.notebook_read':'Notebook addresses: %s',
 'message.chevron.chalk_marked':'Chalk mark added to the gate.',
 'message.chevron.chalk_cleared':'Chalk mark removed from the gate.',
 'message.chevron.cartouche_chipped':'Chipped one address page free.',
 'message.chevron.frame_incomplete':'The gate frame ring is not complete.',
 'message.chevron.frame_assembled':'The gate frame merged into a gate.',
 'message.chevron.gate_variant':'Gate look variant set to %s.',
 'message.chevron.gate_upgraded':'Gate upgraded to %s.',
 'message.chevron.gate_upgrade_busy':'The gate must be idle to upgrade.',
 'message.chevron.configurator_one_way':'One-way travel: %s',
 'message.chevron.configurator_filter':'Address filter: %s',
 'message.chevron.configurator_camouflage':'Gate camouflage: %s',
 'message.chevron.configurator_reset':'Gate settings reset.',
 'message.chevron.locator_none':'No gate is known in this dimension.',
 'message.chevron.locator_eye':'Nearest gate is to the %s, %s blocks away.',
 'message.chevron.gate_compass':'Compass points %s to the nearest gate, %s blocks away.',
 'message.chevron.gate_map':'Nearest gate at X %s Y %s Z %s, %s blocks %s.',
 'message.chevron.tablet_read':'Tablet: %s: %s',
 'message.chevron.page_read':'Cartouche page: %s: %s',
 'message.chevron.medical_kit_used':'Medical kit healed %s health.',
 'message.chevron.medical_kit_full':'You do not need healing.',
})
wjson(lang_path, lang)
print('assets generated')
