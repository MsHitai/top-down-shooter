package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.trush.game.gfx.BossArt.Part;
import com.trush.game.gfx.Draw;
import com.trush.game.objects.Bullet;
import com.trush.game.player.Player;
import com.trush.game.world.Arena;
import com.trush.game.world.GameWorld;

/** Six residents with distinct attack rhythms. Remote attacks show their entry lanes. */
final class BedBoss extends Enemy {
    private enum Phase { RECOVER, ATTACK, CUT }

    private static final float WIND_UP = .9f;
    private static final float CUT_SPEED = 9f;
    private static final float CUT_HALF_WIDTH = .76f;
    private static final Color DUST = Color.valueOf("39cba3");
    private static final Color SEAM = Color.valueOf("519cff");
    private static final Color THREAD = Color.valueOf("a274f5");
    private static final Color YARN = Color.valueOf("ff765e");
    private static final Color TIN = Color.valueOf("f6ba48");
    private static final Color WAX = Color.valueOf("f455a6");
    /** Accents mark the shots that break formation: aimed, reacquired or enraged extras. */
    private static final Color STATIC = Color.valueOf("e1f65e");
    private static final Color IRON = Color.valueOf("ff9d68");
    private static final Color PIN = Color.valueOf("ffd964");
    private static final Color SPARE = Color.valueOf("7de8b8");
    private static final Color STEEL = Color.valueOf("8fd0ff");
    private static final Color JEWEL = Color.valueOf("c9a0ff");
    private static final int DUST_PILES = 8;
    private static final float LEVY_HALF_WIDTH = 2.2f;
    private static final int LEVY_SLOTS = 6;
    /** Crease walls stay one fold thick so a dodge roll punches straight through. */
    private static final float CREASE_STEP = .74f;
    private static final float CREASE_SPEED = 2.5f;
    static final float PROJECTILE_SPEED_BOOST = 1.08f;
    private static final float GENERAL_BULLET_SCALE = .8f;
    private static final float LARGE_SHOT_RADIUS = .12f;
    private static final float BLUE_SHELL_SPEED = 1.08f;

    private final Boss kind;
    private final Part art;
    private final Color warning;
    private final Color accent;
    private float sweep;
    private final Vector2 target = new Vector2();
    private final Vector2 castAt = new Vector2();
    private final Vector2 cutEnd = new Vector2();
    private final Vector2 wander = new Vector2();
    private final Vector2 step = new Vector2();
    private final Vector2[] anchors = new Vector2[DUST_PILES];
    /** Remote projectiles tracked until they die, including later ricochets into view. */
    private final Array<Bullet> incoming = new Array<>();
    private final BedPattern pattern;
    private record WarningLane(AttackWarning lane, int beat) { }
    private final Array<WarningLane> warnings = new Array<>();
    private boolean preview;
    private final Bullet previewShot = new Bullet(false, 0f, 0f, 0f, 1f, .065f, 1f, Color.WHITE);
    private Phase phase = Phase.RECOVER;
    private float timer = 1.3f;
    private float clock;
    private float recoil;
    private int cycle;
    private int pulse;
    private boolean cutStarted;
    private boolean nightmare;
    private boolean nextNightmare = true;
    private boolean finalNightmare;
    private boolean finaleStarted;
    private static final Color MIDNIGHT = Color.valueOf("da9aff");

    private boolean alternate() {
        return (cycle / attacksInCycle(kind)) % 2 != 0;
    }

    static int attacksInCycle(Boss kind) {
        return kind == Boss.LINT_REGENT ? 4 : 5;
    }

    /** Which move of the cycle is under way (-1 is the nightmare, 0 the signature). */
    private int move() {
        return nightmare ? -1 : cycle % attacksInCycle(kind);
    }

    static float shotSpeedScale(Boss kind, Color color) {
        if (kind == Boss.WIND_UP_GENERAL) return TIN.equals(color) ? .9f * .9f : .9f;
        return kind == Boss.BED_MONSTER ? .9f : 1f;
    }

    static float shotRadius(Boss kind, float patternRadius) {
        float scale = kind == Boss.WIND_UP_GENERAL ? GENERAL_BULLET_SCALE : 1f;
        if ((kind == Boss.WIND_UP_GENERAL || kind == Boss.BED_MONSTER)
                && patternRadius >= LARGE_SHOT_RADIUS) scale *= .5f;
        return patternRadius * scale;
    }

    BedBoss(float x, float y, Boss kind) {
        super(x, y, switch (kind) {
            case DUST_BUNNY -> 700f;
            case BED_MONSTER -> 700f;
            case SOCK_NINJA -> 700f;
            case YARN_HYDRA -> 700f;
            case WIND_UP_GENERAL -> 700f;
            case LINT_REGENT -> 700f;
            default -> throw new IllegalArgumentException(kind.name());
        });
        this.kind = kind;
        art = switch (kind) {
            case DUST_BUNNY -> Part.DUST_BUNNY;
            case BED_MONSTER -> Part.BED_MONSTER;
            case SOCK_NINJA -> Part.SOCK_NINJA;
            case YARN_HYDRA -> Part.YARN_HYDRA;
            case WIND_UP_GENERAL -> Part.WIND_UP_GENERAL;
            case LINT_REGENT -> Part.LINT_REGENT;
            default -> throw new IllegalArgumentException(kind.name());
        };
        warning = switch (kind) {
            case DUST_BUNNY -> DUST;
            case BED_MONSTER -> SEAM;
            case SOCK_NINJA -> THREAD;
            case YARN_HYDRA -> YARN;
            case WIND_UP_GENERAL -> TIN;
            default -> WAX;
        };
        accent = switch (kind) {
            case DUST_BUNNY -> STATIC;
            case BED_MONSTER -> IRON;
            case SOCK_NINJA -> PIN;
            case YARN_HYDRA -> SPARE;
            case WIND_UP_GENERAL -> STEEL;
            default -> JEWEL;
        };
        pattern = new BedPattern(warning, accent);
        for (int i = 0; i < anchors.length; i++) anchors[i] = new Vector2();
        radius = kind == Boss.SOCK_NINJA ? 0.89f : 1.03f;
        boss = true;
        score = 1250;
    }

