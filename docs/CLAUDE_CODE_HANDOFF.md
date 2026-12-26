# Fists of Rage — Claude Code handoff (Babylon build + repo map + AR path)

For: Tor + Claude Code on Tor's PC (TORO). Written 2026-12-26 by Worker D
(independent verifier; see `VERIFICATION.md` in this folder for evidence).
Updated 2026-12-26 by Worker E (Task E): current-state snapshot (§0A),
structure map + production pipeline (§0B), repo-by-repo clone/install
setup commands + priority order (§2), verification command block (§7),
and stale-claim corrections (§8). Existing accurate content preserved.
Build under discussion: `~/workspace/fists-of-rage/babylon/` — copy this
folder to the PC / into the repo before starting. Original fighters only:
KAIRO, VEXA, BRAM, SOLA, NYX, ORIN. **No Capcom assets, characters,
moves, names or sounds — ever, including rebranded.**

## 0. Honest status — what actually ran vs what is a plan

- **Actually ran:** BabylonJS/Babylon.js 9.40.0 (vendored in `vendor/`,
  this build: arena, GLB loading code, procedural animation, materials/
  effects/physics/audio modules, tests 25/25 + 13/13 + 9/9 re-verified).
  Earlier, mrdoob/three.js was wired in the separate `threert/` showcase
  (2026-12-26, procedural whole-body animation, not skeletal) — but its
  WebGL scene was likewise never seen rendering on the build VM (only
  GLB parsing via THREE.GLTFLoader + a HUD screenshot; see §8).
- **Did NOT run:** every other repo in §2. No Unity, Godot, Blender,
  Material Maker, Effekseer, Jolt, Rapier, TRELLIS.2, ComfyUI,
  ACE-Step, Chatterbox, etc. was executed for this build. Where the
  build stands in for one (materials.js ≈ Material Maker, effects.js ≈
  Effekseer, physics.js ≈ Jolt, speechSynthesis ≈ Chatterbox), that is
  procedural Babylon/WebAudio code, named as such in the module docs.
- **Never seen rendering:** the build VM has no WebGL driver
  (`FEATURE_FAILURE_WEBGL_EXHAUSTED_DRIVERS`). First job on the PC is
  simply to look at it (Phase 0 below).
- **Locked stats (Tor, 2026-12-25), do not change:** KAIRO 100/1.00/1.00,
  BRAM 130/0.70/1.40, SOLA 80/1.40/0.80, NYX 95/1.20/1.00,
  ORIN 100/1.00/1.05 (HP/speed/power). **VEXA 90/1.25/1.00 is assigned,
  NOT locked** — Tor decides; keep the select-card flag until he does.
- **SFX are placeholders:** synthesized WAV pack + `speechSynthesis`
  announcer. Tor said "tweak the sounds first" (2026-12-26). Keep
  filenames identical when replacing so no code changes.
- **GitHub push pending Tor's explicit approval.** Repo
  `wilzon409/Fists-of-rage` is still at v1.3.0 (commit 9154abc per
  records); v1.4.0/v1.5.0 and this Babylon build are local only.
  Nothing in this handoff authorizes a push, tag, release, or
  visibility change. Tor created the repo public against his earlier
  private decision — flipping it is his call.

## 0A. Current state snapshot — 2026-12-26 (end of day)

| Lane | State | Evidence / location |
|---|---|---|
| Android APK | **v1.5.0 current** (1,000,267 B, versionCode 8, installs over v1.4.0). Six v2 GLBs bundled (SOLA 9,044 / NYX 10,280 / VEXA 12,504 / KAIRO 12,764 / ORIN 12,948 / BRAM 13,632 tris), locked stats gameplay-affecting, Canvas renderer + two-light rig. Camera preview + four-tap placement + gyro — **not ARCore, not world-locked, not Fold7-tested**. Drift full-round gate still OPEN. SFX pack NOT wired into APK. | `fists-of-rage-v1.5.0.apk`, `v1.5.0-evidence/` (emulator screenshots + genuine screenrecord), `repo/AGENTS.md` version table |
| Babylon web game | **Built today, visually unverified.** Arena + six GLBs + procedural whole-body animation + materials/effects/physics/audio modules. Logic 25/25, physics+modules 13/13, combo 9/9 (re-run by Worker E 2026-12-26). No XR code. ~18 MB uncompressed (vendor 9.6 MB). | `babylon/` (this folder), `fists-of-rage-babylon.zip`, `VERIFICATION.md` |
| threeRT showcase | Built 2026-12-26: Three.js r128 viewer, six v2 GLBs, procedural IDLE/PUNCH/KICK/SPECIAL states. **WebGL scene unseen** (VM has no GL); GLB parse + HUD screenshot only. Not in APK. | `threert/` + `threert/fists-of-rage-threert.zip`, `threert/README.md` |
| GitHub | `wilzon409/Fists-of-rage` still at **v1.3.0 (commit 9154abc)**. v1.4.0 push timed out, retry card declined; v1.4.0 + v1.5.0 + Babylon + threeRT are **local only, pending Tor's fresh explicit go**. Repo is public (Tor created it so); visibility flip is his call. | §0, §6 item 4 |
| Roster / stats | Sheets accepted as concept targets 2026-12-25 (BRAM/SOLA/NYX/ORIN explicitly; all six have sheets + GLBs). Locked: KAIRO 100/1.00/1.00, BRAM 130/0.70/1.40, SOLA 80/1.40/0.80, NYX 95/1.20/1.00, ORIN 100/1.00/1.05. **VEXA 90/1.25/1.00 assigned, NOT locked.** | `repo/FIGHTER_DEFINITIONS.md`, `babylon/js/core.js:11-21` |
| Audio | 10 synthesized placeholder WAVs (`babylon/assets/sfx/`) + `speechSynthesis` announcer. Tor: "tweak the sounds first" — awaiting his per-sound notes. No music, no voices, no whiff sound. APK has no sound wired. | `babylon/modules/AUDIO.md` |

