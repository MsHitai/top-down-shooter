package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.trush.game.gfx.Draw;
import com.trush.game.objects.Bullet;
import com.trush.game.player.Player;
import com.trush.game.world.Arena;
import com.trush.game.world.Dream;
import com.trush.game.world.GameWorld;

/**
 * Base class for everything that walks around and shoots at the player.
 * Subclasses implement {@link #behave(float, GameWorld)} and {@link #drawBody(SpriteBatch, Draw)}.
 * {@code pos} is the centre of the body; {@code radius} is the hitbox.
 */
public abstract class Enemy {

    public static final float SPAWN_TIME = 0.9f;
    /** How long the player may hide behind cover before a boss walks over to get a clear shot. */
    private static final float HUNT_DELAY = 0.8f;

    protected static final Color EYE_WHITE = Color.WHITE;
    protected static final Color PUPIL = Color.valueOf("111111");
    protected static final Color GUN = Color.valueOf("4a4a55");
    protected static final Color FEET = Color.valueOf("2b2024");
    protected static final Color TELEGRAPH = Color.valueOf("ff4d4d");
    private static final Color SUMMON = Color.valueOf("ff6b81");
    private static final Color DAZE = Color.valueOf("ffe066");
    private static final Color BLAST = Color.valueOf("ffb347");
    private static final Color SMOKE = Color.valueOf("6b6670");

    /** How long a regular enemy takes to topple over and vanish, and a boss's whole death show. */
    private static final float DEATH_TIME = 0.55f;
    private static final float FALL_TIME = 0.4f;
    public static final float BOSS_DEATH_TIME = 2.6f;
    /** When the boss finally blows apart (it shrinks away after that). */
    private static final float BOSS_BLAST_AT = 2.0f;
    private static final Matrix4 savedTransform = new Matrix4();
    private static final Matrix4 deathTransform = new Matrix4();

    public final Vector2 pos = new Vector2();
    protected final Vector2 knock = new Vector2();
    private final Vector2 tmp = new Vector2();

    public float radius = 0.17f;
    public float hp;
    public float maxHp;
    public float speed = 0.9f;
    public int score = 10;
    public boolean alive = true;
    public boolean boss;
    /** Flies over furniture: not pushed out of props (walls still keep it in the room). */
    public boolean flying;
    /** Sticky Darts stuck in it, and when the last one went in (they fall off after a while; see GameWorld). */
    public int darts;
    public float dartAt;
    /** Small critters (rats) die when the player dodge-rolls over them. */
    public boolean squishable;

    protected float flash;
    /** Leave a visible gap between boss hit pulses, even under continuous fire. */
    private float hitFlashCooldown;
    protected float spawnTimer = SPAWN_TIME;
    protected float aimAngle;
    protected float walkTime;
    /** Seconds since it spawned, for warnings that pulse (the edge arrows of incoming bullets). */
    protected float time;
    private float mixedUpReadyAt;
    protected float strafeDir = MathUtils.randomSign();
    protected float strafeTimer = MathUtils.random(1f, 2.5f);
    /** Whether a bullet fired now could reach the player (no wall or cover in between). */
    protected boolean canSeePlayer = true;
    /**
     * Seconds it still knows where the hero is after being hit: whoever lands a shot on it gets shot back, whatever
     * the sight line says (it's a little fatter than a bullet, so shots could slip in where it saw nothing).
     */
    float provoked;
    /** How long a hit gives it away. */
    static final float PROVOKED_TIME = 2.5f;
    private final Vector2 detour = new Vector2();
    private boolean hasDetour;
    private float repathTimer;
    private boolean enteringView;
    private float hiddenTime;
    private boolean hunting;
    /** Dazed by a blank this frame (little stars circle its head). */
    private boolean dazed;
    private float dazeClock;
    /** Stunned by the Megaphone for this many more seconds: dazed like after a blank. */
    private float stun;
    /** Shouted at by the Megaphone: the next volley it fires within this many seconds comes out slow. */
    private float hush;
    /** Dying: time since the killing blow, which way it was hit, and whether it fell into a pit. */
    private float deathTime;
    private final Vector2 deathDir = new Vector2();
    public boolean fellInPit;
    /** Leaves nothing to topple over when it dies (it blew itself up). */
    protected boolean vanishOnDeath;
    /** Bumping into it hurts (most enemies; the dynamite's danger is its blast, not its touch). */
    public boolean hurtsToTouch = true;
    private float nextBlast;
    /** Slowed down (a snowball, the Snow Globe) for this many more seconds: moves and attacks at half speed. */
    private float chill;
    private static final Color CHILL = Color.valueOf("9ad8f5");
    /** Frozen solid (Frost Rounds) for this many more seconds: doesn't move, shoot or hurt to touch. */
    private float frozen;
    /** On fire / eaten by acid for this many more seconds: GameWorld deals the damage (see takeAilmentDamage). */
    private float burning;
    private float poisoned;
    private float ailmentTick;
    /** Damage a second from burning and from acid, before the floor's enemy health scaling. */
    public static final float BURN_DPS = 6f;
    public static final float POISON_DPS = 4f;
    private static final float AILMENT_TICK = 0.33f;
    /** Walks through acid unharmed (the Sludger, in its hazmat suit). */
    public boolean acidProof;
    private static final Color BURN_TINT = Color.valueOf("ff7a3a");
    private static final Color POISON_TINT = Color.valueOf("8ae83a");
    private static final Color ICE = Color.valueOf("c8eeff");
    private static final Color ACID_BUBBLE = Color.valueOf("c8ff8a");
    /** c() hands out tinted colours from a little ring, so a few can be held at once while drawing. */
    private final Color[] tints = {new Color(), new Color(), new Color(), new Color()};
    private int tintIndex;

