package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.trush.game.enemy.Enemy.AttackWarning;
import com.trush.game.objects.Bullet;
import com.trush.game.player.Hero;
import com.trush.game.player.Player;
import com.trush.game.world.Arena;
import com.trush.game.world.GameWorld;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * Headless projectile simulation, including wall rebounds and the real hard-mode clock.
 * These tests encode the Enter the Gungeon contract the floor is tuned to: every attack has a
 * comfortable walking route (a street, not a seam), and every volley can be crossed by one
 * dodge roll even where walking cannot - the Cannonbalrog walls.
 */
class BedBossFairnessTest {
    /** Escapes must be comfortable, not lucky: this much clearance rides along with the hitbox. */
    private static final float ESCAPE_MARGIN = .10f;

    @Test
    void attacksHoldForTheDyingTailInSimulationButNeverPastTheCap() {
        for (Boss kind : Boss.values()) {
            if (!kind.personalNightmare()) continue;
            // Hard + enraged fixture; its bullets never fly or expire, so only the cap frees the
            // next attack - which is exactly what it must do, at about the trash can's pause.
            Fixture f = new Fixture(kind, true, true, new Vector2(6f, 2.3f));
            float cap = 0f;
            int lastOpeningVolley = -1, nextVolley = -1, volleys = 0, openingShots = 0;
            for (int frame = 0; frame < 600 && nextVolley < 0; frame++) {
                int before = f.shots.size;
                f.boss.behave(1f / 60f, f.world);
                if (f.shots.size > before) volleys++;
                if (volleys == BedBoss.beatsInAttack(kind, 0) && lastOpeningVolley < 0) {
                    cap = f.boss.tailHold() / GameWorld.bossPace(true);
                    lastOpeningVolley = frame;
                    openingShots = f.shots.size;
                    for (Bullet shot : f.shots) shot.life = 10f;
                }
                else if (lastOpeningVolley >= 0 && f.shots.size > before) nextVolley = frame;
            }
            assertTrue(lastOpeningVolley >= 0, kind + " never fired its opening attack");
            assertTrue(nextVolley > lastOpeningVolley, kind + " never followed up");
            float gap = (nextVolley - lastOpeningVolley) / 60f;
            assertTrue(gap > cap, kind + " ignored a still-live front: " + gap);
            assertTrue(gap <= cap + 1.05f, kind + " held the next attack past the cap: " + gap);
            int lingering = 0;
            for (int i = 0; i < openingShots; i++) if (f.shots.get(i).alive) lingering++;
            assertTrue(lingering <= 40, kind + " carried a full front into the next attack: " + lingering);
            for (Bullet shot : f.shots) shot.alive = false;
            int before = f.shots.size;
            for (int frame = 0; frame < 150; frame++) f.boss.behave(1f / 60f, f.world);
            assertTrue(f.shots.size > before, kind + " did not resume after the bullets cleared");
        }
    }

    @Test
    void nextWindupCanOverlapButTheNextVolleyWaitsForTheOldFrontToClear() {
        Fixture f = new Fixture(Boss.BED_MONSTER, false, false, new Vector2(6f, 2.3f));
        int volleys = 0;
        int openingBeats = BedBoss.beatsInAttack(Boss.BED_MONSTER, 0);
        for (int frame = 0; frame < 600 && volleys < openingBeats; frame++) {
            int before = f.shots.size;
            f.boss.behave(1f / 120f, f.world);
            if (f.shots.size > before) volleys++;
        }
        assertEquals(openingBeats, volleys);
        int oldCount = f.shots.size;
        for (Bullet shot : f.shots) shot.life = 1f;
        float elapsed = 0f;
        while (f.shots.size == oldCount && elapsed < 2f) {
            for (Bullet shot : f.shots) if (shot.alive) shot.update(1f / 120f);
            f.boss.behave(1f / 120f, f.world);
            elapsed += 1f / 120f;
        }
        assertTrue(f.shots.size > oldCount);
        assertTrue(elapsed <= 1.4f, "an extra wind-up was added after the tails expired: " + elapsed);
        int lingering = 0;
        for (int i = 0; i < oldCount; i++) if (f.shots.get(i).alive) lingering++;
        assertTrue(lingering <= 40,
                "the next attack released through a still-full previous front: " + lingering);
    }

