# Fists of Rage: game design

The plan for the rebuild. It covers how the game looks, plays and works in AR, for the Galaxy Z Fold7 and Quest 3.

Status: design only, nothing in it is built yet. Fighter numbers live in `design/fighters.json`; the tables here are generated from that file. If this document and an older one disagree, follow this one.

## 1. The game in short

Two fighters, about the size of action figures, battle on a small arena that sits on your real counter. You see it through your phone or Quest. The arena stays where you put it, so you can walk around it, lean in, or make it bigger while the fight goes on.

Three things matter most, in this order:

1. **It stays put.** The arena never slides off the counter.
2. **It feels good to fight.** Buttons respond at once and hits land hard.
3. **It looks finished.** Smooth, textured characters with real movement and light that matches your room.

## 2. Engine

**Unity, with the Universal Render Pipeline (URP) and AR Foundation.** One project makes both versions.

| Need | Fold7 | Quest 3 |
|---|---|---|
| AR system | Google ARCore plug-in | Unity OpenXR: Meta plug-in |
| Real world view | Phone camera | Headset passthrough |
| Finding the counter | Finds surfaces live as you move the phone | Uses the tables saved in the headset's Space Setup |
| Staying in place | Anchor | Anchor |
| Real objects in front of fighters | Depth, if the phone supports it | Depth sensor |
| Lighting | Reads room light from the camera | Fixed soft light with a brightness slider |

On Quest, a table must be marked in Space Setup before the game can find it. If none is found, let the player set the arena by hand with the controller.

Graphics settings to start from:

- Forward rendering, one main light with soft shadows, no other shadow-casting lights
- 4x edge smoothing (MSAA)
- Light bloom on energy effects only, phone only, and switch it off first if speed drops
- Shadows drawn only around the arena, so they stay sharp

## 3. Why it looks blocky now, and the fix

The current fighters are built from code: tubes, balls and boxes stuck together. More triangles will not fix that. The shapes, surfaces and movement all have to be replaced.

| Now | Fix |
|---|---|
| Tubes and boxes | One continuous sculpted body made from the character sheets |
| Flat single colors | Full surface maps: color, bumps, shine and metal |
| Faces made of balls | Sculpted face, painted eyes and brows, blink and hit expressions |
| Hair as solid lumps | Layered hair cards; Vexa's ponytail and Nyx's cape swing on their own bones |
| No skeleton, frozen pose | Full skeleton with real punch, kick and fall animation |
| Lighting that ignores the room | Room light, a real shadow on the counter, and a colored rim light so fighters stand out |

**Art direction:** stylized realism, matching the character sheets. Strong shapes and clean materials that read well at 15 cm tall. Not photo-real, and not cartoon.

The Terminator Chopper game shows the finish to aim for: fine surface detail on every material, a bright rim light, dust and wear, and one shared color grade. Rebuild those ideas in Unity rather than copying its code.

## 4. How each fighter is made

1. **Clean sheet.** Front, three-quarter, side and back. Same outfit in every view, arms away from the body, no logos or lettering.
2. **3D model.** Use an image-to-3D tool that takes several views, such as Meshy. Make three tries and keep the best.
3. **Clean-up in Blender.** Fix hands, face and feet. Separate hair, cape and sashes. Reduce to the budget below.
4. **Surfaces.** One 2048 texture set per fighter on phone, 1024 on Quest.
5. **Skeleton.** Standard humanoid rig, plus extra bones for hair, cape, sash and jacket.
6. **Animation.** Start from ready-made fighting clips, then hand-adjust every hit so the pose is clear and the timing matches `design/fighters.json`.
7. **Approval.** Show the model beside its sheet, turning and fighting, on the real phone. Torrey says yes before the next fighter starts.

Every fighter needs these animations: idle, walk forward, walk back, dash, jump, land, block, blocked hit, light hit, heavy hit, knocked down, get up, thrown, knocked out, intro, win, plus one per move in section 7.

