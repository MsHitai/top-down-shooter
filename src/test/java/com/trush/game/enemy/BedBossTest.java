package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.trush.game.objects.Bullet;
import com.trush.game.gfx.Draw;
import com.trush.game.player.Player;
import com.trush.game.world.Arena;
import com.trush.game.world.GameWorld;
import com.trush.game.world.Stage;
import java.util.Arrays;
import java.util.HashSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

class BedBossTest {
    @Test
    void regentStarsLeaveRoomOnBothSidesForBothVolleys() {
        BedBoss regent = new BedBoss(6f, 5f, Boss.LINT_REGENT);
        BedPattern pattern = new BedPattern(Color.WHITE, Color.WHITE);
        for (int move : new int[]{1, 2}) {
            assertEquals(2, BedBoss.beatsInAttack(Boss.LINT_REGENT, move));
            for (int beat = 0; beat < 2; beat++) {
                shots.clear();
                pattern.fire(world, regent, Boss.LINT_REGENT, move, beat, 180f);
                assertEquals(7, shots.size);
                Bullet star = move == 1 ? shots.peek() : shots.first();
                assertEquals(Bullet.Shape.STAR, star.shape);
                int left = 0;
                for (Bullet shot : shots) {
                    if (shot == star) continue;
                    float angle = shot.vel.angleDeg() - star.vel.angleDeg();
                    if (angle < 0f) left++;
                    assertTrue(Math.abs(angle) >= (move == 1 ? 9.99f : 21.99f));
                    assertTrue(Math.abs(shot.curve) <= 12f);
                }
                assertEquals(3, left);
            }
        }
    }

    @Test
    void onlyRegentStarWindUpsGainExtraTimeBeforeDifficultyScaling() {
        for (int move : new int[]{1, 2}) {
            assertEquals(.83f, BedBoss.bodyWindUp(Boss.LINT_REGENT, move, false), .0001f);
            assertEquals(.74f, BedBoss.bodyWindUp(Boss.LINT_REGENT, move, true), .0001f);
        }
        assertEquals(.48f, BedBoss.bodyWindUp(Boss.LINT_REGENT, 3, false));
        assertEquals(.39f, BedBoss.bodyWindUp(Boss.BED_MONSTER, 2, true));
    }

    @Test
    void generalFiresTwoSpringShellRows() {
        assertEquals(2, BedBoss.beatsInAttack(Boss.WIND_UP_GENERAL, 3));
    }

    @Test
    void onlyGeneralAndMonsterShotsHaveReducedBaseSpeed() {
        for (Boss kind : Boss.values()) {
            float base = kind == Boss.WIND_UP_GENERAL || kind == Boss.BED_MONSTER ? .9f : 1f;
            assertEquals(base, BedBoss.shotSpeedScale(kind, Color.valueOf("8fd0ff")));
            assertEquals(kind == Boss.WIND_UP_GENERAL ? .81f : base,
                    BedBoss.shotSpeedScale(kind, Color.valueOf("f6ba48")), .00001f);
        }
    }

    @Test
    void onlyLargeGeneralAndMonsterShotsGetTheExtraReduction() {
        assertEquals(.048f, BedBoss.shotRadius(Boss.WIND_UP_GENERAL, .12f), .00001f);
        assertEquals(.0656f, BedBoss.shotRadius(Boss.WIND_UP_GENERAL, .082f), .00001f);
        assertEquals(.08f, BedBoss.shotRadius(Boss.BED_MONSTER, .16f));
        assertEquals(.085f, BedBoss.shotRadius(Boss.BED_MONSTER, .085f));
        assertEquals(.19f, BedBoss.shotRadius(Boss.DUST_BUNNY, .19f));
    }

    private final Array<Bullet> shots = new Array<>();
    private final Array<Bullet> pending = new Array<>();
    private Arena previous;
    private GameWorld world;

    @BeforeEach
    void arena() {
        previous = Arena.now;
        Arena.now = new Arena(Arena.BOSS_COLS, Arena.BOSS_ROWS);
        world = mock(GameWorld.class, withSettings().mockMaker(MockMakers.SUBCLASS).defaultAnswer(RETURNS_DEEP_STUBS));
        when(world.getDifficulty()).thenReturn(1f);
        when(world.getPlayer().centerX()).thenReturn(5.4f);
        when(world.getPlayer().hitboxY()).thenReturn(3.1f);
        doAnswer(call -> {
            Bullet shot = new Bullet(false, call.getArgument(0), call.getArgument(1), call.getArgument(2),
                    call.getArgument(3), 0.065f, 1f, Color.WHITE);
            shots.add(shot);
            pending.add(shot);
            return shot;
        }).when(world).spawnEnemyBullet(anyFloat(), anyFloat(), anyFloat(), anyFloat());
    }