    @Test
    void generalsClockAlternatesSpokesAndGapsWithoutFollowingTheHero() {
        Fixture f = new Fixture(Boss.WIND_UP_GENERAL, true, true, new Vector2(6f, 2.3f));
        int volleys = 0, matched = 0;
        float[] first = null;
        for (int frame = 0; frame < 6000 && volleys < 30 && matched < 3; frame++) {
            for (Bullet shot : f.shots) shot.alive = false;
            int before = f.shots.size;
            f.boss.behave(1f / 60f, f.world);
            if (f.shots.size == before) continue;
            volleys++;
            if (f.shots.size - before != 14) continue;
            float[] headings = new float[f.shots.size - before];
            for (int i = 0; i < headings.length; i++)
                headings[i] = f.shots.get(before + i).vel.angleDeg();
            Arrays.sort(headings);
            for (int i = 0; i < headings.length; i++) {
                float gap = (headings[(i + 1) % headings.length] - headings[i] + 360f) % 360f;
                assertEquals(360f / headings.length, gap, .05f);
            }
            if (first == null) {
                first = headings;
            } else {
                assertEquals(first.length, headings.length, "the clock's bullet count changed between rings");
                float pitch = 360f / first.length;
                float shift = (headings[0] - first[0] + pitch) % pitch;
                float nearest = Math.min(shift, pitch - shift);
                assertEquals(matched % 2 == 0 ? pitch / 2f : 0f, nearest, .05f);
                matched++;
            }
            f.hero.set(matched % 2 == 0 ? 3f : 9f, 4f);
        }
        assertEquals(3, matched, "the clock's three follow-up rings must complete their cadence");
    }

    @Test
    void bodyVolleysHaveTheirOwnShapesWithoutTheSharedFastOpener() {
        for (Boss kind : Boss.values()) {
            if (!kind.personalNightmare()) continue;
            Fixture f = new Fixture(kind, true, true, new Vector2(6f, 2.3f));
            Array<AttackWarning> warnings = new Array<>();
            int volleys = 0;
            int beatCount = beatsInCycle(kind);
            for (int frame = 0; frame < 4000 && volleys < beatCount; frame++) {
                f.boss.behave(1f / 120f, f.world);
                if (f.shots.isEmpty()) continue;
                if (volleys >= BedBoss.beatsInAttack(kind, 0)) {
                    assertTrue(f.shots.size <= 24, kind + " crowded a body volley");
                    f.boss.collectAttackWarnings(warnings);
                    if (warnings.isEmpty()) {
                        for (Bullet shot : f.shots) {
                            // Aimed spikes may chase, but nothing generic launches faster
                            // than the ninja's marked needle.
                            assertTrue(shot.vel.len() < 7f * f.world.getDifficulty(),
                                    kind + " fired a generic fast opener");
                            // Off-body spawns must either be marked, or hold themselves
                            // nearly still at first (bloom rings telegraph by creeping).
                            assertTrue(shot.pos.dst(f.boss.pos) <= 1.6f || shot.vel.len() < .5f,
                                    kind + " fired a remote volley without a marked lane (volley " + volleys + ")");
                        }
                    } else {
                        // Marked remote entries: chevrons announced them during the wind-up.
                        warnings.clear();
                    }
                }
                volleys++;
                for (Bullet shot : f.shots) shot.alive = false;
                f.shots.clear();
            }
            assertEquals(beatCount, volleys, kind.title);
        }
    }

