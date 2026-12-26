# Fists of Rage — Render Pipeline Reference

**Purpose:** the exact, step-by-step reference any agent or human
(Claude Code, Codex, whoever) follows to render Fists of Rage
correctly — sheet → model → rig → materials → effects → Babylon →
WebXR/Android/Quest — and to prove the result matches the target
renders/video. Written 2026-12-26 at Tor's request.

**Read with:** `docs/VISUAL_BIBLE.md` (per-fighter look/moves/effects,
arena values, TARGET vs ACTUAL), `docs/CLAUDE_CODE_HANDOFF.md`
(20 repos, 10-step pipeline, AR/XR gates),
`docs/CLAUDE_CODE_STACK_SETUP.md` (install order P0–P5),
`docs/VIDEO_GENERATION_SPEC.md` (target generator prompts),
`FIGHTER_DEFINITIONS.md` (locked stats/designs), repo `AGENTS.md`
(gates/boundaries). This doc does not override them; where values
exist in code/docs, those win and this doc cites them.

**Hard truths first (do not skip):**

- The target renders (`docs/target-refs/`) and the 20 s gameplay
  target video are **reference art, not screenshots and not source
  material**. No tool extracts fighters from the video. The video
  defines the look to match: lighting, tracers, HUD, camera, arena.
