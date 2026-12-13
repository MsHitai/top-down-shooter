package com.trush.game.world;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.trush.game.objects.Rocket;
import com.trush.game.objects.Chest;
import com.trush.game.objects.Pickup;
import com.trush.game.objects.Prop;
import com.trush.game.objects.SeaMine;
import com.trush.game.objects.Shop;

/**
 * One screen-sized room: its place on the stage map, doors, layout, props and leftover pickups.
 * Walls are rebuilt as collision rectangles whenever the doors open or close.
 */
public class Room {

    public enum Type { START, COMBAT, TREASURE, BOSS, ARENA, SHOP }

    public static final int N = 0;
    public static final int S = 1;
    public static final int W = 2;
    public static final int E = 3;

    public final int gx;
    public final int gy;
    public Type type;
    public String theme;
    BedFloor bedFloor;
    boolean bedEvent;
    /** This room's size: walls, doors and layout grid. */
    public Arena arena = new Arena(Arena.SMALL_COLS, Arena.SMALL_ROWS);
    /** Which stage's look (furniture, door barricades) this room has. */
    public Stage stage = Stage.VILLAGE;
    public String[] template;
    public int depth;
    /** The skyscraper: which storey the elevator stops at (the roof is the top one). */
    public int floorNumber;
    /** Boss rematches apply a rule only in the arena. */
    public Dream.Rule dreamRule;

    public final boolean[] doors = new boolean[4];
    public boolean visited;
    public boolean cleared;
    private boolean locked;

    public final Array<Prop> props = new Array<>();
    /** How much furniture the room was built with (endless restocks up to this). */
    public int startingProps;
    public final Array<Pickup> pickups = new Array<>();
    public final Array<Chest> chests = new Array<>();
    /** Baa-llo's shop, once it's set up (the shop room; endless: the stall between waves). */
    public Shop shop;
    /** The boss room's hatch down to the next floor, open once the boss is dead. */
    public boolean exit;
    /** Where the exit hatch is (set when it opens). */
    public float exitX;
    public float exitY;
    /** The family's rocket, landed beside the exit after the Fluffy King once it's built (objects/Rocket), or null. */
    public Rocket rocket;
    public final Array<Rectangle> walls = new Array<>();
    /** Open hatches in the floor (1x1 tiles; the hole is {@link #hole}): fall in and it costs half a heart. */
    public final Array<Rectangle> pits = new Array<>();
    /** Trap hatches share their rectangles with pits once opened. */
    public final Array<Rectangle> trapHatches = new Array<>();
    private Rectangle[] backflowIslands;
    /** The sea: mines floating over the sea bed (traps, not enemies - they stay after the fight). */
    public final Array<SeaMine> mines = new Array<>();
    /** The Slums: old pools of acid that never dry up (x, y, radius; GameWorld spills them on entering). */
    public final Array<Vector3> acidPools = new Array<>();
    /**
     * The city: this dead end hides the way down to the Slums (one per city map) - a burning drum in front of
     * a boarded-up doorway in the top wall. Water puts the fire out, then the boards can be shot through.
     */
    public boolean slumsWay;
    /** That doorway's boards and the drum, once the room is built. */
    public Prop boards;
    public Prop fireDrum;
    /** The boards are gone: steps lead down into the dark (GameWorld.enterSlums). */
    public boolean stairsOpen;
    /** The trap that runs when this combat room locks. */
    public TrapRoom.Kind trap;
    /** The clouds: this room hides the secret hole down to the sea (one per floor 5 map). */
    public boolean seaHole;
    /** That hole, once the room is built: one of {@link #pits}, but with the sea far below and a shark fin in it. */
    public Rectangle seaPit;
    private boolean built;

    /** Open sky beyond its edges (the skyscraper's roof, every room in the clouds) instead of black. */
    public boolean openSky() {
        return "roof".equals(theme) || stage.isSky() || stage.isMoon();
    }

    public Room(int gx, int gy, Type type) {
        this.gx = gx;
        this.gy = gy;
        this.type = type;
    }

    public static int dx(int dir) {
        return dir == E ? 1 : dir == W ? -1 : 0;
    }

    public static int dy(int dir) {
        return dir == N ? 1 : dir == S ? -1 : 0;
    }

    public static int opposite(int dir) {
        return dir == N ? S : dir == S ? N : dir == W ? E : W;
    }

    /** Its doors are only in the side walls (the Walking Building's street must be entered from the side). */
    public boolean onlySideDoors() {
        return !doors[N] && !doors[S];
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        if (this.locked != locked) {
            this.locked = locked;
            rebuildWalls();
        }
    }

    public boolean doorOpen(int dir) {
        return doors[dir] && !locked;
    }

