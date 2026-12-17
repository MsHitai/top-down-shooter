# ENTER THE FLUFFY

A top-down bullet-hell shooter in the spirit of *Enter the Gungeon*, written in Java 21 with libGDX
(LWJGL3 desktop backend) and built with Maven. Keyboard + mouse or an Xbox controller.

### One-minute trailer

[![The boy dodges the Haymaker's rings and walls of straw](docs/haymaker.gif)][trailer]

**[Watch the trailer (MP4)][trailer]** — four heroes, a short narrated
version of the opening story, and music from the game. Secret areas and endings are kept out of the trailer.

[trailer]: https://github.com/MsHitai/top-down-shooter/releases/download/v0.14.0/enter-the-fluffy-trailer.mp4

![The boy in a redesigned skyscraper room with enemies, bullets, desks and potted plants](docs/screenshot_skyscraper.png)

### How to run

Download `enter-the-fluffy-0.16.0.jar` from the [0.16.0 release](https://github.com/MsHitai/top-down-shooter/releases/tag/v0.16.0) and run it with Java 21.

    java -jar enter-the-fluffy-0.16.0.jar

**Build from source**

    mvn clean package
    java -jar target/game-0.17.0-SNAPSHOT-jar-with-dependencies.jar

You can also run `com.trush.game.launcher.AppLauncher` from the IDE.

Choose **Options → Language** to switch between English and Russian.
The setting takes effect immediately and is remembered between sessions.

### Modes

The title screen's picture shows the road of the story - each place appears out of the mist once you've
been there. **NEW GAME** opens with the story of how it all began (a picture book - skippable), then you're at
home in the family's living room; after that the title screen says **CONTINUE** and takes you straight
home. Walk around the room: the **front door** goes outside (a story run), the **TV** plays endless, the
picture book on the **bookshelf** tells the story again and the **trophy shelf** holds the **Flufficon**: your records,
achievements, and the enemies, bosses, guns, items and synergies you've discovered. Unknown entries show a "?".
The **family** stands about the room too - walk up to one to play as them:
- **the boy** - three hearts and the Rusty Sidearm
- **his sister**, a ninja wannabe - rolls further, throws stars, but only two hearts
- **granny** - her cat pounces on enemies and brings her presents after fights; she walks a bit slower
  and carries her old pearl-handled revolver
- **grandad** - brings his old double-barrel shotgun with three shots per load, and every gun he gets
  is +1, but his roll is shorter. He'll only come along once the Fluffy King has been beaten
  ("maybe another time, kiddo").
- **the baby brother** - the **easy mode**: four hearts, a speedy double somersault, his rattle (a spray of
  weak little beads, a big magazine) and a Guardian Lamb that saves him once. His wins are counted on their
  own and he's too little to help build anything.

**Hard mode** brings fuller rooms, tougher enemy types earlier, faster enemy shots and bosses that
attack more quickly. Enemies and bosses keep their usual health. Ammo drops a little more often.
Keep playing to unlock the switch and **Story dares** at home. Choose up to two dares for the
whole trip in exchange for better chests.

Once you've won, the kids' **bedroom** opens through the right side of the living room - for when the
story is done and you just want a good run that ends. **Go to sleep** for a **dream**: five random floors
(random places, enemies from all over, and usually a boss you've beaten before), with twists on every floor
(bouncy bullets, double coins, crosswinds, falling debris...) and one of three bad dreams waiting at the end -
beat it and you wake up. The **calendar** has **today's dream**, which uses the date to pick its floors and rules from what you've unlocked, and the
**toy box** a **boss rush** (Baa-llo's shop after every second boss, always with ammo and a gun, and the bosses pay
double). Every dream dreamt to the end sticks a glow star on the bedroom wall. Dreams follow
the hard-mode switch like any run: turn it on for hard dreams.

The **boxing bell** beside the toy box opens **Boss Rematches**. Choose a boss you've beaten,
open a free chest for a random gun, then fight under a random Dream rule. The chest can roll
up to B tier at first, A with silver and S with gold for that boss. Hard improves your odds
of better chests. Normal earns silver and Hard earns gold, with your best medal displayed
in the Flufficon. Baby can practise at the bell.

**OPTIONS** (on the title screen and in the pause menu) has music and sound volume, fullscreen and the
controls; on the title screen it can also reset all progress.

- **Story**: floor after floor, each a new random map. Walking into a combat room locks the doors until
  every enemy is dead. Find chests, keys and the treasure rooms (two on every floor but the skyscraper), then beat the floor's boss and take
  the way on it opens (a gate, a bus stop, the tower's doors, a helicopter). Like ETG you can only save
  **between floors** (on the floor-clear screen); going out the front door again picks the run up on the next floor.
  1. **The Village** - cottages, yards, barns, orchards
  2. **The Town** - streets, a market, alleys, a park, open sewer hatches to fall into
  3. **The City** - at night: avenues, a subway, rooftops, a construction site; lamps light the dark
  4. **The Skyscraper** - an elevator climb: offices, server rooms, a cafeteria, floor after floor (each
     bigger and busier than the last) up to the roof, where a giant waits; a helicopter flies you up into the clouds
  5. **The Fluffy Kingdom** - cloud islands in the open sky: pearly gates, a cloud temple, storm clouds,
     holes to fall through, and the Fluffy King on his throne. Beat him to win the run.

  ...and they say there's something far below the clouds.
- **Endless**: one arena, waves forever. Each stage's enemies join in turn, and every 5th wave is a boss
  wave that climbs the stages (wave 5 a village boss, 10 town, 15 city, 20 skyscraper, 25 the Fluffy King -
  and if you last beyond that, you'll see). A boss wave heals you, gives a heart container and an item, and new furniture replaces
  what was shot to pieces. Then Baa-llo sets up his travelling shop in the arena: ring the bell on his
  counter when you're ready for the next wave.

Rooms come in sizes: small one-screen rooms (in the town and city: "trap" rooms full of pits), roomy
combat rooms and big open boss arenas - the camera follows you and leans toward where you aim.

### Controls

| Keyboard + mouse | Xbox controller | Action |
| --- | --- | --- |
| WASD / arrows | left stick | move |
| mouse | right stick | aim |
| hold left button | RB | shoot |
| Space / right button / Left Shift | LB | dodge roll (invincible for most of it; roll over tables, squish rats) |
| E | A | open a chest / take the exit / flip a table / buy or sell at a shop |
| R | X | reload |
| Q | R3 (click the right stick) | blank: clears every enemy bullet and dazes enemies for a moment |
| F | RT | use your active item (med kit, candy; hold to throw the grenade further) |
| G | d-pad left / right | swap active items (with the Fluffy Backpack) |
| wheel / Tab / 1-9 | tap Y / hold Y | switch gun / gun wheel |
| hold M | hold LT | map: teleport to any room you've visited (not during a fight) |
| Esc / P | Start | pause |
| N | | toggle music |

### What's in it

- **Guns** - start with the Rusty Sidearm; the rest come out of chests and Baa-llo's shop, from tier D
  up to A: confetti, bubbles, snowballs, popcorn, peas, a slingshot, a hair dryer, a kazoo, a megaphone, boomerangs, bees, pillows, rockets, rainbows, flares, acid, bombs, a biting shark, nails, kittens (Egor's idea), a
  frying pan and stranger things. Finding a gun you
  already have upgrades it instead ("+1").
- **Synergies** - some guns gain a bonus when you carry a matching gun or item, or play a particular
  hero. Look for a coloured glow and sparks on the weapon. The Flufficon records each recipe and
  its effect after you discover it.
- **Chests and keys** - brown, blue, green and red chests (D-A), and very rarely a black one (S) with
  one of the best guns in the game; a chest holds a gun or an item of its
  tier, or else hearts, ammo, blanks and keys. Locked chests cost a key; each floor guarantees one.
  Ammo comes in two boxes: a green one fills the gun in your hand, a brown one gives every gun a bit.
  Or shoot a chest to bits, lock or no lock: what's inside rarely survives - mostly you get half a heart,
  some ammo or **junk**. Junk just sits there... but one piece in fifteen is alive: it wakes up the
  **Junk Knight**, a little tin-can knight who fights at your side, as strong as all the junk you've found -
  a wooden sword at first, seven levels later wings and a bow.
- **Coins and Baa-llo's shop** - enemies, cleared rooms, chests and bosses drop coins (like ETG's shell
  casings). A coin on the map marks a shop run by **Baa-llo**, a woolly sheep in a red cap
  and a monocle: two guns or items, a heart, a key and a blank or an ammo box, one of them on sale (on
  the first floor there's always a cheap gun). Walk up to a stand to see the price, press E / A to buy. Guns and items cost 25 / 45 / 70 / 100 coins by tier
  (D-A), hearts and blanks 15, ammo 20, keys 30, and 10% more each floor. Don't shoot the shopkeeper:
  three hits and he holds a grudge - prices up by half for the rest of the run. Step up to
  his counter and press E / A to browse gear, supplies and loot left in visited rooms.
  Select a tile to see what you're selling and confirm the price. Each hero keeps their
  starting gun. Baa-llo pays half the base price, or a quarter if he holds a grudge.
- **Items** - passive ones that change how you play (faster feet, hotter bullets, a shield, a force field,
  a bike helmet, bullets that freeze, burn, bounce or sniff out enemies, pom-poms and moons circling you, a teddy that makes you angry, a little cloud friend, a piggy bank
  and more) and one active item at a time (two with the Fluffy Backpack), used with F / RT (a med kit, a grenade, a packed lunch, a
  wind-up toy robot, a bubble wand...). The rarest come in black chests. They come from
  chests and the shop, each at most once a run.
- **Hearts** - half hearts drop now and then; **heart containers** (+1 max heart) come from chests, the
  Fluffy Heart, endless boss waves, or beating a boss **without taking a single hit**. Up to 16 hearts:
  past 8 they turn golden and sit on top of the red ones.
- **Fire and acid** - a dynamite leaves the floor burning, some guns set enemies on fire or eat at them
  with acid, and some enemies spit acid that pools on the floor. Walk into flames and you catch fire;
  stand in acid and it bites. Flames flare up around your hero, and the flame and acid icons fill
  up before damage starts. You have 1.6 seconds to roll and put out the fire. A dodge roll also
  takes you through acid unharmed.
- **Ice** - snowflakes don't hurt, but enough of them freeze you in a block of ice: mash the buttons to
  break out. Frozen enemies are brittle and shatter into flying shards, and ice on the floor is slippery
  for everyone.
- **Cover** - flip tables (or lean on one to push it - flipped ones too, or into a hole), hide behind pillars, barrels, cars; most furniture can be shot to pieces.
  Cover only protects you in the direction it really covers.
- **Enemies** - the gun kin, met on every floor: Bullet Kin (from the third floor on, Veteran Kin: a beret, a medal and a burst of three, the last two fired where you are running), the dark red Shotgun Kin (a tight blast aimed where you're running; it loses its temper below half health; from the fourth floor on, the Sawn-off Kin rushes you instead and fires both barrels point blank) and its blue cousin (two pumps,
  and it pops when it dies), Bandana Kin (machine pistol bursts), Pirate Kin (a cannonball that bursts into
  grapeshot), Tanker Kin (helmet, a machine gun it sweeps across you) and the Ghost Kin (fades away, drifts
  through furniture, wails out a ring). Village: Bulletmancer. Town: Hydrant, Rats, Shell Cop,
  Shapeshifter, Spiralmancer (pours out a turning spiral). City: Biker, Sniper, Robber (dodge-rolls your bullets),
  Bloomancer (sows seeds that bloom into flowers of petals). Skyscraper: RoboCart, Android,
  Agent, Mountain and Lead Cubes. Fluffy Kingdom: Sword Angel, Bow Angel, Thundercloud, Cherub (arrows and a
  flying heart of bullets), Dandelion Puff (its seeds hang in the air, then dart at you) - and birds to
  dodge. Enemies you hit from behind cover know where you are and shoot back. Everywhere: the Dynamite (shoot it before it reaches you - it's the blast that hurts). Now and then, from the town on, a
  Sludger in a hazmat suit lobbing globs of acid. Basic gun kin can flip nearby tables for cover
  and move around obstacles to line up shots.
- **Bosses** - one per floor, rolled from the stage's three:
  - Village
    - **the Haymaker** - a scarecrow who's had enough of standing in a field
    - **the Harvestman** - a hulking masked farmhand with a chainsaw, straight out of a horror movie -
      and he comes for you
    - **the Hollow Witch** - the witch from the campfire stories, on her broomstick, with jack-o'-lanterns
      up her sleeve
  - Town
    - **the Trash That Can** - a hopping, furious bin that throws its rubbish at you (designed by Egor, the owner's son)
    - **the Road Rager** - a monster truck with a cannon on the roof and friends inside (designed by Egor)
    - **the Traffic Light** - plays "Red Light, Green Light", and you'd better stop on red
  - City
    - **the Night Hawk** - a helicopter with a searchlight that won't let you out of its sight
    - **the Pigeon King** - a fat pigeon with a bottle-cap crown, perched on his statue in the plaza
    - **the Evil Train** - goes round and round its own track, and the wagons hurt too (designed by Egor)
  - Skyscraper, up on the roof
    - **the Kaiju** - a giant climbing up over the roof's edge, like ETG's Dragun (drawn by Egor)
    - **the Mega Mech** - a giant security robot that jumps much higher than anything that heavy should
    - **the Messenger** - the Fluffy King's herald, riding a cloud with a magic sword (its triangle
      volleys drawn by Egor)
  - the Fluffy Kingdom
    - **the Fluffy King** - the final boss: he got out of bed on the wrong side, and now the whole kingdom
      is shooting

  When a boss appears the camera goes over to it for its introduction card; when it goes down the camera
  watches it fall, then comes back to you.

Egor also came up with the Fluffy Kingdom. See [ROADMAP.md](ROADMAP.md) for ideas for future releases.

<details>
<summary><b>Spoilers: the secret floors</b> (don't open if you'd rather find them yourself)</summary>

- **Under the Bed** opens in the bedroom after you finish a regular or daily dream. Crawl in with any
  available hero and pick a Lost Toy on each of three floors. After the first two bosses, choose a
  curse for a free chest or an extra toy. Both curses last until you wake up. Each of the first two
  floors has three possible bosses. Watch for three stars above your hero's
  personal boss in the Deep Dark when the nightmare begins. Win to return to the bedroom.
  The Slipper Relay sends packs of two, four and six for an unlocked red chest. In Lost & Found,
  take a brown chest or fight three waves for another red one. Watch for a midnight sock reunion
  in the Deep Dark.

- **[Full trailer from the 0.12.0 release](https://github.com/MsHitai/top-down-shooter/releases/download/v0.12.0/enter-the-fluffy-trailer-full.mp4)**
  - the Slums, the sea, the Moon and their bosses, and Egor's rocket game.

- **The Deep Sea** (the owner's idea) - every map of the Fluffy Kingdom hides one hole in the clouds that
  looks down on the sea, with a shark fin in it. Once you've tamed the Fluffy Shark, the sea can send
  one of two more bosses instead: **the Kraken** (tentacles burst up out of red ripples, one sweeps the
  whole lair - roll over it - and when it's angry a whirlpool pulls you towards its beak) or **the
  Gorgon** (snakes for hair; when her eyes light up and it says LOOK AWAY!, aim away from her or be
  turned to stone). Baa-llo's city shop sells the **Flippers** (65 coins;
  every dodge roll sends bubbles after nearby enemies) - wear them and stop on that hole to dive in.
  Without them it's just a fall. Down there: a seabed, coral reefs, kelp forests, a trench, a sunken ship
  full of treasure and sea mines that blow when anyone comes close. A waterspout takes you back up to
  the room you dived from.
- **Sea creatures** (picked by Egor): the Flufferfish, the Starfish, the Diver, the Turtle and
  the Swordfish - and the big ones: a Giant Crab that snaps and claps rings of bubbles, and a Giant
  Octopus whirling spirals and squirting ink that bursts.
- **the Fluffy Shark** - the boss down there: the shark from the Flufful, only huge, deep blue and very
  angry. Beating it unlocks **the Flufful** for good: a talking gun like ETG's Gunther - a fluffy pink
  pistol with a sweet shark on top (drawn by the owner) that chats between fights, never runs out of
  ammo and grows with every kill. From then on it can turn up in tier B chests - and the baby brother's
  first shop always has it on a stand of its own for 45 coins: the talking gun, or the coins for other things.
- **Endless**: once you've dived into the sea in a story run, waves 26-30 flood the arena and bring the
  sea creatures; wave 30 is the Fluffy Shark (it unlocks the Flufful too). Until then the shark stays
  out of endless. After that, any boss can turn up.
- **The Slums** - one dead-end alley in every city map has a burning oil drum in front
  of a boarded-up doorway. Put the fire out with water or ice (the Water Pistol, the Bubble Blaster, the
  Snowball Slinger, the Freeze Ray or Frost Rounds - Baa-llo's city shop always has a water gun if you
  have none of them), shoot the boards through and go
  down the steps: the bad part of town, all narrow alleys and old acid, instead of the rest of the city.
  The Sludger's whole gang lives there - the Acid Sprayer hosing arcs of acid, the Barrel Roller bowling
  drums that burst into pools (shoot them on the way!) - and, deeper in, critters with one odd green ear
  and glowing eyes: marked rats, and stink pigeons that spit clouds of stink. Two rooms on every map
  draw different traps from rising acid, bursting pipes, a runaway garbage cart, sewer backflow,
  a trash press, pressure manholes and jammed manholes. Survive 20 seconds with a gunner and rat
  packs chasing you into the hazards.
  A trap room can also turn up rarely in the Village, Town, City or Undercity.
  Its bosses (one per trip): **the Blue Blob** (Egor's idea) - a big happy blob that fires
  gooey volleys and bounces with joy, splashing rings of drops; at three quarters of its health it splits
  in two, at half each of those splits again - pop all four! - and **the Alley Cat** (Egor
  wanted a cat boss): a smug ginger tomcat in shades, a fur coat and gold chains, carried in on a sofa by
  his goons, swiping crescents of claws and coughing up hairballs - until the goons drop the sofa and he
  comes after you himself - and **the Walking Building** (Egor's idea): a tenement block on
  two stomping legs that fills a long street from wall to wall and walks down it at you, windows firing,
  its front-door mouth spitting junk and spilling acid. Beat it before it squashes you against the end of the street!
- **The Undercity** - the Slums' boss leaves an open sewer hatch: down it, the False
  King's streets - sewer tunnels and old streets buried under the city, lit by glowing green water, full
  of critters with that odd green ear - sewer gators that thrash rings of water, big alley dogs that
  lunge and snap and howl in rat packs - and the King's raccoons, who snatch your coins and run (shoot them to get them back!).
  Baa-llo keeps a shop down here too. At the end waits **the Skunk King**, the False King: a fat skunk in
  a cardboard crown, a shower-curtain cape and a plunger for a sceptre, riding a shopping cart full of
  trash - stink clouds, perfume bottles and royal decrees, and when his crown falls off he really panics.
  Beating him ends the run with the **normal ending** - the streets are quiet... but the real King still
  sulks up in the clouds. The true ending is still up there - and you don't have to stop: **FIND THE REAL
  KING!** carries your whole build back up through the skyscraper and on to the Fluffy Kingdom.
- **The family's rocket and the Moon** - every one of the family who beats the Fluffy
  King adds a piece to a cardboard rocket in the living room. Once all four have, the rocket lands on the
  clouds after the King - climb in to save the kingdom *and* fly on up: half a minute dodging and
  shooting asteroids, then the Moon - craters, a moon-cheese mine, an old observatory, crystal spires and
  a starry sky with Earth hanging in it. Its folk (the owner's line-up): fluffy moon bunnies with glowing
  red eyes, living asteroids that split in two when you shoot them, astronauts with jetpacks and little
  green aliens that beam about, and flying saucers whose tractor beam pulls you in - and deeper in, their veterans with a gold medal pinned on (carrot
  rings twice over, iron asteroids, astronauts firing longer bursts where you're running, aliens firing
  a second fan into the gaps) - and the big ones: a moonrock golem that slams the ground and hurls
  boulders, and a cheese worm that tunnels after you and bursts up under your feet. In his castle waits **Grandfluff**, the Fluffy King's grandfather - a good
  old king gone grumpy: first drawing constellations of bullets with his walking stick, then a bite of
  moon cheese makes him young again, and at the end he grows as big as the Moon itself. Cheer him up
  for the **true ending**. After the trip a game console sits by the TV: Egor's rocket game, a score
  chase with bosses - beat one without a scratch and you get one more heart (up to six), and every boss drops a golden
  star that powers the guns past the usual three stars (up to five).
- **The skull** arrives after the first Fluffy King victory as a regular hero, when Grandad joins.
  Use it to turn on **hard mode** (Egor's idea). Enemies' bullets fly faster, bosses move and attack quicker, rooms are more
  crowded and the tougher kinds come a floor sooner - but they drop ammo a bit more often. A run started hard stays hard; the baby always plays
  it easy. Cheer up Grandfluff on hard mode for an achievement of its own - and a **golden skull crown**
  for whoever did it, worn at home and in every run ("WEAR CROWNS" in the options takes them off).
- **Story dares** are on the skull's card screen. There are nine to choose from, including
  **Fast Forward** for 20% faster action, **Glass Cannon** to deal and take double damage,
  and **Small Blanks** to limit blank range. Select up to two cards and confirm before
  heading out the front door. Chests can go up one tier, as high as red (A).
  With two Dares, you can also pick one modifier for the trip: **Bouncy Bullets**, **Gold Rush**,
  **Moon Boots**, **Soft Landing**, or **Quick Draw**. Confirmed selections carry over to future Story trips.
- **The Fluffy King moves in** once all four who built the rocket wear a golden crown: his room is through
  the living room's left side, his throne and all. Drink his **shrinking potion** to play as him, pocket
  size - three hearts, a royal sceptre that throws fluff balls with homing fragments, and he floats over holes. But
  someone else is sitting on his throne in the clouds: **the Shadow King**, and he's harder than the King
  ever was. Then up to the Moon, to face his own grandfather.
- **Run achievements**: beat five bosses without a hit in one run, and win a run that went everywhere -
  the sea, the Slums and the Undercity, the skyscraper again, the clouds and the Moon.

</details>

### Working on the game

Build and development entry points are in [DEVELOPING.md](DEVELOPING.md). The
[developer documentation index](docs/README.md) covers mechanics, code ownership, dev
flags, generated assets and room layouts in separate topic files; it contains spoilers.
Notes for coding agents are in [AGENTS.md](AGENTS.md).