    @Test
    void theNinjasMarkedCutDealsStandardDamageAndCanBeWalkedOutOf() {
        Arena previous = Arena.now;
        Arena.now = new Arena(Arena.BOSS_COLS, Arena.BOSS_ROWS);
        try {
            for (boolean move : new boolean[]{false, true}) {
                Fixture f = new Fixture(Boss.SOCK_NINJA, false, false, new Vector2(6f, 2.3f));
                when(f.world.walkable(anyFloat(), anyFloat(), anyFloat(), anyFloat(), anyFloat())).thenReturn(true);
                int[] hits = {0};
                doAnswer(call -> {
                    hits[0]++;
                    return null;
                }).when(f.world).hurtPlayer();
                Array<AttackWarning> warnings = new Array<>();
                float dt = 1f / 120f;
                for (int frame = 0; frame < 360 && warnings.isEmpty(); frame++) {
                    f.boss.behave(dt, f.world);
                    f.boss.collectAttackWarnings(warnings);
                }
                assertEquals(1, warnings.size);
                AttackWarning cut = warnings.first();
                assertTrue(cut.halfWidth() > .5f);
                Vector2 sidestep = new Vector2().set(1f, 0f).setAngleDeg(cut.heading() + 90f).scl(2.4f * dt);
                for (int frame = 0; frame < 240 && f.shots.isEmpty(); frame++) {
                    if (move && frame * dt >= .20f) f.hero.add(sidestep);
                    f.boss.behave(dt, f.world);
                }
                assertTrue(!f.shots.isEmpty(), "the boss must follow through after the cut");
                assertEquals(!move, hits[0] > 0);
            }
        } finally {
            Arena.now = previous;
        }
    }

    @Test
    void specialAttacksLeaveAComfortableWalkingRouteIncludingTheGeneralsRicochets() {
        Arena previous = Arena.now;
        try {
            Arena.now = new Arena(Arena.BOSS_COLS, Arena.BOSS_ROWS);
            for (Boss kind : Boss.values()) {
                if (!kind.personalNightmare()) continue;
                for (int mode = 0; mode < 8; mode++) {
                    boolean hard = (mode & 1) != 0;
                    boolean enraged = (mode & 2) != 0;
                    int nightmare = mode / 2 - 1;
                    for (boolean alternate : new boolean[]{false, true}) {
                        if (nightmare > 0 && alternate) continue;
                        for (Vector2 start : new Vector2[]{new Vector2(6f, 2.3f),
                                new Vector2(1f, 1f), new Vector2(11.8f, 6.5f)}) {
                            boolean escaped = false;
                            for (int direction = -1; direction < 32 && !escaped; direction++) {
                                for (float walkTime : new float[]{.35f, .7f, 1.2f, 2f, 15f}) {
                                    if (survives(kind, hard, enraged, alternate, nightmare, start, direction, walkTime,
                                            Player.HITBOX_RADIUS + ESCAPE_MARGIN)) {
                                        escaped = true;
                                        break;
                                    }
                                }
                            }
                            assertTrue(escaped, kind + " hard=" + hard + " enraged=" + enraged
                                    + " nightmare=" + nightmare + " alternate=" + alternate + " at " + start);
                        }
                    }
                }
            }
        } finally {
            Arena.now = previous;
        }
    }

    /** The Cannonbalrog contract: wherever walking cannot get through, one dodge roll can.
     * Every volley of the opening attacks must be crossable by rolling - invulnerable for the
     * first 0.32 s of the roll, travelling at the player's real roll speed, chained rolls
     * allowed at the real cooldown. */
    @Test
    void everyVolleyCanBeCrossedByOneDodgeRoll() {
        Arena previous = Arena.now;
        try {
            Arena.now = new Arena(Arena.BOSS_COLS, Arena.BOSS_ROWS);
            for (Boss kind : Boss.values()) {
                if (!kind.personalNightmare()) continue;
                for (boolean hard : new boolean[]{false, true}) {
                    for (Vector2 start : new Vector2[]{new Vector2(6f, 2.3f),
                            new Vector2(1f, 1f), new Vector2(11.8f, 6.5f)}) {
                        Fixture f = new Fixture(kind, hard, false, start);
                        float dt = 1f / 120f, pace = GameWorld.bossPace(hard);
                        for (int volleys = 0; volleys < 9; ) {
                            int before = f.shots.size;
                            f.boss.behave(dt * pace, f.world);
                            if (f.shots.size == before) continue;
                            volleys++;
                            Array<Bullet> volley = new Array<>();
                            for (int i = before; i < f.shots.size; i++) {
                                Bullet shot = f.shots.get(i);
                                Bullet copy = new Bullet(false, shot.pos.x, shot.pos.y,
                                        shot.vel.angleDeg(), shot.vel.len(), shot.radius, 1f, Color.WHITE);
                                copy.accel = shot.accel;
                                copy.maxSpeed = shot.maxSpeed;
                                copy.curve = shot.curve;
                                copy.bounces = shot.bounces;
                                float scale = hard ? 1f : .85f;
                                copy.vel.scl(scale);
                                copy.accel *= scale;
                                copy.maxSpeed *= scale;
                                volley.add(copy);
                            }
                            assertTrue(rollSurvives(volley, start, dt),
                                    kind + " volley " + volleys + " cannot be crossed by one roll");
                        }
                    }
                }
            }
        } finally {
            Arena.now = previous;
        }
    }