    @AfterEach
    void restoreArena() {
        Arena.now = previous;
    }

    @Test
    void underTheBedBossesStayAtOrBelowSevenHundredHealth() {
        for (Boss boss : Boss.values()) {
            if (boss.stage == Stage.UNDER_BED) {
                assertTrue(new BedBoss(6f, 5f, boss).maxHp <= 700f, boss.title);
            }
        }
    }

    @Test
    void aBossAtTheWallReturnsTowardsTheMiddleBetweenAttacks() {
        when(world.walkable(anyFloat(), anyFloat(), anyFloat(), anyFloat(), anyFloat())).thenReturn(true);
        when(world.getPlayer().centerX()).thenReturn(Arena.now.right - .2f);
        when(world.getPlayer().hitboxY()).thenReturn(4f);
        BedBoss general = new BedBoss(Arena.now.right - 1.1f, 4f, Boss.WIND_UP_GENERAL);
        float distance = general.pos.dst(Arena.now.centerX, Arena.now.centerY);
        advance(general, 1);
        assertTrue(general.pos.dst(Arena.now.centerX, Arena.now.centerY) < distance - .5f,
                "the boss followed a camper towards the wall instead of keeping its fronts in the arena");
        assertTrue(Arena.now.contains(general.pos.x, general.pos.y, general.radius));
    }

    @Test
    void theGeneralBanksThroughOneWallThenTwo() {
        BedBoss general = new BedBoss(6f, 5f, Boss.WIND_UP_GENERAL);
        advance(general, 20);

        Bullet first = shots.get(1); // centre shell follows the committed bank
        assertEquals(1, first.bounces);
        assertEquals(1, first.playerDamage);
        assertEquals(5.715f * .9f, first.vel.len(), .01f);
        assertTrue(first.vel.x < 0f);
        checkBankReachesAim(first, Arena.now.left, 2f * Arena.now.left - 5.4f);

        Bullet secondPattern = shots.select(b -> b.bounces == 2).iterator().next();
        secondPattern = shots.get(shots.indexOf(secondPattern, true) + 1);
        assertEquals(2, secondPattern.bounces);
        assertEquals(1, secondPattern.playerDamage);
        assertTrue(secondPattern.vel.x > 0f);
        float image = 2f * Arena.now.right - (2f * Arena.now.left - 5.4f);
        checkBankReachesAim(secondPattern, Arena.now.right, image);
    }

    @Test
    void onlyTheOuterSpringShellsRicochetAndAllDealHalfAHeart() {
        BedBoss general = new BedBoss(6f, 5f, Boss.WIND_UP_GENERAL);
        BedPattern pattern = new BedPattern(Color.WHITE, Color.WHITE);
        pattern.fire(world, general, Boss.WIND_UP_GENERAL, 3, 0, 270f);

        assertEquals(9, shots.size);
        for (int i = 0; i < shots.size; i++) {
            Bullet shell = shots.get(i);
            assertEquals(Bullet.Shape.CARTRIDGE, shell.shape);
            assertEquals(i < 4 || i >= 5 ? 1 : 0, shell.bounces);
            assertEquals(1, shell.playerDamage);
            assertEquals(5.365f, shell.maxSpeed, .01f);
        }
    }

    @Test
    void drumrollStarsTurnBothWaysTogetherAndKeepTheirDoorOpen() {
        BedBoss general = new BedBoss(6f, 5f, Boss.WIND_UP_GENERAL);
        BedPattern pattern = new BedPattern(Color.WHITE, Color.WHITE);
        pattern.fire(world, general, Boss.WIND_UP_GENERAL, 4, 0, 180f);

        assertEquals(10, shots.size);
        float opening = shots.first().vel.angleDeg();
        for (int frame = 1; frame <= 64; frame++) {
            for (Bullet star : shots) star.update(1f / 120f);
            float turn = shots.first().vel.angleDeg() - opening;
            if (frame == 21) assertTrue(turn > 12f, "the volley never swung left");
            if (frame == 63) assertTrue(turn < -12f, "the volley never swung right");
            for (int i = 1; i < shots.size; i++) {
                float gap = shots.get(i).vel.angleDeg() - shots.get(i - 1).vel.angleDeg();
                assertEquals(i == 4 ? 24f : 12f, gap, .05f);
            }
        }
    }

