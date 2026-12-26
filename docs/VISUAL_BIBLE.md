# Fists of Rage — VISUAL_BIBLE.md (Babylon.js web build)

Tor's original six-fighter tabletop fighter: KAIRO, VEXA, BRAM, SOLA, NYX,
ORIN. **No Capcom assets, characters, moves, names or sounds — ever,
including rebranded.** Written 2026-12-26 from the code and assets on disk.

## 0. How to read this bible — TARGET vs ACTUAL, and what was not seen

Every section is labelled:

- **TARGET** = the production sheets (`repo/assets/fighters/*-production-sheet.webp`,
  four angles: front / three-quarter / side / back, light-grey studio, name
  below; Tor accepted all sheets as concept targets 2026-12-25) plus
  `repo/FIGHTER_DEFINITIONS.md`. This is the quality bar, not the game.
- **ACTUAL** = what the Babylon build in this folder really does today:
  v2 low-poly GLBs (9,044–13,632 tris), baked poses, **no skeleton, no
  authored textures, no UVs in the GLB files**, procedural whole-body
  animation of the model root, procedural PBR detail generated on canvas
  at load (`modules/materials.js`), particle effects (`modules/effects.js`),
  DOM HUD (`index.html`), fight logic in `js/core.js`.

**WebGL visuals were NOT seen.** The build VM has no WebGL driver
(`FEATURE_FAILURE_WEBGL_EXHAUSTED_DRIVERS`; see `VERIFICATION.md` check 11).
Everything visual below is described from code parameters, GLB binary
metadata, and the offscreen model renders on disk
(`repo/assets/fighters/*-model-turnaround.png`, `six-fighter-lineup-proof.png`
— renders of the model files, not gameplay). First real visual check is
Tor's Fold7/PC browser (CLAUDE_CODE_HANDOFF.md Phase 0). Do not quote any
"look" below as observed in-game.

Sources read for this bible: `index.html`, `js/core.js`, `js/game.js`,
`js/hooks.js`, `modules/materials.js`, `modules/effects.js`,
`modules/physics.js` (+ adapter tails), `modules/combo.js`/`audio.js`
(headers/grep), `CLAUDE_CODE_HANDOFF.md`, `VERIFICATION.md`, `README.md`,
`repo/FIGHTER_DEFINITIONS.md`, `repo/AGENTS.md`, and binary parses of all
six GLBs (magic/version/length, tris, meshes, materials, bounds, attrs).

### Locked stats (Tor, 2026-12-25 — do not change)

| Fighter | HP | Speed | Power | Status |
|---|---:|---:|---:|---|
| KAIRO | 100 | 1.00× | 1.00× | LOCKED |
| BRAM | 130 | 0.70× | 1.40× | LOCKED |
| SOLA | 80 | 1.40× | 0.80× | LOCKED |
| NYX | 95 | 1.20× | 1.00× | LOCKED |
| ORIN | 100 | 1.00× | 1.05× | LOCKED |
| VEXA | 90 | 1.25× | 1.00× | **assigned, NOT locked** — flagged on her select card (`⚠ stats assigned, not locked by Tor yet`, `js/game.js` buildSelect) until Tor decides |

SFX are placeholders (synthesized WAV pack + `speechSynthesis` announcer);
Tor said "tweak the sounds first" (2026-12-26). Sound is mentioned here
only where it syncs to a visual beat.

## 1. Roster at a glance

**ACTUAL** (core.js defs + GLB parse 2026-12-26; GLBs byte-identical
between `babylon/assets/fighters/` and `repo/assets/fighters/`):

| Fighter | Title (core.js) | In-game height | GLB tris | Parts (meshes=nodes) | Flat materials | Native GLB size (W×H×D, m) | UI colour (core) | Energy colour (materials/effects) |
|---|---|---:|---:|---:|---:|---|---|---|
| KAIRO | Balanced All-Rounder | 1.80 m | 12,764 | 93 | 24 | 1.65 × 1.80 × 0.51 | `#14b8a6` teal | `#40c8ff` blue |
| VEXA | Fast Kick Specialist | 1.78 m | 12,504 | 80 | 28 | 1.72 × 1.76 × 0.81 | `#e11d48` crimson | `#ff4d59` red-pink |
| BRAM | Heavy Grappler | 1.95 m | 13,632 | 91 | 21 | 1.60 × 1.77 × 0.81 | `#84cc16` lime | `#ff9e26` orange |
| SOLA | Fast Striker | 1.68 m | 9,044 | 77 | 20 | 1.80 × 1.74 × 0.50 | `#facc15` yellow | `#ffd940` yellow |
| NYX | Evasive Counter-Fighter | 1.85 m | 10,280 | 61 | 14 | 1.56 × 1.36 × 0.74 | `#a78bfa` violet | `#bf59ff` violet |
| ORIN | Technical Kicker | 1.80 m | 12,948 | 77 | 20 | 1.55 × 1.79 × 0.95 | `#4ade80` green | `#59ff8c` green |

Notes that matter visually:

- **Two colour systems per fighter.** The core UI colour drives the select
  card name, HUD name, special-attack whole-body glow (`poseFighter` in
  game.js) and physics debris colour. The energy colour drives
  materials.js energy parts and effects.js bursts/tracers/charge auras.
  They agree in family for VEXA/SOLA/NYX/ORIN, but **KAIRO glows teal
  while his orb/particles are blue, and BRAM glows lime while his
  particles/charge are orange** (see §9 discrepancies).
- **Heights are core.js inventions applied by uniform scaling**
  (`normalizeModel`: scale = def.height / native height, feet at y=0,
  centred XZ). BRAM reads tallest (1.95 m), SOLA shortest (1.68 m).
  NYX is the outlier: native model is only 1.36 m tall (hunched cloak
  pose) scaled ×1.36 to 1.85 m, so NYX is also ~36% wider/deeper than
  authored — a big cloaked triangle, not a tall slender figure.
- Every GLB: glTF 2.0, generator `fighter-production procedural builder`,
  nodes named `part0..partN`, materials `mat0..matN`, attributes
  **POSITION+NORMAL only** (no UV, no joints), **0 skins, 0 animations,
  0 images, 0 textures**. All surface detail in-game is procedural (§3).
- **TARGET silhouette check** (FIGHTER_DEFINITIONS.md, 720px readability):
  BRAM widest/heaviest, SOLA leanest in bright yellow/white, NYX hooded
  cloak triangle, ORIN white gi + green sash, KAIRO teal hood, VEXA
  silver ponytail + crimson. **ACTUAL:** the lineup render confirms the
  six still read apart by shape+colour in baked pose, but poses are
  frozen action stances (orb-cast, high kick, grapple hunch, dash punch,
  cloak crouch, side kick), so "idle" in game is that action pose bobbing.

## 2. Shared moveset, frames and feel (all six)

**TARGET:** per-fighter style/special identity from FIGHTER_DEFINITIONS.md
(each fighter section, §5). No frame data exists in the target docs.

