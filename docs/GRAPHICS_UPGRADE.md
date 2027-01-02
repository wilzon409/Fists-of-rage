# Graphics and quality upgrade

For Codex, Claude Code, OpenCode and anyone building Fists of Rage. Written 2027-01-01.

Use with `docs/ART_PROMPTS.md`, which has the basic terms and the six fighter descriptions. This file adds the next level. Everything here is a plan to test. Lines with a link come from that source.

## 1. What makes the biggest difference

Do them in this order. Each one only pays off if the ones above it are done.

| Order | Upgrade | Why |
|---|---|---|
| 1 | Real sculpted fighters in place of the code-made stand-ins | No lighting or effect can hide a simple body |
| 2 | Light from the real room, plus contact shadows | Makes them look like they stand on your table |
| 3 | Skin, cloth, leather and hair each get their own material | Stops everything looking like plastic |
| 4 | Body mechanics and hit reactions | Makes movement look human |
| 5 | Effects, sound and vibration on the same step as the hit | Makes hits feel strong |
| 6 | Arena detail and events | Gives the fight a world |

## 2. Terms to use

### Body and geometry

| Say this | It means |
|---|---|
| **High-poly to low-poly bake** | Sculpt with huge detail, then copy it onto a light model |
| **Anatomical landmarks** | Collarbones, kneecaps, shoulder blades and tendons in the right places |
| **Deformation topology** | Mesh rings placed where the body bends |
| **Corrective blend shapes** | Small fixes so elbows, knees and shoulders do not collapse |
| **Twist bones** | Extra bones so forearms do not wring like a towel |
| **Blend shapes (facial)** | Blink, grit, pain, shout and win faces |
| **Texel density** | Even sharpness across the body. Give the face more |
| **LOD** | Lighter copies used when the fighter looks small |
| **Bevelled edges** | Slightly rounded edges that catch light. Nothing real is razor sharp |

### Skin, cloth and hair

| Say this | It means |
|---|---|
| **Pre-integrated skin shading** | A fast way to fake soft light through skin |
| **Thickness map** | Marks thin areas, such as ears and fingers, that glow when lit from behind |
| **Micro-detail normal map** | Pores and fabric weave seen up close |
| **Roughness variation** | Shinier nose and forehead, duller cheeks |
| **Cavity and ambient occlusion maps** | Darker creases and seams |
| **Sweat and damage mask** | Skin gets shinier and clothes dirtier as health drops |
| **Fabric sheen** | The soft edge glow on cloth |
| **Anisotropic highlight** | The long streak of shine on hair |
| **Hair shells** | Solid sculpted hair pieces. Use these on Quest, not see-through cards |
| **Spring bones** | Simple bones that make ponytails, straps and capes swing |

### Light and camera

| Say this | It means |
|---|---|
| **AR light estimation, Environmental HDR** | The phone reads your room's light and copies it |
| **Main light direction** | Game shadows fall the same way as real ones |
| **Ambient spherical harmonics** | Soft room light from every side |
| **Environment probe** | Real room colors reflected in metal and wet floors |
| **Shadow catcher** | An invisible surface that shows only the shadow on your table |
| **Contact shadow** | The small dark spot where a foot meets the floor |
| **Depth occlusion** | Your hand or mug correctly hides the fighters |
| **Linear color, ACES or neutral tone mapping** | Natural bright and dark areas |
| **Color grading LUT** | One look applied to the game, never to the camera picture |

### Movement

| Say this | It means |
|---|---|
| **Kinetic chain** | Power runs foot, hip, chest, shoulder, fist |
| **Center of mass over the base** | The body stays balanced |
| **Foot locking, foot IK** | Feet never slide |
| **Overlap and drag** | Hair and cloth follow late and settle late |
| **Pose-to-pose with holds** | Strong readable poses |
| **Additive hit reaction** | A quick flinch added on top of any move |
| **Look-at** | Head and eyes stay on the opponent |
| **Breathing and idle variation** | Never frozen still |
| **Animation canceling** | One move flows into the next as a combo |

