# Enter the Fluffy - roadmap

<details>
<summary><b>Spoilers</b> (story paths, unlocks and future locations)</summary>

## Ideas under discussion

- **Tag-team boss rematches.** Two bosses take turns fighting in one arena. Start with
  hand-picked pairs that work in the same space, and test each handoff for leftover
  bullets, summons and phase effects.

- **Enemy attacks mixed up in random dreams.** Proposed floor rule for ordinary ranged enemies.
  Roll a compatible attack when the room starts and keep it consistent through the fight. Give
  borrowed attacks their usual warning so a spread of pellets or a ghost ring can still be read.
  Start with a small group of gun kin, and reserve the rule for random dreams while it is tuned.

Each floor is a `world/Stage` with its own rooms, furniture, enemies, music and a pool of three bosses
(one is rolled per run, like ETG). The Fluffy King is the final boss: he lives in the Fluffy Kingdom, up in the clouds.

| Floor | Stage | Bosses | Status |
|---|---|---|---|
| 1 | The Village | Haymaker, Harvestman, Hollow Witch | done |
| 2 | The Town | Trash That Can, Road Rager (both designed by Egor), Traffic Light | done |
| 3 | The City (at night) | Night Hawk (helicopter), Pigeon King, Evil Train (designed by Egor) | done |
| 4 | The Skyscraper: an elevator climb, floor after floor, to the roof | Kaiju (a Dragun-style giant beyond the roof, drawn by Egor), Mega Mech, The Messenger of the Fluffy King (his sword's triangle volleys drawn by Egor) | done |
| 5 (final) | **The Fluffy Kingdom** (Egor's idea): the Fluffy King's home in the clouds - reached by helicopter from the skyscraper's roof | **The Fluffy King** | done |
| secret (the true ending) | **Space** (the owner's idea): the family builds a cardboard rocket at home, one piece per hero who beats the Fluffy King | **Grandfluff** - the Fluffy King's grandfather, three phases | done (0.10.0): the rocket at home, the ride up, the Moon, its folk and Grandfluff, the rocket game console at home - moon tricks still open, see below |
| secret | **The Deep Sea** (the owner's idea): a hole in the clouds, dive in with the Flippers | **The Fluffy Shark** | done (0.7.0) - see below |
| secret 1 | **The Slums** (a hidden way down from the city): narrow alleys, old acid, trap rooms and the acid gang | one of three: **the Blue Blob**, **the Walking Building** (both Egor's ideas) and **the Alley Cat** (Egor wanted a cat boss) | done (0.9.0) - see below |
| secret 2 (an ending) | **The Undercity**, under the Slums (through the sewers): the streets the False King rules | **The Skunk King** - the False King | done (0.9.0) - see below |

## Floor 5: The Fluffy Kingdom

The helicopter from the skyscraper's roof flies up into the clouds.

Done (first version): `Stage.CLOUDS`, floor 5 - cloud islands with open sky all round (the floor puffs out
at its edges), pearly gates at the start, a cloud temple, storm clouds, a rainbow's-end treasure room and
the Fluffy King's throne room with a pink carpet; cloud banks, marble columns, golden urns and presents for
furniture; holes in the clouds to fall through; doors plugged by clouds during a fight; its own music
("Silver Lining"); a rainbow to slide home on after the King. Enemies: the **Sword Angel** and the **Bow
Angel** (the owner's ideas) and the **Thundercloud**.

Still to do:

- **Linked by bridges or by hopping across** instead of plain doors.
- ~~Flying birds as moving obstacles~~ - done: during fights in the clouds a bird (sometimes a little
  flock) flies across after a warning arrow at the edge; touching one hurts, they're gone once off the cloud.

## Secret detour: The Slums and the Undercity - done (0.9.0)

Like ETG's Oubliette: a hidden way off the city leads down into the bad part of town, and further down to
the False King's streets - a **detour of two floors that ends the run in a second ending**.

**Up and down** (the owner's idea): the Slums are the Fluffy Kingdom turned upside down. The real Fluffy
King lives *above* everything, in the clouds; the False King hides *below* everything. The clouds are
bright, open and fluffy, the Slums dark, cramped and grimy. **The names**: the Slums (the owner's pick -
"ghetto"/"Fluffetto" were on the table, but that word carries real-world history that doesn't belong in
a family game) and, below it, the Undercity.

- **The way in** - a secret to find, not to buy, like ETG's fireplace in the Keep: one dead-end city alley
  has a burning oil drum in front of boarded-up planks. Put it out with water (the Water Pistol, the
  Bubble Blaster, the Snowball Slinger - the city shop always sells one if you have none, the owner's
  call: no getting stuck for lack of a gun), shoot the boards and take the steps down. Baa-llo drops
  rumours about it.
- **The Slums** (counted as floor 4, at night): long narrow alleys (the owner's pick, the opposite of the
  open clouds), the odd courtyard, old acid that never dries, its music "Back Alley Blues". The acid gang
  - the Sludger, the **Acid Sprayer** and the **Barrel Roller** - and, deeper in, **the marked**: critters
  changed by the Skunk King's stink, each with one mismatched green-yellow ear and glowing eyes
  (`enemy/Marked`) - marked rat packs and the **Stink Pigeon**. Two **trap rooms** a map: 20 seconds of
  rising acid or bursting pipes, with a gunner and rat packs (the owner found it too easy without).
  Bosses: **the Blue Blob** (splits in two, then four; "Gutter Groove"), **the Alley Cat** (on a sofa
  carried by goons, then he prowls and pounces) and **the Walking Building** (like ETG's Wall Monger; its
  long street is entered from the side, right beside it - no goons, the owner's calls).
- **The Undercity** (floor 5, the last of the detour): the Slums' boss leaves an open sewer hatch down to
  sewer tunnels and buried streets lit by glowing water, "Down Where the King Sleeps", Baa-llo's shop
  stays. Mostly the marked: the **Sewer Gator** (never hides - the owner found waiting for it dull), the
  **Alley Dog** (howls in rat packs) and the King's court, the **Raccoon** coin-thief, who got this job when the owner
  picked the skunk over the raccoon for the King.
- **The Skunk King**, the False King ("The False King's March"): on a shopping-cart throne - tail spray,
  perfume bottles, paper-plane decrees; at half health his crown falls and he panics, spinning and
  spraying. Beating him is the **normal ending**: the critters' green fades, the streets are quiet - but
  the real King still sulks in the clouds. The clouds stay the true ending, so it doesn't count as
  "kingdom saved".
- **Gas clouds** came with it: hot grey smoke (now also the Evil Train's) and the Skunk King's green stink;
  a roll goes through, a blank blows them away, at most 18 a room.
- Secret: none of its bosses turn up in endless.

Still open:

- **The detour in endless**: the detour's own enemies (all but the Sludger) and its bosses, once found,
  never come up in endless waves yet.
- **More trap rooms**: the lights go out; a garbage compactor whose walls close in.
- **More of the gang and the marked**: a sewer rat king.
- Spare ways in (if the drum ever needs company): a cracked wall only a blast opens; a manhole that
  rattles after three rolls over it; a graffiti arrow pointing at a fake wall. And an odd-looking manhole
  in the Slums as a shortcut or a bonus room.
- Stink clouds that roll along the floor.

## Hard mode reward (decided 2026-10-29)

Hard mode is Egor's skull in the living room (done). Beating Grandfluff in hard mode (the true ending in a
hard run) rewards:
- **A golden skull crown for that hero** (done in 0.12.0: `player/Crown`, `Unlocks.crowned`, the "WEAR
  CROWNS" option - Egor wanted them to come off - and the ROYAL FAMILY achievement for all four).
- **All four crowned: the Fluffy King moves in as a playable hero** (built in 0.12.0 - the throne got a
  room of its own instead of poking into the living room, so he can sit on it full size). After the true ending
  he and Grandfluff have made up, and seeing four crowned heads in the family he wants to belong too.
  - **Unlocking him**: a screen of its own - he moves into a whole new room of his own, to the left of the
    living room. His huge fluffy throne (or bed) doesn't fit through the door and sticks out into the
    living room. He's far too big to play, so to play as him he drinks a **shrinking potion** and comes out
    our size: the potion bottle is his "PLAY AS ...?" spot ("DRINK THE SHRINKING POTION?").
  - **Him**: "THE FLUFFY KING" with "(pocket size!)" in his blurb; the hero's size, with a gentle smile
    like on the true ending's picture; 3 hearts. His starter is a **royal sceptre** firing fluff balls that
    burst into little rings. He doesn't fall into pits (a cloud king floats) - except the sea's hole, where
    the Flippers take him down like anyone else. His wins count like anyone's (`addWin`); he doesn't build
    the rocket or earn a skull crown - he has a crown of his own.
  - **The Shadow King**: his floor 5 can't be his own fight, so the clouds' boss when he plays is another
    Fluffy King, **dark - black or dark brown** - sitting on his throne. **Harder than the King**: by then
    the player is very skilled, so new patterns, in the spirit of the old Traffic Light's green streams that
    swung after you (the ones that were hellish) - not a copy. Ideas: dark streams swinging after you with
    gaps to follow; echoes (each pattern comes again a second later from where you stood); a phase where his
    eyes glow and moving is punished, like red light.
  - Then up the rocket to the Moon: **the King against his grandfather**, Grandfluff.

## Dreams - the late game (decided 2026-11-04, built in 0.13.0)

Through the right side of the living room, the kids' bedroom: a dream is five random floors that end
(random places, enemies from all over, beaten bosses), a twist every floor, and one of three dream bosses
waking you up - the Alarm Clock, the Nightmare (Egor's drawing) and the Big Bad Teddy. Today's dream on the
calendar, the boss rush in the toy box, a glow star on the wall for each dream.

- Later: a mixed-up hero (another of the family's hearts and roll), more twists, dream-only items.

## Gun ideas on file

Suggested and liked, but skipped for now (2026-10) - pick from these when the chests want more:
- **Paintball Marker** (B?): paint splats mark enemies; painted enemies take +30% damage from everything
  for a few seconds - a gun to open with before switching.
- **Tennis Ball Launcher** (B?): fast tennis balls that bounce off walls and enemies, hitting several in a row.
(The Tennis Ball Launcher, Disco Ball and Teapot Tempest from this list are in the game now.)

## Ideas on file (2026-10-31)

From the owner. Done since (2026-11-01): the Banana-rang flies twice as far, 5 S guns and 5 S items
(Disco Ball, Teapot Tempest, Meteor Staff; Bottomless Bag - which also covers the "twice the ammo"
item idea - Cozy Blanket, Lucky Monocle), hard mode's health growing 10% -> 30% by floor, the sea's big
ones (Giant Crab, Giant Octopus) and the Moon's flying saucer. Still open:
- **Curses and cursed enemies** (like ETG's curse and Jammed enemies): some items / chests / choices add
  curse; the more you carry, the more cursed enemies (a dark glow, tougher, nastier bullets).
  - **Curse magicians**: a `Bulletmancer` cousin that curses the regular enemies around it - their bullets
    deal double damage unless the hero has the Bike Helmet on or the Bubble Shield up.
- **Two-player mode**: a second hero on a second pad (shared camera like ETG's co-op, one of the family as
  player two). Big one: the camera, the HUD, `Player` vs `GameWorld.player` everywhere, revive rules.

## Ideas on file (2026-11-08, after 0.13.0)

A brainstorm after the 0.13.0 release - the owner loved them all. Start with the systems (synergies first),
then the rest.

**Systems that make every run different**

- **Synergies** (like ETG's) shipped in 0.14.0. See [synergy reference](docs/synergies.md) for the six recipes and their effects.
- **Secret rooms behind cracked walls**: a blank or a blast opens a cracked wall onto a hidden room - a
  chest, a shrine or a coin stash. Gives blanks a second use.
- **Mini-bosses mid-floor**: a tougher named enemy in one locked room, a key or a chest for the reward
  (the Mailman from "Boss ideas on file" might fit better here).
- **Shrines**: risky choices - half a heart for a gun upgrade, a curse for a black chest. Ties in with the
  curses from 2026-10-31.

**Home and meta-progression**

- **Rescued friends move in**: one a floor, tied up in a hidden room; freed, they live at home and offer
  something - a tailor (outfits for the heroes), Baa-llo's cousin (starting items), a librarian (lore in
  the Flufficon). The house comes alive and exploring pays.
- **Golden buttons** (like ETG's Hegemony Credits): bosses drop a few, spent at home to add new guns and
  items to the chests - unlocks from playing, not only from secrets.
- **Run history** in the Flufficon: each run's hero, how far, what got you, your best gun.

**New places**

- **The Attic**: a secret floor reached from home, a ladder that turns up once something unlocks it -
  grandad's old junk, dusty toys, spiders, a boss made of forgotten toys. The only place you go to from
  inside the house.
- **Inside the TV**: endless's TV as a story-style floor, in old black-and-white cartoon style.
- **Under the Bed** (built in 0.15.0): win the random Dream from the bed or the
  Daily Dream from the calendar once. The foot of the bed then opens for the whole family,
  including on saves with a qualifying Dream win. Crawl underneath for a single floor with
  dust mites, wind-up beetles and lost marbles among slippers, thread spools and toy blocks.
  Dust Mites brace and aim a crescent with a leading centre shot; only Wind-up Beetles chase, then stop for a
  cross of exhaust sparks. Lost Marbles roll sideways and bank two glass shots once off a wall.
  Clothespeg Crocs warn and close two chains of teeth on a fixed spot, Quilt Moths weave paired
  wave-shaped ribbons through a predicted player position, and Tumble Dice aim a full side of an
  expanding square at the hero, with a marked escape opening to the side. A stationary hero is a
  target, never the centre of a deliberately safe lane; wind-ups lock the aim before firing.
  At most four residents fight at once, with one beetle; deeper roomy fights can combine two
  complex-pattern enemies, small and early rooms one, counting pending spawns and reinforcements.
  All seven kinds have material-specific cast sprites and
  preparation poses. Each resident boss has four bullet attacks. The Dust Bunny also has a fifth turn to summon one kit,
  available again five game seconds after the last kit falls.
  The kit hops sideways and shakes out three dust shots instead of charging the hero.
  Baby fights the Dust Bunny, Boy the Monster Under the Bed, Sister the Sock Ninja,
  Granny the Yarn Hydra, Grandad the Wind-Up General and King the Lint Regent.
  The Dust Bunny gun is now Grey Goo (Egor's name). Old saves still recognize the gun.


### Under the Bed expansion (proposed)

Three floors and an optional fourth. Aim for 15–25 minutes for a skilled player
on the main route, then measure it with Egor. Give each floor its own music,
scenery and enemies. Roll one of three new bosses independently on each of the
first two floors. The six existing residents keep their personal fights on floor 3.
That gives each hero nine possible boss pairings before the personal fight.

| Floor | Place | Bosses and signature moves (working ideas) |
|---|---|---|
| 1 | The Dustlands, sunlit gaps between slippers and forgotten toys | **Dust Devil** winds lint into spirals that unwind backwards. **The Vacuum** pulls the hero towards its nozzle, then spits out the marbles it swallowed. **Domino Rex** topples rows of dominoes, sending out waves from each falling tile. |
| 2 | Lost & Found, towers of toy bricks and tangles of cables | **Jack-in-the-Box** pops from whichever box is winding up. **The Claw** rearranges cover between volleys. **Queen of Cards** folds a house of cards into rotating fans with gaps in alternating suits. |
| 3 | The Deep Dark, where the family's fears live | The hero's personal boss, with a new nightmare phase. Defeating it always offers the normal trip home. |
| Secret 4 | Under the Floorboards, a cavern of joists and stolen treasure | **Cinderwing**, a dragon so large it coils around the arena. |

**New residents and their bullet patterns**

All six newcomers are playable on the current floor for comparison. When
splitting the route, keep the seven original residents and introduce two newcomers per
floor and bring earlier ones back in new pairings. Give all six the game's
ordinary bright round enemy bullets initially. Put the joke in the animation
and the rhythm of the shots. Telegraph on the enemy, never with aim lines.
Counts and timings below are starting points for playtesting.

| Debut | Resident | What Egor sees and how to dodge it |
|---|---|---|
| Dustlands | **Odd Sock** | A striped sock hops on its heel, plants its toe and inflates like a balloon. It spits five bullets in a fan, then turns inside out with a pop and fires four through the original gaps 0.35 s later. Both volleys use the same aim. Step through the first fan and slip into a lane it just vacated. |
| Dustlands | **Sir Slips-a-Lot** | A fuzzy slipper with a tiny crown backs up, wiggles its ears and skids in a straight line. It spits a pair of bullets sideways every 0.3 s, leaving two moving combs. Get behind it before it brakes and sneezes a three-shot fan straight ahead. If it hits a wall first, it tumbles heel over toe instead. |
| Lost & Found | **Channel Changer** | A lost TV remote runs on two leaking batteries. Its volume buttons light up in turn. Volume up sweeps seven single shots across a 90° arc. Volume down sweeps back twice as fast, skipping every other shot. Follow the first sweep, then cut through a gap on the way back. |
| Lost & Found | **Chattering Teeth** | Wind-up dentures snap twice. The first clack launches two parallel files of three bullets with a walking lane between them. The second sends one fast shot down the middle after the files pass. Step out of the lane on the second clack. |
| Deep Dark | **The Other Sock** | The missing half of the pair wears its stripes backwards. It fires the four gap shots first, then the five-shot fan. When the socks meet they hop together, touch toes and alternate attacks. Give each a full turn so the two fans never seal each other's gaps. |
| Deep Dark | **Night Light** | A plug-in moon on tiny legs yawns and shuts one eye. It fires an 18-position ring with three adjacent shots missing on the open-eye side. It blinks, swaps eyes and fires the mirrored ring. Circle toward the open eye or roll through the second ring. When defeated it asks for the light to stay on. |

Use the existing room and pursuer caps. Count the slipper as a pursuer alongside
the Wind-up Beetle. Start with one sweeping or ring attack at a time in small
rooms. Keep the sock duet out of Mixed Up so its call and response stays intact.
Test the duet against cover, one sock dying mid-turn and a blank interrupting
the pair. Keep the friendly sock trader visually distinct from both enemies.

**What carries through the run**

- Offer one of three Lost Toys at the entrance and after each of the first two
  bosses. Keep them for the run, including the secret floor. Start with 10–12
  toys and test combinations such as the Yo-Yo's returning shots with a Toy
  Soldier that copies every third shot.
- At each of those two floor transitions, choose one of two curses with a visible
  reward. For example, take Fast Forward for an extra chest or Lights Out for
  another toy. Keep both chosen curses through the finale. Only change
  modifiers between floors and check combinations for readability.
- Roll at least one special encounter per main floor, such as a sock that trades
  unwanted guns or a toy box offering a safe prize or three waves for better loot.
  Track best times separately for the main and dragon routes.

**Finding the dragon**

Borrow the Slums' environmental puzzle and shop hints. In a guaranteed side room
on floor 3, a loose board rises and falls with a deep snore. A tiny brass bell
hangs above it, missing its clapper. Baa-llo hints that the dragon sleeps on
every lost coin. Shoot a coin from the nearby toy till into the bell to wake it.
The till refills on a miss, so any starter can solve it without spending money.
The dragon opens one eye under the boards. After the personal boss falls, the
same eye opens beside the normal exit and a claw peels back the floor.
Let players descend on their first run if they figure it out. No six-hero gate.

**Cinderwing's fight**

Keep the secret floor short. Follow scorch marks past heaps of coins, then
discover that the gold beneath the walkway is a single enormous scaled back.
Use Kaiju's sense of scale with a different arena silhouette. The hero stands on
a raft of floorboards with the dragon's head and claws rising on different sides.

1. **The hoard.** A claw scoops up coins and flicks them in skipping arcs.
   The dragon's cheeks glow before it breathes a rolling wave of embers.
2. **Take flight.** Wings lift the dragon above the boards. A wingbeat bends
   drifting embers, then the head returns at another edge. Keep flight brief
   and the planted claws vulnerable so the player can keep dealing damage.
3. **The last match.** The dragon coils around the boards and inhales every
   ember. A glow travels up its throat as the music falls silent. On the
   downbeat it exhales a spiral of fire with a walkable opening. Test the
   escape route with every hero and both difficulties. Telegraph attacks on
   the dragon itself, with no warning lines.

**Implementation and playtests**

Stop after each milestone for Egor to play. Use his feedback to decide what
needs another pass before expanding the roster.

1. **Combat first (ready for playtesting).** See [bedTest](docs/debugging.md#shortcut-reference). Replay the same Dust Mite and Little Dust Bunny room with
   the original cloud and dust art, then round bullets. Keep collision, timing,
   difficulty and gear identical. Ask which shots felt dangerous and which he
   lost track of. Then play Odd Sock and Sir Slips-a-Lot alone and together
   on the existing floor. Can he predict the second volley and use the skid
   against the slipper? Which enemy would he want to meet again?
   Both newcomers were fun in the first playtest. Leave the slipper's difficulty
   unchanged for now. Try a single floor-wide modifier and compare all six
   newcomers with the moth and croc in Tough Crowd before deciding which enemies
   to keep in that pool.
2. **Run structure.** Prototype three short floors using temporary encounters,
   the personal finale, a few Lost Toys and both curse choices. Time the main
   route and watch whether the choices change how he plays. Check that he
   wants another run before committing to all the new art.
3. **First two floors.** Finish each floor separately, with its own scenery,
   music, residents, one special encounter and one boss first. Playtest each
   before filling out its three-boss pool. Try all nine pairings over time.
4. **Deep Dark.** Test the sock reunion, Night Light and one personal nightmare
   phase first. Expand to all six heroes and the full toy pool. Check stacked
   curses on Normal and Hard, including Fast Forward.
5. **Under the Floorboards.** Let Egor try to find the entrance without hints
   from us. Test Cinderwing phase by phase, then the complete secret route.
   Give the first dragon clear a bedroom trophy.

**Practical**

- **Russian** - so Egor can read everything himself: a Cyrillic pixel font (Press Start 2P is Latin only)
  and every on-screen text moved into one translation table.
- **No-Java installers** (`jpackage`: `.dmg` / `.exe`) so friends just double-click.
- **Accessibility**: aim assist on a pad, outlined bullets for colour-blind players, a screen-shake slider.

## README pictures

The README shows the redesigned skyscraper fight (`docs/screenshot_skyscraper.png`). Use a fresh
test save when capturing the house so late-game unlocks stay out of public screenshots.

## Boss ideas on file

- **The Mailman** (spare, no floor yet): runs laps around the room throwing curving envelopes and parcels that burst;
  enraged, a dog chases him too.

## Secret floor: Space - the true ending (0.10.0)

The owner's idea: the whole family has to beat the Fluffy King before the way to space opens - building
it together, the way ETG has each character kill their own past.

**The rocket at home - done.** A cardboard rocket grows in the living room (`HubScreen`), one piece for each hero
who has beaten the Fluffy King in a story run with them (the Undercity's normal ending doesn't count). The
first win puts a big cardboard box there with a crayon porthole; then each hero adds theirs:

- Boy: the nose cone (a traffic cone or a party hat)
- Sister: fins cut like throwing stars, painted with her ninja sign
- Granny: a knitted scarf round the top, and a little space helmet for the cat
- Grandad: the engine - a bolted-on vacuum cleaner and his toolbox; it rattles and puffs a bit of smoke

Walking up to it shows who has built which piece and how many are still to go. Once it's finished it
rattles and puffs smoke, and says: "WE SHOULD TRY IT SOMETIME... UP IN THE CLOUDS!" Grandad only unlocks
with the first win, so the order sorts itself out. Wins from before the pieces were remembered give just
the box.

**The way there - done.** Once the rocket is finished, every story run: when the Fluffy King falls, the family's
rocket comes roaring in and lands on the clouds next to the rainbow exit - flown by Grandad, or by Granny
when you're playing as Grandad. Prompt: "WANT TO GO EVEN HIGHER?" (the owner's pick).

**The floor: the Moon** - first version done: the ride, the landing site, crater fields, the cheese mine,
the observatory, the cheese cave and the castle, a starry sky with Earth, boulders / crystals / cheese /
supply crates, craters as pits, force fields on the doors, its own music ("Cheese Moon Lullaby"). Its own
folk are in too: the red-eyed moon bunnies, living asteroids (they split in two), astronauts with
jetpacks and beaming aliens. And Grandfluff is in (after the owner's first try: the Moon follows you along the top, aims its beams at you,
and draws constellations and hops like the younger acts; after the second try - "we need more bullets!" -
crater fans between his big moves, the young king's spirals and comets, sparks off the beams; the third
try thinned the craters' rings and the hops again - they made walls), all three acts (the wise old king, young again, the Moon - his face
rising behind the castle, the owner's go-ahead), with his own music; beating him is the true ending.
Still to do: the rest of the moon tricks (meteor showers are in). The rocket game console at home is in (the owner's call: the rocket only shoots while the fire button is held, on the ride too; the console game has meteors, little shooting aliens, moon bunnies, astronauts, and a random boss every so often - the Fluffy King, the Night Hawk, the Messenger, the Hollow Witch, Grandfluff once beaten). The
true ending has its own picture now: the two kings making up on the Moon, grandad nodding beside them. (The owner's pick - one floor, not planet-hopping; the planets hang in the sky
instead). The hardest floor yet.

- Getting in the rocket counts as beating the King (the win is saved, as if you'd slid down the rainbow);
  then the floor-clear screen (blast off, or save and go home).
- **The ride up is a mini-game** (Egor's idea): about 30 seconds of a little side-on shooter on
  the rocket - up past the clouds into the stars, dodging and shooting asteroids. Hits never hurt (a bump
  and a shake - ruining a won run would be cruel) and there's nothing to collect (no shop on the Moon, so
  no use for coins). It's a taste of the console game: boarding the rocket the first time puts a game
  console by the TV at home, where the full rocket game is a score chase (best score on the trophy shelf).
- You land at the **landing site** (start room), the family rocket parked there, the pilot waiting. The map
  branches like any floor (no straight climb, nothing explained). **No shop** - Baa-llo can't fly.
- A black starry sky behind every room (like the clouds' `drawSky`), with Earth hanging in it - the Fluffy
  Kingdom a little pink smudge on it far below.
- Rooms: crater fields, a moon-cheese mine, an old abandoned observatory, bunny burrows, a treasure room,
  and Grandfluff's castle at the end.
- Moon tricks: low gravity (rolls go further, knocked enemies drift), little floating moon rocks whose
  gravity bends every bullet that flies past (yours too - `Bullet.curve`), ~~meteor showers~~ (done: during
  fights a shower of 3-5 rocks, the first on your spot - red rings, then each crashes down, hurting you and
  enemies alike), craters as pits (you float back out for half a heart).
- Enemies (the owner's line-up): **fluffy moon bunnies with red eyes** (the rabbit in the moon - fluffy,
  like the kingdom), **asteroids** that live there and shoot at you, **astronauts**, **aliens**. Spare
  ideas: laser-grid satellites, comets with burning tails, space sheep (a wink at Baa-llo).

**The boss: Grandfluff**, the Fluffy King's grandfather (the owner's idea), in his castle on the moon. A
good guy gone grumpy - and beating him is the true ending: an end to all the trouble (reruns are still
there, but this is where the story finishes). Three phases:

1. **The wise old king** - stays on his throne and draws constellations: stars appear, then light up into
   lines between them; slow, beautiful spirals; swipes of his walking stick. Elegant, readable patterns.
2. **Young again** - eats a bit of moon cheese / star dust, throws off his robe and gets young and quick
   (like the King's tantrum, but bigger): bounces round the arena in low gravity, belly flops, comets flung
   across the room.
3. **He becomes the moon** - grows so big only his face fits (like the Kaiju), the arena is his face:
   craters spit rings, his eyes sweep beams, and his pull drags you toward his mouth - keep moving.
   (Done as the giant moon face rising behind his castle - the floor itself is the Moon.)

The ending: the two kings making up, with our Grandad nodding beside them.

## Secret floor: The Deep Sea - done (0.7.0)

Every map of the Fluffy Kingdom hides one hole in the clouds with the sea below; with the Flippers (Baa-llo's
city shop) you dive in. Seabed, reef, kelp and trench rooms, a sunken ship for treasure, coral, rocks,
seaweed and giant clams for cover, sea mines; the Flufferfish, Starfish, Diver, Turtle and Swordfish (Egor's line-up); the **Fluffy Shark** in its lair - fin guns, a stunning tail wave, lunging bites.
A waterspout takes you back up. Endless waves 26-30 flood the arena, wave 30 is the shark - once the player has found the sea in a story run.

Still open:

- Slow, drifting movement under water; bubbles from vents that push bullets up.
- Jellyfish that pulse rings; the shark calling in remoras, or showing only its fin before a lunge.

## Flufful - an unlockable friend (like ETG's Gunther) - done

The owner's all-time favourite ETG gun is Gunther, so the game gets its own take on it: **Flufful**,
a fluffy companion gun that talks while you fight. The name is Fluffy + Gundul - the owner always mixed
up Gunther with Gundul from God of War, so that's its backstory.

- Unlocked for good by beating the Fluffy Shark (in the secret sea, or at endless wave 30 once the sea has been found);
  from then on it can come out of B chests. Endless ammo.
- Talks: quips in a speech bubble about kills, reloads, bosses, the player getting hit, being put away.
- Grows stronger with kills: levels at 20, 60, 120 and 200 kills (damage, fire rate, bigger pom-poms).

</details>
