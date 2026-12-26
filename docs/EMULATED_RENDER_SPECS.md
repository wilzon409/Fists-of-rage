# Fists of Rage — Emulated Render Specs: Actual vs Estimate vs Target

Written 2026-12-26 at Tor's request: *"I need the specs and how it's going
to be set up and how it be rendered… from what we can actually render from
a test emulated version and a video of how it will really look inside of
the Quest or the Z Fold."*

## The comparison video

`fists-of-rage-actual-vs-estimate-vs-target.mp4` (30.13 s, 1280×720,
30 fps, H.264, 1,257,926 B, ffprobe-verified, frames read back):

1. **ACTUAL EMULATED v1.5.0** (~12 s) — genuine `adb shell screenrecord`
   footage of the running APK (BRAM vs SOLA), sped up 6× and labelled as
   such because the TCG emulator runs guest time far slower than wall
   time. Every frame is the real app. Nothing generated.
2. **ESTIMATE — honest real-time tier** (6 s still) — generated image of
   the top-end real-time look if hero models are done right. **Not a
   screenshot.**
3. **ESTIMATE — AR tabletop, Quest/Fold** (6 s still) — generated image,
   mini fighters on an arena slab over a real room (passthrough
   background). **Not a screenshot.**
4. **TARGET render / video tier** (6 s still) — the pre-rendered target
   look. **Not playable as-is.**

Warning on reading the stills: segments 2 and 4 look close in a frozen
frame. The real gap shows in motion — hair strands vs chunked masses,
hundreds of particles vs pooled dozens, cloth sim vs simple ribbons,
cinematic wet-floor reflections vs clean contact shadows. A still
flatters the estimate; do not quote it as "looks the same."

## 1. Actual: what the emulator really rendered (v1.5.0)

### Emulator setup (exact, documented working combo)
- No `/dev/kvm`, no vmx/svm on the build VM. Emulator 37.x refuses
  x86_64 without KVM and ARM64 images on x86 hosts. API 30 image
  boot-looped under TCG.
- Working combo: **emulator 30.7.3 + API 28 x86_64** system image,
  AVD `tabletop` (720×1280, 1536 MB RAM), SwiftShader software GPU:
  `emulator -avd tabletop -no-window -no-audio -no-boot-anim
  -no-snapshot -gpu swiftshader_indirect -memory 1536 -cores 2
  -no-accel -qemu -icount shift=2,sleep=off`
- Consequence: guest time runs ~3×+ slower than wall time; the raw
  capture is 170.98 s for a fight whose timer only moved 99→98 in the
  sampled stretch. **Footage proves function, not performance.**
- Evidence: `v1.5.0-evidence/` — install-over `Success`, select /
  placement / fight screenshots, `v1.5.0-fight.mp4` (720×1280 H.264,
  1,954,220 B), logcat FATAL count 0, ANR 0.

### APK specs (what was actually rendering)
- `fists-of-rage-v1.5.0.apk`, 1,000,267 B, versionCode 8, package
  `com.tor.tabletopfighter`, CAMERA permission only, installs over
  v1.4.0. SHA-256
  `21ff449fb35a6fdab21784c35c2a421d738de7a6fa243c7d7dae542bb1ece406`.
- Six bundled v2 GLBs, procedural low-poly: KAIRO 12,764 tris, VEXA
  12,504, BRAM 13,632, SOLA 9,044, NYX 10,280, ORIN 12,948.
- Renderer: **Android Canvas** software-style painter — warm key + cool
  fill + rim shading, contact shadows, backface culling. **No textures,
  no UVs, no skeleton, baked poses, no sound.** Flat shade-variant
  colours only.
- Placement: camera preview + four-tap A-B-C-D corners + gyro parallax.
  **Not ARCore, no world-lock.** Fake-camera room in the emulator is
  why the background looks like a cartoon room.
- Locked stats gameplay-affecting (KAIRO 100/1.00/1.00, BRAM
  130/0.70/1.40, SOLA 80/1.40/0.80, NYX 95/1.20/1.00, ORIN
  100/1.00/1.05 HP/speed/power; VEXA 90/1.25/1.00 assigned,
  **unconfirmed**).

This is the honest current state: playable, original, low-poly, well
below the sheet/target quality. Anyone claiming the current build looks
like segment 2 or 4 is over-claiming.

## 2. Estimate: what Fold7 / Quest can really render (hero tier, done right)

These are budgets and expected behaviour, **not measured results** —
neither device has run the hero build yet.

### Galaxy Z Fold7 (phone AR + full-screen)
- Path: Babylon.js game (WebGL) wrapped as a bigger prepackaged APK, or
  WebXR `immersive-ar` in Chrome over HTTPS. Same assets either way.
