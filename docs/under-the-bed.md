# Under the Bed residents, bosses and completion

[Documentation index](README.md)

## Access and route

`ETGFanfic.underBedUnlocked` requires a completed bed/calendar dream (`dreamFastest > 0`
or a recorded daily completion); boss rush alone does not open it. Baby sneezes near
the locked entrance as a hint. Once open, any selectable hero can crawl under through
the bedroom's `UNDER_BED` spot.

The three-floor route uses `Dream.Kind.UNDER_BED`. Each floor has four or five combat
rooms, two locked treasure rooms with the usual gun/item split, a shop and a boss.
The heroes keep their gear, health, currency, toys and chosen curses between floors.
The first two exits lead deeper. After the personal fight the exit returns to the
bedroom. No disk save, Dream record or kingdom win is involved. The clear screens
show cumulative play time, excluding menus and the Fast Forward speed multiplier.

| Floor | New residents alongside the original seven | Boss |
| --- | --- | --- |
| The Dustlands | Odd Sock and Sir Slips-a-Lot | Dust Devil, The Vacuum or Domino Rex |
| Lost & Found | Channel Changer and Chattering Teeth | Jack-in-the-Box, The Claw or Queen of Cards |
| The Deep Dark | The Other Sock and Night Light | The hero's personal boss |

Residents carry forward. The first two floors each draw independently from
three bosses with equal odds. Every hero can encounter all nine pairs.
Battle music follows the floor.
The Dustlands use *Full Sail Through the Gale*, Lost & Found uses
*All Systems Play* and the Deep Dark uses *When the Dark Sings Back*.
The floor theme returns after the boss death animation finishes.

## Floor bosses

Dustlands bosses have 520 HP, Lost & Found bosses 630 HP. Each cycles through
three attacks. Below half health the pauses between beats shrink by 20% and
recovery drops from 0.72 to 0.48 seconds. Hard's usual boss pace applies.

| Boss | What to watch |
| --- | --- |
| Dust Devil | Five arms turn through ten pulses, reversing halfway. The first spiral also changes curvature in flight. Dodge the aimed stars on the second and the wobbling gusts on the third. |
| The Vacuum | The nozzle pulls for 1.35 seconds. Rolling suspends the pull. Alternating marbles bounce once. Ring volleys and curling fans follow. |
| Domino Rex | Seven tiles topple in sequence. Watch the gold tile for the next burst. Each red pip takes fresh aim. The row reverses for a sweeping fan, then each tile sends out curling pips. Tiles near the hero fall harmlessly. |
| Jack-in-the-Box | The live box shivers before Jack springs out. Watch for swaying stars, freshly aimed fans of balls, then curled streamers. Jack changes boxes between attacks. |
| The Claw | Two toy towers change position between volleys, skipping occupied spots. Use them against the closing pincers, opening pincers with aimed stars, then curved hooks. |
| Queen of Cards | Four fans leave a gap on alternating sides for pink diamonds and blue triangles. The second deal folds in and opens again. The third bends each suit in a different direction. |

## Floor identity and special encounters

Each floor has two palettes and five combat layouts. The room just before the
boss always hosts the special encounter. Other fights draw from the four
remaining layouts without replacement. Entrances, shops and treasure rooms use
the local tiles and props. The [soundtrack](assets.md) changes on descent.

| Place | Scenery and music | Special encounter |
| --- | --- | --- |
| Dustlands | Sunlit oak, slippers, picture books and spools. *A Sail of Dust* | **Slipper Relay** in a 23×10 room. Three skidding slippers arrive one at a time, backed by a marble, a sock, then a kit and a croc. Earn spread ammo alongside the normal reward. |
| Lost & Found | Studded boards, colourful brick towers, cables and dice. *Missing Pieces* | **Toy Box** in a 17×14 court. Take a free D chest immediately or clear three waves for a free A chest. The choice pauses play. The prize replaces the ordinary reward and leaves the guaranteed key for a regular fight. |
| Deep Dark | Violet quilting, stitched stars, moon lanterns, candles and eyes peering from suitcases. *Don't Look Down* | **Midnight Reunion** in a 19×12 room. The socks perform together, Night Light arrives with a Quilt Moth, then the socks return with Night Light. A blank drops alongside the normal reward. |

Hard adds a Lost Marble to each wave. All events wait for pending residents
and living enemies to clear before advancing. The dedicated resident tests,
forced enemy selection and Tough Crowd take precedence over scripted waves.
The balancing bot takes the Toy Box challenge.

## Lost Toys and curses

At each entrance pick one of three unowned toys. The pause screen lists the
collection. Each bonus pick draws another three from the remaining toys.