    protected Enemy(float x, float y, float hp) {
        pos.set(x, y);
        this.hp = hp;
        this.maxHp = hp;
    }

    public boolean isSpawning() {
        return spawnTimer > 0;
    }

    /** Bullets, beams and bumping into it pass right through: still spawning, or mid-dodge (see isDodging). */
    public boolean isUntouchable() {
        return isSpawning() || isDodging();
    }

    /** Dodge-rolling out of the way of a bullet (the city's robbers). */
    protected boolean isDodging() {
        return false;
    }

    /** Bottom of the body, used for draw ordering against the player. */
    public abstract float feetY();

    public final void update(float delta, GameWorld world) {
        flash -= delta;
        hitFlashCooldown -= delta;
        time += delta;
        if (spawnTimer > 0) {
            spawnTimer -= delta;
            return;
        }
        // regular enemies aim at the Cardboard Hero while it stands; bosses aren't fooled
        float tx = targetX(world);
        float ty = targetY(world);
        aimAngle = MathUtils.atan2Deg360(ty - pos.y, tx - pos.x);
        provoked = Math.max(0f, provoked - delta);
        canSeePlayer = provoked > 0 || world.hasLineOfSight(pos.x, pos.y, tx, ty, GameWorld.SIGHT_THICKNESS);
        chill = Math.max(0f, chill - delta);
        frostIdle += delta;
        if (frostIdle > 1f) {
            frost = Math.max(0f, frost - 0.3f * delta);
        }
        if (frozen > 0) { // a block of ice: nothing happens until it thaws (a shove still slides it)
            frozen -= delta;
            if (frozen <= 0) { // out of the ice: a moment to shake it off, and it's still sluggish with cold
                thawGrace = THAW_GRACE;
                chill(1.5f);
            }
            pos.mulAdd(knock, delta);
            knock.scl(Math.max(0f, 1f - 10f * delta));
            clampPosition();
            return;
        }
        if (thawGrace > 0) {
            thawGrace -= delta;
            clampPosition();
            return;
        }
        if (chill > 0) { // snowed on: everything it does runs slower (bosses shake it off better)
            delta *= boss ? 0.75f : 0.5f;
        }

        pos.mulAdd(knock, delta);
        knock.scl(Math.max(0f, 1f - 10f * delta));

        stun = Math.max(0f, stun - delta);
        dazed = world.getBlankCalm() > 0 || stun > 0;
        if (dazed) { // a blank just went off (or the Megaphone): no attacks for a moment
            dazeClock += delta;
            clampPosition();
            return;
        }
        int bulletsBefore = world.getEnemyBullets().size;
        beforeBehave.set(pos);
        // hard mode: a boss's whole turn runs faster - it moves, winds up and fires quicker
        behave(boss ? delta * GameWorld.bossPace(world.isHard()) : delta, world);
        if (delta > 0) { // on ice it only slowly gets going where it wants - and keeps sliding when it stops
            float vx = (pos.x - beforeBehave.x) / delta;
            float vy = (pos.y - beforeBehave.y) / delta;
            if (onIce && slipsOnIce && !boss && !flying && vx * vx + vy * vy < 64f) { // (not a jump or a beam-out)
                iceVel.lerp(tmp.set(vx, vy), Math.min(1f, 2.5f * delta));
                pos.set(beforeBehave).mulAdd(iceVel, delta);
            } else {
                iceVel.set(vx, vy);
            }
        }
        if (boss) { // whatever a boss fired this frame gets the chunkier, slower boss look
            world.styleBossBullets(bulletsBefore);
        } else if (time >= mixedUpReadyAt && world.getEnemyBullets().size > bulletsBefore
                && world.rule(Dream.Rule.MIXED_UP) && MixedUp.replaceVolley(this, world, bulletsBefore)) {
            mixedUpReadyAt = time + MixedUp.RECOVERY;
        }
        if (hush > 0) { // still ringing in its ears: its next volley comes out slow
            hush -= delta;
            if (world.getEnemyBullets().size > bulletsBefore) {
                world.hushBullets(bulletsBefore);
                hush = 0;
            }
        }
        clampPosition();
    }

    protected void clampPosition() {
        Arena.now.clamp(pos, radius);
    }

    protected abstract void behave(float delta, GameWorld world);

    /** Slows it down for {@code seconds} (the Snowball Slinger, the Snow Globe); it turns icy blue meanwhile. */
    public void chill(float seconds) {
        chill = Math.max(chill, seconds);
    }

