package com.trush.game.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;
import com.trush.game.enemy.Boss;
import com.trush.game.objects.Bullet;
import com.trush.game.player.Hero;
import com.trush.game.world.Dream.Rule;

/** The contents of the hero's pockets for one trip under the bed. */
public final class BedRun {
    public enum Toy {
        YO_YO("YO-YO", "Plain shots pierce and return to your hand", null),
        SOLDIER("TOY SOLDIER", "Fires a twin for every third plain bullet", null),
        BALL("RUBBER BALL", Rule.BOUNCY.description, Rule.BOUNCY),
        COIN_BANK("PIGGY BANK", Rule.GOLD_RUSH.description, Rule.GOLD_RUSH),
        SPRINGS("SPRING SHOES", Rule.MOON_BOOTS.description, Rule.MOON_BOOTS),
        BEAR("TEDDY BEAR", Rule.SOFT_LANDING.description, Rule.SOFT_LANDING),
        HOLSTER("COWBOY HAT", Rule.QUICK_DRAW.description, Rule.QUICK_DRAW);

        public final String title;
        public final String description;
        final Rule effect;

        Toy(String title, String description, Rule effect) {
            this.title = title;
            this.description = description;
            this.effect = effect;
        }
    }

    public enum Curse {
        SPEED(Rule.FAST_FORWARD, false), DARK(Rule.LIGHTS_OUT, true),
        RELOAD(Rule.SLOW_RELOAD, true), BLANKS(Rule.SMALL_BLANKS, false);

        public final Rule rule;
        public final boolean extraToy;

        Curse(Rule rule, boolean extraToy) {
            this.rule = rule;
            this.extraToy = extraToy;
        }
    }

    public final Array<Toy> toys = new Array<>();
    private int soldierShots;

    BedRun copy() {
        BedRun next = new BedRun();
        next.toys.addAll(toys);
        next.soldierShots = soldierShots;
        return next;
    }

    public Array<Toy> offer() {
        Array<Toy> pool = new Array<>(Toy.values());
        pool.removeAll(toys, true);
        pool.shuffle();
        pool.truncate(3);
        return pool;
    }

    public static Curse[] curses(int floor) {
        return switch (floor) {
            case 2 -> new Curse[]{Curse.SPEED, Curse.DARK};
            case 3 -> new Curse[]{Curse.RELOAD, Curse.BLANKS};
            default -> throw new IllegalArgumentException("No curse on floor " + floor);
        };
    }

    public static String title(int floor) {
        return switch (floor) {
            case 1 -> "THE DUSTLANDS";
            case 2 -> "LOST & FOUND";
            case 3 -> "THE DEEP DARK";
            default -> throw new IllegalArgumentException("Unknown bed floor " + floor);
        };
    }

    // Stand-ins until the first two floors have their own bosses.
    static Boss boss(int floor, Hero hero) {
        Boss finale = Boss.underBed(hero);
        return switch (floor) {
            case 1 -> finale == Boss.DUST_BUNNY ? Boss.YARN_HYDRA : Boss.DUST_BUNNY;
            case 2 -> finale == Boss.WIND_UP_GENERAL ? Boss.SOCK_NINJA : Boss.WIND_UP_GENERAL;
            default -> finale;
        };
    }

    boolean grants(Rule rule) {
        for (int i = 0; i < toys.size; i++) if (toys.get(i).effect == rule) return true;
        return false;
    }

    /** Apply both toys to ordinary projectiles without recursively counting the soldier's shot. */
    Bullet fire(Bullet shot) {
        if (shot.disco > 0 || shot.rebounds || shot.pinwheelTarget != null || shot.vel.isZero()) return null;
        Bullet twin = null;
        if (toys.contains(Toy.SOLDIER, true) && ++soldierShots == 3) {
            soldierShots = 0;
            twin = new Bullet(true, shot.pos.x, shot.pos.y, shot.vel.angleDeg() + 4f,
                    shot.vel.len(), shot.radius, shot.damage, Color.GOLD);
            twin.weaponName = shot.weaponName;
            twin.life = shot.life;
            twin.delay = shot.delay;
            twin.piercing = shot.piercing;
            twin.bounces = shot.bounces;
            twin.homing = shot.homing;
            twin.sweepFrom(shot.prev.x, shot.prev.y);
        }
        if (toys.contains(Toy.YO_YO, true)) {
            windUp(shot);
            if (twin != null) windUp(twin);
        }
        return twin;
    }

    private static void windUp(Bullet shot) {
        shot.boomerang = shot.piercing = true;
        shot.maxSpeed = Math.max(shot.maxSpeed, shot.vel.len());
        shot.minSpeed = .35f;
        shot.accel = -shot.vel.len2() / 8f; // turn at roughly four units
        shot.life = Math.max(shot.life, 4f);
    }
}
