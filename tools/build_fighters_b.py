#!/usr/bin/env python3
"""Workstream B: BRAM/SOLA/NYX/ORIN procedural GLBs, same standard as KAIRO/VEXA.
Proof renders are rendered by parsing the written GLB files back (not from
in-memory parts), so they show exactly what the app will load."""
import json, math, os, shutil, struct, sys
import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import build_fighters as bf
from build_fighters import limb, ball, box, write_glb, render

OUT = "/home/hatch/workspace/fists-of-rage/assets-fighters"
REPO = "/home/hatch/workspace/fists-of-rage/repo/assets/fighters"

# palette
OLIVE=(0.20,0.24,0.13); OLIVE_D=(0.13,0.16,0.09); TAPE=(0.82,0.79,0.72)
SKIN_B=(0.72,0.50,0.36); BEARD=(0.10,0.07,0.05); BOOT=(0.09,0.09,0.08)
YEL=(0.95,0.72,0.06); YEL_D=(0.80,0.58,0.04); WHITE=(0.93,0.94,0.96)
SKIN_S=(0.62,0.40,0.26); HAIR_S=(0.92,0.90,0.84); NAVY=(0.08,0.10,0.20)
VIO=(0.38,0.16,0.62); VIO_D=(0.22,0.10,0.40); CLOAK=(0.16,0.10,0.30)
SUIT=(0.06,0.06,0.09); GLOW_V=(0.75,0.35,1.0); WRAP_G=(0.62,0.63,0.66)
GREEN=(0.05,0.55,0.28); GREEN_D=(0.03,0.38,0.19); TROU=(0.10,0.10,0.12)
SKIN_O=(0.84,0.62,0.46); HAIR_O=(0.12,0.09,0.07); GLOW_G=(0.35,1.0,0.55)
GLOW_Y=(1.0,0.85,0.25)

# ---------- BRAM: grapple/slam stance, massive, facing +X ----------
def build_bram():
    P=[]
    # wide bent legs, singlet shorts over thighs, bare shins, heavy boots
    limb(P, [(0.02,0.86,0.17),(0.30,0.50,0.24),(0.34,0.14,0.26)],[0.150,0.115,0.075],SKIN_B)
    limb(P, [(-0.04,0.86,-0.17),(-0.30,0.52,-0.24),(-0.48,0.14,-0.26)],[0.150,0.110,0.075],SKIN_B)
    limb(P, [(0.02,0.88,0.17),(0.20,0.62,0.215)],[0.165,0.135],OLIVE)      # singlet shorts
    limb(P, [(-0.04,0.88,-0.17),(-0.20,0.64,-0.215)],[0.165,0.132],OLIVE)
    for c,yaw in [((0.42,0.07,0.26),0.1),((-0.54,0.07,-0.26),0.6)]:          # boots
        v,f=box(c,(0.32,0.14,0.15),yaw=yaw); P.append((v,f,BOOT))
        v,f=box((c[0],0.17,c[2]),(0.20,0.09,0.15),yaw=yaw); P.append((v,f,BOOT))
    # pelvis + huge torso in singlet, leaning forward
    limb(P,[(-0.01,0.84,0),(0.05,1.02,0)],[0.20,0.185],OLIVE_D,squash=0.78)
    limb(P,[(0.05,1.02,0),(0.13,1.24,0)],[0.185,0.215],OLIVE,squash=0.80)
    limb(P,[(0.13,1.24,0),(0.22,1.44,0)],[0.215,0.205],OLIVE,squash=0.80)
    ball(P,(0.36,1.38,0),(0.14,0.16,0.20),SKIN_B)                            # exposed chest
    # massive arms reaching forward/down to grab, taped forearms
    for s in (1,-1):
        ball(P,(0.20,1.44,0.24*s),(0.115,0.115,0.105),SKIN_B)                # deltoid
        limb(P,[(0.20,1.44,0.25*s),(0.44,1.22,0.30*s)],[0.105,0.088],SKIN_B)
        limb(P,[(0.44,1.22,0.30*s),(0.66,1.04,0.24*s)],[0.085,0.068],TAPE)   # taped forearm
        ball(P,(0.73,1.00,0.22*s),(0.085,0.060,0.065),SKIN_B)                # big hand
    # bald head + thick beard
    ball(P,(0.32,1.64,0),(0.105,0.125,0.098),SKIN_B)
    ball(P,(0.41,1.53,0),(0.095,0.110,0.100),BEARD)
    ball(P,(0.34,1.47,0),(0.085,0.080,0.102),BEARD)
    return P

