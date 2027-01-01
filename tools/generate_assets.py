#!/usr/bin/env python3
"""Generates every original texture, sound and data file for Chevron.

Run from the project root:  PYTHONPATH=/tmp/pylibs python3 tools/generate_assets.py
Needs Pillow and ffmpeg (for Ogg Vorbis sound files).
"""
import json
import math
import os
import random
import struct
import subprocess
import tempfile
import wave
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/chevron"
DATA = ROOT / "src/main/resources/data/chevron"
NS = "chevron"


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def save_png(img, rel):
    path = ASSETS / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(v)))


# ---------------------------------------------------------------- textures ---
def noise_texture(base, spread, seed=1):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            n = rng.randint(-spread, spread)
            px[x, y] = (clamp(base[0] + n), clamp(base[1] + n), clamp(base[2] + n), 255)
    return img


def ore_texture(base, spread, fleck, fleck_dark, seed, deepslate=False):
    img = noise_texture(base, spread, seed)
    d = ImageDraw.Draw(img)
    rng = random.Random(seed + 50)
    for _ in range(6):
        cx = rng.randint(1, 13)
        cy = rng.randint(1, 13)
        size = rng.choice([1, 1, 2])
        d.rectangle([cx, cy, cx + size, cy + 1], fill=fleck + (255,))
        if size == 2:
            d.point((cx - 1, cy + 1), fill=fleck_dark + (255,))
            d.point((cx + 1, cy), fill=fleck_dark + (255,))
        if deepslate and rng.random() < 0.5:
            d.point((cx, cy - 1), fill=(clamp(fleck[0] + 25), clamp(fleck[1] + 25), clamp(fleck[2] + 25), 255))
    return img


def metal_texture(base, light, dark, seed=7, bolts=True):
    img = noise_texture(base, 5, seed)
    d = ImageDraw.Draw(img)
    for x in (0, 5, 10, 15):
        d.line([(x, 0), (x, 15)], fill=dark + (255,))
    for y in (0, 5, 10, 15):
        d.line([(0, y), (15, y)], fill=dark + (255,))
    for y in range(1, 15):
        for x in range(1, 15):
            if (x % 5 == 1 and y % 5 == 1):
                d.point((x, y), fill=light + (255,))
    if bolts:
        for bx, by in ((2, 2), (13, 2), (2, 13), (13, 13)):
            d.point((bx, by), fill=(225, 230, 238, 255))
            d.point((bx + 1, by + 1), fill=dark + (255,))
    return img


def make_block_textures():
    save_png(ore_texture((122, 122, 122), 16, (58, 200, 160), (24, 92, 80), 11), "textures/block/naquadah_ore.png")
    save_png(ore_texture((66, 66, 72), 12, (72, 220, 178), (26, 104, 92), 12, True), "textures/block/deepslate_naquadah_ore.png")
    save_png(ore_texture((122, 122, 122), 16, (188, 96, 236), (86, 38, 132), 13), "textures/block/naquadria_ore.png")
    save_png(ore_texture((122, 122, 122), 16, (208, 226, 236), (116, 144, 164), 14), "textures/block/trinium_ore.png")
    save_png(ore_texture((66, 66, 72), 12, (226, 242, 250), (130, 160, 184), 15, True), "textures/block/deepslate_trinium_ore.png")
    save_png(metal_texture((46, 50, 58), (90, 98, 112), (22, 24, 30), 21), "textures/block/raw_naquadah_block.png")
    save_png(metal_texture((38, 62, 62), (88, 138, 134), (16, 28, 30), 22), "textures/block/naquadah_block.png")
    save_png(metal_texture((62, 40, 82), (130, 86, 164), (24, 14, 36), 23), "textures/block/naquadria_block.png")
    save_png(metal_texture((142, 154, 168), (222, 232, 242), (66, 78, 94), 24), "textures/block/trinium_block.png")
    save_png(noise_texture((210, 168, 96), 16, 31), "textures/block/abydos_sand.png")

    sand = noise_texture((210, 168, 96), 12, 32)
    d = ImageDraw.Draw(sand)
    for y in (3, 7, 11, 14):
        d.line([(0, y), (15, y)], fill=(188, 144, 76, 255))
    for y in (4, 8, 12):
        d.line([(0, y), (15, y)], fill=(222, 184, 112, 255))
    save_png(sand, "textures/block/abydos_sandstone_side.png")
    top = noise_texture((214, 174, 104), 10, 33)
    d = ImageDraw.Draw(top)
    for x, y in ((3, 3), (4, 3), (11, 9), (10, 9), (5, 12)):
        d.point((x, y), fill=(184, 140, 72, 255))
    save_png(top, "textures/block/abydos_sandstone_top.png")

    # DHD side and top.
    side = noise_texture((50, 58, 70), 6, 41)
    d = ImageDraw.Draw(side)
    d.rectangle([0, 0, 15, 2], fill=(72, 82, 98, 255))
    d.rectangle([0, 13, 15, 15], fill=(34, 40, 50, 255))
    d.line([(0, 3), (15, 3)], fill=(20, 24, 32, 255))
    d.line([(7, 4), (7, 12)], fill=(32, 38, 48, 255))
    d.point((2, 6), fill=(220, 178, 76, 255))
    d.point((2, 7), fill=(158, 120, 44, 255))
    d.point((13, 6), fill=(220, 178, 76, 255))
    d.point((13, 7), fill=(158, 120, 44, 255))
    save_png(side, "textures/block/dhd_side.png")
    top = noise_texture((38, 44, 56), 5, 42)
    d = ImageDraw.Draw(top)
    d.ellipse([1, 1, 14, 14], fill=(146, 36, 34, 255), outline=(228, 190, 92, 255))
    d.ellipse([4, 4, 11, 11], fill=(196, 58, 48, 255), outline=(90, 18, 22, 255))
    d.ellipse([6, 6, 9, 9], fill=(244, 130, 96, 255))
    for x, y in ((7, 1), (7, 14), (1, 7), (14, 7)):
        d.point((x, y), fill=(255, 224, 132, 255))
    save_png(top, "textures/block/dhd_top.png")

    # Stargate base used by the block model.
    base = metal_texture((38, 62, 62), (88, 138, 134), (16, 28, 30), 43)
    save_png(base, "textures/block/stargate_base.png")

    # ---- SGC base, power and machines ----
    save_png(metal_texture((144, 150, 158), (194, 202, 212), (82, 90, 102), 61, False), "textures/block/sgc_wall.png")
    save_png(metal_texture((66, 72, 82), (104, 112, 124), (28, 32, 40), 62, False), "textures/block/sgc_floor.png")

    lamp = noise_texture((246, 240, 204), 7, 63)
    d = ImageDraw.Draw(lamp)
    d.rectangle([0, 0, 15, 15], outline=(128, 136, 146, 255))
    d.line([(8, 1), (8, 14)], fill=(210, 202, 166, 255))
    d.line([(1, 8), (14, 8)], fill=(210, 202, 166, 255))
    save_png(lamp, "textures/block/sgc_light.png")

    door = metal_texture((70, 76, 86), (118, 126, 138), (30, 34, 42), 64, False)
    d = ImageDraw.Draw(door)
    d.rectangle([0, 0, 15, 1], fill=(46, 52, 62, 255))
    d.rectangle([0, 13, 15, 15], fill=(212, 164, 44, 255))
    for x in range(0, 16, 4):
        d.line([(x, 13), (x + 2, 15)], fill=(42, 44, 50, 255))
    d.line([(7, 2), (7, 12)], fill=(42, 48, 58, 255))
    for y in (4, 8):
        d.point((5, y), fill=(168, 178, 190, 255))
        d.point((10, y), fill=(168, 178, 190, 255))
    save_png(door, "textures/block/blast_door.png")

    console = metal_texture((62, 70, 82), (100, 110, 126), (26, 32, 42), 65, False)
    d = ImageDraw.Draw(console)
    d.rectangle([2, 2, 13, 8], fill=(14, 34, 38, 255), outline=(126, 138, 152, 255))
    d.line([(3, 5), (5, 7), (8, 3), (12, 6)], fill=(90, 232, 196, 255))
    d.rectangle([3, 10, 5, 12], fill=(64, 206, 116, 255))
    d.rectangle([7, 10, 9, 12], fill=(210, 62, 52, 255))
    d.rectangle([11, 10, 13, 12], fill=(226, 182, 72, 255))
    save_png(console, "textures/block/iris_control_front.png")

    gen = metal_texture((56, 64, 76), (96, 108, 124), (24, 30, 40), 66)
    d = ImageDraw.Draw(gen)
    d.rectangle([7, 2, 8, 13], fill=(30, 148, 136, 255))
    d.rectangle([6, 3, 9, 4], fill=(160, 240, 220, 255))
    d.rectangle([6, 11, 9, 12], fill=(160, 240, 220, 255))
    d.point((7, 7), fill=(226, 255, 246, 255))
    save_png(gen, "textures/block/generator_side.png")
    gtop = metal_texture((60, 68, 80), (102, 114, 130), (26, 32, 42), 67, False)
    d = ImageDraw.Draw(gtop)
    for y in (3, 5, 7, 9, 11, 13):
        d.line([(3, y), (12, y)], fill=(26, 32, 42, 255))
    d.rectangle([6, 6, 9, 9], fill=(30, 148, 136, 255))
    save_png(gtop, "textures/block/generator_top.png")

    save_png(metal_texture((50, 74, 82), (106, 148, 158), (18, 32, 40), 68), "textures/block/reactor_casing.png")
    core = noise_texture((44, 126, 148), 20, 69)
    d = ImageDraw.Draw(core)
    d.rectangle([4, 4, 11, 11], fill=(68, 202, 216, 255), outline=(198, 250, 255, 255))
    d.rectangle([6, 6, 9, 9], fill=(230, 255, 255, 255))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14), (7, 1), (8, 14)):
        d.point((x, y), fill=(118, 232, 240, 255))
    save_png(core, "textures/block/reactor_core.png")

    rside = metal_texture((62, 76, 90), (112, 132, 148), (24, 34, 44), 70)
    d = ImageDraw.Draw(rside)
    d.rectangle([7, 0, 8, 15], fill=(30, 108, 118, 255))
    d.rectangle([6, 4, 9, 5], fill=(126, 220, 226, 255))
    d.rectangle([6, 10, 9, 11], fill=(126, 220, 226, 255))
    save_png(rside, "textures/block/reactor_controller_side.png")
    rfront = metal_texture((58, 70, 84), (106, 122, 140), (22, 30, 42), 71, False)
    d = ImageDraw.Draw(rfront)
    d.rectangle([2, 2, 13, 8], fill=(12, 34, 44, 255), outline=(130, 146, 162, 255))
    d.ellipse([4, 3, 9, 8], fill=(64, 198, 210, 255), outline=(196, 248, 252, 255))
    d.point((11, 4), fill=(238, 182, 72, 255))
    d.point((11, 6), fill=(92, 226, 156, 255))
    d.rectangle([4, 10, 6, 12], fill=(64, 198, 210, 255))
    d.rectangle([9, 10, 11, 12], fill=(210, 70, 58, 255))
    save_png(rfront, "textures/block/reactor_controller_front.png")
    rtop = metal_texture((64, 78, 92), (116, 136, 152), (26, 36, 46), 72, False)
    d = ImageDraw.Draw(rtop)
    d.ellipse([4, 4, 11, 11], fill=(30, 154, 168, 255), outline=(148, 228, 236, 255))
    d.ellipse([6, 6, 9, 9], fill=(206, 250, 252, 255))
    save_png(rtop, "textures/block/reactor_controller_top.png")

    def ring_tex(seed, active):
        img = metal_texture((76, 86, 98), (128, 142, 158), (32, 40, 50), seed, False)
        d = ImageDraw.Draw(img)
        d.ellipse([1, 1, 14, 14], outline=(46, 56, 68, 255))
        d.ellipse([3, 3, 12, 12], outline=(104, 118, 134, 255))
        d.ellipse([6, 6, 9, 9], fill=(30, 38, 48, 255))
        if active:
            d.ellipse([2, 2, 13, 13], outline=(98, 224, 232, 255))
            d.ellipse([5, 5, 10, 10], fill=(188, 248, 252, 255))
            for x, y in ((7, 0), (8, 15), (0, 7), (15, 8)):
                d.point((x, y), fill=(230, 255, 255, 255))
            d.point((4, 4), fill=(126, 232, 240, 255))
            d.point((11, 11), fill=(126, 232, 240, 255))
        return img

    save_png(ring_tex(73, False), "textures/block/transport_rings_off.png")
    save_png(ring_tex(73, True), "textures/block/transport_rings_on.png")

    # Ship hull and core blocks.
    hull = metal_texture((88, 86, 80), (142, 136, 122), (38, 38, 36), 74)
    d = ImageDraw.Draw(hull)
    d.line([(0, 8), (15, 8)], fill=(122, 106, 74, 255))
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        d.point((x, y), fill=(214, 182, 112, 255))
    save_png(hull, "textures/block/ship_hull.png")

    def core_textures(name, glow, seed):
        side = metal_texture((64, 60, 54), (110, 104, 92), (28, 26, 24), seed)
        d = ImageDraw.Draw(side)
        d.rectangle([6, 6, 9, 9], fill=glow + (255,), outline=(245, 240, 214, 255))
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            d.point((x, y), fill=(220, 186, 100, 255))
        save_png(side, f"textures/block/{name}_core_side.png")
        top = metal_texture((72, 68, 60), (122, 114, 98), (30, 28, 26), seed + 1, False)
        d = ImageDraw.Draw(top)
        d.ellipse([3, 3, 12, 12], fill=glow + (255,), outline=(245, 240, 214, 255))
        d.ellipse([6, 6, 9, 9], fill=(245, 250, 244, 255))
        save_png(top, f"textures/block/{name}_core_top.png")
        front = metal_texture((60, 56, 50), (108, 100, 88), (26, 24, 22), seed + 2, False)
        d = ImageDraw.Draw(front)
        d.rectangle([2, 2, 13, 13], fill=(20, 24, 28, 255), outline=(200, 168, 92, 255))
        d.ellipse([5, 5, 10, 10], fill=glow + (255,))
        d.point((7, 7), fill=(255, 255, 250, 255))
        for x, y in ((7, 1), (7, 14), (1, 7), (14, 7)):
            d.point((x, y), fill=(230, 194, 104, 255))
        save_png(front, f"textures/block/{name}_core_front.png")

    core_textures("death_glider", (230, 162, 62), 75)
    core_textures("alkesh", (224, 118, 52), 78)
    core_textures("haatak", (240, 204, 96), 81)

    # Atlantis city blocks, city shield core and Puddle Jumper core.
    save_png(metal_texture((92, 112, 132), (154, 178, 200), (42, 54, 68), 84), "textures/block/atlantis_wall.png")
    aw = Image.open(ASSETS / "textures/block/atlantis_wall.png").convert("RGBA")
    ad = ImageDraw.Draw(aw)
    ad.rectangle([2, 2, 13, 13], outline=(196, 218, 236, 255))
    ad.line([(0, 8), (15, 8)], fill=(122, 144, 166, 255))
    save_png(aw, "textures/block/atlantis_wall.png")
    save_png(metal_texture((118, 126, 136), (176, 188, 200), (56, 62, 70), 85), "textures/block/atlantis_floor.png")
    al = metal_texture((142, 216, 232), (226, 250, 255), (68, 128, 148), 86, False)
    ad2 = ImageDraw.Draw(al)
    ad2.rectangle([2, 2, 13, 13], fill=(180, 240, 252, 255), outline=(244, 255, 255, 255))
    ad2.line([(0, 8), (15, 8)], fill=(96, 176, 198, 255))
    ad2.line([(8, 0), (8, 15)], fill=(96, 176, 198, 255))
    save_png(al, "textures/block/atlantis_light.png")
    csc = metal_texture((70, 86, 104), (126, 150, 176), (30, 38, 48), 87)
    cd = ImageDraw.Draw(csc)
    cd.ellipse([4, 4, 11, 11], fill=(44, 104, 132, 255), outline=(204, 232, 246, 255))
    cd.point((7, 7), fill=(158, 226, 246, 255))
    save_png(csc, "textures/block/city_shield_core.png")
    csco = metal_texture((86, 128, 156), (176, 222, 244), (38, 66, 86), 88)
    cd2 = ImageDraw.Draw(csco)
    cd2.ellipse([3, 3, 12, 12], fill=(86, 208, 242, 255), outline=(240, 254, 255, 255))
    cd2.ellipse([6, 6, 9, 9], fill=(240, 254, 255, 255))
    save_png(csco, "textures/block/city_shield_core_on.png")
    core_textures("puddle_jumper", (96, 214, 236), 89)
    core_textures("wraith_dart", (96, 200, 158), 92)
    core_textures("hive_ship", (176, 110, 212), 95)
    core_textures("daedalus", (120, 210, 240), 98)

    # Dialing computer and power relay textures.
    dc = metal_texture((58, 66, 78), (104, 116, 132), (24, 30, 40), 105, False)
    d = ImageDraw.Draw(dc)
    d.rectangle([1, 1, 14, 6], fill=(10, 24, 34, 255), outline=(142, 158, 176, 255))
    d.line([(2, 4), (5, 3), (8, 5), (13, 2)], fill=(92, 232, 198, 255))
    for x in (3, 6, 9, 12):
        d.point((x, 10), fill=(230, 186, 74, 255))
        d.point((x, 12), fill=(62, 192, 206, 255))
    d.line([(2, 8), (13, 8)], fill=(122, 134, 150, 255))
    save_png(dc, "textures/block/dialing_computer_front.png")
    dcs = metal_texture((60, 68, 80), (106, 118, 134), (26, 32, 42), 106, True)
    save_png(dcs, "textures/block/dialing_computer_side.png")
    pr = metal_texture((42, 92, 102), (112, 198, 208), (16, 38, 46), 107)
    d = ImageDraw.Draw(pr)
    d.ellipse([4, 4, 11, 11], fill=(38, 148, 162, 255), outline=(196, 248, 252, 255))
    d.ellipse([6, 6, 9, 9], fill=(214, 252, 254, 255))
    for x, y in ((7, 1), (7, 14), (1, 7), (14, 7)):
        d.point((x, y), fill=(240, 185, 76, 255))
    save_png(pr, "textures/block/power_relay.png")

    # MALP rover entity skin.
    malp = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(malp)
    rng = random.Random(81)
    for y in range(32):
        for x in range(32):
            n = rng.randint(-10, 10)
            base_col = (86, 100, 88) if y < 16 else (66, 78, 74)
            d.point((x, y), fill=(clamp(base_col[0] + n), clamp(base_col[1] + n), clamp(base_col[2] + n), 255))
    d.rectangle([2, 14, 29, 16], fill=(46, 54, 56, 255))
    d.rectangle([4, 4, 13, 10], fill=(42, 50, 54, 255))
    d.rectangle([6, 6, 11, 8], fill=(114, 226, 236, 255))
    d.rectangle([19, 5, 27, 11], fill=(54, 64, 64, 255))
    d.rectangle([21, 7, 25, 9], fill=(238, 176, 62, 255))
    d.rectangle([0, 18, 31, 21], fill=(52, 56, 58, 255))
    for x in range(0, 32, 8):
        d.rectangle([x + 1, 22, x + 6, 30], fill=(38, 40, 44, 255))
        d.point((x + 3, 26), fill=(118, 120, 124, 255))
    save_png(malp, "textures/entity/malp.png")

    # Jaffa and Goa'uld humanoid skins (light base so the renderer tint colours them).
    def humanoid_skin(base, trim, seed, eyes):
        img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        rng = random.Random(seed)
        for y in range(32):
            for x in range(32):
                n = rng.randint(-8, 8)
                d.point((x, y), fill=(clamp(base[0] + n), clamp(base[1] + n), clamp(base[2] + n), 255))
        for y in (5, 11, 17, 23, 29):
            d.line([(0, y), (31, y)], fill=trim + (255,))
        for x in (4, 12, 20, 28):
            d.line([(x, 0), (x, 31)], fill=tuple(max(0, c - 40) for c in base) + (255,))
        d.rectangle([11, 14, 20, 22], outline=trim + (255,))
        for x in range(13, 19, 2):
            d.point((x, 18), fill=eyes + (255,))
        d.rectangle([12, 2, 19, 5], fill=trim + (255,))
        return img

    save_png(humanoid_skin((200, 172, 146), (128, 96, 58), 91, (255, 250, 220)), "textures/entity/jaffa.png")
    save_png(humanoid_skin((176, 178, 186), (86, 86, 96), 92, (255, 236, 150)), "textures/entity/first_prime.png")
    save_png(humanoid_skin((240, 214, 150), (156, 126, 52), 93, (255, 250, 230)), "textures/entity/system_lord.png")
    save_png(humanoid_skin((216, 182, 150), (96, 126, 104), 97, (120, 226, 190)), "textures/entity/tok_ra.png")
    save_png(humanoid_skin((132, 146, 122), (58, 68, 54), 98, (196, 236, 120)), "textures/entity/wraith.png")
    save_png(humanoid_skin((206, 204, 198), (128, 132, 138), 100, (24, 26, 34)), "textures/entity/asgard.png")
    save_png(humanoid_skin((204, 196, 188), (74, 32, 36), 101, (250, 220, 120)), "textures/entity/ori_prior.png")
    save_png(humanoid_skin((124, 138, 114), (40, 46, 38), 99, (222, 204, 122)), "textures/entity/wraith_queen.png")

    # Replicator skin.
    rimg = Image.new("RGBA", (16, 16), (176, 182, 174, 255))
    rd = ImageDraw.Draw(rimg)
    for y in range(0, 16, 4):
        rd.line([(0, y), (15, y)], fill=(116, 122, 116, 255))
    for x in range(0, 16, 4):
        rd.line([(x, 0), (x, 15)], fill=(146, 152, 146, 255))
    rd.rectangle([5, 5, 10, 10], fill=(226, 232, 224, 255), outline=(88, 94, 90, 255))
    save_png(rimg, "textures/entity/replicator.png")

    # Ship skins.
    def ship_skin(name, base, trim, seed):
        img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        rng = random.Random(seed)
        for y in range(32):
            for x in range(32):
                n = rng.randint(-9, 9)
                d.point((x, y), fill=(clamp(base[0] + n), clamp(base[1] + n), clamp(base[2] + n), 255))
        for y in (6, 15, 24):
            d.line([(0, y), (31, y)], fill=trim + (255,))
        for x in range(0, 32, 8):
            d.line([(x, 0), (x, 31)], fill=tuple(max(0, c - 35) for c in base) + (255,))
        d.rectangle([11, 11, 20, 20], outline=trim + (255,))
        d.rectangle([14, 14, 17, 17], fill=(90, 214, 220, 255))
        return img

    save_png(ship_skin("death_glider", (152, 122, 76), (92, 68, 38), 94), "textures/entity/death_glider.png")
    save_png(ship_skin("al_kesh", (116, 94, 68), (70, 56, 40), 95), "textures/entity/alkesh.png")
    save_png(ship_skin("ha_tak", (204, 166, 80), (124, 92, 36), 96), "textures/entity/ha_tak.png")
    save_png(ship_skin("puddle_jumper", (148, 162, 174), (92, 174, 196), 98), "textures/entity/puddle_jumper.png")
    save_png(ship_skin("wraith_dart", (94, 112, 92), (148, 110, 190), 99), "textures/entity/wraith_dart.png")
    save_png(ship_skin("hive_ship", (84, 102, 82), (168, 110, 212), 100), "textures/entity/hive_ship.png")
    save_png(ship_skin("daedalus", (146, 154, 162), (110, 190, 220), 101), "textures/entity/daedalus.png")

    # Bullet tracer skin (8x8).
    bimg = Image.new("RGBA", (8, 8), (255, 238, 170, 255))
    bd = ImageDraw.Draw(bimg)
    bd.rectangle([0, 0, 7, 7], fill=(255, 244, 196, 255))
    bd.rectangle([2, 2, 5, 5], fill=(255, 255, 255, 255))
    save_png(bimg, "textures/entity/bullet.png")

    # SGC armour layers (64x32 camo, placed by the vanilla armour layer).
    def armor_layer(seed, dark):
        img = Image.new("RGBA", (64, 32), (86, 104, 78, 255))
        d = ImageDraw.Draw(img)
        rng = random.Random(seed)
        for _ in range(280):
            x = rng.randint(0, 63)
            y = rng.randint(0, 31)
            w = rng.randint(1, 4)
            h = rng.randint(1, 3)
            col = rng.choice([(70, 88, 66), (100, 118, 88), (54, 70, 56), (124, 132, 102)])
            if dark:
                col = tuple(max(0, c - 18) for c in col)
            d.rectangle([x, y, min(63, x + w), min(31, y + h)], fill=col + (255,))
        d.rectangle([0, 0, 63, 31], outline=(42, 52, 44, 255))
        return img

    save_png(armor_layer(101, False), "textures/models/armor/sgc_layer_1.png")
    save_png(armor_layer(102, True), "textures/models/armor/sgc_layer_2.png")