    /** Interrupts attacks without changing the speed of the next volley. */
    public void daze(float seconds) {
        stun = Math.max(stun, seconds);
    }

    /**
     * The Megaphone: stunned for {@code seconds} (bosses shrug that off) and its next volley comes out
     * slow if it fires within {@code hushSeconds}.
     */
    public void shoutedAt(float seconds, float hushSeconds) {
        if (!boss) {
            daze(seconds);
        }
        hush = Math.max(hush, hushSeconds);
    }

    /** Frost Rounds: frozen solid for {@code seconds}. Bosses are too big to freeze - they're only chilled. */
    public void freeze(float seconds) {
        if (boss) {
            chill(seconds * 1.5f);
        } else {
            frozen = Math.max(frozen, seconds);
        }
    }

    public boolean isFrozen() {
        return frozen > 0;
    }

    /** On a patch of ice (GameWorld sets it every frame for walking enemies): it slides about. */
    public boolean onIce;
    /** Slides about on ice (the Mountain Cube is ice itself: it doesn't). */
    protected boolean slipsOnIce = true;
    private final Vector2 iceVel = new Vector2();
    private final Vector2 beforeBehave = new Vector2();

    /** Ice building up (snowballs, the Freeze Ray), 0 to 1: full, it freezes solid. It thaws when left alone. */
    private float frost;
    private float frostIdle;
    /** How long ice built up by {@link #addFrost} holds it. */
    public static final float BUILT_FREEZE = 2.5f;
    /** The ice shakes this long before it thaws (a warning), and after thawing it shakes itself off for THAW_GRACE. */
    private static final float THAW_WARN = 0.6f;
    private static final float THAW_GRACE = 0.5f;
    private float thawGrace;

    /** Adds frost; returns true when that froze it solid. Bosses are only chilled. */
    public boolean addFrost(float amount) {
        if (!alive) {
            return false;
        }
        if (frozen > 0) { // keeping the cold on keeps it frozen
            frozen = Math.max(frozen, BUILT_FREEZE);
            return false;
        }
        if (boss) {
            chill(1f);
            return false;
        }
        frost += amount;
        frostIdle = 0;
        if (frost < 0.999f) {
            return false;
        }
        frost = 0;
        freeze(BUILT_FREEZE);
        return true;
    }

    /** Killed while frozen: it shatters - no toppling over, it's gone in a burst of ice (GameWorld throws the shards). */
    public void shatter() {
        frozen = 0;
        vanishOnDeath = true;
    }

    /** Set on fire for {@code seconds} (Ember Rounds, a flare, flames on the floor). */
    public void ignite(float seconds) {
        burning = Math.max(burning, seconds);
        frozen = 0; // the ice melts
        frost = 0;
    }

    /** Eaten at by acid for {@code seconds} (the acid guns, a pool of acid). */
    public void poison(float seconds) {
        if (!acidProof) {
            poisoned = Math.max(poisoned, seconds);
        }
    }

    public boolean isBurning() {
        return burning > 0;
    }

    public boolean isPoisoned() {
        return poisoned > 0;
    }

    /** Puts its flames out (it went under water, a water gun soaked it). */
    public void douse() {
        burning = 0;
    }

    /**
     * Burning and acid wear it down in little bites a few times a second; returns the damage due this frame
     * (0 most frames). GameWorld deals it, so it counts as the player's damage.
     */
    public float takeAilmentDamage(float delta) {
        if (burning <= 0 && poisoned <= 0) {
            ailmentTick = 0;
            return 0f;
        }
        float dps = (burning > 0 ? BURN_DPS : 0f) + (poisoned > 0 ? POISON_DPS : 0f);
        burning = Math.max(0f, burning - delta);
        poisoned = Math.max(0f, poisoned - delta);
        ailmentTick += delta;
        if (ailmentTick < AILMENT_TICK) {
            return 0f;
        }
        ailmentTick -= AILMENT_TICK;
        return dps * AILMENT_TICK;
    }

    /** Where it aims: the player, or the Cardboard Hero while one stands (bosses always go for the player). */
    final float targetX(GameWorld world) {
        return !boss && world.hasDecoy() ? world.decoyX() : world.getPlayer().centerX();
    }

    final float targetY(GameWorld world) {
        return !boss && world.hasDecoy() ? world.decoyY() : world.getPlayer().hitboxY();
    }

    /**
     * The angle to fire a bullet of {@code bulletSpeed} at so it meets the hero if they keep running as they
     * really are (their measured velocity - pushing into a wall is standing still), {@code lead} of the way there
     * (1 = right where they'll be, 0 = where they are). A cardboard decoy doesn't run, so it gets a straight shot.
     */
    protected float leadAngle(GameWorld world, float bulletSpeed, float lead) {
        float tx = targetX(world);
        float ty = targetY(world);
        if (!boss && world.hasDecoy()) {
            return MathUtils.atan2Deg360(ty - pos.y, tx - pos.x);
        }
        Vector2 v = world.getPlayer().getVelocity();
        float t = interceptTime(tx - pos.x, ty - pos.y, v.x, v.y, bulletSpeed);
        return MathUtils.atan2Deg360(ty + v.y * t * lead - pos.y, tx + v.x * t * lead - pos.x);
    }

