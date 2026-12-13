package com.trush.game.world;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.trush.game.objects.Prop.Kind;

/** Each place deals its layouts without replacement. Bosses keep their own arenas. */
enum BedFloor {
    DUSTLANDS("THE DUSTLANDS", "under_bed", "dust_honey", "dust_oak",
            Kind.BED_LEG, Kind.SLIPPER, Kind.PICTURE_BOOK, Kind.SPOOL, Kind.TOY_BLOCK,
            // A clear runway between slippers for the relay.
            layout(".T.......T...", ".....B.......", "...P.........", ".........C..."),
            layout("..P.......P..", "....T........", "........H....", "............."),
            layout(".C........B..", "......P......", "...T.........", ".........P..."),
            layout(".H.......C...", "....B....P...", ".............", "....P........"),
            layout("...P.....P...", ".............", ".B......T....", ".....C.......")),
    LOST_FOUND("LOST & FOUND", "lost_found", "toy_bay", "toy_rack",
            Kind.TOY_TOWER, Kind.CABLE_COIL, Kind.PICTURE_BOOK, Kind.GAME_DIE, Kind.TOY_BLOCK,
            // The toy box has a central court with raised corner towers.
            layout("..PC.....CP..", "..B.......B..", ".............", "............."),
            layout("..BB.....C...", ".....P...P...", ".T...........", "........C...."),
            layout(".C......P....", "...P....B....", ".....C....T..", "............."),
            layout("..T......BB..", "......C......", "...P.....P...", "............."),
            layout(".P.......H...", ".C...T.......", "........B....", "...P.........")),
    DEEP_DARK("THE DEEP DARK", "deep_dark", "dark_veil", "dark_hollow",
            Kind.MOON_LANTERN, Kind.SHADOW_CASE, Kind.SHADOW_CASE, Kind.WAX_STUMP, Kind.SPOOL,
            // Keep the reunion's middle open for the two socks to meet.
            layout(".P.B.....B.P.", ".............", "..T..........", "............."),
            layout("....B...B....", "..P.......P..", "......T......", "............."),
            layout("...T......C..", "........P....", "....B........", "..P.........."),
            layout("..B.......B..", ".....P.......", ".T.......C...", ".........P..."),
            layout(".P........T..", "...B.........", ".......P.....", "....C........"));

    final String title;
    final String music;
    final String bossMusic;
    private final String base, alternate;
    private final Kind pillar, table, bale, barrel, crate;
    private final String[][] layouts;

    BedFloor(String title, String music, String base, String alternate, Kind pillar, Kind table,
             Kind bale, Kind barrel, Kind crate, String[]... layouts) {
        this.title = title;
        this.music = music;
        this.bossMusic = "boss_" + music;
        this.base = base;
        this.alternate = alternate;
        this.pillar = pillar;
        this.table = table;
        this.bale = bale;
        this.barrel = barrel;
        this.crate = crate;
        this.layouts = layouts;
    }

    static BedFloor at(int floor) {
        return values()[floor - 1];
    }

    Kind prop(char cell) {
        return switch (cell) {
            case 'P' -> pillar;
            case 'T' -> table;
            case 'H', 'K' -> bale;
            case 'B' -> barrel;
            case 'C' -> crate;
            default -> null;
        };
    }

    void furnish(StageMap map) {
        Array<String[]> deck = new Array<>(layouts);
        String[] special = deck.removeIndex(0);
        deck.shuffle();
        int colour = MathUtils.random(1);
        for (Room r : map.rooms) {
            if (r.type == Room.Type.BOSS) continue;
            r.bedFloor = this;
            r.theme = r.type == Room.Type.TREASURE ? alternate : base;
            if (r.type != Room.Type.COMBAT) continue;
            r.theme = colour++ % 2 == 0 ? base : alternate;
            for (int d = 0; d < 4; d++) {
                if (r.doors[d] && map.neighbor(r, d) == map.boss) r.bedEvent = true;
            }
            r.template = r.bedEvent ? special : deck.pop();
            if (r.bedEvent) {
                r.arena = switch (this) {
                    case DUSTLANDS -> new Arena(23, 10);
                    case LOST_FOUND -> new Arena(17, 14);
                    case DEEP_DARK -> new Arena(19, 12);
                };
                r.rebuildWalls();
            }
        }
    }

    /** Rotate the top half around the centre, accounting for two-cell furniture. */
    private static String[] layout(String... rows) {
        String[] result = new String[8];
        for (int y = 0; y < 4; y++) {
            result[y] = rows[y];
            char[] opposite = ".............".toCharArray();
            for (int x = 0; x < 13; x++) {
                char c = rows[y].charAt(x);
                if (c != '.') opposite[(c == 'T' || c == 'H' ? 11 : 12) - x] = c;
            }
            result[7 - y] = new String(opposite);
        }
        return result;
    }
}