def make_item_textures():
    def raw(name, color, dark, seed):
        rng = random.Random(seed)
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        pts = [(3, 9), (5, 4), (9, 2), (13, 6), (14, 10), (11, 14), (6, 14)]
        d.polygon(pts, fill=color + (255,), outline=dark + (255,))
        for _ in range(7):
            x = rng.randint(5, 11)
            y = rng.randint(5, 11)
            d.point((x, y), fill=dark + (255,))
            d.point((x - 1, y - 1), fill=tuple(min(255, c + 35) for c in color) + (255,))
        save_png(img, f"textures/item/{name}.png")

    def ingot(name, color, dark, light):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        d.polygon([(2, 10), (5, 6), (12, 5), (14, 8), (12, 11), (4, 12)], fill=color + (255,), outline=dark + (255,))
        d.line([(5, 7), (12, 6)], fill=light + (255,))
        d.line([(4, 9), (11, 9)], fill=light + (255,))
        d.line([(5, 11), (10, 10)], fill=dark + (255,))
        save_png(img, f"textures/item/{name}.png")

    raw("raw_naquadah", (54, 168, 138), (18, 70, 62), 51)
    ingot("naquadah_ingot", (68, 146, 132), (20, 62, 58), (150, 224, 208))
    raw("raw_naquadria", (156, 74, 196), (64, 24, 96), 52)
    ingot("naquadria_ingot", (150, 92, 198), (62, 28, 92), (222, 176, 250))
    raw("raw_trinium", (166, 184, 198), (74, 88, 104), 53)
    ingot("trinium_ingot", (176, 194, 208), (72, 88, 104), (244, 250, 255))

    # Address book.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([2, 1, 13, 14], radius=1, fill=(28, 52, 92, 255), outline=(196, 154, 64, 255))
    d.line([(4, 2), (4, 13)], fill=(16, 30, 54, 255))
    d.line([(6, 5), (8, 8), (6, 11)], fill=(240, 190, 86, 255))
    d.line([(8, 8), (11, 8)], fill=(240, 190, 86, 255))
    d.point((10, 4), fill=(140, 210, 255, 255))
    d.point((11, 11), fill=(140, 210, 255, 255))
    save_png(img, "textures/item/address_book.png")

    # Stargate item icon.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse([1, 1, 14, 14], fill=(172, 180, 192, 255), outline=(74, 82, 96, 255))
    d.ellipse([4, 4, 11, 11], fill=(24, 64, 128, 255))
    d.ellipse([6, 6, 9, 9], fill=(122, 202, 250, 255))
    for x, y in ((7, 0), (7, 15), (0, 7), (15, 7), (3, 3), (12, 3), (3, 12), (12, 12)):
        d.point((x, y), fill=(250, 190, 80, 255))
    save_png(img, "textures/item/stargate.png")

    # Naquadah crystal.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(8, 1), (13, 6), (11, 14), (5, 14), (3, 6)], fill=(60, 190, 186, 255), outline=(18, 78, 82, 255))
    d.line([(8, 1), (8, 14)], fill=(176, 244, 238, 255))
    d.line([(4, 6), (11, 12)], fill=(34, 132, 132, 255))
    d.line([(12, 6), (5, 12)], fill=(34, 132, 132, 255))
    d.point((7, 4), fill=(236, 255, 252, 255))
    save_png(img, "textures/item/crystal.png")

    # Control crystal with gold contacts.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(8, 1), (12, 5), (12, 11), (8, 15), (4, 11), (4, 5)], fill=(224, 112, 64, 255), outline=(92, 34, 22, 255))
    d.rectangle([6, 4, 9, 10], fill=(248, 192, 92, 255))
    d.line([(8, 2), (8, 13)], fill=(255, 236, 190, 255))
    d.line([(4, 5), (11, 5)], fill=(196, 82, 42, 255))
    d.line([(4, 11), (11, 11)], fill=(196, 82, 42, 255))
    d.point((7, 7), fill=(104, 230, 226, 255))
    save_png(img, "textures/item/control_crystal.png")

    # ZPM canister.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([4, 3, 11, 13], fill=(32, 150, 152, 255), outline=(14, 64, 72, 255))
    d.rectangle([3, 1, 12, 3], fill=(206, 172, 82, 255), outline=(98, 74, 28, 255))
    d.rectangle([3, 13, 12, 15], fill=(206, 172, 82, 255), outline=(98, 74, 28, 255))
    d.rectangle([6, 5, 9, 11], fill=(104, 236, 226, 255), outline=(206, 255, 250, 255))
    d.line([(7, 6), (7, 10)], fill=(240, 255, 254, 255))
    for y in (5, 8, 11):
        d.point((5, y), fill=(210, 176, 86, 255))
        d.point((10, y), fill=(210, 176, 86, 255))
    save_png(img, "textures/item/zpm.png")

    # MALP spawn egg.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse([4, 1, 11, 15], fill=(84, 98, 92, 255), outline=(30, 38, 40, 255))
    for x, y in ((7, 4), (9, 6), (6, 8), (10, 9), (8, 11), (7, 13)):
        d.rectangle([x, y, x + 1, y + 1], fill=(240, 178, 62, 255))
    save_png(img, "textures/item/malp_spawn_egg.png")

    # Staff weapon.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line([(2, 14), (12, 4)], fill=(176, 134, 58, 255), width=2)
    d.line([(3, 13), (11, 5)], fill=(224, 190, 108, 255))
    d.line([(10, 3), (14, 1)], fill=(110, 92, 58, 255), width=2)
    d.ellipse([11, 1, 14, 4], fill=(72, 220, 218, 255), outline=(230, 255, 252, 255))
    d.point((5, 11), fill=(104, 66, 32, 255))
    d.point((7, 9), fill=(104, 66, 32, 255))
    d.line([(4, 5), (7, 2)], fill=(190, 144, 64, 255))
    save_png(img, "textures/item/staff_weapon.png")

    # Zat'nik'tel.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.arc([4, 3, 14, 13], 190, 50, fill=(70, 78, 94, 255), width=2)
    d.arc([6, 5, 12, 11], 190, 50, fill=(114, 126, 148, 255), width=1)
    d.rectangle([2, 6, 6, 12], fill=(42, 48, 62, 255), outline=(18, 22, 30, 255))
    d.rectangle([3, 8, 5, 10], fill=(92, 226, 236, 255))
    d.point((13, 4), fill=(198, 250, 255, 255))
    d.line([(8, 8), (12, 9)], fill=(62, 192, 206, 255))
    save_png(img, "textures/item/zat.png")

    # Ribbon device.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([2, 6, 13, 11], radius=1, fill=(128, 92, 48, 255), outline=(58, 38, 18, 255))
    d.rectangle([5, 4, 10, 8], fill=(208, 164, 76, 255), outline=(90, 64, 26, 255))
    d.rectangle([7, 5, 8, 7], fill=(242, 252, 250, 255))
    d.point((3, 8), fill=(110, 226, 230, 255))
    d.point((12, 8), fill=(110, 226, 230, 255))
    d.point((7, 10), fill=(80, 60, 34, 255))
    save_png(img, "textures/item/ribbon_device.png")

    # Goa'uld healing device.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse([3, 5, 12, 13], fill=(122, 88, 44, 255), outline=(58, 38, 18, 255))
    d.rectangle([6, 1, 9, 7], fill=(206, 62, 58, 255), outline=(84, 22, 22, 255))
    d.rectangle([7, 2, 8, 5], fill=(255, 190, 182, 255))
    d.ellipse([5, 7, 10, 11], fill=(44, 196, 190, 255), outline=(206, 255, 250, 255))
    d.point((7, 8), fill=(240, 255, 254, 255))
    save_png(img, "textures/item/healing_device.png")

    # Jaffa, First Prime and System Lord spawn eggs.
    def egg(name, base, spots):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        d.ellipse([4, 1, 11, 15], fill=base + (255,), outline=(24, 24, 28, 255))
        for x, y in ((7, 4), (9, 6), (6, 8), (10, 9), (8, 11), (7, 13)):
            d.rectangle([x, y, x + 1, y + 1], fill=spots + (255,))
        save_png(img, f"textures/item/{name}.png")

    egg("jaffa_spawn_egg", (118, 72, 48), (222, 176, 74))
    egg("first_prime_spawn_egg", (48, 48, 56), (234, 206, 94))
    egg("system_lord_spawn_egg", (116, 42, 36), (255, 222, 112))
    egg("tokra_spawn_egg", (79, 122, 102), (242, 193, 78))
    egg("replicator_spawn_egg", (180, 186, 178), (232, 236, 228))
    egg("wraith_spawn_egg", (74, 90, 72), (196, 232, 138))
    egg("wraith_queen_spawn_egg", (58, 68, 56), (216, 194, 122))
    egg("asgard_spawn_egg", (200, 200, 198), (106, 116, 128))
    egg("ori_prior_spawn_egg", (74, 32, 36), (210, 170, 84))

    # Asgard beaming device.
    bimg2 = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    bd2 = ImageDraw.Draw(bimg2)
    bd2.rounded_rectangle([4, 8, 11, 14], radius=1, fill=(150, 154, 160, 255), outline=(54, 58, 64, 255))
    bd2.rectangle([6, 3, 9, 8], fill=(208, 212, 216, 255), outline=(82, 86, 92, 255))
    bd2.rectangle([7, 1, 8, 3], fill=(150, 232, 250, 255))
    bd2.point((5, 10), fill=(140, 226, 246, 255))
    bd2.point((10, 10), fill=(140, 226, 246, 255))
    bd2.point((7, 12), fill=(240, 252, 255, 255))
    save_png(bimg2, "textures/item/asgard_beaming_device.png")

    # P90 and MP5.
    def gun_icon(name, body, accent):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        d.rectangle([1, 5, 12, 8], fill=body + (255,), outline=(25, 28, 32, 255))
        d.rectangle([12, 6, 15, 8], fill=accent + (255,), outline=(25, 28, 32, 255))
        d.polygon([(4, 9), (7, 9), (6, 14), (3, 14)], fill=(54, 58, 64, 255), outline=(25, 28, 32, 255))
        d.line([(9, 9), (12, 14)], fill=body + (255,))
        d.rectangle([5, 4, 10, 5], fill=accent + (255,))
        d.point((2, 6), fill=(190, 198, 208, 255))
        save_png(img, f"textures/item/{name}.png")

    gun_icon("p90", (44, 48, 56), (156, 142, 108))
    gun_icon("mp5", (36, 40, 46), (72, 78, 88))

    def magazine_icon(name, body, accent):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        d.rounded_rectangle([4, 2, 11, 14], radius=1, fill=body + (255,), outline=(25, 28, 32, 255))
        d.rectangle([5, 1, 10, 3], fill=accent + (255,), outline=(25, 28, 32, 255))
        for y in (5, 7, 9, 11):
            d.line([(6, y), (9, y)], fill=accent + (255,))
        d.point((5, 13), fill=(190, 198, 208, 255))
        save_png(img, "textures/item/" + name + ".png")

    magazine_icon("p90_magazine", (44, 48, 56), (156, 142, 108))
    magazine_icon("mp5_magazine", (36, 40, 46), (120, 128, 140))

    # SGC armour item icons.
    def armor_icon(name, kind, seed):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        camo = [(86, 104, 78), (64, 82, 62), (110, 124, 92), (72, 86, 70)]
        rng = random.Random(seed)
        if kind == "helmet":
            d.ellipse([3, 2, 12, 13], fill=(86, 104, 78, 255), outline=(40, 50, 42, 255))
            d.rectangle([5, 7, 10, 9], fill=(30, 38, 40, 255))
        elif kind == "chestplate":
            d.polygon([(4, 2), (11, 2), (14, 5), (12, 14), (3, 14), (1, 5)], fill=(86, 104, 78, 255), outline=(40, 50, 42, 255))
            d.rectangle([6, 3, 9, 5], fill=(44, 54, 46, 255))
        elif kind == "leggings":
            d.polygon([(3, 2), (12, 2), (11, 14), (8, 14), (7, 7), (6, 14), (4, 14)], fill=(86, 104, 78, 255), outline=(40, 50, 42, 255))
        else:
            d.rectangle([2, 6, 6, 13], fill=(86, 104, 78, 255), outline=(40, 50, 42, 255))
            d.rectangle([9, 6, 13, 13], fill=(86, 104, 78, 255), outline=(40, 50, 42, 255))
        for _ in range(14):
            x = rng.randint(2, 12)
            y = rng.randint(3, 12)
            d.point((x, y), fill=rng.choice(camo) + (255,))
        save_png(img, f"textures/item/{name}.png")

    armor_icon("sgc_helmet", "helmet", 111)
    armor_icon("sgc_chestplate", "chestplate", 112)
    armor_icon("sgc_leggings", "leggings", 113)
    armor_icon("sgc_boots", "boots", 114)

    # Pegasus Stargate item icon.
    pimg = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    pd = ImageDraw.Draw(pimg)
    pd.ellipse([2, 2, 13, 13], outline=(148, 172, 190, 255), width=2)
    pd.ellipse([5, 5, 10, 10], fill=(86, 178, 224, 255), outline=(206, 238, 252, 255))
    for x, y in ((7, 0), (14, 7), (7, 14), (1, 7)):
        pd.point((x, y), fill=(110, 206, 246, 255))
    pd.point((7, 7), fill=(244, 254, 255, 255))
    save_png(pimg, "textures/item/pegasus_stargate.png")


    # v0.17.0 items.
    ingot("refined_naquadah", (206, 178, 92), (96, 70, 26), (255, 242, 190))
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([3, 1, 12, 14], radius=1, fill=(44, 70, 104, 255), outline=(202, 164, 76, 255))
    d.line([(5, 2), (5, 13)], fill=(24, 42, 68, 255))
    d.line([(7, 5), (10, 5)], fill=(224, 190, 100, 255))
    d.line([(7, 7), (10, 7)], fill=(224, 190, 100, 255))
    d.line([(7, 9), (10, 9)], fill=(224, 190, 100, 255))
    d.rectangle([7, 11, 10, 12], fill=(92, 210, 228, 255))
    save_png(img, "textures/item/gate_manual.png")
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(3, 2), (12, 3), (13, 13), (4, 14), (2, 8)], fill=(218, 198, 152, 255), outline=(126, 106, 68, 255))
    d.line([(5, 5), (10, 5)], fill=(92, 74, 50, 255))
    d.line([(5, 7), (11, 7)], fill=(92, 74, 50, 255))
    d.line([(5, 9), (9, 9)], fill=(92, 74, 50, 255))
    d.point((10, 11), fill=(176, 62, 52, 255))
    d.point((9, 12), fill=(176, 62, 52, 255))
    save_png(img, "textures/item/address_note.png")
    def ap_mag(name, body):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        d.rounded_rectangle([4, 2, 11, 14], radius=1, fill=body + (255,), outline=(25, 28, 32, 255))
        d.rectangle([5, 1, 10, 3], fill=(198, 82, 52, 255), outline=(25, 28, 32, 255))
        for y in (5, 7, 9, 11):
            d.line([(6, y), (9, y)], fill=(214, 170, 92, 255))
        d.point((7, 13), fill=(232, 220, 190, 255))
        save_png(img, "textures/item/" + name + ".png")
    ap_mag("p90_ap_magazine", (52, 44, 44))
    ap_mag("mp5_ap_magazine", (42, 40, 40))
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse([3, 7, 12, 13], fill=(52, 58, 68, 255), outline=(20, 24, 30, 255))
    d.ellipse([5, 8, 10, 11], fill=(102, 208, 226, 255), outline=(220, 250, 255, 255))
    d.rectangle([7, 2, 8, 8], fill=(40, 44, 52, 255), outline=(20, 24, 30, 255))
    d.rectangle([5, 2, 10, 4], fill=(36, 40, 48, 255), outline=(20, 24, 30, 255))
    d.point((11, 9), fill=(240, 252, 255, 255))
    save_png(img, "textures/item/gun_scope.png")
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([2, 5, 13, 10], radius=2, fill=(46, 50, 58, 255), outline=(20, 24, 30, 255))
    for x in (4, 6, 8, 10):
        d.line([(x, 6), (x, 9)], fill=(72, 78, 88, 255))
    d.rectangle([1, 6, 3, 9], fill=(36, 40, 46, 255), outline=(20, 24, 30, 255))
    d.rectangle([8, 3, 10, 5], fill=(30, 34, 40, 255))
    save_png(img, "textures/item/gun_suppressor.png")
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse([4, 5, 11, 13], fill=(72, 88, 62, 255), outline=(28, 38, 26, 255))
    d.rectangle([6, 3, 9, 6], fill=(140, 150, 130, 255), outline=(40, 48, 40, 255))
    d.line([(9, 3), (12, 1)], fill=(188, 172, 108, 255), width=1)
    d.point((12, 1), fill=(244, 198, 92, 255))
    d.rectangle([6, 8, 9, 10], fill=(46, 58, 40, 255))
    save_png(img, "textures/item/grenade.png")

    # MALP remote.
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([4, 2, 11, 14], fill=(58, 70, 86, 255), outline=(26, 32, 42, 255))
    d.rectangle([4, 2, 11, 2], fill=(150, 168, 190, 255))
    d.rectangle([5, 3, 10, 5], fill=(14, 38, 46, 255))
    d.rectangle([6, 4, 9, 4], fill=(96, 226, 236, 255))
    d.rectangle([5, 8, 6, 9], fill=(228, 180, 78, 255))
    d.rectangle([8, 8, 9, 9], fill=(228, 180, 78, 255))
    d.rectangle([5, 11, 10, 12], fill=(206, 78, 62, 255))
    d.rectangle([11, 0, 11, 1], fill=(160, 172, 188, 255))
    d.point((12, 0), fill=(230, 238, 248, 255))
    save_png(img, "textures/item/malp_remote.png")