| Budget | Fold7 | Quest 3 |
|---|---|---|
| Each fighter | 25,000 triangles | 15,000 triangles |
| Arena and props | 30,000 | 20,000 |
| Whole scene | 80,000 | 50,000 |
| Draw calls | under 150 | under 150 |
| Speed | steady 60 frames a second | steady 72 |

These are starting budgets. Measure on the real devices and adjust.

## 5. AR: placing and moving the arena

**Placing it**

1. "Move your phone slowly over the counter." Dots appear on the surfaces it finds.
2. A see-through arena follows where you point. It turns red if the spot is too small.
3. Tap to place. Drag to slide it, twist two fingers to turn it.
4. Tap LOCK. The arena rises out of the counter and the fighters step in.

**During the fight**

- **Resize:** pinch with two fingers, or use the small plus and minus buttons. On Quest, grab with both hands and stretch. The range is 0.3 m to 2 m wide, starting at 0.6 m.
- **Move it:** the MOVE button pauses the fight.
- **Lost tracking:** the fight pauses and says "Point at the counter". It continues in the same spot.
- A touch that starts on a fight button never counts as a pinch.

**Walking around it**

- The fighters stay on one line across the arena, so the fight is always fair.
- Left and right follow your view. If you walk to the other side, they swap to match what you see.
- When you stand at the end of the line, left and right would be confusing. The controls keep their last direction until you are 20 degrees past the end, and a small arrow on the floor shows forward.
- **Follow me** is an optional setting. It slowly turns the arena so you always see the fight from the side.

**Making it look real**

- Every fighter and prop drops a shadow on the real counter.
- The arena edge has a thin lip, so it looks like an object and not a sticker.
- Parts of an arena can sink below the counter, as if you are looking into a hole.
- Real objects can block the view of fighters where the device supports depth. Keep it optional, because rough edges look worse than none.

## 6. Fighting rules

**Controls**

| Action | Phone | Quest |
|---|---|---|
| Move, crouch | Thumb stick, left side | Left stick |
| Dash | Flick the stick twice | Flick the stick twice |
| Jump | JUMP button | Push the left stick up |
| Punch, Kick | Two large buttons, right side | A, B |
| Special | SPECIAL button | Right trigger |
| Block | BLOCK button, hold | Right grip, hold |
| Grab | Punch + Block | A + right grip |
| Ultimate | Special + Block, or tap the full energy bar | Trigger + right grip |

Resizing on Quest uses the left grip and right grip together, and only while no attack button is held.

**Basics**

- Best of three rounds, 99 seconds each.
- **Strike beats grab, grab beats block, block beats strike.** This is the heart of the game.
- Low attacks and jump attacks can be blocked too. BLOCK is one button because phone screens are small.
- Blocked hits do 12% damage. Blocking within 6 steps (a tenth of a second) of the hit is a perfect block and takes none.
- Energy fills when you deal or take damage. Quick specials cost 25, main specials 50, ultimates all 100.
- Combos lose power as they go: hits one and two do full damage, then 85%, 70%, 60%, and 50% from there on.
- Fight logic runs at 60 fixed steps a second on both devices, separate from the graphics.

**Making hits feel strong**

- Freeze both fighters for 4 steps on a light hit, 7 on a heavy hit and 12 on an ultimate.
- Flash the point of contact, throw sparks in the attacker's color, and buzz the phone or controller.
- Never shake the camera in AR, because it is your real view. Shake the arena slightly instead.
- On a knockout, slow time to a quarter speed for 1.5 seconds. The player can walk around the final hit.

**Computer opponent:** three levels. Easy blocks rarely and leaves gaps. Normal mixes attacks and punishes misses. Hard reacts to habits but always waits at least 14 steps, so it never feels like cheating. Each fighter follows its own style from section 7.

## 7. The fighters