    @Test
    void theGeneralsMarchingRanksJoinAndChargeBeforePeelingAwayAtTheWall() {
        when(world.getPlayer().centerX()).thenReturn(6f);
        when(world.getPlayer().hitboxY()).thenReturn(2.5f);
        BedBoss general = new BedBoss(6f, 5f, Boss.WIND_UP_GENERAL);
        for (int frame = 0; frame < 600; frame++) {
            shots.clear();
            step(general, 1f / 60f);
            if (shots.notEmpty() && shots.first().shape == Bullet.Shape.SQUARE) break;
        }
        assertEquals(12, shots.size);
        assertEquals(270f, shots.first().vel.angleDeg(), .01f);
        when(world.getPlayer().hitboxY()).thenReturn(1f);

        for (int rank = 0; rank < 3; rank++) {
            for (int file = 0; file < 4; file++) {
                Bullet soldier = shots.get(rank * 4 + file);
                assertEquals(6f + (file - 1.5f) * .24f, soldier.pos.x, .01f);
                assertEquals(5f + rank * .32f, soldier.pos.y, .01f);
                soldier.update(.12f / .81f);
            }
        }
        assertTrue(shots.get(11).pos.x - shots.get(8).pos.x > .78f, "the rear rank waited before widening");
        assertTrue(shots.get(8).pos.y - shots.first().pos.y < .62f, "the rear rank waited before catching up");
        float openingSpeed = -shots.first().vel.y;
        for (Bullet soldier : shots) soldier.update(.18f / .81f);
        assertTrue(shots.get(11).pos.x - shots.get(8).pos.x > 1f);
        assertTrue(shots.get(8).pos.y - shots.first().pos.y < .5f);
        assertTrue(-shots.first().vel.y > openingSpeed);
        assertTrue(-shots.get(8).vel.y > -shots.first().vel.y);

        for (Bullet soldier : shots) soldier.update(.17f / .81f);
        assertTrue(shots.first().pos.y > 4f, "the fold finished too far into the arena");
        for (Bullet soldier : shots) assertEquals(shots.first().pos.y, soldier.pos.y, .01f);
        float[] slots = new float[shots.size];
        for (int i = 0; i < shots.size; i++) slots[i] = shots.get(i).pos.x;
        Arrays.sort(slots);
        for (int i = 0; i < slots.length; i++) {
            assertEquals(6f + (i - 5.5f) * .18f, slots[i], .01f);
        }
        for (Bullet soldier : shots) {
            soldier.update((2.4f / (1.9f * 1.05f * 1.08f) - .495f) / .81f);
            assertTrue(-soldier.vel.y > 3.5f * .81f, "the joined ranks failed to accelerate");
            soldier.update(.025f / .81f);
        }

        boolean crossedHitbox = false;
        int firstImpact = -1;
        int lastImpact = -1;
        for (int frame = 0; frame < 120; frame++) {
            for (Bullet soldier : shots) {
                if (!soldier.alive) continue;
                soldier.update(1f / 60f / .81f);
                crossedHitbox |= soldier.pos.dst(6f, 2.5f) < Player.HITBOX_RADIUS + soldier.radius * soldier.hitScale;
                assertTrue(-soldier.vel.y > 1.9f);
                assertEquals(0f, soldier.vel.x, .01f);
                if (soldier.pos.y <= Arena.now.bottom) {
                    soldier.alive = false;
                    if (firstImpact < 0) firstImpact = frame;
                    lastImpact = frame;
                }
            }
        }
        assertTrue(crossedHitbox, "the row missed a player who stood still at the baited spot");
        assertTrue(lastImpact - firstImpact >= 7, "the wall swallowed the whole row together");
        for (Bullet soldier : shots) assertFalse(soldier.alive);

        float[] headings = {222f, 318f, 90f};
        int next = 0;
        for (int frame = 0; frame < 120 && next < headings.length; frame++) {
            shots.clear();
            step(general, 1f / 60f);
            if (shots.isEmpty()) continue;
            assertEquals(12, shots.size);
            for (Bullet soldier : shots) assertEquals(headings[next], soldier.vel.angleDeg(), .01f);
            next++;
        }
        assertEquals(headings.length, next);
    }