- Hero fighter budget: generate high in Meshy/TRELLIS, decimate in
  Blender to **10,000–14,000 tris** (15k hard cap — see
  `RENDER_PIPELINE_REFERENCE.md`; earlier ~30–50k talk is superseded by
  the pipeline doc's cap for the current renderer), 2048² PBR atlas
  (albedo/normal/metallic-roughness), ≤8 role-named materials, Rigify
  skeleton + named clips (idle/punch/kick/block/special).
- Babylon render values (from the actual build): 4-light rig (warm key
  2.3, rim 1.5), one 2048² PCF shadow map, bloom threshold 0.72 /
  weight 0.55 / kernel 48, FXAA, exposure 1.18, contrast 1.08,
  camera fov 0.72 rad.
- Target: 60 fps full-screen; AR tabletop slab 1.2 m, fighters ~17 cm,
  hit-test tap-to-place, passthrough room as background.
- Expected look = segment 2/3 estimate tier: chunked hair masses,
  pooled particles (dozens), simple cloth, contact shadows. Not strand
  hair, not hundreds of embers, not ray-traced floor reflections.

### Quest 3 (XR)
- Path: same Babylon code in Quest browser, WebXR `immersive-vr` with
  passthrough, or sideloaded APK build. Controllers/gamepad mapped in
  `modules/webxr.js`; logic tests 61/61 against a mock `navigator.xr`
  only — **not device-verified**.
- Budgets halved vs desktop: **1024² textures**, 1024² shadow map,
  reduced post, **72–90 Hz** refresh target. Stereo rendering doubles
  geometry cost — that is why Quest gets the lower budget, not a lower
  art standard.
- Expected look: same silhouettes/outfits/effects read as segment 3,
  slightly softer textures and shadows than Fold7 full-screen.

## 3. Target: the video tier (not real-time)
- 20.02 s, 1280×720 pre-rendered target video + 4 target renders in
  `docs/target-refs/`. Unlimited render time per frame; strand hair,
  dense particles, cloth, cinematic reflections.
- Role: match reference for lighting/HUD/effects/camera only. It is
  **not** model input and **not** a playable build. Known flaws: K.O.
  finale missing, right health label reads BRAM while fighter is VEXA.

## Gap table

| Aspect | Actual v1.5.0 (emulated) | Honest real-time (estimate) | Target video |
|---|---|---|---|
| Fighters | 9–13.6k tri low-poly, baked poses | Hero Meshy/TRELLIS, rigged, 10–14k tris | Pre-rendered, unlimited |
| Textures | None, flat colours | 2048² PBR (1024² Quest) | Cinematic |
| Hair | Sculpted masses | Chunked masses/ponytail clumps | Individual strands |
| Particles | Minimal Canvas effects | Pooled dozens, tracers, bloom | Hundreds of embers/debris |
| Cloth | None | Simple ribbons/folds | Full cloth read |
| Shadows/floor | Contact shadow blob | 2048² PCF + baked glow | Wet-floor reflections |
| Background | Fake-camera room / camera preview | Real room passthrough (AR) | Rendered arena world |
| Animation | Rigid whole-body | Skeletal clips | Pre-rendered motion |
| Sound | None in APK | WebAudio + announcer (Babylon) | Full mix |
| Frame rate | TCG emulator, ~seconds/frame guest time | 60 fps Fold7 / 72–90 Hz Quest (target, unmeasured) | 24/30 fps pre-render |
| Proof | Genuine screenrecord, FATAL 0 | Generated estimate stills | Generated target renders/video |

## What closes the gap, in order
1. One fighter (KAIRO) through the full pipeline: sheet → Meshy/TRELLIS
   hero model → Blender rig/clips → GLB → Babylon. Screenshot next to
   target. This is the proof step; everything else is repetition.
2. Roll the other five on the same recipe; wire Effekseer-grade effects
   and final SFX (Tor's tweak list still pending).
3. Package the bigger prepackaged APK (Babylon + assets bundled, no
   downloads) for Fold7; sideload/WebXR build for Quest.
4. Device verification on Tor's Fold7 and Quest: recorded footage from
   the actual devices, walk-around lock check, fps readout. Until then
   "looks like segment 2" stays an estimate, not a claim.

## Hard truths (do not soften)
- Current build ≠ estimate ≠ target. Three different tiers, labelled.
- Native Meshy/Blender/Material Maker/Effekseer have not run on the
  build VM; web equivalents were built and swap-in steps documented.
- WebXR is not device-verified on Fold7 or Quest. APK is not
  Fold7-tested, not ARCore. Drift full-round gate still open.
- VEXA stats unconfirmed. Binaries (APK/video/GLBs) are not in GitHub —
  connector push is UTF-8 text only; they need Tor's web/`gh` upload.