def make_gate_textures():
    # Ring: 64x64 annulus with 39 original glyph plates.
    S = 4
    size = 64 * S
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    cx = cy = size / 2
    r_out = 30.0 * S
    r_in = 22.8 * S
    rng = random.Random(101)
    plates = [(96, 104, 118), (114, 122, 136), (126, 134, 146), (102, 110, 124)]
    for i in range(39):
        a0 = math.radians(i * 360 / 39 + 90)
        a1 = math.radians((i + 1) * 360 / 39 + 90)
        pts = []
        for k in range(5):
            a = a0 + (a1 - a0) * k / 4
            pts.append((cx + math.cos(a) * r_out, cy - math.sin(a) * r_out))
        for k in range(4, -1, -1):
            a = a0 + (a1 - a0) * k / 4
            pts.append((cx + math.cos(a) * r_in, cy - math.sin(a) * r_in))
        c = plates[(i * 3 + rng.randint(0, 1)) % len(plates)]
        d.polygon(pts, fill=c + (255,))
        # groove
        ga = a0
        d.line([(cx + math.cos(ga) * r_in, cy - math.sin(ga) * r_in),
                (cx + math.cos(ga) * r_out, cy - math.sin(ga) * r_out)], fill=(42, 48, 60, 255), width=2 * S)
        # glyph: a unique small original mark between the inner and outer rim
        am = (a0 + a1) / 2
        gr = 26.3 * S
        gx = cx + math.cos(am) * gr
        gy = cy - math.sin(am) * gr
        tx, ty = -math.sin(am), -math.cos(am)
        rx, ry = math.cos(am), -math.sin(am)
        kind = i % 6
        col = (102, 214, 255, 255) if i % 3 else (250, 204, 102, 255)
        w = 1.6 * S
        if kind == 0:
            d.line([(gx - tx * w, gy - ty * w), (gx + rx * w, gy + ry * w), (gx - rx * w, gy - ry * w)], fill=col, width=2 * S, joint="curve")
        elif kind == 1:
            d.ellipse([gx - w, gy - w, gx + w, gy + w], outline=col, width=2 * S)
            d.point((gx, gy), fill=col)
        elif kind == 2:
            d.line([(gx - rx * w, gy - ry * w), (gx + tx * w, gy + ty * w), (gx + rx * w, gy + ry * w)], fill=col, width=2 * S)
            d.line([(gx - tx * w, gy - ty * w), (gx + tx * w, gy + ty * w)], fill=col, width=2 * S)
        elif kind == 3:
            d.polygon([(gx, gy - w), (gx + w, gy), (gx, gy + w), (gx - w, gy)], outline=col, width=2 * S)
        elif kind == 4:
            d.arc([gx - w, gy - w, gx + w, gy + w], 20, 300, fill=col, width=2 * S)
            d.line([(gx, gy), (gx + rx * w, gy + ry * w)], fill=col, width=2 * S)
        else:
            d.line([(gx - tx * w, gy - ty * w), (gx + tx * w, gy + ty * w)], fill=col, width=2 * S)
            d.line([(gx - rx * w, gy - ry * w), (gx, gy), (gx + rx * w, gy - ry * w)], fill=col, width=2 * S)
    # rims
    d.ellipse([cx - r_out, cy - r_out, cx + r_out, cy + r_out], outline=(48, 54, 66, 255), width=3 * S)
    d.ellipse([cx - r_in, cy - r_in, cx + r_in, cy + r_in], outline=(38, 44, 56, 255), width=3 * S)
    # dark corner pixels for side UV sampling
    d.rectangle([0, 0, 3 * S, 3 * S], fill=(44, 50, 62, 255))
    img = img.resize((64, 64), Image.LANCZOS)
    save_png(img, "textures/block/stargate_ring.png")

    # Chevron arrowhead silhouette (tinted by the renderer).
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(8, 1), (15, 14), (8, 11), (1, 14)], fill=(255, 255, 255, 255))
    d.line([(8, 2), (8, 11)], fill=(190, 190, 190, 255))
    save_png(img, "textures/block/stargate_chevron.png")

    # Event horizon.
    img = Image.new("RGBA", (32, 32))
    px = img.load()
    for y in range(32):
        for x in range(32):
            dx = (x - 15.5) / 15.5
            dy = (y - 15.5) / 15.5
            r = math.sqrt(dx * dx + dy * dy)
            a = math.atan2(dy, dx)
            v = 0.5 + 0.5 * math.sin(4.0 * a + 8.0 * r + 2.0 * math.sin(3.0 * a - 5.0 * r))
            v2 = 0.5 + 0.5 * math.sin(7.0 * a - 9.0 * r + 1.3)
            blue = clamp(150 + 90 * v)
            green = clamp(70 + 140 * v2)
            red = clamp(18 + 60 * v * v)
            px[x, y] = (red, green, blue, 255)
    save_png(img, "textures/block/stargate_horizon.png")

    # Iris.
    S = 4
    img = Image.new("RGBA", (32 * S, 32 * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    cx = cy = 16 * S
    d.ellipse([cx - 15.5 * S, cy - 15.5 * S, cx + 15.5 * S, cy + 15.5 * S], fill=(108, 118, 132, 255), outline=(44, 50, 62, 255), width=2 * S)
    for i in range(8):
        a = math.radians(i * 45 + 22)
        d.line([(cx + math.cos(a) * 4 * S, cy + math.sin(a) * 4 * S),
                (cx + math.cos(a) * 15 * S, cy + math.sin(a) * 15 * S)], fill=(58, 66, 80, 255), width=3 * S)
        a2 = math.radians(i * 45 + 5)
        d.line([(cx + math.cos(a2) * 7 * S, cy + math.sin(a2) * 7 * S),
                (cx + math.cos(a2) * 14 * S, cy + math.sin(a2) * 14 * S)], fill=(150, 160, 174, 255), width=2 * S)
    d.ellipse([cx - 4 * S, cy - 4 * S, cx + 4 * S, cy + 4 * S], fill=(156, 166, 180, 255), outline=(48, 54, 66, 255), width=2 * S)
    d.ellipse([cx - 9 * S, cy - 9 * S, cx + 9 * S, cy + 9 * S], outline=(74, 84, 98, 255), width=2 * S)
    img = img.resize((32, 32), Image.LANCZOS)
    save_png(img, "textures/block/stargate_iris.png")


# ------------------------------------------------------------------ sounds ---
def synth_sound(name, duration, fn, seed=1):
    rate = 44100
    n = int(rate * duration)
    rng = random.Random(seed)
    tmp = Path(tempfile.mkdtemp(prefix="chevron-snd-"))
    wav = tmp / f"{name}.wav"
    with wave.open(str(wav), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(rate)
        frames = bytearray()
        for i in range(n):
            t = i / rate
            v = fn(t, duration, rng)
            v = max(-1.0, min(1.0, v))
            frames += struct.pack("<h", int(v * 30000))
        w.writeframes(frames)
    out = ASSETS / "sounds" / f"{name}.ogg"
    out.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav), "-c:a", "libvorbis", "-q:a", "4", str(out)], check=True)
    for p in tmp.iterdir():
        p.unlink()
    tmp.rmdir()