# ---------- SOLA: dash strike, yellow jacket ON, facing +X ----------
def build_sola():
    P=[]
    # legs: front bent, back extended trailing; yellow shorts, shin wraps
    limb(P,[(0.04,0.88,0.09),(0.36,0.50,0.11),(0.40,0.10,0.12)],[0.082,0.062,0.042],SKIN_S)
    limb(P,[(-0.02,0.88,-0.09),(-0.38,0.58,-0.11),(-0.70,0.22,-0.12)],[0.082,0.058,0.040],SKIN_S)
    limb(P,[(0.04,0.90,0.09),(0.22,0.66,0.10)],[0.098,0.082],YEL)            # shorts
    limb(P,[(-0.02,0.90,-0.09),(-0.22,0.72,-0.105)],[0.098,0.078],YEL)
    limb(P,[(0.39,0.34,0.115),(0.40,0.12,0.12)],[0.050,0.045],WHITE)         # shin wrap
    limb(P,[(-0.58,0.34,-0.115),(-0.69,0.24,-0.12)],[0.047,0.042],WHITE)
    v,f=box((0.47,0.045,0.12),(0.26,0.09,0.10)); P.append((v,f,WHITE))       # shoes
    v,f=box((-0.76,0.20,-0.12),(0.26,0.09,0.10),pitch=0.6); P.append((v,f,WHITE))
    # pelvis, exposed midriff, white top, yellow cropped jacket torso
    limb(P,[(0.0,0.86,0),(0.06,0.99,0)],[0.125,0.105],YEL_D,squash=0.74)
    limb(P,[(0.06,0.99,0),(0.14,1.13,0)],[0.098,0.100],SKIN_S,squash=0.70)   # midriff
    limb(P,[(0.14,1.13,0),(0.20,1.26,0)],[0.112,0.122],WHITE,squash=0.72)    # white top
    limb(P,[(0.10,1.16,0),(0.24,1.40,0)],[0.135,0.125],YEL,squash=0.86)      # jacket shell
    # punching arm extended forward (jacket sleeve + hand wrap), other chambered
    limb(P,[(0.23,1.38,-0.15),(0.48,1.34,-0.13)],[0.058,0.050],YEL)
    limb(P,[(0.48,1.34,-0.13),(0.74,1.32,-0.10)],[0.048,0.042],YEL)
    ball(P,(0.81,1.32,-0.09),(0.062,0.045,0.045),WHITE)                      # wrapped fist
    limb(P,[(0.23,1.38,0.15),(0.10,1.18,0.24),(0.28,1.10,0.20)],[0.058,0.050,0.042],YEL)
    ball(P,(0.33,1.09,0.19),(0.058,0.042,0.042),WHITE)
    # cropped white-blonde hair
    ball(P,(0.30,1.56,0),(0.086,0.104,0.080),SKIN_S)
    ball(P,(0.28,1.625,0),(0.094,0.082,0.088),HAIR_S)
    ball(P,(0.34,1.60,0),(0.052,0.055,0.080),HAIR_S)                         # fringe
    # dash speed lines / glow
    for i,(x,y) in enumerate([(-0.55,1.25),(-0.72,1.12),(-0.62,0.95)]):
        limb(P,[(x,y,0.02*i-0.02),(x+0.30,y,0.02*i-0.02)],[0.016,0.006],GLOW_Y,seg=8)
    return P