### Effects

| Say this | It means |
|---|---|
| **Flash, shape, sparks, residue** | The four layers of every impact |
| **Flipbook texture** | A small animated picture for smoke or fire |
| **Erosion, dissolve** | Effects break apart instead of just fading |
| **Distortion ripple** | Air bends around a big hit. Phone only, if speed allows |
| **Emissive pulse** | Trim lights up as the special charges |
| **Dynamic light flash** | The hit lights both fighters for a moment |
| **Impact decal** | Cracks, scuffs or frost left on the floor |
| **Object pooling** | Effects made once and reused, so there are no stutters |
| **Overdraw** | See-through layers stacked up. The main cause of slow effects |

## 3. Prompts

Replace [FIGHTER] with the fighter line from `docs/ART_PROMPTS.md` section 5.

**Sculpted body**

> Game-ready 3D character of [FIGHTER], matching the reference sheet exactly. Realistic adult proportions with clear anatomical landmarks. A-pose, arms 45 degrees out, five separated fingers, neutral face. One watertight body with separate outfit, hair and accessory meshes. Crisp silhouette, bevelled edges, real fabric thickness, seams and stitching. PBR textures: base color with no baked light, normal, roughness, metallic and ambient occlusion. High-poly source for baking. No base, no weapon, no text, no logo.

**Face close-up sheet**

> Close-up face sheet of [FIGHTER], same person in every picture: neutral, focused, gritting teeth, hit in the face, shouting, winning. Front view, even soft light, natural skin with pores and uneven shine, clear eyes with a small catchlight, plain gray background. No text.

**Material pass**

> In Blender, give this fighter separate materials for skin, eyes, hair, cloth, leather, rubber and metal. Skin: roughness changes across the face, fine pore normal map, thickness map for ears and fingers. Cloth: visible weave and soft edge sheen. Leather: creases and worn edges. Metal: scratches and fingerprints in the roughness map only. Keep base color free of shadows. Show a turntable in soft daylight, warm indoor light and dim light.

**Animation pass**

> Animate [MOVE] for [FIGHTER] in [STYLE]. Use the frame counts in design/fighters.json exactly. Start from the fighting stance. Power travels foot, hip, chest, shoulder, then the striking limb. Full reach on the first hit frame. Back foot pivots, planted foot stays locked. Hair, straps and cloth follow two to four frames late. Recover to the same stance with no pop. In place, no root motion. Show front and side previews at full speed and quarter speed.

**AR lighting, Unity**

> In the Unity URP project, connect AR Foundation light estimation to the scene on the phone. Use main light direction, intensity and color for the key light, ambient spherical harmonics for fill, and environment probes for reflections. Smooth changes over half a second so light never flickers. If a value is missing, use a soft overhead light. Add a shadow catcher on the detected table and a contact shadow under each foot. On Quest, check what is supported first and use the fallback light if it is not. Compare photos with it on and off in a bright, a warm and a dim room.

**Skin shader, Unity**

> Make one mobile URP skin shader using pre-integrated skin shading, a thickness map and a detail normal map that fades out with distance. Do not use Complex Lit or screen-space scattering. Build a cheaper Quest version. Report the frame time of each with two fighters on screen on the real device.

**Impact effect, Unity**

> Build a pooled impact effect with Unity's Particle System, placed at the exact contact point. Layer 1, one-frame flash mesh. Layer 2, ring shape in the fighter's color facing along the hit. Layer 3, 12 to 20 solid sparks thrown away from the hit, with gravity and a floor bounce. Layer 4, a small dust puff that fades within half a second and fades out near the camera. Add a brief light flash on both fighters. Make light, heavy and special sizes. Start it on the same step as the freeze, sound and vibration.

**Arena**

> Game-ready tabletop diorama of [ARENA], square, about 7 units wide with fighters 1.8 units tall. Clear flat fighting floor in the middle, detail and height only around the edge, nothing blocking the view from any side. Believable layers: structure, medium props, small clutter, dirt and wear. Trim-sheet textures, wet and dry areas in the roughness map, a finished cut-away edge that looks good from the side. One moving feature and one light source that tells you where you are.