**ACTUAL:** one shared move table (`js/core.js` MOVES) for everybody;
identity comes from stats, special kind, ORIN's kick range and BRAM's
slam range. Startup/active/recovery in seconds (≈ frames at 60 fps):

| Move | Startup | Active | Recovery | Total | Range (centre→centre) | Base dmg | Knockback (m/s) | Hitstun | Blockstun | Meter gain (attacker) |
|---|---|---|---|---|---|---|---|---|---|---|
| Punch | 0.09 (≈5f) | 0.10 (6f) | 0.20 (12f) | 0.39 s | 1.15 m | 6 | 1.6 | 0.28 s | 0.16 s | +7 (half on block) |
| Kick | 0.17 (≈10f) | 0.12 (7f) | 0.32 (19f) | 0.61 s | 1.45 m (ORIN 1.70 m) | 9 | 2.6 | 0.38 s | 0.22 s | +10 (half on block) |
| Special | 0.22 (≈13f) | 0.22 (13f) | 0.42 (25f) | 0.86 s | 1.60 m (BRAM slam 1.25 m; KAIRO projectile, NYX teleport — §5) | per fighter 11–18 | 3.6 | 0.50 s | 0.28 s | 0; **costs 50 meter** |

- Damage = `round(base × attacker power)`; blocked = chip
  `max(1, round(dmg × 0.12))` — **chip can KO**. Defender gains +6 meter
  on hit, +4 on block. Meter starts at 25/100, carries between rounds.
- Hit test (melee): during active frames only, once per move,
  `|dx| ≤ range`, correct facing sign, `|dy| < 1.5 m`. No hitboxes on
  limbs — range is centre-to-centre, so the baked pose's fist/foot
  position is decoration, not the hitbox.
