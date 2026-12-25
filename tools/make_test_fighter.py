#!/usr/bin/env python3
"""Generate an original low-poly boxy fighter as a GLB, to test import/render.
Multiple boxes as separate nodes with translations (exercises node transforms),
each its own mesh+material colour. No third-party assets."""
import json, struct, sys

# box centred at origin with half extents; 24 verts, 36 indices
def box(hx, hy, hz):
    faces = [
        # (normal axis sign, 4 corners CCW seen from outside)
        [( hx,-hy, hz),( hx, hy, hz),( hx, hy,-hz),( hx,-hy,-hz)],  # +x
        [(-hx,-hy,-hz),(-hx, hy,-hz),(-hx, hy, hz),(-hx,-hy, hz)],  # -x
        [(-hx, hy, hz),( hx, hy, hz),( hx, hy,-hz),(-hx, hy,-hz)],  # +y
        [(-hx,-hy,-hz),( hx,-hy,-hz),( hx,-hy, hz),(-hx,-hy, hz)],  # -y
        [(-hx,-hy, hz),( hx,-hy, hz),( hx, hy, hz),(-hx, hy, hz)],  # +z front
        [( hx,-hy,-hz),(-hx,-hy,-hz),(-hx, hy,-hz),( hx, hy,-hz)],  # -z
    ]
    verts, idx = [], []
    for f in faces:
        base = len(verts)
        verts.extend(f)
        idx.extend([base, base+1, base+2, base, base+2, base+3])
    return verts, idx

# name, half-extents, translation, colour (linear-ish rgb 0..1)
PARTS = [
    ("legL",  (0.09,0.42,0.11), (-0.14,0.42,0.0),  (0.13,0.13,0.23)),
    ("legR",  (0.09,0.42,0.11), ( 0.14,0.42,0.0),  (0.13,0.13,0.23)),
    ("shoeL", (0.10,0.05,0.17), (-0.14,0.05,0.05), (1.00,0.55,0.26)),
    ("shoeR", (0.10,0.05,0.17), ( 0.14,0.05,0.05), (1.00,0.55,0.26)),
    ("torso", (0.26,0.34,0.15), (0.0,1.18,0.0),    (0.05,0.49,0.48)),
    ("belt",  (0.27,0.06,0.16), (0.0,0.88,0.0),    (1.00,0.55,0.26)),
    ("armL",  (0.08,0.34,0.09), (-0.38,1.16,0.02), (0.79,0.54,0.37)),
    ("armR",  (0.08,0.34,0.09), ( 0.38,1.16,0.02), (0.79,0.54,0.37)),
    ("gloveL",(0.10,0.10,0.10), (-0.38,0.78,0.06), (1.00,0.55,0.26)),
    ("gloveR",(0.10,0.10,0.10), ( 0.38,0.78,0.06), (1.00,0.55,0.26)),
    ("head",  (0.16,0.18,0.15), (0.0,1.72,0.0),    (0.79,0.54,0.37)),
    ("hair",  (0.17,0.07,0.16), (0.0,1.90,-0.01),  (0.11,0.11,0.18)),
    ("band",  (0.175,0.04,0.165),(0.0,1.80,0.0),   (1.00,0.55,0.26)),
]

bin_chunks = bytearray()
buffer_views, accessors, meshes, materials, nodes = [], [], [], [], []

def add_view(data, target):
    while len(bin_chunks) % 4:
        bin_chunks.append(0)
    off = len(bin_chunks)
    bin_chunks.extend(data)
    buffer_views.append({"buffer":0,"byteOffset":off,"byteLength":len(data),"target":target})
    return len(buffer_views)-1

for name, half, trans, col in PARTS:
    verts, idx = box(*half)
    pos_data = b"".join(struct.pack("<fff", *v) for v in verts)
    idx_data = b"".join(struct.pack("<H", i) for i in idx)
    pv = add_view(pos_data, 34962)
    iv = add_view(idx_data, 34963)
    mins = [min(v[a] for v in verts) for a in range(3)]
    maxs = [max(v[a] for v in verts) for a in range(3)]
    accessors.append({"bufferView":pv,"componentType":5126,"count":len(verts),
                      "type":"VEC3","min":mins,"max":maxs})
    accessors.append({"bufferView":iv,"componentType":5123,"count":len(idx),"type":"SCALAR"})
    materials.append({"name":name,"pbrMetallicRoughness":
                      {"baseColorFactor":[col[0],col[1],col[2],1.0],
                       "metallicFactor":0.0,"roughnessFactor":0.9}})
    meshes.append({"name":name,"primitives":[
        {"attributes":{"POSITION":len(accessors)-2},"indices":len(accessors)-1,
         "material":len(materials)-1,"mode":4}]})
    nodes.append({"name":name,"mesh":len(meshes)-1,"translation":list(trans)})

gltf = {
    "asset":{"version":"2.0","generator":"tabletop-v11 test fighter generator (original)"},
    "scene":0,
    "scenes":[{"name":"Scene","nodes":list(range(len(nodes)))}],
    "nodes":nodes,"meshes":meshes,"materials":materials,
    "accessors":accessors,"bufferViews":buffer_views,
    "buffers":[{"byteLength":len(bin_chunks)}],
}
json_bytes = json.dumps(gltf, separators=(",",":")).encode()
json_bytes += b" " * ((4 - len(json_bytes) % 4) % 4)
bin_bytes = bytes(bin_chunks)
bin_bytes += b"\x00" * ((4 - len(bin_bytes) % 4) % 4)
total = 12 + 8 + len(json_bytes) + 8 + len(bin_bytes)
out = struct.pack("<III", 0x46546C67, 2, total)
out += struct.pack("<II", len(json_bytes), 0x4E4F534A) + json_bytes
out += struct.pack("<II", len(bin_bytes), 0x004E4942) + bin_bytes

path = sys.argv[1] if len(sys.argv) > 1 else "test-fighter.glb"
open(path,"wb").write(out)
print(f"wrote {path}: {len(out)} bytes, {len(PARTS)} parts, "
      f"{len(PARTS)*24} verts, {len(PARTS)*12} triangles")