**Explicitly NOT done (do not claim otherwise):**
- WebGL rendering of Babylon game **and** threeRT — never seen anywhere yet.
- Native tools not run: Blender, Unity, Godot, Material Maker, Effekseer,
  Jolt, Rapier, TRELLIS.2, ComfyUI, ACE-Step, Chatterbox, Blockbench,
  Pixelorama, Terrain3D, Recast, Phaser, godogen, both MCP bridges.
  Stand-ins are procedural Babylon/WebAudio code (§2 status key).
- Skeletal animation / rigs / textures on fighters (0 skins, 0 animations
  in every GLB; baked poses, flat base colours + procedural materials).
- Combo module not wired into gameplay; physics impulse model cosmetic-only
  (VERIFICATION.md bugs 2 + 4). Smoke tests false-green without shim (bug 3).
- AR/XR: no WebXR, no ARCore, no Quest build. Nothing is locked/walk-around.
- Fold7 install/play verdict for any version; Quest test; fps measurement.
- GitHub push/tag/release for v1.4.0/v1.5.0/Babylon; VEXA lock; SFX approval.
- GLES Workstream C: draft spec only (`repo/docs/GLES_RENDERER_SPEC.md`).

## 0B. Structure map + production pipeline

### `babylon/` folder (the web game — start here)

```
babylon/
  index.html            154 lines — HUD, select screen, touch buttons,
                        loading overlay; loads vendor + core/hooks/game
  README.md             run/controls/stats/layout (read first)
  VERIFICATION.md       Worker D independent checks + 10 bugs/gaps
  CLAUDE_CODE_HANDOFF.md  this file
  js/core.js            360 lines — PURE logic, no Babylon/DOM: roster +
                        locked stats, moves, hit/block/chip, specials,
                        CPU AI, best-of-3 rounds. Node-testable.
  js/game.js            526 lines — Babylon scene: arena slab/pillars/sky,
                        lights+shadows+bloom, GLB load (ImportMeshAsync),
                        procedural poseFighter(), camera, input, HUD
  js/hooks.js           218 lines — module registry + stubs; loads
                        modules/{effects,physics,materials,audio}.js,
                        merges over stubs, logs "[FOR] modules: ..."
  modules/materials.js  procedural PBR stand-in for Material Maker
  modules/effects.js    particle bursts stand-in for Effekseer
  modules/physics.js    impulse model stand-in for Jolt/Rapier (cosmetic
                        in game; core knockback is authoritative)
  modules/audio.js      WAV playback + speechSynthesis announcer
  modules/combo.js      scaling/callouts — TESTED BUT NOT WIRED (bug 2)
  modules/MODULES.md    Worker B APIs + native integration paths
  modules/AUDIO.md      event→sound map, ACE-Step/Chatterbox plans
  modules/README.md     drop-in interface contract + event list
  modules/tests/        physics.test.cjs (9), modules.test.cjs (4),
                        babylon-smoke.cjs + adapter-smoke.cjs (need shim)
  modules/combo.test.js 9 checks
  tests/logic.test.js   25 checks (node tests/logic.test.js)
  vendor/               babylon.js + babylonjs.loaders.min.js (9.40.0,
                        vendored, no CDN at runtime, ~9.6 MB)
  assets/fighters/      six v2 GLBs (byte-identical to repo/assets/fighters/)
  assets/cards/         six select-card PNGs (renders of the model files)
  assets/sfx/           10 placeholder WAVs (keep filenames when replacing)
```

### Repo + workspace around it

```
fists-of-rage/
  repo/                 local copy of wilzon409/Fists-of-rage (at v1.3.0
                        on GitHub; local tree carries v1.4/v1.5 work)
    AGENTS.md           agent rules + version table (read before touching)
    FIGHTER_DEFINITIONS.md  roster/sheets/locked stats source of truth
    BUILD_BRIEF.md      next work queue    REPO_SETUP.md  layout
    android-app/        dependency-free Java APK (build.sh, no Gradle)
    assets/fighters/    six GLBs (source copies for babylon/ + threert/)
    tools/              build_fighters.py, polish_fighters.py (v1.4.0),
                        upgrade_fighters_v2.py (v1.5.0 sculpt layer)
    docs/               production bible, PHONE_AR_SPEC, GLES spec,
                        EMULATOR_TEST, THREERT, ANDROID_APP
  babylon/              web game (above) — NOT yet in the GitHub repo
  threert/              Three.js showcase (index.html, vendor/ r128,
                        models/ six GLBs) — NOT yet in the GitHub repo
  assets-fighters/      production sheets (.webp) + turnaround renders
  fists-of-rage-v1.5.0.apk   current Android build (+ v1.2.1–v1.4.0 kept)
  v*-evidence/          emulator screenshots/footage/logs per version
  repo-pack/            agent repo pack (docs mirror; repo/ wins on conflict)
```

### Production pipeline (sheet → shipped fighter)

```
1. SHEET        Tor-approved production sheet (assets-fighters/*.webp).
                Optional future: ComfyUI turnaround generation (§2).
2. MODEL        Meshy/Krypto render from sheet (Tor's lane, quality jump)
                OR TRELLIS.2 image-to-3D on TORO (§2) OR current
                procedural tools/upgrade_fighters_v2.py GLBs (today).
3. CLEANUP      Blender (via mcp-for-blender): decimate ~10–14k tris,
                origin at feet y=0, palette vs sheet, UV unwrap,
                strip text labels/logos per FIGHTER_DEFINITIONS notes.
                Blockbench for quick tweaks only.
4. RIG+ANIMATE  Blender Rigify + weight paint; clips: idle/walk/punch/
                kick/block/hit/KO/special. Export GLB w/ skeleton+clips.
                (Today: no rig — procedural whole-body motion instead.)
5. MATERIALS    Material Maker PBR graphs → albedo/rough/metal/normal
                maps → Babylon PBR. (Today: modules/materials.js
                procedural role textures, API stays the same.)
6. EFFECTS      Effekseer .efk + EffekseerForWeb behind spawnHit API.
                (Today: modules/effects.js Babylon particle bursts.)
7. PHYSICS      Decide authority first (§1 Phase 1): core knockback
                (today) vs Jolt/Rapier WASM impulse model (pick ONE).
8. AUDIO        Tor-approved SFX (same filenames) → ACE-Step music →
                Chatterbox/recorded voices with consent (§2, AUDIO.md).
9. GAME         Babylon web build (today) → WebXR tabletop (§3 Stage 1)
                → native ARCore APK (Godot or Unity, §3 Stage 2)
                → Quest passthrough/VR (§3 Stage 3).
10. GATE        Tor multi-tier review vs sheet (round 1 always rejected),
                tests green (§7), device footage from the running game.
                No stage is "done" on screenshots of a target render.
```


