# GLES Renderer Spec — Workstream C (DRAFT)

Status: **draft spec only, not implemented.** Recorded 2026-12-25 from
Tor's pasted Workstream C draft. Nothing here ships until Tor approves
the workstream and it is built + emulator/Fold7-verified per AGENTS.md
proof standard. Current renderer remains Canvas software-3D,
flat-shaded `baseColorFactor` only, textures ignored.

## Draft direction

- **GLES 2.0 baseline** via `android.opengl` — dependency-free holds
  (no Gradle/AndroidX; framework classes only).
- **GLSurfaceView + OES camera texture** — rear-camera preview becomes
  an external-OES texture in the GL pipeline instead of TextureView
  under a Canvas overlay.
- **Render passes:** background (camera) → arena/slab → fighters →
  FX → UI.
- **Budget:** <50 draw calls per frame target.
- **Textures:** atlas textures for fighter materials (embedded GLB
  baseColor first; normal/roughness approximation later).
- **Adaptive quality:** scale resolution/effects to hold frame rate
  folded vs unfolded.
- **Canvas fallback:** keep the current Canvas path selectable until
  the GL path is proven; migration behind a debug flag first.

## Acceptance (when built)

Textured test GLB renders with textures in select + fight (screenshots
+ genuine footage); all six bundled fighters unchanged or improved;
Meshy import override still works; over-cap/corrupt/external-.bin
handling unchanged; tri cap re-stated honestly for the new renderer;
no regression on placement/lock/fight flow. See BUILD_BRIEF.md item 3.