def make_sounds():
    def dial(t, d, rng):
        env = min(1.0, t / 0.08) * min(1.0, (d - t) / 0.35)
        sweep = 90 + 260 * (t / d) ** 0.7
        wob = math.sin(2 * math.pi * (sweep * t + 18 * math.sin(2 * math.pi * 3.0 * t)))
        hum = 0.35 * math.sin(2 * math.pi * 55 * t) + 0.15 * math.sin(2 * math.pi * 110 * t)
        return env * (0.35 * wob + 0.5 * hum + 0.06 * (rng.random() * 2 - 1))

    def chevron(t, d, rng):
        env = math.exp(-t * 14)
        tone = 0.55 * math.sin(2 * math.pi * 190 * t) + 0.3 * math.sin(2 * math.pi * 415 * t + 0.6) + 0.2 * math.sin(2 * math.pi * 87 * t)
        click = (rng.random() * 2 - 1) * math.exp(-t * 45)
        return env * (tone + 0.7 * click)

    def gate_open(t, d, rng):
        env = min(1.0, t / 0.25) * min(1.0, (d - t) / 0.8)
        rise = 42 + 60 * (t / d) ** 1.4
        rumble = 0.6 * math.sin(2 * math.pi * rise * t + 1.2 * math.sin(2 * math.pi * 1.3 * t))
        whoosh = 0.35 * math.sin(2 * math.pi * 240 * t + 5 * math.sin(2 * math.pi * 0.9 * t))
        noise = 0.12 * (rng.random() * 2 - 1) * env
        splash = 0.25 * math.sin(2 * math.pi * 620 * t) * math.exp(-max(0.0, t - 0.3) * 2.2) * (t > 0.3)
        return env * (rumble + whoosh) + noise + splash

    def gate_close(t, d, rng):
        env = min(1.0, t / 0.05) * max(0.0, 1.0 - t / d) ** 1.6
        sweep = 300 - 220 * (t / d)
        tone = 0.45 * math.sin(2 * math.pi * sweep * t) + 0.35 * math.sin(2 * math.pi * (sweep * 0.5) * t)
        return env * (tone + 0.1 * (rng.random() * 2 - 1))

    def travel(t, d, rng):
        env = min(1.0, t / 0.04) * min(1.0, (d - t) / 0.2)
        sweep = 380 + 760 * (t / d) ** 1.5
        tone = 0.35 * math.sin(2 * math.pi * sweep * t + 2.2 * math.sin(2 * math.pi * 11 * t))
        shimmer = 0.2 * math.sin(2 * math.pi * (sweep * 1.51) * t)
        return env * (tone + shimmer + 0.06 * (rng.random() * 2 - 1))

    def rings(t, d, rng):
        env = min(1.0, t / 0.12) * min(1.0, (d - t) / 0.3)
        rise = 120 + 420 * (t / d) ** 1.2
        tone = 0.4 * math.sin(2 * math.pi * rise * t + 2.0 * math.sin(2 * math.pi * 7 * t))
        shine = 0.22 * math.sin(2 * math.pi * (rise * 2.01) * t)
        clunk = 0.6 * math.exp(-t * 30) * math.sin(2 * math.pi * 92 * t)
        return env * (tone + shine + 0.05 * (rng.random() * 2 - 1)) + clunk

    synth_sound("gate_dial", 1.8, dial, 1)
    synth_sound("gate_chevron", 0.42, chevron, 2)
    synth_sound("gate_open", 2.6, gate_open, 3)
    synth_sound("gate_close", 1.3, gate_close, 4)
    synth_sound("gate_travel", 0.75, travel, 5)
    synth_sound("rings_teleport", 1.25, rings, 6)

    def staff(t, d, rng):
        env = math.exp(-t * 11) * min(1.0, t / 0.01)
        sweep = 620 - 900 * (t / d)
        tone = 0.55 * math.sin(2 * math.pi * sweep * t + 2.5 * math.sin(2 * math.pi * 34 * t))
        crack = 0.45 * (rng.random() * 2 - 1) * math.exp(-t * 36)
        return env * (tone + crack)

    def zat(t, d, rng):
        env = math.exp(-t * 16) * min(1.0, t / 0.008)
        buzz = 0.5 * math.sin(2 * math.pi * (340 - 520 * (t / d)) * t + 4.0 * math.sin(2 * math.pi * 48 * t))
        hiss = 0.3 * (rng.random() * 2 - 1) * math.exp(-t * 22)
        return env * (buzz + hiss)

    def zat_disintegrate(t, d, rng):
        env = min(1.0, t / 0.05) * max(0.0, 1.0 - t / d) ** 1.1
        sweep = 460 + 1300 * (t / d) ** 1.6
        tone = 0.4 * math.sin(2 * math.pi * sweep * t + 3.2 * math.sin(2 * math.pi * 9 * t))
        sparkle = 0.25 * math.sin(2 * math.pi * (sweep * 1.49) * t)
        return env * (tone + sparkle + 0.08 * (rng.random() * 2 - 1))

    def healing(t, d, rng):
        env = min(1.0, t / 0.08) * min(1.0, (d - t) / 0.35)
        chime = 0.35 * math.sin(2 * math.pi * 523.25 * t) + 0.25 * math.sin(2 * math.pi * 659.25 * t) + 0.2 * math.sin(2 * math.pi * 783.99 * t)
        shimmer = 0.15 * math.sin(2 * math.pi * 1567.98 * t + 2 * math.sin(2 * math.pi * 6 * t))
        return env * (chime + shimmer)

    synth_sound("staff_fire", 0.42, staff, 7)
    synth_sound("zat_fire", 0.36, zat, 8)
    synth_sound("zat_disintegrate", 1.0, zat_disintegrate, 9)
    synth_sound("healing", 1.1, healing, 10)

    def gunshot(t, d, rng, low, high):
        env = math.exp(-t * (low / 40.0)) * min(1.0, t / 0.004)
        boom = 0.7 * math.sin(2 * math.pi * (high - 900 * (t / d)) * t) * math.exp(-t * 26)
        crack = 0.8 * (rng.random() * 2 - 1) * math.exp(-t * 42)
        body = 0.45 * math.sin(2 * math.pi * low * t) * math.exp(-t * 18)
        return env * (boom + crack + body)

    synth_sound("gun_p90", 0.24, lambda t, d, rng: gunshot(t, d, rng, 150, 880), 11)
    synth_sound("gun_mp5", 0.28, lambda t, d, rng: gunshot(t, d, rng, 112, 690), 12)

    def asgard_beam(t, d, rng):
        env = math.exp(-t * 3.0) * min(1.0, t / 0.025)
        tone = 0.34 * math.sin(2 * math.pi * (480 + 1100 * t) * t)
        high = 0.22 * math.sin(2 * math.pi * (760 + 1700 * t) * t)
        air = 0.06 * (rng.random() * 2 - 1)
        return env * (tone + high + air)

    synth_sound("asgard_beam", 0.9, asgard_beam, 13)

    def gate_incoming(t, d, rng):
        env = min(1.0, t / 0.12) * min(1.0, (d - t) / 0.6)
        pulse = 0.5 + 0.5 * math.sin(2 * math.pi * 3.0 * (t % 0.34))
        tone = 0.35 * math.sin(2 * math.pi * 280 * t + 1.4 * math.sin(2 * math.pi * 7 * t))
        low = 0.25 * math.sin(2 * math.pi * 72 * t)
        return env * (pulse * tone + low + 0.05 * (rng.random() * 2 - 1))

    def gate_shutdown(t, d, rng):
        env = min(1.0, t / 0.04) * max(0.0, 1.0 - t / d) ** 1.4
        sweep = 420 - 340 * (t / d)
        tone = 0.42 * math.sin(2 * math.pi * sweep * t) + 0.24 * math.sin(2 * math.pi * (sweep * 0.5) * t)
        hiss = 0.12 * (rng.random() * 2 - 1) * math.exp(-t * 5)
        return env * (tone + hiss)

    def ship_engine(t, d, rng):
        env = min(1.0, t / 0.15) * min(1.0, (d - t) / 0.25)
        hum = 0.4 * math.sin(2 * math.pi * (88 + 6 * math.sin(2 * math.pi * 2 * t)) * t)
        whine = 0.18 * math.sin(2 * math.pi * 220 * t + 1.7 * math.sin(2 * math.pi * 5 * t))
        air = 0.08 * (rng.random() * 2 - 1)
        return env * (hum + whine + air)

    def shield_hit(t, d, rng):
        env = math.exp(-t * 12) * min(1.0, t / 0.006)
        ring = 0.5 * math.sin(2 * math.pi * 640 * t) + 0.3 * math.sin(2 * math.pi * 960 * t)
        zzt = 0.35 * (rng.random() * 2 - 1) * math.exp(-t * 28)
        return env * (ring + zzt)

    def grenade_explode(t, d, rng):
        env = max(0.0, 1.0 - t / d) ** 1.8
        boom = (0.8 * math.sin(2 * math.pi * 62 * t) + 0.4 * math.sin(2 * math.pi * 104 * t)) * math.exp(-t * 6)
        noise = 0.7 * (rng.random() * 2 - 1) * math.exp(-t * 8)
        return env * (boom + noise)

    def manual_page(t, d, rng):
        env = math.exp(-t * 24) * min(1.0, t / 0.004)
        rustle = 0.5 * (rng.random() * 2 - 1) + 0.35 * math.sin(2 * math.pi * 1900 * t) * math.exp(-t * 30)
        return env * rustle

    synth_sound("gate_incoming", 0.95, gate_incoming, 14)
    synth_sound("gate_shutdown", 1.1, gate_shutdown, 15)
    synth_sound("ship_engine", 1.4, ship_engine, 16)
    synth_sound("shield_hit", 0.42, shield_hit, 17)
    synth_sound("grenade_explode", 1.25, grenade_explode, 18)
    synth_sound("manual_page", 0.28, manual_page, 19)


# -------------------------------------------------------------------- data ---
BLOCKS = {
    "stargate": ("Stargate", True),
    "dhd": ("DHD", True),
    "naquadah_ore": ("Naquadah Ore", True),
    "deepslate_naquadah_ore": ("Deepslate Naquadah Ore", True),
    "naquadria_ore": ("Naquadria Ore", True),
    "trinium_ore": ("Trinium Ore", True),
    "deepslate_trinium_ore": ("Deepslate Trinium Ore", True),
    "raw_naquadah_block": ("Block of Raw Naquadah", True),
    "naquadah_block": ("Block of Naquadah", True),
    "naquadria_block": ("Block of Naquadria", True),
    "trinium_block": ("Block of Trinium", True),
    "abydos_sand": ("Abydos Sand", False),
    "abydos_sandstone": ("Abydos Sandstone", False),
    "sgc_wall": ("SGC Wall Panel", True),
    "sgc_floor": ("SGC Floor Panel", True),
    "sgc_light": ("SGC Ceiling Light", True),
    "sgc_blast_door": ("SGC Blast Door", True),
    "iris_control": ("Iris Control Console", True),
    "naquadah_generator": ("Naquadah Generator", True),
    "reactor_casing": ("Reactor Casing", True),
    "reactor_core": ("Reactor Core", True),
    "reactor_controller": ("Reactor Controller", True),
    "transport_rings": ("Transport Rings Platform", True),
    "ship_hull": ("Ship Hull", True),
    "death_glider_core": ("Death Glider Core", True),
    "alkesh_core": ("Al'kesh Core", True),
    "haatak_core": ("Ha'tak Core", True),
    "puddle_jumper_core": ("Puddle Jumper Core", True),
    "wraith_dart_core": ("Wraith Dart Core", True),
    "hive_ship_core": ("Hive Ship Core", True),
    "daedalus_core": ("Daedalus Core", True),
    "pegasus_stargate": ("Pegasus Stargate", True),
    "atlantis_wall": ("Atlantis Wall Panel", True),
    "atlantis_floor": ("Atlantis Floor Panel", True),
    "atlantis_light": ("Atlantis Ceiling Light", True),
    "city_shield_core": ("City Shield Core", True),
    "dialing_computer": ("Dialing Computer", True),
    "power_relay": ("Power Relay", True),
}
ITEMS = {
    "crystal": "Naquadah Crystal",
    "control_crystal": "Control Crystal",
    "zpm": "Zero Point Module (ZPM)",
    "malp_spawn_egg": "MALP Spawn Egg",
    "staff_weapon": "Staff Weapon",
    "zat": "Zat'nik'tel",
    "ribbon_device": "Ribbon Device",
    "healing_device": "Goa'uld Healing Device",
    "jaffa_spawn_egg": "Jaffa Spawn Egg",
    "first_prime_spawn_egg": "First Prime Spawn Egg",
    "system_lord_spawn_egg": "System Lord Spawn Egg",
    "tokra_spawn_egg": "Tok'ra Spawn Egg",
    "replicator_spawn_egg": "Replicator Spawn Egg",
    "wraith_spawn_egg": "Wraith Spawn Egg",
    "wraith_queen_spawn_egg": "Wraith Queen Spawn Egg",
    "asgard_spawn_egg": "Asgard Spawn Egg",
    "ori_prior_spawn_egg": "Ori Prior Spawn Egg",
    "asgard_beaming_device": "Asgard Beaming Device",
    "p90": "P90",
    "mp5": "MP5",
    "p90_magazine": "P90 Magazine",
    "mp5_magazine": "MP5 Magazine",
    "sgc_helmet": "SGC Helmet",
    "sgc_chestplate": "SGC Chestplate",
    "sgc_leggings": "SGC Leggings",
    "sgc_boots": "SGC Boots",
    "raw_naquadah": "Raw Naquadah",
    "naquadah_ingot": "Naquadah Ingot",
    "raw_naquadria": "Raw Naquadria",
    "naquadria_ingot": "Naquadria Ingot",
    "raw_trinium": "Raw Trinium",
    "trinium_ingot": "Trinium Ingot",
    "address_book": "Address Book",
    "refined_naquadah": "Refined Naquadah",
    "gate_manual": "Field Manual",
    "address_note": "Address Note",
    "p90_ap_magazine": "P90 Armour-Piercing Magazine",
    "mp5_ap_magazine": "MP5 Armour-Piercing Magazine",
    "gun_scope": "Gun Scope",
    "gun_suppressor": "Gun Suppressor",
    "grenade": "Grenade",
}