## 1. Afternoon Claude Code polish phase (ordered)

Run in order; each step ends with its acceptance check. Keep
`js/core.js` pure (no Babylon/DOM) so Node tests keep working.

**Phase 0 — See it (30 min, blocker for everything else)**
1. `cd babylon && python3 -m http.server 8931`; open on PC browser and
   Fold7 Chrome (`http://<PC-LAN-IP>:8931`). Screenshot select screen,
   fight start, hit/block/special/KO. Note console errors; confirm the
   `[FOR] modules:` log line shows all four modules (not stubs).
2. Play a full best-of-3 vs CPU on each difficulty; test keyboard +
   touch, pause (P), mute (M), rematch, change fighter.
   *Accept:* renders on both, no console errors, match completes.

**Phase 1 — Fix verifier findings (VERIFICATION.md bugs 2–4, 7)**
3. Wire `modules/combo.js` into core.js as the single combo system
   (scaling + callouts + blocked-ends-combo) OR delete combo.js and
   keep core counting. One source of truth; update tests either way.
4. Decide physics authority: keep core knockback (document physics.js
   as cosmetic debris) or adopt the impulse model and reconcile chip
   damage (core 12% vs physics 8%) + re-tune. Do not silently change
   gameplay numbers.
5. Commit a test harness: `package.json` with scripts
   (`test:logic`, `test:modules`, `test:combo`, `test:smoke`) and the
   `@babylonjs/core` → vendored-Babylon shim (or npm devDependency
   pinned to 9.40.0). Make smoke SKIP exit non-zero under CI.
   *Accept:* one command runs 25+13+9+2 smokes green from clean clone.

**Phase 2 — Feel + presentation polish**
6. Tune from Phase 0 notes: camera framing/follow/shake, hitstop,
   walk speed vs arena width (halfWidth 5.2), jump arc, special
   ranges, CPU difficulty curve. Change one variable at a time;
   re-run logic tests after each.
7. Materials pass on device: weave scale (`uvScale`), energy glow
   intensity, CPU tint legibility in mirror matches, bloom threshold.
   Screenshot before/after per fighter.
8. HUD/select polish: health ghost-bar timing, combo label, VEXA flag
   visibility, touch button size/opacity on Fold7 (unfolded + folded),
   safe-area insets, landscape lock prompt.
9. Performance: measure fps on Fold7 (Babylon `engine.getFps()` debug
   overlay behind `?debug=1`); cap `hardwareScalingLevel`, shadow map
   2048→1024 if needed, lazy-load GLBs (selected + CPU only) instead
   of all six; enable gzip on the host if deployed.
   *Accept:* sustained ≥50 fps on Fold7 during specials; first load
   acceptable on home Wi-Fi; before/after screenshots filed.

**Phase 3 — Audio pass (after Tor's tweak notes)**
10. Replace placeholder WAVs in place (same filenames), add whiff
    sound, loudness-normalize, test AudioContext unlock on first tap
    on Fold7 Chrome. Keep announcer placeholder until voice decision.
    *Accept:* Tor approves each sound or lists tweaks; no clipping.

**Phase 4 — Package (only on Tor's go)**
11. Decide distribution: static host vs zip vs Android wrapper (see
    AR path). If GitHub: Tor approves push explicitly, then push
    Babylon folder + docs, verify remote, tag only if Tor says so.

## 2. Repo map — each repo Tor listed: used now vs integrate later

Status key: **USED NOW** = actually ran for Fists. **LATER** = plan
only, with exact steps. Check each repo's license/terms at integration
time before any public/commercial release; record versions used.

**Setup conventions (apply to every repo below):** clone third-party
repos OUTSIDE the game repo, e.g. `C:\dev\tools\<repo>` on TORO — never
vendor a whole tool into `wilzon409/Fists-of-rage`. Pin what you install
(`git rev-parse HEAD` / release tag) in a `TOOLS_VERSIONS.md` note with
the date + license. Commands below are the standard clone/install entry
point; **each repo's own README is authoritative** for its current
install steps (these were not run on the build VM — do not report a
tool as working until its accept check below passes on TORO). Python
tools get their own venv/conda env; GPU tools (TRELLIS.2, ComfyUI,
ACE-Step, Chatterbox) need TORO's GPU/VRAM confirmed first (records say
RTX 5070 Ti 16 GB, unconfirmed by Tor).

**Priority order (do in this sequence; skip engine-choice items until
Tor picks a route):**

| # | Repo | Why this order |
|---|---|---|
| P0 | BabylonJS/Babylon.js | Already the game; Phase 0 visual check first |
| P1 | ahujasid/mcp-for-blender | Biggest quality unlock: rigs + real limb animation |
| P1 | Donchitos/Claude-Code-Game-Studios | Workflow for the afternoon polish phase itself |
| P2 | microsoft/TRELLIS.2 + Comfy-Org/ComfyUI | Sheet→model asset lane (Meshy alternative/augment) |
| P2 | RodZill4/material-maker | Real PBR maps replacing procedural stand-in |
| P2 | effekseer/Effekseer | Native VFX replacing particle stand-in |
| P2 | dimforge/rapier **or** jrouwe/JoltPhysics | Pick ONE after Phase 1 physics decision |
| P2 | JannisX11/blockbench | Quick model tweaks between Blender sessions |
| P3 | ACE-Music/ACE-Step-1.5 | Music, after Tor briefs + SFX tweaks land |
| P3 | resemble-ai/chatterbox | Voices, consent-gated, after announcer decision |
| P3 | Orama-Interactive/Pixelorama + phaserjs/phaser | Only if Tor approves a 2D mode |
| P4 | godotengine/godot + htdt/godogen + TokisanGames/Terrain3D | Only if Godot route chosen for native AR |
| P4 | CoplayDev/unity-mcp | Only if Unity route chosen for native AR/Quest |
| P5 | recastnavigation/recastnavigation | Only if modes outgrow 1v1 arena |
| — | mrdoob/three.js | Reference/fallback only; do not run two web engines |

### Donchitos/Claude-Code-Game-Studios — LATER (workflow, not runtime)
Setup:
```powershell
git clone https://github.com/Donchitos/Claude-Code-Game-Studios.git C:\dev\tools\Claude-Code-Game-Studios
# then follow its README; copy only adopted templates into the game repo
```
Plugs in: process only — task templates/review gates around §1 phases.
What: Claude Code agent/studio workflow templates for game dev.
Steps: 1) Clone on TORO; read its README/setup. 2) Adopt only the
pieces that fit (roles, task templates, review gates) into this repo's
`AGENTS.md`/`.muse/` — do not vendor the whole thing blindly.
3) Trial on one Phase 1 task; keep if it speeds work without
over-claiming. *Accept:* one task completed through the workflow with
tests + screenshots attached. Risk: process overhead; it produces no
game assets by itself.