    @Override
    public String bossName() {
        return kind.title;
    }

    @Override
    public boolean isEnraged() {
        float threshold = switch (kind) {
            case SOCK_NINJA -> .5f;
            default -> .7f;
        };
        return hp < maxHp * threshold;
    }

    @Override
    public void hit(float damage, Vector2 bulletVel, float knockback, GameWorld world) {
        super.hit(damage, bulletVel, 0f, world);
    }

    @Override
    public float feetY() {
        return pos.y - radius * 0.75f;
    }

    @Override
    protected void behave(float delta, GameWorld world) {
        // Track in simulation too: rendering must not decide when another attack may start.
        for (int i = incoming.size - 1; i >= 0; i--) {
            if (!incoming.get(i).alive) incoming.removeIndex(i);
        }
        clock += delta;
        recoil = Math.max(0f, recoil - 3f * delta);
        if (phase == Phase.CUT) {
            advanceCut(delta, world);
            return;
        }
        boolean enraged = isEnraged();
        timer -= delta;
        if (phase == Phase.RECOVER) {
            if (kind != Boss.WIND_UP_GENERAL || move() != 0 || timer > 0.5f) {
                reposition(delta, world);
            }
            if (timer <= 0) {
                // Slow residue can linger into the next wind-up. Give the General's ranks
                // their own turn even while they are still marching at their opening speed.
                float pace = GameWorld.bossPace(world.isHard());
                if (timer > -tailHold() / pace) {
                    for (Bullet shot : incoming) {
                        boolean marchingRank = kind == Boss.WIND_UP_GENERAL && shot.shape == Bullet.Shape.SQUARE;
                        float fastShot = 3.2f * world.getDifficulty() * shotSpeedScale(kind, shot.color);
                        if (shot.alive && (marchingRank || shot.vel.len() > fastShot)) return;
                    }
                }
                prepare(world);
            }
            return;
        }
        // The mobile battery traverses between its planted salvos. Its destination
        // is the same independent standing spot used during recovery.
        if (kind == Boss.WIND_UP_GENERAL && move() >= 2 && pulse > 0) reposition(delta, world);
        if (timer > 0) return; // the wind-up plants the feet: residents stand their ground
        if (pulse == 0 && move() != 0 && !regentStar(kind, move())) sweep = angle(pos, castAt);
        if (isCutAttack() && !cutStarted && pulse < (move() == 0 ? 2 : 1)) {
            cutStarted = true;
            phase = Phase.CUT;
            world.sfx().play("swish", .9f);
            return;
        }
        int firstNewShot = incoming.size;
        strike(world);
        for (int i = firstNewShot; i < incoming.size; i++) {
            Bullet shot = incoming.get(i);
            shot.radius = shotRadius(kind, shot.radius);
            float speed = shotSpeedScale(kind, shot.color);
            shot.vel.scl(speed);
            shot.accel *= speed;
            shot.minSpeed *= speed;
            shot.maxSpeed *= speed;
        }
        recoil = 1f;
        int beats = beatsInAttack(kind, move());
        if (++pulse >= beats) {
            // Keep the final beat's number: its marked lanes describe bullets now in flight.
            pulse = beats - 1;
            phase = Phase.RECOVER;
            timer = enraged ? .14f : .18f;
            if (nightmare) {
                nightmare = false;
                nextNightmare = false;
            } else {
                cycle++;
                nextNightmare = true;
            }
        } else if (move() == 0) {
            timer = switch (kind) {
                case DUST_BUNNY -> .38f;
                case BED_MONSTER -> .57f;
                case SOCK_NINJA -> pulse == 1 ? .69f : .55f;
                case YARN_HYDRA -> .52f;
                case WIND_UP_GENERAL -> .56f;
                case LINT_REGENT -> .48f;
                default -> throw new IllegalStateException(kind.name());
            };
            if (kind == Boss.SOCK_NINJA && pulse == 1) prepareCut(world);
        } else {
            timer = bodyBeatInterval(kind, move(), pulse, enraged);
        }
    }

    private boolean isCutAttack() {
        return kind == Boss.SOCK_NINJA && (move() == 0 || move() == 3);
    }

    /** Cross the marked lane once without turning toward the player during the cut. */
    private void advanceCut(float delta, GameWorld world) {
        step.set(cutEnd).sub(pos).limit(CUT_SPEED * delta);
        float x = pos.x + step.x;
        float y = pos.y + step.y;
        if (!world.walkable(pos.x, pos.y, x, y, radius * .8f)) {
            phase = Phase.ATTACK;
            timer = .08f;
            return;
        }
        float distance = Intersector.distanceSegmentPoint(pos.x, pos.y, x, y, targetX(world), targetY(world));
        if (distance < CUT_HALF_WIDTH + Player.HITBOX_RADIUS) world.hurtPlayer();
        pos.set(x, y);
        walkTime += delta;
        if (pos.dst2(cutEnd) < .0025f) {
            phase = Phase.ATTACK;
            timer = .08f;
        }
    }

