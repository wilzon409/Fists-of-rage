# Fists of Rage — Video & Target-Render Generation Spec

Written 2026-12-26. Tor's order: save all detailed generator information
so rendered gameplay can be matched to the detailed video render, as
game production data in this repo.

## 0. Target vs actual — read first

- Everything in this doc describes **target art / target video**:
  AI-generated images and video showing how Fists of Rage must look at
  production quality. They are **not screenshots and not recorded
  gameplay** from any build. Never present them as gameplay proof
  (repo rule, `AGENTS.md` boundary 3).
- **Actual current state:** Android v1.5.0 (Canvas renderer, six v2
  low-poly GLBs 9,044–13,632 tris, baked poses, flat colours + two-light
  rig) and Babylon.js web game (procedural PBR materials, effects,
  physics; WebGL never seen on the build VM; WebXR not device-verified).
  Both are plainly below the target renders. The gap closes via hero
  models from sheets → rig → PBR → effects (see
  `CLAUDE_CODE_STACK_SETUP.md` + `CLAUDE_CODE_HANDOFF.md`).
- Acceptance is Tor comparing **recorded footage from the running game**
  against this spec — not the generator output itself.

## 1. Target renders (in `docs/target-refs/`)

Generated 2026-12-26 with an image model, anchored to the fighters'
four-angle production sheets (`assets/fighters/*-production-sheet.webp`)
passed as reference images in the order listed. Output 2048×1152 (16:9)
WebP. Exact prompts used:

### 1a. `target-versus-kairo-vexa.webp` (733,526 B)
Refs: kairo sheet, then vexa sheet.
> Polished AAA 3D game render, fighting game versus scene replicating
> exactly how the game production needs to look: KAIRO from the first
> image (teal/black sleeveless hoodie, energy orb) fighting VEXA from
> the second image (silver ponytail, crimson/black outfit, spinning
> kick) on a glowing stone slab arena with teal grid, rose rim light,
> amber ring, dark pillars, floating shards, dramatic lighting, PBR
> materials, detailed skin/hair/fabric, light tracers and impact burst
> effects, health bars and 99 timer HUD, 16:9

Verified by reading: KAIRO teal/black hoodie + teal energy orb left,
VEXA silver ponytail crimson/black spinning kick right, teal/crimson
health bars labelled KAIRO/VEXA, 99 timer, amber ring + teal grid slab,
pillars, floating shards, tracer arcs, impact sparks.

### 1b. `target-lineup-bram-sola-nyx-orin.webp` (558,794 B)
Refs: bram, sola, nyx, orin sheets in that order.
> Polished AAA 3D game character lineup render replicating exactly how
> game production needs to look: BRAM massive bald bearded grappler
> olive singlet from first image, SOLA lean white-blonde hair yellow
> jacket from second, NYX hooded masked violet cloak from third, ORIN
> white-green gi kicker from fourth, standing in fighting stances on
> glowing arena slab, PBR materials, detailed faces hair fabric muscle,
> dramatic rim lighting, dark arena background, 16:9

### 1c. `target-effects-kairo-bram.webp` (704,522 B)
Refs: kairo sheet, then bram sheet.
> Polished AAA 3D fighting game action render, explosive effects
> interaction: KAIRO teal/black from first image landing a glowing
> energy punch with light tracers on BRAM massive bearded grappler from
> second image blocking with spark burst and shockwave ring, knockback
> pose, arena slab teal grid rose rim, PBR detailed materials,
> cinematic lighting, combo counter HUD, 16:9

### 1d. `target-ar-tabletop-vexa-nyx.webp` (627,998 B)
Refs: vexa sheet, then nyx sheet.
> Polished AAA 3D AR tabletop fighting game render: VEXA silver
> ponytail crimson outfit from first image vs NYX hooded violet cloak
> masked from second image as detailed miniature 3D fighters on a
> glowing arena slab locked onto a real kitchen table, phone AR view,
> realistic room background, PBR materials, soft shadows, light tracer
> kick effect, 16:9

## 2. Gameplay target video

- File (workspace, binary — GitHub Release/web upload, not connector):
  `workspace/video-projects/751aeec0-3f0f-50c2-92c5-de1a170a6c68/fists-of-rage-gameplay-target.mp4`
- Verified ffprobe: **20.02 s, 1280×720 (16:9), video + audio tracks,
  44,002,674 B.** Draft cut — see flaws §4.
- Reference images passed to the video generator:
  `target-versus-kairo-vexa.webp`, `target-effects-kairo-bram.webp`.
- Exact brief used:
  > In-depth gameplay target video for Fists of Rage, polished AAA 3D
  > fighting game: KAIRO (teal/black sleeveless hoodie, energy orb) vs
  > VEXA (silver ponytail, crimson/black outfit) on glowing arena slab
  > with teal grid, rose rim, amber ring, pillars and floating shards.
  > Sequence: fighter select flashes, ROUND 1 announcer moment, both
  > fighters dash in, punch/kick exchanges with light tracers and impact
  > bursts, VEXA blocks with spark burst, KAIRO special energy
  > projectile, combo counter rising, VEXA spinning kick counter, health
  > bars draining, camera dynamic side view with slight zooms on hits,
  > K.O. explosion shockwave finish. Health bars and 99 timer HUD
  > visible. Detailed PBR materials, cinematic lighting. This is a
  > target replication video showing how gameplay must look.