    void configureTrap(TrapRoom.Kind kind) {
        trap = kind;
        if (kind == TrapRoom.Kind.TRASH_PRESS && !arena.isSmall()) {
            arena = new Arena(Arena.SMALL_COLS, Arena.SMALL_ROWS);
            rebuildWalls();
        }
    }

    /** Instantiates the props from the template the first time the room is entered. */
    public void build() {
        if (built) {
            return;
        }
        built = true;
        // Keep the machinery and its escape routes clear.
        if (trap == TrapRoom.Kind.GARBAGE_CART || trap == TrapRoom.Kind.TRASH_PRESS) {
            rebuildWalls();
            return;
        }
        if (trap == TrapRoom.Kind.SEWER_BACKFLOW) {
            backflowIslands = TrapRoom.currentIslands(arena);
        }
        if (trap == TrapRoom.Kind.JAMMED_MANHOLES) placeJammedHatches();
        // a layout smaller than the room sits in its middle, with open floor around it
        int offCol = Math.max(0, (arena.cols - template[0].length()) / 2);
        int offRow = Math.max(0, (arena.rows - template.length) / 2);
        for (int row = 0; row < template.length && offRow + row < arena.rows; row++) {
            String line = template[row];
            int r = arena.rows - 1 - (offRow + row);
            for (int tc = 0; tc < line.length() && offCol + tc < arena.cols; tc++) {
                int col = offCol + tc;
                char cell = line.charAt(tc);
                Prop.Kind kind = bedFloor == null ? stage.propFor(cell) : bedFloor.prop(cell);
                if (kind == null) {
                    continue;
                }
                float cx = arena.left + Arena.CELL * col + (kind.wide() ? Arena.CELL : Arena.CELL / 2f);
                float cy = arena.bottom + Arena.CELL * r + Arena.CELL / 2f;
                Prop p = new Prop(kind, cx, cy);
                if ((!arena.isShaped() || arena.fits(p.solid)) && !blocksADoor(p.solid)
                        && !blocksIsland(p.solid) && !blocksTrapHatch(p.solid)) {
                    props.add(p);
                }
            }
        }
        startingProps = props.size;
        joinStacks();
        if (trap == TrapRoom.Kind.MANHOLES) {
            placePits(trapHatches, arena.isSmall() ? 3 : 5, false);
        }
        if ((type == Type.COMBAT || type == Type.ARENA) && stage.pitChance > 0) {
            if (type == Type.COMBAT && arena.isSmall()) {
                placePits(MathUtils.random(3, 4), true); // a small "trap" room: tight, with lots of pits
            } else if (MathUtils.random() < stage.pitChance) {
                placePits(MathUtils.random(2, 3), false);
            }
        }
        // acid everywhere: old pools that never dry up (not in the small trap rooms - their pits are enough);
        // in the Undercity, pools of glowing sewer water (just as nasty), fewer of them
        if (type == Type.COMBAT && stage.isUnderground() && !arena.isSmall()) {
            placeAcidPools(stage.isUndercity() ? MathUtils.random(1, 3) : MathUtils.random(2, 4));
        }
        if (type == Type.COMBAT && stage.isSea()) {
            placeMines(arena.isSmall() ? 1 : MathUtils.random(2, 3));
        }
        if (slumsWay) { // in front of the top wall's middle, where a door would be: there's none in a dead end like this
            boards = new Prop(Prop.Kind.BOARDS, arena.centerX, arena.top - Prop.Kind.BOARDS.h / 2f);
            fireDrum = new Prop(Prop.Kind.FIRE_DRUM, arena.centerX + 0.55f, arena.top - 0.5f);
            fireDrum.burning = true;
            props.add(boards);
            props.add(fireDrum);
        }
        if (seaHole) { // the one way down to the sea must always be there: fall back step by step in a crowded room
            int before = pits.size;
            placePits(before + 1, false);
            if (pits.size == before) placePits(before + 1, true); // the trap rooms' tighter rules
            if (pits.size == before) placePitAnywhere();           // any free spot on the whole floor
            if (pits.size > before) {
                seaPit = pits.peek();
            } else if (pits.size > 0) { // no room for another: one of its own hatches goes down to the sea
                seaPit = pits.random();
            }
        }
        rebuildWalls();
    }

    /** Closes the gaps between furniture stacked in neighbouring cells (see Prop.joinAbove). */
    public void joinStacks() {
        for (int i = 0; i < props.size; i++) { // (libGDX arrays can't nest for-each loops)
            Prop low = props.get(i);
            for (int j = 0; j < props.size; j++) {
                Prop high = props.get(j);
                if (low.canJoin() && high.canJoin() && Math.abs(high.cx - low.cx) < 0.01f
                        && Math.abs(high.cy - low.cy - Arena.CELL) < 0.01f) {
                    low.joinAbove(high);
                }
            }
        }
    }

