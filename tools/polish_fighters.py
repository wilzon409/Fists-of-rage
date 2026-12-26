#!/usr/bin/env python3
"""v1.4.0 character polish pass — all six fighters.

Rebuilds each GLB from the procedural builders at higher tessellation and
adds definition-accurate detail parts (trim, wraps, cuffs, hair, eyes,
accessories) per FIGHTER_DEFINITIONS.md / production sheets. Still
flat-shaded low-poly, baked poses, no textures — Meshy/Krypto hero renders
remain the quality jump. Proof renders are parsed back from the written
GLB files, never from in-memory parts.
"""
import math, os, shutil, sys
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import build_fighters as bf
import build_fighters_b as bb
from build_fighters import tube, ellipsoid, box, write_glb, render

REPO = "/home/hatch/workspace/fists-of-rage/repo/assets/fighters"
ASSETS = "/home/hatch/workspace/fists-of-rage/assets-fighters"

# ---- higher tessellation wrappers (builders call module-global limb/ball) ----
def limb_hi(parts, pts, radii, color, seg=16, squash=1.0):
    v, f = tube(pts, radii, max(seg, 16), squash); parts.append((v, f, color))
def ball_hi(parts, c, r, color, seg=18, rings=13):
    v, f = ellipsoid(c, r, max(seg, 18), max(rings, 13)); parts.append((v, f, color))
for mod in (bf, bb):
    mod.limb = limb_hi
    mod.ball = ball_hi

# detail helpers (small parts, lower tessellation)
def L(P, pts, radii, color, seg=12, squash=1.0):
    v, f = tube(pts, radii, seg, squash); P.append((v, f, color))
def B(P, c, r, color, seg=14, rings=10):
    v, f = ellipsoid(c, r, seg, rings); P.append((v, f, color))
def BX(P, c, s, color, yaw=0.0, pitch=0.0):
    v, f = box(c, s, yaw=yaw, pitch=pitch); P.append((v, f, color))
def eyes(P, cx, cy, dx, dz, color=(0.05, 0.04, 0.04)):
    for s in (1, -1):
        B(P, (cx + dx, cy, dz * s), (0.014, 0.017, 0.014), color, seg=10, rings=8)
def spikes(P, base, color, n=5, spread=0.07, h=0.09):
    for i in range(n):
        t = (i / (n - 1) - 0.5) if n > 1 else 0
        L(P, [(base[0] + t * spread, base[1], base[2] + t * spread * 0.8),
              (base[0] + t * spread * 1.6 - 0.02, base[1] + h, base[2] + t * spread)],
          [0.026, 0.004], color, seg=8)

DARK = bf.DARK; TEAL = bf.TEAL; TEAL_D = bf.TEAL_D; WHITE = (0.93, 0.94, 0.96)
CRIM = bf.CRIM; CRIM_D = bf.CRIM_D; SILVER = bf.SILVER

def detail_kairo(P):
    eyes(P, 0.22, 1.615, 0.088, 0.034)
    spikes(P, (0.20, 1.71, 0), bf.HAIR_K, n=5, h=0.08)
    # hood rim arc + shoulder pads + chest zipper strip
    L(P, [(-0.06, 1.52, -0.10), (-0.10, 1.44, 0), (-0.06, 1.52, 0.10)], [0.035, 0.04, 0.035], TEAL)
    for s in (1, -1):
        B(P, (0.14, 1.43, 0.185 * s), (0.075, 0.055, 0.06), TEAL_D)          # shoulder pad
        B(P, (0.30, 0.52, 0.20 * s if s > 0 else -0.20), (0.06, 0.07, 0.045), TEAL) if False else None
    L(P, [(0.20, 1.40, 0), (0.13, 1.16, 0)], [0.022, 0.022], TEAL, seg=8)    # zipper
    BX(P, (0.10, 1.05, 0), (0.10, 0.05, 0.20), TEAL_D)                       # belt
    BX(P, (0.16, 1.05, 0), (0.03, 0.035, 0.07), (0.85, 0.65, 0.15))          # buckle
    # knee pads + cargo pockets + glove knuckle studs
    B(P, (0.36, 0.52, 0.13), (0.055, 0.075, 0.075), TEAL_D)
    B(P, (-0.38, 0.55, -0.13), (0.055, 0.075, 0.075), TEAL_D)
    BX(P, (0.16, 0.72, 0.20), (0.10, 0.12, 0.04), (0.13, 0.14, 0.18))
    BX(P, (-0.16, 0.74, -0.20), (0.10, 0.12, 0.04), (0.13, 0.14, 0.18))
    for s in (1, -1):
        for dz in (-0.025, 0.0, 0.025):
            B(P, (0.655, 1.225, 0.05 * s + dz), (0.018, 0.016, 0.014), TEAL, seg=8, rings=6)
    # energy orb inner core + orbit ring
    B(P, (0.74, 1.20, 0), (0.045, 0.045, 0.045), (0.85, 0.96, 1.0))
    ring = [(0.74 + 0.13 * math.cos(a), 1.20 + 0.13 * math.sin(a), 0.02 * math.sin(2 * a))
            for a in [i * math.pi / 6 for i in range(13)]]
    L(P, ring, [0.010] * 13, bf.GLOW_B, seg=8)
    return P