    static int beatsInAttack(Boss kind, int move) {
        if (move == -1) return kind == Boss.LINT_REGENT ? 4 : 5;
        if (move == 0) return kind == Boss.BED_MONSTER ? 2 : 3;
        return switch (kind) {
            case DUST_BUNNY -> move == 1 ? 6 : move == 4 ? 5 : move == 2 ? 6 : 4;
            case BED_MONSTER -> move == 1 ? 3 : move == 2 ? 2 : 4;
            case SOCK_NINJA -> move == 3 ? 4 : move == 4 ? 6 : 3;
            case YARN_HYDRA -> move == 1 ? 6 : move == 4 ? 5 : move == 2 ? 3 : 4;
            case WIND_UP_GENERAL -> move == 3 ? 2 : move == 4 ? 6 : 4;
            case LINT_REGENT -> move <= 2 ? 2 : 5;
            default -> throw new IllegalArgumentException(kind.name());
        };
    }

    /** Residents hold their ground like the Fluffy King: a slow glide between standing spots,
     * never homing on the player. Only the ninja patrols the whole bed. */
    private void reposition(float delta, GameWorld world) {
        float glide = switch (kind) {
            case SOCK_NINJA -> 1.7f;
            case BED_MONSTER -> 1.05f;
            case WIND_UP_GENERAL -> 3.45f;
            default -> .85f;
        };
        if (wander.isZero() || pos.dst2(wander) < .04f) pickStandingSpot();
        step.set(wander).sub(pos).limit(glide * delta);
        float x = pos.x + step.x;
        float y = pos.y + step.y;
        if (Arena.now.contains(x, y, radius) && world.walkable(pos.x, pos.y, x, y, radius * .8f)) {
            pos.add(step);
            walkTime += delta;
        } else {
            pickStandingSpot();
        }
    }

    /** Each resident keeps to its own part of the bedroom; the ninja works the whole bed. */
    private void pickStandingSpot() {
        Arena arena = Arena.now;
        // A resident caught near a wall pulls its next standing spot well inside, so its
        // fronts stay in the arena instead of clipping the edge for a wall-camping hero.
        float inset = arena.contains(pos.x, pos.y, 1.6f) ? 1.1f : 2.2f;
        float margin = radius + inset;
        if (kind == Boss.WIND_UP_GENERAL) {
            // Parade between the two flanks of the upper bed. The route never
            // depends on the hero and the ranks always have room to deploy.
            float flank = pos.x >= arena.centerX ? arena.left + margin : arena.right - margin;
            wander.set(flank, MathUtils.random(arena.centerY, arena.top - margin));
            return;
        }
        float lowY = kind == Boss.SOCK_NINJA ? arena.bottom + margin : arena.centerY - 1.2f;
        wander.set(MathUtils.random(arena.left + margin, arena.right - margin),
                MathUtils.random(lowY, arena.top - margin));
    }

    static float bodyBeatInterval(Boss kind, int move, int nextBeat, boolean enraged) {
        if (move == -1) return kind == Boss.DUST_BUNNY ? .28f : .35f;
        float interval = switch (kind) {
            // Fan chains keep a marching beat; lintels and blooms take
            // a breath to hang, so their beats space out.
            case DUST_BUNNY -> move == 1 ? .34f : move == 4 ? .3f : move == 2 ? .5f : .38f;
            case BED_MONSTER -> move == 1 ? .42f : move == 4 ? .55f : move == 2 ? .55f : .5f;
            case SOCK_NINJA -> move == 4 ? .3f : nextBeat % 2 == 1 ? .24f : .51f;
            case YARN_HYDRA -> move == 1 ? .42f : move == 4 ? .3f : move == 2 ? .55f : .38f;
            case WIND_UP_GENERAL -> move == 1 ? .24f : move == 4 ? .5f : move == 2 ? .46f : .34f;
            case LINT_REGENT -> move == 1 ? .5f : move == 3 ? .4f : nextBeat == 1 ? .36f : .46f;
            default -> throw new IllegalStateException(kind.name());
        };
        return enraged ? interval * .75f : interval;
    }

    /** Give the General's bank shells and charging ranks time to reach the walls. */
    float tailHold() {
        if (kind == Boss.WIND_UP_GENERAL) {
            if (move() == 1) return .95f;
            if (move() == 2) return 1.3f;
        }
        return .55f;
    }

    private static boolean regentStar(Boss kind, int move) {
        return kind == Boss.LINT_REGENT && (move == 1 || move == 2);
    }

    static float bodyWindUp(Boss kind, int move, boolean enraged) {
        if (kind == Boss.SOCK_NINJA) return .55f;
        return (enraged ? .39f : .48f) + (regentStar(kind, move) ? .35f : 0f);
    }

    private float windUp() {
        if (nightmare) return .74f;
        if (isCutAttack()) return .78f;
        if (move() != 0) return bodyWindUp(kind, move(), isEnraged());
        // The bunny's inhale lanes must stay readable: the warning test holds them to half a second.
        return kind == Boss.DUST_BUNNY ? .6f : kind == Boss.SOCK_NINJA ? .78f
                : isEnraged() ? .75f : WIND_UP;
    }

