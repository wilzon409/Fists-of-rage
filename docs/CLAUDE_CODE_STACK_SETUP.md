# Fists of Rage — Claude Code + Stack Setup

Written 2026-12-26 for Tor + Claude Code on TORO (Tor's PC; repos record
RTX 5070 Ti 16 GB — unconfirmed by Tor in chat). Companion docs:
`CLAUDE_CODE_HANDOFF.md` (state, pipeline, repo map detail),
`VISUAL_BIBLE.md` (look/moves/effects), `VIDEO_GENERATION_SPEC.md`
(target renders/video + acceptance), `WEBXR_TEST_SCRIPT.md` (device
proof), `AGENTS.md` (rules — read first, boundaries are hard).

## 0. What actually runs today vs what this installs

- **Running now:** Babylon.js 9.40.0 vendored web game (zero CDN),
  three.js r128 threeRT showcase, Android v1.5.0 dependency-free Java
  APK. WebGL/WebXR never seen on build VM; device run is proof.
- **Not yet run anywhere:** Material Maker, Effekseer, Jolt, Rapier,
  Blender MCP, TRELLIS.2, ComfyUI, ACE-Step, Chatterbox, Godot, Unity
  MCP, Phaser, Blockbench, Terrain3D, Recast, Pixelorama, godogen,
  Claude-Code-Game-Studios. Web equivalents stand in (procedural
  materials/effects/physics/audio modules). This doc is the install
  order to replace stand-ins with the real tools. Verify each tool's
  own README at install time — commands below are the recorded plan,
  versions move.

## 1. Base prerequisites (TORO, Windows PowerShell)

```powershell
winget install Git.Git OpenJS.NodeJS.LTS Python.Python.3.12
# Claude Code: install per Anthropic docs, then in repo root:
git clone https://github.com/wilzon409/Fists-of-rage.git C:\dev\Fists-of-rage
cd C:\dev\Fists-of-rage
# Read AGENTS.md + docs/CLAUDE_CODE_HANDOFF.md before any change.
```