    /**
     * When a bullet at {@code speed} fired from the origin meets a target at (dx, dy) moving at (vx, vy):
     * the smallest positive root of |d + v t| = speed t, or 0 when it can't catch up.
     */
    static float interceptTime(float dx, float dy, float vx, float vy, float speed) {
        float a = vx * vx + vy * vy - speed * speed;
        float b = 2f * (dx * vx + dy * vy);
        float c = dx * dx + dy * dy;
        if (Math.abs(a) < 1e-4f) {
            return b < 0 ? Math.max(0f, -c / b) : 0f;
        }
        float disc = b * b - 4f * a * c;
        if (disc < 0) {
            return 0f;
        }
        float root = (float) Math.sqrt(disc);
        float t1 = (-b - root) / (2f * a);
        float t2 = (-b + root) / (2f * a);
        float t = Math.min(t1, t2) > 0 ? Math.min(t1, t2) : Math.max(t1, t2);
        return t > 0 ? Math.min(t, 3f) : 0f;
    }

    /**
     * Pushes it away along the unit vector (dx, dy) at {@code speed} or more (the Fluff Field). Works like a
     * bullet's knockback, so it can shove a walker into a pit.
     */
    public void shove(float dx, float dy, float speed) {
        float along = knock.x * dx + knock.y * dy;
        if (along < speed) {
            knock.mulAdd(tmp.set(dx, dy), speed - along);
        }
    }

    public void hit(float damage, Vector2 bulletVel, float knockback, GameWorld world) {
        if (!alive || isSpawning()) {
            return;
        }
        hp -= damage;
        if (!boss || hitFlashCooldown <= 0f) {
            flash = 0.08f;
            hitFlashCooldown = 0.16f;
        }
        if (!boss) {
            tmp.set(bulletVel).nor().scl(knockback * 4f);
            knock.add(tmp);
        }
        if (hp <= 0) {
            alive = false;
            deathDir.set(bulletVel);
            flash = boss ? 0f : 0.1f; // a white flash as it goes down
            dropLoot(world);
            world.onEnemyKilled(this);
        }
    }

    // ---------------------------------------------------------------- helpers

    protected float distanceToPlayer(GameWorld world) {
        return Vector2.dst(pos.x, pos.y, targetX(world), targetY(world));
    }

    /**
     * Approach until roughly {@code preferred} units away, then circle-strafe.
     * Behind cover, walks around it to the nearest spot with a clear shot instead.
     */
    protected void keepDistance(float delta, GameWorld world, float preferred, float moveSpeed) {
        if (flank(delta, world, moveSpeed)) {
            return;
        }
        if (canSeePlayer) {
            repathTimer = 0; // look for a new way around as soon as the player ducks behind something
        }
        strafeTimer -= delta;
        if (strafeTimer <= 0) {
            strafeTimer = MathUtils.random(1f, 2.5f);
            strafeDir = MathUtils.randomSign();
        }
        float dist = distanceToPlayer(world);
        if (!world.onScreen(pos.x, pos.y, 0.4f)) {
            enteringView = true;
        } else if (enteringView && world.onScreen(pos.x, pos.y, 0.8f) && dist <= preferred + 0.3f) {
            enteringView = false;
        }
        float cos = MathUtils.cosDeg(aimAngle);
        float sin = MathUtils.sinDeg(aimAngle);
        float forward = 0;
        float strafe = 0.6f * strafeDir;
        if (enteringView) {
            forward = 1;
            strafe *= 0.3f;
        } else if (dist > preferred + 0.3f) forward = 1;
        else if (dist < preferred - 0.3f) forward = -0.8f;
        tmp.set(cos * forward - sin * strafe, sin * forward + cos * strafe);
        if (!tmp.isZero()) {
            tmp.nor().scl(moveSpeed * delta);
            if (!flying && !clearStep(world, tmp)) {
                // Commit to a reversal only when the opposite step is open.
                tmp.set(cos * forward + sin * strafe, sin * forward - cos * strafe)
                        .nor().scl(moveSpeed * delta);
                if (clearStep(world, tmp)) {
                    strafeDir = -strafeDir;
                    strafeTimer = 1f;
                } else {
                    // When forward motion is blocked, try sliding sideways along the obstacle.
                    tmp.set(-sin * strafeDir, cos * strafeDir).scl(moveSpeed * delta);
                    if (!clearStep(world, tmp)) {
                        tmp.set(cos * forward, sin * forward).scl(moveSpeed * delta);
                        if (tmp.isZero() || !clearStep(world, tmp)) return;
                    }
                }
            }
            pos.add(tmp);
            walkTime += delta;
        }
    }

    private boolean clearStep(GameWorld world, Vector2 step) {
        float x = pos.x + step.x, y = pos.y + step.y;
        return Arena.now.contains(x, y, radius)
                && world.walkable(pos.x, pos.y, x, y, radius * 0.8f);
    }