    private void prepare(GameWorld world) {
        boolean lastFifth = hp <= maxHp * .2f;
        nightmare = hp < maxHp * .4f && (nextNightmare || (lastFifth && !finaleStarted));
        finalNightmare = nightmare && lastFifth;
        if (finalNightmare) finaleStarted = true;
        phase = Phase.ATTACK;
        pulse = 0;
        castAt.set(targetX(world), targetY(world));
        target.set(castAt);
        warnings.clear();
        cutStarted = false;
        timer = windUp();
        if (move() != 0) {
            sweep = angle(pos, target);
            if (isCutAttack()) prepareCut(world);
            return;
        }
        if (kind == Boss.BED_MONSTER || kind == Boss.LINT_REGENT) Arena.now.clamp(target, 2.20f);
        else if (kind == Boss.DUST_BUNNY) Arena.now.clamp(target, .18f);
        switch (kind) {
            case DUST_BUNNY -> prepareDust();
            case WIND_UP_GENERAL -> prepareBanks(world);
            case SOCK_NINJA -> prepareCut(world);
            default -> { } // The crease and levy enter from the edges of the room.
        }
        // Reuse the actual emission geometry before release, without spawning or changing timers.
        preview = true;
        for (pulse = 0; pulse < beatsInAttack(kind, 0); pulse++) {
            switch (kind) {
                case DUST_BUNNY -> { if (!alternate()) breatheDust(world); }
                case BED_MONSTER -> pressCrease(world);
                case LINT_REGENT -> collectLevy(world);
                default -> { }
            }
        }
        preview = false;
        pulse = 0;
    }

    private void prepareCut(GameWorld world) {
        target.set(targetX(world), targetY(world));
        step.set(target).sub(pos);
        float distance = Math.min(step.len() + .9f, 5.4f);
        cutEnd.set(pos).add(step.setLength(distance));
        Arena.now.clamp(cutEnd, radius);
        warnings.clear();
        warnings.add(new WarningLane(new AttackWarning(pos.x, pos.y, angle(pos, cutEnd),
                pos.dst(cutEnd), CUT_HALF_WIDTH), pulse));
        cutStarted = false;
    }

    /** Draws loose piles in a crescent from alternating sides, then inhales them in groups. */
    private void prepareDust() {
        float facing = angle(pos, target);
        for (int i = 0; i < DUST_PILES; i++) {
            // The first lane crosses the marked player position. Later pulses fill its flanks.
            int lane = (i + 1) / 2 * (i % 2 == 0 ? -1 : 1);
            float a = facing + lane * (alternate() ? 13f : 8f);
            float reach = Math.max(3.4f, pos.dst(target) + 2.8f);
            float dx = MathUtils.cosDeg(a), dy = MathUtils.sinDeg(a);
            Arena arena = Arena.now;
            if (dx > .001f) reach = Math.min(reach, (arena.right - .12f - pos.x) / dx);
            if (dx < -.001f) reach = Math.min(reach, (arena.left + .12f - pos.x) / dx);
            if (dy > .001f) reach = Math.min(reach, (arena.top - .12f - pos.y) / dy);
            if (dy < -.001f) reach = Math.min(reach, (arena.bottom + .12f - pos.y) / dy);
            anchors[i].set(pos).add(dx * reach, dy * reach);
        }
    }

    /** Unfold the walls to find where a one- or two-bounce shot meets each wall. */
    private void prepareBanks(GameWorld world) {
        target.set(targetX(world), targetY(world));
        for (int i = 0; i < 2; i++) {
            float wall = i == 0 ? Arena.now.left : Arena.now.right;
            float other = i == 0 ? Arena.now.right : Arena.now.left;
            float reflected = alternate() ? 2f * other - target.x : target.x;
            float image = 2f * wall - reflected;
            float across = (wall - pos.x) / (image - pos.x);
            anchors[i].set(wall, MathUtils.lerp(pos.y, target.y, across));
        }
    }

    private void strike(GameWorld world) {
        world.sfx().play(kind == Boss.WIND_UP_GENERAL ? "shotgun" : "enemy_shoot", 0.62f);
        if (nightmare) {
            if (finalNightmare) finalBeat(world);
            else nightmareBeat(world);
            return;
        }
        if (move() != 0) {
            // Formations and clock rings keep their opening heading; aimed fans reacquire at release.
            boolean committed = regentStar(kind, move()) || move() == 1 || (kind == Boss.WIND_UP_GENERAL && move() == 2);
            float heading = committed ? sweep
                    : MathUtils.atan2Deg360(targetY(world) - pos.y, targetX(world) - pos.x);
            pattern.fire(world, this, kind, move(), pulse, heading);
            return;
        }
        switch (kind) {
            case DUST_BUNNY -> breatheDust(world);
            case BED_MONSTER -> pressCrease(world);
            case SOCK_NINJA -> sew(world);
            case YARN_HYDRA -> pullStitch(world);
            case WIND_UP_GENERAL -> bankShot(world);
            case LINT_REGENT -> collectLevy(world);
            default -> throw new IllegalStateException(kind.name());
        }
    }

