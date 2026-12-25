# FIGHTER_DEFINITIONS.md — Fists of Rage roster

Six original fighters. KAIRO/VEXA defined from their production sheets and
FIGHTER_PRODUCTION.md; BRAM/SOLA/NYX/ORIN defined by Tor's swarm board
2026-12-25, sheets generated to the KAIRO/VEXA standard (four angles:
front / three-quarter / side / back, light-grey studio, name below).
Stats LOCKED by Tor 2026-12-25 (harder archetype spread). KAIRO baseline HP 100 / speed 1.0 / power 1.0.

## KAIRO — balanced all-rounder
- **Look:** young man, short dark hair, athletic build.
- **Outfit:** teal-and-black sleeveless hooded vest over teal top, black
  cargo trousers with teal straps, black fingerless gloves, forearm wraps,
  teal-accent sneakers.
- **Colors:** teal / black.
- **Style:** balanced; energy-projectile special (blue orb stance in model).
- **Stats direction:** mid HP / mid speed / mid power.
- **Assets:** sheet + GLB (4,024 tris) in game since v1.2.

## VEXA — fast kick specialist
- **Look:** woman, very long silver high ponytail, athletic build.
- **Outfit:** crimson-and-black strappy crop top, black leggings with
  crimson diagonal panels and sash ribbons, black fingerless gloves,
  white/crimson sneakers.
- **Colors:** crimson / black / silver.
- **Style:** speed and spinning/high kicks (high-kick pose in model).
- **Stats direction:** lower HP / high speed / mid power. Assigned
  HP 90 / speed 1.25× / power 1.00× in v1.3.0 — pending Tor
  confirmation, not locked.
- **Assets:** sheet + GLB (3,572 tris) in game since v1.2.

## BRAM — heavy grappler
- **Look:** massive muscular man, bald, thick dark beard, olive skin.
- **Outfit:** sleeveless dark-olive wrestling singlet, off-white taped
  forearms, heavy dark boots.
- **Colors:** dark olive / black / off-white tape.
- **Style:** slow, high HP, high power, close-range slams.
- **Special:** close-range slam/grapple (per definition).
- **Stats direction:** highest HP / slowest / highest power.
  *Locked:* HP 130, speed 0.7×, power 1.4× (relative to KAIRO = 100/1.0/1.0).
- **Sheet:** `assets/fighters/bram-production-sheet.webp` — verified
  2026-12-25: four angles, clean anatomy, definition matched.

## SOLA — fast striker
- **Look:** lean athletic woman, cropped white-blonde hair, warm brown skin.
- **Outfit:** yellow-and-white athletic top, dark shorts with yellow trim,
  off-white hand wraps and shin wraps, light training shoes.
- **Colors:** yellow / white / dark navy.
- **Style:** fastest in roster, low HP, rapid multi-hit dashes.
- **Special:** rapid multi-hit dash (per definition).
- **Stats direction:** lowest HP / fastest / lower power per hit.
  *Locked:* HP 80, speed 1.4×, power 0.8×.
- **Sheet:** `assets/fighters/sola-production-sheet.webp` — verified
  2026-12-25: four angles, clean anatomy, definition matched.

## NYX — evasive counter-fighter
- **Look:** tall slender figure, hooded short dark cloak (hood up),
  lower-face mask, violet eyes.
- **Outfit:** dark fitted bodysuit with violet accents, cloak, dark boots,
  fingerless gloves.
- **Colors:** black / violet.
- **Style:** balanced, evasive counter-fighter.
- **Special:** shadow-step (per definition).
- **Stats direction:** mid HP / high evasion-speed / mid power.
  *Locked:* HP 95, speed 1.2×, power 1.0×.
- **Sheet:** `assets/fighters/nyx-production-sheet.webp` — verified
  2026-12-25: four angles, clean anatomy, definition matched; violet
  eyes and mask read clearly, cloak silhouette distinct.

## ORIN — technical kicker
- **Look:** medium athletic build, short dark hair.
- **Outfit:** white gi-style top with green trim, green sash belt, loose
  dark trousers, off-white ankle wraps, barefoot.
- **Colors:** white / green / dark grey.
- **Style:** balanced, long-range spinning kicks.
- **Special:** long-range spinning kick (per definition).
- **Stats direction:** mid HP / mid speed / mid power, longest kick range.
  *Locked:* HP 100, speed 1.0×, power 1.05×.
- **Sheet:** `assets/fighters/orin-production-sheet.webp` — verified
  2026-12-25: four angles, clean anatomy, definition matched.

## Silhouette check (720px readability)
BRAM widest/heaviest, SOLA leanest with bright yellow/white, NYX hooded
cloak triangle, ORIN white gi + green sash, KAIRO teal hood, VEXA silver
ponytail + crimson. All six read apart by shape and color alone.

## Workstream B — done 2026-12-25
Sheets approved by Tor; procedural GLBs built for all four (BRAM 4,464
tris, SOLA 3,272, NYX 4,116, ORIN 3,528), parser-verified with the app's
own GlbModel, proof renders from the model files. All six fighters wired
into the app in v1.3.0 (select + fight, player and CPU) with the locked
stats below. Meshy/Krypto hero renders from the sheets remain the
quality jump (BUILD_BRIEF 2a).

## Roster stats (locked 2026-12-25)
| Fighter | HP | Speed | Power |
|---|---|---|---|
| KAIRO | 100 | 1.00 | 1.00 |
| VEXA | 90 | 1.25 | 1.00 |  ← assigned in v1.3.0 from direction-only (lower HP/high speed/mid power), **pending Tor confirmation, NOT locked** |
| BRAM | 130 | 0.70 | 1.40 |
| SOLA | 80 | 1.40 | 0.80 |
| NYX | 95 | 1.20 | 1.00 |
| ORIN | 100 | 1.00 | 1.05 |

## Sheet approval (2026-12-25)
Tor accepted all sheets as concept targets. Modeler notes: strip text
labels/logos (NYX label, SOLA label+logos, ORIN chest emblem + glove
lettering); SOLA jacket ON in all views (upload inconsistent); new three
have front/front/side/back, no true 3/4. Tor uploads: VEXA
113710_0_mh17.webp, KAIRO 113709_1_9xal.webp, ORIN 113740_2_qgjo.png,
NYX 113739_3_1rm3.png, SOLA 113738_4_iqm1.png in workspace/user/files/.