    private void checkBankReachesAim(Bullet shot, float wall, float image) {
        float wallY = shot.pos.y + (wall - shot.pos.x) * shot.vel.y / shot.vel.x;
        assertTrue(wallY > Arena.now.bottom && wallY < Arena.now.top);
        assertEquals(3.1f, shot.pos.y + (image - shot.pos.x) * shot.vel.y / shot.vel.x, 0.015f);
    }

    @Test
    void theHydrasDroppedLoopFiresAnEvenRingAtTheBoostedSpeed() {
        BedBoss hydra = new BedBoss(6f, 5f, Boss.YARN_HYDRA);
        BedPattern pattern = new BedPattern(Color.WHITE, Color.WHITE);

        pattern.fire(world, hydra, Boss.YARN_HYDRA, 2, 0, 270f);

        assertEquals(19, shots.size);
        float[] headings = new float[shots.size];
        for (int i = 0; i < shots.size; i++) {
            assertEquals(2.268f, shots.get(i).vel.len(), .01f);
            headings[i] = shots.get(i).vel.angleDeg();
        }
        Arrays.sort(headings);
        for (int i = 0; i < headings.length; i++) {
            float gap = (headings[(i + 1) % headings.length] - headings[i] + 360f) % 360f;
            assertEquals(360f / headings.length, gap, .05f);
        }
    }

    @Test
    void dustComesInFromPilesAndGoesOutFromTheBunny() {
        BedBoss bunny = new BedBoss(6f, 5f, Boss.DUST_BUNNY);
        advance(bunny, 2);

        Bullet inhale = shots.first();
        Vector2 toBunny = new Vector2(6f, 5f).sub(inhale.pos);
        assertTrue(toBunny.len() > 2f);
        assertTrue(toBunny.dot(inhale.vel) > 0f);
        assertTrue(inhale.accel > 0f);

        for (int frame = 0; frame < 18 * 60; frame++) {
            shots.clear();
            step(bunny, 1f / 60f);
            for (Bullet puff : shots) {
                if (puff.accel > 0 && puff.pos.epsilonEquals(bunny.pos, .01f)) {
                    // Some exhale from the new position heads to the player's side (piles
                    // sit all round the crescent, so not every puff points that way).
                    Vector2 towardPlayer = new Vector2(5.4f, 3.1f).sub(puff.pos);
                    if (towardPlayer.dot(puff.vel) > 0f) return;
                }
            }
        }
        fail("the bunny never exhaled from its new position");
    }

    @Test
    void dustBunnyRepeatsItsAttackCycleWithoutSummoning() {
        when(world.isHard()).thenReturn(true);
        BedBoss bunny = new BedBoss(6f, 5f, Boss.DUST_BUNNY);
        int cycleBeats = 0;
        for (int move = 0; move < BedBoss.attacksInCycle(Boss.DUST_BUNNY); move++) {
            cycleBeats += BedBoss.beatsInAttack(Boss.DUST_BUNNY, move);
        }
        int volleys = 0;
        for (int frame = 0; frame < 4000 && volleys <= cycleBeats * 2; frame++) {
            shots.clear();
            step(bunny, GameWorld.bossPace(true) / 60f);
            if (!shots.isEmpty()) volleys++;
        }
        assertEquals(cycleBeats * 2 + 1, volleys);
        verify(world, never()).spawnEnemy(any(Enemy.class));
    }

    @Test
    void inhaleNeverAppearsBesideAPlayerWaitingAtTheWall() {
        when(world.getPlayer().centerX()).thenReturn(11.8f);
        when(world.getPlayer().hitboxY()).thenReturn(6.5f);
        advance(new BedBoss(3f, 3f, Boss.DUST_BUNNY), 2);
        assertFalse(shots.isEmpty());
        for (Bullet puff : shots) {
            assertTrue(puff.pos.dst(11.8f, 6.5f) >= 2f,
                    "unmarked dust piles must give the player space to react");
        }
    }