    /** The part of a pit tile you fall into (inside the rim). */
    public static Rectangle hole(Rectangle pit, Rectangle out) {
        return out.set(pit.x + 0.16f, pit.y + 0.16f, pit.width - 0.32f, pit.height - 0.32f);
    }

    /**
     * Puts pits on free 2x2-cell spots: never in front of doors or on furniture. Normally they also keep
     * clear of the middle of the room and leave walking room around them; a {@code tight} trap room lets
     * them sit next to furniture and closer to the middle.
     */
    private void placePits(int count, boolean tight) {
        placePits(pits, count, tight);
    }

    /** Zigzag the lids along the room, in the order used by the timed sequence. */
    private void placeJammedHatches() {
        boolean alongX = arena.right - arena.left >= arena.top - arena.bottom;
        for (int i = 0; i < 5; i++) {
            float fraction = 0.24f + 0.13f * i;
            float offset = i == 2 ? 0.5f : i % 2 == 0 ? 0.9f : -0.9f; // keep the middle doorways clear
            float x = alongX ? MathUtils.lerp(arena.left, arena.right, fraction) : arena.centerX + offset;
            float y = alongX ? arena.centerY + offset : MathUtils.lerp(arena.bottom, arena.top, fraction);
            trapHatches.add(new Rectangle(x - 0.5f, y - 0.5f, 1f, 1f));
        }
    }

    private boolean blocksTrapHatch(Rectangle r) {
        for (Rectangle hatch : trapHatches) {
            if (hatch.overlaps(r)) return true;
        }
        return false;
    }

    private void placePits(Array<Rectangle> tiles, int count, boolean tight) {
        float middle = tight ? 0.8f : 1.3f;
        float margin = tight ? 0f : 0.1f;
        Rectangle probe = new Rectangle();
        for (int tries = 0; tries < 120 && tiles.size < count; tries++) {
            int col = MathUtils.random(0, arena.cols - 2);
            int row = MathUtils.random(0, arena.rows - 2);
            Rectangle pit = new Rectangle(arena.left + col * Arena.CELL, arena.bottom + row * Arena.CELL, 1f, 1f);
            // the middle is where rewards drop and chests appear
            if (Vector2.dst(pit.x + 0.5f, pit.y + 0.5f, arena.centerX, arena.centerY) < middle) continue;
            probe.set(pit.x - margin, pit.y - margin, 1f + 2 * margin, 1f + 2 * margin); // walking room around it
            if ((arena.isShaped() && !arena.fits(probe)) || blocksADoor(probe)
                    || blocksIsland(probe) || blocksTrapHatch(probe)) continue;
            boolean clear = true;
            for (Prop p : props) {
                clear &= !p.solid.overlaps(probe);
            }
            for (Rectangle other : pits) {
                clear &= !other.overlaps(probe);
            }
            if (clear) {
                tiles.add(pit);
            }
        }
    }

    /** Old acid on free floor: away from doors, furniture, pits, the middle of the room and each other. */
    private void placeAcidPools(int count) {
        Rectangle probe = new Rectangle();
        for (int tries = 0; tries < 200 && acidPools.size < count; tries++) {
            float r = MathUtils.random(0.4f, 0.65f);
            float x = MathUtils.random(arena.left + r + 0.2f, arena.right - r - 0.2f);
            float y = MathUtils.random(arena.bottom + r + 0.2f, arena.top - r - 0.4f);
            if (Vector2.dst(x, y, arena.centerX, arena.centerY) < 1.2f + r) continue; // rewards drop in the middle
            probe.set(x - r, y - r * 0.75f, 2 * r, 1.5f * r);
            if (blocksADoor(probe) || blocksIsland(probe) || blocksTrapHatch(probe)) continue;
            boolean clear = true;
            for (Prop p : props) clear &= !p.solid.overlaps(probe);
            for (Rectangle pit : pits) clear &= !pit.overlaps(probe);
            for (Vector3 o : acidPools) clear &= Vector2.dst(x, y, o.x, o.y) > r + o.z + 0.6f;
            if (clear) acidPools.add(new Vector3(x, y, r));
        }
    }

    private boolean blocksIsland(Rectangle r) {
        if (backflowIslands != null) {
            for (Rectangle island : backflowIslands) {
                if (island.overlaps(r)) return true;
            }
        }
        return false;
    }