    /**
     * For bosses (too big for the nav grid): once the player has hidden behind cover for a moment,
     * points {@code target} at a nearby spot with a clear shot. Returns true while walking there.
     */
    protected boolean huntForSight(float delta, GameWorld world, Vector2 target) {
        if (canSeePlayer) {
            hiddenTime = 0;
            hunting = false;
            return false;
        }
        hiddenTime += delta;
        if (hiddenTime > HUNT_DELAY && (!hunting || pos.dst2(target) < 0.05f)) {
            hunting = world.findOpenShot(pos, radius, 1.8f, flying, target);
        }
        return hunting;
    }

    /** The hero has just hurt it: for a while it shoots back even without a clear view or off screen. */
    public void provoke() {
        provoked = PROVOKED_TIME;
    }

    /** How fast a bullet hit is still shoving this enemy (pits: a shoved enemy can't stop at the edge). */
    public float knockSpeed() {
        return knock.len();
    }

    /** Can start an attack: sees the player, even beyond the camera, or has just been shot by them. */
    protected boolean canShoot(GameWorld world) {
        return provoked > 0 || canSeePlayer;
    }

    /**
     * Plays its death once it's been killed (GameWorld keeps it around until this returns false):
     * regular enemies topple over away from the shot and vanish in a puff of smoke, fallers spin down
     * their pit, and bosses shake and flash with explosions bursting all over them, then blow apart.
     */
    public boolean updateDeath(float delta, GameWorld world) {
        if (vanishOnDeath) {
            return false;
        }
        float before = deathTime;
        deathTime += delta;
        flash -= delta;
        if (boss) {
            if (deathTime < BOSS_BLAST_AT) {
                nextBlast -= delta;
                if (nextBlast <= 0) {
                    nextBlast = MathUtils.random(0.1f, 0.17f);
                    float x = pos.x + MathUtils.random(-1f, 1f) * radius * 1.2f;
                    float y = pos.y + MathUtils.random(-0.8f, 1f) * radius * 1.2f;
                    world.particles().burst(x, y, 10, 0.2f, 1.6f, 0.35f, 0.06f, BLAST);
                    world.particles().burst(x, y, 4, 0.1f, 0.6f, 0.6f, 0.07f, SMOKE);
                    world.sfx().play("boom", 0.45f);
                    world.shake(0.15f);
                    flash = 0.035f;
                }
            } else if (before < BOSS_BLAST_AT) { // the big one
                world.particles().burst(pos.x, pos.y, 80, 0.5f, 4.5f, 0.8f, 0.09f, BLAST);
                world.particles().burst(pos.x, pos.y, 40, 0.4f, 2f, 1f, 0.1f, SMOKE);
                world.particles().burst(pos.x, pos.y, 30, 0.3f, 3f, 0.6f, 0.05f, Color.WHITE);
                world.sfx().play("boom", 1f);
                world.shake(1.2f);
                flash = 0.6f;
            }
            return deathTime < BOSS_DEATH_TIME;
        }
        if (fellInPit) {
            return deathTime < FALL_TIME;
        }
        if (before < 0.3f && deathTime >= 0.3f) { // gone in a puff
            world.particles().burst(pos.x, feetY() + 0.1f, 8, 0.2f, 0.8f, 0.45f, 0.05f, SMOKE);
        }
        return deathTime < DEATH_TIME;
    }

    /** Draws the body twisted by the death animation (see updateDeath). */
    private void drawDying(SpriteBatch b, Draw d) {
        float px = pos.x;
        float py = feetY();
        float angle = 0;
        float scale;
        if (boss) {
            float shake = deathTime < BOSS_BLAST_AT ? 0.02f + 0.04f * deathTime / BOSS_BLAST_AT : 0f;
            px += MathUtils.random(-shake, shake);
            py += MathUtils.random(-shake, shake);
            scale = deathTime < BOSS_BLAST_AT ? 1f
                    : 1f - Interpolation.pow2In.apply((deathTime - BOSS_BLAST_AT) / (BOSS_DEATH_TIME - BOSS_BLAST_AT));
            py = pos.y;
        } else if (fellInPit) {
            float k = deathTime / FALL_TIME;
            angle = k * 360f;
            scale = 1f - k;
            py = pos.y;
        } else {
            // topples away from the shot, then shrinks into the floor
            float side = deathDir.x >= 0 ? -1f : 1f;
            angle = side * 90f * Interpolation.pow2Out.apply(Math.min(1f, deathTime / 0.25f));
            scale = deathTime < 0.3f ? 1f : 1f - (deathTime - 0.3f) / (DEATH_TIME - 0.3f);
        }
        if (scale <= 0.01f) {
            return;
        }
        if ((!boss || deathTime < BOSS_BLAST_AT) && castsShadow()) {
            d.ellipse(b, pos.x, feetY(), radius * 1.1f * scale, radius * 0.35f * scale, Color.BLACK, 0.35f);
        }
        savedTransform.set(b.getTransformMatrix());
        deathTransform.set(savedTransform).translate(px, py, 0).rotate(0, 0, 1, angle).scale(scale, scale, 1)
                .translate(-pos.x, -(boss || fellInPit ? pos.y : feetY()), 0);
        b.setTransformMatrix(deathTransform);
        drawStyledBody(b, d);
        b.setTransformMatrix(savedTransform);
    }

