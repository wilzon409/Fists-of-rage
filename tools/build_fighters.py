#!/usr/bin/env python3
"""Procedural original fighters KAIRO + VEXA: GLB export + offscreen proof renders.
Dependency-free beyond numpy/PIL. Models are articulated part assemblies posed in
action stances, flat-shaded material colors (matching the Android app renderer)."""
import json, math, struct
import numpy as np
from PIL import Image, ImageDraw

OUT = "/home/hatch/workspace/goals/vr-game-production-space/fighter-production"

# ---------- geometry helpers: each part = (verts Nx3, faces Mx3, rgb) ----------
def ellipsoid(c, r, seg=18, rings=13):
    c = np.array(c, float); r = np.array(r, float)
    vs, fs = [], []
    for i in range(rings + 1):
        phi = math.pi * i / rings
        for j in range(seg):
            th = 2 * math.pi * j / seg
            vs.append(c + r * [math.sin(phi) * math.cos(th), math.cos(phi), math.sin(phi) * math.sin(th)])
    for i in range(rings):
        for j in range(seg):
            a = i * seg + j; b = i * seg + (j + 1) % seg; d = a + seg; e = b + seg
            fs += [(a, d, b), (b, d, e)]
    return np.array(vs), np.array(fs)

def tube(points, radii, seg=14, squash=1.0):
    """Tapered tube through joint points (limbs, ponytail, torso)."""
    pts = [np.array(p, float) for p in points]
    vs, fs = [], []
    for i, p in enumerate(pts):
        if i == 0: d = pts[1] - pts[0]
        elif i == len(pts) - 1: d = pts[-1] - pts[-2]
        else: d = pts[i + 1] - pts[i - 1]
        d = d / np.linalg.norm(d)
        ref = np.array([0, 0, 1.0]) if abs(d[2]) < 0.9 else np.array([1.0, 0, 0])
        u = np.cross(d, ref); u /= np.linalg.norm(u)
        v = np.cross(d, u)
        for j in range(seg):
            th = 2 * math.pi * j / seg
            vs.append(p + radii[i] * (math.cos(th) * u + squash * math.sin(th) * v))
    for i in range(len(pts) - 1):
        for j in range(seg):
            a = i * seg + j; b = i * seg + (j + 1) % seg; d2 = a + seg; e = b + seg
            fs += [(a, d2, b), (b, d2, e)]
    # end caps
    for end, flip in ((0, True), (len(pts) - 1, False)):
        ci = len(vs); vs.append(pts[end])
        base = end * seg
        for j in range(seg):
            a = base + j; b = base + (j + 1) % seg
            fs.append((ci, a, b) if flip else (ci, b, a))
    return np.array(vs), np.array(fs)

def box(c, s, yaw=0.0, pitch=0.0):
    c = np.array(c, float); hx, hy, hz = np.array(s, float) / 2
    vs = np.array([[x, y, z] for x in (-hx, hx) for y in (-hy, hy) for z in (-hz, hz)])
    cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rx = np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]])
    vs = vs @ (Ry @ Rx).T + c
    fs = [(0,1,3),(0,3,2),(4,6,7),(4,7,5),(0,4,5),(0,5,1),(2,3,7),(2,7,6),(0,2,6),(0,6,4),(1,5,7),(1,7,3)]
    return vs, np.array(fs)

SKIN=(0.85,0.62,0.47); SKIN2=(0.90,0.68,0.54); DARK=(0.07,0.08,0.10)
TEAL=(0.02,0.55,0.58); TEAL_D=(0.02,0.32,0.36); HAIR_K=(0.16,0.10,0.07)
CRIM=(0.62,0.05,0.13); CRIM_D=(0.40,0.03,0.09); SILVER=(0.78,0.80,0.86)
WHITE=(0.92,0.93,0.95); GLOW_B=(0.25,0.75,1.0); GLOW_R=(1.0,0.30,0.35)