| Fighter | Role | Health | Speed | Power | Jabs to win* | Kicks to win* |
|---|---|---|---|---|---|---|
| KAIRO | All-rounder | 100 | 1.00 | 1.00 | 17 | 12 |
| VEXA | Kick speedster | 90 | 1.25 | 1.00 | 17 | 12 |
| BRAM | Heavy grappler | 130 | 0.70 | 1.40 | 12 | 8 |
| SOLA | Rushdown | 80 | 1.40 | 0.80 | 21 | 14 |
| NYX | Counter-fighter | 95 | 1.20 | 1.00 | 17 | 12 |
| ORIN | Long-range kicker | 100 | 1.00 | 1.05 | 16 | 11 |

*Hits needed against a 100-health opponent, before combo scaling.

How to read the move tables: damage already includes the fighter's power. Speed is counted in steps, 60 to a second. Reach is a share of the arena's width. Moves in bold cost energy.

### KAIRO, the all-rounder

**Personality:** calm, focused, a little cocky when he wins. **Look:** teal hooded vest, black cargo trousers, glowing gauntlets.

**How he moves:** light boxer's bounce, hands up, weight on the front foot. Clean, direct punches. The gauntlets glow brighter as energy fills.

**How to win with him:** hold the middle with Pulse Shot, and catch jumps with Rising Arc.

**Passive:** Third clean hit in a row charges the gauntlets. The next Pulse Shot flies 40% faster.

| Move | Input | Damage | Energy | Speed (wind-up / hit / recover) | Reach | What it does |
|---|---|---|---|---|---|---|
| Relay Jab | Punch | 6 | free | 5 / 3 / 10 | 14.5% | Fast poke, starts combos |
| Side Kick | Kick | 9 | free | 8 / 4 / 15 | 16.5% | Main damage button |
| Gauntlet Cross | Forward + Punch | 11 | free | 14 / 4 / 20 | 17% | Heavy, big knockback |
| Ankle Cut | Down + Kick | 7 | free | 9 / 4 / 18 | 16.5% | Knocks down |
| Falling Knee | Jump, then Punch or Kick | 8 | free | 6 / 6 / 8 | 15% | Attack from a jump |
| Shoulder Toss | Punch + Block | 10 | free | 6 / 3 / 24 | 11% | Beats blocking |
| **Pulse Shot** | Special | 13 | 50 | 14 / travels / 22 | full arena | Teal orb that crosses the arena |
| **Rising Arc** | Forward + Special | 9 | 25 | 5 / 8 / 26 | 13% | Uppercut that beats jumps |
| **Overcharge** | Special + Block | 26 (5 hits) | 100 | 18 / 30 / 30 | 80% | Both gauntlets fire one wide beam |

**Arena: Skyline Relay.** A rooftop at night, with antenna towers, wet concrete and small lit windows dropping away below the counter. Rain that lands only inside the arena.

**Arena event:** a relay tower charges up. The next fighter to touch it gains 15 energy.

**Effects and sound:** teal arcs, electric hum, sharp synth cracks.

### VEXA, the kick speedster

**Personality:** a performer who treats every fight as a show. **Look:** long silver ponytail, crimson and black outfit, sash ribbons.

**How she moves:** side-on dancer's stance, always swaying. She turns through her attacks and lands balanced. The ponytail and ribbons trail every kick.

**How to win with her:** stay just outside punch range, slip in with Ribbon Step, and chain kicks.

**Passive:** A kick that lands can flow into one more kick without waiting.

| Move | Input | Damage | Energy | Speed (wind-up / hit / recover) | Reach | What it does |
|---|---|---|---|---|---|---|
| Backhand | Punch | 6 | free | 5 / 3 / 9 | 13.5% | Fast poke, starts combos |
| Snap Kick | Kick | 9 | free | 7 / 4 / 13 | 18.5% | Main damage button |
| Axe Heel | Forward + Punch | 11 | free | 13 / 4 / 18 | 19% | Heavy, big knockback |
| Ribbon Sweep | Down + Kick | 7 | free | 8 / 4 / 16 | 18% | Knocks down |
| Dive Heel | Jump, then Punch or Kick | 8 | free | 5 / 6 / 8 | 17% | Attack from a jump |
| Leg Lock Throw | Punch + Block | 10 | free | 6 / 3 / 24 | 10.5% | Beats blocking |
| **Crescent Wheel** | Special | 13 (2 hits) | 50 | 11 / 12 / 20 | 21% | Spinning high kick, two hits |
| **Ribbon Step** | Forward + Special | 8 | 25 | 9 / 8 / 16 | 25% | Slides under projectiles |
| **Red Cyclone** | Special + Block | 26 (6 hits) | 100 | 10 / 36 / 30 | 22% | Handstand spin, ends in a launch |

