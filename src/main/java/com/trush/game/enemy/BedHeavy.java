package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.trush.game.gfx.Draw;
import com.trush.game.objects.Bullet;
import com.trush.game.world.Arena;
import com.trush.game.world.GameWorld;

/** Under the Bed residents whose attacks share the room’s formation limit. */
public final class BedHeavy extends Enemy {
    private static final float CROC_SHOT_SPEED_SCALE = .93f;

    public enum Kind {
        PEG_CROC("PegCroc", "f0cc92", 22f),
        QUILT_MOTH("QuiltMoth", "e4abd7", 28f),
        TUMBLE_DIE("TumbleDie", "a9e4ca", 30f),
        REMOTE("ChannelChanger", "ff5e3a", 26f),
        LIGHT("NightLight", "ff5e3a", 30f);

        final String id;
        final Color color;
        final float hp;

        Kind(String id, String color, float hp) {
            this.id = id;
            this.color = Color.valueOf(color);
            this.hp = hp;
        }
    }

    private final Kind kind;
    private final Vector2 mark = new Vector2();
    private final Vector2 origin = new Vector2();
    private float timer = MathUtils.random(.4f, .9f);
    private boolean preparing;
    private float heading;
    private int turn;
    private int beat;
    private int threads;
    private float threadTimer;
    private float ribbonSide;

    public BedHeavy(float x, float y, Kind kind) {
        super(x, y, kind.hp);
        this.kind = kind;
        radius = .33f;
        flying = kind == Kind.QUILT_MOTH;
        score = 65;
    }

    @Override public String dexId() { return kind.id; }
    @Override public float feetY() { return pos.y - radius * .75f; }

    @Override protected void behave(float delta, GameWorld world) {
        if (beat > 0) {
            timer -= delta;
            if (timer <= 0) {
                if (kind == Kind.REMOTE) sweep(world);
                else blink(world);
            }
            return;
        }
        if (threads > 0) {
            threadTimer -= delta;
            if (threadTimer <= 0) {
                waveRibbons(world);
                threads--;
                threadTimer += .1f;
            }
            return; // wings stay planted until the whole ribbon has left
        }
        timer -= delta;
        if (!preparing) {
            // An occasional slow reposition, never a rush towards the hero.
            if (timer > .35f || !canSeePlayer || !world.onScreen(pos.x, pos.y, .5f)) reposition(delta, world);
            if (timer > 0 || !canSeePlayer || !world.onScreen(pos.x, pos.y, .5f)) return;
            preparing = true;
            timer = .35f;
            return;
        }
        if (timer > 0) return;
        // Aim when the attack leaves the toy, then keep the whole formation on that course.
        origin.set(pos);
        if (kind == Kind.REMOTE || kind == Kind.LIGHT) {
            preparing = false;
            heading = aimAngle;
            if (kind == Kind.REMOTE) sweep(world);
            else blink(world);
            return;
        }
        mark.set(targetX(world), targetY(world));
        if (!world.hasDecoy()) mark.mulAdd(world.getPlayer().getVelocity(), kind == Kind.PEG_CROC ? .3f : .25f);
        Arena.now.clamp(mark, .2f);
        heading = MathUtils.atan2Deg360(mark.y - pos.y, mark.x - pos.x);
        ribbonSide = turn % 2 == 0 ? 1f : -1f;
        // A full side aims at the hero; the escape doorway is ninety degrees to the side.
        if (kind == Kind.TUMBLE_DIE) heading += turn % 2 == 0 ? 90f : -90f;
        switch (kind) {
            case PEG_CROC -> snap(world);
            case QUILT_MOTH -> {
                threads = 6;
                waveRibbons(world);
                threads--;
                threadTimer = .1f;
            }
            case TUMBLE_DIE -> square(world);
        }
        world.sfx().play("pop", .45f);
        preparing = false;
        turn++;
        // Let overlapping formations separate before this resident fires again - the regular downbeats.
        timer = kind == Kind.TUMBLE_DIE ? 1.7f : 1.15f;
    }