def limb(parts, pts, radii, color, seg=14, squash=1.0):
    v, f = tube(pts, radii, seg, squash); parts.append((v, f, color))

def ball(parts, c, r, color, seg=18, rings=13):
    v, f = ellipsoid(c, r, seg, rings); parts.append((v, f, color))

# ---------- KAIRO: energy-projectile stance, facing +X ----------
def build_kairo():
    P = []
    # legs: front leg bent forward, back leg extended (black cargo pants)
    limb(P, [(-0.02,0.92,0.10),(0.30,0.52,0.13),(0.34,0.10,0.14)], [0.105,0.085,0.055], DARK)   # front thigh+shin
    limb(P, [(-0.04,0.92,-0.10),(-0.34,0.55,-0.13),(-0.58,0.10,-0.15)], [0.105,0.080,0.055], DARK) # back leg
    # teal straps on thighs
    limb(P, [(0.18,0.68,0.12),(0.23,0.61,0.125)], [0.100,0.094], TEAL)
    limb(P, [(-0.24,0.70,-0.12),(-0.29,0.64,-0.125)], [0.097,0.090], TEAL)
    # shoes (dark + teal sole)
    for c, yaw in [((0.40,0.045,0.14),0.0), ((-0.62,0.045,-0.15),0.5)]:
        v,f = box(c,(0.27,0.09,0.11),yaw=yaw); P.append((v,f,(0.10,0.11,0.13)))
        v,f = box((c[0],0.015,c[2]),(0.28,0.03,0.12),yaw=yaw); P.append((v,f,TEAL))
    # pelvis + torso: sleeveless hooded top, teal/black, leaning forward
    limb(P, [(-0.03,0.88,0),(0.02,1.06,0)], [0.145,0.135], DARK, squash=0.72)
    limb(P, [(0.02,1.06,0),(0.08,1.22,0)], [0.135,0.155], TEAL, squash=0.72)
    limb(P, [(0.08,1.22,0),(0.16,1.42,0)], [0.155,0.150], DARK, squash=0.72)
    ball(P, (-0.02,1.44,0), (0.085,0.075,0.115), TEAL_D)  # hood behind neck
    # arms thrust forward together (energy pose), skin + wraps + gloves
    for s in (1,-1):
        limb(P, [(0.15,1.40,0.17*s),(0.34,1.24,0.15*s)], [0.068,0.055], SKIN)          # upper arm
        limb(P, [(0.34,1.24,0.15*s),(0.55,1.20,0.07*s)], [0.052,0.045], SKIN)          # forearm
        limb(P, [(0.42,1.225,0.115*s),(0.52,1.205,0.08*s)], [0.056,0.052], DARK)       # forearm wrap
        ball(P, (0.60,1.20,0.05*s), (0.065,0.045,0.045), DARK)                          # glove/hand
    # head + hair
    ball(P, (0.22,1.60,0), (0.095,0.115,0.088), SKIN)
    ball(P, (0.20,1.665,-0.005), (0.102,0.085,0.095), HAIR_K)                            # hair mass
    ball(P, (0.27,1.63,0), (0.055,0.05,0.085), HAIR_K)                                   # fringe
    # energy orb between hands
    ball(P, (0.74,1.20,0), (0.085,0.085,0.085), GLOW_B, seg=16, rings=12)
    return P

