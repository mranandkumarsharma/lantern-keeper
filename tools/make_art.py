"""Draws every sprite sheet of Lantern Keeper. Run from the repo root:
    python3 tools/make_art.py
The sheets keep fixed cell positions, so levels refer to cells, not to pictures."""
import math
import random
import struct
import zlib

OUT = 'assets/spritesheets/'
CLEAR = (0, 0, 0, 0)
INK = (18, 16, 28, 255)


def rgb(h):
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


class Canvas:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.p = [[CLEAR] * w for _ in range(h)]

    def set(self, x, y, c):
        x, y = int(x), int(y)
        if 0 <= x < self.w and 0 <= y < self.h:
            self.p[y][x] = c

    def rect(self, x, y, w, h, c):
        for j in range(y, y + h):
            for i in range(x, x + w):
                self.set(i, j, c)

    def ellipse(self, cx, cy, rx, ry, c):
        for j in range(self.h):
            for i in range(self.w):
                if ((i + .5 - cx) / rx) ** 2 + ((j + .5 - cy) / ry) ** 2 <= 1:
                    self.p[j][i] = c

    def line(self, x0, y0, x1, y1, c):
        n = int(max(abs(x1 - x0), abs(y1 - y0))) or 1
        for k in range(n + 1):
            self.set(round(x0 + (x1 - x0) * k / n), round(y0 + (y1 - y0) * k / n), c)

    def outline(self, c=INK):
        edge = [(i, j) for j in range(self.h) for i in range(self.w)
                if self.p[j][i][3] == 0 and any(
                    0 <= i + a < self.w and 0 <= j + b < self.h and self.p[j + b][i + a][3]
                    for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
        for i, j in edge:
            self.p[j][i] = c
        return self

    def paste(self, other, x, y, scale=1):
        for j in range(other.h * scale):
            for i in range(other.w * scale):
                c = other.p[j // scale][i // scale]
                if c[3]:
                    self.set(x + i, y + j, c)

    def crop(self, x, y, w, h):
        out = Canvas(w, h)
        out.p = [row[x:x + w] for row in self.p[y:y + h]]
        return out

    def save(self, name):
        raw = b''.join(b'\0' + b''.join(bytes(c) for c in row) for row in self.p)

        def chunk(t, d):
            return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d))
        with open(OUT + name, 'wb') as f:
            f.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', self.w, self.h, 8, 6, 0, 0, 0))
                    + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


def sheet(name, cells, cw, ch, columns, width, height):
    out = Canvas(width, height)
    for index, cell in cells.items():
        out.paste(cell, index % columns * cw, index // columns * ch)
    out.save(name)


# ---------------------------------------------------------------- the keeper
SKIN, BOOT = rgb('f0c8a0'), rgb('4a2f23')
GLOW, FLAME = rgb('fff0a8'), rgb('ffa53c')
CLOAKS = {'small': (rgb('2a9d8f'), rgb('1d6f68')), 'fire': (rgb('e2603b'), rgb('9d3522'))}


def keeper(tall, pose, cloak='small'):
    """A hooded keeper, facing right, holding a lantern. pose: idle, run0-2, jump, fall, hurt."""
    h = 32 if tall else 16
    c = Canvas(16, h)
    main, shade = CLOAKS[cloak]
    top = 2 if tall else 1
    head = 9 if tall else 6
    body_end = h - 4
    # hood and face
    c.ellipse(7, top + head / 2, 4.6, head / 2 + .4, main)
    c.rect(7, top + head // 2 - 1, 4, 3 if tall else 2, SKIN)
    c.set(9, top + head // 2 - (0 if tall else 1), INK)
    c.rect(3, top + 1, 2, head - 2, shade)
    # cloak, widening to the hem
    start = top + head - 1
    for y in range(start, body_end):
        t = (y - start) / max(1, body_end - start - 1)
        half = 2.5 + 2.2 * t
        c.rect(int(7 - half), y, int(half * 2) + 1, 1, main)
        c.set(int(7 - half), y, shade)
        c.set(int(7 - half) + 1, y, shade)
    c.rect(5, start + (body_end - start) // 2, 6, 1, shade)
    # legs
    steps = {'idle': (5, 9), 'run0': (3, 10), 'run1': (6, 8), 'run2': (4, 11),
             'jump': (3, 10), 'fall': (4, 9), 'hurt': (3, 11)}[pose]
    for k, x in enumerate(steps):
        lift = 1 if (pose == 'jump' and k == 0) or (pose == 'run2' and k == 1) else 0
        c.rect(x, body_end - lift, 2, 3, BOOT)
        c.set(x + 2, body_end + 2 - lift, BOOT)
    # lantern held out in front
    arm = start + (2 if tall else 1)
    if pose == 'jump':
        arm -= 3 if tall else 2
    c.line(9, arm, 12, arm, SKIN)
    c.rect(11, arm + 1, 4, 1, INK)
    c.rect(11, arm + 2, 4, 3, FLAME)
    c.rect(12, arm + 2, 2, 2, GLOW)
    c.rect(11, arm + 5, 4, 1, INK)
    if pose == 'hurt':
        c.set(9, top + head // 2 - 1, SKIN)
        c.line(8, top + head // 2 - 1, 10, top + head // 2, INK)
    return c.outline()


small = {i: keeper(False, p) for i, p in enumerate(
    ['idle', 'run0', 'run1', 'run2', 'jump', 'fall', 'hurt', 'idle', 'idle',
     'run0', 'run1', 'run2', 'jump', 'fall'])}


# ---------------------------------------------------------------- enemies
def blob(body, shade, frame):
    """A cave mite: a round shadow creature with lit eyes. frame: 0, 1 walking, 2 squashed."""
    c = Canvas(16, 16)
    if frame == 2:
        c.ellipse(8, 13.5, 7.4, 2.6, body)
        c.rect(4, 13, 2, 1, GLOW)
        c.rect(10, 13, 2, 1, GLOW)
        return c.outline()
    c.ellipse(8, 8.5, 6.4, 5.6, body)
    c.ellipse(8, 11, 6, 2.6, shade)
    c.line(4, 4, 2, 1, body)
    c.line(11, 4, 13, 1, body)
    for x in (4, 9):
        c.rect(x, 6, 3, 3, GLOW)
        c.set(x + 1, 7, INK)
    legs = (3, 10) if frame == 0 else (5, 8)
    for x in legs:
        c.rect(x, 14, 3, 1, shade)
    return c.outline()


kinds = [('7b4fa3', '4f2f70'), ('a8485c', '6d2639'), ('3f7fb0', '245078'), ('6d8a3a', '435a20')]
for n, (body, shade) in enumerate(kinds):
    for f in range(3):
        small[14 + n * 3 + f] = blob(rgb(body), rgb(shade), f)
sheet('character_and_enemies_32.png', small, 16, 16, 14, 224, 32)

tall = {}
for offset, cloak in ((0, 'small'), (21, 'fire')):
    for i, p in enumerate(['idle', 'run0', 'run1', 'run2', 'jump', 'fall']):
        tall[offset + i] = keeper(True, p, cloak)
    for i, p in enumerate(['run0', 'run1', 'run2', 'jump', 'fall']):
        tall[offset + 9 + i] = keeper(True, p, cloak)
sheet('character_and_enemies_64.png', tall, 16, 32, 21, 336, 64)


def beetle(frame):
    """A shell beetle (16x24). Frames 0, 1 walk; 2, 3 spin as a bare shell."""
    c = Canvas(16, 24)
    shell, dark, light = rgb('c9862c'), rgb('8a5416'), rgb('f2c066')
    if frame < 2:
        c.ellipse(12, 9, 3.4, 4, rgb('5b4a6e'))
        c.set(13, 8, GLOW)
        c.line(12, 5, 14, 1, INK)
        c.ellipse(7, 15, 6, 6, shell)
        for x in ((3, 9) if frame == 0 else (5, 11)):
            c.rect(x, 20, 2, 3, dark)
    else:
        c.ellipse(8, 17, 7, 5.6, shell)
    cx = 7 if frame < 2 else 8
    cy = 15 if frame < 2 else 17
    c.line(cx, cy - 5, cx + (2 if frame == 3 else 0), cy + 5, dark)
    c.line(cx - 4, cy, cx + 4, cy, dark)
    c.rect(cx - 3 + (5 if frame == 3 else 0), cy - 3, 2, 2, light)
    return c.outline()


sheet('beetle.png', {i: beetle(i) for i in range(4)}, 16, 24, 4, 64, 24)


# ---------------------------------------------------------------- blocks and scenery
def rock(base, light, dark, seed):
    rnd = random.Random(seed)
    c = Canvas(16, 16)
    c.rect(0, 0, 16, 16, dark)
    for x, y, w, h in ((0, 0, 9, 7), (10, 0, 6, 9), (0, 8, 5, 8), (6, 8, 3, 4), (6, 13, 10, 3), (10, 10, 6, 2)):
        c.rect(x, y, w, h, base)
        c.rect(x, y, w, 1, light)
        c.rect(x, y, 1, h, light)
        for _ in range(w * h // 14):
            c.set(x + rnd.randrange(w), y + rnd.randrange(h), dark)
    return c


def bricks(base, light, dark):
    c = Canvas(16, 16)
    c.rect(0, 0, 16, 16, dark)
    for row in range(4):
        for x in range(-(4 if row % 2 else 0), 16, 8):
            c.rect(x, row * 4, 7, 3, base)
            c.rect(x, row * 4, 7, 1, light)
    return c


def bevel(base, light, dark):
    c = Canvas(16, 16)
    c.rect(0, 0, 16, 16, dark)
    c.rect(0, 0, 15, 15, light)
    c.rect(2, 2, 13, 13, base)
    for x, y in ((3, 3), (11, 3), (3, 11), (11, 11)):
        c.rect(x, y, 2, 2, dark)
    return c


def shaded(cell, side):
    """A copy with one half in deep shadow, for the edges of a wall."""
    out = Canvas(16, 16)
    out.paste(cell, 0, 0)
    out.rect(0 if side == 0 else 8, 0, 8, 16, INK)
    return out


def family(base, light, dark, seed):
    b = bricks(base, light, dark)
    return [rock(base, light, dark, seed), b, rock(base, light, dark, seed + 1), shaded(b, 1), shaded(b, 0),
            b, bricks(base, light, base), rock(base, light, dark, seed + 2), rock(light, base, dark, seed + 3),
            bevel(base, light, dark)]


WARM = (rgb('8a5a44'), rgb('c49274'), rgb('4a2c24'))
COOL = (rgb('4f6a8f'), rgb('8fb0d0'), rgb('273450'))
deco = {}
warm = family(*WARM, 3)
for i, cell in enumerate(warm[:10] + [shaded(warm[1], 1), warm[5], warm[6], warm[9], bevel(*WARM), warm[0], warm[2]]):
    deco[i] = cell
cool = family(*COOL, 11)
for i, cell in enumerate([bevel(*COOL), bevel(*COOL), cool[1], cool[6], cool[0], cool[1], cool[2], cool[3],
                          cool[4], cool[5], cool[6], cool[7], cool[8], cool[2], cool[0], cool[1]]):
    deco[18 + i] = cell

MOSS, MOSS_LIGHT, MOSS_DARK = rgb('2f7a5b'), rgb('59b285'), rgb('1c4c3d')

# hanging moss: 34 tuft, 35-37 a bank of three cells, 38 solid
bank = Canvas(48, 16)
bank.rect(2, 3, 44, 8, MOSS)
for x in range(2, 46, 5):
    bank.ellipse(x + 2, 4, 3.5, 3, MOSS_LIGHT)
    bank.ellipse(x + 2, 11, 2.5, 4, MOSS)
bank.outline(MOSS_DARK)
for i in range(3):
    deco[35 + i] = bank.crop(i * 16, 0, 16, 16)
solid = Canvas(16, 16)
solid.rect(0, 0, 16, 16, MOSS)
for x, y in ((3, 4), (10, 2), (7, 10), (13, 12)):
    solid.rect(x, y, 2, 2, MOSS_DARK)
deco[38] = solid

# stalagmite mound: 39 above 46, with 45 and 47 to the sides
mound = Canvas(48, 32)
STONE, STONE_LIGHT, STONE_DARK = rgb('5a5478'), rgb('837ca6'), rgb('37324e')
for x in range(48):
    peak = max(30 - abs(x - 24) * 1.35, 14 - abs(x - 9) * 1.2, 17 - abs(x - 39) * 1.3)
    for y in range(32 - int(max(0, peak)), 32):
        mound.set(x, y, STONE if (x * 7 + y * 3) % 17 else STONE_DARK)
    if peak > 1:
        mound.set(x, 32 - int(peak), STONE_LIGHT)
for x, y in ((24, 12), (19, 22), (30, 24)):
    mound.rect(x, y, 2, 4, STONE_LIGHT)
deco[39] = mound.crop(16, 0, 16, 16)
deco[45], deco[46], deco[47] = (mound.crop(i * 16, 16, 16, 16) for i in range(3))
deco[40] = mound.crop(16, 16, 16, 16)


def fungi(spots):
    c = Canvas(16, 16)
    for x, y, r, cap in spots:
        c.rect(x - 1, y, 2, 16 - y, rgb('d8d0e8'))
        c.ellipse(x, y, r, r * .7, cap)
        c.set(x - 1, y - 1, GLOW)
    return c.outline()


deco[34] = fungi([(5, 11, 3.5, rgb('e9679a')), (11, 13, 2.5, rgb('5fd0d8'))])
deco[41] = fungi([(8, 8, 6, rgb('5fd0d8')), (3, 13, 2.5, rgb('e9679a'))])
deco[48] = fungi([(9, 10, 5, rgb('e9679a'))])

# timber beam: 42-44
beam = Canvas(48, 16)
beam.rect(0, 1, 48, 14, rgb('7a5230'))
beam.rect(0, 1, 48, 2, rgb('a87844'))
beam.rect(0, 13, 48, 2, rgb('4d321d'))
for x in (7, 23, 40):
    beam.ellipse(x, 8, 3, 3, rgb('4d321d'))
    beam.ellipse(x, 8, 1.3, 1.3, rgb('a87844'))
for i in range(3):
    deco[42 + i] = beam.crop(i * 16, 0, 16, 16)

# drifting spore cloud: 52-54 on top of 55-57 (49-51 and 58-60 repeat the lower half)
mist = Canvas(48, 32)
for cx, cy, rx, ry in ((14, 20, 12, 9), (26, 14, 11, 11), (36, 21, 11, 8), (22, 23, 15, 7)):
    mist.ellipse(cx, cy, rx, ry, (120, 190, 210, 120))
for cx, cy, rx, ry in ((16, 19, 7, 5), (27, 14, 6, 6), (35, 21, 6, 4)):
    mist.ellipse(cx, cy, rx, ry, (170, 225, 235, 150))
for x, y in ((12, 15), (30, 9), (38, 18), (20, 26), (25, 19)):
    mist.rect(x, y, 2, 2, (255, 250, 200, 220))
for i in range(3):
    deco[52 + i] = mist.crop(i * 16, 0, 16, 16)
    deco[49 + i] = deco[55 + i] = deco[58 + i] = mist.crop(i * 16, 16, 16, 16)

# stone pillar pieces: 61-80
PILLAR = (rgb('6f7488'), rgb('a7adc2'), rgb('3d4054'))


def pillar(left=False, right=False, top=False, bottom=False, flat=False):
    base, light, dark = PILLAR
    c = Canvas(16, 16)
    c.rect(0, 0, 16, 16, base)
    for k in (4, 9):
        if flat:
            c.rect(0, k, 16, 2, light)
        else:
            c.rect(k, 0, 2, 16, light)
    for on, args in ((left, (0, 0, 2, 16)), (right, (14, 0, 2, 16)), (top, (0, 0, 16, 2)), (bottom, (0, 14, 16, 2))):
        if on:
            c.rect(*args, dark)
    return c


pieces = [dict(left=True), dict(right=True), dict(bottom=True, flat=True), dict(top=True, flat=True),
          dict(left=True, top=True), dict(right=True, top=True), dict(left=True, bottom=True),
          dict(right=True, bottom=True), dict(left=True, flat=True), dict(left=True, bottom=True),
          dict(right=True, bottom=True), dict(right=True, flat=True)]
for i in range(20):
    deco[61 + i] = pillar(**pieces[i % len(pieces)])
sheet('decorationsAndBlocks.png', deco, 16, 16, 7, 112, 192)


# ---------------------------------------------------------------- tunnel mouths (tunnels)
def tunnel(side):
    """32x32 stone tunnel with its opening on one side: 0 bottom, 1 top, 2 right, 3 left."""
    base, light, dark = PILLAR
    c = Canvas(32, 32)
    c.rect(4, 0, 24, 32, base)
    c.rect(8, 0, 3, 32, light)
    c.rect(23, 0, 3, 32, dark)
    c.rect(0, 0, 32, 10, light)
    c.rect(2, 2, 28, 7, base)
    c.ellipse(16, 4, 11, 3, INK)
    c.ellipse(16, 5, 6, 1.5, FLAME)
    turned = Canvas(32, 32)
    for y in range(32):
        for x in range(32):
            sx, sy = {1: (x, y), 0: (x, 31 - y), 3: (y, x), 2: (y, 31 - x)}[side]
            turned.p[y][x] = c.p[sy][sx]
    return turned.outline()


sheet('tunnels.png', {i: tunnel(i if i < 4 else 1) for i in range(6)}, 32, 32, 4, 128, 64)


# ---------------------------------------------------------------- items
def rune_block(glow, spent=False):
    base, light, dark = (rgb('5c566e'), rgb('7d7794'), rgb('332f42')) if spent else \
        (rgb('6a4f9c'), rgb('9d83cf'), rgb('3a2a5e'))
    c = bevel(base, light, dark)
    if not spent:
        for a, b in (((8, 3), (12, 8)), ((12, 8), (8, 12)), ((8, 12), (4, 8)), ((4, 8), (8, 3))):
            c.line(*a, *b, glow)
        c.rect(7, 7, 2, 2, glow)
    return c


def ember(width):
    c = Canvas(16, 16)
    c.ellipse(8, 10, width, 4.5, FLAME)
    for y in range(2, 8):
        half = width * (y - 1) / 8
        c.rect(int(8 - half), y, int(half * 2) + 1, 1, FLAME)
    c.ellipse(8, 10.5, width * .55, 2.8, GLOW)
    return c.outline(rgb('8a2a10'))


items = {0: rune_block(GLOW), 1: rune_block(rgb('ffd060')), 2: rune_block(rgb('e8a040')),
         3: rune_block(GLOW, True), 4: rock(*WARM, 30), 5: bricks(*WARM)}
lamp = Canvas(16, 16)
lamp.rect(7, 12, 2, 4, rgb('7a5230'))
lamp.rect(4, 3, 8, 9, FLAME)
lamp.rect(6, 5, 4, 5, GLOW)
lamp.rect(3, 2, 10, 2, INK)
lamp.rect(3, 11, 10, 2, INK)
items[6] = lamp.outline()
items[7], items[8], items[9] = ember(5), ember(3.6), ember(2.4)

# moss loaf (grow), fire crystal, sun spark (invincible)
loaf = Canvas(16, 16)
loaf.ellipse(8, 10, 7, 5, rgb('d9a35c'))
loaf.ellipse(8, 8, 6, 3, rgb('59b285'))
for x in (4, 8, 11):
    loaf.set(x, 7, GLOW)
items[10] = loaf.outline()
crystal = Canvas(16, 16)
for y in range(1, 15):
    half = 5 - abs(y - 7) * .7
    if half > 0:
        crystal.rect(int(8 - half), y, int(half * 2), 1, rgb('e2603b'))
crystal.line(7, 2, 5, 7, GLOW)
crystal.line(8, 3, 8, 11, FLAME)
items[20] = crystal.outline()
sun = Canvas(16, 16)
for k in range(8):
    sun.line(8, 8, 8 + round(7 * math.cos(k * math.pi / 4)), 8 + round(7 * math.sin(k * math.pi / 4)), FLAME)
sun.ellipse(8.5, 8.5, 4, 4, GLOW)
items[24] = sun.outline()
spark = Canvas(16, 16)
spark.ellipse(8, 8, 5, 5, FLAME)
spark.ellipse(8, 8, 2.5, 2.5, GLOW)
items[32] = spark.outline()
post = Canvas(16, 16)
post.rect(6, 0, 4, 16, rgb('7a5230'))
post.rect(6, 0, 1, 16, rgb('a87844'))
post.rect(9, 0, 1, 16, rgb('4d321d'))
post.rect(5, 7, 6, 2, rgb('4d321d'))
items[33] = post
sheet('items.png', items, 16, 16, 7, 112, 80)


# ---------------------------------------------------------------- editor icons (32x32)
def icon(cell):
    c = Canvas(32, 32)
    scale = min(32 // cell.w, 32 // cell.h)
    c.paste(cell, (32 - cell.w * scale) // 2, (32 - cell.h * scale) // 2, scale)
    return c


icons = {0: icon(small[0]), 9: icon(items[0]), 10: icon(items[5]), 14: icon(items[7])}
for n in range(4):
    icons[1 + n] = icon(small[14 + n * 3])
    icons[5 + n] = icon(tunnel(n))
icons[11] = icon(items[6])
icons[12] = icon(items[33])
icons[13] = icon(items[10])
icons[15] = icon(beetle(0))
sheet('icons.png', icons, 32, 32, 7, 224, 96)
print('sprite sheets written to', OUT)