    // A held volume button sweeps seven channels. On the way down skip alternate
    // channels in the same time per shot, doubling the angular speed.
    private void sweep(GameWorld world) {
        int channel = beat < 7 ? beat : 6 - 2 * (beat - 7);
        shoot(world, pos, heading + (channel - 3) * 15f, 4f, Bullet.Shape.BALL);
        if (beat == 0 || beat == 7) world.sfx().play("zap", .35f);
        beat++;
        if (beat == 11) {
            turn++;
            beat = 0;
            timer = 1f;
        } else {
            timer += beat == 7 ? .28f : .095f;
        }
    }

    private boolean rightEye() { return (turn + beat) % 2 == 0; }

    private void blink(GameWorld world) {
        // Keep a spoke on the original aim. Centre the missing three on the
        // horizontal spoke closest to the illuminated eye, even on diagonal aim.
        int gap = Math.round(((rightEye() ? 0f : 180f) - heading) / 20f);
        for (int i = 2; i <= 16; i++) {
            shoot(world, pos, heading + (gap + i) * 20f, 3.45f, Bullet.Shape.BALL);
        }
        world.sfx().play("twang", .35f);
        if (beat == 0) {
            beat = 1;
            timer = .82f;
        } else {
            beat = 0;
            turn++;
            timer = 1.65f;
        }
    }

    @Override public void dropLoot(GameWorld world) {
        if (kind == Kind.LIGHT) world.toast("Please leave the light on...");
    }

    private void reposition(float delta, GameWorld world) {
        if (kind == Kind.PEG_CROC) {
            // Walk to a useful firing range and flank furniture, without trying to touch the hero.
            keepDistance(delta, world, 2.8f, 1.1f);
            return;
        }
        float angle = switch (kind) {
            case PEG_CROC -> aimAngle + (turn % 2 == 0 ? 90f : -90f);
            case QUILT_MOTH -> aimAngle + 110f * (turn % 2 == 0 ? 1 : -1);
            case TUMBLE_DIE -> turn * 90f;
            case REMOTE, LIGHT -> aimAngle + (turn % 2 == 0 ? 90f : -90f);
        };
        // Off screen, slowly enter view so a distant survivor cannot strand the fight.
        if (!canSeePlayer || !world.onScreen(pos.x, pos.y, .5f)) {
            if (!flying) {
                keepDistance(delta, world, 3.4f, .95f);
                return;
            }
            angle = aimAngle;
        } else if (flying && distanceToPlayer(world) > 3.6f) {
            angle = aimAngle;
        }
        float distance = delta * (flying ? .9f : .65f);
        float x = pos.x + MathUtils.cosDeg(angle) * distance;
        float y = pos.y + MathUtils.sinDeg(angle) * distance;
        if (flying ? Arena.now.contains(x, y, radius) : world.walkable(pos.x, pos.y, x, y, radius * .8f)) {
            pos.set(x, y);
            walkTime += delta;
        }
    }

    private Bullet shoot(GameWorld world, Vector2 start, float angle, float speed, Bullet.Shape shape) {
        Bullet shot = world.spawnEnemyBullet(start.x, start.y, angle, speed * world.getDifficulty());
        shot.shape = shape;
        shot.color.set(kind.color);
        shot.life = 3.5f;
        return shot;
    }

    private Vector2 jaw(int side) {
        Vector2 hinge = new Vector2(origin).lerp(mark, .52f);
        hinge.add(-MathUtils.sinDeg(heading) * side * .95f, MathUtils.cosDeg(heading) * side * .95f);
        Arena.now.clamp(hinge, .12f);
        return hinge;
    }