**Arena: Crimson Stage.** A small theater with red curtains, brass footlights and a polished black floor that mirrors the fighters.

**Arena event:** a spotlight sweeps the floor. Standing in it earns energy 50% faster.

**Effects and sound:** red ribbon trails, whip cracks, a crowd that reacts to combos.

### BRAM, the heavy grappler

**Personality:** a quiet giant, patient and hard to anger. **Look:** bald, thick beard, dark olive singlet, taped forearms, heavy boots.

**How he moves:** low, wide and slow. Every step lands with weight and shakes dust off the arena. He is a head taller and much wider than everyone else.

**How to win with him:** block, walk forward, and get one grab. A single slam changes the round.

**Passive:** His heavy attack does not stop when hit by a single punch.

| Move | Input | Damage | Energy | Speed (wind-up / hit / recover) | Reach | What it does |
|---|---|---|---|---|---|---|
| Palm Shove | Punch | 8.4 | free | 7 / 3 / 12 | 15% | Fast poke, starts combos |
| Stomp Kick | Kick | 12.6 | free | 11 / 4 / 19 | 15% | Main damage button |
| Anvil Hook | Forward + Punch | 15.4 | free | 17 / 4 / 24 | 18% | Heavy, big knockback |
| Boot Rake | Down + Kick | 9.8 | free | 12 / 4 / 22 | 15.5% | Knocks down |
| Body Splash | Jump, then Punch or Kick | 11.2 | free | 8 / 6 / 8 | 14% | Attack from a jump |
| Bear Lift | Punch + Block | 14 | free | 5 / 3 / 24 | 13.5% | Beats blocking |
| **Quarry Slam** | Special | 18.2 | 50 | 8 / 4 / 34 | 14% | Lifts and slams. Cannot be blocked, can be jumped |
| **Iron Shoulder** | Forward + Special | 12.6 | 25 | 14 / 14 / 24 | 30% | Charge that absorbs one hit |
| **Mountain Drop** | Special + Block | 36.4 (2 hits) | 100 | 9 / 4 / 40 | 16% | Leaping slam that cracks the arena |

**Arena: The Foundry.** An iron ring around a working forge, with hanging chains and channels of glowing metal sunk into the counter.

**Arena event:** steam vents hiss, then push anyone standing on them upward.

**Effects and sound:** orange sparks, stone dust, deep metal thuds.

### SOLA, the rushdown fighter

**Personality:** bright, restless, talks through the whole fight. **Look:** cropped white-blonde hair, yellow jacket and shorts, white hand wraps.

**How she moves:** never still. Quick hops and short steps, with afterimages on her dashes. Fast hands and small, snappy kicks.

**How to win with her:** get in and stay in. She loses if the fight slows down.

**Passive:** Dashing before an attack adds 20% reach.

| Move | Input | Damage | Energy | Speed (wind-up / hit / recover) | Reach | What it does |
|---|---|---|---|---|---|---|
| Flash Jab | Punch | 4.8 | free | 4 / 3 / 8 | 13% | Fast poke, starts combos |
| Shin Snap | Kick | 7.2 | free | 7 / 4 / 12 | 15% | Main damage button |
| Sunrise Hook | Forward + Punch | 8.8 | free | 11 / 4 / 17 | 16% | Heavy, big knockback |
| Low Dart | Down + Kick | 5.6 | free | 8 / 4 / 15 | 15% | Knocks down |
| Skip Knee | Jump, then Punch or Kick | 6.4 | free | 5 / 6 / 8 | 14% | Attack from a jump |
| Arm Drag | Punch + Block | 8 | free | 6 / 3 / 24 | 10% | Beats blocking |
| **Sunburst Rush** | Special | 10.4 (5 hits) | 50 | 9 / 20 / 20 | 35% | Five-hit dash |
| **Flash Elbow** | Forward + Special | 6.4 | 25 | 6 / 6 / 18 | 22% | Very fast lunge |
| **Solar Flurry** | Special + Block | 20.8 (10 hits) | 100 | 8 / 44 / 30 | 30% | Ten strikes, last one launches |

