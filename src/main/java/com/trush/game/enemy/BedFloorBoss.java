package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.trush.game.gfx.BossArt.Part;
import com.trush.game.gfx.Draw;
import com.trush.game.objects.Bullet;
import com.trush.game.objects.Bullet.Shape;
import com.trush.game.objects.Prop;
import com.trush.game.player.Player;
import com.trush.game.world.Arena;
import com.trush.game.world.GameWorld;

/** Three phrases per fight. Each locks a bearing at the start of its wind-up. */
final class BedFloorBoss extends Enemy {
    private static final Color RUBY = Color.valueOf("ff5679");
    private static final Color ICE = Color.valueOf("65ddff");
    private static final Color GOLD = Color.valueOf("ffd355");
    private final Boss kind;
    private final Part art;
    private final Array<Bullet> shots = new Array<>();
    private final Array<Prop> towers = new Array<>();
    private final Vector2 step = new Vector2();
    private float clock, heading, recoil;
    private float timer = .75f;
    private int turn, beat, box;
    private boolean resting = true;

    BedFloorBoss(float x, float y, Boss kind) {
        super(x, y, switch (kind) {
            case DUST_DEVIL, VACUUM, DOMINO_REX -> 520f;
            default -> 630f;
        });
        this.kind = kind;
        art = Part.valueOf(kind.name());
        radius = .84f;
        boss = true;
        score = 1000;
    }

    @Override public String bossName() { return kind.title; }
    @Override public float feetY() { return pos.y - .7f; }
    @Override public boolean isEnraged() { return hp < maxHp * .5f; }

    @Override
    public void hit(float damage, Vector2 velocity, float knockback, GameWorld world) {
        super.hit(damage, velocity, 0, world);
        if (!alive) for (Prop tower : towers) tower.alive = false;
    }

    private int move() { return turn % 3; }
    private int sign() { return (turn / 3) % 2 == 0 ? 1 : -1; }

    @Override
    protected void behave(float delta, GameWorld world) {
        clock += delta;
        timer -= delta;
        recoil = Math.max(0, recoil - 4 * delta);
        for (int i = shots.size - 1; i >= 0; i--) if (!shots.get(i).alive) shots.removeIndex(i);
        if (resting) {
            if (kind != Boss.JACK_IN_THE_BOX) {
                Arena a = Arena.now;
                step.set(a.centerX + (turn % 2 == 0 ? 2 : -2), a.centerY + 1.2f).sub(pos).limit(delta * 2);
                pos.add(step);
            }
            if (timer > 0) return;
            if (kind == Boss.JACK_IN_THE_BOX) chooseBox(world);
            if (kind == Boss.CLAW) moveCover(world);
            heading = MathUtils.atan2Deg360(targetY(world) - pos.y, targetX(world) - pos.x);
            resting = false;
            beat = 0;
            timer = kind == Boss.VACUUM && move() == 0 ? 1.35f : .8f;
            return;
        }
        if (timer > 0) {
            if (kind == Boss.VACUUM && move() == 0 && beat == 0) {
                Player player = world.getPlayer();
                step.set(pos).sub(player.centerX(), player.hitboxY());
                if (!player.isRolling() && !player.isFalling() && step.len2() > 2.25f) {
                    step.setLength(delta * 1.25f);
                    player.nudge(step.x, step.y, world);
                }
            }
            return;
        }
        world.sfx().play(beat == 0 ? "shotgun" : "enemy_shoot", .56f);
        recoil = 1;
        switch (kind) {
            case DUST_DEVIL -> gale(world);
            case VACUUM -> marbles(world);
            case DOMINO_REX -> dominoes(world);
            case JACK_IN_THE_BOX -> surprise(world);
            case CLAW -> pincers(world);
            case QUEEN_OF_CARDS -> deal(world);
            default -> throw new IllegalStateException(kind.name());
        }
        int count = switch (kind) {
            case DUST_DEVIL -> 10;
            case DOMINO_REX -> 7;
            case VACUUM, JACK_IN_THE_BOX -> 4;
            default -> 6;
        };
        if (++beat == count) {
            turn++;
            resting = true;
            timer = isEnraged() ? .48f : .72f;
        } else {
            timer = switch (kind) {
                case DUST_DEVIL -> .17f;
                case DOMINO_REX -> .23f;
                case VACUUM -> .45f;
                default -> .34f;
            };
            if (isEnraged()) timer *= .8f;
        }
    }