    /** Walks the whole floor for the first free 2x2-cell spot (clear of doors, furniture, other pits and the middle). */
    private void placePitAnywhere() {
        Rectangle pit = new Rectangle();
        for (int row = 0; row < arena.rows - 1; row++) {
            for (int col = 0; col < arena.cols - 1; col++) {
                pit.set(arena.left + col * Arena.CELL, arena.bottom + row * Arena.CELL, 1f, 1f);
                if (Vector2.dst(pit.x + 0.5f, pit.y + 0.5f, arena.centerX, arena.centerY) < 0.8f || blocksADoor(pit)) continue;
                boolean clear = true;
                for (Prop p : props) clear &= !p.solid.overlaps(pit);
                for (Rectangle other : pits) clear &= !other.overlaps(pit);
                if (clear) {
                    pits.add(new Rectangle(pit));
                    return;
                }
            }
        }
    }

    /** Sea mines on free spots: away from doors, furniture, the middle of the room and each other. */
    private void placeMines(int count) {
        float middle = arena.isSmall() ? 1.1f : 1.6f;
        for (int tries = 0; tries < 200 && mines.size < count; tries++) {
            float x = MathUtils.random(arena.left + 0.6f, arena.right - 0.6f);
            float y = MathUtils.random(arena.bottom + 0.5f, arena.top - 0.9f);
            if (Vector2.dst(x, y, arena.centerX, arena.centerY) >= middle && mineFits(x, y)) {
                mines.add(new SeaMine(x, y));
            }
        }
        // a crowded room: walk the floor for any spot at all, so the room still gets its mine
        for (float y = arena.bottom + 0.5f; y < arena.top - 0.9f && mines.isEmpty(); y += Arena.CELL) {
            for (float x = arena.left + 0.6f; x < arena.right - 0.6f && mines.isEmpty(); x += Arena.CELL) {
                if (Vector2.dst(x, y, arena.centerX, arena.centerY) >= 0.8f && mineFits(x, y)) {
                    mines.add(new SeaMine(x, y));
                }
            }
        }
    }

    /** Clear of the doors' walkways, the furniture and the other mines. */
    private boolean mineFits(float x, float y) {
        Rectangle probe = new Rectangle(x - 0.35f, y - 0.3f, 0.7f, 0.9f);
        if (blocksADoor(probe)) return false;
        for (Prop p : props) {
            if (p.solid.overlaps(probe)) return false;
        }
        for (SeaMine m : mines) {
            if (Vector2.dst(x, y, m.x, m.y) <= 1.6f) return false;
        }
        return true;
    }

    private Rectangle[] doorZones;
    private Arena doorZonesFor;

    /** True if {@code r} is in the walkway in front of any door (furniture there could trap the player). */
    public boolean blocksADoor(Rectangle r) {
        if (doorZonesFor != arena) {
            doorZonesFor = arena;
            doorZones = new Rectangle[]{
                    new Rectangle(arena.doorX0 - 0.4f, arena.top - 0.9f, 1.8f, 0.9f),
                    new Rectangle(arena.doorX0 - 0.4f, arena.bottom, 1.8f, 0.9f),
                    new Rectangle(arena.left, arena.doorY0 - 0.3f, 0.9f, 1.6f),
                    new Rectangle(arena.right - 0.9f, arena.doorY0 - 0.3f, 0.9f, 1.6f),
            };
        }
        for (Rectangle z : doorZones) {
            if (z.overlaps(r)) return true;
        }
        return false;
    }

    public void rebuildWalls() {
        walls.clear();
        arena.addCutoutWalls(walls);
        float big = 4f;
        // top
        if (doorOpen(N)) {
            walls.add(new Rectangle(-big, arena.top, arena.doorX0 + big, big));
            walls.add(new Rectangle(arena.doorX1, arena.top, arena.worldW - arena.doorX1 + big, big));
        } else {
            walls.add(new Rectangle(-big, arena.top, arena.worldW + 2 * big, big));
        }
        // bottom
        if (doorOpen(S)) {
            walls.add(new Rectangle(-big, arena.bottom - big, arena.doorX0 + big, big));
            walls.add(new Rectangle(arena.doorX1, arena.bottom - big, arena.worldW - arena.doorX1 + big, big));
        } else {
            walls.add(new Rectangle(-big, arena.bottom - big, arena.worldW + 2 * big, big));
        }
        // left
        if (doorOpen(W)) {
            walls.add(new Rectangle(arena.left - big, -big, big, arena.doorY0 + big));
            walls.add(new Rectangle(arena.left - big, arena.doorY1, big, arena.worldH - arena.doorY1 + big));
        } else {
            walls.add(new Rectangle(arena.left - big, -big, big, arena.worldH + 2 * big));
        }
        // right
        if (doorOpen(E)) {
            walls.add(new Rectangle(arena.right, -big, big, arena.doorY0 + big));
            walls.add(new Rectangle(arena.right, arena.doorY1, big, arena.worldH - arena.doorY1 + big));
        } else {
            walls.add(new Rectangle(arena.right, -big, big, arena.worldH + 2 * big));
        }
    }
}