**Arena: Sunrise Court.** A painted street court on a desert cliff, with a low sun, a chain fence and warm dust in the light.

**Arena event:** painted strips light up. Dashing over one makes that dash go twice as far.

**Effects and sound:** gold streaks, quick claps, sneaker squeaks.

### NYX, the counter-fighter

**Personality:** silent and unreadable. **Look:** hooded short cape, face mask, glowing violet eyes, black suit, flat boots.

**How she moves:** almost still, then very fast. She glides more than she steps. Before Shadow-Step her outline breaks into smoke, which is the opponent's warning.

**How to win with her:** wait, catch an attack with Veil Counter, then punish.

**Passive:** A perfectly timed block gives 10 extra energy.

| Move | Input | Damage | Energy | Speed (wind-up / hit / recover) | Reach | What it does |
|---|---|---|---|---|---|---|
| Veil Strike | Punch | 6 | free | 5 / 3 / 10 | 14% | Fast poke, starts combos |
| Hook Kick | Kick | 9 | free | 8 / 4 / 14 | 16% | Main damage button |
| Twin Palm | Forward + Punch | 11 | free | 14 / 4 / 19 | 17.5% | Heavy, big knockback |
| Shade Sweep | Down + Kick | 7 | free | 9 / 4 / 17 | 16.5% | Knocks down |
| Night Drop | Jump, then Punch or Kick | 8 | free | 6 / 6 / 8 | 15% | Attack from a jump |
| Cloak Throw | Punch + Block | 10 | free | 6 / 3 / 24 | 11% | Beats blocking |
| **Shadow-Step** | Special | 13 | 50 | 16 / 5 / 20 | 40% | Vanishes, reappears behind and strikes |
| **Veil Counter** | Forward + Special | 9 | 25 | 3 / 24 / 22 | 15% | Catches a punch or kick and returns it |
| **Eclipse** | Special + Block | 26 (4 hits) | 100 | 12 / 30 / 30 | 45% | Arena goes dark, three shadow hits, then the real one |

**Arena: Moonwell Ruins.** Broken pillars around a deep, glowing well that looks cut into your counter. Violet fog spills over the edge.

**Arena event:** the lanterns go out for three seconds. Only eyes, effects and outlines can be seen.

**Effects and sound:** violet smoke, soft whispers, a sudden silence before each strike.

### ORIN, the long-range kicker

**Personality:** disciplined and respectful, bows before and after. **Look:** sleeveless white gi with green trim, green belt, black gloves, bare feet.

**How he moves:** upright martial arts stance with slow, controlled breathing. Long, straight kicks that hold for a moment at full stretch. The belt follows each turn.

**How to win with him:** control distance and land kicks at the very tip.

**Passive:** Kicks that land at full reach do 15% more damage.

| Move | Input | Damage | Energy | Speed (wind-up / hit / recover) | Reach | What it does |
|---|---|---|---|---|---|---|
| Straight Palm | Punch | 6.3 | free | 6 / 3 / 10 | 14% | Fast poke, starts combos |
| Long Side Kick | Kick | 9.5 | free | 9 / 4 / 16 | 21% | Main damage button |
| Turning Heel | Forward + Punch | 11.6 | free | 15 / 4 / 21 | 22% | Heavy, big knockback |
| Reed Sweep | Down + Kick | 7.4 | free | 10 / 4 / 19 | 20% | Knocks down |
| Crane Drop | Jump, then Punch or Kick | 8.4 | free | 6 / 6 / 8 | 18% | Attack from a jump |
| Hip Turn Throw | Punch + Block | 10.5 | free | 6 / 3 / 24 | 11% | Beats blocking |
| **Long Gale** | Special | 13.7 | 50 | 15 / 6 / 22 | 32% | Full spinning kick, longest of any kick except his ultimate |
| **Leaf Hop** | Forward + Special | 8.4 | 25 | 10 / 8 / 16 | 24% | Hops over low attacks into a kick |
| **Tempest Circle** | Special + Block | 27.3 (4 hits) | 100 | 13 / 34 / 30 | 34% | Three spinning kicks in a ring of wind |

