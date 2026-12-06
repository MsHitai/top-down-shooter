package com.trush.game.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.trush.game.objects.Bullet;
import com.trush.game.world.Arena;
import com.trush.game.world.GameWorld;

import static com.trush.game.enemy.BedBoss.PROJECTILE_SPEED_BOOST;
import static com.trush.game.objects.Bullet.Shape.*;

/**
 * Each resident has its own projectile grammar - no move is shared between residents.
 * Each beat releases one readable formation. Most formations lock their aim,
 * giving the player time to move around or between the shots.
 */
final class BedPattern {
    /** Non-committed turns swing after the hero like the Traffic Light's green streams -
     * slow enough to outrun by circling, too fast to stand still in. */
    private static final float SWING_PER_BEAT = 18f;
    private static final float[] GENERAL_RANK_OFFSETS = {0f, -48f, 48f, 180f};

    private final Color color;
    private final Color accent;
    private final Vector2[] fortAnchor = {new Vector2(), new Vector2()};
    private float formationAim;
    /** Which side of the lane the clothesline's gap sits on; it flips every attack. */
    private int curtainSide = 1;

    BedPattern(Color color, Color accent) {
        this.color = color;
        this.accent = accent;
    }

    void fire(GameWorld world, BedBoss boss, Boss kind, int move, int beat, float aim) {
        boolean committedWall = move == 2 && (kind == Boss.DUST_BUNNY || kind == Boss.BED_MONSTER);
        boolean committedFinisher = move == (kind == Boss.LINT_REGENT ? 2 : 3)
                || kind == Boss.WIND_UP_GENERAL && move == 4;
        if (beat == 0) formationAim = aim;
        else if (kind != Boss.SOCK_NINJA && !committedFinisher && !committedWall) {
            // The ninja's sweeps and everyone's finishers stay on the baited line; the
            // middle moves' fronts hunt, capped.
            float diff = ((aim - formationAim + 540f) % 360f) - 180f;
            formationAim += MathUtils.clamp(diff, -SWING_PER_BEAT, SWING_PER_BEAT);
        }
        switch (kind) {
            case DUST_BUNNY -> dust(world, boss, move, beat, aim);
            case BED_MONSTER -> sheet(world, boss, move, beat, aim);
            case SOCK_NINJA -> blades(world, boss, move, beat, aim);
            case YARN_HYDRA -> yarn(world, boss, move, beat, aim);
            case WIND_UP_GENERAL -> clockwork(world, boss, move, beat);
            case LINT_REGENT -> royalty(world, boss, move, beat);
            default -> throw new IllegalArgumentException(kind.name());
        }
    }

    private void dust(GameWorld w, BedBoss b, int move, int beat, float aim) {
        if (move == 1) {
            // Every sneeze threads the same seven lanes after the faster opening puff.
            for (int puff = -3; puff <= 3; puff++) {
                launch(w, b, formationAim + puff * 15f, beat == 0 ? 2.7f : 2.5f, DUST_PUFF);
            }
        } else if (move == 2) {
            // Clinging lintels hang briefly off the bunny before sweeping along the baited lane.
            float lane = formationAim;
            float x = b.pos.x + MathUtils.cosDeg(lane) * 1.9f;
            float y = b.pos.y + MathUtils.sinDeg(lane) * 1.9f;
            for (int i = -4; i <= 4; i++) {
                float px = x - MathUtils.sinDeg(lane) * i * .6f;
                float py = y + MathUtils.cosDeg(lane) * i * .6f;
                if (!Arena.now.contains(px, py, .1f)) continue;
                Bullet puff = launchAt(w, b, px, py, lane, .05f, DUST_PUFF);
                puff.accel = 6f * PROJECTILE_SPEED_BOOST;
                puff.maxSpeed = 2.5f * w.getDifficulty() * PROJECTILE_SPEED_BOOST;
            }
        } else if (move == 4) {
            // The sneeze cone: a tight puff cone sweeping across the bait, beat by beat.
            for (int puff = -3; puff <= 3; puff++) {
                Bullet cone = launch(w, b, formationAim + (beat - 2) * 40f + puff * 8f, 2.4f, DUST_PUFF);
                cone.curve = (beat - 2) * 12f;
            }
        } else {
            // The tumble: heavy clumps read the walk - the bunny lobs where you are going.
            float base = beat == 0 ? formationAim
                    : b.leadAngle(w, 3.3f * w.getDifficulty() * PROJECTILE_SPEED_BOOST, .6f);
            float lane = base + (beat == 0 ? 0f : (beat - 2) * 55f);
            Bullet clump = launch(w, b, lane, 3.3f, POMPOM);
            heavy(clump, .19f);
            clump.accel = (b.isEnraged() ? 2.9f : 2.2f) * PROJECTILE_SPEED_BOOST;
            clump.maxSpeed = 6.8f * w.getDifficulty() * PROJECTILE_SPEED_BOOST;
            for (int side = -1; side <= 1; side += 2) {
                for (int crumb = 1; crumb <= 2; crumb++) {
                    Bullet spark = launch(w, b, lane + side * (14f + crumb * 13f), 2.6f, DIAMOND);
                    spark.curve = side * 12f;
                }
            }
        }
    }