    @Test
    void grandadCanRollThroughTheGeneralsGoldStarFronts() {
        Arena previous = Arena.now;
        Arena.now = new Arena(Arena.BOSS_COLS, Arena.BOSS_ROWS);
        Player grandad = new Player(null, Hero.GRANDAD, false);
        try {
            for (boolean hard : new boolean[]{false, true}) {
                for (boolean enraged : new boolean[]{false, true}) {
                    Fixture f = new Fixture(Boss.WIND_UP_GENERAL, hard, enraged, new Vector2(6f, 2.3f));
                    for (int move = 0; move < BedBoss.attacksInCycle(Boss.WIND_UP_GENERAL); move++) {
                        for (int beat = 0; beat < BedBoss.beatsInAttack(Boss.WIND_UP_GENERAL, move); beat++) {
                            f.shots.clear();
                            for (int tick = 0; f.shots.isEmpty() && tick < 600; tick++) {
                                f.boss.behave(GameWorld.bossPace(hard) / 120f, f.world);
                            }
                            assertTrue(f.shots.notEmpty());
                            if (move == 0 || move == 2 || move == 4) {
                                assertTrue(crossesStarFront(f, grandad, hard),
                                        "move " + move + " beat " + beat + " hard=" + hard + " enraged=" + enraged);
                            }
                            for (Bullet shot : f.shots) shot.alive = false;
                        }
                    }
                }
            }
        } finally {
            Arena.now = previous;
        }
    }

    private record Flight(float radius, Array<Vector2> path) {}

    private boolean crossesStarFront(Fixture f, Player grandad, boolean hard) {
        final float dt = 1f / 120f;
        final int arrival = 72;
        Array<Flight> flights = new Array<>();
        Vector2 start = null;
        for (Bullet shot : f.shots) {
            float scale = hard ? 1f : .85f;
            shot.vel.scl(scale);
            shot.accel *= scale;
            shot.maxSpeed *= scale;
            Array<Vector2> path = new Array<>();
            path.add(shot.pos.cpy());
            while (shot.alive) {
                shot.update(dt);
                reboundOrDie(shot);
                if (shot.alive) path.add(shot.pos.cpy());
            }
            flights.add(new Flight(shot.radius * .8f, path));
            if (shot.shape != Bullet.Shape.STAR || path.size <= arrival) continue;
            Vector2 point = path.get(arrival);
            if (Arena.now.contains(point.x, point.y, .25f)
                    && (start == null || point.dst2(f.hero) < start.dst2(f.hero))) start = point;
        }
        // Standing here takes a direct star hit at 600 ms. Try one short roll
        // towards the formation; keep checking its exposed landing and all ricochets.
        if (start == null) return false;
        Vector2 toward = f.boss.pos.cpy().sub(start).nor();
        for (int angle = -60; angle <= 60; angle += 20) {
            Vector2 direction = toward.cpy().rotateDeg(angle);
            for (int delay = 22; delay < arrival; delay += 3) {
                if (clearsWithOneRoll(flights, grandad, f.boss, start, direction, delay, dt)) return true;
            }
        }
        return false;
    }