def make_models():
    def item_parent(name, parent):
        write_json(ASSETS / f"models/item/{name}.json", {"parent": parent})

    for name in BLOCKS:
        if name == "stargate":
            write_json(ASSETS / "models/item/stargate.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "chevron:item/stargate"}})
            continue
        if name == "pegasus_stargate":
            write_json(ASSETS / "models/item/pegasus_stargate.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "chevron:item/pegasus_stargate"}})
            continue
        if name == "dhd":
            item_parent(name, "chevron:block/dhd")
            continue
        if name == "sgc_blast_door":
            item_parent(name, "chevron:block/sgc_blast_door_closed")
            write_json(ASSETS / "models/block/sgc_blast_door_closed.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "chevron:block/blast_door"}})
            write_json(ASSETS / "models/block/sgc_blast_door_open.json", {
                "parent": "minecraft:block/block",
                "textures": {"particle": "chevron:block/blast_door", "door": "chevron:block/blast_door"},
                "elements": [{
                    "from": [0, 14, 0], "to": [16, 16, 16],
                    "faces": {
                        "down": {"texture": "#door", "uv": [0, 0, 16, 16]},
                        "up": {"texture": "#door", "uv": [0, 0, 16, 16]},
                        "north": {"texture": "#door", "uv": [0, 0, 16, 2]},
                        "south": {"texture": "#door", "uv": [0, 0, 16, 2]},
                        "west": {"texture": "#door", "uv": [0, 0, 2, 16]},
                        "east": {"texture": "#door", "uv": [0, 0, 2, 16]},
                    },
                }],
            })
            continue
        if name == "iris_control":
            item_parent(name, "chevron:block/iris_control")
            write_json(ASSETS / "models/block/iris_control.json", {"parent": "minecraft:block/orientable", "textures": {
                "front": "chevron:block/iris_control_front", "side": "chevron:block/sgc_wall", "top": "chevron:block/sgc_floor"}})
            continue
        if name == "dialing_computer":
            item_parent(name, "chevron:block/dialing_computer")
            write_json(ASSETS / "models/block/dialing_computer.json", {"parent": "minecraft:block/orientable", "textures": {
                "front": "chevron:block/dialing_computer_front", "side": "chevron:block/dialing_computer_side", "top": "chevron:block/sgc_floor"}})
            continue
        if name == "power_relay":
            item_parent(name, "chevron:block/power_relay")
            write_json(ASSETS / "models/block/power_relay.json", {"parent": "minecraft:block/cube_all", "textures": {
                "all": "chevron:block/power_relay"}})
            continue
        if name == "naquadah_generator":
            item_parent(name, "chevron:block/naquadah_generator")
            write_json(ASSETS / "models/block/naquadah_generator.json", {"parent": "minecraft:block/cube_column", "textures": {
                "end": "chevron:block/generator_top", "side": "chevron:block/generator_side"}})
            continue
        if name == "reactor_controller":
            item_parent(name, "chevron:block/reactor_controller")
            write_json(ASSETS / "models/block/reactor_controller.json", {"parent": "minecraft:block/orientable", "textures": {
                "front": "chevron:block/reactor_controller_front", "side": "chevron:block/reactor_controller_side", "top": "chevron:block/reactor_controller_top"}})
            continue
        if name == "transport_rings":
            item_parent(name, "chevron:block/transport_rings_off")
            write_json(ASSETS / "models/block/transport_rings_off.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "chevron:block/transport_rings_off"}})
            write_json(ASSETS / "models/block/transport_rings_on.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "chevron:block/transport_rings_on"}})
            continue
        if name in ("death_glider_core", "alkesh_core", "haatak_core", "puddle_jumper_core", "wraith_dart_core", "hive_ship_core", "daedalus_core"):
            item_parent(name, f"chevron:block/{name}")
            base = name[:-5]
            prefix = "alkesh" if base == "alkesh" else base
            write_json(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/orientable", "textures": {
                "front": f"chevron:block/{prefix}_core_front", "side": f"chevron:block/{prefix}_core_side", "top": f"chevron:block/{prefix}_core_top"}})
            continue
        if name == "abydos_sandstone":
            item_parent(name, "chevron:block/abydos_sandstone")
            write_json(ASSETS / "models/block/abydos_sandstone.json", {
                "parent": "minecraft:block/cube_column",
                "textures": {"end": "chevron:block/abydos_sandstone_top", "side": "chevron:block/abydos_sandstone_side"},
            })
            continue
        item_parent(name, f"chevron:block/{name}")
        write_json(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"chevron:block/{name}"}})

    for name in ITEMS:
        write_json(ASSETS / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"chevron:item/{name}"}})
    write_json(ASSETS / "models/block/stargate.json", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "chevron:block/stargate_base", "base": "chevron:block/stargate_base"},
        "elements": [{
            "from": [2, 0, 2], "to": [14, 2, 14],
            "faces": {
                "down": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "up": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "north": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "south": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "west": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "east": {"texture": "#base", "uv": [0, 0, 16, 16]},
            },
        }],
    })
    write_json(ASSETS / "models/block/dhd.json", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "chevron:block/dhd_side", "side": "chevron:block/dhd_side", "top": "chevron:block/dhd_top"},
        "elements": [
            {"from": [1, 0, 1], "to": [15, 8, 15], "faces": {
                "down": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "up": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "north": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "south": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "west": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "east": {"texture": "#side", "uv": [0, 0, 16, 16]}}},
            {"from": [3, 8, 3], "to": [13, 14, 13], "faces": {
                "down": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "up": {"texture": "#top", "uv": [0, 0, 16, 16]},
                "north": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "south": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "west": {"texture": "#side", "uv": [0, 0, 16, 16]},
                "east": {"texture": "#side", "uv": [0, 0, 16, 16]}}},
        ],
    })

    # Blockstates.
    stargate_variants = {}
    for facing in ("north", "east", "south", "west"):
        for lit in ("false", "true"):
            stargate_variants[f"facing={facing},lit={lit}"] = {"model": "chevron:block/stargate"}
    write_json(ASSETS / "blockstates/stargate.json", {"variants": stargate_variants})
    write_json(ASSETS / "models/block/pegasus_stargate.json", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "chevron:block/stargate_base", "base": "chevron:block/stargate_base"},
        "elements": [{
            "from": [2, 0, 2], "to": [14, 2, 14],
            "faces": {
                "down": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "up": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "north": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "south": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "west": {"texture": "#base", "uv": [0, 0, 16, 16]},
                "east": {"texture": "#base", "uv": [0, 0, 16, 16]},
            },
        }],
    })
    pegasus_variants = {}
    for facing in ("north", "east", "south", "west"):
        for lit in ("false", "true"):
            pegasus_variants[f"facing={facing},lit={lit}"] = {"model": "chevron:block/pegasus_stargate"}
    write_json(ASSETS / "blockstates/pegasus_stargate.json", {"variants": pegasus_variants})
    dhd_variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        dhd_variants[f"facing={facing}"] = {"model": "chevron:block/dhd", "y": y}
    write_json(ASSETS / "blockstates/dhd.json", {"variants": dhd_variants})
    door_variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for open_value in ("false", "true"):
            model = "chevron:block/sgc_blast_door_open" if open_value == "true" else "chevron:block/sgc_blast_door_closed"
            door_variants[f"facing={facing},open={open_value}"] = {"model": model, "y": y}
    write_json(ASSETS / "blockstates/sgc_blast_door.json", {"variants": door_variants})
    for name in ("iris_control", "reactor_controller", "death_glider_core", "alkesh_core", "haatak_core", "puddle_jumper_core", "wraith_dart_core", "hive_ship_core", "daedalus_core", "dialing_computer"):
        variants = {}
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            variants[f"facing={facing}"] = {"model": f"chevron:block/{name}", "y": y}
        write_json(ASSETS / f"blockstates/{name}.json", {"variants": variants})
    write_json(ASSETS / "blockstates/power_relay.json", {"variants": {
        "lit=false": {"model": "chevron:block/power_relay"},
        "lit=true": {"model": "chevron:block/power_relay"},
    }})
    write_json(ASSETS / "blockstates/transport_rings.json", {"variants": {
        "active=false": {"model": "chevron:block/transport_rings_off"},
        "active=true": {"model": "chevron:block/transport_rings_on"},
    }})
    for name in BLOCKS:
        if name in ("stargate", "pegasus_stargate", "dhd", "sgc_blast_door", "iris_control", "reactor_controller", "transport_rings", "death_glider_core", "alkesh_core", "haatak_core", "puddle_jumper_core", "wraith_dart_core", "hive_ship_core", "daedalus_core", "city_shield_core", "dialing_computer", "power_relay"):
            continue
        write_json(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"chevron:block/{name}"}}})
    write_json(ASSETS / "blockstates/city_shield_core.json", {"variants": {
        "active=false": {"model": "chevron:block/city_shield_core"},
        "active=true": {"model": "chevron:block/city_shield_core"},
    }})


def make_loot():
    def ore_loot(ore, raw, min_c, max_c):
        return {
            "type": "minecraft:block",
            "pools": [{
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:alternatives",
                    "children": [
                        {
                            "type": "minecraft:item",
                            "conditions": [{
                                "condition": "minecraft:match_tool",
                                "predicate": {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}},
                            }],
                            "name": f"chevron:{ore}",
                        },
                        {
                            "type": "minecraft:item",
                            "functions": [
                                {"add": False, "count": {"type": "minecraft:uniform", "max": float(max_c), "min": float(min_c)}, "function": "minecraft:set_count"},
                                {"enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops", "function": "minecraft:apply_bonus"},
                                {"function": "minecraft:explosion_decay"},
                            ],
                            "name": f"chevron:{raw}",
                        },
                    ],
                }],
                "rolls": 1.0,
            }],
            "random_sequence": f"chevron:blocks/{ore}",
        }

    ore = {
        "naquadah_ore": ("raw_naquadah", 2, 4),
        "deepslate_naquadah_ore": ("raw_naquadah", 2, 4),
        "naquadria_ore": ("raw_naquadria", 1, 2),
        "trinium_ore": ("raw_trinium", 2, 3),
        "deepslate_trinium_ore": ("raw_trinium", 2, 3),
    }
    for name in BLOCKS:
        if name in ore:
            table = ore_loot(name, *ore[name])
        else:
            table = {
                "type": "minecraft:block",
                "pools": [{
                    "bonus_rolls": 0.0,
                    "conditions": [{"condition": "minecraft:survives_explosion"}],
                    "entries": [{"type": "minecraft:item", "name": f"chevron:{name}"}],
                    "rolls": 1.0,
                }],
                "random_sequence": f"chevron:blocks/{name}",
            }
        write_json(DATA / f"loot_table/blocks/{name}.json", table)

    def chest_entry(name, weight, min_c=1, max_c=1):
        return {
            "type": "minecraft:item", "name": name, "weight": weight,
            "functions": [{"function": "minecraft:set_count",
                           "count": {"type": "minecraft:uniform", "min": float(min_c), "max": float(max_c)}}],
        }

    write_json(DATA / "loot_table/chests/landmark.json", {
        "type": "minecraft:chest",
        "pools": [{
            "rolls": {"type": "minecraft:uniform", "min": 2.0, "max": 4.0},
            "bonus_rolls": 0.0,
            "entries": [
                chest_entry("chevron:address_note", 6, 1, 1),
                chest_entry("chevron:naquadah_ingot", 8, 1, 3),
                chest_entry("chevron:trinium_ingot", 6, 1, 2),
                chest_entry("chevron:refined_naquadah", 3, 1, 1),
                chest_entry("chevron:crystal", 5, 1, 2),
                chest_entry("minecraft:gold_ingot", 6, 1, 3),
                chest_entry("minecraft:iron_ingot", 8, 1, 4),
            ],
        }],
        "random_sequence": "chevron:chests/landmark",
    })


def make_recipes():
    def shaped(rid, pattern, key, result, count=1, category="misc"):
        write_json(DATA / f"recipe/{rid}.json", {
            "type": "minecraft:crafting_shaped", "category": category,
            "key": {k: {"item": v} for k, v in key.items()},
            "pattern": pattern, "result": {"count": count, "id": result},
        })

    def shapeless(rid, ingredients, result, count=1, category="misc"):
        write_json(DATA / f"recipe/{rid}.json", {
            "type": "minecraft:crafting_shapeless", "category": category,
            "ingredients": [{"item": i} for i in ingredients],
            "result": {"count": count, "id": result},
        })

    def cooking(rid, kind, ingredient, result, time, xp):
        write_json(DATA / f"recipe/{rid}.json", {
            "type": f"minecraft:{kind}", "category": "misc", "cookingtime": time,
            "experience": xp, "ingredient": {"item": ingredient}, "result": {"id": result},
        })

    for metal in ("naquadah", "naquadria", "trinium"):
        shapeless(f"{metal}_ingot_from_block", [f"chevron:{metal}_block"], f"chevron:{metal}_ingot", 9)
        shaped(f"{metal}_block", ["###", "###", "###"], {"#": f"chevron:{metal}_ingot"}, f"chevron:{metal}_block")
        cooking(f"{metal}_ingot_from_smelting", "smelting", f"chevron:raw_{metal}", f"chevron:{metal}_ingot", 200, 0.7)
        cooking(f"{metal}_ingot_from_blasting", "blasting", f"chevron:raw_{metal}", f"chevron:{metal}_ingot", 100, 0.7)

    shaped("raw_naquadah_block", ["###", "###", "###"], {"#": "chevron:raw_naquadah"}, "chevron:raw_naquadah_block")
    shapeless("raw_naquadah_from_block", ["chevron:raw_naquadah_block"], "chevron:raw_naquadah", 9)

    shaped("address_book", [" N ", "NBN", " N "], {"N": "chevron:naquadah_ingot", "B": "minecraft:book"}, "chevron:address_book")
    shaped("dhd", ["NFN", "GDG", "NNN"], {
        "N": "chevron:naquadah_ingot", "F": "chevron:refined_naquadah", "G": "minecraft:gold_ingot", "D": "minecraft:diamond",
    }, "chevron:dhd")
    shaped("stargate", ["NFN", "N N", "NNN"], {"N": "chevron:naquadah_block", "F": "chevron:refined_naquadah"}, "chevron:stargate")

    # ---- SGC base, power and machines ----
    shaped("crystal", [" A ", "AQA", " A "], {"A": "minecraft:amethyst_shard", "Q": "minecraft:quartz"}, "chevron:crystal", 2)
    shapeless("control_crystal", ["chevron:crystal", "minecraft:redstone", "minecraft:gold_ingot"], "chevron:control_crystal")
    shaped("sgc_wall", ["SI", "IS"], {"S": "minecraft:smooth_stone", "I": "minecraft:iron_ingot"}, "chevron:sgc_wall", 4, "building")
    shaped("sgc_floor", ["SI", "IS"], {"S": "minecraft:stone", "I": "minecraft:iron_ingot"}, "chevron:sgc_floor", 4, "building")
    shaped("sgc_light", [" I ", "IGI", " I "], {"I": "minecraft:iron_ingot", "G": "minecraft:glowstone"}, "chevron:sgc_light", 1, "building")
    shaped("sgc_blast_door", ["NN", "NN"], {"N": "chevron:naquadah_ingot"}, "chevron:sgc_blast_door", 2, "building")
    shaped("iris_control", ["SCS", "IRI"], {"S": "chevron:sgc_wall", "C": "chevron:control_crystal", "I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, "chevron:iris_control")
    shaped("naquadah_generator", ["NIN", "IFI", "NIN"], {"N": "chevron:naquadah_ingot", "I": "minecraft:iron_ingot", "F": "minecraft:furnace"}, "chevron:naquadah_generator")
    shaped("reactor_casing", ["NNN", "NTN", "NNN"], {"N": "chevron:naquadah_ingot", "T": "chevron:trinium_ingot"}, "chevron:reactor_casing", 4)
    shaped("reactor_core", ["NCN", "CFC", "NCN"], {"N": "chevron:naquadah_ingot", "C": "chevron:control_crystal", "F": "chevron:refined_naquadah"}, "chevron:reactor_core")
    shaped("reactor_controller", [" C ", "CRC", " C "], {"C": "chevron:control_crystal", "R": "chevron:reactor_casing"}, "chevron:reactor_controller")
    shaped("transport_rings", [" N ", "NCN", " N "], {"N": "chevron:naquadah_ingot", "C": "chevron:control_crystal"}, "chevron:transport_rings")
    shaped("zpm", [" T ", "TCT", " F "], {"T": "chevron:trinium_block", "C": "chevron:control_crystal", "F": "chevron:refined_naquadah"}, "chevron:zpm")
    shaped("malp_spawn_egg", ["IRI", "ROR", "IRI"], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "O": "minecraft:observer"}, "chevron:malp_spawn_egg")

    # ---- Chulak, Jaffa, Goa'uld and weapons ----
    shaped("staff_weapon", ["  N", " G ", "G  "], {"N": "chevron:naquadah_ingot", "G": "minecraft:gold_ingot"}, "chevron:staff_weapon")
    shaped("zat", [" NN", "G  ", " N "], {"N": "chevron:naquadah_ingot", "G": "minecraft:gold_ingot"}, "chevron:zat")
    shaped("ribbon_device", [" G ", "GCG", " R "], {"G": "minecraft:gold_ingot", "C": "chevron:control_crystal", "R": "minecraft:redstone"}, "chevron:ribbon_device")
    shaped("healing_device", [" C ", "GRG", " N "], {"C": "chevron:control_crystal", "G": "minecraft:gold_ingot", "R": "minecraft:redstone", "N": "chevron:naquadah_ingot"}, "chevron:healing_device")
    shaped("jaffa_spawn_egg", [" G ", "GLG", " B "], {"G": "minecraft:gold_ingot", "L": "minecraft:leather", "B": "minecraft:bone"}, "chevron:jaffa_spawn_egg")
    shaped("first_prime_spawn_egg", [" B ", "GJG", " N "], {"B": "minecraft:bone", "G": "minecraft:gold_block", "J": "chevron:jaffa_spawn_egg", "N": "chevron:naquadah_ingot"}, "chevron:first_prime_spawn_egg")
    shaped("system_lord_spawn_egg", [" C ", "GJG", " N "], {"C": "chevron:control_crystal", "G": "minecraft:gold_block", "J": "chevron:first_prime_spawn_egg", "N": "chevron:naquadah_block"}, "chevron:system_lord_spawn_egg")

    # ---- v0.5.0: ships, firearms, SGC armour ----
    shaped("ship_hull", ["TN", "NT"], {"T": "chevron:trinium_ingot", "N": "chevron:naquadah_ingot"}, "chevron:ship_hull", 4)
    shaped("death_glider_core", ["GNG", "NCN", "GHF"], {"G": "minecraft:gold_ingot", "N": "chevron:naquadah_ingot", "C": "chevron:control_crystal", "H": "chevron:ship_hull", "F": "chevron:refined_naquadah"}, "chevron:death_glider_core")
    shaped("alkesh_core", ["TNT", "NCN", "THF"], {"T": "chevron:trinium_ingot", "N": "chevron:naquadah_ingot", "C": "chevron:control_crystal", "H": "chevron:ship_hull", "F": "chevron:refined_naquadah"}, "chevron:alkesh_core")
    shaped("haatak_core", ["TNT", "NCN", "THT"], {"T": "chevron:trinium_block", "N": "chevron:naquadah_block", "C": "chevron:control_crystal", "H": "chevron:ship_hull"}, "chevron:haatak_core")
    shaped("p90", ["III", "IRI", "  S"], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "S": "minecraft:stick"}, "chevron:p90")
    shaped("mp5", ["III", "IRG", "  S"], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "G": "minecraft:gold_ingot", "S": "minecraft:stick"}, "chevron:mp5")
    shaped("sgc_helmet", ["TTT", "T T"], {"T": "chevron:trinium_ingot"}, "chevron:sgc_helmet")
    shaped("sgc_chestplate", ["T T", "TTT", "TTT"], {"T": "chevron:trinium_ingot"}, "chevron:sgc_chestplate")
    shaped("sgc_leggings", ["TTT", "T T", "T T"], {"T": "chevron:trinium_ingot"}, "chevron:sgc_leggings")
    shaped("sgc_boots", ["T T", "T T"], {"T": "chevron:trinium_ingot"}, "chevron:sgc_boots")

    # ---- v0.6.0: Tok'ra, Replicators, Cimmeria, Langara ----
    shaped("tokra_spawn_egg", [" C ", "GJG", " N "], {"C": "minecraft:emerald", "G": "chevron:trinium_ingot", "J": "minecraft:egg", "N": "chevron:naquadah_ingot"}, "chevron:tokra_spawn_egg")
    shaped("replicator_spawn_egg", [" I ", "IRI", " N "], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "N": "chevron:naquadah_ingot"}, "chevron:replicator_spawn_egg")

    # ---- v0.7.0: Pegasus gate, Atlantis, city shield, Puddle Jumper ----
    shaped("pegasus_stargate", [" P ", "PSP", " P "], {"P": "minecraft:prismarine_shard", "S": "chevron:stargate"}, "chevron:pegasus_stargate")
    shaped("atlantis_wall", ["TQ", "QT"], {"T": "chevron:trinium_ingot", "Q": "minecraft:quartz_block"}, "chevron:atlantis_wall", 4, "building")
    shaped("atlantis_floor", ["TQ", "QT"], {"T": "chevron:trinium_ingot", "Q": "minecraft:smooth_stone"}, "chevron:atlantis_floor", 4, "building")
    shaped("atlantis_light", [" G ", "GTG", " G "], {"G": "minecraft:glowstone_dust", "T": "chevron:trinium_ingot"}, "chevron:atlantis_light", 2, "building")
    shaped("city_shield_core", ["TNT", "NZN", "TNT"], {"T": "chevron:trinium_block", "N": "chevron:naquadah_block", "Z": "chevron:zpm"}, "chevron:city_shield_core")
    shaped("puddle_jumper_core", ["TNT", "NCN", "THF"], {"T": "chevron:trinium_ingot", "N": "chevron:naquadah_ingot", "C": "chevron:control_crystal", "H": "chevron:ship_hull", "F": "chevron:refined_naquadah"}, "chevron:puddle_jumper_core")

    # ---- v0.8.0: Wraith, Wraith Queen, Wraith Dart, Hive Ship ----
    shaped("wraith_dart_core", ["TGT", "NCN", "THF"], {"T": "chevron:trinium_ingot", "G": "minecraft:emerald", "N": "chevron:naquadah_ingot", "C": "chevron:control_crystal", "H": "chevron:ship_hull", "F": "chevron:refined_naquadah"}, "chevron:wraith_dart_core")
    shaped("hive_ship_core", ["TGT", "NCN", "THF"], {"T": "chevron:trinium_block", "G": "chevron:naquadah_block", "N": "chevron:naquadria_block", "C": "chevron:control_crystal", "H": "chevron:puddle_jumper_core", "F": "chevron:refined_naquadah"}, "chevron:hive_ship_core")
    shaped("wraith_spawn_egg", [" E ", "GJG", " N "], {"E": "minecraft:emerald", "G": "chevron:trinium_ingot", "J": "minecraft:egg", "N": "chevron:naquadah_ingot"}, "chevron:wraith_spawn_egg")
    shaped("wraith_queen_spawn_egg", [" C ", "GJG", " N "], {"C": "minecraft:emerald_block", "G": "chevron:trinium_block", "J": "chevron:wraith_spawn_egg", "N": "chevron:naquadah_block"}, "chevron:wraith_queen_spawn_egg")

    # ---- v0.9.0: Asgard, Othala, beaming, Daedalus, 8-chevron addresses ----
    shaped("daedalus_core", ["TNT", "NCN", "THF"], {"T": "chevron:trinium_block", "N": "chevron:naquadah_block", "C": "chevron:control_crystal", "H": "chevron:puddle_jumper_core", "F": "chevron:refined_naquadah"}, "chevron:daedalus_core")
    shaped("asgard_spawn_egg", [" E ", "GJG", " N "], {"E": "minecraft:diamond", "G": "chevron:trinium_ingot", "J": "minecraft:egg", "N": "chevron:naquadah_ingot"}, "chevron:asgard_spawn_egg")
    shaped("asgard_beaming_device", [" T ", "TCT", " G "], {"T": "chevron:trinium_ingot", "C": "chevron:control_crystal", "G": "minecraft:glass"}, "chevron:asgard_beaming_device")

    # ---- v0.10.0: Ori Priors and Celestis ----
    shaped("ori_prior_spawn_egg", [" C ", "GJG", " N "], {"C": "minecraft:gold_block", "G": "chevron:trinium_ingot", "J": "minecraft:egg", "N": "chevron:naquadah_ingot"}, "chevron:ori_prior_spawn_egg")

    # ---- v0.16.0: ammo magazines ----
    shaped("p90_magazine", [" I ", "IGI", " I "], {"I": "minecraft:iron_ingot", "G": "minecraft:gunpowder"}, "chevron:p90_magazine", 2)
    shaped("mp5_magazine", [" I ", "IGI", " F "], {"I": "minecraft:iron_ingot", "G": "minecraft:gunpowder", "F": "minecraft:flint"}, "chevron:mp5_magazine", 2)

    # ---- v0.17.0 recipes ----
    shapeless("refined_naquadah", ["chevron:naquadah_ingot", "chevron:naquadah_ingot", "chevron:naquadria_ingot", "chevron:crystal"], "chevron:refined_naquadah", 2)
    shaped("dialing_computer", [" S ", "SCS", "GRN"], {"S": "chevron:sgc_wall", "C": "chevron:control_crystal", "G": "minecraft:gold_ingot", "R": "minecraft:redstone", "N": "chevron:naquadah_ingot"}, "chevron:dialing_computer")
    shaped("power_relay", [" I ", "NRN", " C "], {"I": "minecraft:iron_ingot", "N": "chevron:naquadah_ingot", "R": "minecraft:redstone", "C": "chevron:control_crystal"}, "chevron:power_relay")
    shaped("gate_manual", [" C ", "CB ", " N "], {"C": "chevron:control_crystal", "B": "minecraft:book", "N": "chevron:naquadah_ingot"}, "chevron:gate_manual")
    shapeless("address_note", ["minecraft:paper", "minecraft:ink_sac", "minecraft:feather"], "chevron:address_note", 2)
    shaped("p90_ap_magazine", [" N ", "GMG", " N "], {"N": "chevron:naquadah_ingot", "G": "minecraft:gunpowder", "M": "chevron:p90_magazine"}, "chevron:p90_ap_magazine", 2)
    shaped("mp5_ap_magazine", [" N ", "GMG", " N "], {"N": "chevron:naquadah_ingot", "G": "minecraft:gunpowder", "M": "chevron:mp5_magazine"}, "chevron:mp5_ap_magazine", 2)
    shaped("gun_scope", [" G ", "GI ", " G "], {"G": "minecraft:gold_ingot", "I": "minecraft:iron_ingot"}, "chevron:gun_scope")
    shaped("gun_suppressor", [" I ", "WGW", " I "], {"I": "minecraft:iron_ingot", "W": "minecraft:white_wool", "G": "minecraft:gunpowder"}, "chevron:gun_suppressor")
    shaped("grenade", [" I ", "IGI", "GRG"], {"I": "minecraft:iron_ingot", "G": "minecraft:gunpowder", "R": "minecraft:redstone"}, "chevron:grenade", 2)