# ---------- VEXA: high spinning-kick pose, facing +X ----------
def build_vexa():
    P = []
    # standing leg (black leggings, crimson panel stripe via overlay tube)
    limb(P, [(0.0,0.94,0.07),(0.03,0.52,0.08),(0.02,0.10,0.08)], [0.095,0.068,0.045], DARK)
    limb(P, [(0.02,0.60,0.115),(0.02,0.16,0.115)], [0.055,0.038], CRIM)
    # kicking leg raised high forward
    limb(P, [(0.0,0.96,-0.07),(0.42,1.28,-0.05),(0.80,1.52,-0.03)], [0.095,0.070,0.045], DARK)
    limb(P, [(0.44,1.30,-0.005),(0.78,1.51,0.005)], [0.058,0.040], CRIM)
    # shoes white/crimson
    v,f = box((0.07,0.045,0.08),(0.26,0.09,0.10)); P.append((v,f,WHITE))
    v,f = box((0.07,0.015,0.08),(0.27,0.03,0.11)); P.append((v,f,CRIM))
    v,f = box((0.88,1.56,-0.03),(0.26,0.09,0.10),pitch=-0.5); P.append((v,f,WHITE))
    # pelvis + torso twisting, crimson top, exposed midriff
    limb(P, [(-0.01,0.90,0),(0.0,1.04,0)], [0.135,0.115], DARK, squash=0.74)
    limb(P, [(0.0,1.04,0),(0.03,1.18,0)], [0.108,0.112], SKIN2, squash=0.70)            # midriff
    limb(P, [(0.03,1.18,0),(0.05,1.28,0)], [0.125,0.138], CRIM_D, squash=0.72)
    limb(P, [(0.05,1.28,0),(0.07,1.44,0)], [0.138,0.115], CRIM, squash=0.72)
    # sash ribbons
    limb(P, [(-0.05,1.02,0.10),(-0.22,0.78,0.16),(-0.30,0.55,0.13)], [0.035,0.030,0.012], CRIM, seg=8)
    limb(P, [(-0.05,1.02,-0.10),(-0.26,0.84,-0.15),(-0.38,0.66,-0.10)], [0.035,0.028,0.012], CRIM_D, seg=8)
    # arms: one extended back for balance, one guarding
    limb(P, [(0.06,1.42,0.15),(-0.16,1.30,0.30),(-0.34,1.34,0.42)], [0.052,0.044,0.038], SKIN2)
    limb(P, [(0.06,1.42,-0.15),(0.26,1.28,-0.24),(0.38,1.38,-0.16)], [0.052,0.044,0.038], SKIN2)
    ball(P, (-0.38,1.35,0.44), (0.055,0.04,0.04), DARK)
    ball(P, (0.41,1.40,-0.15), (0.055,0.04,0.04), DARK)
    # head + silver ponytail flowing back
    ball(P, (0.11,1.58,0), (0.088,0.108,0.082), SKIN2)
    ball(P, (0.09,1.645,0), (0.094,0.080,0.088), SILVER)
    limb(P, [(0.02,1.70,0),(-0.28,1.66,0.03),(-0.55,1.42,0.05),(-0.68,1.10,0.04)],
         [0.055,0.062,0.048,0.016], SILVER, seg=12)
    # kick energy arc hint: small glow spheres along foot path
    for t in range(5):
        a = 0.5 + t * 0.16
        ball(P, (0.88*math.cos(a-0.9), 0.96+0.62*math.sin(a), -0.03), (0.030,0.030,0.030), GLOW_R, seg=10, rings=8)
    return P