    /** Nightmares commit their axis at the pose. Only the Ninja's gold pin takes fresh aim. */
    private void nightmareBeat(GameWorld world) {
        int side = pulse % 2 == 0 ? 1 : -1;
        switch (kind) {
            case DUST_BUNNY -> {
                // A sneeze turns back on itself. Stay in the wake of a departing puff.
                for (int i = -4; i <= 4; i++) {
                    Bullet puff = shot(world, pos.x, pos.y, sweep + i * 19 + side * 6, 3.6f, Bullet.Shape.DUST_PUFF);
                    puff.life = 2.45f;
                    puff.flight = (b, w, age, dt) -> {
                        if (age >= .75f) b.color.set(accent);
                        if (age >= .95f) {
                            b.vel.scl(-1);
                            b.flight = null;
                        }
                    };
                }
            }
            case BED_MONSTER -> {
                // The teeth of a zipper interleave as the gap slides across the sheet.
                for (int i = -5; i <= 5; i++) {
                    if (i == pulse - 2 || i == pulse - 1) continue;
                    float offset = i * .38f;
                    Bullet tooth = shot(world, pos.x - MathUtils.sinDeg(sweep) * offset,
                            pos.y + MathUtils.cosDeg(sweep) * offset, sweep + i * 5, 3.55f, Bullet.Shape.SQUARE);
                    tooth.synchronizedWobble(side * 68f);
                }
            }
            case SOCK_NINJA -> {
                for (int i = 0; i < 8; i++) {
                    Bullet blade = shot(world, pos.x, pos.y, sweep + i * 45 + side * 22, 2.65f, Bullet.Shape.STAR);
                    blade.curve = side * 32;
                }
                float pin = MathUtils.atan2Deg360(targetY(world) - pos.y, targetX(world) - pos.x);
                shot(world, pos.x, pos.y, pin, 4.5f, Bullet.Shape.NEEDLE).color.set(accent);
            }
            case YARN_HYDRA -> {
                // The outer heads knit in opposite directions while the centre skips a stitch.
                for (int head = -1; head <= 1; head++) {
                    if (head == 0 && side < 0) continue;
                    for (int i = -1; i <= 1; i++) {
                        Bullet knot = shot(world, pos.x, pos.y, sweep + i * 36 + head * side * 16,
                                head == 0 ? 3.8f : 2.8f, head == 0 ? Bullet.Shape.POMPOM : Bullet.Shape.BALL);
                        BedPattern.yarnHead(knot, head);
                        knot.curve = -head * side * 28;
                        if (head == 0) knot.color.set(accent);
                    }
                }
            }
            case WIND_UP_GENERAL -> {
                // Two counter-marching wings trade a bank shot on the downbeat.
                for (int flank = -1; flank <= 1; flank += 2) {
                    for (int i = 0; i < 5; i++) {
                        float angle = sweep + flank * (10 + i * 15 + Math.abs(2 - pulse) * 10);
                        Bullet shell = shot(world, pos.x, pos.y, angle, 3.9f, Bullet.Shape.CARTRIDGE);
                        if (i == 4 && flank == side) {
                            heavyShell(shell, .082f);
                            shell.bounces = 1;
                        }
                    }
                }
            }
            case LINT_REGENT -> {
                // A five-point crown opens at the tips, then closes at the roots.
                for (int i = 0; i < 5; i++) {
                    float tip = sweep + i * 72 + pulse * 12;
                    shot(world, pos.x, pos.y, tip, 3.65f, Bullet.Shape.STAR).color.set(accent);
                    for (int edge = -1; edge <= 1; edge += 2)
                        shot(world, pos.x, pos.y, tip + edge * 19, 2.6f, Bullet.Shape.BALL).curve = -edge * 16;
                }
            }
            default -> throw new IllegalStateException(kind.name());
        }
    }