def make_tags():
    pickaxe = [
        "stargate", "dhd", "naquadah_ore", "deepslate_naquadah_ore", "naquadria_ore", "trinium_ore",
        "deepslate_trinium_ore", "raw_naquadah_block", "naquadah_block", "naquadria_block", "trinium_block", "abydos_sandstone",
        "sgc_wall", "sgc_floor", "sgc_blast_door", "iris_control", "naquadah_generator", "reactor_casing", "reactor_core",
        "reactor_controller", "transport_rings", "ship_hull", "death_glider_core", "alkesh_core", "haatak_core", "puddle_jumper_core", "wraith_dart_core", "hive_ship_core", "daedalus_core",
        "pegasus_stargate", "atlantis_wall", "atlantis_floor", "atlantis_light", "city_shield_core",
        "dialing_computer", "power_relay",
    ]
    write_json(DATA / "tags/block/mineable/pickaxe.json", {"replace": False, "values": [f"chevron:{n}" for n in pickaxe]})
    write_json(DATA / "tags/block/mineable/shovel.json", {"replace": False, "values": ["chevron:abydos_sand"]})
    write_json(DATA / "tags/block/needs_stone_tool.json", {"replace": False, "values": [
        f"chevron:{n}" for n in ("naquadah_ore", "deepslate_naquadah_ore", "trinium_ore", "deepslate_trinium_ore", "raw_naquadah_block", "trinium_block", "naquadah_block", "dhd", "stargate", "sgc_wall", "sgc_floor", "sgc_blast_door", "iris_control", "naquadah_generator", "reactor_casing", "reactor_core", "reactor_controller", "transport_rings", "ship_hull", "death_glider_core", "alkesh_core", "haatak_core", "puddle_jumper_core", "wraith_dart_core", "hive_ship_core", "daedalus_core", "pegasus_stargate", "atlantis_wall", "atlantis_floor", "atlantis_light", "city_shield_core", "dialing_computer", "power_relay")
    ]})
    write_json(DATA / "tags/block/needs_iron_tool.json", {"replace": False, "values": [
        "chevron:naquadria_ore", "chevron:naquadria_block"
    ]})
    # Common (c:) tags so other mods' machines, cables and recipes can use Chevron materials.
    common = DATA.parent / "c"
    stone_ores = []
    deepslate_ores = []
    for metal in ("naquadah", "naquadria", "trinium"):
        write_json(common / f"tags/item/ingots/{metal}.json", {"replace": False, "values": [f"chevron:{metal}_ingot"]})
        write_json(common / f"tags/item/raw_materials/{metal}.json", {"replace": False, "values": [f"chevron:raw_{metal}"]})
        write_json(common / f"tags/item/storage_blocks/{metal}.json", {"replace": False, "values": [f"chevron:{metal}_block"]})
        write_json(common / f"tags/block/storage_blocks/{metal}.json", {"replace": False, "values": [f"chevron:{metal}_block"]})
        ore_values = [f"chevron:{metal}_ore"]
        stone_ores.append(f"chevron:{metal}_ore")
        if metal != "naquadria":
            ore_values.append(f"chevron:deepslate_{metal}_ore")
            deepslate_ores.append(f"chevron:deepslate_{metal}_ore")
        write_json(common / f"tags/item/ores/{metal}.json", {"replace": False, "values": ore_values})
        write_json(common / f"tags/block/ores/{metal}.json", {"replace": False, "values": ore_values})
    write_json(common / "tags/block/ores_in_ground/stone.json", {"replace": False, "values": stone_ores})
    write_json(common / "tags/block/ores_in_ground/deepslate.json", {"replace": False, "values": deepslate_ores})
    write_json(common / "tags/item/storage_blocks/raw_naquadah.json", {"replace": False, "values": ["chevron:raw_naquadah_block"]})
    write_json(common / "tags/block/storage_blocks/raw_naquadah.json", {"replace": False, "values": ["chevron:raw_naquadah_block"]})


