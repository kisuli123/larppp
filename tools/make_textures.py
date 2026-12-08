"""Generates the placeholder textures (all 64x32). Replace any PNG with your own art; keep the file names.
Run from the project root:  python3 tools/make_textures.py
"""
import colorsys, random
from PIL import Image, ImageDraw

OUT = "src/main/resources/assets/larpcosmetics/textures/cosmetic/"
random.seed(7)


def hsv(h, s, v):
    r, g, b = colorsys.hsv_to_rgb(h % 1.0, s, v)
    return (int(r * 255), int(g * 255), int(b * 255), 255)


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(4))


# ---------- capes: vertical gradient + faint stripes ----------
def cape(name, top, bottom, stripes=True):
    im = Image.new("RGBA", (64, 32))
    d = ImageDraw.Draw(im)
    for y in range(32):
        d.line([(0, y), (63, y)], fill=lerp(top, bottom, y / 31))
    if stripes:
        for x in range(0, 64, 4):
            d.line([(x, 0), (x, 31)], fill=(255, 255, 255, 35))
    im.save(OUT + f"cape_{name}.png")


cape("galaxy", hsv(0.75, 0.75, 0.95), hsv(0.9, 0.8, 0.55))
cape("flame", (255, 220, 60, 255), (170, 20, 10, 255))
cape("ocean", (80, 230, 220, 255), (10, 40, 140, 255))
# astral: deep space gradient with stars
im = Image.new("RGBA", (64, 32))
d = ImageDraw.Draw(im)
for y in range(32):
    d.line([(0, y), (63, y)], fill=lerp((60, 20, 130, 255), (8, 6, 40, 255), y / 31))
for _ in range(70):
    x, y = random.randint(0, 63), random.randint(0, 31)
    v = random.randint(180, 255)
    d.point((x, y), fill=(v, v, 255, 255))
im.save(OUT + "cape_astral.png")

im = Image.new("RGBA", (64, 32))
d = ImageDraw.Draw(im)
for y in range(32):
    c = 235 if (y // 4) % 2 == 0 else 25
    d.line([(0, y), (63, y)], fill=(c, c, c, 255))
im.save(OUT + "cape_mono.png")


# ---------- hats: solid colour with noise ----------
def hat(name, base, speck=None):
    im = Image.new("RGBA", (64, 32))
    px = im.load()
    for y in range(32):
        for x in range(64):
            n = random.randint(-14, 14)
            px[x, y] = tuple(max(0, min(255, base[i] + n)) for i in range(3)) + (255,)
    if speck:
        d = ImageDraw.Draw(im)
        for _ in range(25):
            x, y = random.randint(0, 63), random.randint(0, 31)
            d.point((x, y), fill=speck)
    im.save(OUT + f"hat_{name}.png")


hat("crown", (230, 180, 40))
hat("tophat", (28, 28, 34))
hat("wizard", (85, 40, 150), speck=(255, 240, 120, 255))
hat("halo", (255, 240, 170))
hat("horns", (140, 25, 25))


# ---------- wings: silhouette drawn on front (1,1) and back (20,1) faces of an 18x20x1 cuboid ----------
def wings(name, fill, outline, feather):
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    wd = ImageDraw.Draw(im)

    def draw(ox, oy, flip):
        w = 18
        pts = [(0, 0), (17, 3), (17, 9), (13, 12), (14, 16), (9, 15), (8, 19), (4, 14), (0, 10)]
        if flip:
            pts = [(w - 1 - x, y) for x, y in pts]
        wd.polygon([(ox + x, oy + y) for x, y in pts], fill=fill, outline=outline)
        for i in range(4):
            a = (ox + (w - 3 - i * 3 if flip else 2 + i * 3), oy + 1)
            b = (ox + (w - 5 - i * 3 if flip else 4 + i * 3), oy + 9 + i * 2)
            wd.line([a, b], fill=feather)

    draw(1, 1, False)
    draw(20, 1, True)
    im.save(OUT + f"wings_{name}.png")


wings("angel", (235, 230, 255, 255), (130, 90, 220, 255), (150, 110, 230, 255))
wings("demon", (120, 15, 25, 255), (20, 0, 0, 255), (60, 0, 5, 255))
wings("astral", (90, 60, 200, 255), (160, 240, 255, 255), (220, 180, 255, 255))
wings("phoenix", (255, 150, 30, 255), (200, 40, 10, 255), (255, 230, 90, 255))


# ---------- knives: top (v 0..19) = blade finish, bottom (v 20..31) = handle ----------
def knife(name, blade_fn):
    im = Image.new("RGBA", (64, 32))
    px = im.load()
    for y in range(20):
        for x in range(64):
            px[x, y] = blade_fn(x, y)
    for y in range(20, 32):
        for x in range(64):
            n = random.randint(-8, 8)
            px[x, y] = (40 + n, 38 + n, 44 + n, 255)
    im.save(OUT + f"knife_{name}.png")


def steel(x, y):
    v = 185 + random.randint(-12, 12) + int(30 * (1 - abs(y - 9) / 10))
    return (v, v, min(255, v + 8), 255)


def fade(x, y):
    t = x / 63
    cols = [(255, 160, 40), (255, 80, 130), (150, 60, 220)]
    a, b = (cols[0], cols[1]) if t < 0.5 else (cols[1], cols[2])
    k = (t * 2) % 1.0
    c = tuple(int(a[i] + (b[i] - a[i]) * k) for i in range(3))
    n = random.randint(-8, 8)
    return tuple(max(0, min(255, v + n)) for v in c) + (255,)


def crimson(x, y):
    web = ((x * 7 + y * 13) % 11) < 2
    base = (25, 25, 28) if web else (170, 20, 25)
    n = random.randint(-10, 10)
    return tuple(max(0, min(255, v + n)) for v in base) + (255,)


def gold(x, y):
    n = random.randint(-14, 14)
    return (235 + n // 2, 190 + n, 50 + n // 2, 255)


def astral(x, y):
    base = lerp((90, 40, 190, 255), (15, 10, 70, 255), y / 19)
    if random.random() < 0.05:
        return (230, 230, 255, 255)
    n = random.randint(-8, 8)
    return tuple(max(0, min(255, base[i] + n)) for i in range(3)) + (255,)


def frost(x, y):
    n = random.randint(-10, 10)
    t = y / 19
    c = (int(150 + 60 * (1 - t)) + n, int(220 + 30 * (1 - t)) + n, 255)
    return tuple(max(0, min(255, v)) for v in c) + (255,)


knife("steel", steel)
knife("astral", astral)
knife("frost", frost)
knife("fade", fade)
knife("crimson", crimson)
knife("gold", gold)
print("textures written")