Android lane (existing): Temurin JDK 17 + Android SDK 34;
`cd android-app; bash build.sh` (Git Bash/WSL). Never commit
`debug.keystore` (regenerating breaks Tor's install-over).

Run/verify the web game first (Phase 0 — actually look at it):

```powershell
cd <babylon folder>   # copy from workspace zip until source is in repo
python -m http.server 8931   # http://localhost:8931 (HTTP required)
node tests/logic.test.js     # expect 25/25; combat 151/151; webxr 61/61
```

## 2. Install order (priority P0 → P5)

### P0 — Engine now: BabylonJS/Babylon.js (used, 9.40.0 vendored)
```powershell
git clone https://github.com/BabylonJS/Babylon.js.git C:\dev\tools\Babylon.js
npm install --save-dev @babylonjs/core@9.40.0 @babylonjs/loaders@9.40.0
```
Job: web game + WebXR tabletop AR. Verify: game loads, six GLBs,
fight plays, ENTER AR/XR per `WEBXR_TEST_SCRIPT.md` (HTTPS for XR).

### P0 — mrdoob/three.js (used earlier, threeRT)
```powershell
git clone https://github.com/mrdoob/three.js.git C:\dev\tools\three.js
# or: npm install three
```
Job: showcase/viewer lane only unless Tor redirects engine choice.

### P1 — ahujasid/mcp-for-blender (rigging/animation — biggest gap)
```powershell
git clone https://github.com/ahujasid/mcp-for-blender.git C:\dev\tools\mcp-for-blender
# Install Blender (winget install BlenderFoundation.Blender), then the
# repo's addon + MCP server per its README; register in Claude Code MCP.
```
Job: clean hero meshes, rig/skeleton, keyframe punch/kick/block/
special/KO, export GLB (≤15k tris Android cap; web can carry more —
record budget per lane). Verify: rigged GLB plays clips in Babylon.

### P1 — Hero model generation: microsoft/TRELLIS.2 + Meshy/Krypto
```powershell
git clone https://github.com/microsoft/TRELLIS.2.git C:\dev\tools\TRELLIS.2
# Follow repo setup (Python/CUDA env) on TORO GPU.
```
Job: sheet → 3D hero mesh (Meshy cloud is the quality ceiling; TRELLIS
local alternative). Input: `assets/fighters/*-production-sheet.webp`.
Verify: mesh vs sheet/target refs, remesh to budget, Blender cleanup.

### P1 — RodZill4/material-maker (native PBR)
```powershell
git clone https://github.com/RodZill4/material-maker.git C:\dev\tools\material-maker
# Or release build from repo; export PBR maps (albedo/normal/rough/metal).
```
Job: replace procedural `materials.js` with authored fabric/skin/hair/
metal/energy materials matching `VIDEO_GENERATION_SPEC.md` §3.

### P2 — effekseer/Effekseer (native VFX)
```powershell
git clone https://github.com/effekseer/Effekseer.git C:\dev\tools\Effekseer
# Editor + runtime per repo docs; author tracer/burst/shockwave/KO.
```
Job: replace `effects.js` stand-ins; light-up limbs, tracers, block
sparks, explosive specials/KO, power-scaled.

### P2 — Physics: jrouwe/JoltPhysics or dimforge/rapier
```powershell
git clone https://github.com/jrouwe/JoltPhysics.git C:\dev\tools\JoltPhysics
npm install jolt-physics            # WASM web route
git clone https://github.com/dimforge/rapier.git C:\dev\tools\rapier
npm install @dimforge/rapier3d-compat   # easier Babylon web fit
```
Job: authoritative knockback/launch/tumble/wall-splat; unblocked power
hit connects/launches, blocked = chip only. Pick one; keep core-logic
tests green (combat 151/151) through the swap.

### P2 — Comfy-Org/ComfyUI (image pipeline on TORO)
```powershell
git clone https://github.com/Comfy-Org/ComfyUI.git C:\dev\tools\ComfyUI
# Python venv + CUDA torch per repo README.
```
Job: sheet/target-ref iteration, texture generation. Outputs labelled
target art; prompts recorded in `VIDEO_GENERATION_SPEC.md`.

### P3 — Audio: ACE-Music/ACE-Step-1.5 + resemble-ai/chatterbox
```powershell
git clone https://github.com/ACE-Music/ACE-Step-1.5.git C:\dev\tools\ACE-Step-1.5
git clone https://github.com/resemble-ai/chatterbox.git C:\dev\tools\chatterbox
```
Job: original music + announcer/fighter voices. Consent-gated voice
work; SFX placeholders stay until Tor names tweaks (2026-12-26);
keep filenames identical when replacing.

### P3 — Donchitos/Claude-Code-Game-Studios (workflow)
```powershell
git clone https://github.com/Donchitos/Claude-Code-Game-Studios.git C:\dev\tools\Claude-Code-Game-Studios
```
Job: agent/studio workflow scaffolding around Claude Code, not runtime.

### P4 — Engine alternatives (only on Tor's explicit engine decision)
```powershell
git clone https://github.com/CoplayDev/unity-mcp.git C:\dev\tools\unity-mcp
git clone https://github.com/godotengine/godot.git C:\dev\tools\godot
git clone https://github.com/htdt/godogen.git C:\dev\tools\godogen
git clone https://github.com/TokisanGames/Terrain3D.git C:\dev\tools\Terrain3D
git clone https://github.com/phaserjs/phaser.git C:\dev\tools\phaser
```
Unity MCP = Quest/ARCore native lane candidate; Godot+godogen+
Terrain3D = alternative engine; Phaser = 2D mode only. Do not fork
the project into a second engine without Tor choosing.

### P5 — Utilities
```powershell
git clone https://github.com/JannisX11/blockbench.git C:\dev\tools\blockbench
git clone https://github.com/recastnavigation/recastnavigation.git C:\dev\tools\recastnavigation
git clone https://github.com/Orama-Interactive/Pixelorama.git C:\dev\tools\Pixelorama
```
Blockbench quick model edits; Recast navmesh (low priority, arena is
flat); Pixelorama 2D sprite art.

## 3. Production pipeline (sheet → shipped fighter)

1. Sheet (accepted) → 2. Hero mesh (Meshy/TRELLIS) → 3. Blender
cleanup/rig/animate (MCP) → 4. GLB export to budget → 5. Material
Maker PBR → 6. Effekseer effects → 7. Jolt/Rapier physics →
8. ACE-Step/Chatterbox audio → 9. Babylon/WebXR integration →
10. ARCore Android → Quest. Acceptance at each step:
`VIDEO_GENERATION_SPEC.md` §6 + handoff AR/XR gates; recorded footage
from the running game is proof, target renders are the bar.

## 4. Verification after setup

- [ ] Babylon game seen running (screenshot/footage, device named).
- [ ] Test suites green: logic 25, combat 151, webxr 61, combo 9,
      physics/modules; syntax clean; zero CDN at runtime.
- [ ] Locked stats unchanged; VEXA flagged assigned-not-locked.
- [ ] Originals only — no commercial-game assets in any form.
- [ ] Each native tool swap-in recorded here + handoff with version,
      date, and what it replaced; stand-ins removed only when real
      tool output is verified in-game.
- [ ] GitHub: text via connector push (Tor approval), binaries
      (GLB/webp/mp4/APK) via web/`gh` upload + Releases.