def make_worldgen():
    write_json(DATA / "dimension_type/abydos.json", {
        "ambient_light": 0.12, "bed_works": False, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 6000, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": False, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/abydos.json", {
        "type": "chevron:abydos",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:abydos_desert",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "chevron:abydos_sandstone", "height": 59},
                    {"block": "chevron:abydos_sand", "height": 8},
                ],
            },
        },
    })
    write_json(DATA / "dimension_type/chulak.json", {
        "ambient_light": 0.10, "bed_works": False, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 12800, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": False, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/chulak.json", {
        "type": "chevron:chulak",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:chulak_highlands",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "minecraft:stone", "height": 59},
                    {"block": "minecraft:dirt", "height": 4},
                    {"block": "minecraft:grass_block", "height": 4},
                ],
            },
        },
    })
    write_json(DATA / "worldgen/biome/chulak_highlands.json", {
        "has_precipitation": True,
        "temperature": 0.8,
        "downfall": 0.4,
        "effects": {
            "sky_color": 8950815,
            "fog_color": 11837834,
            "grass_color": 7901324,
            "foliage_color": 7184530,
            "water_color": 4159204,
            "water_fog_color": 329011,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [{"type": "chevron:jaffa", "weight": 10, "minCount": 1, "maxCount": 2}, {"type": "chevron:first_prime", "weight": 2, "minCount": 1, "maxCount": 1}], "creature": [], "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })
    write_json(DATA / "dimension_type/destiny.json", {
        "ambient_light": 0.08, "bed_works": False, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 6000, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": False, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/destiny.json", {
        "type": "chevron:destiny",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:destiny_hull",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "minecraft:stone", "height": 59},
                    {"block": "minecraft:deepslate_tiles", "height": 8},
                ],
            },
        },
    })
    write_json(DATA / "worldgen/biome/destiny_hull.json", {
        "has_precipitation": False,
        "temperature": 0.4,
        "downfall": 0.0,
        "effects": {
            "sky_color": 2634549,
            "fog_color": 3422798,
            "grass_color": 9472596,
            "foliage_color": 8163632,
            "water_color": 4159204,
            "water_fog_color": 329011,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [], "creature": [], "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })
    write_json(DATA / "dimension_type/celestis.json", {
        "ambient_light": 0.16, "bed_works": False, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 6000, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": False, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/celestis.json", {
        "type": "chevron:celestis",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:celestis_city",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "minecraft:stone", "height": 59},
                    {"block": "minecraft:stone_bricks", "height": 8},
                ],
            },
        },
    })
    write_json(DATA / "worldgen/biome/celestis_city.json", {
        "has_precipitation": False,
        "temperature": 1.2,
        "downfall": 0.0,
        "effects": {
            "sky_color": 10510644,
            "fog_color": 12358600,
            "grass_color": 9472596,
            "foliage_color": 8163632,
            "water_color": 4159204,
            "water_fog_color": 329011,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [{"type": "chevron:ori_prior", "weight": 8, "minCount": 1, "maxCount": 1}],
            "creature": [], "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })
    write_json(DATA / "dimension_type/othala.json", {
        "ambient_light": 0.18, "bed_works": True, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 6000, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": True, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/othala.json", {
        "type": "chevron:othala",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:othala_highlands",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "minecraft:stone", "height": 59},
                    {"block": "minecraft:dirt", "height": 7},
                    {"block": "minecraft:grass_block", "height": 1},
                ],
            },
        },
    })
    write_json(DATA / "worldgen/biome/othala_highlands.json", {
        "has_precipitation": False,
        "temperature": 0.8,
        "downfall": 0.0,
        "effects": {
            "sky_color": 10253278,
            "fog_color": 13616895,
            "grass_color": 7257439,
            "foliage_color": 6077536,
            "water_color": 4159204,
            "water_fog_color": 329011,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [],
            "creature": [{"type": "chevron:asgard", "weight": 10, "minCount": 1, "maxCount": 2}],
            "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })
    write_json(DATA / "dimension_type/lantea.json", {
        "ambient_light": 0.2, "bed_works": True, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 6000, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": True, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/lantea.json", {
        "type": "chevron:lantea",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:lantea_sea",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "minecraft:stone", "height": 61},
                    {"block": "minecraft:water", "height": 5},
                ],
            },
        },
    })
    write_json(DATA / "worldgen/biome/lantea_sea.json", {
        "has_precipitation": True,
        "temperature": 0.7,
        "downfall": 0.4,
        "effects": {
            "sky_color": 8435502,
            "fog_color": 12638463,
            "water_color": 4445678,
            "water_fog_color": 270131,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [{"type": "chevron:wraith", "weight": 8, "minCount": 1, "maxCount": 2}, {"type": "chevron:wraith_queen", "weight": 2, "minCount": 1, "maxCount": 1}], "creature": [], "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })
    write_json(DATA / "dimension_type/cimmeria.json", {
        "ambient_light": 0.18, "bed_works": True, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 6000, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": True, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/cimmeria.json", {
        "type": "chevron:cimmeria",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:cimmeria_valley",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "minecraft:stone", "height": 59},
                    {"block": "minecraft:dirt", "height": 7},
                    {"block": "minecraft:grass_block", "height": 1},
                ],
            },
        },
    })
    write_json(DATA / "worldgen/biome/cimmeria_valley.json", {
        "has_precipitation": False,
        "temperature": 0.6,
        "downfall": 0.3,
        "effects": {
            "sky_color": 11467463,
            "fog_color": 12639464,
            "grass_color": 9472596,
            "foliage_color": 8163632,
            "water_color": 4159204,
            "water_fog_color": 329011,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [],
            "creature": [{"type": "chevron:tokra", "weight": 8, "minCount": 1, "maxCount": 2}],
            "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })
    write_json(DATA / "dimension_type/langara.json", {
        "ambient_light": 0.14, "bed_works": False, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 13000, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": False, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/langara.json", {
        "type": "chevron:langara",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:langara_highlands",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "minecraft:stone", "height": 59},
                    {"block": "minecraft:stone", "height": 8},
                ],
            },
        },
    })
    write_json(DATA / "worldgen/biome/langara_highlands.json", {
        "has_precipitation": False,
        "temperature": 0.7,
        "downfall": 0.0,
        "effects": {
            "sky_color": 4886159,
            "fog_color": 7304575,
            "grass_color": 7379785,
            "foliage_color": 6009458,
            "water_color": 3822895,
            "water_fog_color": 2504026,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [{"type": "chevron:replicator", "weight": 12, "minCount": 1, "maxCount": 2}],
            "creature": [], "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })
    write_json(DATA / "dimension_type/dakara.json", {
        "ambient_light": 0.11, "bed_works": False, "coordinate_scale": 1.0,
        "effects": "minecraft:overworld", "fixed_time": 6000, "has_ceiling": False,
        "has_raids": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "natural": False, "piglin_safe": False, "respawn_anchor_works": False, "ultrawarm": False,
    })
    write_json(DATA / "dimension/dakara.json", {
        "type": "chevron:dakara",
        "generator": {
            "type": "minecraft:flat",
            "settings": {
                "biome": "chevron:dakara_valley",
                "features": False,
                "lakes": False,
                "layers": [
                    {"block": "minecraft:bedrock", "height": 1},
                    {"block": "minecraft:stone", "height": 59},
                    {"block": "minecraft:sandstone", "height": 8},
                ],
            },
        },
    })
    write_json(DATA / "worldgen/biome/dakara_valley.json", {
        "has_precipitation": False,
        "temperature": 2.0,
        "downfall": 0.0,
        "effects": {
            "sky_color": 12967879,
            "fog_color": 13943913,
            "grass_color": 9472596,
            "foliage_color": 8163632,
            "water_color": 4159204,
            "water_fog_color": 329011,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [{"type": "chevron:jaffa", "weight": 8, "minCount": 1, "maxCount": 2}, {"type": "chevron:system_lord", "weight": 1, "minCount": 1, "maxCount": 1}], "creature": [], "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })
    write_json(DATA / "worldgen/biome/abydos_desert.json", {
        "has_precipitation": False,
        "temperature": 2.0,
        "downfall": 0.0,
        "effects": {
            "sky_color": 14072655,
            "fog_color": 15116492,
            "water_color": 4159204,
            "water_fog_color": 329011,
            "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000},
        },
        "spawners": {
            "monster": [], "creature": [], "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [[], [], [], [], [], [], [], [], [], []],
    })

    def ore_feature(name, size, targets):
        write_json(DATA / f"worldgen/configured_feature/{name}.json", {
            "type": "minecraft:ore",
            "config": {
                "discard_chance_on_air_exposure": 0.0,
                "size": size,
                "targets": targets,
            },
        })

    stone = {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"}
    deep = {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"}
    ore_feature("ore_naquadah", 6, [
        {"state": {"Name": "chevron:naquadah_ore"}, "target": stone},
        {"state": {"Name": "chevron:deepslate_naquadah_ore"}, "target": deep},
    ])
    ore_feature("ore_trinium", 5, [
        {"state": {"Name": "chevron:trinium_ore"}, "target": stone},
        {"state": {"Name": "chevron:deepslate_trinium_ore"}, "target": deep},
    ])
    ore_feature("ore_naquadria", 3, [
        {"state": {"Name": "chevron:naquadria_ore"}, "target": stone},
    ])
    def placed_feature(name, feature, count, top, min_y=-64):
        write_json(DATA / f"worldgen/placed_feature/{name}.json", {
            "feature": feature,
            "placement": [
                {"type": "minecraft:count", "count": count},
                {"type": "minecraft:in_square"},
                {"type": "minecraft:height_range", "height": {
                    "type": "minecraft:trapezoid",
                    "min_inclusive": {"absolute": min_y},
                    "max_inclusive": {"absolute": top},
                }},
                {"type": "minecraft:biome"},
            ],
        })

    placed_feature("ore_naquadah", "chevron:ore_naquadah", 6, 72)
    placed_feature("ore_trinium", "chevron:ore_trinium", 5, 48)
    placed_feature("ore_naquadria", "chevron:ore_naquadria", 3, 24)
    placed_feature("ore_naquadah_abydos", "chevron:ore_naquadah", 8, 60, 8)

    for rid, features in (
        ("add_naquadah_ore", ["chevron:ore_naquadah"]),
        ("add_trinium_ore", ["chevron:ore_trinium"]),
        ("add_naquadria_ore", ["chevron:ore_naquadria"]),
    ):
        write_json(DATA / f"neoforge/biome_modifier/{rid}.json", {
            "type": "neoforge:add_features",
            "biomes": "#minecraft:is_overworld",
            "features": features,
            "step": "underground_ores",
        })
    write_json(DATA / "neoforge/biome_modifier/abydos_ores.json", {
        "type": "neoforge:add_features",
        "biomes": "chevron:abydos_desert",
        "features": ["chevron:ore_naquadah_abydos"],
        "step": "underground_ores",
    })


def make_noise_dimensions():
    """Replace flat gate worlds with real terrain (noise generator) and useful biome features."""
    worlds = {
        "abydos": ("abydos_desert", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper", "minecraft:ore_gold_lower", "minecraft:patch_cactus_desert"]),
        "chulak": ("chulak_highlands", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper", "minecraft:ore_copper", "minecraft:trees_plains", "minecraft:patch_grass_plain"]),
        "dakara": ("dakara_valley", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper", "minecraft:ore_gold_lower", "minecraft:patch_grass_plain"]),
        "cimmeria": ("cimmeria_valley", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper", "minecraft:trees_taiga", "minecraft:patch_grass_taiga"]),
        "langara": ("langara_highlands", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper", "minecraft:ore_copper", "minecraft:trees_plains", "minecraft:patch_grass_plain"]),
        "lantea": ("lantea_sea", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper", "minecraft:patch_grass_plain"]),
        "othala": ("othala_highlands", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper", "minecraft:trees_taiga", "minecraft:patch_grass_taiga"]),
        "celestis": ("celestis_city", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper", "minecraft:patch_grass_plain"]),
        "destiny": ("destiny_hull", ["minecraft:ore_iron_upper", "minecraft:ore_coal_upper"]),
    }
    for world, (biome, features) in worlds.items():
        write_json(DATA / f"dimension/{world}.json", {
            "type": f"chevron:{world}",
            "generator": {
                "type": "minecraft:noise",
                "settings": "minecraft:overworld",
                "biome_source": {"type": "minecraft:fixed", "biome": f"chevron:{biome}"},
            },
        })
        dt_path = DATA / f"dimension_type/{world}.json"
        if dt_path.exists():
            dt = json.loads(dt_path.read_text())
        else:
            dt = {}
        dt["min_y"] = -64
        dt["height"] = 384
        dt["logical_height"] = 384
        if world == "destiny":
            dt["ambient_light"] = 0.05
            dt["fixed_time"] = 18000
        write_json(dt_path, dt)
        biome_path = DATA / f"worldgen/biome/{biome}.json"
        b = json.loads(biome_path.read_text())
        # 10 step lists: index 6 = underground ores, index 9 = vegetation.
        steps = [[], [], [], [], [], [], [], [], [], []]
        ores = [f for f in features if "ore_" in f]
        plants = [f for f in features if "ore_" not in f]
        steps[6] = ores
        steps[9] = plants
        b["features"] = steps
        write_json(biome_path, b)


def make_advancements():
    def adv(name, parent, icon, title, desc, criteria, frame="task"):
        obj = {
            "display": {
                "icon": {"id": icon},
                "title": {"translate": f"advancement.chevron.{name}.title"},
                "description": {"translate": f"advancement.chevron.{name}.description"},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "criteria": criteria,
            "requirements": [[k] for k in criteria],
        }
        if parent:
            obj["parent"] = parent
        if name == "root":
            obj["display"]["background"] = "minecraft:textures/gui/advancements/backgrounds/stone.png"
        write_json(DATA / f"advancement/{name}.json", obj)

    adv("root", None, "chevron:naquadah_ingot", "Chevron", "Mine naquadah ore and enter the Stargate programme.",
        {"has_naquadah": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:naquadah_ingot"}]}}})
    adv("gate_builder", "chevron:root", "chevron:stargate", "Gate Builder", "Obtain a Stargate and a DHD.",
        {"has_gate": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:stargate"}]}}}, "goal")
    adv("first_dial", "chevron:gate_builder", "chevron:address_book", "Chevron Seven, Locked", "Travel through a Stargate to Abydos.",
        {"entered_abydos": {"trigger": "minecraft:changed_dimension", "conditions": {"from": "minecraft:overworld", "to": "chevron:abydos"}}}, "goal")
    adv("home_again", "chevron:first_dial", "chevron:dhd", "There's No Place Like Home", "Return from Abydos to the Overworld.",
        {"returned_home": {"trigger": "minecraft:changed_dimension", "conditions": {"from": "chevron:abydos", "to": "minecraft:overworld"}}})
    adv("sgc_engineer", "chevron:root", "chevron:control_crystal", "SGC Engineer", "Obtain a Control Crystal.",
        {"has_control_crystal": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:control_crystal"}]}}})
    adv("power_up", "chevron:sgc_engineer", "chevron:zpm", "Zero Point Power", "Obtain a Zero Point Module.",
        {"has_zpm": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:zpm"}]}}}, "goal")
    adv("chulak", "chevron:first_dial", "chevron:staff_weapon", "Chulak", "Travel through a Stargate to Chulak.",
        {"entered_chulak": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "chevron:chulak"}}}, "goal")
    adv("dakara", "chevron:chulak", "chevron:naquadah_block", "Dakara", "Travel through a Stargate to Dakara.",
        {"entered_dakara": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "chevron:dakara"}}}, "goal")
    adv("shipbuilder", "chevron:sgc_engineer", "chevron:death_glider_core", "Shipwright", "Obtain a ship core.",
        {"has_core": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:death_glider_core"}]}}}, "goal")
    adv("cimmeria", "chevron:dakara", "chevron:trinium_ingot", "Cimmeria", "Travel through a Stargate to Cimmeria.",
        {"entered_cimmeria": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "chevron:cimmeria"}}}, "goal")
    adv("langara", "chevron:cimmeria", "chevron:naquadah_ingot", "Langara", "Travel through a Stargate to Langara.",
        {"entered_langara": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "chevron:langara"}}}, "goal")
    adv("lantea", "chevron:langara", "chevron:pegasus_stargate", "Lantea", "Travel through a Stargate to Lantea.",
        {"entered_lantea": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "chevron:lantea"}}}, "goal")
    adv("puddle_jumper", "chevron:lantea", "chevron:puddle_jumper_core", "Puddle Jumper", "Obtain a Puddle Jumper Core.",
        {"has_core": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:puddle_jumper_core"}]}}}, "goal")
    adv("wraith_hunter", "chevron:lantea", "chevron:wraith_spawn_egg", "Wraith Hunter", "Defeat a Wraith.",
        {"killed_wraith": {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": "chevron:wraith"}}}, "challenge")
    adv("othala", "chevron:lantea", "chevron:asgard_spawn_egg", "Othala", "Travel through a Stargate to Othala with its eight-symbol address.",
        {"entered_othala": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "chevron:othala"}}}, "goal")
    adv("daedalus", "chevron:othala", "chevron:daedalus_core", "Daedalus", "Obtain a Daedalus Core.",
        {"has_core": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:daedalus_core"}]}}}, "goal")
    adv("celestis", "chevron:othala", "chevron:ori_prior_spawn_egg", "Celestis", "Travel through a Stargate to Celestis.",
        {"entered_celestis": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "chevron:celestis"}}}, "goal")
    adv("destiny", "chevron:celestis", "chevron:zpm", "Destiny", "Dial the nine-chevron address and travel to Destiny.",
        {"entered_destiny": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "chevron:destiny"}}}, "challenge")


    # ---- v0.17.0 advancement path ----
    adv("field_guide", "chevron:root", "chevron:gate_manual", "Field Guide", "Obtain the Chevron Field Manual.",
        {"has_manual": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:gate_manual"}]}}})
    adv("refined", "chevron:root", "chevron:refined_naquadah", "Refined Naquadah", "Refine naquadah into a stronger material.",
        {"has_refined": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:refined_naquadah"}]}}})
    adv("hands_free", "chevron:gate_builder", "chevron:dialing_computer", "Hands-Free Dialling", "Obtain a Dialing Computer.",
        {"has_computer": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:dialing_computer"}]}}})
    adv("power_grid", "chevron:sgc_engineer", "chevron:power_relay", "Power Grid", "Obtain a Power Relay.",
        {"has_relay": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:power_relay"}]}}})
    adv("iris", "chevron:gate_builder", "chevron:iris_control", "Iris", "Obtain an Iris Control console.",
        {"has_iris": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:iris_control"}]}}})
    adv("shield_up", "chevron:power_up", "chevron:city_shield_core", "Shield Up", "Obtain a City Shield Core.",
        {"has_shield": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:city_shield_core"}]}}}, "goal")
    adv("atlantis", "chevron:lantea", "chevron:atlantis_wall", "Atlantis", "Obtain an Atlantis Wall Panel.",
        {"has_atlantis": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:atlantis_wall"}]}}}, "goal")
    adv("ap_ammo", "chevron:sgc_engineer", "chevron:p90_ap_magazine", "Armour Piercing", "Craft an armour-piercing magazine.",
        {"has_ap": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:p90_ap_magazine"}, {"items": "chevron:mp5_ap_magazine"}]}}})
    adv("gunsmith", "chevron:ap_ammo", "chevron:gun_scope", "Gunsmith", "Craft a gun scope or suppressor.",
        {"has_scope": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:gun_scope"}]}}})
    adv("demolitions", "chevron:sgc_engineer", "chevron:grenade", "Demolitions", "Craft a grenade.",
        {"has_grenade": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "chevron:grenade"}]}}})


def make_lang_and_sounds():
    lang = {
        "itemGroup.chevron": "Chevron",
        **{'container.chevron.gate_manual': 'Field Manual', 'manual.chevron.page_number': 'Page %s of %s', 'manual.chevron.page0.line0': 'Welcome to Chevron.', 'manual.chevron.page0.line1': 'The Stargate is a ring of 39 symbols.', 'manual.chevron.page0.line2': 'Dial 7 symbols for most worlds.', 'manual.chevron.page0.line3': '8 symbols reach Othala.', 'manual.chevron.page0.line4': '9 symbols with a ZPM reach Destiny.', 'manual.chevron.page1.line0': 'Build a Stargate and a DHD.', 'manual.chevron.page1.line1': 'Right-click the DHD to open the dial screen.', 'manual.chevron.page1.line2': 'Pick a saved address or enter glyphs.', 'manual.chevron.page1.line3': 'A raised gate closes after 30 seconds by default.', 'manual.chevron.page1.line4': 'The Close button or Shift-use closes it early.', 'manual.chevron.page2.line0': 'Power comes from a Naquadah Generator.', 'manual.chevron.page2.line1': 'Fuel it with naquadah to make 40 FE per tick.', 'manual.chevron.page2.line2': 'Build the 3x3 reactor for 400 FE per tick.', 'manual.chevron.page2.line3': 'Power Relays move FE to neighbours.', 'manual.chevron.page2.line4': 'Edit config/chevron-common.toml to change rates.', 'manual.chevron.page3.line0': 'P90 and MP5 hold 30 rounds.', 'manual.chevron.page3.line1': 'Craft a matching magazine.', 'manual.chevron.page3.line2': 'Hold the gun and press R to reload.', 'manual.chevron.page3.line3': 'AP magazines add damage.', 'manual.chevron.page3.line4': 'Scope lowers spread. Suppressor quiets shots.', 'manual.chevron.page4.line0': 'Build hull blocks around a ship core.', 'manual.chevron.page4.line1': 'Right-click the core to board.', 'manual.chevron.page4.line2': 'G fires the ship weapon.', 'manual.chevron.page4.line3': 'Shift-right-click a ship to open cargo.', 'manual.chevron.page4.line4': 'Repair hull damage with Ship Hull blocks.', 'manual.chevron.page5.line0': 'Gate worlds have terrain and a landmark.', 'manual.chevron.page5.line1': 'Look in the landmark chest for loot.', 'manual.chevron.page5.line2': 'Address Notes hold random gate addresses.', 'manual.chevron.page5.line3': 'Dial that address to find a world.', 'manual.chevron.page5.line4': 'Every ship can pass through a gate.', 'manual.chevron.page6.line0': 'City Shield Core blocks projectiles.', 'manual.chevron.page6.line1': 'Use /chevron rig to build a test rig.', 'manual.chevron.page6.line2': 'Use /chevron fe <amount> to set machine FE.', 'manual.chevron.page6.line3': 'Use /chevron zpm to fill a held ZPM.', 'manual.chevron.page6.line4': 'Use /chevron gate lockdown for server gates.', 'manual.chevron.page7.line0': 'Dialing computers dial on redstone.', 'manual.chevron.page7.line1': 'Gate owners can lock or allow players.', 'manual.chevron.page7.line2': 'Jei shows info pages for machines.', 'manual.chevron.page7.line3': 'See TESTING.md for the test checklist.', 'manual.chevron.page7.line4': 'Report bugs on the GitHub page.'},
        **{'tooltip.chevron.address_note': 'Address: %s', 'message.chevron.address_note_read': 'The note reads: %s. Enter it on a DHD.', 'subtitles.chevron.gate_incoming': 'Stargate receives a dial', 'subtitles.chevron.gate_shutdown': 'Stargate shuts down', 'subtitles.chevron.ship_engine': 'Ship engine hums', 'subtitles.chevron.shield_hit': 'Shield deflects a shot', 'subtitles.chevron.grenade_explode': 'Grenade explodes', 'subtitles.chevron.manual_page': 'Manual page turns', 'entity.chevron.grenade': 'Grenade', 'advancement.chevron.field_guide.title': 'Field Guide', 'advancement.chevron.field_guide.description': 'Read the Chevron Field Manual.', 'advancement.chevron.refined.title': 'Refined Naquadah', 'advancement.chevron.refined.description': 'Refine naquadah into a stronger material.', 'advancement.chevron.hands_free.title': 'Hands-Free Dialling', 'advancement.chevron.hands_free.description': 'Obtain a Dialing Computer.', 'advancement.chevron.power_grid.title': 'Power Grid', 'advancement.chevron.power_grid.description': 'Obtain a Power Relay.', 'advancement.chevron.iris.title': 'Iris', 'advancement.chevron.iris.description': 'Obtain an Iris Control console.', 'advancement.chevron.shield_up.title': 'Shield Up', 'advancement.chevron.shield_up.description': 'Obtain a City Shield Core.', 'advancement.chevron.atlantis.title': 'Atlantis', 'advancement.chevron.atlantis.description': 'Obtain an Atlantis Wall Panel.', 'advancement.chevron.ap_ammo.title': 'Armour Piercing', 'advancement.chevron.ap_ammo.description': 'Craft an armour-piercing magazine.', 'advancement.chevron.gunsmith.title': 'Gunsmith', 'advancement.chevron.gunsmith.description': 'Craft a gun scope or suppressor.', 'advancement.chevron.demolitions.title': 'Demolitions', 'advancement.chevron.demolitions.description': 'Craft a grenade.'},
        "container.chevron.dhd": "Dial Home Device",
        "container.chevron.address_book": "Address Book",
        "label.chevron.selected_address": "Selected address",
        "label.chevron.glyphs": "Glyph keys",
        "button.chevron.dial": "Dial",
        "button.chevron.clear": "Clear",
        "button.chevron.backspace": "Back",
        "address.chevron.abydos": "Abydos",
        "address.chevron.chulak": "Chulak",
        "address.chevron.dakara": "Dakara",
        "address.chevron.cimmeria": "Cimmeria",
        "address.chevron.langara": "Langara",
        "address.chevron.lantea": "Lantea",
        "address.chevron.othala": "Othala",
        "address.chevron.celestis": "Celestis",
        "address.chevron.destiny": "Destiny",
        "address.chevron.overworld": "Overworld",
        "message.chevron.no_gate_nearby": "No Stargate is close enough.",
        "message.chevron.invalid_address": "Enter seven symbols to dial.",
        "message.chevron.no_gate_answers": "No Stargate answers that address.",
        "message.chevron.no_target_gate": "No Stargate is registered in that world.",
        "message.chevron.same_world": "That address is for this world. Pick another gate.",
        "message.chevron.destination_busy": "The destination gate is busy.",
        "message.chevron.gate_busy": "This gate is already dialling or open.",
        "message.chevron.dialling": "Dialling %s. Chevron one is encoded.",
        "message.chevron.gate_closed": "Wormhole closed.",
        "message.chevron.iris_closed": "Iris closed.",
        "message.chevron.iris_open": "Iris open.",
        "message.chevron.unknown_address": "Unknown address. Use abydos, chulak, dakara, cimmeria, langara, lantea, othala, celestis, destiny or overworld.",
        "message.chevron.invalid_nine_chevron": "That nine-chevron address is wrong. Clear it and enter the correct nine symbols.",
        "message.chevron.needs_zpm": "A nine-chevron address needs a ZPM with at least 10% charge in your inventory. Dialling uses 10% charge.",
        "message.chevron.beam_no_target": "No beam target in range. Look at a block within 32 blocks.",
        "message.chevron.beam_unloaded": "The beam target is in an unloaded chunk.",
        "message.chevron.beam_no_room": "The beam target has no room for a standing entity.",
        "message.chevron.beam_blocked": "The beam path is blocked by a solid block.",
        "message.chevron.beam_no_mob": "No mob in range to beam. Look at a mob within 16 blocks.",
        "message.chevron.beam_failed": "The beam could not move the target.",
        "message.chevron.beamed_self": "Asgard beam complete.",
        "message.chevron.beamed_mob": "The mob was beamed to the target spot.",
        "tooltip.chevron.beam_range": "Range: %s blocks (mobs: %s blocks). Cooldown: %s seconds.",
        "message.chevron.shield_on": "City shield raised. Hostile mobs in 24 blocks take damage.",
        "message.chevron.shield_off": "City shield lowered.",
        "message.chevron.rings_no_power": "Transport rings need %s FE to activate. The buffer has only %s FE and is charging from the connected source. Wait, then try again.",
        "message.chevron.iris_no_power": "Iris control needs %s FE to move the iris. The buffer has only %s FE and is charging from the connected source. Wait, then try again.",
        "message.chevron.shield_no_power": "City shield needs %s FE to raise. The buffer has only %s FE and is charging from the connected source. Wait, then try again.",
        "message.chevron.shield_out_of_power": "City shield lowered: its FE buffer ran empty and the connected source could not refill it fast enough.",
        "message.chevron.ship_travelled": "%s passed through the gate.",
        "message.chevron.ship_need_hull": "%s needs at least %s Ship Hull blocks in a %sx%sx%s box around the core (found %s).",
        "message.chevron.ship_assembled": "%s assembled. Right-click to board. W/S thrust, A/D turn, Shift descends while flying. G fires the ship weapon.",
        "message.chevron.ship_failed": "The ship could not be assembled.",
        "tooltip.chevron.gun_stats": "Damage: %s per shot",
        "message.chevron.gun_empty": "The gun is empty. Press R to reload.",
        "message.chevron.gun_no_ammo": "No matching magazine in your inventory.",
        "message.chevron.gun_reloaded": "Reloaded: %s of %s rounds.",
        "message.chevron.gun_full": "The gun is already full (%s of %s rounds).",
        "message.chevron.gun_not_held": "Hold a P90 or MP5 to reload it.",
        "message.chevron.ship_controls": "%s ready. W/S thrust, A/D turn, Shift descends, G fires the ship weapon. Shift-right-click the ship to open its cargo hold.",
        "tooltip.chevron.gun_rounds": "Rounds: %s of %s",
        "tooltip.chevron.gun_reload_key": "Press R to reload from a magazine.",
        "key.categories.chevron": "Chevron",
        "key.chevron.reload": "Reload gun",
        "key.chevron.ship_fire": "Fire ship weapon",
        "container.chevron.ship_cargo": "Ship Cargo",
        "message.chevron.admin_fe": "Set FE in %s Chevron machines to %s FE.",
        "message.chevron.admin_no_zpm": "Hold a ZPM in your main hand.",
        "message.chevron.admin_zpm": "ZPM fully charged.",
        "message.chevron.admin_rig": "Built a test rig: fuelled generator, reactor controller, two ring platforms, iris console and city shield core.",
        "jei.chevron.generator": "Naquadah Generator: makes 40 FE per tick while fuelled (buffer 100,000 FE). Pushes up to 80 FE per tick to adjacent FE blocks. Fuel: naquadah ingot, raw naquadah or a naquadah block.",
        "jei.chevron.reactor": "Naquadah Reactor: needs a 3x3 wall of reactor casings with a reactor core in the centre, a controller in front and a fuelled generator within 6 blocks. Makes 400 FE per tick (buffer 1,000,000 FE).",
        "jei.chevron.zpm": "ZPM: hold it and right-click a generator or an online reactor. Charges at 200 FE per 0.1 percent. Dialling a nine-chevron address needs and uses 10 percent.",
        "jei.chevron.rings": "Transport Rings: needs a second platform within 64 blocks. Costs 5,000 FE per teleport when an FE source is next to the platform (buffer 20,000 FE). Free with no FE source.",
        "jei.chevron.iris": "Iris Control: toggles the iris of a Stargate within 12 blocks. Costs 1,000 FE per move when an FE source is next to the console (buffer 5,000 FE). Free with no FE source.",
        "jei.chevron.shield": "City Shield Core: raises a 24-block shield. Costs 10,000 FE to raise and 100 FE per second while raised when an FE source is next to the core (buffer 100,000 FE). Hostile mobs take damage and projectiles are blocked inside.",
        "jei.chevron.gun": "P90 / MP5: fires one round per shot. Press R to reload from a matching magazine in your inventory.",
        "jei.chevron.magazine": "Magazine: hold the matching gun and press R to load 30 rounds.",
        "jei.chevron.ship": "Ship: build hull blocks around a ship core, then right-click the core. W/S thrust, A/D turn, Shift descends, G fires the ship weapon. Every ship can use a Stargate. Shift-right-click a ship to open its 27-slot cargo hold.",

        "message.chevron.travelled": "Travelled to %s.",
        "message.chevron.address_cleared": "Address cleared.",
        "message.chevron.address_loaded": "%s address loaded. Press Dial.",
        "message.chevron.address_full": "All seven symbols are in. Press Dial or Back.",
        "message.chevron.address_incomplete": "Pick seven symbols first.",
        "message.chevron.dial_request_sent": "Dial request sent.",
        "message.chevron.blast_door_open": "Blast door opened.",
        "message.chevron.blast_door_closed": "Blast door closed.",
        "message.chevron.iris_control_no_gate": "No Stargate within 12 blocks of the console.",
        "message.chevron.iris_control_closed": "Iris closed from the control console.",
        "message.chevron.iris_control_open": "Iris opened from the control console.",
        "message.chevron.generator_fuelled": "Generator fuelled: %s seconds of power.",
        "message.chevron.generator_fuel_status": "Generator fuel: %s seconds left.",
        "message.chevron.generator_no_fuel": "No fuel. Use a naquadah ingot, raw naquadah or a naquadah block.",
        "message.chevron.reactor_incomplete": "Reactor structure is incomplete. Build a 3x3 wall of reactor casings with a reactor core in the centre, and place the controller on the ground in front of the core.",
        "message.chevron.reactor_no_power": "The reactor needs a fuelled naquadah generator within 6 blocks.",
        "message.chevron.reactor_online": "Naquadah reactor online. Hold a ZPM and use the controller to recharge it.",
        "message.chevron.reactor_online_status": "Naquadah reactor is online. Hold a ZPM and use the controller to recharge it.",
        "message.chevron.reactor_zpm_recharged": "ZPM recharged to %s percent.",
        "message.chevron.reactor_zpm_full": "This ZPM is already fully charged.",
        "message.chevron.zpm_needs_energy": "Not enough FE in this machine to charge the ZPM (needs %s FE for each 0.1 percent). Connect an FE power source or let the machine run.",
        "tooltip.chevron.zpm_charge": "Charge: %s%%",
        "tooltip.chevron.zpm_fe": "Charges at %s FE per 0.1%% at a generator or online reactor.",
        "tooltip.chevron.fe_buffer": "FE buffer: %s FE",
        "tooltip.chevron.fe_charge_source": "Charges from an adjacent FE source at its transfer rate.",
        "tooltip.chevron.rings_fe_cost": "Teleport cost: %s FE. Free with no adjacent FE source.",
        "tooltip.chevron.iris_fe_cost": "Iris move cost: %s FE. Free with no adjacent FE source.",
        "tooltip.chevron.shield_fe_cost": "Raise cost: %s FE, then %s FE per second while raised. Free with no adjacent FE source.",
        "tooltip.chevron.generator_fe": "Outputs %s FE/t to an adjacent FE block. Buffer: %s FE.",
        "tooltip.chevron.reactor_fe": "Outputs %s FE/t while online. Buffer: %s FE.",
        "message.chevron.rings_started": "Transport rings charging.",
        "message.chevron.rings_busy": "These transport rings are already active.",
        "message.chevron.rings_no_pair": "No other transport rings platform within 64 blocks.",
        "entity.chevron.malp": "MALP",
        "entity.chevron.jaffa": "Jaffa Warrior",
        "entity.chevron.first_prime": "First Prime",
        "entity.chevron.system_lord": "System Lord",
        "entity.chevron.ship": "Stargate Ship",
        "entity.chevron.bullet": "Bullet",
        "entity.chevron.tokra": "Tok'ra",
        "entity.chevron.replicator": "Replicator",
        "entity.chevron.wraith": "Wraith",
        "entity.chevron.wraith_queen": "Wraith Queen",
        "entity.chevron.asgard": "Asgard",
        "entity.chevron.ori_prior": "Ori Prior",
        "message.chevron.zat_stunned": "You are stunned by a Zat blast.",
        "message.chevron.zat_stunned_target": "Target stunned. One more Zat hit within 8 seconds will disintegrate it.",
        "message.chevron.zat_disintegrated": "You were disintegrated by a Zat blast.",
        "message.chevron.zat_creative": "A Zat cannot disintegrate a creative player.",
        "subtitles.chevron.gate_dial": "Stargate dials",
        "subtitles.chevron.gate_chevron": "Chevron locks",
        "subtitles.chevron.gate_open": "Stargate opens",
        "subtitles.chevron.gate_close": "Stargate closes",
        "subtitles.chevron.gate_travel": "Wormhole travel",
        "subtitles.chevron.rings_teleport": "Transport rings activate",
        "subtitles.chevron.staff_fire": "Staff weapon fires",
        "subtitles.chevron.zat_fire": "Zat fires",
        "subtitles.chevron.zat_disintegrate": "Zat disintegrates a target",
        "subtitles.chevron.healing": "Healing device hums",
        "subtitles.chevron.gun_p90": "P90 fires",
        "subtitles.chevron.gun_mp5": "MP5 fires",
        "subtitles.chevron.asgard_beam": "Asgard beam",
        "advancement.chevron.root.title": "Chevron",
        "advancement.chevron.root.description": "Mine naquadah ore and enter the Stargate programme.",
        "advancement.chevron.gate_builder.title": "Gate Builder",
        "advancement.chevron.gate_builder.description": "Obtain a Stargate and a DHD.",
        "advancement.chevron.first_dial.title": "Chevron Seven, Locked",
        "advancement.chevron.first_dial.description": "Travel through a Stargate to Abydos.",
        "advancement.chevron.home_again.title": "There's No Place Like Home",
        "advancement.chevron.home_again.description": "Return from Abydos to the Overworld.",
        "advancement.chevron.sgc_engineer.title": "SGC Engineer",
        "advancement.chevron.sgc_engineer.description": "Obtain a Control Crystal.",
        "advancement.chevron.power_up.title": "Zero Point Power",
        "advancement.chevron.power_up.description": "Obtain a Zero Point Module.",
        "advancement.chevron.chulak.title": "Chulak",
        "advancement.chevron.chulak.description": "Travel through a Stargate to Chulak.",
        "advancement.chevron.dakara.title": "Dakara",
        "advancement.chevron.dakara.description": "Travel through a Stargate to Dakara.",
        "advancement.chevron.shipbuilder.title": "Shipwright",
        "advancement.chevron.shipbuilder.description": "Obtain a ship core.",
        "advancement.chevron.cimmeria.title": "Cimmeria",
        "advancement.chevron.cimmeria.description": "Travel through a Stargate to Cimmeria.",
        "advancement.chevron.langara.title": "Langara",
        "advancement.chevron.langara.description": "Travel through a Stargate to Langara.",
        "advancement.chevron.lantea.title": "Lantea",
        "advancement.chevron.lantea.description": "Travel through a Stargate to Lantea.",
        "advancement.chevron.puddle_jumper.title": "Puddle Jumper",
        "advancement.chevron.puddle_jumper.description": "Obtain a Puddle Jumper Core.",
        "advancement.chevron.wraith_hunter.title": "Wraith Hunter",
        "advancement.chevron.wraith_hunter.description": "Defeat a Wraith.",
        "advancement.chevron.othala.title": "Othala",
        "advancement.chevron.othala.description": "Travel through a Stargate to Othala with its eight-symbol address.",
        "advancement.chevron.daedalus.title": "Daedalus",
        "advancement.chevron.daedalus.description": "Obtain a Daedalus Core.",
        "advancement.chevron.celestis.title": "Celestis",
        "advancement.chevron.celestis.description": "Travel through a Stargate to Celestis.",
        "advancement.chevron.destiny.title": "Destiny",
        "advancement.chevron.destiny.description": "Dial the nine-chevron address and travel to Destiny.",
    }
    for extra_path in sorted((ROOT / "tools").glob("lang_extra_*.json")):
        try:
            extra = json.loads(extra_path.read_text(encoding="utf-8"))
            if isinstance(extra, dict):
                lang.update(extra)
        except Exception as exc:
            print("WARN: could not read", extra_path, exc)
    for name, (label, _show_in_tab) in BLOCKS.items():
        lang[f"block.chevron.{name}"] = label
    for name, label in ITEMS.items():
        lang[f"item.chevron.{name}"] = label
    write_json(ASSETS / "lang/en_us.json", lang)

    sounds = {}
    for key in ("gate_dial", "gate_chevron", "gate_open", "gate_close", "gate_travel", "rings_teleport", "staff_fire", "zat_fire", "zat_disintegrate", "healing", "gun_p90", "gun_mp5", "asgard_beam", "gate_incoming", "gate_shutdown", "ship_engine", "shield_hit", "grenade_explode", "manual_page"):
        sounds[key] = {
            "subtitle": f"subtitles.chevron.{key}",
            "sounds": [{"name": f"chevron:{key}", "stream": False}],
        }
    write_json(ASSETS / "sounds.json", sounds)


def main():
    make_block_textures()
    make_item_textures()
    make_gate_textures()
    make_sounds()
    make_models()
    make_loot()
    make_recipes()
    make_tags()
    make_worldgen()
    make_noise_dimensions()
    make_advancements()
    make_lang_and_sounds()
    print("Chevron assets generated.")


if __name__ == "__main__":
    main()