    private void sheet(GameWorld w, BedBoss b, int move, int beat, float aim) {
        if (move == 1) {
            // Pleats flare out, then fold back. One inside fold lifts on the return beat.
            float turn = beat % 2 == 0 ? 13f : -5f;
            for (int side = -1; side <= 1; side += 2) {
                for (int fold = 0; fold < 4; fold++) {
                    if (beat % 2 != 0 && fold == 0 && side < 0) continue;
                    Bullet panel = launch(w, b, formationAim + turn * side, 3.5f, SQUARE);
                    offset(panel, formationAim, side * (.36f + fold * .38f), -fold * .10f);
                }
            }
        } else if (move == 2) {
            // A line of folds rides the baited lane, with trailing corners curling inward.
            for (int post = -2; post <= 2; post++) {
                Bullet fold = launch(w, b, formationAim, 2.8f, SQUARE);
                offset(fold, formationAim, post * .6f, 1f);
            }
            for (int side = -1; side <= 1; side += 2) {
                Bullet corner = launch(w, b, formationAim, 2.8f, SQUARE);
                offset(corner, formationAim, side * 1.2f, .45f);
                corner.curve = -side * 10f; // the sheet wraps as it travels
            }
        } else if (move == 4) {
            // Opposite quarters of the mattress spring up together. The fast
            // and slow quarters trade places with each expanding ring.
            for (int fold = 0; fold < 20; fold++) {
                float heading = formationAim + fold * 18f + beat * 9f;
                boolean crest = (fold / 5 + beat) % 2 == 0;
                Bullet wave = launch(w, b, heading, crest ? 3.9f : 2.7f, SQUARE);
                wave.radius = crest ? .13f : .085f;
            }
        } else {
            // Pillow fort: pillows are lobbed to spots around the bait, land and lie
            // there a beat, then the feathers bloom around each pillow.
            if (beat % 2 == 0) {
                for (int side = -1; side <= 1; side += 2) {
                    float heading = aim + side * 40f;
                    fortAnchor[(beat / 2 + (side + 1) / 2) % 2].set(
                            b.baitX() + MathUtils.cosDeg(heading) * 1.9f,
                            b.baitY() + MathUtils.sinDeg(heading) * 1.9f);
                    Bullet pillow = launch(w, b, heading, 4.1f, PILLOW);
                    pillow.accel = -3.4f * PROJECTILE_SPEED_BOOST;
                    heavy(pillow, .145f);
                    pillow.life = 2.6f;
                }
            } else {
                for (int anchor = 0; anchor < 2; anchor++) {
                    Vector2 spot = fortAnchor[anchor];
                    if (!Arena.now.contains(spot.x, spot.y, .1f)) continue;
                    for (int feather = 0; feather < 5; feather++) {
                        Bullet loose = launchAt(w, b, spot.x, spot.y,
                                aim + anchor * 180f + feather * 72f, .05f, FEATHER);
                        loose.accel = 4.5f * PROJECTILE_SPEED_BOOST;
                        loose.maxSpeed = 2.3f * w.getDifficulty() * PROJECTILE_SPEED_BOOST;
                    }
                }
            }
        }
    }