    private void snap(GameWorld world) {
        for (int side = -1; side <= 1; side += 2) {
            Vector2 middle = jaw(side);
            float a = MathUtils.atan2Deg360(middle.y - origin.y, middle.x - origin.x);
            Vector2 beyond = new Vector2(mark).mulAdd(new Vector2(mark).sub(middle).nor(), 1.4f);
            for (int i = 0; i < 5; i++) {
                Bullet tooth = shoot(world, origin, a, 4.5f * CROC_SHOT_SPEED_SCALE, Bullet.Shape.TRIANGLE);
                tooth.radius = .075f;
                tooth.delay = i * .12f;
                tooth.followCourse(new Vector2[]{origin.cpy(), middle.cpy(), mark.cpy(), beyond.cpy()});
            }
        }
        // Teeth close from the sides while a fan denies the easy straight retreat.
        for (int i = -3; i <= 3; i += 2) {
            shoot(world, origin, heading + i * 13f, 3.8f * CROC_SHOT_SPEED_SCALE, Bullet.Shape.TRIANGLE);
        }
    }

    private void waveRibbons(GameWorld world) {
        float ux = MathUtils.cosDeg(heading), uy = MathUtils.sinDeg(heading);
        float targetDistance = origin.dst(mark);
        for (int lane = 0; lane < 4; lane++) {
            float side = lane - 1.5f;
            Vector2[] course = new Vector2[41];
            for (int i = 0; i < course.length; i++) {
                float forward = i * .16f;
                float open = Math.min(1f, forward / .8f);
                // One ribbon passes through the locked aim point. The safe lane is beside it.
                float wave = .28f * (MathUtils.sin(forward * 3f) - MathUtils.sin(targetDistance * 3f));
                // Equal translated courses keep all four lanes in step, even through a bend.
                float lateral = side * .6f + (wave + ribbonSide * .3f) * open;
                course[i] = new Vector2(origin.x + ux * forward - uy * lateral,
                        origin.y + uy * forward + ux * lateral);
            }
            Bullet thread = shoot(world, course[0], heading, 3.8f, Bullet.Shape.BALL);
            if (lane % 2 == 0) thread.color.set(.6f, .86f, .87f, 1f);
            thread.radius = .07f;
            thread.followCourse(course);
        }
    }

    private void square(GameWorld world) {
        // Fewer pips on each side, at the same outward speed as the denser square.
        for (int layer = 0; layer < 2; layer++) {
            float angle = heading + layer * ribbonSide * 12f;
            float ux = MathUtils.cosDeg(angle), uy = MathUtils.sinDeg(angle);
            for (int x = -2; x <= 2; x++) {
                for (int y = -2; y <= 2; y++) {
                    if (Math.abs(x) != 2 && Math.abs(y) != 2) continue;
                    if (x == 2 && Math.abs(y) < 2) continue;
                    Vector2 outward = new Vector2(ux * x - uy * y, uy * x + ux * y);
                    Vector2 start = new Vector2(origin).mulAdd(outward, .08f);
                    Bullet pip = shoot(world, start, outward.angleDeg(), outward.len() * 1.575f, Bullet.Shape.BALL);
                    pip.radius = .075f;
                    pip.delay = layer * .22f;
                }
            }
        }
    }

    @Override protected void drawBody(SpriteBatch b, Draw d) {
        if (kind == Kind.LIGHT || kind == Kind.REMOTE) {
            int pose = timer < .4f ? 4 : (int) (walkTime * 8) % 2;
            if (preparing || beat > 0) {
                if (kind == Kind.LIGHT) pose = beat > 0 && timer > .62f ? 5 : rightEye() ? 2 : 3;
                else pose = beat >= 7 ? 3 : 2;
            }
            d.cast.centeredPose(b, kind.id, pos.x, pos.y, pose, true, flash > 0, c(Color.WHITE), 1.25f);
            return;
        }
        float animation = preparing || threads > 0 || timer < .4f ? 0f : walkTime;
        d.cast.centered(b, kind.id, pos.x, pos.y, animation, facingRight(), preparing || threads > 0,
                flash > 0, c(Color.WHITE), 1.48f, 1.48f, 1f);
    }
}