- What's in the delivered cut (frame-checked at 3 s and 14 s):
  fighter-select flash with KAIRO/VEXA portraits, "ROUND ONE / FIGHT"
  announcer moment, dash-ins with teal/crimson tracers, punch/kick
  exchanges with impact bursts, VEXA blocking with spark burst, KAIRO
  teal special projectile connecting, combo sequence, health bars
  draining, timer 99→91, dynamic side-view camera, characters matching
  target refs, glowing slab, amber ring, pillars, floating shards.

## 3. Spec to match in-game (what the generator output defines)

### Characters (originals only; sheets are source of truth)
- **KAIRO** — teal/black sleeveless hoodie, dark trousers, gloves,
  teal energy orb/projectile. Balanced 100/1.00/1.00.
- **VEXA** — long silver ponytail, crimson/black outfit, spinning
  kicks, crimson tracer arcs. Assigned 90/1.25/1.00, **not locked**.
- **BRAM** — massive bald bearded grappler, olive singlet, taped
  forearms. 130/0.70/1.40.
- **SOLA** — lean, cropped white-blonde hair, yellow jacket ON,
  dash streaks. 80/1.40/0.80.
- **NYX** — tall slender, hooded cloak, lower-face mask, violet eyes,
  shadow-step. 95/1.20/1.00.
- **ORIN** — white gi top green trim/sash, spinning kicks, no chest
  emblem or glove lettering. 100/1.00/1.05.
- Quality bar: detailed faces, hair strands/masses, fabric + skin PBR,
  muscle definition, readable silhouettes at tabletop scale (~17 cm
  fighters on 1.2 m slab in AR; full-screen in web/Android).

### Scene / arena
Glowing stone slab, teal grid lines, rose rim edge, amber centre ring,
dark pillars, floating rock shards, gradient dusk sky, dramatic
key/fill/rim lighting, soft shadows, bloom. AR variant: same slab
locked on a real table, realistic room, soft contact shadows.

### Effects interaction
Light-up limbs on strikes, punch/kick light tracers in fighter colours
(teal KAIRO, crimson VEXA), impact bursts, block spark bursts,
shockwave rings on heavy/special/KO, explosive special + KO finish,
camera shake/zoom on hits, combo counter escalation. Blocked hit =
sparks + chip only, no launch; unblocked power hit = knockback/launch
scaled by power stat (BRAM hardest).

### HUD
Angled health bars top-left/top-right with fighter names, win pips,
central diamond 99 timer counting down, combo counter, ROUND/FIGHT/K.O.
announcer banners. Names must match the fighters on screen (see flaw).

### Camera / sequence
Dynamic side view, slight zoom on hits; select flash → ROUND 1 →
dash-in → exchanges → block → special → combo → counter → KO shockwave.

## 4. Known flaws in current generator output (do not ship as-is)

1. **BRAM label bleed:** second half of the target video, right
   health-bar label reads "BRAM" (bled from the effects reference
   image) although the fighter/portrait is VEXA.
2. **Missing KO finale:** finale clip (VEXA spinning-kick counter →
   KAIRO explosive punch → K.O. shockwave) failed twice with a video
   model server error (not a content refusal); cut ends mid-combo.
3. Target renders are single-frame ideals: no rig, no animation data,
   no guarantee of cross-frame consistency. They set the bar; they
   are not assets.

## 5. Regeneration / extension steps

1. Re-anchor every generation to the production sheets (order matters;
   name fighters by image position in the prompt). Keep 16:9,
   2048×1152 stills / 1280×720 video unless Tor asks otherwise.
2. To fix the video: extend from the existing cut as previous video,
   brief only the finale (spinning-kick counter → explosive punch →
   K.O. shockwave), and explicitly require health labels KAIRO/VEXA
   throughout; do not pass the BRAM effects ref this time (label bleed
   source) — pass versus ref only.
3. Verify every output by reading frames (start/mid/end): character
   identity, outfit colours, HUD names/timer, arena elements, no
   commercial-game content. Flag flaws in the delivery message.
4. Store stills in `docs/target-refs/` with README labelling; video +
   frames stay workspace/Release binaries with ffprobe specs recorded
   here. Update this doc with exact prompts used, every time.

## 6. Acceptance checklist — matching rendered gameplay to this spec

- [ ] Recorded footage from the running game (device/emulator/browser),
      labelled with build + device; never generator output as proof.
- [ ] Fighters recognisable vs sheets/target refs: silhouette, outfit,
      colours, hair, signature special.
- [ ] Arena: slab, teal grid, rose rim, amber ring, pillars, shards.
- [ ] Effects: tracers, impact/block bursts, shockwave, combo counter;
      blocked = chip/no launch, unblocked = power-scaled knockback.
- [ ] HUD: correct names, health draining, 99 timer, round banners.
- [ ] AR: slab locked on table through walk-around footage (Fold7/
      Quest), per `docs/WEBXR_TEST_SCRIPT.md` gates.
- [ ] Tor's verdict recorded; silence is not acceptance.