def detail_vexa(P):
    eyes(P, 0.11, 1.595, 0.082, 0.032)
    B(P, (0.03, 1.705, 0), (0.045, 0.04, 0.045), CRIM)                       # hair tie
    # ponytail side strands
    for s in (1, -1):
        L(P, [(0.0, 1.68, 0.035 * s), (-0.30, 1.60, 0.06 * s), (-0.56, 1.36, 0.07 * s), (-0.66, 1.08, 0.06 * s)],
          [0.026, 0.030, 0.022, 0.006], (0.68, 0.70, 0.78), seg=10)
    # top straps + choker + glove cuffs
    for s in (1, -1):
        L(P, [(0.10, 1.44, 0.07 * s), (0.06, 1.52, 0.05 * s)], [0.020, 0.020], CRIM_D, seg=8)
    L(P, [(0.09, 1.50, -0.055), (0.13, 1.50, 0), (0.09, 1.50, 0.055)], [0.018, 0.018, 0.018], DARK, seg=8)
    B(P, (-0.33, 1.345, 0.405), (0.045, 0.045, 0.045), CRIM)
    B(P, (0.37, 1.395, -0.155), (0.045, 0.045, 0.045), CRIM)
    # thigh band + knee stripe + shoe toe caps
    L(P, [(0.01, 0.78, 0.07), (0.02, 0.72, 0.075)], [0.082, 0.078], CRIM)
    BX(P, (0.19, 0.05, 0.08), (0.06, 0.07, 0.105), CRIM)
    BX(P, (0.99, 1.50, -0.03), (0.06, 0.07, 0.105), CRIM, pitch=-0.5)
    # sash knot
    B(P, (-0.06, 1.03, 0), (0.05, 0.045, 0.07), CRIM)
    return P

def detail_bram(P):
    eyes(P, 0.32, 1.685, 0.098, 0.038)
    # brow ridge + bigger layered beard + moustache
    BX(P, (0.415, 1.72, 0), (0.04, 0.03, 0.13), bb.BEARD)
    B(P, (0.40, 1.44, 0), (0.09, 0.11, 0.105), bb.BEARD)
    B(P, (0.44, 1.585, 0), (0.045, 0.028, 0.075), bb.BEARD)
    # trap muscles + singlet straps/trim + belt
    for s in (1, -1):
        B(P, (0.16, 1.52, 0.13 * s), (0.10, 0.07, 0.09), bb.SKIN_B)
        L(P, [(0.24, 1.52, 0.15 * s), (0.34, 1.34, 0.10 * s)], [0.045, 0.05], bb.OLIVE_D)
    L(P, [(0.40, 1.30, -0.14), (0.43, 1.26, 0), (0.40, 1.30, 0.14)], [0.028, 0.028, 0.028], bb.TAPE, seg=8)
    BX(P, (0.10, 1.00, 0), (0.16, 0.07, 0.34), (0.08, 0.08, 0.07))
    BX(P, (0.20, 1.00, 0), (0.04, 0.05, 0.11), (0.75, 0.60, 0.20))
    # tape wrap bands on forearms + finger segments
    for s in (1, -1):
        for t in (0.25, 0.55, 0.85):
            c = (0.44 + 0.22 * t, 1.22 - 0.18 * t, (0.30 - 0.06 * t) * s)
            B(P, c, (0.082, 0.082, 0.082), (0.70, 0.67, 0.60), seg=12, rings=9)
        for dz in (-0.04, -0.013, 0.013, 0.04):
            L(P, [(0.78, 0.99, 0.22 * s + dz), (0.86, 0.94, 0.22 * s + dz * 1.2)],
              [0.020, 0.015], bb.SKIN_B, seg=8)
    # knee tape + boot soles/laces
    B(P, (0.34, 0.50, 0.24), (0.09, 0.09, 0.09), bb.TAPE)
    B(P, (-0.34, 0.52, -0.24), (0.09, 0.09, 0.09), bb.TAPE)
    for c, yaw in [((0.42, 0.02, 0.26), 0.1), ((-0.54, 0.02, -0.26), 0.6)]:
        BX(P, c, (0.34, 0.035, 0.16), (0.16, 0.13, 0.10), yaw=yaw)
    return P

