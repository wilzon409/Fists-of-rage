#!/usr/bin/env python3
"""v1.5.0 character upgrade v2 — sculpt layer over v1.4.0 polish builders.
Higher tessellation, muscle masses, layered clothing shells with shade-variant
colors (fake material depth), hair strands, full faces (brows/nose/mouth/ears/
jaw), fingers, shoe detail. Still procedural low-poly, baked poses, no textures
— Meshy/Krypto from sheets remains the hero-quality jump. Proof renders parsed
back from written GLBs."""
import math, os, shutil, sys
import numpy as np
from PIL import Image
HERE=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,HERE)
import build_fighters as bf, build_fighters_b as bb, polish_fighters as pf
from build_fighters import tube, ellipsoid, box, write_glb, render
REPO="/home/hatch/workspace/fists-of-rage/repo/assets/fighters"
ASSETS="/home/hatch/workspace/fists-of-rage/assets-fighters"
def limb2(parts,pts,radii,color,seg=18,squash=1.0):
    v,f=tube(pts,radii,max(seg,18),squash); parts.append((v,f,color))
def ball2(parts,c,r,color,seg=20,rings=14):
    v,f=ellipsoid(c,r,max(seg,20),max(rings,14)); parts.append((v,f,color))
for mod in (bf,bb): mod.limb=limb2; mod.ball=ball2
def L(P,pts,radii,color,seg=12,squash=1.0):
    v,f=tube(pts,radii,seg,squash); P.append((v,f,color))
def B(P,c,r,color,seg=14,rings=10):
    v,f=ellipsoid(c,r,seg,rings); P.append((v,f,color))
def BX(P,c,s,color,yaw=0.0,pitch=0.0):
    v,f=box(c,s,yaw=yaw,pitch=pitch); P.append((v,f,color))
def shade(c,k): return tuple(min(1.0,x*k) for x in c)
def face(P,hx,hy,rx,ry,rz,skin,brow,mouth=(0.35,0.16,0.14),beard=False):
    # jaw + cheeks + nose + ears + brows + mouth (eyes already in polish layer)
    B(P,(hx+rx*0.35,hy-ry*0.72,0),(rx*0.72,ry*0.42,rz*0.78),shade(skin,0.94))
    for s in (1,-1):
        B(P,(hx+rx*0.72,hy-ry*0.18,rz*0.52*s),(rx*0.38,ry*0.30,rz*0.34),shade(skin,1.05)) # cheek
        B(P,(hx-rx*0.15,hy-ry*0.05,rz*1.02*s),(rx*0.22,ry*0.30,rz*0.16),shade(skin,0.92)) # ear
        L(P,[(hx+rx*0.88,hy+ry*0.34,rz*0.18*s),(hx+rx*0.82,hy+ry*0.40,rz*0.62*s)],[0.013,0.010],brow,seg=8) # brow
    L(P,[(hx+rx*0.92,hy+ry*0.12,0),(hx+rx*1.10,hy-ry*0.22,0)],[0.020,0.016],shade(skin,0.90),seg=10) # nose
    if not beard:
        L(P,[(hx+rx*0.86,hy-ry*0.52,-rz*0.30),(hx+rx*0.92,hy-ry*0.58,0),(hx+rx*0.86,hy-ry*0.52,rz*0.30)],[0.010,0.011,0.010],mouth,seg=8)
def fingers(P,c,dirx,skin,spread=0.028,length=0.075,r=0.015):
    for i in range(4):
        dz=(i-1.5)*spread
        L(P,[(c[0],c[1],c[2]+dz),(c[0]+dirx*length,c[1]-0.02,c[2]+dz*1.25)],[r,r*0.75],skin,seg=8)
    L(P,[(c[0]-dirx*0.02,c[1]-0.03,c[2]+spread*2.2),(c[0]+dirx*length*0.6,c[1]-0.045,c[2]+spread*2.6)],[r,r*0.8],skin,seg=8) # thumb
