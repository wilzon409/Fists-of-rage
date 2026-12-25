# Fighter Production — KAIRO & VEXA (2026-12-24)

Tor asked to see actual produced game quality for the original tabletop AR
fighter, not just the target render. This folder is that proof, split honestly
into **target art** (AI-generated sheets) and **actual game models** (procedural
GLBs rendered offscreen from the model files themselves — not AI images).
Original fighters only; nothing from any commercial game.

## Files

| File | Size | What it is |
|---|---|---|
| `kairo-production-sheet.webp` | 452,200 B | Target art: KAIRO four angles (front / 3/4 / side / back), teal-black sleeveless hoodie outfit |
| `vexa-production-sheet.webp` | 384,922 B | Target art: VEXA four angles, silver ponytail, crimson-black outfit |
| `kairo.glb` | 356,824 B | Actual game model, 4,024 tris, 24 parts, energy-projectile stance |
| `vexa.glb` | 319,624 B | Actual game model, 3,572 tris, 25 parts, high-kick pose |
| `kairo-model-turnaround.png` | 138,551 B | Offscreen render of `kairo.glb`, four angles |
| `vexa-model-turnaround.png` | 183,578 B | Offscreen render of `vexa.glb`, four angles |
| `versus-model-proof.png` | 135,367 B | Both GLBs facing off on the slab, offscreen render |
| `tabletop-ar-fighter-v1.2.apk` | 156,248 B | App v1.2 with both GLBs bundled as default KAIRO/VEXA models |
| `build_fighters.py` | 14,761 B | Procedural builder + GLB writer + proof renderer (re-runnable) |

APK SHA-256: `8a8dd701a2752c046b51ab0bbb26d27d682e7583d2f5fc8b2fd2b05057c88479`
(package `com.tor.tabletopfighter`, versionCode 3 / versionName 1.2, installs
over v1.1, apksigner v2+v3 verified, CAMERA permission only.)

## Honest quality assessment

- **Sheets vs target render:** match. Same outfits, colors, silhouettes; clean
  four-angle production sheets, verified by reading both images. This is the
  quality bar and the input for Meshy/Krypto image-to-3D.
- **GLB models vs sheets:** a real gap, plainly. The models are stylized
  low-poly articulated figures built procedurally (tapered tubes + ellipsoids,
  flat-shaded material colors, no textures, no faces, no hair strands, no
  fabric detail). Outfits, colors, silhouettes and action poses read clearly —
  teal/black KAIRO firing a blue orb, crimson/black VEXA mid high-kick with
  silver ponytail and sash ribbons — but nobody would mistake them for the
  sheet renders. They are roughly PS1/early-PS2-era stylized models, well
  under the app's 15,000-triangle cap (4,024 / 3,572 tris), so they will run
  smoothly; the trade is detail.
- **Poses are baked in.** Each GLB is one action pose. In the app they move as
  a rigid body (bob, lunge, lean, KO fall) — limbs do not animate. No rig,
  no skeletal animation yet.
- **Verified:** both GLBs parse with the app's own `GlbModel` parser on a
  desktop JVM (KAIRO 12,072 verts / 4,024 tris; VEXA 10,716 / 3,572; neither
  triangle-sampled). v1.2 builds, signs and verifies; assets confirmed inside
  the APK. **Not verified on the Fold7 or emulator** — a separate emulator
  test of v1.1 was running in parallel, so this proof used offscreen renders
  of the exact GLB files instead of fighting it for the emulator.

## What v1.2 changed in the app

- `kairo.glb` / `vexa.glb` bundled in `assets/`, loaded at startup; KAIRO and
  VEXA now render as 3D models on the select cards and in the fight, for both
  player and CPU. The other four roster fighters keep the drawn figures.
- Importing a Meshy/Krypto GLB still overrides the player model as in v1.1.
- VEXA roster colors corrected to silver hair / crimson outfit to match the
  production sheet. Renderer unchanged: flat-shaded base colors, textures
  still not rendered.

## Next steps to close the gap to the sheets

1. **Meshy/Krypto image-to-3D from the sheets** — feed each four-angle sheet
   in, export GLB. That is the single biggest quality jump available; the
   import path already renders it.
2. **Texture rendering in the app** — decode embedded GLB textures and map
   UVs (likely needs an OpenGL ES renderer to stay smooth at Meshy poly
   counts). Without this, textured models show base color only.
3. **Rigging + skeletal animation** — bone mapping so punches/kicks animate
   limbs instead of whole-body lunges; poses above become keyframe references.
4. **ARCore anchoring** — true table lock / walk-around (unchanged from
   ANDROID_APP.md next steps).
5. Models for BRAM, SOLA, NYX, ORIN through the same sheet → GLB pipeline.
