package com.trush.game.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;
import com.trush.game.audio.Sfx;
import com.trush.game.enemy.Boss;
import com.trush.game.launcher.ETGFanfic;
import com.trush.game.objects.Bullet;
import com.trush.game.player.Hero;
import com.trush.game.save.RunSave;
import com.trush.game.save.Unlocks;
import com.trush.game.world.BedRun.Curse;
import com.trush.game.world.BedRun.Toy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

class BedRunTest {
    private final Arena previous = Arena.now;
    private final Hero hero = Hero.current;
    private final ETGFanfic game = new ETGFanfic();

    @AfterEach void restore() {
        Arena.now = previous;
        Hero.current = hero;
    }

    private GameWorld start() {
        game.sfx = mock(Sfx.class, withSettings().mockMaker(MockMakers.SUBCLASS));
        return new GameWorld(game, new StoryDirector(Dream.start(Dream.Kind.UNDER_BED), new Array<>(), new Array<>()));
    }

    @Test void everyHeroCanRollAllNinePairings() {
        for (Hero hero : Hero.values()) {
            Set<String> pairs = new HashSet<>();
            for (int i = 0; i < 500; i++) {
                Boss one = BedRun.boss(1, hero);
                Boss two = BedRun.boss(2, hero);
                assertTrue(Set.of(Boss.DUST_DEVIL, Boss.VACUUM, Boss.DOMINO_REX).contains(one));
                assertTrue(Set.of(Boss.JACK_IN_THE_BOX, Boss.CLAW, Boss.QUEEN_OF_CARDS).contains(two));
                pairs.add(one.name() + two.name());
            }
            assertEquals(9, pairs.size());
            assertEquals(Boss.underBed(hero), BedRun.boss(3, hero));
        }
    }

    @Test void boostedFifteenthShotAndItsTwinKeepTheStampAcrossDescents() {
        BedRun run = new BedRun();
        run.toys.addAll(Toy.MAGNET, Toy.RACER, Toy.STAMP, Toy.SOLDIER);
        run.toys.add(Toy.YO_YO);
        for (int i = 1; i < 15; i++) {
            Bullet b = shot();
            run.fire(b);
            assertEquals(i % 5 == 0 ? 8f : 4f, b.damage);
        }
        Bullet b = shot();
        Bullet twin = run.copy().fire(b);
        for (Bullet round : new Bullet[]{b, twin}) {
            assertEquals(8f, round.damage);
            assertEquals(10.4f, round.vel.len(), .001f);
            assertEquals(65f, round.homing);
            assertTrue(round.boomerang);
        }
    }

    @Test void allCursePairsTravelWithTheBuildAndPayOnceAtTheirEntrance() {
        boolean original = Unlocks.hardMode;
        try {
            Hero.current = Hero.BOY;
            for (boolean hard : new boolean[]{false, true}) {
                Unlocks.hardMode = hard;
                checkCurses(hard);
            }
        } finally {
            Unlocks.hardMode = original;
        }
    }

    private void checkCurses(boolean hard) {
        for (Curse first : BedRun.curses(2)) {
            for (Curse second : BedRun.curses(3)) {
                GameWorld world = start();
                Dream dream = ((StoryDirector) world.getDirector()).getDream();
                dream.bed.toys.add(Toy.BEAR);
                dream.time = 42f;
                for (Curse curse : new Curse[]{first, second}) {
                    world = RunSave.afterFloor(world, dream.floor).startFloor(game);
                    StoryDirector director = (StoryDirector) world.getDirector();
                    dream = director.getDream();
                    world.getRoom().props.clear();
                    director.takeCurse(curse, world);
                    assertEquals(curse.extraToy ? 0 : 1, world.getRoom().chests.size);
                    if (!curse.extraToy) assertFalse(world.getRoom().chests.first().locked);
                    for (int pick = 0; pick < (curse.extraToy ? 2 : 1); pick++) {
                        Array<Toy> offer = dream.bed.offer();
                        assertEquals(3, offer.size);
                        for (Toy toy : offer) assertFalse(dream.bed.toys.contains(toy, true));
                        dream.bed.toys.add(offer.first());
                    }
                    assertEquals(hard, world.isHard());
                    assertTrue(world.rule(first.rule));
                    assertTrue(world.rule(curse.rule));
                    assertTrue(world.rule(Dream.Rule.SOFT_LANDING));
                }
                assertEquals(42f, dream.time);
                assertEquals(2, dream.rules.size);
                assertTrue(dream.lastFloor());
                assertTrue(dream.again().bed.toys.isEmpty());
                assertTrue(dream.again().rules.isEmpty());
            }
        }
    }

    @Test void soldierKeepsCountAcrossFloorsAndItsTwinAlsoReturns() {
        GameWorld world = start();
        Dream dream = ((StoryDirector) world.getDirector()).getDream();
        dream.bed.toys.add(Toy.SOLDIER);
        world.addPlayerBullet(shot());
        world.addPlayerBullet(shot());
        assertEquals(2, world.getPlayerBullets().size);
        world = RunSave.afterFloor(world, 1).startFloor(game);
        ((StoryDirector) world.getDirector()).getDream().bed.toys.add(Toy.YO_YO);
        assertEquals(1, dream.bed.toys.size);
        world.addPlayerBullet(shot());
        assertEquals(2, world.getPlayerBullets().size);
        for (Bullet bullet : world.getPlayerBullets()) {
            assertTrue(bullet.piercing && bullet.boomerang);
            for (int i = 0; i < 180 && bullet.alive; i++) {
                bullet.steerBoomerang(0, 0);
                bullet.update(1f / 60);
            }
            assertTrue(bullet.returning);
            assertFalse(bullet.alive);
        }
        Bullet rocket = shot();
        rocket.rocket = true;
        world.addPlayerBullet(rocket);
        assertFalse(rocket.boomerang);
    }

    private Bullet shot() {
        return new Bullet(true, 0, 0, 0, 8, .05f, 4, Color.WHITE);
    }
}
