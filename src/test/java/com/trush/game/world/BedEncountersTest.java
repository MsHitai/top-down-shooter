package com.trush.game.world;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.RandomXS128;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.trush.game.enemy.BedCritter;
import com.trush.game.enemy.BedHeavy;
import com.trush.game.enemy.Enemy;
import com.trush.game.objects.Item;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

class BedEncountersTest {
    @Test void queuedAndPendingResidentsRespectBothRoleLimitsAndEveryFightCanFinish() {
        Arena original = Arena.now;
        int pursuersSeen = 0, heavies = 0, littleDustBunnies = 0;
        Set<String> toughResidents = new HashSet<>();
        Random previousRandom = MathUtils.random;
        MathUtils.random = new RandomXS128(47L);
        try {
            for (int run = 0; run < 36; run++) {
                Dream trip = Dream.start(Dream.Kind.UNDER_BED);
                trip.floor = 1 + run / 12;
                StoryDirector director = new StoryDirector(trip, new Array<>(), new Array<Item>());
                Room room = null;
                int total = 0;
                for (Room candidate : director.getMap().rooms) {
                    if (candidate.type == Room.Type.COMBAT && !candidate.bedEvent
                            && (room == null || (run % 4 < 2 ? candidate.depth > room.depth : candidate.depth < room.depth))) room = candidate;
                }
                assertTrue(room != null);
                boolean toughCrowd = run % 3 == 0;
                director.getDream().rules.add((toughCrowd ? Dream.Rule.TOUGH_CROWD : Dream.Rule.BOUNCY).name());
                Arena.now = room.arena;
                Array<Enemy> active = new Array<>(), pending = new Array<>();
                GameWorld world = mock(GameWorld.class, withSettings().mockMaker(MockMakers.SUBCLASS).defaultAnswer(RETURNS_DEEP_STUBS));
                when(world.getEnemies()).thenReturn(active);
                when(world.getPendingEnemies()).thenReturn(pending);
                when(world.playerInsideRoom(StoryDirector.FIGHT_ENTRY_MARGIN)).thenReturn(true);
                when(world.isHard()).thenReturn(run % 2 == 0);
                when(world.rule(Dream.Rule.TOUGH_CROWD)).thenAnswer(call -> director.rule(Dream.Rule.TOUGH_CROWD));
                when(world.findSpawnPoint(anyFloat())).thenReturn(new Vector2(3f, 3f));
                when(world.findChestSpot()).thenReturn(new Vector2(4f, 4f));
                doAnswer(call -> {
                    pending.add(call.getArgument(0, Enemy.class));
                    return null;
                }).when(world).spawnEnemy(any(Enemy.class));
                director.onRoomEntered(room, world);
                for (int frame = 0; frame < 60 * 180 && !room.cleared; frame++) {
                    director.update(1f / 60f, world);
                    int pursuers = 0, formations = 0;
                    for (int list = 0; list < 2; list++) {
                        for (Enemy enemy : list == 0 ? active : pending) {
                            if (enemy instanceof BedCritter critter && critter.isPursuer()) pursuers++;
                            if (enemy instanceof BedHeavy) formations++;
                        }
                    }
                    assertTrue(pursuers <= 1, "pending spawns count against the shared beetle and slipper limit");
                    int formationLimit = room.arena.isSmall() ? 1 : run % 2 == 0 && room.depth >= 3 ? 3 : 2;
                    assertTrue(formations <= formationLimit, "roomy fights combine patterns, with a third deep in hard mode");
                    int cap = (room.arena.isSmall() ? 3 : 5) + (run % 2 == 0 ? 1 : 0);
                    assertTrue(active.size + pending.size <= cap, "pending residents count toward the cap");
                    // Hold pending enemies for a full second to exercise spawn reservations.
                    if (frame % 60 == 59) {
                        for (Enemy enemy : pending) {
                            if (enemy instanceof BedCritter critter && critter.isPursuer()) pursuersSeen++;
                            if (enemy instanceof BedHeavy) heavies++;
                            if (enemy.dexId().equals("DustBunnyKit")) littleDustBunnies++;
                            if (toughCrowd) toughResidents.add(enemy.dexId());
                        }
                        total += pending.size;
                        active.addAll(pending);
                        pending.clear();
                    }
                    if (frame % 150 == 149 && active.notEmpty()) {
                        active.first().alive = false;
                        active.removeIndex(0);
                    }
                }
                assertTrue(total >= (room.arena.isSmall() ? 3 : trip.floor == 3 ? 5 : 4));
                assertTrue(room.cleared, "a blocked role must not strand enemies in the queue");
            }
            assertTrue(pursuersSeen > 0 && heavies > 0, "exercise both occupied roles");
            assertTrue(littleDustBunnies > 0, "ordinary combat rooms can spawn Little Dust Bunnies");
            assertEquals(Set.of("OddSock", "OtherSock", "ChatteringTeeth", "ChannelChanger"), toughResidents);
        } finally {
            MathUtils.random = previousRandom;
            Arena.now = original;
        }
    }
}