    private boolean clearsWithOneRoll(Array<Flight> flights, Player grandad, BedBoss boss, Vector2 start,
                                      Vector2 direction, int delay, float dt) {
        Vector2 hero = new Vector2();
        for (Flight flight : flights) {
            for (int frame = 1; frame < flight.path.size; frame++) {
                float elapsed = (frame - delay) * dt;
                hero.set(start).mulAdd(direction, grandad.rollDistance(null, elapsed));
                if (!Arena.now.contains(hero.x, hero.y, .18f)
                        || hero.dst(boss.pos) < boss.radius + Player.HITBOX_RADIUS) return false;
                if (elapsed >= 0f && elapsed < Player.ROLL_INVULNERABLE_TIME) continue;
                if (Intersector.distanceSegmentPoint(flight.path.get(frame - 1), flight.path.get(frame), hero)
                        < Player.HITBOX_RADIUS + flight.radius) return false;
            }
        }
        return true;
    }

    /** Rolls in every direction; one survivor is enough - the player picks her moment. */
    private boolean rollSurvives(Array<Bullet> volley, Vector2 start, float dt) {
        for (int direction = 0; direction < 16; direction++)
            if (rollAttempt(volley, start, direction * 22.5f, dt)) return true;
        return false;
    }

    private boolean rollAttempt(Array<Bullet> volley, Vector2 start, float heading, float dt) {
        final float rollTime = .42f, invulnerableTime = .32f, rollSpeed = 5.2f, cooldown = .18f;
        Vector2 hero = new Vector2(start);
        Vector2 dir = new Vector2(MathUtils.cosDeg(heading), MathUtils.sinDeg(heading));
        boolean rolling = false, cooling = false, invulnerable = false;
        float rollTimer = 0f, coolTimer = 0f;
        for (int frame = 0; frame < 1800; frame++) {
            if (!rolling && !cooling) {
                // Roll at the last readable moment: the nearest closing shot is half a second out.
                float nearest = Float.MAX_VALUE;
                for (Bullet shot : volley) {
                    if (!shot.alive) continue;
                    Vector2 toHero = new Vector2(hero).sub(shot.pos);
                    if (toHero.dot(shot.vel) > 0f)
                        nearest = Math.min(nearest, toHero.len() / Math.max(shot.vel.len(), 1f));
                }
                if (nearest < .5f) {
                    rolling = true;
                    rollTimer = 0f;
                }
            }
            if (rolling) {
                rollTimer += dt;
                hero.add(dir.x * rollSpeed * dt, dir.y * rollSpeed * dt);
                Arena.now.clamp(hero, .2f);
                invulnerable = rollTimer <= invulnerableTime;
                if (rollTimer >= rollTime) {
                    rolling = false;
                    cooling = true;
                    coolTimer = 0f;
                    invulnerable = false;
                }
            } else if (cooling) {
                coolTimer += dt;
                if (coolTimer >= cooldown) cooling = false;
            }
            boolean live = false;
            for (Bullet shot : volley) {
                if (!shot.alive) continue;
                shot.update(dt);
                reboundOrDie(shot);
                if (!shot.alive) continue;
                live = true;
                if (!invulnerable && Intersector.distanceSegmentPoint(shot.prev, shot.pos, hero)
                        < Player.HITBOX_RADIUS + shot.radius * .8f) return false;
            }
            if (!live) return true;
        }
        return false;
    }