### CoplayDev/unity-mcp — LATER (only if Unity route chosen)
Setup:
```powershell
git clone https://github.com/CoplayDev/unity-mcp.git C:\dev\tools\unity-mcp
# requires Unity LTS + Android/Quest modules installed first;
# add its package to a NEW Unity project + register MCP server per README
```
Plugs in: replaces Babylon lane entirely if Unity route (§3 Stage 2C) is picked.
What: MCP bridge letting an AI agent drive Unity Editor.
Steps: 1) Decide Unity is wanted (Quest/native AR is its main pull;
see §3). 2) Install Unity LTS + Android/Quest modules on TORO.
3) Follow unity-mcp README: add package to a new Unity project, run
its MCP server, register in Claude Code MCP config. 4) Import the six
GLBs (glTFast), rebuild arena/HUD, port core.js logic to C# with the
same locked stats + tests. *Accept:* agent creates a scene object via
MCP; fighters load; a round plays in Editor. Risk: full engine port —
days, not an afternoon. Do not start until Tor picks Unity over
Babylon/Godot.

### ahujasid/mcp-for-blender — LATER (high value: rigging/animation)
Setup:
```powershell
git clone https://github.com/ahujasid/mcp-for-blender.git C:\dev\tools\mcp-for-blender
# install Blender first; then addon + MCP server per its README,
# register the server in Claude Code's MCP config, restart Claude Code
blender --version   # confirm Blender present (records say 5.1)
```
Plugs in: pipeline steps 3–4 (cleanup/rig/animate) → new GLBs into `babylon/assets/fighters/`.
What: MCP bridge letting an AI agent drive Blender.
Steps: 1) Install Blender on TORO (records say Blender 5.1 present —
confirm). 2) Install mcp-for-blender addon + server per its README;
register in Claude Code. 3) First jobs: import a v2 GLB, add a humanoid
rig (Rigify), weight-paint, author idle/walk/punch/kick/block/hit/KO
clips, export GLB with skeleton+animations. 4) Repeat per fighter;
swap GLBs in `assets/fighters/`; switch game.js from procedural
whole-body motion to `AnimationGroup` playback with procedural fallback.
*Accept:* one fighter (KAIRO) punches with actual arm movement in the
Babylon build; tri count/feet-at-y=0 re-verified. This is the single
biggest quality unlock. Risk: auto-rig quality on baked-pose low-poly;
expect manual cleanup per fighter.

### htdt/godogen — LATER (only if Godot route chosen)
Setup:
```powershell
git clone https://github.com/htdt/godogen.git C:\dev\tools\godogen
# follow its README; Godot must be installed first (see godotengine/godot)
```
Plugs in: scaffolding only, inside a future Godot port; never overwrites Babylon build.
What: AI-assisted Godot game generation tooling.
Steps: 1) Only relevant if Tor picks Godot (see godotengine/godot).
2) Clone, read README, generate a throwaway prototype scene to judge
output quality. 3) If kept, use it for scaffolding only; gameplay
logic still ported by hand from core.js with locked stats.
*Accept:* prototype runs in Godot; decision recorded keep/drop.
Risk: generated code quality; never let it overwrite the Babylon build.

### mrdoob/three.js — USED EARLIER (threert), not in this build
Setup (already vendored in `threert/vendor/`, r128 — no install needed):
```powershell
git clone https://github.com/mrdoob/three.js.git C:\dev\tools\three.js
# or: npm install three   (only if reviving the Three.js lane)
```
Plugs in: `threert/` showcase / quick model checks; reference only.
Ran 2026-12-26 in `threert/` showcase (vendored three.min.js +
GLTFLoader, procedural animation). Role now: fallback/reference only.
Steps if revived: reuse threert viewer for quick model checks; do not
maintain two game engines in parallel. *Accept:* N/A unless Tor
redirects the web build to Three.js.

### BabylonJS/Babylon.js — USED NOW (this build, 9.40.0 vendored)
Setup (already vendored 9.40.0 in `babylon/vendor/` — no install needed to play):
```powershell
git clone https://github.com/BabylonJS/Babylon.js.git C:\dev\tools\Babylon.js
# optional npm route for tests/tooling, pinned to the vendored version:
npm install --save-dev @babylonjs/core@9.40.0 @babylonjs/loaders@9.40.0
```
Plugs in: the game itself (`babylon/index.html` script tags) + WebXR (§3 Stage 1).
Role: primary web engine + WebXR path (§3). Steps: keep vendored
pin; upgrade only deliberately (download release, re-run all tests +
smokes, screenshot diff). Use Babylon docs for WebXR default
experience, GlowLayer, and performance tooling (Inspector, Spector).
*Accept:* current — tests green; rendering acceptance is Phase 0.

