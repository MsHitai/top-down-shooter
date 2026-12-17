package com.trush.game.world;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.trush.game.enemy.Enemy;
import com.trush.game.objects.Chest;
import com.trush.game.objects.Tier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockMakers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

class BedFloorTest {
    private final Arena original = Arena.now;

    @AfterEach void restoreArena() {
        Arena.now = original;
    }

    private StoryDirector floor(int number) {
        Dream trip = Dream.start(Dream.Kind.UNDER_BED);
        trip.floor = number;
        return new StoryDirector(trip, new Array<>(), new Array<>());
    }

    @Test void eachMapDealsUniqueLayoutsAndOneEventBeforeTheBoss() {
        Set<String> music = new HashSet<>(), themes = new HashSet<>();
        for (int number = 1; number <= 3; number++) {
            for (int sample = 0; sample < 30; sample++) {
                StoryDirector director = floor(number);
                StageMap map = director.getMap();
                music.add(director.music());
                assertTrue(Files.exists(Path.of("src/main/resources/assets/music", director.music() + ".ogg")));
                Set<String> layouts = new HashSet<>();
                int events = 0;
                for (Room room : map.rooms) {
                    if (room.type != Room.Type.COMBAT) continue;
                    themes.add(room.theme);
                    assertEquals(BedFloor.at(number), room.bedFloor);
                    assertTrue(layouts.add(Arrays.toString(room.template)));
                    room.build();
                    assertTrue(room.props.notEmpty());
                    if (room.bedEvent) {
                        events++;
                        assertFalse(room.arena.isSmall());
                        assertEquals(1, Math.abs(room.gx - map.boss.gx) + Math.abs(room.gy - map.boss.gy));
                    }
                }
                assertEquals(1, events);
            }
        }
        assertEquals(Set.of("under_bed", "lost_found", "deep_dark"), music);
        assertEquals(6, themes.size());
    }

    @Test void eachBossUsesItsFloorThemeUntilTheDeathAnimationFinishes() {
        String[] themes = {"under_bed", "lost_found", "deep_dark"};
        for (int i = 0; i < themes.length; i++) {
            StoryDirector director = floor(i + 1);
            Room boss = director.getMap().boss;
            Arena.now = boss.arena;
            GameWorld world = mock(GameWorld.class, withSettings().mockMaker(MockMakers.SUBCLASS)
                    .defaultAnswer(RETURNS_DEEP_STUBS));
            Array<Enemy> pending = new Array<>();
            when(world.getEnemies()).thenReturn(new Array<>());
            when(world.getPendingEnemies()).thenReturn(pending);
            when(world.playerInsideRoom(StoryDirector.FIGHT_ENTRY_MARGIN)).thenReturn(true);
            when(world.chestSpotNear(anyFloat(), anyFloat())).thenReturn(new Vector2(3, 3));
            doAnswer(call -> {
                pending.add(call.getArgument(0, Enemy.class));
                return null;
            }).when(world).spawnEnemy(any());

            director.onRoomEntered(boss, world);
            assertEquals(themes[i], director.music());
            director.update(.1f, world);
            assertEquals("boss_" + themes[i], director.music());
            assertTrue(Files.isRegularFile(Path.of("src/main/resources/assets/music", director.music() + ".ogg")));
            pending.clear();
            when(world.bossDying()).thenReturn(true);
            director.update(.1f, world);
            assertEquals("boss_" + themes[i], director.music());
            when(world.bossDying()).thenReturn(false);
            director.update(.1f, world);
            assertEquals(themes[i], director.music());
        }
    }

    @Test void bothToyBoxChoicesPayOnceAndTheRelayAndReunionFinish() {
        for (boolean hard : new boolean[]{false, true}) {
            int extra = hard ? 3 : 0;
            checkEvent(1, true, hard, 16 + extra);
            checkEvent(2, false, hard, 0);
            checkEvent(2, true, hard, 15 + extra);
            checkEvent(3, true, hard, 8 + extra);
        }
    }

    private void checkEvent(int floor, boolean challenge, boolean hard, int expectedSpawns) {
        StoryDirector director = floor(floor);
        Room room = director.getMap().rooms.select(r -> r.bedEvent).iterator().next();
        Arena.now = room.arena;
        GameWorld world = mock(GameWorld.class, withSettings().mockMaker(MockMakers.SUBCLASS).defaultAnswer(RETURNS_DEEP_STUBS));
        Array<Enemy> pending = new Array<>();
        when(world.isHard()).thenReturn(hard);
        when(world.getEnemies()).thenReturn(new Array<>());
        when(world.getPendingEnemies()).thenReturn(pending);
        when(world.playerInsideRoom(StoryDirector.FIGHT_ENTRY_MARGIN)).thenReturn(true);
        when(world.findSpawnPoint(anyFloat())).thenReturn(new Vector2(3, 3));
        when(world.findChestSpot()).thenReturn(new Vector2(4, 4));
        doAnswer(call -> {
            pending.add(call.getArgument(0, Enemy.class));
            return null;
        }).when(world).spawnEnemy(any());
        director.onRoomEntered(room, world);
        director.update(.1f, world);
        assertEquals(floor == 2, director.toyBoxWaiting());
        if (floor == 2) {
            assertTrue(room.isLocked());
            director.chooseToyBox(world, challenge);
            director.chooseToyBox(world, !challenge);
        }
        int count = 0;
        int packs = 0;
        for (int i = 0; i < 300 && !room.cleared; i++) {
            int slippers = 0;
            for (Enemy e : pending) if (e.dexId().equals("SirSlipsALot")) slippers++;
            if (floor == 1 && slippers > 0) assertEquals(2 * ++packs, slippers);
            count += pending.size;
            pending.clear();
            director.update(.1f, world);
        }
        assertEquals(floor == 1 ? 3 : 0, packs);
        assertEquals(expectedSpawns, count);
        assertTrue(room.cleared);
        assertFalse(room.isLocked());
        director.onRoomEntered(room, world);
        director.update(.1f, world);
        assertFalse(director.toyBoxWaiting());
        if (floor <= 2) {
            ArgumentCaptor<Chest> chest = ArgumentCaptor.forClass(Chest.class);
            verify(world).placeChest(chest.capture());
            assertEquals(challenge ? Tier.A : Tier.D, chest.getValue().tier);
            assertFalse(chest.getValue().locked);
        }
    }
}