def detail_sola(P):
    eyes(P, 0.30, 1.575, 0.080, 0.031)
    spikes(P, (0.28, 1.66, 0), bb.HAIR_S, n=6, spread=0.09, h=0.075)
    # jacket collar + zipper + sleeve stripes
    L(P, [(0.16, 1.46, -0.09), (0.24, 1.48, 0), (0.16, 1.46, 0.09)], [0.035, 0.04, 0.035], bb.YEL_D)
    L(P, [(0.30, 1.40, -0.02), (0.24, 1.18, -0.02)], [0.018, 0.018], WHITE, seg=8)
    L(P, [(0.42, 1.355, -0.145), (0.62, 1.335, -0.12)], [0.052, 0.047], WHITE)
    L(P, [(0.16, 1.28, 0.215), (0.22, 1.12, 0.21)], [0.052, 0.046], WHITE)
    # shorts trim + waistband
    L(P, [(0.16, 0.72, 0.10), (0.20, 0.67, 0.10)], [0.088, 0.084], WHITE)
    L(P, [(-0.16, 0.78, -0.105), (-0.20, 0.73, -0.105)], [0.084, 0.080], WHITE)
    BX(P, (0.08, 0.95, 0), (0.10, 0.045, 0.19), bb.NAVY)
    # wrap bands on shins/fists + shoe soles
    for t in (0.3, 0.65):
        B(P, (0.395, 0.34 - 0.20 * t, 0.117), (0.052, 0.04, 0.052), bb.YEL, seg=12, rings=9)
    BX(P, (0.47, 0.015, 0.12), (0.27, 0.03, 0.11), bb.YEL)
    BX(P, (-0.76, 0.17, -0.12), (0.27, 0.03, 0.11), bb.YEL, pitch=0.6)
    # extra dash streaks
    for (x, y, z) in [(-0.48, 1.38, -0.06), (-0.80, 0.82, 0.05)]:
        L(P, [(x, y, z), (x + 0.34, y, z)], [0.013, 0.004], bb.GLOW_Y, seg=8)
    return P

def detail_nyx(P):
    # hood rim (violet) + clasp + mask stripes (eyes already glow in base)
    L(P, [(0.34, 1.28, -0.08), (0.40, 1.16, 0), (0.34, 1.28, 0.08)], [0.030, 0.034, 0.030], bb.VIO)
    B(P, (0.30, 0.96, 0), (0.035, 0.035, 0.035), bb.GLOW_V, seg=12, rings=9)
    for dy in (-0.035, 0.0, 0.035):
        L(P, [(0.375, 1.08 + dy, -0.045), (0.385, 1.08 + dy, 0.045)], [0.010, 0.010], bb.VIO, seg=8)
    # cloak edge trim + shoulder mantle
    L(P, [(0.10, 1.08, -0.13), (-0.18, 0.88, -0.16), (-0.46, 0.56, -0.15), (-0.58, 0.26, -0.10)],
      [0.026, 0.030, 0.030, 0.022], bb.VIO)
    L(P, [(0.10, 1.08, 0.13), (-0.18, 0.88, 0.16), (-0.46, 0.56, 0.15), (-0.58, 0.26, 0.10)],
      [0.026, 0.030, 0.030, 0.022], bb.VIO)
    B(P, (0.16, 1.02, 0), (0.13, 0.08, 0.20), bb.CLOAK)
    # belt pouches + boot cuffs + glove claws
    BX(P, (0.06, 0.72, 0.14), (0.09, 0.11, 0.05), bb.VIO_D)
    BX(P, (0.06, 0.72, -0.14), (0.09, 0.11, 0.05), bb.VIO_D)
    B(P, (0.42, 0.14, 0.17), (0.055, 0.05, 0.055), bb.VIO)
    B(P, (-0.52, 0.14, -0.16), (0.055, 0.05, 0.055), bb.VIO)
    for dz in (-0.03, 0.0, 0.03):
        L(P, [(0.72, 0.58, -0.15 + dz), (0.80, 0.54, -0.15 + dz * 1.3)], [0.013, 0.004], SILVER, seg=8)
    return P