    private boolean survives(Boss kind, boolean hard, boolean enraged, boolean alternate, int nightmare,
                             Vector2 start, int direction, float walkTime, float hitbox) {
        Fixture f = new Fixture(kind, hard, enraged, start);
        float dt = 1f / 120f, pace = GameWorld.bossPace(hard);
        if (alternate) {
            int volleys = 0;
            for (int frame = 0; frame < 4000 && volleys < beatsInCycle(kind); frame++) {
                for (Bullet shot : f.shots) shot.alive = false;
                int before = f.shots.size;
                f.boss.behave(dt * pace, f.world);
                if (f.shots.size > before) volleys++;
            }
            for (Bullet shot : f.shots) shot.alive = false;
            f.shots.clear();
        }
        int beats = 0;
        if (nightmare > 0) f.boss.hp = f.boss.maxHp * (nightmare == 1 ? .3f : .15f);
        int openingBeats = BedBoss.beatsInAttack(kind, nightmare > 0 ? -1 : 0);
        float firstShot = -1f;
        for (int frame = 0; frame < 1800; frame++) {
            float time = frame * dt;
            int before = f.shots.size;
            // Stop at the end of this attack, but keep simulating all of its tails.
            if (beats < openingBeats) f.boss.behave(dt * pace, f.world);
            if (f.shots.size > before) {
                beats++;
                if (firstShot < 0f) firstShot = time;
                for (int i = before; i < f.shots.size; i++) {
                    Bullet shot = f.shots.get(i);
                    float speed = (hard ? 1f : .85f);
                    shot.vel.scl(speed);
                    shot.accel *= speed;
                    shot.maxSpeed *= speed;
                }
            }
            if (direction >= 0 && firstShot >= 0f && time >= firstShot + .18f && time < firstShot + .18f + walkTime) {
                f.hero.add(MathUtils.cosDeg(direction * 11.25f) * 2.4f * dt,
                        MathUtils.sinDeg(direction * 11.25f) * 2.4f * dt);
                Arena.now.clamp(f.hero, .2f);
            }
            if (f.hero.dst(f.boss.pos) < f.boss.radius * .8f + hitbox) return false;
            boolean live = false;
            for (Bullet shot : f.shots) {
                if (!shot.alive) continue;
                shot.update(dt);
                reboundOrDie(shot);
                shot.advanceFlight(f.world, dt);
                if (!shot.alive) continue;
                live = true;
                if (Intersector.distanceSegmentPoint(shot.prev, shot.pos, f.hero)
                        < hitbox + shot.radius * .8f) return false;
            }
            if (beats == openingBeats && !live) return true;
        }
        return false;
    }

    private static int beatsInCycle(Boss kind) {
        int beats = 0;
        for (int attack = 0; attack < BedBoss.attacksInCycle(kind); attack++) {
            beats += BedBoss.beatsInAttack(kind, attack);
        }
        return beats;
    }

    static void reboundOrDie(Bullet shot) {
        Arena a = Arena.now;
        float edge = shot.radius * 1.3f * .7f; // styled size used by scenery collision
        boolean x = shot.pos.x < a.left + edge || shot.pos.x > a.right - edge;
        boolean y = shot.pos.y < a.bottom + edge || shot.pos.y > a.top - edge;
        if (!x && !y) return;
        if (shot.bounces == 0) {
            shot.alive = false;
            return;
        }
        if (x) shot.vel.x = -shot.vel.x;
        if (y) shot.vel.y = -shot.vel.y;
        shot.pos.set(shot.prev);
        shot.onBounce();
    }

    private static class Fixture {
        final Array<Bullet> shots = new Array<>();
        final Vector2 hero;
        final GameWorld world = mock(GameWorld.class,
                withSettings().mockMaker(MockMakers.SUBCLASS).stubOnly().defaultAnswer(RETURNS_DEEP_STUBS));
        final Player player = mock(Player.class, withSettings().mockMaker(MockMakers.SUBCLASS).stubOnly());
        final BedBoss boss;

        Fixture(Boss kind, boolean hard, boolean enraged, Vector2 start) {
            hero = new Vector2(start);
            when(world.isHard()).thenReturn(hard);
            // Match the deepest Under the Bed boss room: 1.2 normal, +0.2 hard. The inflated
            // hitbox and the reaction delay are the test's conservatism, not a faster world.
            when(world.getDifficulty()).thenReturn(hard ? 1.4f : 1.2f);
            when(world.getPlayer()).thenReturn(player);
            when(player.centerX()).thenAnswer(call -> hero.x);
            when(player.hitboxY()).thenAnswer(call -> hero.y);
            when(player.getVelocity()).thenReturn(new Vector2());
            doAnswer(call -> {
                Bullet shot = new Bullet(false, call.getArgument(0), call.getArgument(1),
                        call.getArgument(2), call.getArgument(3), .065f, 1f, Color.WHITE);
                shot.life = 10f;
                shots.add(shot);
                return shot;
            }).when(world).spawnEnemyBullet(anyFloat(), anyFloat(), anyFloat(), anyFloat());
            boss = new BedBoss(6f, 5f, kind);
            if (enraged) boss.hp = boss.maxHp * .4f;
        }
    }
}