# ---------- NYX: shadow-step crouch, hooded cloak, facing +X ----------
def build_nyx():
    P=[]
    # low crouch legs in dark bodysuit, violet thigh bands
    limb(P,[(0.02,0.62,0.10),(0.38,0.34,0.16),(0.42,0.09,0.17)],[0.078,0.060,0.042],SUIT)
    limb(P,[(-0.04,0.62,-0.10),(-0.34,0.30,-0.15),(-0.52,0.09,-0.16)],[0.078,0.058,0.042],SUIT)
    limb(P,[(0.20,0.47,0.135),(0.27,0.42,0.145)],[0.068,0.064],VIO)
    limb(P,[(-0.20,0.44,-0.13),(-0.27,0.39,-0.14)],[0.066,0.061],VIO)
    for c,yaw in [((0.48,0.04,0.17),0.1),((-0.57,0.04,-0.16),0.5)]:          # dark boots
        v,f=box(c,(0.25,0.08,0.10),yaw=yaw); P.append((v,f,VIO_D))
    # pelvis + torso leaning low, violet accents
    limb(P,[(-0.01,0.60,0),(0.08,0.78,0)],[0.125,0.108],SUIT,squash=0.74)
    limb(P,[(0.08,0.78,0),(0.20,0.98,0)],[0.108,0.120],SUIT,squash=0.74)
    limb(P,[(0.02,0.70,0),(0.10,0.82,0)],[0.122,0.112],VIO_D,squash=0.78)    # sash/skirt band
    # cloak: big flattened cone mass behind torso flowing back-down
    limb(P,[(0.14,1.04,0),(-0.14,0.86,0),(-0.42,0.55,0),(-0.55,0.24,0)],
         [0.130,0.165,0.185,0.120],CLOAK,seg=16,squash=0.62)
    # arms: one reaching low forward, one swept back; grey forearm wraps
    limb(P,[(0.19,0.97,-0.14),(0.42,0.78,-0.20),(0.62,0.62,-0.16)],[0.050,0.044,0.038],SUIT)
    limb(P,[(0.50,0.72,-0.185),(0.60,0.64,-0.165)],[0.046,0.042],WRAP_G)
    ball(P,(0.68,0.59,-0.15),(0.055,0.040,0.040),SUIT)
    limb(P,[(0.19,0.97,0.14),(-0.08,0.84,0.26),(-0.30,0.72,0.32)],[0.050,0.044,0.038],SUIT)
    limb(P,[(-0.18,0.79,0.29),(-0.28,0.73,0.315)],[0.046,0.042],WRAP_G)
    ball(P,(-0.36,0.70,0.34),(0.055,0.040,0.040),SUIT)
    # hooded head, mask, glowing violet eyes
    ball(P,(0.28,1.14,0),(0.082,0.100,0.078),SUIT)                           # masked face
    ball(P,(0.24,1.19,0),(0.115,0.130,0.112),CLOAK)                          # hood
    ball(P,(0.33,1.08,0),(0.055,0.060,0.070),SUIT)                           # mask front
    for s in (1,-1):
        ball(P,(0.355,1.17,0.032*s),(0.016,0.011,0.016),GLOW_V,seg=10,rings=8)
    # shadow-step wisps at feet
    for x,z in [(0.55,0.25),(-0.65,-0.25),(0.1,0.35)]:
        ball(P,(x,0.05,z),(0.11,0.035,0.07),VIO_D,seg=12,rings=8)
    return P

# ---------- ORIN: spinning kick, white gi + green sash, facing +X ----------
def build_orin():
    P=[]
    # standing leg: loose dark trousers, ankle wrap, barefoot
    limb(P,[(0.0,0.90,0.08),(0.04,0.50,0.09),(0.03,0.10,0.09)],[0.098,0.082,0.055],TROU)
    limb(P,[(0.03,0.20,0.09),(0.03,0.09,0.09)],[0.052,0.048],WHITE)          # ankle wrap
    v,f=box((0.10,0.035,0.09),(0.25,0.07,0.10)); P.append((v,f,SKIN_O))      # bare foot
    # kicking leg extended high to the side-back (spin), trousers + wrap
    limb(P,[(0.0,0.92,-0.08),(-0.40,1.10,-0.30),(-0.78,1.24,-0.48)],[0.098,0.080,0.052],TROU)
    limb(P,[(-0.68,1.21,-0.44),(-0.78,1.24,-0.48)],[0.054,0.050],WHITE)
    v,f=box((-0.88,1.27,-0.52),(0.25,0.07,0.10),yaw=0.9,pitch=-0.2); P.append((v,f,SKIN_O))
    # pelvis + gi torso twisting, green trim + sash with tails
    limb(P,[(-0.01,0.88,0),(0.01,1.02,0)],[0.135,0.118],TROU,squash=0.74)
    limb(P,[(0.01,1.02,0),(0.05,1.14,0)],[0.128,0.122],GREEN,squash=0.76)    # sash belt
    limb(P,[(0.05,1.14,0),(0.09,1.34,0)],[0.140,0.132],WHITE,squash=0.74)    # gi top
    limb(P,[(0.09,1.34,0),(0.12,1.46,0)],[0.132,0.108],WHITE,squash=0.74)
    limb(P,[(0.16,1.44,0.02),(0.10,1.20,0.05)],[0.028,0.028],GREEN,seg=8)    # gi trim V
    limb(P,[(0.16,1.44,-0.06),(0.10,1.20,-0.03)],[0.028,0.028],GREEN,seg=8)
    limb(P,[(0.08,1.08,0.10),(-0.10,0.86,0.18),(-0.22,0.66,0.15)],[0.034,0.030,0.014],GREEN,seg=8)  # sash tail
    limb(P,[(0.08,1.08,-0.08),(-0.16,0.92,-0.14),(-0.30,0.78,-0.10)],[0.034,0.028,0.014],GREEN_D,seg=8)
    # arms in guard, black hand wraps (no lettering)
    limb(P,[(0.11,1.44,0.15),(0.30,1.32,0.24),(0.42,1.44,0.18)],[0.058,0.050,0.042],SKIN_O)
    limb(P,[(0.11,1.44,-0.15),(-0.10,1.30,-0.26),(-0.24,1.42,-0.20)],[0.058,0.050,0.042],SKIN_O)
    ball(P,(0.46,1.47,0.17),(0.058,0.042,0.042),(0.08,0.08,0.09))
    ball(P,(-0.28,1.45,-0.19),(0.058,0.042,0.042),(0.08,0.08,0.09))
    # head + short dark hair
    ball(P,(0.16,1.62,0),(0.088,0.108,0.082),SKIN_O)
    ball(P,(0.14,1.685,0),(0.094,0.078,0.088),HAIR_O)
    # kick arc glow
    for t in range(5):
        a=2.6-t*0.22
        ball(P,(0.95*math.cos(a),1.05+0.35*math.sin(a),-0.52+0.05*t),(0.028,0.028,0.028),GLOW_G,seg=10,rings=8)
    return P