# ---------- GLB writer (flat-shaded, material colors) ----------
def write_glb(parts, path, name):
    mats, mat_idx = [], {}
    for _,_,c in parts:
        if c not in mat_idx:
            mat_idx[c] = len(mats)
            mats.append({"name": f"mat{len(mats)}", "pbrMetallicRoughness":
                {"baseColorFactor": [c[0],c[1],c[2],1.0], "metallicFactor": 0.0, "roughnessFactor": 0.85},
                "doubleSided": True})
    binbuf = bytearray(); views, accessors, meshes, nodes = [], [], [], []
    def add_view(data, target=None):
        off = len(binbuf); binbuf.extend(data)
        while len(binbuf) % 4: binbuf.append(0)
        v = {"buffer": 0, "byteOffset": off, "byteLength": len(data)}
        if target: v["target"] = target
        views.append(v); return len(views) - 1
    total_tris = 0
    for i, (verts, faces, color) in enumerate(parts):
        tri = verts[faces]                                   # Mx3x3
        n = np.cross(tri[:,1]-tri[:,0], tri[:,2]-tri[:,0])
        ln = np.linalg.norm(n, axis=1, keepdims=True); ln[ln==0] = 1
        n = (n / ln).astype(np.float32)
        pos = tri.reshape(-1,3).astype(np.float32)
        nor = np.repeat(n, 3, axis=0)
        idx = np.arange(len(pos), dtype=np.uint32)
        pv = add_view(pos.tobytes(), 34962); nv = add_view(nor.tobytes(), 34962); iv = add_view(idx.tobytes(), 34963)
        accessors.append({"bufferView": pv, "componentType": 5126, "count": len(pos), "type": "VEC3",
                          "min": pos.min(0).tolist(), "max": pos.max(0).tolist()})
        accessors.append({"bufferView": nv, "componentType": 5126, "count": len(nor), "type": "VEC3"})
        accessors.append({"bufferView": iv, "componentType": 5125, "count": len(idx), "type": "SCALAR"})
        base = len(accessors) - 3
        meshes.append({"name": f"part{i}", "primitives": [{"attributes": {"POSITION": base, "NORMAL": base+1},
                        "indices": base+2, "material": mat_idx[color]}]})
        nodes.append({"name": f"part{i}", "mesh": i})
        total_tris += len(faces)
    gltf = {"asset": {"version": "2.0", "generator": "fighter-production procedural builder"},
            "scene": 0, "scenes": [{"nodes": list(range(len(nodes)))}], "nodes": nodes,
            "meshes": meshes, "materials": mats, "accessors": accessors, "bufferViews": views,
            "buffers": [{"byteLength": len(binbuf)}]}
    js = json.dumps(gltf).encode()
    while len(js) % 4: js += b" "
    while len(binbuf) % 4: binbuf.append(0)
    glb = struct.pack("<III", 0x46546C67, 2, 12 + 8 + len(js) + 8 + len(binbuf))
    glb += struct.pack("<II", len(js), 0x4E4F534A) + js
    glb += struct.pack("<II", len(binbuf), 0x004E4942) + bytes(binbuf)
    open(path, "wb").write(glb)
    return len(glb), total_tris