    /** Called once when it dies (before GameWorld.onEnemyKilled): anything it always drops, like a mimic's loot. */
    public void dropLoot(GameWorld world) {
    }

    /** Drawn on the floor under everything (e.g. the Evil Train's rails); nothing by default. */
    public void drawFloor(SpriteBatch b, Draw d) {
    }

    /** Drawn over everything, even the night's darkness (warnings that must be seen); nothing by default. */
    public void drawOverlay(SpriteBatch b, Draw d, Rectangle view) {
    }

    /** A visible warning ray or finite floor line, in world coordinates. */
    public record AttackWarning(float x, float y, float heading, float length, float halfWidth) {
        public AttackWarning(float x, float y, float heading, float length) {
            this(x, y, heading, length, 0f);
        }
    }

    /** Adds active attack cues that a player can see before the bullets are released. */
    public void collectAttackWarnings(Array<AttackWarning> warnings) {
    }

    /**
     * The pigeon trick: a small red chevron just inside the screen edge a still-off-screen bullet is
     * about to enter through, pointing the way it flies (the Haymaker's falling hay, the bed boss's
     * sheet folds). Nothing once the shot is on screen, or its slant is beyond the view entirely.
     */
    protected void incomingArrow(SpriteBatch b, Draw d, Rectangle view, Bullet shot) {
        if (view.contains(shot.pos)) return;
        if (shot.curve == 0f && shot.wobble == 0f && shot.accel == 0f) {
            if (approachingView(shot, view)) drawWarningLane(b, d, view, shot.pos.x, shot.pos.y, shot.vel.angleDeg(), time);
            return;
        }
        // Curving bullets need their future crossing, not a projection of the current tangent.
        float x = shot.pos.x, y = shot.pos.y, heading = shot.vel.angleDeg();
        float speed = shot.vel.len();
        float dt = 1f / 120f;
        for (float t = 0f; t < Math.min(shot.life, 4f); t += dt) {
            heading += shot.turnRateAfter(t + dt) * dt;
            speed = MathUtils.clamp(speed + shot.accel * dt, shot.minSpeed, shot.maxSpeed);
            x += MathUtils.cosDeg(heading) * speed * dt;
            y += MathUtils.sinDeg(heading) * speed * dt;
            if (!Arena.now.contains(x, y, 0f)) return;
            if (view.contains(x, y)) {
                drawWarningLane(b, d, view, x, y, heading, time);
                return;
            }
        }
    }

    /** Mark the actual entry lane; if the room edge is visible, mark its real origin instead. */
    protected static void drawWarningLane(SpriteBatch b, Draw d, Rectangle view,
                                          float x, float y, float angle, float clock) {
        float dx = MathUtils.cosDeg(angle), dy = MathUtils.sinDeg(angle);
        float entry = 0f, exit = Float.POSITIVE_INFINITY;
        for (int axis = 0; axis < 2; axis++) {
            float p = axis == 0 ? x : y, v = axis == 0 ? dx : dy;
            float low = axis == 0 ? view.x : view.y;
            float high = low + (axis == 0 ? view.width : view.height);
            if (Math.abs(v) < .0001f) {
                if (p < low || p > high) return;
            } else {
                float a = (low - p) / v, z = (high - p) / v;
                entry = Math.max(entry, Math.min(a, z));
                exit = Math.min(exit, Math.max(a, z));
            }
        }
        if (exit < entry) return;
        float cx = MathUtils.clamp(x + dx * entry, view.x + .14f, view.x + view.width - .14f);
        float cy = MathUtils.clamp(y + dy * entry, view.y + .14f, view.y + view.height - .14f);
        float alpha = .65f + .25f * MathUtils.sin(clock * 14f);
        for (int side = -1; side <= 1; side += 2) {
            d.rotRect(b, cx - dy * .035f * side, cy + dx * .035f * side,
                    .11f, .035f, angle - side * 40f, TELEGRAPH, alpha);
        }
    }

    static boolean approachingView(Bullet shot, Rectangle view) {
        return incomingTime(shot, view) >= 0f;
    }

    /** Slab intersection with the visible rectangle: outgoing shots should not raise alarms. */
    static float incomingTime(Bullet shot, Rectangle view) {
        float enter = 0f, exit = shot.life;
        for (int axis = 0; axis < 2; axis++) {
            float p = axis == 0 ? shot.pos.x : shot.pos.y;
            float v = axis == 0 ? shot.vel.x : shot.vel.y;
            float low = axis == 0 ? view.x : view.y;
            float high = low + (axis == 0 ? view.width : view.height);
            if (Math.abs(v) < .0001f) {
                if (p < low || p > high) return -1f;
            } else {
                float a = (low - p) / v, z = (high - p) / v;
                enter = Math.max(enter, Math.min(a, z));
                exit = Math.min(exit, Math.max(a, z));
            }
        }
        return exit >= enter ? enter : -1f;
    }

    /** Draws just the body, facing {@code aim} degrees, at {@code pos} (the opening story's pictures). */
    public void drawPortrait(SpriteBatch b, Draw d, float aim) {
        aimAngle = aim;
        drawStyledBody(b, d);
    }