def hair_strands(P,base,color,n=9,spread=0.085,h=0.10,back=-0.05):
    for i in range(n):
        t=i/(n-1)-0.5
        L(P,[(base[0]+t*spread*0.6,base[1],base[2]+t*spread*1.7),
             (base[0]+back+t*spread*0.4,base[1]+h*(1-abs(t)*0.7),base[2]+t*spread*1.9)],
            [0.020,0.004],shade(color,0.85+0.3*((i*37)%5)/4),seg=8)
def muscle(P,pts,color):  # pec/delt/quad/calf mass
    for c,rr in pts: B(P,c,rr,color)

def v2_kairo(P):
    face(P,0.22,1.60,0.095,0.115,0.088,bf.SKIN,bf.HAIR_K)
    hair_strands(P,(0.20,1.70,0),bf.HAIR_K,n=11,h=0.10)
    muscle(P,[((0.17,1.34,0.075),(0.075,0.085,0.075)),((0.17,1.34,-0.075),(0.075,0.085,0.075))],shade(bf.DARK,1.5)) # pecs under vest
    L(P,[(0.03,1.10,0),(0.10,1.30,0),(0.17,1.44,0)],[0.158,0.168,0.152],(0.03,0.30,0.34),seg=18,squash=0.70) # vest shell shade layer
    for s in (1,-1):
        B(P,(0.15,1.41,0.175*s),(0.072,0.072,0.062),bf.SKIN)          # deltoid
        L(P,[(0.34,1.24,0.15*s),(0.46,1.215,0.11*s)],[0.058,0.052],shade(bf.SKIN,0.92)) # forearm mass
        fingers(P,(0.63,1.20,0.05*s),1,bf.DARK,length=0.06,r=0.013)
    muscle(P,[((0.16,0.74,0.12),(0.105,0.16,0.095)),((-0.20,0.74,-0.12),(0.105,0.16,0.095)),
              ((0.33,0.32,0.14),(0.062,0.13,0.062)),((-0.47,0.34,-0.14),(0.062,0.13,0.062))],shade(bf.DARK,1.45)) # quads/calves in cargos
    for c,yaw in [((0.40,0.045,0.14),0.0),((-0.62,0.045,-0.15),0.5)]:
        BX(P,(c[0]+0.10,0.055,c[2]),(0.09,0.075,0.105),bf.TEAL_D,yaw=yaw)  # toe cap
    B(P,(0.74,1.20,0),(0.105,0.105,0.105),shade(bf.GLOW_B,0.55))     # orb halo shell
    return P
def v2_vexa(P):
    face(P,0.11,1.58,0.088,0.108,0.082,bf.SKIN2,(0.30,0.28,0.34))
    for i in range(7):  # ponytail strand layering
        t=(i-3)*0.016
        L(P,[(0.01,1.69,t),(-0.30,1.64,t*1.6),(-0.57,1.40,t*1.8),(-0.69,1.09,t*1.5)],
          [0.020,0.024,0.018,0.004],shade(bf.SILVER,0.82+0.07*i),seg=10)
    hair_strands(P,(0.09,1.68,0),bf.SILVER,n=7,spread=0.06,h=0.055,back=-0.03)
    L(P,[(0.04,1.20,0),(0.07,1.42,0)],[0.148,0.126],shade(bf.CRIM,0.85),seg=18,squash=0.70) # top shell
    muscle(P,[((0.02,0.74,0.075),(0.088,0.17,0.082)),((0.20,1.13,-0.06),(0.095,0.11,0.082)),
              ((0.03,0.33,0.08),(0.055,0.13,0.055)),((0.62,1.41,-0.04),(0.060,0.10,0.058))],shade(bf.DARK,1.5)) # leg muscle in leggings
    for s in (1,-1): B(P,(0.06,1.43,0.15*s),(0.058,0.058,0.052),bf.SKIN2) # deltoid
    fingers(P,(-0.40,1.35,0.44),-1,bf.DARK,length=0.055,r=0.012)
    fingers(P,(0.43,1.40,-0.15),1,bf.DARK,length=0.055,r=0.012)
    BX(P,(0.16,0.055,0.08),(0.08,0.075,0.098),bf.CRIM_D)              # toe cap standing
    return P