| Lost Toy | Effect |
| --- | --- |
| Yo-Yo | Plain bullets pierce, turn back at about four units or after exhausting wall bounces, and can hit again on return |
| Toy Soldier | Every third plain bullet fires a gold twin four degrees off course. The counter crosses floors and the twin also benefits from Yo-Yo |
| Toy Magnet | Plain shots gain 65 degrees per second of homing |
| Race Car | Plain shots travel 30% faster |
| Star Stamp | Every fifth plain shot turns gold and deals double damage. The count survives descent and the soldier copies the bonus |
| Rubber Ball | Two extra wall bounces on plain shots |
| Piggy Bank | Double coins |
| Spring Shoes | 50% longer rolls |
| Teddy Bear | Landing clears nearby bullets on a five-second cooldown |
| Cowboy Hat | First shot after rolling hits 50% harder |

Special projectiles such as rockets, splitting rounds and bananas keep their
own behavior. The soldier counts individual eligible pellets and burst rounds.
It copies direct damage, speed, size, delay, piercing, bounces and homing.

Choose one curse before the toy selection on each descent. Both persist through
the finale and appear on the HUD. A free chest is an unlocked B-tier chest
at the new entrance. An extra toy grants a second pick there.

| Entering | Free chest | Extra toy |
| --- | --- | --- |
| Lost & Found | Fast Forward (1.2× speed) | Lights Out (limited visibility) |
| The Deep Dark | Small Blanks (shorter range) | Slow Reload (30% longer) |

There is no random rule roll. Forced [Dream rules](dreams.md) still work for
testing. Combat-only rules pause in the shop, treasure rooms and boss arena.

Tough Crowd draws equally from four residents for regular encounters and
reinforcements. Odd Sock, The Other Sock and Chattering Teeth cost two points
each. Channel Changer costs three and counts toward the heavy formation cap.
All four keep their regular stats. The personal boss stays the same.

## Encounter rules