    private Bullet fire(GameWorld w, float x, float y, float angle, float speed, Shape shape, Color color) {
        Bullet b = w.spawnEnemyBullet(x, y, angle, speed * w.getDifficulty());
        b.radius = shape == Shape.STAR ? .085f : .071f;
        b.shape = shape;
        b.color.set(color);
        b.life = 4;
        shots.add(b);
        return b;
    }

    private Bullet fire(GameWorld w, float angle, float speed, Shape shape, Color color) {
        return fire(w, pos.x, pos.y, angle, speed, shape, color);
    }

    private void gale(GameWorld w) {
        int spin = sign() * (beat < 5 ? 1 : -1);
        for (int arm = 0; arm < 5; arm++) {
            float angle = heading + arm * 72 + sign() * Math.min(beat, 9 - beat) * 13;
            Bullet puff = fire(w, angle, move() == 2 ? 4.05f : 3.25f, Shape.DUST_PUFF, spin > 0 ? GOLD : ICE);
            puff.curve = spin * 52;
            if (move() == 0) puff.flight = (b, world, age, dt) -> {
                if (age >= .78f) {
                    b.curve *= -1;
                    b.flight = null;
                }
            };
            if (move() == 2) puff.synchronizedWobble(90);
        }
        if (move() == 1 && beat % 2 == 0) fire(w, aimAngle, 4.2f, Shape.STAR, RUBY);
    }

    private void marbles(GameWorld w) {
        for (int i = -3; i <= 3; i++) {
            float angle = switch (move()) {
                case 0 -> heading + i * 18 + beat % 2 * 9;
                case 1 -> heading + i * 360f / 7 + beat * 13;
                default -> aimAngle + i * 12;
            };
            Bullet ball = fire(w, angle, move() == 2 ? 4.2f : 3.45f, Shape.BALL, i % 2 == 0 ? ICE : RUBY);
            ball.radius = .09f;
            if ((move() == 0 && i % 2 == 0) || (move() == 1 && beat % 2 == 0)) ball.bounces = 1;
            if (move() == 2) ball.curve = i * -9;
        }
    }

    private float tileX(int index) {
        return pos.x + (index - 3) * .68f * sign() * (move() == 1 ? -1 : 1);
    }

    private void dominoes(GameWorld w) {
        float x = tileX(beat);
        if (Vector2.dst2(x, pos.y, targetX(w), targetY(w)) < 1.25f) return;
        for (int i = -3; i <= 3; i++) {
            float angle = switch (move()) {
                case 0 -> heading + i * 360f / 7;
                case 1 -> heading + i * 17 + (3 - beat) * 9;
                default -> heading + i * 360f / 7 + beat * 16;
            };
            Bullet pip = fire(w, x, pos.y, angle, 3.5f, Shape.SQUARE, beat % 2 == 0 ? GOLD : ICE);
            if (move() == 0 && i == 0) {
                pip.color.set(RUBY);
                pip.vel.set(targetX(w) - x, targetY(w) - pos.y).setLength(4.1f * w.getDifficulty());
            }
            if (move() == 2) pip.curve = beat % 2 == 0 ? 25 : -25;
        }
    }

    private float boxX(int slot) { return Arena.now.centerX + slot * 2.85f; }

    private void chooseBox(GameWorld w) {
        int first = MathUtils.random(1) == 0 ? 1 : 2;
        for (int i = 0; i < 2; i++) {
            int offset = i == 0 ? first : 3 - first;
            int candidate = (box + 1 + offset) % 3 - 1;
            float x = boxX(candidate);
            if (Vector2.dst2(x, pos.y, targetX(w), targetY(w)) >= 4) {
                box = candidate;
                pos.x = x;
                return;
            }
        }
    }