    private void blades(GameWorld w, BedBoss b, int move, int beat, float aim) {
        if (move == 1) {
            // Six paired shuriken sweep the pinwheel, offset so the baited line falls
            // between the arms - readable from any range.
            for (int arm = 0; arm < 6; arm++) {
                float heading = formationAim + 30f + arm * 60f + beat * 20f;
                for (int edge = -1; edge <= 1; edge += 2) {
                    launch(w, b, heading + edge * 15f, 3.1f, NEEDLE);
                }
            }
        } else if (move == 2) {
            // Scissors close across the original line. The outside stays open.
            for (int side = -1; side <= 1; side += 2) {
                float blade = formationAim + side * (42f - beat * 17f);
                launch(w, b, blade, 3.6f, NEEDLE).color.set(accent);
                launch(w, b, blade + side * 10f, 2.8f, NEEDLE);
                launch(w, b, blade + side * 20f, 2.2f, NEEDLE);
                Bullet sock = launch(w, b, blade + side * 31f, 1.75f, SOCK);
                sock.curve = -side * 10f;
            }
        } else if (move == 4) {
            // The needle web: one needle per bearing, tightening turn by turn.
            for (int spoke = 0; spoke < 8; spoke++) {
                launch(w, b, formationAim + spoke * 45f + beat * 22.5f, 2.6f, NEEDLE);
            }
        } else {
            // The clothesline rides the baited heading, with a sock flicking off one flank.
            // The scissor fans follow the curtains.
            if (beat < 2) {
                if (beat == 0) curtainSide = -curtainSide;
                for (int i = 0; i < 6; i++) {
                    float slot = i - 2.5f;
                    Bullet needle = launch(w, b, formationAim, 2.8f, NEEDLE);
                    offset(needle, formationAim, slot * .6f, -Math.abs(slot) * .12f);
                    if (Math.abs(slot) < 1f) needle.color.set(accent);
                }
                Bullet sock = launch(w, b, formationAim - curtainSide * 26f, 2.2f, SOCK);
                sock.curve = curtainSide * 14f;
            } else {
                float swing = beat == 2 ? 25f : -25f;
                for (int pin = -2; pin <= 2; pin++) {
                    Bullet needle = launch(w, b, formationAim + swing + (beat == 2 ? pin : -pin) * 14f,
                            pin == 0 ? 3.4f : 2.9f, NEEDLE);
                    if (pin == 0) needle.color.set(accent);
                }
            }
        }
    }

    private void yarn(GameWorld w, BedBoss b, int move, int beat, float aim) {
        // The three heads take turns; longer turns wrap back to the first head.
        int head = beat % 3 - 1;
        // Heads step by one bead spacing, so every fan keeps a bead on the baited line.
        float facing = formationAim + head * 28f;
        if (move == 1) {
            // The active head casts an open stitch. The two legs curl back towards
            // one another while the contrasting shuttle runs straight between them.
            for (int side = -1; side <= 1; side += 2) {
                for (int bead = 0; bead < 3; bead++) {
                    Bullet strand = launch(w, b, facing + side * (18f + bead * 13f),
                            3.6f - bead * .4f, BALL);
                    yarnHead(strand, head);
                    strand.curve = -side * 23f;
                }
            }
            Bullet shuttle = launch(w, b, facing, 3.9f, POMPOM);
            yarnHead(shuttle, head);
            heavy(shuttle, .13f);
        } else if (move == 2) {
            // Full loops of evenly spaced beads rotate as they expand across the floor.
            float start = aim + 150f + beat * 55f;
            for (int i = 0; i < 19; i++) {
                Bullet bead = launch(w, b, start + 360f * i / 19f, 2.1f, BALL);
                bead.curve = beat % 2 == 0 ? 8f : -8f;
            }
        } else if (move == 4) {
            // The braid: two strands weave over and under, crossing on the bait.
            for (int side = -1; side <= 1; side += 2) {
                for (int bead = 0; bead < 3; bead++) {
                    Bullet strand = launch(w, b, formationAim + side * (7f + bead * 14f), 2.4f, BALL);
                    yarnHead(strand, head);
                    strand.curve = side * -16f;
                }
            }
        } else {
            // The heads trade a heavy knot down the line - the one throw that reads your
            // walk - while the head on duty sweeps the flanks with beads.
            float lane = beat == 0 ? formationAim
                    : b.leadAngle(w, 3.1f * w.getDifficulty() * PROJECTILE_SPEED_BOOST, .5f);
            Bullet knot = launch(w, b, lane, 3.1f, POMPOM);
            heavy(knot, .14f);
            for (int bead = -3; bead <= 3; bead++) {
                Bullet thread = launch(w, b, facing + bead * 22f, 2.7f, BALL);
                yarnHead(thread, head);
                thread.curve = head * 16f;
            }
        }
    }

