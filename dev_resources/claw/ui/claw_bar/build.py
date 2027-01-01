"""Claw XP bar at true game size (1x). Run: python build.py

Layout (234x24 canvas): round 24px socket on the left holding werewolf_hand.png
clipped 1:1 to the socket interior; 15px-tall bar body at y=4..18; 201x5 track
at x=26..226, y=9..13 (same offsets ExpBar uses, frame origin moved up 4px).
"""
from pathlib import Path

from PIL import Image

HERE = Path(__file__).parent
HAND = HERE.parent / "werewolf_hand.png"

W, H = 234, 24
BAR_TOP, BAR_BOTTOM = 4, 18
TRACK = (26, 9, 226, 13)
SOCKET_C, SOCKET_R = 11.5, 12.0

# Vanilla inventory GUI ramp; outline is dark gray instead of pure black.
OUTLINE = (0x37, 0x37, 0x37, 255)
SHADOW = (0x55, 0x55, 0x55, 255)
FACE = (0xC6, 0xC6, 0xC6, 255)
LIGHT = (0xFF, 0xFF, 0xFF, 255)
RECESS = (0x8B, 0x8B, 0x8B, 255)
SCRATCH = (0x44, 0x27, 0x1E, 255)
SCRATCH_LIGHT = (0x63, 0x3B, 0x2A, 255)

img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
px = img.load()


def rect(x0, y0, x1, y1, color):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = color


def bevel_box(x0, y0, x1, y1, top_left, bottom_right, fill):
    """1px outline, then a 1px bevel, then fill (raised or recessed)."""
    rect(x0, y0, x1, y1, OUTLINE)
    rect(x0 + 1, y0 + 1, x1 - 1, y1 - 1, fill)
    rect(x0 + 1, y0 + 1, x1 - 1, y0 + 1, top_left)
    rect(x0 + 1, y0 + 1, x0 + 1, y1 - 1, top_left)
    rect(x0 + 1, y1 - 1, x1 - 1, y1 - 1, bottom_right)
    rect(x1 - 1, y0 + 1, x1 - 1, y1 - 1, bottom_right)


# Bar body (raised) and track (recessed, like an inventory slot).
bevel_box(12, BAR_TOP, W - 1, BAR_BOTTOM, LIGHT, SHADOW, FACE)
px[12, BAR_TOP] = px[W - 1, BAR_TOP] = (0, 0, 0, 0)
px[12, BAR_BOTTOM] = px[W - 1, BAR_BOTTOM] = (0, 0, 0, 0)
tx0, ty0, tx1, ty1 = TRACK
rect(tx0 - 1, ty0 - 1, tx1 + 1, ty1 + 1, OUTLINE)
rect(tx0, ty0, tx1, ty1, RECESS)
rect(tx0 - 1, ty1 + 1, tx1 + 1, ty1 + 1, LIGHT)
rect(tx1 + 1, ty0 - 1, tx1 + 1, ty1 + 1, LIGHT)

# Two claw scratches on the right end cap, past the track.
for sx in (229, 231):
    for k in range(9):
        x, y = sx - k // 4, BAR_TOP + 3 + k
        px[x, y] = SCRATCH_LIGHT if k in (0, 8) else SCRATCH


# Socket: ring outline, recessed bevel (dark top-left, light bottom-right).
def dist(x, y):
    return ((x - SOCKET_C) ** 2 + (y - SOCKET_C) ** 2) ** 0.5


inside = set()
for y in range(H):
    for x in range(24):
        d = dist(x, y)
        if d > SOCKET_R:
            continue
        if d > SOCKET_R - 1.2:
            px[x, y] = OUTLINE
        elif d > SOCKET_R - 2.3:
            px[x, y] = FACE
        elif d > SOCKET_R - 3.3:
            px[x, y] = SHADOW if x + y < 23 else LIGHT
        else:
            px[x, y] = RECESS
            inside.add((x, y))

# Clipping mask: the hand only keeps pixels that land inside the socket interior.
hand = Image.open(HAND).convert("RGBA")
for y in range(hand.height):
    for x in range(hand.width):
        c = hand.getpixel((x, y))
        if c[3] and (x, y) in inside:
            px[x, y] = c

img.save(HERE / "claw_bar_1x.png")
img.resize((W * 6, H * 6), Image.NEAREST).save(HERE / "claw_bar_6x.png")
img.crop((0, 0, 40, 24)).resize((40 * 16, 24 * 16), Image.NEAREST).save(HERE / "claw_socket_16x.png")
print("ok", len(inside), "interior px")