On normal difficulty, `StoryDirector` sizes each regular encounter for the selected hero.
Depth and room size set the starting budget. Roomy fights get one extra point before
the hero multiplier, and a fractional point gives a chance to round up. Hard mode uses
its own larger groups. See the [floor benchmark](balancing.md#under-the-bed-floor-calibration)
for the survival target and measured routes.

Simultaneous residents cap at four normal or five hard. Wind-up Beetles
and Sir Slips-a-Lot share a single pursuer slot. Heavy formation caps are one in small rooms,
two in roomy fights, or three in deep hard-mode fights. Both active and pending actors
count. Rolling the total budget and admitting the next spawn are separate constraints.

Regular attacks communicate through body preparation rather than floor aim lines.
Their current formations are defined in `BedCritter` and `BedHeavy` (counts below are
before any world boss styling, which does not apply to these regular enemies).

| Resident | Current attack |
| --- | --- |
| Dust Mite | Five-shot fan, then three shots chosen from four gaps, leaving a rotating opening |
| Odd Sock | Locks its aim, then sends a tumbling sock halfway to the target. It turns inside out and pops into 12 spokes, alternating straight and wobbly shots |
| Sir Slips-a-Lot | Backs up with wiggling ears, then skids straight for one second. Seven pairs curl away from its wake at 0.14 s intervals. It brakes and sneezes three shots that bounce once. A crash ends the wake early and cancels the sneeze |
| The Other Sock | Its inside-out sock bursts into four golden kernels. Each intact kernel pops 0.31 s later into three shots 120° apart |
| Chattering Teeth | Three clacks 0.18 s apart. Each takes fresh aim and launches three parallel bullets spaced 0.44 units apart, with the middle one on the player or decoy |
| Channel Changer | Three rapid five-shot bursts. The first shot of each burst takes fresh aim, then the four trailing shots wobble in opposing directions |
| Night Light | A hoop opens to 2.3 units across and travels toward the hero. Three of its 24 positions are missing on the open eye's side. After 0.82 s, three golden fireflies follow the hero or decoy at up to 75°/s. They turn red and fly straight after 0.85 s or within 0.75 units of the target |
| Wind-up Beetle | Pursuit with sideways exhaust, then a ten-shot ring after stopping |
| Lost Marble | Two bank shots toward each side wall, three direct shots, then one reacquired shot |
| Little Dust Bunny | Three-shot fan, then a two-shot follow-up; can be squished |
| Clothespeg Croc | Two five-tooth closing courses and a four-shot central fan |
| Quilt Moth | Four parallel ribbons of six bullets; fixed heading and shared translated courses |
| Tumble Die | Two thirteen-shot open squares, 0.22 s apart, second rotated 12 degrees |

When Odd Sock and The Other Sock are both resting in view within 2.4 units
with a clear path, they hop together. Odd Sock goes first. Each launches one
sock and recovers before the partner winds up. Mixed Up leaves the duet alone. Cover,
separation, freezing or a partner's death ends the duet. A blank pauses both.
The [dev shortcuts](debugging.md#shortcut-reference) offer solo fights for all four,
plus the sock reunion and a separate dust projectile comparison.

Sock shots flip colour, slow down and flash a white rim for 0.18 s before
bursting. Cover, hits and blanks can stop the sock or an individual kernel.
Killing the shooter leaves shots already in flight active.

Before difficulty scaling, the Croc's closing teeth travel at about 4.19 world units
per second and its central fan at about 3.53.

The die leaves a three-pip doorway in each layer. Regular recoveries are intentionally
longer than boss beats; changing bullet counts, pauses and crowd caps together can make
a room much harder than an isolated pattern. See [balancing](balancing.md).

## Hero-specific bosses

All six encounters currently use the Fluffy King’s standard 1.0× fight camera for playtesting.

| Hero | Resident | Pattern identity |
| --- | --- | --- |
| Baby | Dust Bunny | Piles inhaled from the room's edges, a seven-lane sneeze chain, evenly spaced lintels that hang a breath then sweep the lane, and tumbling clumps that read your walk |
| Boy | Monster Under the Bed | Evenly spaced crease walls, pleats that flare out and fold back, a mattress quake whose fast and slow sections trade places, a hem that wraps as it passes, and a pillow fort that blooms full circles of feathers |
| Sister | Sock Ninja | A marked dash across the sheets, an evenly spaced shuriken pinwheel, closing scissors, and a full clothesline curtain |
| Granny | Yarn Hydra | Heads that pluck in turns, curled stitches with a straight pompom shuttle, expanding rings of evenly spaced beads, a braid with even initial spacing, and the traded knot that reads your walk |
| Grandad | Wind-up General | Ricochet banks, four blocks of marching ranks that fan out into charging lines, evenly spaced clock-face rings, a spring-shell battery with a walking gap, and a drumroll of stars that sway together |
| King | Lint Regent | Evenly spaced button rows crossing on alternating axes, paired diagonal button processions with openings beside each star, two curling strings behind the necklace seal, and a broad sceptre sweep |

`Boss.underBed(hero)` selects the identity. `BedBoss` owns timing and signatures;
`BedPattern` builds the follow-up patterns. The Lint Regent plays four distinct
moves per cycle. The other residents play five. Turns use one to six beats with
distinct spacing. The wind-up pose announces body shots. Attacks that enter from
remote locations mark their entry points with small chevrons. The bot reads the
same entries the game draws.
During wind-up the Bunny pins its ears and puffs its cheeks, the Monster stretches its
hem, and the Ninja bunches its striped heel before extending its toe into the dash.
The Hydra plucks with the head taking the next beat. The General winds its key and
stamps its boot on release. The Regent pulls its necklace taut before the button
processions and the necklace flick.
The Dust Bunny fights solo. Little Dust Bunnies appear in regular combat rooms.
The Sock Ninja telegraphs the dash with a wind-up pose and edge chevrons. The dash
deals half a heart on contact. Sidestepping after the wind-up starts clears it.

Body volleys stay small enough to read. Bait the wind-up and walk between shots
or around the edge of a formation. The lintels sweep past. Slow residue lingers
into the next attack, while fast shots and the General's marching ranks get time
to clear.
Everyone rages below 70% health (the ninja below half): beats come
a quarter faster and bullets fly a tenth faster.

All six residents have 700 HP. The General plants its feet to bank shells and
deploy troops. The four 3×4 blocks march along the opening bearing, to either
flank, then to the rear. Each block unfolds into a line that tilts before hitting
the wall. Its four clock rings advance half a spoke per beat. Every star in a
ring sways together, and successive rings start their swing on opposite sides.

The General looks along each rank’s heading before it fires. It marches between
the two flanks of the upper bed while firing its clock, spring battery and
drumroll. It stops for the next wind-up. The battery keeps its aim and two-file gap through both rows. The outside files
ricochet once. The drumroll plays in pairs. Each pair takes one bearing and
all ten stars in a volley turn left and right together after release. One missing
star leaves a double-width passage that sways with its neighbours. The bank salvo
pairs a ricochet with a direct fan aimed at the hero’s position at wind-up. The bank cartridges bounce once or twice,
depending on the cycle.

All six residents have an 8% projectile speed boost. The General's blue cartridges
have a further 8% boost and deal half a heart per hit.
The hero's own roll reach still matters, particularly for Grandad. See
[balancing](balancing.md#under-the-bed-boss-calibration) for earlier bot measurements
and the conditions they used.

The Lint Regent raises a star and commits its aim at the start of both star
attacks. Their first volley gets 0.35 extra seconds of base wind-up (0.83 seconds,
or 0.74 when enraged). Hard applies its usual 1.2× boss pace. Each star attack
fires just one left–right pair on both difficulties. Three buttons or beads
flank each side of the star, leaving the nearest slot empty. Necklace beads
curl inward at 12 degrees per second.

On Normal and Hard, the Wind-up General fires two rows of blue spring shells per attack,
even when enraged. The separate bank salvo is unchanged.

The Wind-up General fires all five patterns with bullet diameters and hitbox diameters
scaled to 80% of each pattern’s specified size. For the General and the Monster
Under the Bed, shots with a pattern radius of at least 0.12 units get a further
50% reduction in both visible and collision diameter. On both difficulties, all shots from
these two bosses also travel 10% slower, including accelerating shots. The General’s
yellow shots get a further 10% slowdown (81% of their original speed). Normal applies its
usual 0.85 speed multiplier to these reduced speeds and Hard applies 1.0. The
threshold for waiting on fast shots falls by the same proportion so the next
attack cannot start early just because a volley slowed down.

## Nightmare phases

At one third HP or less the next wind-up starts a nightmare. The boss turns
violet and three stars orbit overhead. Each nightmare alternates with the
next attack from the ordinary cycle, without interrupting an active attack.
The wind-up lasts 0.85 seconds before Hard and Fast Forward scaling.

| Hero | Nightmare |
| --- | --- |
| Baby | Five sneeze fans change colour 0.2 seconds before retracing their paths |
| Boy | Five rows of zipper teeth sway as a two-tooth opening travels across the sheet |
| Sister | Five counter-rotating shuriken rings, each with a fresh aimed gold pin |
| Granny | Outer heads cross strands, the centre head throws three pompoms on odd beats |
| Grandad | Two wings close and reopen over five beats. One blue bank shot trades sides each beat |
| King | Four rotating crowns of five fast stars, each flanked by two curling beads |

## Validation limits

The headless fairness tests sample central and wall-adjacent positions, ordinary, enraged and nightmare openings,
normal/hard difficulty and special-attack variants. They include lifetimes/rebounds and
seek a walking route after a 180 ms reaction delay without rolls or blanks - carrying an
inflated hitbox, so a passing route has extra clearance. For the General’s bank
salutes, clock rings and drumroll, a separate check places
Grandad directly on a star’s path. It traces one starter roll into the volley,
including its vulnerable landing and any bank shots from that release. Both
health phases and difficulties use Grandad’s ordinary roll reach. Tests bound the volley size and verify that a boss clears its previous shots
before firing a new attack. These tests cover sampled geometry and timing. Boss art/pupil layers
and native-resolution rendering are described in [assets](assets.md).

## Implementation

- [BedFloor](../src/main/java/com/trush/game/world/BedFloor.java)
- [BedRun](../src/main/java/com/trush/game/world/BedRun.java)
- [BedMenu](../src/main/java/com/trush/game/screen/BedMenu.java)
- [Dream](../src/main/java/com/trush/game/world/Dream.java)
- [StoryDirector](../src/main/java/com/trush/game/world/StoryDirector.java)
- [Stage](../src/main/java/com/trush/game/world/Stage.java)
- [HubScreen](../src/main/java/com/trush/game/screen/HubScreen.java)
- [GameScreen](../src/main/java/com/trush/game/screen/GameScreen.java)
- [ETGFanfic](../src/main/java/com/trush/game/launcher/ETGFanfic.java)
- [BedShots](../src/main/java/com/trush/game/enemy/BedShots.java)
- [BedCritter](../src/main/java/com/trush/game/enemy/BedCritter.java)
- [BedHeavy](../src/main/java/com/trush/game/enemy/BedHeavy.java)
- [BedFloorBoss](../src/main/java/com/trush/game/enemy/BedFloorBoss.java)
- [BedBoss](../src/main/java/com/trush/game/enemy/BedBoss.java)
- [BedPattern](../src/main/java/com/trush/game/enemy/BedPattern.java)
- [Boss](../src/main/java/com/trush/game/enemy/Boss.java)

## Existing checks

- [BedFloorTest](../src/test/java/com/trush/game/world/BedFloorTest.java)
- [BedRunTest](../src/test/java/com/trush/game/world/BedRunTest.java)
- [BedEncountersTest](../src/test/java/com/trush/game/world/BedEncountersTest.java)
- [BedChestTest](../src/test/java/com/trush/game/world/BedChestTest.java)
- [BedNavigationTest](../src/test/java/com/trush/game/world/BedNavigationTest.java)
- [BedEnemiesTest](../src/test/java/com/trush/game/enemy/BedEnemiesTest.java)
- [BedFloorBossTest](../src/test/java/com/trush/game/enemy/BedFloorBossTest.java)
- [BedBossTest](../src/test/java/com/trush/game/enemy/BedBossTest.java)
- [BedPatternTest](../src/test/java/com/trush/game/enemy/BedPatternTest.java)
- [BedBossFairnessTest](../src/test/java/com/trush/game/enemy/BedBossFairnessTest.java)