def v2_bram(P):
    face(P,0.32,1.64,0.105,0.125,0.098,bb.SKIN_B,bb.BEARD,beard=True)
    for i in range(9):  # beard strands
        t=(i-4)*0.022
        L(P,[(0.44,1.52,t),(0.42,1.34,t*1.25)],[0.024,0.010],shade(bb.BEARD,0.8+0.12*(i%3)),seg=8)
    muscle(P,[((0.38,1.40,0.10),(0.10,0.11,0.10)),((0.38,1.40,-0.10),(0.10,0.11,0.10))],shade(bb.SKIN_B,1.06)) # pecs
    L(P,[(0.06,1.04,0),(0.14,1.26,0),(0.22,1.42,0)],[0.20,0.228,0.215],shade(bb.OLIVE,0.85),seg=18,squash=0.78) # singlet shell
    for s in (1,-1):
        B(P,(0.32,1.34,0.28*s),(0.10,0.10,0.09),bb.SKIN_B)            # bicep
        qx=0.16 if s>0 else -0.18; cx=0.33 if s>0 else -0.40
        muscle(P,[((qx,0.72,0.21*s),(0.11,0.15,0.105)),((cx,0.34,0.25*s),(0.075,0.12,0.075))],bb.SKIN_B) # quad/calf
        fingers(P,(0.78,0.99,0.22*s),1,bb.SKIN_B,spread=0.034,length=0.09,r=0.019)
    for c,yaw in [((0.42,0.07,0.26),0.1),((-0.54,0.07,-0.26),0.6)]:
        BX(P,(c[0]+0.13,0.06,c[2]),(0.09,0.11,0.145),(0.20,0.17,0.14),yaw=yaw) # boot toe
    return P
def v2_sola(P):
    face(P,0.30,1.56,0.086,0.104,0.080,bb.SKIN_S,(0.25,0.18,0.12))
    hair_strands(P,(0.28,1.65,0),bb.HAIR_S,n=11,spread=0.08,h=0.085,back=0.02)
    L(P,[(0.11,1.18,0),(0.25,1.40,0)],[0.148,0.136],shade(bb.YEL,0.88),seg=18,squash=0.84) # jacket shell
    L(P,[(0.24,1.38,-0.15),(0.50,1.34,-0.13),(0.73,1.32,-0.10)],[0.064,0.056,0.048],shade(bb.YEL,0.92)) # sleeve layer
    muscle(P,[((0.20,0.70,0.10),(0.068,0.13,0.062)),((-0.20,0.74,-0.105),(0.068,0.13,0.062)),
              ((0.39,0.30,0.115),(0.052,0.11,0.052))],bb.SKIN_S)      # quads/calf
    for s in (1,-1): B(P,(0.23,1.39,0.15*s),(0.056,0.056,0.050),bb.YEL_D) # shoulder
    fingers(P,(0.85,1.32,-0.09),1,bb.WHITE,length=0.05,r=0.012)
    BX(P,(0.56,0.055,0.12),(0.08,0.075,0.098),bb.YEL_D)               # toe cap
    return P