    /** The last fifth has its own tell and geometry. Lock this choice for the entire volley. */
    private void finalBeat(GameWorld world) {
        int side = pulse % 2 == 0 ? 1 : -1;
        switch (kind) {
            case DUST_BUNNY -> {
                // A cloud settles, then scatters outward from the point of the sneeze.
                for (int i = -5; i <= 5; i++) {
                    Bullet mote = shot(world, pos.x, pos.y, sweep + side * 24 + i * 5, 3.8f, Bullet.Shape.DUST_PUFF);
                    mote.accel = -5f;
                    mote.minSpeed = .55f;
                    float scatter = i * 26;
                    mote.flight = (b, w, age, dt) -> {
                        if (age >= .52f) b.color.set(accent);
                        if (age >= .77f) {
                            b.accel = 0;
                            b.vel.rotateDeg(scatter).setLength(b.maxSpeed);
                            b.flight = null;
                        }
                    };
                    mote.maxSpeed = mote.vel.len();
                }
            }
            case BED_MONSTER -> {
                // Stair steps in the quilt: each thread makes the same two right-angle folds.
                for (int i = -4; i <= 4; i++) {
                    float axis = sweep + 12 * i;
                    Bullet fold = shot(world, pos.x, pos.y, axis, 4.1f, Bullet.Shape.SQUARE);
                    Vector2 along = new Vector2(MathUtils.cosDeg(axis), MathUtils.sinDeg(axis));
                    Vector2 bend = pos.cpy().mulAdd(along, 1.65f + .18f * Math.abs(i));
                    Vector2 end = bend.cpy().add(-along.y * side * .84f, along.x * side * .84f);
                    fold.followCourse(new Vector2[]{pos.cpy(), bend, end, end.cpy().mulAdd(along, 16)});
                }
            }
            case SOCK_NINJA -> {
                // Throw the shadow first. The real needles slice through its wake on a fresh bearing.
                float aim = side > 0 ? sweep : MathUtils.atan2Deg360(targetY(world) - pos.y, targetX(world) - pos.x);
                for (int i = -4; i <= 4; i++) {
                    if (side > 0) {
                        Bullet shadow = shot(world, pos.x, pos.y, aim + i * 23, 2.45f, Bullet.Shape.STAR);
                        shadow.curve = i * -9;
                    } else {
                        Bullet blade = shot(world, pos.x, pos.y, aim + i * 15, 5.2f, Bullet.Shape.NEEDLE);
                        blade.color.set(accent);
                    }
                }
            }
            case YARN_HYDRA -> {
                // Each head ties a round loop, then feeds the loose end down the next stitch.
                int head = pulse % 3 - 1;
                for (int i = -4; i <= 4; i++) {
                    float axis = sweep + i * 24;
                    Bullet thread = shot(world, pos.x, pos.y, axis, 3.45f, Bullet.Shape.BALL);
                    BedPattern.yarnHead(thread, head);
                    Vector2[] path = new Vector2[15];
                    path[0] = thread.pos.cpy();
                    for (int j = 0; j <= 12; j++) {
                        float a = j * 30f;
                        path[j + 1] = new Vector2(1.7f + .4f * MathUtils.sinDeg(a),
                                side * .4f * (1 - MathUtils.cosDeg(a))).rotateDeg(axis).add(path[0]);
                    }
                    path[14] = new Vector2(16, 0).rotateDeg(axis).add(path[0]);
                    thread.followCourse(path);
                }
            }
            case WIND_UP_GENERAL -> {
                // Every third cog slips a tooth: fast, slow, missing, then the next file takes over.
                for (int i = 0; i < 24; i++) {
                    int tooth = (i + pulse) % 3;
                    if (tooth == 2) continue;
                    Bullet gear = shot(world, pos.x, pos.y, sweep + i * 15 + pulse * 5,
                            tooth == 0 ? 4.6f : 2.85f, Bullet.Shape.CARTRIDGE);
                    if (tooth == 0) heavyShell(gear, .08f);
                }
            }
            case LINT_REGENT -> {
                // The four sides of a jewelled lozenge expand together. One face is always open.
                for (int face = 0; face < 4; face++) {
                    if (face == pulse) continue;
                    for (int i = -2; i <= 2; i++) {
                        float axis = sweep + 90 * face + MathUtils.atan2Deg360(i, 2.5f);
                        Bullet gem = shot(world, pos.x, pos.y, axis, Vector2.len(3.2f, i * 1.28f), Bullet.Shape.DIAMOND);
                        if (i == 0) gem.color.set(accent);
                    }
                }
            }
            default -> throw new IllegalStateException(kind.name());
        }
    }

    private void breatheDust(GameWorld world) {
        float heroX = targetX(world);
        float heroY = targetY(world);
        for (int i = pulse; i < DUST_PILES; i += 3) {
            Vector2 pile = anchors[i];
            if (!alternate() && (pile.dst(castAt) < 2f || pile.dst(heroX, heroY) < 2f)) continue;
            Vector2 start = alternate() ? pos : pile;
            float heading = alternate() ? angle(pos, pile) : angle(pile, pos);
            for (int mote = -1; mote <= 1; mote++) {
                float direction = heading + mote * 14f;
                Bullet puff = shot(world, start.x, start.y, direction, 1.9f, Bullet.Shape.DUST_PUFF);
                puff.radius = .083f;
                puff.accel = 1.45f * PROJECTILE_SPEED_BOOST;
                puff.maxSpeed = 3.7f * world.getDifficulty() * PROJECTILE_SPEED_BOOST;
            }
        }
    }

    /** A row of evenly spaced folds crosses from one edge, with room around either end. */
    private void pressCrease(GameWorld world) {
        boolean horizontal = !alternate();
        float direction = horizontal ? (target.y > Arena.now.centerY ? 270f : 90f)
                : (target.x > Arena.now.centerX ? 180f : 0f);
        float fixed = switch ((int) direction) {
            case 90 -> Arena.now.bottom + .18f;
            case 270 -> Arena.now.top - .18f;
            case 180 -> Arena.now.right - .18f;
            default -> Arena.now.left + .18f;
        };
        float center = horizontal ? target.x : target.y;
        float from = Math.max(center - 3.65f, horizontal ? Arena.now.left : Arena.now.bottom);
        float to = Math.min(center + 3.65f, horizontal ? Arena.now.right : Arena.now.top);
        float heroX = targetX(world);
        float heroY = targetY(world);
        for (float across = from + CREASE_STEP * .5f; across < to; across += CREASE_STEP) {
            float x = horizontal ? across : fixed;
            float y = horizontal ? fixed : across;
            if (castAt.dst(x, y) < 1.4f || Vector2.dst(x, y, heroX, heroY) < 1.4f) continue;
            Bullet fold = shot(world, x, y, direction, CREASE_SPEED, Bullet.Shape.SQUARE);
            fold.radius = .16f;
        }
        if (!preview) world.shake(.12f);
    }