# ---------- offscreen renderer (painter + lambert, supersampled) ----------
def render(scene, path, W=900, H=1100, yaw=0.6, pitch=0.18, bg=(24,26,34), slab=False, labels=None):
    """scene: list of (parts, offset) ; parts as above."""
    tris = []
    for parts, off in scene:
        for verts, faces, color in parts:
            tris.append((verts + np.array(off), faces, color))
    if slab:
        v,f = box((0,-0.06,0),(2.6,0.12,1.5)); tris.append((v,f,(0.16,0.17,0.20)))
        for ex,ez,sx,sz in [(0,0.75,2.62,0.035),(0,-0.75,2.62,0.035),(1.30,0,0.035,1.52),(-1.30,0,0.035,1.52)]:
            v,f = box((ex,0.002,ez),(sx,0.014,sz)); tris.append((v,f,(0.10,0.65,0.90)))
    allv = np.vstack([t[0] for t in tris])
    ctr = (allv.min(0) + allv.max(0)) / 2; span = max((allv.max(0)-allv.min(0)).max(), 0.1)
    cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    Ry = np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]]); Rx = np.array([[1,0,0],[0,cp,-sp],[0,sp,cp]])
    R = Rx @ Ry
    light = np.array([0.5,0.8,0.6]); light /= np.linalg.norm(light)
    SS = 2
    img = Image.new("RGB", (W*SS, H*SS), bg)
    scale = min(W, H) * SS * 0.92 / span
    frame = np.zeros((H*SS, W*SS, 3), np.uint8); frame[:] = bg
    zbuf = np.full((H*SS, W*SS), -1e9)
    for verts, faces, color in tris:
        vv = (verts - ctr) @ R.T
        tri = vv[faces]
        n = np.cross(tri[:,1]-tri[:,0], tri[:,2]-tri[:,0])
        ln = np.linalg.norm(n, axis=1, keepdims=True); ln[ln==0] = 1; n = n/ln
        shade = 0.38 + 0.62*np.clip(np.abs(n @ light), 0, 1)
        px = W*SS/2 + tri[:,:,0]*scale; py = H*SS/2 - tri[:,:,1]*scale; pz = tri[:,:,2]
        cols = (np.array(color)[None,:] * shade[:,None] * 255).clip(0,255).astype(np.uint8)
        for k in range(len(faces)):
            x0,x1 = int(max(0,px[k].min())), int(min(W*SS-1,px[k].max()))
            y0,y1 = int(max(0,py[k].min())), int(min(H*SS-1,py[k].max()))
            if x1<x0 or y1<y0: continue
            xs, ys = np.meshgrid(np.arange(x0,x1+1), np.arange(y0,y1+1))
            (ax,ay),(bx,by),(cx,cy) = [(px[k,i],py[k,i]) for i in range(3)]
            den = (by-cy)*(ax-cx)+(cx-bx)*(ay-cy)
            if abs(den) < 1e-9: continue
            w0 = ((by-cy)*(xs-cx)+(cx-bx)*(ys-cy))/den
            w1 = ((cy-ay)*(xs-cx)+(ax-cx)*(ys-cy))/den
            w2 = 1-w0-w1
            inside = (w0>=-0.001)&(w1>=-0.001)&(w2>=-0.001)
            if not inside.any(): continue
            z = w0*pz[k,0]+w1*pz[k,1]+w2*pz[k,2]
            sub_z = zbuf[y0:y1+1, x0:x1+1]
            upd = inside & (z > sub_z)
            if not upd.any(): continue
            sub_z[upd] = z[upd]
            frame[y0:y1+1, x0:x1+1][upd] = cols[k]
    img = Image.fromarray(frame)
    img = img.resize((W,H), Image.LANCZOS)
    if labels:
        dr = ImageDraw.Draw(img)
        for txt, x in labels:
            dr.text((x, H-34), txt, fill=(220,225,235))
    img.save(path)
    return path

def turnaround(parts, name):
    views = [("FRONT", 0.0), ("THREE-QUARTER", 0.7), ("SIDE", math.pi/2), ("BACK", math.pi)]
    imgs = []
    for label, yaw in views:
        p = f"/tmp/{name}_{label}.png"
        render([(parts,(0,0,0))], p, W=520, H=760, yaw=yaw, pitch=0.10, labels=[(label, 18)])
        imgs.append(Image.open(p))
    sheet = Image.new("RGB", (520*4, 760), (24,26,34))
    for i, im in enumerate(imgs): sheet.paste(im, (520*i, 0))
    out = f"{OUT}/{name}-model-turnaround.png"; sheet.save(out); return out

if __name__ == "__main__":
    kairo, vexa = build_kairo(), build_vexa()
    for parts, name in ((kairo,"kairo"), (vexa,"vexa")):
        size, tris = write_glb(parts, f"{OUT}/{name}.glb", name)
        print(name, "glb bytes", size, "tris", tris, "parts", len(parts))
        print(" turnaround:", turnaround(parts, name))
    # versus proof: both on slab, app-style framing
    vexa_m = [(v*np.array([-1.0,1,1]), f[:,::-1], c) for v,f,c in vexa]
    render([(kairo,(-0.62,0,0.05)), (vexa_m,(0.62,0,-0.05))],
           f"{OUT}/versus-model-proof.png", W=1200, H=900, yaw=0.35, pitch=0.30, slab=True,
           labels=[("KAIRO vs VEXA - actual GLB models, offscreen render (not AI)", 18)])
    print("versus done")