    private void clockwork(GameWorld w, BedBoss b, int move, int beat) {
        if (move == 1) {
            marchRanks(w, b, rankHeading(formationAim, beat));
        } else if (move == 2) {
            // Advance by half a tooth each beat, so the previous gap becomes a spoke.
            for (int tick = 0; tick < 14; tick++) {
                Bullet tickShot = launch(w, b, formationAim + (tick + beat * .5f) * (360f / 14f), 4.4f, STAR);
                tickShot.radius = .12f;
                tickShot.synchronizedWobble(beat % 2 == 0 ? 150f : -150f);
            }
        } else if (move == 4) {
            // The stars sway to a common drumbeat. A missing file leaves a
            // broad passage that turns with them all the way across the bed.
            if (beat % 2 == 0) formationAim = b.leadAngle(w, 4f * w.getDifficulty(), .75f);
            float base = formationAim;
            int door = beat < 3 ? -1 : 1;
            for (int file = -5; file <= 5; file++) {
                if (file == door) continue;
                Bullet star = launch(w, b, base + file * 12f, 4f, STAR);
                star.synchronizedWobble(165f);
                star.radius = .13f;
            }
        } else {
            // The battery aims once per three-beat phrase. Only the outside files
            // bank off the walls. The two-file doorway shifts for the second phrase.
            if (beat % 3 == 0) formationAim = b.leadAngle(w, 4.1f * w.getDifficulty(), .8f);
            float heading = formationAim;
            int gate = beat < 3 ? -1 : 0;
            for (int file = -5; file <= 5; file++) {
                if (file == gate || file == gate + 1) continue;
                Bullet shell = launch(w, b, heading + file * 10f, 4.1f, CARTRIDGE);
                offset(shell, heading, file * .25f, -.10f * Math.abs(file));
                shell.accel = 1.4f;
                shell.maxSpeed = 4.6f * w.getDifficulty();
                shell.bounces = Math.abs(file) >= 2 ? 1 : 0;
                b.heavyShell(shell, .15f);
            }
        }
    }

    static float rankHeading(float opening, int beat) {
        return opening + GENERAL_RANK_OFFSETS[beat];
    }

    private void marchRanks(GameWorld world, BedBoss boss, float heading) {
        Vector2 forward = new Vector2(MathUtils.cosDeg(heading), MathUtils.sinDeg(heading));
        Vector2 across = new Vector2(-forward.y, forward.x);
        Arena arena = Arena.now;
        float wallX = (forward.x > 0f ? arena.right - boss.pos.x : boss.pos.x - arena.left) / Math.abs(forward.x);
        float wallY = (forward.y > 0f ? arena.top - boss.pos.y : boss.pos.y - arena.bottom) / Math.abs(forward.y);
        // Lean toward the first wall across the front so even a square-on charge peels away.
        float lean = Math.copySign(.28f, wallX < wallY ? across.x * forward.x : across.y * forward.y);
        float travel = Vector2.len(arena.worldW, arena.worldH) + 1f;
        float chargeDistance = 2.4f;
        float foldFraction = .4f;
        int steps = 15;
        float foldSpeedScale = 1.05f;
        float stepDistance = chargeDistance / (steps * foldSpeedScale);
        int tiltSteps = 6;
        float chargeScale = 2.1f;
        // Blend a steady advance with a fourth-power ramp so the line reaches
        // charge speed at the join, even with the shorter fold timing.
        float marchScale = (4f - chargeScale / foldSpeedScale) / 3f;
        for (int rank = 0; rank < 3; rank++) {
            for (int column = 0; column < 4; column++) {
                float slot = column - 1.5f;
                float file = slot * .24f;
                float lineSlot = (slot + Math.copySign(2f * rank, slot)) * .18f;
                Vector2[] course = new Vector2[steps + tiltSteps + 2];
                for (int step = 0; step <= steps; step++) {
                    float progress = step / (float) steps;
                    float square = progress * progress;
                    float fold = Math.min(progress / foldFraction, 1f);
                    float spread = fold * fold * (3f - 2f * fold);
                    float advance = MathUtils.lerp(square * square, progress, marchScale);
                    float depth = advance * chargeDistance - (1f - spread) * rank * .32f;
                    course[step] = boss.pos.cpy().mulAdd(forward, depth)
                            .mulAdd(across, MathUtils.lerp(file, lineSlot, spread));
                }
                // Tip the joined line as it charges, then keep the stagger through the wall.
                for (int step = 1; step <= tiltSteps; step++) {
                    float depth = chargeScale * stepDistance * step + lean * lineSlot * step / tiltSteps;
                    course[steps + step] = course[steps].cpy().mulAdd(forward, depth);
                }
                course[steps + tiltSteps + 1] = course[steps + tiltSteps].cpy().mulAdd(forward, travel);
                Vector2 start = course[0];
                Bullet soldier = launchAt(world, boss, start.x, start.y, heading, 1.9f, SQUARE);
                soldier.followCourse(course, stepDistance, chargeScale);
            }
        }
    }