    /** Crossed swords close on a committed target, leaving room to bait the entire sequence. */
    private void sew(GameWorld world) {
        float facing = angle(pos, target);
        for (int side = -1; side <= 1; side += 2) {
            float direction = facing + side * (36f - pulse * 18f);
            for (int pin = 0; pin < 3; pin++) {
                Bullet blade = shot(world, pos.x, pos.y, direction + side * pin * 9f,
                        3.8f - pin * .31f, Bullet.Shape.NEEDLE);
                if (pin == 0) blade.color.set(accent);
            }
        }
    }

    /** Three yarn heads pluck in succession, each spilling a curved strand and a loose knot. */
    private void pullStitch(GameWorld world) {
        float facing = angle(pos, target) + (alternate() ? 1f : -1f) * (pulse - 1) * 38f;
        for (int strand = -1; strand <= 1; strand++) {
            for (int bead = 0; bead < 2; bead++) {
                Bullet thread = shot(world, pos.x, pos.y, facing + strand * 23f, 2.5f + bead * .45f, Bullet.Shape.BALL);
                BedPattern.yarnHead(thread, pulse - 1);
                thread.curve = (alternate() ? -1f : 1f) * 16f;
            }
        }
        // The middle beat's knot rides the baited line exactly - the one throw you cannot sidestep
        // by standing still; the flanking beats throw from the heads as usual.
        boolean middle = pulse == 1;
        Bullet knot = shot(world, pos.x, pos.y,
                facing + (middle ? 0f : alternate() ? -24f : 24f), 2.9f, Bullet.Shape.POMPOM);
        if (!middle) BedPattern.yarnHead(knot, pulse - 1);
        knot.color.set(accent);
    }

    private void bankShot(GameWorld world) {
        Vector2 wall = anchors[(cycle / 4 + pulse) % 2];
        float heading = angle(pos, wall);
        for (int shellIndex = -1; shellIndex <= 1; shellIndex++) {
            Bullet shell = shot(world, pos.x, pos.y, heading + shellIndex * 9f,
                    (alternate() ? 5.6f : 4.9f) + pulse * .2f, Bullet.Shape.CARTRIDGE);
            heavyShell(shell, .082f);
            shell.bounces = alternate() ? 2 : 1;
        }
        // The drum answers each bank with a direct salute aimed at the position committed during wind-up.
        float salute = angle(pos, target);
        for (int file = -3; file <= 3; file++) {
            float across = file * .08f;
            float x = pos.x - MathUtils.sinDeg(salute) * across;
            float y = pos.y + MathUtils.cosDeg(salute) * across;
            Bullet star = shot(world, x, y, salute + file * 12f, 4.3f, Bullet.Shape.STAR);
            star.synchronizedWobble(pulse % 2 == 0 ? 80f : -80f);
        }
    }

    void heavyShell(Bullet shell, float radius) {
        shell.color.set(accent);
        shell.radius = radius;
        shell.vel.scl(BLUE_SHELL_SPEED);
        shell.accel *= BLUE_SHELL_SPEED * PROJECTILE_SPEED_BOOST;
        shell.maxSpeed *= BLUE_SHELL_SPEED * PROJECTILE_SPEED_BOOST;
    }

    /** One row of buttons from each end of the room per beat, alternating axes. */
    private void collectLevy(GameWorld world) {
        boolean vertical = levyVertical(pulse);
        float center = levyCenter(pulse);
        float from = vertical ? Arena.now.bottom : Arena.now.left;
        float to = vertical ? Arena.now.top : Arena.now.right;
        float direct = vertical ? 90f : 0f;
        float heroX = targetX(world);
        float heroY = targetY(world);
        for (int slot = 0; slot < LEVY_SLOTS; slot++) {
            float through = center + levySlot(slot);
            for (int side = 0; side < 2; side++) {
                float origin = side == 0 ? from + 0.17f : to - 0.17f;
                float direction = side == 0 ? direct : direct + 180f;
                float x = vertical ? through : origin, y = vertical ? origin : through;
                if (castAt.dst(x, y) < 1.4f || Vector2.dst(x, y, heroX, heroY) < 1.4f) continue;
                Bullet button = shot(world, x, y, direction, 3.0f + pulse * .3f, Bullet.Shape.BALL);
            }
        }
    }

    private boolean levyVertical(int beat) {
        return (cycle / attacksInCycle(kind) + beat) % 2 == 0;
    }

    private float levyCenter(int beat) {
        return levyVertical(beat) ? target.x : target.y;
    }

    private float levySlot(int slot) {
        return MathUtils.lerp(-LEVY_HALF_WIDTH, LEVY_HALF_WIDTH, slot / (float) (LEVY_SLOTS - 1));
    }

    private Bullet shot(GameWorld world, float x, float y, float direction, float speed, Bullet.Shape shape) {
        if (preview) {
            warnings.add(new WarningLane(new AttackWarning(x, y, direction, Float.POSITIVE_INFINITY), pulse));
            return previewShot;
        }
        Bullet b = spawnShot(world, x, y, direction, speed);
        b.shape = shape;
        b.color.set(warning);
        return b;
    }

    Bullet spawnShot(GameWorld world, float x, float y, float direction, float speed) {
        Bullet shot = world.spawnEnemyBullet(x, y, direction, speed * world.getDifficulty() * PROJECTILE_SPEED_BOOST * (nightmare ? 1.12f : 1f));
        incoming.add(shot);
        return shot;
    }

    /** Where the bait stood when this attack was prepared - blooms close in on it. */
    float baitX() {
        return castAt.x;
    }

    float baitY() {
        return castAt.y;
    }

