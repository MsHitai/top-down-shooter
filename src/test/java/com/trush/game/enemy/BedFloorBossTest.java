package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.trush.game.audio.Sfx;
import com.trush.game.objects.Bullet;
import com.trush.game.objects.Prop;
import com.trush.game.player.Player;
import com.trush.game.world.Arena;
import com.trush.game.world.GameWorld;
import com.trush.game.world.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

class BedFloorBossTest {
    private final Arena previous = Arena.now;

    @AfterEach void restoreArena() { Arena.now = previous; }

    @Test void allFivePatternsRunAtBothPacesWithFastForward() {
        Arena.now = new Arena(Arena.BOSS_COLS, Arena.BOSS_ROWS);
        for (Boss kind : Boss.values()) {
            if (kind.stage != Stage.UNDER_BED || kind.personalNightmare()) continue;
            for (boolean hard : new boolean[]{false, true}) exercise(kind, hard);
        }
    }

    private void exercise(Boss kind, boolean hard) {
        Arena a = Arena.now;
        Enemy boss = kind.create(a.centerX, kind.spawnY(a, 2), 1);
        boss.spawnTimer = 0;
        GameWorld world = mock(GameWorld.class, withSettings().mockMaker(MockMakers.SUBCLASS).stubOnly());
        Player player = mock(Player.class, withSettings().mockMaker(MockMakers.SUBCLASS).stubOnly());
        when(world.getPlayer()).thenReturn(player);
        when(world.sfx()).thenReturn(mock(Sfx.class, withSettings().mockMaker(MockMakers.SUBCLASS)));
        when(world.isHard()).thenReturn(hard);
        when(world.getDifficulty()).thenReturn(hard ? 1.4f : 1.2f);
        when(player.centerX()).thenReturn(a.centerX);
        when(player.getVelocity()).thenReturn(new Vector2(1f, 0));
        when(player.hitboxY()).thenReturn(a.centerY - 2);
        Array<Bullet> shots = new Array<>();
        Array<Prop> cover = new Array<>();
        Vector2 pull = new Vector2();
        doAnswer(call -> {
            pull.add(call.getArgument(0, Float.class), call.getArgument(1, Float.class));
            return null;
        }).when(player).nudge(anyFloat(), anyFloat(), any());
        doAnswer(call -> {
            cover.add(call.getArgument(0, Prop.class));
            return null;
        }).when(world).addProp(any());
        when(world.getEnemyBullets()).thenReturn(shots);
        when(world.spawnEnemyBullet(anyFloat(), anyFloat(), anyFloat(), anyFloat())).thenAnswer(call -> {
            Bullet b = new Bullet(false, call.getArgument(0), call.getArgument(1), call.getArgument(2),
                    call.getArgument(3), .065f, 1, Color.WHITE);
            shots.add(b);
            return b;
        });
        Set<Float> boxes = new HashSet<>(), tiles = new HashSet<>();
        int volleys = 0;
        for (int frame = 0; frame < 1050; frame++) {
            if (frame == 375) boss.hp = boss.maxHp * .4f;
            int before = shots.size;
            boss.update(1.2f / 60, world);
            if (shots.size == before) continue;
            volleys++;
            assertTrue(frame > 45 && shots.size - before <= 16, kind.title);
            boxes.add(boss.pos.x);
            for (int i = before; i < shots.size; i++) {
                Bullet b = shots.get(i);
                assertTrue(a.contains(b.pos.x, b.pos.y, b.radius) && b.vel.len() > 0, kind.title);
                if (volleys <= 7) tiles.add(b.pos.x);
            }
        }
        int cycle = switch (kind) {
            case DUST_DEVIL -> 48;
            case DOMINO_REX -> 35;
            case VACUUM, JACK_IN_THE_BOX -> 24;
            default -> 30;
        };
        assertTrue(volleys >= cycle, kind.title);
        // Trace the new turns and releases, including wall contact on the Vacuum vents.
        for (Bullet b : shots) {
            if (b.flight == null) continue;
            for (int i = 0; i < 150 && b.flight != null; i++) {
                b.update(1f / 60f);
                BedBossFairnessTest.reboundOrDie(b);
                b.advanceFlight(world, 1f / 60f);
                if (!b.alive) break;
            }
            assertTrue(!b.alive || b.flight == null, kind.title);
        }
        switch (kind) {
            case DUST_DEVIL -> {
                Bullet puff = shots.first();
                assertTrue(!puff.alive || puff.curve < 0);
            }
            case VACUUM -> assertTrue(pull.y > 1 && shots.get(1).bounces == 1 && shots.first().bounces == 0);
            case DOMINO_REX -> assertEquals(7, tiles.size());
            case JACK_IN_THE_BOX -> {
                assertTrue(boxes.size() >= 2);
                Set<Float> singers = new HashSet<>();
                for (Bullet b : shots) if (b.shape == Bullet.Shape.NOTE) singers.add(b.pos.x);
                assertEquals(3, singers.size());
            }
            case CLAW -> {
                int live = 0;
                for (Prop p : cover) if (p.alive) live++;
                assertTrue(cover.size >= 6);
                assertEquals(2, live);
            }
            case QUEEN_OF_CARDS -> {
                assertEquals(Bullet.Shape.DIAMOND, shots.first().shape);
                assertEquals(Bullet.Shape.TRIANGLE, shots.get(16).shape);
            }
            default -> throw new AssertionError(kind);
        }
    }
}