**Arena: Windwater Dojo.** A wooden platform in a bamboo garden, with a stream that runs across and falls off the edge of your counter.

**Arena event:** a gust blows for four seconds. Moving with it is faster and moving against it is slower.

**Effects and sound:** green leaves, rushing wind, wooden knocks.

## 8. Things that appear in the fight zone

- **Arena events:** one every 25 to 35 seconds, with a two-second warning. They never deal damage.
- **Pickups:** one at a time, dropped in the center. A heart restores 10 health, a spark gives 25 energy, and a shield stops one hit. At most two per round.
- **Reactive props:** crates, lamps and bottles break when someone is knocked into them. For looks only.
- **Fair mode:** turns events and pickups off.

Best AR moments: the arena rising from the counter, water and rubble falling off the edge, a knocked-out fighter tumbling toward the floor, and winners who turn to look at the player.

## 9. Screens and modes

**Start to fight:** Title, choose mode, choose fighter, choose opponent, choose arena, place it, fight, results, rematch. A rematch keeps the arena where it is.

- **Phone:** health, names, timer and energy along the top. Stick on the left, buttons on the right. Nothing overlaps, folded or open.
- **Quest:** health and timer float above the arena and turn to face you. The fighter menu is a row of small figures you pick up.

| First version | Later |
|---|---|
| Quick fight against the computer | Two players over Wi-Fi, sharing one arena |
| Arcade: beat the other five in a row | Watch mode: computer against computer |
| Training: endless health, move list on screen | Photo mode with slow motion |
| Play without AR, on a normal screen | Room-size giants |

## 10. Project setup

```
Assets/Fists/
  Core/       fight rules, no graphics, fully tested
  Data/       fighters.json, copied from design/
  Arena/      fighters, effects, sound, health bars
  Phone/      camera, placement, touch controls
  Quest/      passthrough, placement, controllers
  Fighters/   one folder each: model, textures, clips, effects
  Arenas/     one folder each
  Tests/
```

- Core never refers to Unity graphics or AR. Both devices run the same rules.
- Resizing changes one parent object. It never touches speed, reach or damage.
- Every move reads its numbers from `fighters.json`. No numbers are written into code.

## 11. Build order

| Step | What gets made | Finished when |
|---|---|---|
| 1 | A plain box that locks to the counter and resizes | It stays put on a real Fold7 while you walk around it |
| 2 | The same box on Quest 3 | Same proof on the headset |
| 3 | Full fight with placeholder fighters | Torrey plays best of three on his counter |
| 4 | KAIRO finished, with Skyline Relay | Torrey approves him beside his sheet |
| 5 | VEXA finished, with Crimson Stage | A full KAIRO against VEXA match looks final |
| 6 | BRAM, SOLA, NYX, ORIN and their arenas | Each approved, one at a time |
| 7 | Arcade, training, pickups, sound, tuning | Steady speed on both devices, on video |

Do not start step 3 until step 1 passes on the real phone.

## 12. Still needed

- BRAM's character sheet. SOLA, NYX and ORIN also need a true three-quarter view.
- Unity's Android and Quest parts installed on the build PC.
- Torrey's approval of the names, moves and arenas in this document. They are proposals until he says yes.
- A check that the Fold7 supports Google's AR system. Step 1 answers it.

## 13. Rules

- All fighters, names, moves, art and sounds are original. Nothing is taken from Street Fighter or Mortal Kombat.
- Knockouts are dramatic, not gory.
- "It works" means video from the real device.
- Ask Torrey before spending money or credits, publishing, or changing a fighter's health, speed or power.