- Lunge during active frames (grounded): punch vx 1.4, kick 2.0, dash
  special 7.5, other specials 2.2 m/s toward facing (projectile/teleport
  specials don't lunge). A dash special therefore travels up to ~1.65 m
  during its active window on top of its 1.60 m reach — effective threat
  range is much larger than the table suggests. Outside active frames,
  attack velocity decays hard (`vx *= 0.0001^dt`).
- **Block:** hold S/▼/Shift or BLK; grounded only, not while attacking.
  Chip damage as above, knockback ×0.55, blockstun per table. Visual:
  squash to 0.88 height, pitch 0.20, step back 0.09 (§4).
- **Jump:** W/▲ or JMP, grounded + not blocking; vy 8.6 m/s, gravity
  −22 m/s² → apex ≈1.68 m, airtime ≈0.78 s. Air drift at 0.92× walk
  speed. **No air attacks, no air block** — attacks only start from
  idle/walk. Landing emits `land` (heavy burst only if KO'd).
- **Walk:** base 3.1 m/s × speed stat; walking away from facing is
  ×0.82 (back-walk slower). Per fighter: KAIRO/ORIN 3.10, VEXA 3.88,
  BRAM 2.17, SOLA 4.34, NYX 3.72 m/s forward.
- **Combo (ACTUAL, in-game):** core.js simple counter — clean hit +1,
  1.1 s refresh window, taking a hit resets yours, **blocked hits neither
  increment nor end it, no damage scaling**. HUD shows `N HITS!` at ≥2.
  `modules/combo.js` (scaling 100%→30%, callouts, 1200 ms window,
  blocked-ends-combo) is **not wired in** — `index.html` never loads it.
- **Rounds:** best of 3 (first to 2), 99 s timer, spawns x=∓2.4 facing
  each other, 1.6 s intro (`ROUND n` banner), 2.4 s round-end settle.
  Time-up goes to higher HP fraction; equal = draw round, no win pip.
  KO pops the loser vy 4.2 m/s, then the whole-body fall (§4).

## 3. Shared materials system (modules/materials.js)

**TARGET:** painted production-sheet surfaces — cloth folds, skin,
hair strands, leather/metal accents, glowing energy. Meshy/Krypto hero
renders from the sheets remain the stated quality jump.

**ACTUAL:** native Material Maker did not run. materials.js classifies
each GLB part's flat `baseColorFactor` into a role by nearest palette
anchor (sampled from the real GLB colours, green channel weighted ×1.2),
box-projects UVs from position+normal (dominant axis, scale 2.5 world
units — seams expected on curved parts), and generates 256² canvas maps
per role: near-white albedo detail (205–255) multiplied by the authored
colour, packed metallic-roughness (G=roughness, B=metallic), and a
normal map from a procedural heightfield. The game path uses the hook
adapter, which **mutates game.js's cloned PBR materials in place**
(roughness/metallic/textures/environmentIntensity 0.75) rather than
replacing them, because game.js captures emissive refs first.

| Role | Roughness | Metallic | Detail heightfield | Normal strength | Notes |
|---|---:|---:|---|---:|---|
| skin | 0.55 | 0.0 | fBm noise (warm) | 0.35 | sheen 0.25 if available |
| hair | 0.42 | 0.0 | vertical strands (tiling 48) | 0.6 | |
| fabricPrimary | 0.85 | 0.0 | weave (tiling 24) + noise | 0.8 | main outfit colour |
| fabricDark | 0.90 | 0.0 | weave | 0.8 | blacks/navy trousers, cloak |
| fabricLight | 0.80 | 0.0 | weave | 0.7 | white gi, tape, wraps, sneakers |
| metal | 0.32 | 0.9 | brushed (stretched noise) | 0.4 | buckles, studs |
| energy | 0.25 | 0.0 | radial glow | 0.2 | emissive = authored colour ×0.9, intensity 1.8, re-asserted every frame (component-wise max) so hit-flash can exceed it but game.js glow can't erase it |
| eye | 0.15 | 0.0 | smooth | 0.1 | only KAIRO has an eye anchor; other fighters' eyes classify to nearest other role |

- **CPU tint (ACTUAL):** the CPU copy of every fighter is darkened
  ×0.82 and blue-shifted (`b = min(1, b×1.18+0.04)`) on albedo. This
  applies to **every** CPU opponent, not just mirror matches — and
  mirror matches never happen (CPU is drawn from the other five), so
  the tint's stated mirror purpose is moot; its real effect is "CPU
  always reads cooler/darker than the player would in the same colours".
- **Arena materials:** slab and far ground get the fabricDark weave
  bump/albedo cloned at uScale 8/30, level 0.5 (adapter `applyToArena`);
  everything else in the arena is flat StandardMaterial + emissive (§6).
- Stub fallback (if modules fail to load): roughness 0.62, metallic
  0.08, same CPU tint, no detail maps. Console logs which resolved:
  `[FOR] modules: effects=…, physics=…, materials=…, audio=…`.

## 4. Shared animation + effects language

**TARGET:** skeletal, limb-true animation matching the sheets (future
Blender rigging lane). **ACTUAL:** procedural whole-body only — the baked
pose is rigid; motion is root bob/lean/lunge/twist/squash/spin driven by
core state (`poseFighter`, game.js). Yaw eases (dt×14) to a 3/4 profile:
`facing × (π/2 − 0.32)` rad, so fighters never show a flat side or full
front. No limb ever moves relative to the body.

| State | ACTUAL pose recipe (game.js) |
|---|---|
| Idle | bob sin(t·2.3)·0.028 m, twist sin(t·1.15)·0.07, pitch 0.05, squash 1±0.008 |
| Walk | bob \|sin(t·9)\|·0.055, pitch +0.13 toward / −0.05 away, roll sin(t·9)·0.05, twist sin(t·4.5)·0.1 |
| Jump | pitch −0.16 rising / +0.22 falling, squashY 1.045 (stretch), twist 0.12 |
| Punch | strike envelope sin over startup+active: lunge +0.38 m (visual offset), twist −0.55, pitch +0.28 |
| Kick | lunge +0.30, twist +0.70, pitch −0.38 (lean back), bob +0.13 |
| Special: dash | whole-body spin += dt·22 while active (×0.25 otherwise), pitch 0.2, bob 0.1 — VEXA/SOLA/ORIN literally corkscrew |
| Special: teleport | twist 0.8, pitch 0.3, lunge 0.34 (NYX strike after reappearing) |
| Special: slam | wind-up pitch −0.45 + squash 0.9 during startup, then pitch +0.55 strike, lunge 0.3 (BRAM) |
| Special: projectile | pitch −0.22→+0.3 cast sweep, twist −0.4 (KAIRO) |
| Hitstun | pitch −0.34 decaying (1−3.2·t), side shake sin(70t)·0.03, twist 0.25 |
| Block / blockstun | squashY 0.88, pitch 0.20, lunge −0.09 (crouch-guard read) |
| KO | koT eases (cubic) to pitch −π/2 (flat on back) over ~0.38 s + small bounce term; combined with core vy 4.2 pop |

Emissive language (every frame, all cloned mats): base emissive
+ fighter UI colour ×0.55 during special attack + white ×flash·0.85,
where flash=1 on any connecting hit/block and decays at 6/s. Energy
parts additionally hold their authored glow via the materials adapter.

**Effects (ACTUAL, modules/effects.js)** — native Effekseer did not run;
Babylon ParticleSystem bursts (additive, soft radial sprite, cone biased
along hit direction), shockwave torus rings, pooled flash point-lights
(max 4, range 9), additive tracer capsules, charge auras. Presets
(count/speed/size/life at power 1.0; `effectScale` multiplies count by
attacker power, speed ×(0.75+0.35p), size ×(0.8+0.3p), flash/ring/shake
likewise — BRAM p=1.4 hits visibly bigger than SOLA p=0.8):

| Preset | Particles | Speed m/s | Size m | Life s | Gravity | Flash | Ring radius | Colour |
|---|---:|---|---|---|---:|---:|---:|---|
| punch | 26 | 2.2–5.0 | 0.05–0.16 | 0.18–0.38 | −3 | 1.2 | — | white |
| kick | 34 | 2.6–6.0 | 0.06–0.20 | 0.20–0.45 | −3 | 1.5 | — | white |
| heavy | 60 | 3.5–8.5 | 0.08–0.28 | 0.28–0.65 | −5 | 2.6 | 0.9 | `#ffd9a0` |
| special | 110 | 4.0–11.0 | 0.09–0.34 | 0.35–0.90 | −4 | 4.0 | 1.6 | fighter energy colour |
| block | 18 | 1.8–4.2 | 0.03–0.10 | 0.12–0.28 | −6 | 0.7 | — | `#bfe6ff` pale blue sparks |
| explosion | 160+60 | 4.5–13.0 | 0.10–0.42 | 0.40–1.10 | −7 | 6.0 | 2.6 + white 1.43 | `#ffb347` orange (slam) |
| ko | 220 | 5.0–15.0 | 0.10–0.48 | 0.50–1.40 | −6 | 8.0 | 3.4 + white 2.04 | winner's energy colour |

Wired event mapping (effects adapter `onEvent`): attack start → small
0.35-power punch/kick burst at fist height (x+facing·0.7, y+1.25) —
**including whiffs**, so a missed punch still flashes; special start →
450 ms rising charge aura in energy colour; hit → preset by move at
defender chest (y+1.25); block → block sparks; slam → explosion at
ground; projectile spawn → 0.5-power special burst; teleport out/in →
0.7-power NYX-violet bursts; KO landing → heavy burst; round end →
900 ms charge aura on the winner. **Tracers:** only the projectile trail
is wired (0.07-wide, 0.2 s additive segments, `#38bdf8`). The limb
tracer (`spawnTracerSegment`) and light-up limb (`attachGlow`) APIs
exist and are tested but **nothing calls them** — punches/kicks have no
motion trail and no glowing fist/foot in actual play. Effects trauma/
`getShakeOffset` is likewise unconsumed; camera shake is game.js's own
(§7). Physics debris (§8) adds coloured cubes on damage/KO.

## 5. The six fighters

Damage figures below are ACTUAL core.js results (base × power, rounded;
chip in parentheses). Walk = forward / back-walk m/s. All share §2 frame
data, §3 materials, §4 animation/effects unless stated.

### 5.1 KAIRO — Balanced All-Rounder (100 / 1.00 / 1.00 LOCKED)

- **TARGET look:** young man, short dark hair, athletic build.
  Teal-and-black sleeveless hooded vest over teal top, black cargo
  trousers with teal straps, black fingerless gloves, forearm wraps,
  teal-accent sneakers. Colours teal/black. Silhouette: teal hood +
  balanced stance; energy-projectile special (blue orb stance in model).
- **ACTUAL model:** 12,764 tris, 93 parts, 24 flat materials, native
  1.65×1.80×0.51 m → scaled 1.80 m (×1.00). Lineup render: wide side
  stance, teal sleeveless top with raised shoulder/hood mass, black
  trousers with teal knee/strap accents, black gloves, teal-soled shoes,
  short spiked dark hair, **glowing blue orb baked into his lead hand
  permanently** — the orb is part of the mesh, present while idle,
  blocking and KO'd. Palette anchors: energy `[0.25,0.75,1.00]`,
  fabricPrimary teals `[0.02,0.55,0.58]`/`[0.02,0.32,0.36]`/
  `[0.14,0.41,0.55]`, fabricDark near-blacks, skin `[0.85,0.62,0.47]`
  (+ shade variants + dark `[0.35,0.16,0.14]` mouth/interior), hair
  `[0.16,0.10,0.07]`, metal gold `[0.85,0.65,0.15]`, eye
  `[0.85,0.96,1.00]` (only fighter with a true eye role).
- **Materials (ACTUAL):** teal fabric weave (rough 0.85), black cargo
  weave (0.90), skin noise+sheen, hair strands, gold metal buckle
  (rough 0.32/metal 0.9), orb = energy role (emissive blue, intensity
  1.8, held every frame). CPU KAIRO is darker/cooler (teal → deep
  blue-teal).
- **Moveset (ACTUAL):** walk 3.10/2.54. Punch 6 (chip 1), kick 9 (1).
  **Special: Energy Orb** (projectile, base 12 → 12 dmg, chip 1):
  on active frame spawns orb at x+facing·0.7, y+1.15, vx facing·7.5 m/s,
  life 1.6 s (≈12 m travel, exits arena), hit radius |dx|<0.55,
  |dy|<1.1 vs defender centre y+0.9; blocked projectile still chips and
  is consumed. Only ranged special in the roster — KAIRO can threaten
  from full screen, but 0.22 s startup + cast pose telegraphs it, and
  the projectile does not trade with melee (it just applies the hit).
- **Effects interaction:** charge aura + special burst + teleport-style
  spawn flash in blue `#40c8ff`; projectile mesh is a shared pool orb
  (Ø0.42 m sphere, emissive `#38bdf8`, pulse scale 1±0.18 at 26 rad/s)
  with tracer trail and a point light (intensity 14, cyan) riding it —
  note the baked hand-orb and the flying orb are two separate orbs, so
  casting briefly shows both. Whole-body special glow is **teal**
  (UI colour), not blue. KO burst blue if KAIRO lands the KO.
- **Gap to TARGET:** no cloth/hood drape, face is low-poly with simple
  eyes, orb never leaves the hand, cast is a whole-body pitch/twist —
  no arm throw. Silhouette and teal/black/blue identity read correctly.

### 5.2 VEXA — Fast Kick Specialist (90 / 1.25 / 1.00 ASSIGNED, NOT LOCKED)

- **TARGET look:** woman, very long silver high ponytail, athletic
  build. Crimson-and-black strappy crop top, black leggings with
  crimson diagonal panels and sash ribbons, black fingerless gloves,
  white/crimson sneakers. Colours crimson/black/silver. Silhouette:
  silver ponytail arc + crimson; speed and spinning/high kicks
  (high-kick pose in model).
- **ACTUAL model:** 12,504 tris, 80 parts, 28 materials (most in
  roster — many silver hair shade variants), native 1.72×1.76×0.81 m →
  1.78 m. Lineup render: **frozen high side-kick** — one leg vertical
  with white/crimson sneaker at head height+, standing leg crimson/black,
  crimson crop top, sash ribbons trailing, red bead-like props dropping
  from the raised foot, and the ponytail as a **rigid silver blade/arc**
  sweeping behind her. She idles, walks, blocks and falls in this kick
  pose; "walk" is the high-kick statue bobbing/leaning. Anchors: energy
  `[1.00,0.30,0.35]`, fabricPrimary crimsons `[0.62,0.05,0.13]` etc.,
  fabricDark blacks, skin `[0.90,0.68,0.54]` (lightest skin in roster),
  hair silvers `[0.78,0.80,0.86]`/`[0.68,0.70,0.78]` + gradient shades,
  fabricLight white `[0.92,0.93,0.95]`, metal `[0.30,0.28,0.34]`.
- **Materials (ACTUAL):** crimson weave, black legging weave, silver
  hair strands (rough 0.42 — the ponytail blade will catch the rim
  light), white sneaker weave, red energy beads/accents emissive
  `#ff4d59`. CPU VEXA darker/cooler (crimson → wine, silver → blue-grey).
- **Moveset (ACTUAL):** walk 3.88/3.18 (2nd fastest). Punch 6 (1),
  kick 9 (1) — same damage as KAIRO despite kick-specialist billing;
  her kick identity is pose + special, not numbers (no range bonus;
  ORIN out-ranges her kick 1.70 vs 1.45 m). **Special: Crimson
  Cyclone** (dash, base 13 → 13 dmg, chip 2): active-frame lunge
  7.5 m/s + whole-body spin 22 rad/s; reach 1.60 m + ~1.65 m travel.
- **Effects interaction:** charge/special/KO bursts red-pink `#ff4d59`;
  dash spin + red aura + ring (radius ~1.6·scale) is her signature
  read. Punch/kick bursts white like everyone. Whole-body glow crimson
  `#e11d48` (close to energy colour — most coherent of the six).
- **Gap to TARGET:** ponytail is a solid blade, not hair; no facial
  detail beyond low-poly; kick pose never lowers, so guard/idle reads
  are wrong even though silhouette is unmistakable. Stats still Tor's
  call — do not present 90/1.25/1.00 as locked anywhere.

### 5.3 BRAM — Heavy Grappler (130 / 0.70 / 1.40 LOCKED)

- **TARGET look:** massive muscular man, bald, thick dark beard, olive
  skin. Sleeveless dark-olive wrestling singlet, off-white taped
  forearms, heavy dark boots. Colours dark olive/black/off-white tape.
  Silhouette: widest/heaviest in roster. Slow, high HP/power,
  close-range slams; special = close-range slam/grapple.
- **ACTUAL model:** 13,632 tris (most in roster), 91 parts, 21
  materials, native 1.60×1.77×0.81 m → scaled to **1.95 m** (tallest).
  Lineup render: hunched grapple stance, huge arms reaching forward,
  bald head, dark beard mass, dark-olive singlet top + shorts, off-white
  forearm tape, heavy black boots, pale knee tape. Anchors:
  fabricPrimary olives `[0.20,0.24,0.13]`/`[0.13,0.16,0.09]`,
  fabricDark `[0.09,0.09,0.08]`, skin `[0.76,0.53,0.38]` + variants,
  hair/beard `[0.10,0.07,0.05]`, fabricLight tape
  `[0.82,0.79,0.72]`/`[0.70,0.67,0.60]`, metal gold buckle
  `[0.75,0.60,0.20]`. **No orange/energy material exists in the GLB**
  (verified in the material list) despite materials.js declaring an
  energy anchor `[1.00,0.62,0.15]` / energyHex `#ff9e26` — nothing on
  BRAM's body glows by role; his energy read is effects-only.
- **Materials (ACTUAL):** olive singlet weave, tape weave (fabricLight),
  skin noise over the largest skin area in the roster (arms/shoulders),
  beard hair strands, gold buckle metal. CPU BRAM darker/cooler
  (olive → murky blue-green).
- **Moveset (ACTUAL):** walk 2.17/1.78 (slowest by far — crossing the
  10.4 m arena takes ~4.8 s). Punch 8 (chip 1), kick 13 (2) — his kick
  out-damages KAIRO's special. **Special: Fault Slam** (slam, base 18
  ×1.40 → **25 dmg**, chip 3; range cut to 1.25 m, lunge 2.2 m/s):
  wind-up crouch then overhead pitch; on active frame emits `slam`
  (explosion FX + camera shake +0.25) at x+facing·0.8 **whether or not
  it connects** — a whiffed slam still explodes the ground. It is not a
  grab: no throw, no unblockable, blockable for 3 chip like any special.
  Highest HP (130) + highest per-hit damage; effectScale p=1.4 makes
  his bursts ~40% denser/faster/bigger than baseline.
- **Effects interaction:** charge aura + special/KO bursts orange
  `#ff9e26`; slam = full explosion preset (160+60 particles, orange
  `#ffb347`, double ring, flash 6·scale) — the biggest non-KO effect in
  the game. Whole-body special glow is **lime `#84cc16`** (UI colour),
  clashing with the orange particles; debris cubes are lime too.
- **Gap to TARGET:** muscle is low-poly massing, beard is a solid wedge,
  no grapple/throw animation (slam = whole-body pitch), singlet has no
  fabric drape. Mass/silhouette/olive+tape identity read correctly.

### 5.4 SOLA — Fast Striker (80 / 1.40 / 0.80 LOCKED)

- **TARGET look:** lean athletic woman, cropped white-blonde hair, warm
  brown skin. Yellow-and-white athletic top, **dark shorts with yellow
  trim**, off-white hand wraps and shin wraps, light training shoes.
  Colours yellow/white/dark navy. Silhouette: leanest, bright
  yellow/white. Fastest, low HP, rapid multi-hit dashes. Sheet note:
  jacket ON in all views (upload was inconsistent); strip label/logos.
- **ACTUAL model:** 9,044 tris (fewest in roster), 77 parts, 20
  materials, native 1.80×1.74×0.50 m (widest native footprint — dash
  pose) → scaled **down** to 1.68 m (shortest). Lineup render: deep
  lunging punch, yellow cropped jacket/top, **yellow shorts** (not the
  target's dark shorts — clearest outfit deviation in the roster),
  white hand/shin wraps, white-yellow training shoe, spiked white-blonde
  hair, warm brown skin, and **five yellow speed-line props baked in
  the air behind her** — they follow her everywhere, including idle/KO.
  Anchors: energy `[1.00,0.85,0.25]`, fabricPrimary yellows
  `[0.95,0.72,0.06]`/`[0.80,0.58,0.04]`, fabricDark navy
  `[0.08,0.10,0.20]` (barely present given yellow shorts), skin
  `[0.62,0.40,0.26]` (darkest skin in roster) + variants, hair
  `[0.99,0.97,0.90]`, fabricLight whites, metal `[0.78,0.77,0.71]`.
- **Materials (ACTUAL):** yellow weave (brightest albedo in roster —
  first candidate to blow out under key light 2.3 + bloom threshold
  0.72), white wrap weave, skin noise, near-white hair strands, energy
  speed-lines emissive `#ffd940`. CPU SOLA darker/cooler (yellow →
  mustard-olive).
- **Moveset (ACTUAL):** walk 4.34/3.56 (fastest; full arena ≈2.4 s).
  Punch 5 (1), kick 7 (1) — weakest normals; needs ~20 punches to KO
  KAIRO vs his ~17 on her 80 HP, so she wins on volume/positioning.
  **Special: Solar Rush** (dash, base 11 ×0.80 → 9 dmg, chip 1):
  7.5 m/s lunge + corkscrew spin; "rapid multi-hit" is **not**
  implemented — it is a single 9-damage hit like every dash.
- **Effects interaction:** charge/special/KO bursts yellow `#ffd940`;
  effectScale p=0.8 → sparsest bursts in the roster (special ≈88
  particles vs BRAM's ≈154). Whole-body glow yellow `#facc15`
  (coherent). Baked speed-lines + spin + yellow ring = her read.
- **Gap to TARGET:** shorts colour wrong vs definition, speed-lines are
  permanent props, hair is a spiked cap, no multi-hit dash. Lean
  silhouette + yellow/white/brown identity read correctly.

### 5.5 NYX — Evasive Counter-Fighter (95 / 1.20 / 1.00 LOCKED)

- **TARGET look:** tall slender figure, hooded short dark cloak (hood
  up), lower-face mask, violet eyes. Dark fitted bodysuit with violet
  accents, cloak, dark boots, fingerless gloves. Colours black/violet.
  Silhouette: hooded cloak triangle. Balanced evasive counter-fighter;
  special = shadow-step. Sheet verified: violet eyes + mask read
  clearly, cloak silhouette distinct; strip text label.
- **ACTUAL model:** 10,280 tris, 61 parts (fewest parts), 14 materials
  (fewest), native 1.56×**1.36**×0.74 m → scaled ×1.36 to 1.85 m.
  Lineup render: deep crouch under a **solid violet cloak shell** that
  covers the back like a beetle carapace, hooded head with mask/violet
  eye accents, black bodysuit limbs, silver forearm bands, violet
  boots with flat violet discs at the feet (shadow-step pads baked in).
  Anchors: energy `[0.75,0.35,1.00]`, fabricPrimary violets
  `[0.38,0.16,0.62]`/`[0.22,0.10,0.40]`/`[0.16,0.10,0.30]`, fabricDark
  `[0.06,0.06,0.09]`, hair `[0.12,0.08,0.22]`, fabricLight silver
  `[0.78,0.80,0.86]` (mask/bands), metal `[0.62,0.63,0.66]`.
  **No skin material in the GLB** despite a skin anchor
  `[0.80,0.62,0.50]` in materials.js — fully covered, as designed;
  violet eyes classify to energy/fabricPrimary, not an eye role.
- **Materials (ACTUAL):** violet cloak weave (rough 0.85 — large flat
  shell will show box-UV weave direction changes), black bodysuit
  weave, silver mask/bands, violet energy accents emissive `#bf59ff`.
  Darkest model in the roster; rim light (cyan, from behind) does most
  of the separation work. CPU NYX darker/cooler still — highest risk
  of reading as a black blob against the dark arena; unverified visually.
- **Moveset (ACTUAL):** walk 3.72/3.05. Punch 6 (1), kick 9 (1).
  **Special: Shadow Step** (teleport, base 12 → 12 dmg, chip 1): on
  active frame, instantly repositions to `opponent.x − opponent.facing·1.0`
  (behind them), flips facing toward them, then the normal active-frame
  hit test applies at 1.60 m range — a cross-up strike. No invulnerability
  frames are coded (she can be hit during 0.22 s startup; teleport is
  instant at active start), no counter-attack mechanic despite the
  "counter-fighter" title. If the opponent is at the arena edge, clamp
  can leave her in front instead of behind.
- **Effects interaction:** teleport out/in bursts 0.7-power violet
  `#bf59ff` at both positions + charge aura + special/KO bursts violet;
  whole-body glow light violet `#a78bfa`. No fade/cloak-swirl — she
  pops, with particles covering the cut.
- **Gap to TARGET:** cloak is a rigid shell (no drape/sway), figure
  reads hunched/bulky at ×1.36 scale rather than tall/slender, mask/eyes
  are colour accents not sculpted features. Cloak-triangle silhouette
  and black/violet identity read correctly.

### 5.6 ORIN — Technical Kicker (100 / 1.00 / 1.05 LOCKED)

- **TARGET look:** medium athletic build, short dark hair. White
  gi-style top with green trim, green sash belt, loose dark trousers,
  off-white ankle wraps, **barefoot**. Colours white/green/dark grey.
  Silhouette: white gi + green sash. Balanced, long-range spinning
  kicks; special = long-range spinning kick, longest kick range.
  Sheet note: strip chest emblem + glove lettering.
- **ACTUAL model:** 12,948 tris, 77 parts, 20 materials, native
  1.55×1.79×0.95 m (deepest — kick pose) → 1.80 m. Lineup render:
  standing side-kick at hip height, white gi top, green sash with long
  trailing tails, black loose trousers, green wristbands, bare kicking
  foot, short spiked dark hair, **small green energy orbs baked around
  the kicking leg/hands**. Anchors: energy `[0.35,1.00,0.55]`,
  fabricPrimary greens `[0.05,0.55,0.28]`/`[0.03,0.38,0.19]`,
  fabricDark `[0.10,0.10,0.12]`, skin `[0.84,0.62,0.46]` + variants,
  hair `[0.12,0.09,0.07]`, fabricLight gi whites
  `[0.93,0.94,0.96]`/`[0.84,0.85,0.86]`, metal `[0.62,0.63,0.66]`.
- **Materials (ACTUAL):** white gi weave (fabricLight, rough 0.80 —
  brightest large surface after SOLA's yellow; bloom/exposure risk),
  green sash weave, dark trouser weave, skin noise, green energy orbs
  emissive `#59ff8c`. CPU ORIN darker/cooler (gi → blue-grey, which
  actually helps tell CPU ORIN from player ORIN-coloured opponents).
- **Moveset (ACTUAL):** walk 3.10/2.54. Punch 6 (1), kick 9×1.05→9 (1)
  at **1.70 m range** — the only normal-move range modifier in the game
  (+0.25 m, per definition); ORIN kick out-ranges everyone's punch by
  0.55 m and ties special reach. **Special: Tempest Spin Kick** (dash,
  base 13 ×1.05 → 14 dmg, chip 2): 7.5 m/s lunge + corkscrew spin —
  mechanically identical to VEXA/SOLA dash specials; "long-range" is
  only true of his normal kick, not the special.
- **Effects interaction:** charge/special/KO bursts green `#59ff8c`;
  whole-body glow green `#4ade80` (coherent); baked orbs + spin +
  green ring is the read. Kick burst is white like everyone — no green
  kick tracer (limb tracers unwired, §4).
- **Gap to TARGET:** gi has no drape/folds, sash tails rigid, orbs are
  permanent props, kick pose frozen (standing leg never steps). White/
  green silhouette reads correctly; barefoot detail present on kick foot.

## 6. Scene / arena — 3D rendered look

**TARGET:** no arena production sheet exists in the inspected files.
The long-term target is the tabletop slab placed in real space (phone
AR, then Quest — CLAUDE_CODE_HANDOFF.md §3); **this Babylon build has no
XR/AR/camera code at all** — it is a flat browser arena. Do not describe
it as locked, walk-around or AR.

**ACTUAL** (`buildArena`/`buildBackdrop`/`buildLights` in game.js;
all values from code, none observed rendering):

- **Slab:** box 12.4 × 0.32 × 4.2 m, top at y=0, centre y=−0.16,
  StandardMaterial `#1b2a3d` blue-slate, specular (0.25,0.30,0.40)
  power 42, receives shadows, plus procedural weave bump/albedo from
  materials adapter (uScale 8×3, level 0.5). Playable clamp is
  x=±5.2 m (core ARENA.halfWidth) — fighters stop ~1.0 m inside the
  slab edge; there are no walls, ring-outs or corner traps.
- **Glowing rim:** rose `#f43f5e` emissive, lighting-disabled strips
  (0.05 high) around all four slab edges at z=±2.06, x=±6.16 — the
  brightest static element; prime bloom candidate.
- **Floor grid:** cyan-teal `#155e75` emissive lines 0.035 wide:
  11 cross-lines at x=−5.65…+5.65 step 1.13, 3 long lines at
  z=−1.3/0/+1.3. Fighters move only on z=0; grid depth is pure staging.
- **Centre emblem:** amber `#f59e0b` emissive torus, Ø2.3 m, tube
  0.045, flat on the slab at y=0.015 — spawns (x=∓2.4) stand outside it.
- **Under-stage:** 90×90 m ground plane at y=−3.2, near-black `#070a12`,
  receives shadows, weave detail uScale 30. Slab floats over void;
  no legs/supports modelled.
- **Sky:** custom gradient shader dome (Ø120 m sphere, infinite
  distance, depth-write off): top deep navy (0.03,0.05,0.13), mid
  indigo (0.10,0.10,0.24), horizon magenta-plum (0.28,0.08,0.16).
  Scene clear colour (0.04,0.05,0.09), EXP2 fog density 0.028, fog
  colour (0.05,0.06,0.11) — pillars/shards fade into indigo.
- **Pillars:** 4 tapered cylinders (Ø0.7 top/1.0 bottom, 10-sided) at
  x=−9.5/−6.4/+6.4/+9.5, z≈−4.6/−6.0, heights 5.5/7.1 m, dark
  `#141c2e`, each with a sky-blue `#0ea5e9` emissive torus band near
  the top. Background only; no collision.
- **Floating shards:** 16 polyhedra (types cycle 0–2, size 0.22–0.62)
  on a ring radius 8–13 m behind the slab (z=−3…−9), y=1.5–6.0,
  `#1e2b45` with faint blue emissive `#123a5c`; bob ±0.28 m at
  0.7 rad/s and tumble continuously. Positions use `Math.random()` —
  **the backdrop layout differs every load** (no seed).
- **Projectile pool:** 4 spheres Ø0.42 m, emissive `#38bdf8` (KAIRO
  only in practice; pool shared, max 1 live per cast given meter cost).
- **Lighting rig:** hemispheric (sky 0.74/0.84/1.0, ground warm
  0.16/0.13/0.10, intensity 0.85); warm key directional
  (1.0,0.89,0.75) intensity 2.3 from (5,9,6); cool fill
  (0.53,0.73,1.0) 0.75 from (−6,3.5,6); cyan rim (0.30,0.78,0.94)
  1.5 from behind (0,4.5,−7) — the rim is what separates dark
  fighters (NYX, BRAM) from the dark sky. Plus pooled effect flash
  lights (§4) and the projectile point light. No environment/HDRI;
  PBR environmentIntensity 0.75 with no env texture means metals rely
  on direct lights.
- **Shadows:** one 2048² shadow map from the key light, PCF
  percentage-closer filtering, medium quality, bias 0.0006. All fighter
  part meshes cast (templates + clones registered); fighters do not
  receive, slab+ground receive. No contact/blob shadow under fighters
  beyond the real shadow map.
- **Post:** DefaultRenderingPipeline (try/catch — silently absent if it
  fails): **bloom on** (threshold 0.72, weight 0.55, kernel 48,
  scale 0.6), **FXAA on**. Tone mapping on, exposure 1.18, contrast
  1.08. Expected bloom sources: slab rim, grid, ring, pillar bands,
  energy parts, projectile, particles. Risk (unverified): SOLA yellow
  / ORIN white gi / VEXA silver hair crossing threshold under key 2.3.
- **Palette summary (ACTUAL):** near-black indigo void, blue-slate
  slab, rose rim, teal grid, amber centre ring, cyan accents — a neon
  night-arena that makes all six fighter colour families pop, at the
  cost of NYX/BRAM dark-on-dark separation resting on rim light.

## 7. Camera behaviour

**TARGET:** tabletop walk-around (future AR stages only).
**ACTUAL:** single FreeCamera, fov 0.72 rad (≈41°), no user control.

- **Select/idle:** slow drift behind the select overlay —
  x=sin(0.12t)·1.6, y=2.3+sin(0.09t)·0.25, z=8.8, target (0,1.1,0).
  (Select screen is DOM with its own opaque radial-gradient background,
  so this drift is mostly hidden — see §8.)
- **Fight follow:** target x = midpoint·0.72, y=1.12; camera x eases
  (dt·4) to midpoint·0.55, y to 2.15+max(fighter y)·0.25, z to
  `clamp(5.6+separation·0.62, 6.6, 9.8)` (dt·3) — dollies out as
  fighters separate, in as they close. At spawn separation 4.8 m,
  z≈8.58; point-blank z=6.6; full-arena separation 10.4 m caps z=9.8.
- **Shake (game.js, ACTUAL):** hit +0.07 punch / +0.12 kick / +0.22
  special, slam +0.25, round end +0.25, capped 0.35 (0.45 round end);
  applied as per-frame random offset (y×0.7), decay `0.001^dt`
  (fast). Effects-module trauma shake is computed but never applied.
- No zoom on KO, no slow-motion, no hitstop/freeze-frame in actual
  play (physics.js defines hitstopMs but nothing consumes it), no
  letterbox. Fighters at opposite edges + camera x-attenuation (0.55)
  means edge fighters sit near frame edges — framing at extremes is
  unverified visually.

## 8. UI / HUD / select screen

**TARGET:** none specified beyond the Android app's HUD conventions
(health bars, 99 s timer, win pips, energy meter). **ACTUAL:** DOM/CSS
over the canvas (`index.html` + game.js wiring), system-ui font,
dark navy `#0b0e17` base, text `#e8ecf4`.

- **Select screen:** full-screen overlay, radial gradient
  `#1e293b→#0b0e17`; title `FISTS OF RAGE` (RAGE in rose `#f43f5e`),
  sub-line "Babylon.js web build · pick your fighter — CPU picks a
  rival · best of 3 · 99s rounds". Six cards (grid, min 150 px):
  turnaround-render image (2080×760 model render, `object-fit:cover`,
  top-cropped to 150 px height — **the full four-view turnaround is
  not visible; you see a cropped slice**, alt text honestly says
  "turnaround render of the model file"), name in fighter UI colour,
  title, HP/SPD/PWR stat bars (normalised to 130/1.40/1.40; green/
  sky/rose fills, numeric values), `SPC: <special name>`, and VEXA's
  amber lock warning. Hover/focus: lift 3 px + rose border. Difficulty
  row EASY/NORMAL/HARD (Normal default, selected = crimson), controls
  help line with kbd chips, "Original fighters only — no Capcom
  content." CPU rival is random from the other five (no mirror, no
  CPU select screen).
- **Loading overlay:** "LOADING FIGHTERS…", rose progress bar,
  per-fighter message ("Loading KAIRO (1/6)"…), error path shows
  "Something went wrong" + message (this error UI is the one screen
  actually observed in the VM — VERIFICATION.md check 11).
- **HUD (fight):** top bar, max-width 1100 px. Each side: fighter name
  (UI colour, CPU suffixed "(CPU)"), skewed (±12°) health bar 18 px —
  green→lime gradient fill, red→orange at ≤28% HP, white ghost bar
  trailing with 0.7 s ease after 0.25 s delay (damage readout),
  draining toward centre; meter bar 9 px below — sky gradient, amber
  when ≥50 (special ready); win pips `●●/●○/○○` in amber. Centre
  timer box (99→0, red at ≤10 s during fight). Combo label at 22%
  height, rotated ∓4°, amber `N HITS!` on the attacker's side.
- **Banners:** centre overlay, huge (clamp 44–110 px) white text with
  rose drop-shadow: `ROUND n` + "P1 vs CPU" (1.5 s), `FIGHT!` (0.8 s),
  `K.O.!`/`TIME UP` + "<name> takes the round"/"Draw round" (2.2 s),
  `YOU WIN!`/`<name> WINS` + "Best combo: N hits", `PAUSED`.
- **Touch controls:** bottom clusters — ◀ ▶ big 72 px circles left;
  JMP/BLK/PUN/KCK/SPC 62 px circles right; translucent navy, crimson
  when pressed; dimmed to 35% on hover-capable devices. Corner buttons
  (Pause P / Sound M / ✕ Change fighter) above the right cluster.
  End panel: REMATCH (crimson) / CHANGE FIGHTER, bottom-centre.
  Keyboard: A/D/◀/▶, W/▲ jump, S/▼/Shift block, J/K/L (or U/I/O)
  punch/kick/special, P/Esc pause, M mute, Enter rematch at match end.
- **Gaps:** no portrait art in HUD, no damage numbers, no special-name
  callout on cast, no pause menu beyond banner, no settings; HUD is
  DOM so it cannot appear inside any future immersive XR session
  (handoff §3 flags Babylon GUI as required work).

## 9. Collision / feel summary (grounded in code numbers)

**ACTUAL authority is `js/core.js` only.** `modules/physics.js` is a
tested standalone impulse model whose in-game adapter is cosmetic
debris; its `knockbackScale()` returns `null` by contract. Numbers
below are what a player actually feels; physics.js divergences follow.

- **Space:** 1D fighting line (x only; z fixed 0), arena clamp
  ±5.2 m, spawns ∓2.4 m, body separation min centre distance 0.78 m
  (only when |Δy|<1.2, both alive; pushes both equally, then clamps —
  cornered fighter can be pushed into the clamp and the other keeps
  the remaining space). Facing auto-flips toward opponent except
  mid-attack. Fixed 60 Hz logic step (accumulator, max 5 steps/frame).
- **Movement feel:** walk 2.17 (BRAM) – 4.34 (SOLA) m/s on a 10.4 m
  stage; back-walk ×0.82; jump apex 1.68 m / 0.78 s air, air drift
  0.92×; no dash/run, no crouch (block pose is the crouch read).
- **Hit feel:** punch 0.39 s total is the safe poke; kick 0.61 s and
  special 0.86 s are commitments (recovery 0.32/0.42 s with no cancel).
  Hitstun 0.28/0.38/0.50 s vs attacker remaining recovery means clean
  punch/kick hits are roughly even-to-plus; specials leave the attacker
  recovering ~0.2 s after defender stun ends if blocked late — punishable.
  Knockback is a velocity (1.6/2.6/3.6 m/s, blocked ×0.55) decaying
  `0.001^dt` grounded — a slide of roughly 0.2–0.5 m, not a launch.
  **Nothing launches, juggles, bounces or wall-splats in actual play**
  except the KO pop (vy 4.2). No hitstop. Camera shake + particles +
  white flash + ghost health bar carry the impact read.
- **Block feel:** chip 12% (min 1, can KO), blockstun 0.16/0.22/0.28 s,
  pushback slide; blocking is grounded-only and stops movement, so
  jump-ins cannot be blocked in the air (but there are no air attacks
  to block — jumping is purely positional/evasive).
- **Special feel:** 50 meter (≈7 landed punches or ~4 kicks + taken
  hits, from 25 start) buys 9–25 damage: BRAM 25 is a round-swinger
  (31% of SOLA's HP), SOLA 9 is a positioning tool. Dash specials
  (7.5 m/s active lunge) cross ~1.65 m during active frames — they
  punish whiffs from mid-range; KAIRO orb (7.5 m/s) forces approach;
  NYX teleport is instant cross-up on active frame; BRAM slam must be
  within 1.25 m (+0.48 m lunge travel) — point blank.
- **CPU (ACTUAL):** reaction/think interval Easy 0.42 / Normal 0.26 /
  Hard 0.15 s (±30% jitter), reactive block chance 25/50/72% when
  player starts an attack within 2.0 m, attack chance 45/70/90% in
  range, special when meter≥50 and distance 1.2–4.2 m
  (30/38/46% per decision), aggression scales with HP deficit.
- **physics.js model (NOT in game):** mass = HP/100 (BRAM 1.30,
  SOLA 0.80), impulse ÷ mass, launch angles 8–58°, launch threshold
  vy 4.6, tumble angular velocity, ground restitution 0.38
  (bounce if impact >3.2), wall restitution 0.45, wall-splat at
  ≥6.5 m/s (+3 dmg, 650 ms stun), ground friction 9 m/s², air drag
  0.12/s, hitstop 45–200 ms, counter-hit ×1.25, combo scaling hook.
  Its move table also differs (punch 8 dmg vs core 6; special 18 vs
  11–18; chip **8% vs core 12%**; block impulse ×0.22 vs core
  knockback ×0.55; default arena ±7.0×±3.2 m vs core ±5.2).
  Adopting it without reconciling would silently change gameplay —
  handoff Phase 1 decision. **In-game today it only spawns debris:**
  4+(damage) cubes capped 14 per damage event, 26 big cubes on KO,
  fighter-UI-coloured, gravity −22, bounce restitution 0.38, wall
  clamp ±5.2, 1.6 s life, shrink-out. Max 90 live cubes.

## 10. Discrepancies found (docs vs code vs assets)

1. **Combo system duplicated:** `modules/combo.js` (scaling/callouts/
   blocked-ends-combo, 9/9 tests) is never loaded by `index.html`;
   in-game combo is core's counter (no scaling, blocked doesn't end
   it). AUDIO.md's integration example implies combo is live.
2. **Physics authority:** physics.js launch/tumble/wall-splat/hitstop
   numbers (incl. chip 8%) do not describe actual play (core.js:
   chip 12%, slide knockback, no launch/hitstop). Debris only.
3. **Effects APIs unwired:** `attachGlow` (light-up limb),
   `spawnTracerSegment` for limbs, and trauma `getShakeOffset` have
   no callers; only projectile trail + bursts/rings/charge are live.
   Attack-start burst fires on whiff too (false impact flash).
4. **Two colour systems:** core UI colour vs materials/effects energy
   colour diverge for KAIRO (teal glow, blue orb/particles) and BRAM
   (lime glow/debris, orange particles). BRAM has no energy material
   in his GLB; NYX has no skin material; only KAIRO has an eye role —
   materials.js anchors for those roles match nothing.
5. **Outfit deviation:** SOLA actual shorts are yellow; definition
   says dark shorts with yellow trim (navy barely present in GLB).
   Baked props follow fighters everywhere: KAIRO hand-orb, VEXA red
   beads + blade ponytail, SOLA speed-lines, NYX foot discs, ORIN orbs.
6. **NYX scale:** native 1.36 m hunched model scaled ×1.36 to the
   "tall slender" 1.85 m def height — bulky cloak shell, not slender.
   Heights for all six are core.js values, not sheet measurements.
7. **CPU tint vs mirror:** tint code/comments say mirror-match, but
   CPU is always a different fighter; tint instead darkens every CPU.
8. **Select cards:** 2080×760 turnaround renders are cover-cropped to
   a 150 px slice — card does not show the turnaround it is named for.
9. **Stale docs:** `modules/MODULES.md` says smoke tests ran on
   "Babylon 7.54 NullEngine" (vendored is 9.40.0; smokes pass on
   9.40.0 via shim, and false-green SKIP/exit-0 without it — no
   package.json/shim committed). README's "GLB parse through Babylon
   loader + template clone OK" was not reproduced in Node by the
   verifier (browser path unverified). FIGHTER_DEFINITIONS.md
   per-fighter "polished v1.4.0" tri counts (KAIRO 7,036 / VEXA
   7,120) are superseded by its own v2 section (12,764 / 12,504);
   repo AGENTS.md roster/quality-gap/conventions still cite v1.4.0
   counts, "no faces", "~3.5–4k tris" against its own v1.5.0 table.
10. **Special identity vs mechanics:** SOLA "rapid multi-hit" = one
    hit; BRAM "grapple" = blockable strike, no throw; NYX "counter-
    fighter" has no counter mechanic; VEXA kick-specialist has no
    kick bonus (ORIN has the range bonus); ORIN special is not
    longer-range than other dash specials.
11. **Arena geometry vs play space:** slab half-width 6.2 m, grid to
    ±5.65 m, but clamp ±5.2 m — ~1 m of slab at each end is
    decoration fighters can never stand on. Backdrop shards are
    randomly placed per load (unseeded).
12. **Payload/loading:** ~18 MB total (Babylon vendor 9.6 MB, six
    GLBs 6.1 MB all loaded up front sequentially); no compression or
    lazy loading — first-load cost on Fold7 is unverified.

## 11. What "done" looks like (visual acceptance checklist)

- [ ] Seen rendering on Fold7 Chrome + desktop; screenshots of select,
      fight, hit/block/special/KO per fighter (Phase 0) — **not done;
      no WebGL in build VM**
- [ ] Per-fighter sheet comparison (Tor multi-tier review, round 1
      always rejected): silhouette, outfit colours (fix SOLA shorts),
      baked-prop removal, NYX proportions, BRAM energy accent decision
- [ ] Colour-system decision: one glow/particle/debris colour per
      fighter (KAIRO teal-vs-blue, BRAM lime-vs-orange)
- [ ] Skeletal animation (Blender rig lane) or Tor explicitly accepts
      procedural whole-body as shipped style; limb tracers/glow wired
      or removed
- [ ] Combo single-sourced; physics authority decided (core slide vs
      impulse launch) with chip % reconciled before any switch
- [ ] Bloom/exposure check on SOLA yellow, ORIN gi, VEXA silver,
      slab rim; NYX/BRAM dark-on-dark separation check; ≥50 fps Fold7
- [ ] VEXA stats locked by Tor (flag removed only then); final SFX
      replace placeholders (Tor tweak-first); no Capcom content;
      GitHub push only on Tor's explicit approval