### phaserjs/phaser — LATER (2D only; low priority)
Setup:
```powershell
git clone https://github.com/phaserjs/phaser.git C:\dev\tools\phaser
# or in a separate phaser/ folder: npm install phaser
```
Plugs in: optional 2D companion mode reusing `js/core.js` logic unchanged.
What: 2D HTML5 game framework. Fit: a 2D companion (menus, a
Pixelorama-sprite mode, marketing mini-game), not the 3D fighter.
Steps: 1) Only if Tor wants a 2D mode. 2) `npm i phaser`, scaffold
separate `phaser/` folder, reuse core.js logic unchanged, sprites
from Pixelorama (below). *Accept:* 2D round playable with locked
stats. Risk: scope creep; do not port the 3D game to Phaser.

### godotengine/godot — LATER (alternative engine decision)
Setup:
```powershell
git clone https://github.com/godotengine/godot.git C:\dev\tools\godot
# normally: install the Godot 4.x editor binary + export templates +
# Android SDK per its README/docs instead of building the engine
godot --version
```
Plugs in: alternative native route (§3 Stage 2B) — full port of core logic + GLBs.
What: open-source engine; strong Android/Quest export story.
Steps: 1) Tor decision vs Babylon-web vs Unity. 2) Install Godot 4.x
+ export templates + Android SDK on TORO. 3) Import GLBs, rebuild
arena/HUD in GDScript/C#, port core.js + tests, export APK, test on
Fold7. *Accept:* APK installs on Fold7, round plays at target fps.
Risk: full port; Terrain3D/Pixelorama pair with this route.

### microsoft/TRELLIS.2 — LATER (asset generation, PC GPU)
Setup:
```powershell
git clone https://github.com/microsoft/TRELLIS.2.git C:\dev\tools\TRELLIS.2
# GPU tool: follow its README exactly (CUDA/PyTorch env, model weights);
# confirm TORO GPU/VRAM before starting the download
nvidia-smi
```
Plugs in: pipeline step 2 — sheet image → GLB → Blender cleanup → game.
What: image-to-3D generation model. Fit: new fighters/props/arena
pieces from Tor's reference sheets, replacing/augmenting Meshy lane.
Steps: 1) Confirm TORO GPU/VRAM (records say RTX 5070 Ti 16 GB —
unconfirmed by Tor; verify before promising). 2) Clone repo, follow
its install (CUDA/PyTorch), run one sheet image → GLB. 3) Clean up in
Blender (decimate to ~10–14k tris, fix origin/feet, palette-check vs
sheet), then rig via mcp-for-blender path. 4) Human review vs sheet
before it enters the game — Tor's multi-tier rule applies.
*Accept:* one generated prop/fighter passes sheet comparison + loads
in Babylon. Risk: output topology/UVs, license of model+outputs —
check before commercial use.

### TokisanGames/Terrain3D — LATER (Godot-only terrain)
Setup:
```powershell
git clone https://github.com/TokisanGames/Terrain3D.git C:\dev\tools\Terrain3D
# Godot addon: copy/enable inside a Godot project per its docs
```
Plugs in: outdoor arena stages, Godot route only; no Babylon use.
What: terrain system for Godot. Fit: outdoor arena stages if Godot
route chosen; no use in Babylon build. Steps: 1) Godot project exists.
2) Install Terrain3D addon per its docs, sculpt one arena stage,
collision + nav, export test on Fold7. *Accept:* stage loads, fighters
grounded correctly, fps held. Risk: irrelevant until Godot decision.

### RodZill4/material-maker — LATER (native PBR authoring)
Setup:
```powershell
git clone https://github.com/RodZill4/material-maker.git C:\dev\tools\material-maker
# normally: install the Material Maker release binary per its README
```
Plugs in: pipeline step 5 — exported PBR maps replace `modules/materials.js` procedural textures.
What: procedural material authoring (the tool materials.js stands in
for). Steps (from `modules/MODULES.md`, summarized): 1) Install
Material Maker on TORO. 2) Rebuild each role graph from
`MATERIAL_NODE_GRAPH` in materials.js. 3) Export 512²/1024² albedo/
roughness/metallic/normal per role. 4) Wire into Babylon PBR
(albedo gammaSpace, pack roughness→G/metallic→B), replace
`createRoleTextures()` output, API unchanged. 5) Real UV unwrap in
Blender first for best results. *Accept:* before/after screenshots;
no emissive/hit-flash regression. Risk: box-UV seams until re-unwrapped.

### JannisX11/blockbench — LATER (quick model edits)
Setup:
```powershell
git clone https://github.com/JannisX11/blockbench.git C:\dev\tools\blockbench
# normally: install the Blockbench desktop release per its README
```
Plugs in: pipeline step 3 quick edits; GLB in/out, re-run GLB checks after.
What: low-poly 3D editor. Fit: fast tweaks to fighter/prop meshes,
blockout stages, checking GLB proportions. Steps: 1) Install
Blockbench. 2) Import GLB, edit, export GLB, re-run GLB checks
(tris/skins/feet) + load in Babylon. *Accept:* edited model in game
with no scale/origin drift. Risk: rig/animation export limits vs
Blender — Blender stays the rigging tool.

### jrouwe/JoltPhysics — LATER (native physics, WASM or engine)
Setup:
```powershell
git clone https://github.com/jrouwe/JoltPhysics.git C:\dev\tools\JoltPhysics
# web route: npm install jolt-physics   (WASM build)
# native route: build from repo per its README (CMake)
```
Plugs in: pipeline step 7 — replaces `modules/physics.js` impulse core if adopted.
What: physics engine (physics.js stands in for it). Steps (from
MODULES.md): 1) `npm i jolt-physics` (WASM) or build from repo with
Emscripten. 2) PhysicsSystem gravity (0,−22,0); fighter = capsule/
CharacterVirtual, mass from roster; arena walls at ±5.2. 3) Map
`applyHit` → `AddImpulse` (block scaling stays in game logic),
`step` → `physicsSystem.Update`. Keep MOVES/ROSTER/result shape.
4) True ragdoll only after fighters have rigs. *Accept:* launch/
bounce/wall-splat tests ported and green; gameplay feel A/B vs core
knockback with Tor. Risk: WASM payload + tuning time; only adopt if
impulse gameplay is actually wanted (Phase 1 decision).