    @Test
    void remoteAttacksWarnDuringTheExistingWindupEvenWithVisibleRoomEdges() {
        for (Boss kind : new Boss[]{Boss.DUST_BUNNY, Boss.BED_MONSTER, Boss.LINT_REGENT}) {
            for (boolean hard : new boolean[]{false, true}) {
                shots.clear();
                when(world.isHard()).thenReturn(hard);
                BedBoss boss = new BedBoss(6f, 5f, kind);
                Draw draw = mock(Draw.class, withSettings().mockMaker(MockMakers.SUBCLASS));
                Rectangle view = new Rectangle(Arena.now.left, Arena.now.bottom,
                        Arena.now.right - Arena.now.left, Arena.now.top - Arena.now.bottom);
                float warned = 0f;
                boolean seen = false;
                for (int frame = 0; frame < 300 && shots.isEmpty(); frame++) {
                    boss.behave(GameWorld.bossPace(hard) / 120f, world);
                    boss.drawOverlay(null, draw, view);
                    if (!mockingDetails(draw).getInvocations().isEmpty()) seen = true;
                    if (seen) warned += 1f / 120f;
                }
                assertFalse(shots.isEmpty(), kind + " failed to fire");
                assertTrue(warned >= .5f, kind + " only warned for " + warned + " seconds");
            }
        }
    }

    @Test
    void offscreenWarningsOnlyPointToShotsThatCanEnterTheView() {
        Rectangle view = new Rectangle(3f, 2f, 7f, 5f);
        Bullet shot = new Bullet(false, 1f, 4f, 0f, 3f, .1f, 1f, Color.WHITE);
        assertTrue(BedBoss.approachingView(shot, view));
        shot.vel.x = -3f;
        assertFalse(BedBoss.approachingView(shot, view));
        shot.vel.set(3f, 0f);
        shot.pos.y = 8f;
        assertFalse(BedBoss.approachingView(shot, view));
        shot.pos.set(12f, 8f);
        shot.vel.set(-3f, -2f);
        assertTrue(BedBoss.approachingView(shot, view));
        float entry = BedBoss.incomingTime(shot, view);
        assertEquals(10f, shot.pos.x + shot.vel.x * entry, .001f);
        assertTrue(shot.pos.y + shot.vel.y * entry <= 7f);
        shot.life = .1f;
        assertFalse(BedBoss.approachingView(shot, view));
    }

    /** Press, but readable: each attack (three volleys) stays dense enough that the fight never
     * goes quiet, and sparse enough that the spaces between bullets are streets, not seams.
     * No single volley may become a wall of noise on its own. */
    @Test
    void attacksPressWithoutBecomingNoise() {
        for (Boss kind : Boss.values()) {
            if (kind.stage != Stage.UNDER_BED) continue;
            for (boolean enraged : new boolean[]{false, true}) {
                BedBoss boss = new BedBoss(6f, 5f, kind);
                if (enraged) boss.hp = boss.maxHp * .4f;
                int turns = 0, volleys = 0, bullets = 0;
                shots.clear();
                for (int frame = 0; frame < 8000 && turns < 8; frame++) {
                    step(boss, 1f / 60f);
                    if (shots.isEmpty()) continue;
                    assertTrue(shots.size <= 26, kind + " fired " + shots.size
                            + " bullets in one volley - a wall of noise, not a pattern");
                    bullets += shots.size;
                    shots.clear();
                    if (++volleys == BedBoss.beatsInAttack(kind, turns % BedBoss.attacksInCycle(kind))) {
                        assertTrue(bullets >= 9, kind + " attack " + (turns + 1)
                                + " enraged=" + enraged + " fired only " + bullets);
                        assertTrue(bullets <= 170, kind + " attack " + (turns + 1)
                                + " enraged=" + enraged + " fired a crushing " + bullets);
                        turns++;
                        volleys = 0;
                        bullets = 0;
                    }
                }
                assertEquals(8, turns, kind.title);
            }
        }
    }