    /** How far the camera pulls back for this boss (1 = normal; the giant Kaiju wants room to see it all). */
    public float viewZoom() {
        return 1f;
    }

    /** Small flyers pass over props, so their bodies must also be drawn above floor objects.
     * Bosses keep their own scenery/depth rules; burrowers can opt out independently of navigation.
     */
    public boolean drawsAboveFurniture() {
        return flying && !boss;
    }

    /** Draws the usual round shadow under it (not for something standing far behind the arena). */
    protected boolean castsShadow() {
        return true;
    }

    /** Name on the boss health bar; null for regular enemies. */
    public String bossName() {
        return null;
    }

    /** Its kind in the Flufficon (save/Flufficon.ENEMIES): the class name, unless one class makes several kinds. */
    public String dexId() {
        return getClass().getSimpleName();
    }

    /** Bosses below half health: the boss bar turns red. */
    public boolean isEnraged() {
        return false;
    }

    /**
     * A big body that stands in the way like a wall (the Walking Building's facade): the player can't walk
     * into it - and gets pushed back as it comes on (GameWorld.pushPlayerOutOfBlockers); null for the rest.
     */
    public Rectangle blocker() {
        return null;
    }

    /** True if a bullet at (x, y) is inside its body even away from its round hitbox (a building's facade). */
    public boolean bodyContains(float x, float y) {
        return false;
    }

    /** How full the boss bar is (the Blue Blob: all its blobs together). */
    public float bossBarFraction() {
        return Math.max(0f, hp / maxHp);
    }

    /**
     * A golden bar laid over the boss bar, lost first (like the hero's golden hearts over the red ones):
     * how much of it is left, 0 for none. Grandfluff's first life shows this way.
     */
    public float bossBarGold() {
        return 0f;
    }

    /** What one boss fight is, for its introduction card: itself (the Blue Blob's split-off blobs share one). */
    public Object bossFight() {
        return this;
    }

    /** Walks around cover or a pit; behind cover, heads for the nearest clear shot instead. */
    protected boolean flank(float delta, GameWorld world, float moveSpeed) {
        float clearance = radius * 0.8f;
        repathTimer -= delta;
        if (hasDetour && (pos.dst2(detour) < 0.05f * 0.05f
                || !world.walkable(pos.x, pos.y, detour.x, detour.y, clearance))) {
            hasDetour = false;
            repathTimer = 0f;
        }
        if (!hasDetour) {
            if (canSeePlayer && world.walkable(pos.x, pos.y, targetX(world), targetY(world), clearance)) return false;
            if (repathTimer <= 0f) {
                repathTimer = 0.3f;
                hasDetour = canSeePlayer ? world.findWalkPoint(pos, radius, targetX(world), targetY(world), detour)
                        : world.findSightPoint(pos, radius, 1f, detour);
            }
        }
        if (!hasDetour) {
            return false;
        }
        tmp.set(detour).sub(pos);
        float len = tmp.len();
        if (len > 0.001f) {
            tmp.scl(Math.min(len, moveSpeed * 1.15f * delta) / len);
            pos.add(tmp);
            walkTime += delta;
        }
        return true;
    }

    protected Bullet shoot(GameWorld world, float angle, float bulletSpeed) {
        return world.spawnEnemyBullet(pos.x + MathUtils.cosDeg(angle) * radius,
                pos.y + MathUtils.sinDeg(angle) * radius, angle, bulletSpeed);
    }

    /** Boss hits lift the original colours; regular enemies keep their white flash. */
    protected Color c(Color base) {
        if (flash > 0) {
            if (!boss) return Color.WHITE;
            tintIndex = (tintIndex + 1) % tints.length;
            Color t = tints[tintIndex].set(base);
            t.r += (1f - t.r) * 0.25f;
            t.g += (1f - t.g) * 0.25f;
            t.b += (1f - t.b) * 0.25f;
            return t;
        }
        if (chill <= 0 && frozen <= 0 && burning <= 0 && poisoned <= 0) {
            return base;
        }
        tintIndex = (tintIndex + 1) % tints.length;
        Color t = tints[tintIndex].set(base);
        if (frozen > 0) return t.lerp(ICE, 0.65f);
        if (burning > 0) return t.lerp(BURN_TINT, 0.35f);
        if (poisoned > 0) return t.lerp(POISON_TINT, 0.35f);
        return t.lerp(CHILL, 0.5f);
    }

    protected boolean facingRight() {
        return MathUtils.cosDeg(aimAngle) >= 0;
    }

    protected void drawEyes(SpriteBatch b, Draw d, float cx, float cy, float spacing, float size) {
        float face = facingRight() ? 1 : -1;
        float lookX = MathUtils.cosDeg(aimAngle) * size * 0.35f;
        float lookY = MathUtils.sinDeg(aimAngle) * size * 0.35f;
        for (int i = -1; i <= 1; i += 2) {
            float ex = cx + i * spacing + face * spacing * 0.5f;
            // Inset eyes share the first authored kin's compact, readable expression.
            d.rect(b, ex - size, cy - size, size * 2, size * 2, Draw.OUTLINE_COLOR);
            d.rect(b, ex - size * 0.72f, cy - size * 0.72f, size * 1.44f, size * 1.52f, c(EYE_WHITE));
            d.rect(b, ex + lookX - size * 0.35f, cy + lookY - size * 0.52f,
                    size * 0.7f, size * 1.04f, PUPIL);
        }
    }