### dimforge/rapier — LATER (alternative physics, easier web fit)
Setup:
```powershell
git clone https://github.com/dimforge/rapier.git C:\dev\tools\rapier
# web route: npm install @dimforge/rapier3d-compat
```
Plugs in: pipeline step 7 alternative to Jolt — pick one, delete the other plan.
What: Rust physics with JS/WASM bindings (`@dimforge/rapier3d`).
Fit: same job as Jolt, simpler npm integration in Babylon web build.
Steps: 1) `npm i @dimforge/rapier3d-compat` (or vendored WASM).
2) World gravity −22, dynamic capsule per fighter, static arena
colliders. 3) Same applyHit/step mapping as Jolt path. 4) Pick ONE
of Jolt/Rapier after a one-day spike each max; delete the other plan.
*Accept:* same ported physics tests green. Risk: determinism/perf on
Fold7 — measure, don't assume.

### effekseer/Effekseer — LATER (native VFX authoring)
Setup:
```powershell
git clone https://github.com/effekseer/Effekseer.git C:\dev\tools\Effekseer
# install the Effekseer editor release + EffekseerForWeb runtime per README
```
Plugs in: pipeline step 6 — `.efk` effects behind `modules/effects.js` spawnHit API.
What: particle-effect editor + EffekseerForWeb runtime (effects.js
stands in for it). Steps (from MODULES.md): 1) Install Effekseer.
2) Author punch/kick/block/special/KO `.efk` effects. 3) Add
EffekseerForWeb (JS+WASM) sharing Babylon's GL context; render order
Babylon → Effekseer. 4) Swap behind `spawnHit` API; keep effects.js
as fallback. *Accept:* KO effect visibly better than current bursts
in side-by-side capture; fps held on Fold7. Risk: GL-context sharing
bugs; test on device early.

### recastnavigation/recastnavigation — LATER (navmesh; low priority)
Setup:
```powershell
git clone https://github.com/recastnavigation/recastnavigation.git C:\dev\tools\recastnavigation
# Babylon route needs no clone: use Babylon's RecastJSPlugin (navigation plugin)
```
Plugs in: CPU navmesh only if modes outgrow the 1v1 slab; not needed today.
What: navmesh generation/pathfinding. Fit: only if modes grow beyond
1v1 arena (CPU roaming stages, 2v2, story mode). Steps: 1) Define a
mode that needs navigation. 2) Use Recast via Babylon's navigation
plugin (`RecastJSPlugin`) or native build for Godot/Unity route.
3) Bake arena navmesh, CPU steering tests. *Accept:* CPU navigates
stage obstacles without sticking. Risk: none now — simply not needed
for a 1v1 slab; do not integrate speculatively.

### Comfy-Org/ComfyUI — LATER (image pipeline on TORO)
Setup:
```powershell
git clone https://github.com/Comfy-Org/ComfyUI.git C:\dev\tools\ComfyUI
cd C:\dev\tools\ComfyUI
# GPU tool: create its Python env + install requirements per its README;
# save workflows/seeds into the game repo (assets/prompts/) for reproducibility
nvidia-smi
```
Plugs in: pipeline step 1 — sheets/card art/backdrops feeding TRELLIS.2/Blender.
What: node-based image generation. Fit: production sheets, card art,
arena backdrops, texture variants — feeding TRELLIS.2/Blender.
Steps: 1) Install ComfyUI on TORO (GPU check as TRELLIS.2).
2) Build one workflow: sheet-style turnaround from Tor's references,
fixed seed/settings saved in repo (`assets/prompts/`). 3) Human
review vs character definitions; no sheet enters production without
Tor approval. *Accept:* one approved sheet/card produced end-to-end
with reproducible workflow file. Risk: likeness/consistency drift;
model licenses per checkpoint.

### Orama-Interactive/Pixelorama — LATER (2D sprite art)
Setup:
```powershell
git clone https://github.com/Orama-Interactive/Pixelorama.git C:\dev\tools\Pixelorama
# normally: install the Pixelorama release binary per its README
```
Plugs in: 2D sprites/icons for the optional Phaser mode; style test one fighter first.
What: pixel-art editor. Fit: Phaser 2D mode sprites, HUD icons,
retro select-screen art. Steps: 1) Install Pixelorama. 2) Draw/export
sprite sheets (PNG + JSON atlas) for one fighter as a style test.
3) Tor approves style before doing all six. *Accept:* one fighter
idle/punch/kick cycle in a Phaser test scene. Risk: only worth it if
2D mode is approved.

### ACE-Music/ACE-Step-1.5 — LATER (music generation; plan in AUDIO.md)
Setup:
```powershell
git clone https://github.com/ACE-Music/ACE-Step-1.5.git C:\dev\tools\ACE-Step-1.5
# GPU tool: Python env + model weights per its README; Tor briefs first
nvidia-smi
```
Plugs in: pipeline step 8 — menu/fight loops (OGG) into a new music channel in `modules/audio.js`.
What: text-to-music model. Not run; no music files exist. Steps:
1) Tor green-lights + briefs (menu ~100 BPM synthwave, fight ~140 BPM
electronic/rock instrumental, victory/KO stings). 2) Install/run per
repo docs on TORO; generate, export WAV masters → loop-ready OGG.
3) Trim loop points, normalize ≈−14 LUFS, loop-test 4×. 4) Add music
channel to audio.js (`playMusic`/`stopMusic`, crossfade) — not
implemented yet. 5) Confirm model/license terms at generation time.
*Accept:* Tor approves loops in game; no lyric/voice likeness issues.