def detail_orin(P):
    eyes(P, 0.16, 1.635, 0.082, 0.032)
    spikes(P, (0.14, 1.72, 0), bb.HAIR_O, n=5, spread=0.08, h=0.07)
    # gi sleeve cuffs (green) + collar band + sash knot
    B(P, (0.28, 1.33, 0.235), (0.062, 0.062, 0.062), bb.GREEN)
    B(P, (-0.08, 1.31, -0.255), (0.062, 0.062, 0.062), bb.GREEN)
    L(P, [(0.14, 1.50, -0.08), (0.20, 1.52, 0), (0.14, 1.50, 0.08)], [0.028, 0.032, 0.028], bb.GREEN)
    B(P, (0.16, 1.08, 0.02), (0.05, 0.045, 0.06), bb.GREEN_D)
    # trouser cuffs + ankle wrap bands + toe detail
    B(P, (0.03, 0.24, 0.09), (0.068, 0.05, 0.068), bb.TROU)
    B(P, (-0.62, 1.19, -0.42), (0.066, 0.05, 0.066), bb.TROU)
    for dz in (-0.03, 0.0, 0.03):
        B(P, (0.21, 0.035, 0.09 + dz), (0.03, 0.025, 0.016), bb.SKIN_O, seg=10, rings=8)
    # hand-wrap bands
    B(P, (0.42, 1.45, 0.18), (0.052, 0.052, 0.052), bb.GREEN_D)
    B(P, (-0.24, 1.43, -0.20), (0.052, 0.052, 0.052), bb.GREEN_D)
    return P

BUILD = {
    "kairo": (bf.build_kairo, detail_kairo),
    "vexa": (bf.build_vexa, detail_vexa),
    "bram": (bb.build_bram, detail_bram),
    "sola": (bb.build_sola, detail_sola),
    "nyx": (bb.build_nyx, detail_nyx),
    "orin": (bb.build_orin, detail_orin),
}
ORDER = ["kairo", "vexa", "bram", "sola", "nyx", "orin"]

def ground(parts):
    allv = np.vstack([p[0] for p in parts])
    shift = np.array([-(allv[:, 0].min() + allv[:, 0].max()) / 2, -allv[:, 1].min(),
                      -(allv[:, 2].min() + allv[:, 2].max()) / 2])
    return [(v + shift, f, c) for v, f, c in parts]

if __name__ == "__main__":
    for name in ORDER:
        build_fn, detail_fn = BUILD[name]
        parts = ground(detail_fn(build_fn()))
        path = f"{REPO}/{name}.glb"
        size, tris = write_glb(parts, path, name)
        assert tris <= 15000, (name, tris)
        shutil.copy(path, f"{ASSETS}/{name}.glb")
        ta = bb.turnaround_from_glb(path, name)   # renders from GLB file; writes to ASSETS
        shutil.copy(ta, f"{REPO}/{name}-model-turnaround.png")
        print(name, "bytes", size, "tris", tris, "parts", len(parts), "turnaround", ta)
    # six-fighter lineup from GLB files
    imgs = []
    for name in ORDER:
        parts = bb.read_glb_parts(f"{REPO}/{name}.glb")
        p = f"/tmp/lineup_{name}.png"
        render([(parts, (0, 0, 0))], p, W=420, H=720, yaw=0.35, pitch=0.14,
               labels=[(name.upper(), 18)])
        imgs.append(Image.open(p))
    sheet = Image.new("RGB", (420 * 6, 720), (24, 26, 34))
    for i, im in enumerate(imgs):
        sheet.paste(im, (420 * i, 0))
    out = f"{ASSETS}/six-fighter-lineup-proof.png"
    sheet.save(out)
    shutil.copy(out, f"{REPO}/six-fighter-lineup-proof.png")
    print("lineup", out, os.path.getsize(out))