- Current shipped fighters are procedural low-poly v2 GLBs
  (9,044–13,632 tris, baked poses, **no skeleton, no UVs, no
  textures**), plainly below the target renders. Closing the gap is
  this pipeline, executed on TORO (Tor's PC), not on the build VM.
- Native Material Maker / Effekseer / Jolt / Blender / TRELLIS /
  ComfyUI have **not run yet**; web stand-ins are in the Babylon
  build (`modules/materials.js`, `effects.js`, `physics.js`).
- WebGL rendering has never been seen from the build VM (no GL
  driver); WebXR is logic-tested only (61/61 mock tests), **not
  device-verified** on Fold7/Quest. Device footage is the proof
  standard (Tor: recorded actual gameplay, never generated video
  passed off as gameplay).
- Original fighters only. No Capcom content, no rebranding.
- Locked stats: KAIRO 100/1.00/1.00, BRAM 130/0.70/1.40,
  SOLA 80/1.40/0.80, NYX 95/1.20/1.00, ORIN 100/1.00/1.05
  (HP/speed/power). **VEXA 90/1.25/1.00 is assigned, NOT locked.**

---

## 1. Inputs — production sheets (all six)

In `assets/fighters/` (binaries: in kickoff pack / Tor upload, not
in the GitHub text push):

| Fighter | Sheet | Height target | Silhouette check (720px) |
|---|---|---:|---|
| KAIRO | `kairo-production-sheet.webp` | 1.80 m | teal hood, energy orb |
| VEXA | `vexa-production-sheet.webp` | 1.78 m | silver ponytail arc + crimson |
| BRAM | `bram-production-sheet.webp` | 1.95 m | widest/heaviest, bald + beard |
| SOLA | `sola-production-sheet.webp` | 1.68 m | leanest, yellow jacket ON |
| NYX | `nyx-production-sheet.webp` | 1.85 m | hooded cloak triangle, mask, violet eyes |
| ORIN | `orin-production-sheet.webp` | 1.80 m | white gi + green sash |

Each sheet: four angles (front / three-quarter / side / back),
light-grey studio. Modeler notes that must survive every step:
strip all text labels/logos (NYX "NYX" text, SOLA "SKA"/"ZK"/"B"
patches, ORIN chest emblem + glove lettering); SOLA jacket ON in
all views; NYX mask covers lower face (no mouth/nose geometry).

Current GLBs beside the sheets (`kairo.glb` … `orin.glb`) are the
v2 procedural placeholders — replace, don't edit, when hero models
land. Keep them as fallback until a hero model passes §10.

## 2. Image-to-3D — Meshy / Krypto / TRELLIS.2

Goal: one textured hero mesh per fighter from the sheet. Meshy
(cloud, Tor's lane) is the quality ceiling; TRELLIS.2 on TORO
(RTX 5070 Ti 16 GB per repo records, unconfirmed by Tor) is the
local alternative. Settings:

- **Input:** front view crop first; add three-quarter/side/back as
  multi-view input where the tool supports it. Clean background,
  full body, feet visible. Never feed the target video or target
  renders as model input — sheets only (video frames carry HUD,
  effects, motion blur, wrong proportions).
- **Pose:** neutral A-pose or T-pose if the tool allows pose
  control; otherwise the sheet's stance is acceptable but rigging
  (§3) gets harder — prefer neutral. Symmetry ON for body/outfit;
  OFF/ignored for asymmetric details (VEXA ponytail, sash ribbons,
  NYX cloak clasp) — check they survive, fix in Blender if mirrored.
- **Output:** GLB with PBR textures (albedo + roughness/metallic +
  normal), highest texture resolution offered (4K source is fine;
  §3 downsamples). Poly count at generation: don't chase low —
  generate high (100k+ tris OK), decimate in Blender where you
  control topology. Remesh/quad topology option ON if offered
  (rigs deform better).
- **Reject and regenerate if:** extra/missing limbs or fingers,
  melted face, outfit colours wrong vs sheet, labels/logos baked
  into texture, ponytail/cloak fused to torso. Human review vs
  sheet before Blender — this is the cheapest quality gate.

## 3. Blender — cleanup, rig, animation, GLB export spec

Blender on TORO (records say 5.1; confirm), driven by hand or via
mcp-for-blender (handoff P1). Per fighter:

**Cleanup**
- Decimate/retopologize to **10,000–14,000 tris** (hard cap
  **15,000** — the Android Canvas renderer and Babylon both budget
  to this; current roster 9,044–13,632). Preserve silhouette:
  ponytail, cloak, beard, jacket bulk.
- Fix origin/pivot: **feet at y=0, centred on XZ**, facing +Z in
  glTF space (Babylon imports glTF Y-up; fighters yaw to a 3/4
  profile in game, `facing × (π/2 − 0.32)` rad — model must read
  correctly from front and both sides).
- Scale to height target in §1 **in the file** (metres). Do not
  rely on `normalizeModel` uniform scaling — that's how NYX ended
  up ×1.36 wide. Native height = target height, ±2 cm.
- UVs: one atlas per fighter, no overlaps except mirrored limbs.
  Textures: **2048² albedo / normal / metallic-roughness** for
  Babylon/Quest; Android build may ship 1024² variants. Bake AO
  into albedo lightly; keep energy parts as separate emissive
  material (orb, beads, clasp, pads) so effects can drive them.
- Materials ≤ 8 per fighter, named by role (`skin`, `hair`,
  `fabricPrimary`, `fabricDark`, `fabricLight`, `metal`, `energy`,
  `eye` — same roles as `modules/materials.js`, §5).

**Rig + animation**
- Humanoid rig (Rigify or equivalent), weight-painted; extra bones
  for ponytail (VEXA), cloak (NYX), sash (VEXA/ORIN) if time —
  otherwise rigid-attach and accept it.
- Clips (names exact, loop flags in parentheses): `idle` (loop),
  `walk` (loop), `jump`, `punch`, `kick`, `block` (loop-hold),
  `special`, `hit`, `ko`. Timing must respect frame data
  (VISUAL_BIBLE §2): punch startup/active/recovery
  0.09/0.10/0.20 s, kick 0.17/0.12/0.32 s, special 0.22/0.22/0.42 s.
  Contact pose lands inside the active window, not after it.
- Until clips exist, the game runs procedural whole-body animation
  (bob/lean/lunge/twist — VISUAL_BIBLE §4). A rigged model with no
  clips must still look right in baked-pose mode: export a neutral
  stance as the bind pose, not a T-pose, so fallback reads as a
  fighter.

**Export**
- glTF Binary `.glb`, Y-up, +Z forward, apply modifiers, tangents
  on, animations on, skins on, cameras/lights off.
- Naming: file `assets/fighters/<name>.glb` (lowercase:
  `kairo.glb` … `orin.glb`); root node `<NAME>`; clips as above.
- Verify before commit: parse the GLB (Babylon `SceneLoader` or
  glTF validator), report tris/meshes/materials/bounds, confirm
  feet y=0 and height, render a four-view turnaround from the file
  and eyeball it against the sheet. No turnaround = not done.

## 4. Material Maker — PBR maps

Native Material Maker replaces the procedural stand-in; until it
runs, `modules/materials.js` values are the spec to reproduce:

| Role | Roughness | Metallic | Detail | Normal strength |
|---|---:|---:|---|---:|
| skin | 0.55 | 0.0 | fBm noise, warm | 0.35 |
| hair | 0.42 | 0.0 | vertical strands | 0.6 |
| fabricPrimary | 0.85 | 0.0 | weave + noise | 0.8 |
| fabricDark | 0.90 | 0.0 | weave | 0.8 |
| fabricLight | 0.80 | 0.0 | weave | 0.7 |
| metal | 0.32 | 0.9 | brushed | 0.4 |
| energy | 0.25 | 0.0 | radial glow, emissive ×0.9, intensity 1.8 | 0.2 |
| eye | 0.15 | 0.0 | smooth | 0.1 |

- Author per-role graphs (fabric weave, skin, hair strands, brushed
  metal), export albedo/roughness/metallic/normal at 2048² (1024²
  Android), tileable detail multiplied over authored colour —
  authored sheet colours are preserved, detail never recolours.
- Energy colour per fighter (effects/materials system):
  KAIRO `#40c8ff`, VEXA `#ff4d59`, BRAM `#ff9e26`, SOLA `#ffd940`,
  NYX `#bf59ff`, ORIN `#59ff8c`. Note the known split: core UI
  colours differ for KAIRO (teal `#14b8a6`) and BRAM (lime
  `#84cc16`) — unify deliberately, don't drift further.
- CPU tint (current build): opponent copy darkened ×0.82,
  blue-shifted. Keep or remove as a stated decision, with
  before/after screenshots.

## 5. Effekseer — hit effects

Native Effekseer (`.efk` + EffekseerForWeb) swaps in behind the
existing `spawnHit` API; `modules/effects.js` behaviour is the spec:

- Light-up limb on strike, punch/kick tracers, impact burst at
  defender chest (y+1.25 m), block sparks (chip only, no launch),
  explosive special/KO burst, shockwave torus rings, pooled flash
  point-lights, camera shake (hit +0.07 punch / +0.12 kick /
  +0.22 special, cap 0.35).
- Effects scale with power stat (`effectScale`): BRAM (1.40) is
  the biggest non-KO effect, SOLA (0.80) the sparsest. Unblocked
  heavy = full damage + knockback/launch; blocked = chip, sparks,
  no launch. Physics impulse model today is cosmetic debris;
  Jolt/Rapier WASM (pick ONE, handoff §2) makes knockback/launch/
  wall-splat authoritative — core movement stays authoritative
  either way.
- Burst colour = attacker's energy colour (§4); punch/kick bursts
  white-core. KAIRO projectile: Ø0.42 m sphere, emissive `#38bdf8`,
  tracer trail + cyan point light (intensity 14).

## 6. Babylon — import, lighting, post (values from the build)

Babylon.js 9.40.0 vendored, zero CDN. Run:
`cd babylon && python3 -m http.server 8931` → `http://localhost:8931`
(HTTP required for GLB fetch). Scene values (VISUAL_BIBLE §6 —
change them only with before/after screenshots):

- **Arena:** slab 12.4 × 0.32 × 4.2 m, top y=0, `#1b2a3d`;
  playable clamp x=±5.2 m; rose `#f43f5e` emissive rim; teal
  `#155e75` floor grid; amber `#f59e0b` centre ring Ø2.3 m;
  indigo gradient sky dome, EXP2 fog 0.028; 4 pillars, 16 floating
  shards (unseeded random — seed it if layout must match refs).
- **Lights:** hemispheric sky (0.74,0.84,1.0)/ground
  (0.16,0.13,0.10) intensity 0.85; warm key directional
  (1.0,0.89,0.75) **2.3** from (5,9,6); cool fill (0.53,0.73,1.0)
  0.75 from (−6,3.5,6); cyan rim (0.30,0.78,0.94) **1.5** from
  behind (0,4.5,−7) — rim separates NYX/BRAM from the dark sky.
  PBR `environmentIntensity` 0.75, no HDRI yet (adding one is a
  stated change, re-check SOLA/ORIN/VEXA blowout).
- **Shadows:** one **2048²** shadow map from key light, PCF medium,
  bias 0.0006; fighters cast, slab+ground receive.
- **Post:** DefaultRenderingPipeline — **bloom on** (threshold
  0.72, weight 0.55, kernel 48, scale 0.6), **FXAA on**, tone
  mapping on, exposure 1.18, contrast 1.08. Bloom sources: rim,
  grid, ring, energy parts, projectile, particles. Watch SOLA
  yellow / ORIN white gi / VEXA silver hair crossing threshold
  under key 2.3.
- **Camera:** fov 0.72 rad; fight follow target midpoint·0.72,
  z = clamp(5.6 + separation·0.62, 6.6, 9.8). No KO zoom/slow-mo/
  hitstop in actual play yet.
- **HUD:** DOM overlay, skewed health bars, 99 s timer, win pips,
  energy meter, combo counter. Select cards show turnaround
  renders (cropped slice — known flaw, VISUAL_BIBLE §8).

## 7. WebXR — tabletop AR/VR

`modules/webxr.js`: immersive-ar → immersive-vr → graceful
fallback with reason. Tabletop scale: **12.4-unit slab → 1.2 m**,
fighters ≈17 cm tall; hit-test reticle + tap-to-place, anchors
attempted, passthrough transparent background, Quest controller +
gamepad input mapped to game controls, clean exit restoring the
desktop scene. Limits: no in-XR HUD, no re-place without
exit/re-enter, phone full controls need a gamepad, **HTTPS
required** (LAN http shows the HTTPS message). Acceptance = Tor's
device run per `docs/WEBXR_TEST_SCRIPT.md`: 360° walk-around lock
holds, recorded footage. Not verified until then — never describe
as locked/walk-around before that footage exists.

## 8. Targets — Fold7, Quest, Android APK

- **Fold7 (primary):** Babylon in Chrome (WebXR AR tabletop) and
  the native APK (v1.5.0, `com.tor.tabletopfighter`, CAMERA only,
  four-tap placement + gyro, **not ARCore** — true world-lock is
  the ARCore build, acceptance = Fold7 walk-around footage).
  Folded + unfolded layouts; arena sized for the inner screen.
- **Quest 3:** same Babylon code in Quest Browser (immersive-vr /
  passthrough AR, controllers). Differences vs Fold7: input
  (controllers vs touch/gamepad), performance budget (stereo,
  72–90 Hz — halve texture/shadow cost first: 1024² maps, shadow
  1024²), no camera-passthrough placement differences beyond
  hit-test. Native Quest build (Unity/Unreal) is a later lane,
  after WebXR proves out (handoff gates).
- **Android Canvas renderer** (APK): flat-shaded, backface-culled,
  15k tri cap is real — hero GLBs must stay under it or the APK
  gets its own decimated set. GLES renderer (Workstream C,
  `docs/GLES_RENDERER_SPEC.md`, draft) is the native texture/
  lighting upgrade path.
- One asset set, three budgets: Babylon desktop (2048², full
  post), Quest (1024², reduced post), APK (flat/1024², capped
  tris). Generate once at hero quality, derive down — never
  author three separate fighters.

## 9. Match reference — target renders + video

- `docs/target-refs/target-versus-kairo-vexa.webp` — versus scene,
  HUD, tracers, arena (primary match frame).
- `docs/target-refs/target-lineup-bram-sola-nyx-orin.webp` —
  lineup quality/silhouette standard.
- `docs/target-refs/target-effects-kairo-bram.webp` — energy
  punch, block sparks, shockwave interaction.
- `docs/target-refs/target-ar-tabletop-vexa-nyx.webp` — AR
  tabletop scale/lock look.
- Gameplay target video (20.02 s, 1280×720; prompts/flaws in
  `docs/VIDEO_GENERATION_SPEC.md`): select → ROUND ONE/FIGHT →
  dash-ins with tracers → exchanges → block sparks → KAIRO special
  → combo → health drain. Known flaws: K.O. finale missing, right
  health label reads "BRAM" in second half. Match the look, not
  the flaws.

## 10. Acceptance checklist (per fighter, then per build)

Per fighter — all must pass before replacing the placeholder GLB:

- [ ] Silhouette/colour/outfit match sheet at 720px; no labels/logos
- [ ] Tris ≤15,000 (target 10–14k), feet y=0, centred XZ, native
      height = §1 target ±2 cm, facing +Z
- [ ] UV atlas + 2048² PBR maps; energy parts separate emissive
- [ ] Rig deforms without candy-wrapper collapse at punch/kick/
      special extremes; clips named per §3, contact in active window
- [ ] Four-view turnaround rendered **from the GLB file**, read and
      compared to sheet; lineup render with all six reads apart
- [ ] In Babylon: screenshot select + fight vs target-refs —
      lighting, rim separation, bloom sources, no blowout
      (SOLA/ORIN/VEXA check), shadow lands on slab
- [ ] Effects: tracer/burst/block-spark/KO in attacker energy
      colour, power-scaled; blocked = chip + sparks, no launch

Per build:

- [ ] Tests green (combat 151/151, WebXR logic 61/61, logic/combo/
      physics suites — see `docs/VERIFICATION.md`)
- [ ] Recorded actual gameplay footage (device or emulator
      screenrecord), labelled with build/version; generated video
      never presented as gameplay
- [ ] Fold7 run + Quest run per `docs/WEBXR_TEST_SCRIPT.md` before
      any AR/lock claim; report template filled
- [ ] Stats untouched (VEXA still flagged assigned-not-locked),
      SFX placeholder status stated until Tor names tweaks
- [ ] Docs updated same commit: AGENTS.md state, VISUAL_BIBLE
      TARGET vs ACTUAL, discrepancies list

## 11. Common failure modes

- **Video-as-source fallacy:** trying to extract models/animation
  from the target video. It is reference only (§9); sheets are
  the model input.
- **Uniform-scale distortion:** shipping a model at wrong native
  height and letting `normalizeModel` stretch it (NYX ×1.36).
  Fix height in Blender.
- **Baked-pose rigging:** auto-rigging the current baked-pose
  low-poly GLBs — deformation will look broken. Rig hero models
  generated in neutral pose.
- **Texture blowout:** SOLA yellow / ORIN white / VEXA silver
  crossing bloom threshold 0.72 under key 2.3 + exposure 1.18.
  Check first screenshot, adjust albedo before touching lights.
- **Dark-on-dark:** NYX/BRAM vanish without the cyan rim (1.5,
  behind). If a port drops the rim, fighters disappear into sky.
- **Label bleed:** sheet text ("NYX", "SKA") baked into generated
  texture; also generator label errors in target art (video "BRAM"
  label). Strip in texture cleanup; flag in refs.
- **Tri-cap blowout:** hero mesh shipped undecimated → APK ANR
  (happened at ~8–9.6k tris/model on select screen before
  backface culling; cap is 15k with culling, stay 10–14k).
- **Two colour systems drifting:** UI colour vs energy colour
  (KAIRO teal/blue, BRAM lime/orange). Pick per fighter, document.
- **Claiming AR lock early:** four-tap + gyro (APK) and untested
  WebXR are not world-lock. Claim only what device footage shows.
- **Pushing binaries through the connector:** GitHub connector is
  UTF-8 text only. GLBs/sheets/renders/APKs go via Tor web/`gh`
  upload or the kickoff pack; docs/code push as text.
- **Stale-doc trust:** handoff/visual-bible lines predate the
  f70678b push and WebXR build in places. Verify against code and
  disk before repeating a status claim.