### resemble-ai/chatterbox — LATER (voices; consent-gated, plan in AUDIO.md)
Setup:
```powershell
git clone https://github.com/resemble-ai/chatterbox.git C:\dev\tools\chatterbox
# GPU tool: Python env + model weights per its README; CONSENT FIRST (§2)
nvidia-smi
```
Plugs in: pipeline step 8 — announcer/fighter voice files in `assets/voice/`, TTS fallback kept.
What: voice cloning/TTS. Not run; announcer is `speechSynthesis`
placeholder. Steps: 1) **Consent first** — clone only Tor's own voice
or a consenting voice actor; never a celebrity/commercial announcer.
2) Record 10–30 s clean reference per voice (spec in AUDIO.md).
3) Generate line list (Round 1/2/3, Fight, K.O., Time up, "<NAME>
wins", fighter barks). 4) Export `assets/voice/**`, normalize, wire
file-first playback in audio.js with TTS fallback. *Accept:* Tor
approves announcer in game on Fold7. Risk: uncanny/quality variance;
keep TTS fallback.


## 3. AR/XR path — Babylon WebXR first → native ARCore Android → Quest

Current state: **no XR code exists.** The Android v1.5.0 app is camera
preview + four-tap placement + gyro, **not ARCore world-lock**, and is
not Fold7-tested. Do not describe any current build as locked,
walk-around, or AR until the acceptance criteria below are met on
device with recorded footage.

### Stage 1 — Babylon WebXR (browser, fastest proof)
Goal: arena anchored in real space from the browser; no app install.
1. Serve over **HTTPS** (WebXR requires secure context; localhost is
   exempt for desktop testing, Fold7 LAN IP is not — use a tunnel,
   mkcert + LAN cert, or a static host with HTTPS).
2. In game.js, add `scene.createDefaultXRExperienceAsync` with
   `uiOptions: { sessionMode: 'immersive-ar' }` (fall back to
   `immersive-vr`/flat if AR unsupported), `optionalFeatures: true`.
   Add an "Enter AR" button shown only if
   `navigator.xr.isSessionSupported('immersive-ar')`.
3. Enable hit-test + anchors features
   (`WebXRHitTest`, `WebXRAnchorSystem`): reticle on detected plane,
   tap to place arena slab (scale slab to ~1.2 m tabletop first;
   room-scale 10.4 m arena is a later option), anchor it so it stays
   put while walking around.
4. Keep core.js logic untouched; only the arena root transform +
   camera come from XR. HUD moves to in-scene Babylon GUI or stays
   DOM outside XR (DOM HUD is not visible in immersive session —
   plan GUI health bars).
5. Input in AR: touch buttons don't exist in immersive mode — use
   on-screen (GUI) buttons via pointer, or gamepad (Fold7 + Bluetooth
   controller), or tap-to-attack scheme Tor approves.
*Accept:* on Fold7 Chrome, arena places on a table, stays locked
while Tor walks 360° around it (recorded video), a round plays,
fps reported. If Chrome/Android WebXR AR is unavailable on the
Fold7, record that fact and go straight to Stage 2.

### Stage 2 — Native ARCore Android (the real phone product)
Goal: installable APK, true world-lock, plane detection, light
estimation — the Instagram-headset-example quality bar Tor set.
Pick ONE route with Tor before building:
- **Route A (web tech in app):** wrap Babylon build (Capacitor/
  Trusted Web Activity won't give ARCore; a WebView + ARCore bridge
  is custom work). Only choose if a maintained Babylon+ARCore bridge
  is verified working in a spike first.
- **Route B (Godot):** Godot 4 + ARCore plugin (or OpenXR Android),
  port core.js logic, GLBs, HUD. Pairs with Terrain3D/Pixelorama.
- **Route C (Unity):** Unity + AR Foundation (ARCore) — most mature
  phone-AR path, pairs with unity-mcp; heaviest install/licence
  check. Also the smoothest Quest path (Stage 3 reuses the project).
Steps (any route): 1) Spike: empty scene, plane detection + tap-to-
place cube, APK on Fold7, walk-around lock video. 2) Port arena +
two fighters + core logic; tabletop scale default, pinch to resize,
two-finger rotate. 3) Controls: on-screen buttons + gamepad support.
4) Performance pass: target 60 fps, thermal check over a full match.
5) Signed release APK/AAB; sideload instructions for Tor.
*Accept:* Tor installs APK on Fold7 unaided, places arena on his
table, walks around it locked, plays best-of-3 vs CPU, fps + battery/
heat reported, recorded gameplay footage (not generated video).

### Stage 3 — Quest (VR/AR headset)
1. Fastest: Stage 1 WebXR build opened in Quest Browser
   (`immersive-vr` arena mode, `immersive-ar` passthrough if
   supported) — controllers map punch/kick/block/special.
2. Native: same Unity/Godot project as Stage 2 exported to Quest
   (OpenXR), passthrough tabletop mode + full-VR arena mode.
3. Comfort: fixed arena, no artificial locomotion by default,
   72/90 Hz target, guardian-safe scale options.
*Accept:* Tor plays a full match on Quest in passthrough tabletop
and/or VR arena; controllers responsive; no motion sickness
complaints; footage captured from headset.

### AR/XR acceptance gates (all must pass before any "locked" claim)

1. **Footage standard:** recorded video from the running build on the
   real device (Fold7 screen-record / Quest capture) — never generated
   video, never a screenshot slideshow, never the emulator alone.
2. **Walk-around lock:** arena placed on a real table; camera walks a
   full 360° around it plus closer/farther; slab stays anchored to the
   table (no swimming/drift beyond small correction), fighters stay
   on-slab for a full round (this also closes the v1.2.2 drift gate).
3. **Playable in place:** full best-of-3 vs CPU completed in AR with
   the shipped controls; health/meter/combo readable in-session.
4. **Performance:** fps reported from device (≥50 sustained, 60
   target), no thermal shutdown over a full match, battery drain noted.
5. **Unaided install:** Tor installs/opens it himself from the
   delivered file/link using only the written instructions.
Until gates 1–3 pass on Fold7, every delivery message says plainly:
"not ARCore/world-locked yet" (or the exact stage reached).

## 4. Production-ready grade checklist

Grade today: **playable-prototype candidate, visually unverified.**
Not production-ready. All boxes must be checked with evidence
(screenshots/footage/test output), not assertions:

- [ ] Renders on Fold7 Chrome + desktop; zero console errors
- [ ] Full best-of-3 completable: select → rounds → KO/time-up →
      rematch/change fighter, all difficulties
