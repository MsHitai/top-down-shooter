package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.trush.game.objects.Bullet;
import com.trush.game.world.GameWorld;

/** In-flight tricks survive the shooter's death, but never a blank or a collision. */
final class BedShots {
    private static final Color STRAWBERRY = Color.valueOf("ff516a");
    private static final Color GRAPE = Color.valueOf("b587ff");
    private static final Color MINT = Color.valueOf("72ffdc");
    private static final Color BUTTER = Color.valueOf("ffce46");

    private BedShots() {}

    static void sock(Bullet shot, float distance, boolean other) {
        shot.shape = Bullet.Shape.SOCK;
        shot.radius = .11f;
        shot.color.set(other ? GRAPE : STRAWBERRY);
        float halfway = distance * .5f / shot.vel.len();
        shot.flight = (b, world, age, delta) -> {
            if (age < halfway) return;
            if (b.shape == Bullet.Shape.SOCK) {
                b.shape = Bullet.Shape.SOCK_LINING;
                b.color.set(other ? STRAWBERRY : MINT);
                b.vel.scl(.12f);
            }
            if (age < halfway + .18f) return;
            b.alive = false;
            world.sfx().play("pop", .5f);
            int count = other ? 4 : 12;
            for (int i = 0; i < count; i++) {
                Bullet thread = fragment(world, b, i * 360f / count, other ? 2.3f : 3.6f);
                if (other) {
                    thread.radius = .09f;
                    thread.color.set(BUTTER);
                    thread.flight = BedShots::pop;
                } else if (i % 2 == 1) {
                    thread.synchronizedWobble(105f);
                }
            }
        };
    }

    private static void pop(Bullet kernel, GameWorld world, float age, float delta) {
        if (age < .31f) return;
        kernel.alive = false;
        world.sfx().play("pop", .3f);
        for (int i = -1; i <= 1; i++) fragment(world, kernel, i * 120f, 3.7f);
    }

    private static Bullet fragment(GameWorld world, Bullet parent, float offset, float speed) {
        Bullet child = world.spawnEnemyBullet(parent.pos.x, parent.pos.y, parent.vel.angleDeg() + offset,
                speed * world.getDifficulty());
        child.life = 2.4f;
        return child;
    }

    static void firefly(Bullet shot) {
        shot.color.set(BUTTER);
        shot.radius = .08f;
        shot.flight = (b, world, age, delta) -> {
            float x = world.hasDecoy() ? world.decoyX() : world.getPlayer().centerX();
            float y = world.hasDecoy() ? world.decoyY() : world.getPlayer().hitboxY();
            if (age >= .85f || b.pos.dst2(x, y) < .75f * .75f) {
                b.flight = null;
                b.color.set(STRAWBERRY);
                return;
            }
            float target = MathUtils.atan2Deg360(y - b.pos.y, x - b.pos.x);
            float error = (target - b.vel.angleDeg() + 540f) % 360f - 180f;
            b.vel.rotateDeg(MathUtils.clamp(error, -75f * delta, 75f * delta));
        };
    }
}