    private static float angle(Vector2 a, Vector2 b) {
        return MathUtils.atan2Deg360(b.y - a.y, b.x - a.x);
    }

    @Override
    public void collectAttackWarnings(Array<AttackWarning> out) {
        if (!alive) return;
        // Lanes stay readable through the recovery after the final beat: the bullets they
        // announced are in flight, so the marked lanes still describe real danger.
        for (WarningLane warning : warnings) {
            if (warning.beat == pulse && !(cutStarted && warning.lane.halfWidth() > 0f)) out.add(warning.lane);
        }
    }

    /** Announced remote lanes and arrows tracking actual off-screen projectiles. */
    @Override
    public void drawOverlay(SpriteBatch b, Draw d, Rectangle view) {
        if (phase == Phase.ATTACK) {
            for (WarningLane warning : warnings) {
                if (warning.beat != pulse) continue;
                AttackWarning lane = warning.lane;
                if (lane.halfWidth() <= 0f || !cutStarted) {
                    drawWarningLane(b, d, view, lane.x(), lane.y(), lane.heading(), clock);
                }
            }
        }
        for (int i = incoming.size - 1; i >= 0; i--) {
            Bullet shot = incoming.get(i);
            boolean onScreen = shot.pos.x > view.x && shot.pos.x < view.x + view.width
                    && shot.pos.y > view.y && shot.pos.y < view.y + view.height;
            if (!shot.alive) {
                incoming.removeIndex(i);
                continue;
            }
            if (!onScreen) incomingArrow(b, d, view, shot);
        }
    }

    @Override
    public void drawPortrait(SpriteBatch b, Draw d, float aim) {
        float size = kind == Boss.WIND_UP_GENERAL ? 2.17f : 2.38f;
        d.bosses.draw(b, art, pos.x, pos.y, size, size, false, false, Color.WHITE);
    }

    /** Atlas pose zero is the portrait. The Hydra has a separate pluck pose per head. */
    private int artPose() {
        if (phase == Phase.CUT) return 2;
        if (kind == Boss.WIND_UP_GENERAL && recoil > .65f) return 2;
        if (phase != Phase.ATTACK || recoil > .7f) return 0;
        if (pulse == 0 && timer > windUp() * .75f) return 0;
        if (nightmare) return 1;
        return switch (kind) {
            case SOCK_NINJA -> isCutAttack() && !cutStarted ? 1 : 0;
            case YARN_HYDRA -> move() == 2 ? 0 : 1 + pulse % 3;
            case LINT_REGENT -> move() == 1 || move() == 2 ? 1 : 0;
            case DUST_BUNNY -> move() == 0 || move() == 1 || move() == 4 ? 1 : 0;
            default -> 1;
        };
    }

    @Override
    protected void drawBody(SpriteBatch b, Draw d) {
        float breath = 0.036f * MathUtils.sin(clock * 3.6f);
        float charge = phase == Phase.ATTACK && pulse == 0 ? MathUtils.clamp(1f - timer / windUp(), 0f, 1f) : 0f;
        float stretch = switch (kind) {
            case DUST_BUNNY -> -.22f;
            case BED_MONSTER -> .24f;
            case LINT_REGENT -> .14f;
            default -> -.06f;
        } * charge;
        float lean = recoil * 5f;
        lean -= (kind == Boss.SOCK_NINJA ? 14f : 6f) * charge;
        // Hydra projectiles always emerge in world left/centre/right order.
        float facing = isCutAttack() && (phase == Phase.CUT || phase == Phase.ATTACK)
                ? angle(pos, cutEnd) : aimAngle;
        if (phase == Phase.ATTACK && move() == 1) {
            if (kind == Boss.WIND_UP_GENERAL) facing = BedPattern.rankHeading(sweep, pulse);
            if (kind == Boss.LINT_REGENT || kind == Boss.YARN_HYDRA) facing = sweep;
        }
        boolean raisingStar = phase == Phase.ATTACK && pulse == 0 && regentStar(kind, move());
        if (raisingStar) facing = sweep;
        boolean flip = kind != Boss.YARN_HYDRA && MathUtils.cosDeg(facing) < -.16f;
        float width = (kind == Boss.SOCK_NINJA ? 2.53f : 2.93f) - stretch * .55f;
        d.bosses.drawLooking(b, art, pos.x, pos.y + 0.53f + breath + recoil * 0.085f, width,
                3.05f + breath + stretch, flip ? -lean : lean, flip, nightmare ? (finalNightmare ? Color.PINK : MIDNIGHT) : Color.WHITE, isCutAttack() ? aimAngle : facing, artPose());
        if (nightmare) {
            for (int i = 0; i < 3; i++) {
                float a = clock * 3 + i * MathUtils.PI2 / 3;
                d.shape(b, d.star, pos.x + .7f * MathUtils.cos(a), pos.y + 1.65f + .18f * MathUtils.sin(a),
                        .11f + .05f * charge, clock * 90, accent, 1f);
            }
        }
        if (raisingStar) {
            float x = pos.x + (flip ? -.58f : .58f);
            float y = pos.y + .28f + .88f * charge + breath;
            float r = .18f + .08f * charge;
            d.shape(b, d.star, x, y, r * 1.22f, 0f, Color.BLACK, 1f);
            d.shape(b, d.star, x, y, r, 0f, accent, 1f);
            d.shape(b, d.star, x, y, r * .45f, 0f, Color.WHITE, 1f);
        }
    }
}