    private void royalty(GameWorld w, BedBoss b, int move, int beat) {
        if (move == 1) {
            // Leave a walking lane on each side of the central star.
            int side = beat % 2 == 0 ? -1 : 1;
            float bearing = formationAim + side * 22f;
            for (int slot = -4; slot <= 4; slot++) {
                if (Math.abs(slot) <= 1) continue;
                Bullet button = launch(w, b, bearing + slot * 5f, 4.1f, BALL);
                offset(button, bearing, slot * .32f, -Math.abs(slot) * .12f);
            }
            Bullet collector = launch(w, b, bearing, 4.2f, STAR);
            heavy(collector, .14f);
        } else if (move == 3) {
            // The sceptre sweeps a broad arc across the opening bearing.
            for (int jewel = -6; jewel <= 6; jewel++) {
                Bullet arc = launch(w, b, formationAim + (beat - 2) * 20f + jewel * 11f, 3.6f,
                        jewel % 2 == 0 ? DIAMOND : BALL);
                arc.curve = beat * 6f;
            }
        } else {
            // The taut necklace snaps to alternating sides. A seal marks the tip;
            // two strings of links curl behind it, enclosing an eye-shaped gap.
            int side = beat % 2 == 0 ? -1 : 1;
            float bearing = formationAim + side * 28f;
            Bullet seal = launch(w, b, bearing, 4.1f, STAR);
            heavy(seal, .14f);
            for (int string = -1; string <= 1; string += 2) {
                for (int link = 2; link <= 4; link++) {
                    Bullet bead = launch(w, b, bearing + string * link * 11f, 3.9f - link * .18f, BALL);
                    bead.curve = -string * 12f;
                }
            }
        }
    }

    /** Accent colour and size mark the pattern-breakers. */
    private void heavy(Bullet shot, float radius) {
        shot.color.set(accent);
        shot.radius = radius;
    }

    static void yarnHead(Bullet bullet, int head) {
        bullet.pos.add(head * .65f, head == 0 ? .4f : 1.05f);
        bullet.prev.set(bullet.pos);
    }

    /** Shift a coherent formation in its local frame, keeping collision history at its origin. */
    private static void offset(Bullet b, float heading, float across, float along) {
        b.pos.add(MathUtils.cosDeg(heading) * along - MathUtils.sinDeg(heading) * across,
                MathUtils.sinDeg(heading) * along + MathUtils.cosDeg(heading) * across);
        b.prev.set(b.pos);
    }

    private Bullet launch(GameWorld world, BedBoss boss, float heading, float speed, Bullet.Shape shape) {
        return launchAt(world, boss, boss.pos.x, boss.pos.y, heading, speed, shape);
    }

    private Bullet launchAt(GameWorld world, BedBoss boss, float x, float y, float heading,
                            float speed, Bullet.Shape shape) {
        Bullet b = boss.spawnShot(world, x, y, heading, speed * (boss.isEnraged() ? 1.12f : 1f));
        b.color.set(color);
        b.shape = shape;
        return b;
    }
}