    private void surprise(GameWorld w) {
        if (move() == 0) {
            for (int i = 0; i < 14; i++)
                fire(w, heading + i * 360f / 14 + beat * 11, 3.1f, Shape.STAR, GOLD).synchronizedWobble(95);
        } else if (move() == 1) {
            for (int i = -4; i <= 4; i++)
                fire(w, aimAngle + i * 14, 4 - .25f * Math.abs(i), Shape.BALL, i == 0 ? RUBY : ICE);
        } else {
            for (int i = -5; i <= 5; i++)
                fire(w, heading + i * 24, 3.2f, Shape.TRIANGLE, RUBY).curve = beat % 2 == 0 ? 38 : -38;
        }
    }

    private void moveCover(GameWorld w) {
        for (Prop tower : towers) tower.alive = false;
        towers.clear();
        Arena a = Arena.now;
        for (int side : new int[]{-1, 1}) {
            float x = a.centerX + side * (move() == 1 ? 2.5f : 1.35f);
            float y = a.centerY - 1 + side * (move() - 1) * .65f;
            if (Vector2.dst2(x, y, targetX(w), targetY(w)) < 1) continue;
            Prop tower = new Prop(Prop.Kind.TOY_TOWER, x, y);
            w.addProp(tower);
            towers.add(tower);
        }
    }

    private void pincers(GameWorld w) {
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
                float angle = heading + side * (i * 17 + 6 + (move() == 1 ? beat : 5 - beat) * 7);
                Bullet claw = fire(w, angle, 3.65f, Shape.TRIANGLE, side < 0 ? ICE : RUBY);
                if (move() == 2) claw.curve = -side * 38;
            }
        }
        if (move() == 1) fire(w, aimAngle, 4.25f, Shape.STAR, GOLD);
    }

    private void deal(GameWorld w) {
        int suit = beat % 2 == 0 ? 1 : -1;
        for (int fan = 0; fan < 4; fan++) {
            for (int i = -2; i <= 2; i++) {
                if (i == suit) continue;
                float spacing = move() == 1 ? 18 - 3 * Math.min(beat, 5 - beat) : 18;
                float angle = heading + fan * 90 + i * spacing + sign() * beat * (move() == 1 ? -9 : 9);
                Bullet card = fire(w, angle, 3.1f, suit > 0 ? Shape.DIAMOND : Shape.TRIANGLE, suit > 0 ? RUBY : ICE);
                if (move() == 2) card.curve = suit * 24;
            }
        }
    }

    @Override
    public void drawOverlay(SpriteBatch batch, Draw d, Rectangle view) {
        for (Bullet b : shots) if (b.alive && !view.contains(b.pos)) incomingArrow(batch, d, view, b);
    }

    @Override
    public void drawPortrait(SpriteBatch b, Draw d, float aim) {
        d.bosses.draw(b, art, pos.x, pos.y, 2.3f, 2.3f, false, false, Color.WHITE);
    }

    @Override
    protected void drawBody(SpriteBatch b, Draw d) {
        boolean winding = !resting && beat == 0;
        float bob = MathUtils.sin(clock * 5) * .045f;
        if (kind == Boss.JACK_IN_THE_BOX) {
            for (int i = -1; i <= 1; i++) {
                if (i != box) d.bosses.drawLooking(b, art, boxX(i), pos.y + .32f, 2.5f, 2.5f, 0, false, Color.LIGHT_GRAY, 0, 3);
            }
        }
        float tilt = winding ? MathUtils.sin(clock * 32) * 4 : recoil * 6;
        d.bosses.drawLooking(b, art, pos.x, pos.y + .32f + bob, 2.5f, 2.5f, tilt,
                MathUtils.cosDeg(aimAngle) < 0, Color.WHITE, aimAngle, winding ? 1 : recoil > .45f ? 2 : 0);
        if (kind == Boss.DOMINO_REX && !resting) {
            for (int i = 0; i < 7; i++) {
                float x = tileX(i), h = i < beat ? .16f : .57f;
                d.rect(b, x - .17f, pos.y - .2f, .34f, h, Color.BLACK);
                d.rect(b, x - .14f, pos.y - .17f, .28f, h - .06f, i == beat ? GOLD : Color.WHITE);
                if (i >= beat) for (int j = 0; j < 2; j++) d.circle(b, x, pos.y - .05f + j * .25f, .05f, Color.BLACK);
            }
        }
    }
}