BUILDERS={"bram":build_bram,"sola":build_sola,"nyx":build_nyx,"orin":build_orin}

# ---------- GLB reader for proof renders (from file, not memory) ----------
def read_glb_parts(path):
    data=open(path,"rb").read()
    magic,ver,ln=struct.unpack("<III",data[:12]); assert magic==0x46546C67
    jlen,jtype=struct.unpack("<II",data[12:20])
    gltf=json.loads(data[20:20+jlen])
    off=20+jlen; blen,btype=struct.unpack("<II",data[off:off+8]); buf=data[off+8:off+8+blen]
    def acc(i):
        a=gltf["accessors"][i]; v=gltf["bufferViews"][a["bufferView"]]
        ct={5126:('f',4),5125:('I',4),5123:('H',2),5121:('B',1)}[a["componentType"]]
        ncomp={"SCALAR":1,"VEC3":3}[a["type"]]
        raw=buf[v.get("byteOffset",0)+a.get("byteOffset",0):]
        arr=np.frombuffer(raw,dtype=np.dtype('<'+ct[0]),count=a["count"]*ncomp)
        return arr.reshape(a["count"],ncomp) if ncomp>1 else arr
    parts=[]
    for node in gltf["nodes"]:
        if "mesh" not in node: continue
        for prim in gltf["meshes"][node["mesh"]]["primitives"]:
            pos=acc(prim["attributes"]["POSITION"]).astype(float)
            idx=acc(prim["indices"]).astype(int).reshape(-1,3)
            col=gltf["materials"][prim["material"]]["pbrMetallicRoughness"]["baseColorFactor"][:3]
            parts.append((pos,idx,tuple(col)))
    return parts

def turnaround_from_glb(path,name):
    parts=read_glb_parts(path)
    views=[("FRONT",0.0),("THREE-QUARTER",0.7),("SIDE",math.pi/2),("BACK",math.pi)]
    imgs=[]
    for label,yaw in views:
        p=f"/tmp/{name}_{label}.png"
        render([(parts,(0,0,0))],p,W=520,H=760,yaw=yaw,pitch=0.10,labels=[(label,18)])
        imgs.append(Image.open(p))
    sheet=Image.new("RGB",(520*4,760),(24,26,34))
    for i,im in enumerate(imgs): sheet.paste(im,(520*i,0))
    out=f"{OUT}/{name}-model-turnaround.png"; sheet.save(out); return out

if __name__=="__main__":
    results={}
    for name,fn in BUILDERS.items():
        parts=fn()
        # ground: shift so min y = 0 (feet at origin plane), centre XZ on origin
        allv=np.vstack([p[0] for p in parts])
        shift=np.array([-(allv[:,0].min()+allv[:,0].max())/2,-allv[:,1].min(),
                        -(allv[:,2].min()+allv[:,2].max())/2])
        parts=[(v+shift,f,c) for v,f,c in parts]
        path=f"{OUT}/{name}.glb"
        size,tris=write_glb(parts,path,name)
        shutil.copy(path,f"{REPO}/{name}.glb")
        ta=turnaround_from_glb(path,name)
        shutil.copy(ta,f"{REPO}/{name}-model-turnaround.png")
        results[name]=(size,tris,len(parts),ta)
        print(name,"glb bytes",size,"tris",tris,"parts",len(parts),"turnaround",ta)
    # six-fighter lineup from GLB files (KAIRO/VEXA from staged repo copies)
    order=["kairo","vexa","bram","sola","nyx","orin"]
    imgs=[]
    for name in order:
        parts=read_glb_parts(f"{REPO}/{name}.glb")
        p=f"/tmp/lineup_{name}.png"
        render([(parts,(0,0,0))],p,W=420,H=720,yaw=0.35,pitch=0.14,labels=[(name.upper(),18)])
        imgs.append(Image.open(p))
    sheet=Image.new("RGB",(420*6,720),(24,26,34))
    for i,im in enumerate(imgs): sheet.paste(im,(420*i,0))
    out=f"{OUT}/six-fighter-lineup-proof.png"; sheet.save(out)
    shutil.copy(out,f"{REPO}/six-fighter-lineup-proof.png")
    print("lineup",out,os.path.getsize(out))