def v2_nyx(P):
    # masked: brow ridge + hood layers + cloak folds (no mouth/nose — mask)
    L(P,[(0.345,1.205,-0.05),(0.365,1.22,0),(0.345,1.205,0.05)],[0.016,0.018,0.016],bb.VIO,seg=8) # brow band
    B(P,(0.22,1.22,0),(0.125,0.14,0.122),shade(bb.CLOAK,1.25))        # hood outer shell
    for i in range(6):  # cloak fold ridges
        t=(i-2.5)*0.045
        L(P,[(0.08,1.02,t),(-0.20,0.82,t*1.5),(-0.47,0.52,t*1.7),(-0.58,0.26,t*1.4)],
          [0.022,0.028,0.028,0.016],shade(bb.CLOAK,0.75+0.14*(i%3)),seg=10)
    L(P,[(0.09,0.80,0),(0.21,0.99,0)],[0.122,0.132],shade(bb.SUIT,1.7),seg=18,squash=0.72) # bodysuit shell
    muscle(P,[((0.20,0.48,0.135),(0.072,0.13,0.068)),((-0.19,0.45,-0.13),(0.072,0.13,0.068))],shade(bb.SUIT,1.6))
    fingers(P,(0.72,0.58,-0.15),1,bb.SUIT,length=0.07,r=0.012)
    fingers(P,(-0.40,0.69,0.34),-1,bb.SUIT,length=0.06,r=0.012)
    B(P,(0.30,0.96,0),(0.052,0.052,0.052),shade(bb.GLOW_V,0.5))       # clasp halo
    return P
def v2_orin(P):
    face(P,0.16,1.62,0.088,0.108,0.082,bb.SKIN_O,bb.HAIR_O)
    hair_strands(P,(0.14,1.71,0),bb.HAIR_O,n=9,spread=0.07,h=0.07)
    L(P,[(0.06,1.16,0),(0.10,1.36,0),(0.13,1.46,0)],[0.152,0.144,0.118],shade(bb.WHITE,0.90),seg=18,squash=0.72) # gi shell
    muscle(P,[((0.02,0.70,0.085),(0.095,0.17,0.088)),((-0.40,1.10,-0.30),(0.092,0.12,0.088)),
              ((0.04,0.30,0.09),(0.060,0.12,0.060))],shade(bb.TROU,1.55)) # trouser leg muscle
    for s in (1,-1): B(P,(0.11,1.45,0.15*s),(0.060,0.060,0.054),bb.WHITE) # gi shoulder
    fingers(P,(0.49,1.47,0.17),1,(0.08,0.08,0.09),length=0.055,r=0.013)
    fingers(P,(-0.31,1.45,-0.19),-1,(0.08,0.08,0.09),length=0.055,r=0.013)
    return P
V2={"kairo":v2_kairo,"vexa":v2_vexa,"bram":v2_bram,"sola":v2_sola,"nyx":v2_nyx,"orin":v2_orin}
if __name__=="__main__":
    for name in pf.ORDER:
        build_fn,detail_fn=pf.BUILD[name]
        parts=pf.ground(V2[name](detail_fn(build_fn())))
        path=f"{REPO}/{name}.glb"; size,tris=write_glb(parts,path,name)
        assert tris<=15000,(name,tris)
        shutil.copy(path,f"{ASSETS}/{name}.glb")
        ta=bb.turnaround_from_glb(path,name); shutil.copy(ta,f"{REPO}/{name}-model-turnaround.png")
        print(name,"bytes",size,"tris",tris,"parts",len(parts))
    imgs=[]
    for name in pf.ORDER:
        parts=bb.read_glb_parts(f"{REPO}/{name}.glb"); p=f"/tmp/lineup_{name}.png"
        render([(parts,(0,0,0))],p,W=420,H=720,yaw=0.35,pitch=0.14,labels=[(name.upper(),18)])
        imgs.append(Image.open(p))
    sheet=Image.new("RGB",(420*6,720),(24,26,34))
    for i,im in enumerate(imgs): sheet.paste(im,(420*i,0))
    out=f"{ASSETS}/six-fighter-lineup-proof.png"; sheet.save(out); shutil.copy(out,f"{REPO}/six-fighter-lineup-proof.png")
    print("lineup",out,os.path.getsize(out))