    protected void drawFeet(SpriteBatch b, Draw d, float cx, float bottom, float spread) {
        float step = MathUtils.sin(walkTime * 14f) * 0.02f;
        d.rect(b, cx - spread - 0.04f, bottom - 0.03f + step, 0.08f, 0.05f, FEET);
        d.rect(b, cx + spread - 0.04f, bottom - 0.03f - step, 0.08f, 0.05f, FEET);
    }

    public final void draw(SpriteBatch b, Draw d) {
        if (!alive) {
            drawDying(b, d);
            return;
        }
        if (isSpawning()) {
            float k = spawnTimer / SPAWN_TIME;
            d.ellipse(b, pos.x, feetY(), radius * 1.6f, radius * 0.6f, SUMMON, 0.25f + 0.25f * (1 - k));
            d.ring(b, pos.x, pos.y, radius * (0.5f + 2.5f * k), SUMMON, 1f - k);
            return;
        }
        if (castsShadow()) {
            d.ellipse(b, pos.x, feetY(), radius * 1.1f, radius * 0.35f, Color.BLACK, 0.35f);
        }
        drawStyledBody(b, d);
        drawAilments(b, d);
        if (dazed) {
            float top = pos.y + radius + 0.18f;
            for (int i = 0; i < 3; i++) {
                float a = dazeClock * 360f + i * 120f;
                d.circle(b, pos.x + MathUtils.cosDeg(a) * radius * 0.8f, top + MathUtils.sinDeg(a) * 0.05f, 0.03f, DAZE);
            }
        }
    }

    /** A block of ice round a frozen enemy, flames on a burning one, bubbles off one eaten by acid. */
    private void drawAilments(SpriteBatch b, Draw d) {
        float size = Math.min(radius, 0.45f);
        if (frozen > 0) {
            float w = size * 2.6f;
            float h = size * 3.2f;
            // about to thaw: the ice rattles and cracks
            float jx = frozen < THAW_WARN ? MathUtils.sin(walkTime * 60f + frozen * 90f) * 0.02f : 0f;
            d.rect(b, pos.x - w / 2f + jx, feetY() - 0.02f, w, h, ICE, 0.4f);
            d.rect(b, pos.x - w / 2f + 0.03f + jx, feetY() + h * 0.5f, 0.03f, h * 0.4f, Color.WHITE, 0.6f);
            if (frozen < THAW_WARN) {
                d.line(b, pos.x + jx, feetY() + h * 0.7f, h * 0.35f, 0.012f, -60f, Color.WHITE, 0.85f);
                d.line(b, pos.x + jx, feetY() + h * 0.7f, h * 0.25f, 0.012f, 210f, Color.WHITE, 0.85f);
            }
        } else if (frost > 0.01f) { // ice creeping up from its feet
            float w = size * 2.6f;
            float h = size * 3.2f * frost;
            d.rect(b, pos.x - w / 2f, feetY() - 0.02f, w, h, ICE, 0.35f);
            d.rect(b, pos.x - w / 2f, feetY() - 0.02f + h - 0.02f, w, 0.02f, Color.WHITE, 0.6f);
        }
        if (burning > 0) {
            for (int i = 0; i < 3; i++) {
                float fx = pos.x + (i - 1) * size * 0.7f;
                float fy = pos.y + size * 0.3f + (i % 2) * size * 0.4f;
                d.burningFlame(b, fx, fy, 0.04f, 1f, walkTime * 9f + deathTime + i * 2.1f + burning * 11f);
            }
        }
        if (poisoned > 0) {
            for (int i = 0; i < 3; i++) {
                float t = (poisoned * 1.3f + i / 3f) % 1f;
                d.circle(b, pos.x + (i - 1) * size * 0.6f, pos.y + size * (1f - t) * 1.5f, 0.02f + 0.02f * (1f - t),
                        ACID_BUBBLE, 0.8f * t);
            }
        }
    }

    private void drawStyledBody(SpriteBatch b, Draw d) {
        // These authored bodies already carry their own soft shading and outline.
        if (this instanceof BulletKin || this instanceof ShotgunKin || this instanceof Bulletmancer || this instanceof Rat
                || this instanceof FluffyKing || this instanceof Grandfluff || this instanceof ShadowKing
                || this instanceof BedHeavy || (this instanceof BedCritter && d.cast.contains(dexId()))
                || d.cast.contains(getClass().getSimpleName())) {
            drawBody(b, d);
            return;
        }
        d.actors.begin(b, pos.x, pos.y, radius, getClass().getSimpleName());
        try {
            drawBody(b, d);
        } finally {
            d.actors.end(b, flash > 0);
        }
    }

    protected abstract void drawBody(SpriteBatch b, Draw d);
}