    @Test
    void everyResidentPlaysDistinctAttacksBeforeRepeating() {
        for (Boss kind : Boss.values()) {
            if (kind.stage != Stage.UNDER_BED) continue;
            BedBoss boss = new BedBoss(6f, 5f, kind);
            var patterns = new HashSet<String>();
            int turns = 0, beats = 0;
            StringBuilder signature = new StringBuilder();
            shots.clear();
            int attacks = BedBoss.attacksInCycle(kind);
            for (int frame = 0; frame < 5000 && turns < attacks; frame++) {
                step(boss, 1f / 60f);
                if (shots.isEmpty()) continue;
                for (Bullet bullet : shots) {
                    if (kind == Boss.LINT_REGENT && bullet.shape == Bullet.Shape.DIAMOND) {
                        assertTrue(bullet.pos.epsilonEquals(boss.pos, .01f),
                                "the Regent spawned a diamond away from his sceptre sweep");
                    }
                    // Warned specials and remote body moves may enter from the room's edges;
                    // the fairness suite checks that anything off-body carries a marked lane.
                    if (turns > 0) {
                        assertTrue(Arena.now.contains(bullet.pos.x, bullet.pos.y, -.5f),
                                kind.title + " fired outside the arena");
                    }
                    signature.append(bullet.shape);
                    for (int tick = 0; tick < 8; tick++) {
                        bullet.update(.1f);
                        signature.append('/').append(Math.round(bullet.pos.x * 10))
                                .append(',').append(Math.round(bullet.pos.y * 10));
                    }
                }
                shots.clear();
                if (++beats == BedBoss.beatsInAttack(kind, turns)) {
                    turns++;
                    beats = 0;
                    patterns.add(signature.toString());
                    signature.setLength(0);
                }
            }
            assertEquals(attacks, patterns.size(), kind.title);
        }
    }

    @Test
    void everyResidentThreatensAStationaryPlayerInEveryDirection() {
        when(world.walkable(anyFloat(), anyFloat(), anyFloat(), anyFloat(), anyFloat())).thenReturn(true);
        for (Boss kind : Boss.values()) {
            if (kind.stage != Stage.UNDER_BED) continue;
            for (int direction = 0; direction < 360; direction += 45) {
                float x = 6f + MathUtils.cosDeg(direction) * 3f;
                float y = 4f + MathUtils.sinDeg(direction) * 3f;
                when(world.getPlayer().centerX()).thenReturn(x);
                when(world.getPlayer().hitboxY()).thenReturn(y);
                BedBoss boss = new BedBoss(6f, 4f, kind);
                Vector2 hero = new Vector2(x, y);
                shots.clear();
                boolean threatened = false;
                // Two full attack cycles: a "permanent" safe spot must survive every move.
                for (int frame = 0; frame < 1440 && !threatened; frame++) {
                    boss.behave(1f / 60f, world);
                    for (Bullet shot : shots) {
                        if (!shot.alive) continue;
                        shot.update(1f / 60f);
                        if (Intersector.distanceSegmentPoint(shot.prev, shot.pos, hero)
                                < Player.HITBOX_RADIUS + shot.radius * .8f) {
                            threatened = true;
                            break;
                        }
                    }
                }
                assertTrue(threatened, kind + " leaves a permanent safe spot at " + direction);
            }
        }
    }

    @Test
    void ninjaSweepsStayOnTheBaitedLineInsteadOfChasingThePlayer() {
        BedBoss ninja = new BedBoss(6f, 4f, Boss.SOCK_NINJA);
        int volleys = 0;
        float firstHeading = 0f;
        for (int frame = 0; frame < 1200 && volleys < 13; frame++) {
            shots.clear();
            step(ninja, 1f / 60f);
            if (shots.isEmpty()) continue;
            if (volleys >= 9) {
                float heading = shots.get(1).vel.angleDeg();
                if (volleys == 9) firstHeading = heading;
                float expected = volleys == 11 ? 11f : volleys == 12 ? -11f : 0f;
                assertEquals(MathUtils.cosDeg(expected),
                        MathUtils.cosDeg(heading - firstHeading), .002f);
                if (volleys > 9) {
                    float aimed = new Vector2(ninja.targetX(world), ninja.targetY(world)).sub(ninja.pos).angleDeg();
                    assertTrue(Math.abs(((heading - aimed + 540f) % 360f) - 180f) > 4f,
                            "the sweep turned to chase the hero");
                }
                when(world.getPlayer().centerX()).thenReturn(volleys % 2 == 0 ? 3f : 9f);
                when(world.getPlayer().hitboxY()).thenReturn(volleys % 2 == 0 ? 2f : 6f);
            }
            volleys++;
        }
        assertEquals(13, volleys);
    }

    /** Geometry tests consume each volley; lifetime/overlap is exercised separately. */
    private void step(BedBoss boss, float delta) {
        for (Bullet shot : pending) shot.alive = false;
        pending.clear();
        boss.behave(delta, world);
    }

    private void advance(BedBoss boss, int seconds) {
        for (int i = 0; i < seconds * 60; i++) step(boss, 1f / 60f);
    }
}