- [ ] Touch + keyboard + gamepad controls verified on device
- [ ] ≥50 fps sustained on Fold7 (60 target), thermal OK full match
- [ ] Skeletal animation (rigged GLBs) or Tor explicitly accepts
      procedural whole-body as the shipped style
- [ ] Fighters visually match production sheets (Tor's multi-tier
      review; round 1 always rejected per his rule)
- [ ] Combo system single-sourced and wired; physics authority decided
- [ ] Final SFX (Tor-approved, placeholders replaced), music decision,
      announcer decision (TTS vs recorded/Chatterbox with consent)
- [ ] VEXA stats locked by Tor; flag removed only then
- [ ] Locked stats unchanged everywhere; tests green from clean clone
      with one command (logic/modules/combo/smokes, no false-green)
- [ ] Audio unlock, mute, pause, resize/rotate, fold/unfold handled
- [ ] Payload/loading acceptable (compression, lazy GLB load, progress)
- [ ] No Capcom content; licenses recorded for engine/tools/models/
      generated assets; original-content statement in README
- [ ] AR claims match reality: "locked/walk-around" only after
      Stage 1/2 acceptance footage exists
- [ ] Distribution decided; GitHub push/tag/release only on Tor's
      explicit approval, remote verified after push
- [ ] Version number, changelog, and rollback copy of previous build

## 5. What Tor must test (Fold7 / Quest) — device test script

Fold7 (Babylon web build, ~15 min):
1. Open the served URL in Chrome. Does the select screen appear?
   Screenshot it. Any error text? (Exact wording helps.)
2. Pick each fighter once (or at least KAIRO + BRAM + VEXA): does the
   model look like the card? Note anything broken (missing parts,
   wrong colours, floating/sunk feet, glow too strong).
3. Play one full best-of-3 on Normal with touch buttons: move, jump,
   block, punch, kick, special at half meter. Do buttons respond?
   Does sound start after first tap? Announcer audible?
4. Feel: fps smooth or choppy during specials/KO? Phone heating?
   Folded vs unfolded layout OK? Landscape?
5. VEXA: confirm 90/1.25/1.00 or give new numbers.
6. SFX: which of the 10 sounds to tweak/replace first?
7. Report: screenshots/video if possible + plain verdict per item.
   Silence will not be treated as acceptance.

Quest (only when Stage 1/3 build exists): install/open, place arena,
walk around it, controller mapping, comfort, fps, passthrough
quality. Not testable yet — no XR build exists today.

## 6. Open decisions for Tor (ask once, don't chase)

1. VEXA stats lock. 2. SFX tweak list. 3. Engine route for native AR
(Godot vs Unity vs stay web). 4. GitHub push approval for v1.4.0/
v1.5.0/Babylon + repo visibility. 5. Music/voice go-ahead
(ACE-Step/Chatterbox) and whose voice. 6. Rigging priority: KAIRO
first via Blender, then roster.

## 7. Verification commands (run from `babylon/`; all must pass)

```powershell
# syntax-check every game/module/test file (14 files, vendor excluded)
Get-ChildItem js,modules,tests -Recurse -Include *.js,*.cjs |
  ForEach-Object { node --check $_.FullName }
# (bash equivalent: for f in js/*.js modules/*.js tests/*.js modules/tests/*.cjs; do node --check "$f"; done)

node tests/logic.test.js            # expect: 25 passed, 0 failed
node modules/tests/physics.test.cjs # expect: 9 pass
node modules/tests/modules.test.cjs # expect: 4 pass  (physics+modules = 13/13)
node modules/combo.test.js          # expect: All 9 checks passed
node modules/tests/babylon-smoke.cjs  # WARNING: prints SKIP + exit 0
node modules/tests/adapter-smoke.cjs  # unless @babylonjs/core resolves
                                      # (VERIFICATION.md bug 3 — fix in
                                      # Phase 1; SKIP is NOT a pass)

# run the game (GLB fetch needs HTTP; file:// will not work)
python3 -m http.server 8931
# PC: http://localhost:8931   Fold7 (same Wi-Fi): http://<PC-LAN-IP>:8931
# WebXR/AR later needs HTTPS (§3 Stage 1) — plain LAN HTTP is flat-only.

# quick asset sanity (optional): six GLBs present, ~0.8–1.2 MB each
Get-ChildItem assets\fighters\*.glb, assets\sfx\*.wav, assets\cards\*.png
```

Worker E re-ran the node checks above on 2026-12-26: `node --check`
clean on all files, logic 25/25, physics 9/9, modules 4/4, combo 9/9,
smoke SKIP-with-exit-0 reproduced (bug 3 still open). Rendering/fps/
touch/audio-unlock can only be verified on TORO + Fold7 (Phase 0, §5).

## 8. Stale-claim corrections (found during Worker E update)

1. **threeRT "ran"** (§0, earlier wording): corrected — its WebGL scene
   was never seen; only GLB parsing + HUD screenshot (`threert/README.md`
   honest blocker). Same visual-unverified status as Babylon.
2. **`modules/MODULES.md` "Babylon 7.54 NullEngine"**: stale — vendored
   Babylon is 9.40.0 and smokes pass on 9.40.0 via shim
   (VERIFICATION.md bug 7). Fix the doc when touching MODULES.md.
3. **`babylon/README.md` "template clone + material clone + shadow
   casters OK"**: no re-runnable test file in the build backs this
   (clone code exists at `js/game.js:223-230`). Treat as unverified
   until a test or Phase 0 screenshot covers it.
4. **`repo/AGENTS.md` roster/quality lines** still describe v1.4.0 tri
   counts and "no textures/faces/hair detail": superseded by v1.5.0
   (faces/hair/fingers added, tris in §0A; still no textures/rig).
   Its in-app-title line ("v1.3.0") likewise predates v1.4.0/v1.5.0.
   Not edited here — fix in the repo when Tor approves the push.
5. **No other stale claims found in this handoff**: locked stats, VEXA
   assigned-not-locked, SFX placeholder status, push-pending status,
   test counts, and "no XR code" all re-verified against disk
   2026-12-26.