**Words to leave out**

> no plastic skin, no wax, no extra fingers, no fused fingers, no melted face, no baked shadows, no floating parts, no symmetrical scratches, no copied characters, no logos, no text

## 4. Look for each fighter

| Fighter | Material to get right | Movement to get right | Effect look |
|---|---|---|---|
| KAIRO | Matte technical fabric, glowing teal trim | Light bounce, quick hips, snap back to guard | Clean teal pulses, thin rings |
| VEXA | Leather, silver hair shine | Long lines, spinning momentum, ponytail drag | Crimson crescents, sharp edges |
| BRAM | Stretch wrestling fabric, rough skin and beard, forearm tape | Slow start, heavy landing, floor reacts | Rock, dust, orange embers |
| SOLA | Bright jacket, sweat shine | Constant rhythm, short fast punches | Warm gold flares |
| NYX | Soft dark cape, dull metal | Low, quiet, sudden stops | Violet smoke that dissolves |
| ORIN | Woven cotton jacket, worn green belt | Still, then one full-power strike | Leaves and bending air |

BRAM's art sheet is still missing. His row comes from the written design only.

## 5. Features that raise quality

**Add first**

- Training mode that shows damage, speed and hit shapes
- Input buffer, so a button pressed slightly early still counts
- Different hit sounds for block, light, heavy and special
- Phone vibration and Quest controller vibration on hits
- Damage you can see: sweat, dust, torn cloth, tired stance. No gore
- A walk-around knockout replay in slow motion. The player is the camera
- Short intro and win pose for each fighter
- Auto quality setting that lowers effects before the phone gets hot

**Add later**

- Arena events that use the real table edge
- Color and outfit choices
- Photo mode
- Color-blind effect colors, a reduced-flash setting and left-handed buttons
- Two players on one table

**Leave out**

- Camera shake. In AR it breaks the picture and can cause discomfort. Shake the arena
- Screen-wide blur and heavy bloom on Quest
- Random damage from physics. The rules decide hits

## 6. Technical facts checked

| Fact | Source |
|---|---|
| On Android, Environmental HDR gives main light direction and intensity, ambient light and reflections | [Google](https://developers.google.com/ar/develop/c/light-estimation) |
| Support for each light value differs by device, so each needs a fallback | [Unity](https://docs.unity3d.com/Packages/com.unity.xr.arfoundation@5.1/api/UnityEngine.XR.ARFoundation.ARLightEstimationData.html) |
| Unity advises against the Complex Lit shader when speed matters | [Unity](https://docs.unity3d.com/Manual/urp/configure-for-better-performance.html) |

Not checked: how much of this runs at full speed on the Fold7 or Quest 3. Add one upgrade at a time and measure on the device.

## 7. Finished means

Finish KAIRO and his rooftop completely before starting another fighter. Send back anything that fails.

1. From 20 cm away, skin, cloth and metal look like different materials
2. In a photo, his shadow falls the same way as a real mug's shadow
3. With color removed, you can still tell who he is from the outline
4. At quarter speed, feet never slide and elbows never collapse
5. With the sound off, a heavy hit still looks heavy
6. With the picture hidden, a heavy hit still sounds heavy
7. Speed stays at 60 on the Fold7 and 72 on Quest 3 through a special, for 20 minutes
8. Torrey says yes after seeing it on his own table

## 8. Prompt for the building agent

> Read AGENTS.md, docs/GAME_DESIGN.md, docs/ART_PROMPTS.md and docs/GRAPHICS_UPGRADE.md. Work on KAIRO and Skyline Relay only. Follow the order in section 1 and add one upgrade at a time. After each, show a before and after picture, the frame time on the real device, and which section 7 checks pass. Use free tools first. Ask before spending money or credits. Do not change the numbers in design/fighters.json. Stop and ask for approval before starting a second fighter.
