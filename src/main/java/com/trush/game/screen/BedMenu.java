package com.trush.game.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.trush.game.launcher.ETGFanfic;
import com.trush.game.world.BedRun;
import com.trush.game.world.BedRun.Curse;
import com.trush.game.world.BedRun.Toy;
import com.trush.game.world.Dream;
import com.trush.game.world.GameWorld;
import com.trush.game.world.StoryDirector;

import java.util.StringJoiner;

/** One entrance draft. The world and run clock stay still until all picks are made. */
final class BedMenu {
    private static final Color PANEL = Color.valueOf("201c36");
    private static final Color ROW = Color.valueOf("373050");
    private static final Color BONUS = Color.valueOf("88e5cb");
    private final MenuList menu = new MenuList(3.45f, .85f, .43f);
    private final Dream dream;
    private Curse[] curses;
    private Array<Toy> offer;
    private int picks = 1;

    BedMenu(Dream dream) {
        this.dream = dream;
        menu.setCenter(3.5f, 3f);
        if (dream.floor > 1) {
            curses = BedRun.curses(dream.floor);
            menu.setItems(curses[0].rule.title, curses[1].rule.title);
        } else offerToys();
    }

    private void offerToys() {
        offer = dream.bed.offer();
        menu.setItems(offer.get(0).title, offer.get(1).title, offer.get(2).title);
        menu.select(0);
    }

    boolean update(ETGFanfic game, GameWorld world, boolean bot) {
        int pick = bot ? 0 : menu.update(game);
        if (pick < 0) return false;
        if (curses != null) {
            Curse chosen = curses[pick];
            ((StoryDirector) world.getDirector()).takeCurse(chosen, world);
            if (chosen.extraToy) picks++;
            curses = null;
        } else {
            dream.bed.toys.add(offer.get(pick));
            if (--picks == 0) return true;
        }
        offerToys();
        return false;
    }

    static String pockets(ETGFanfic game, BedRun bed) {
        StringJoiner names = new StringJoiner("  +  ");
        for (Toy toy : bed.toys) names.add(game.tr(toy.title));
        return names.toString();
    }

    void draw(ETGFanfic game, float time) {
        game.draw.rect(game.batch, 0, 0, 7, 5, PANEL, .96f);
        line(game, dream.floor + "/3   " + game.tr(BedRun.title(dream.floor)), 4.78f, .32f, BONUS);
        line(game, game.tr(curses != null ? "CHOOSE A CURSE" : picks == 2 ? "LOST TOY  1/2" : "CHOOSE A LOST TOY"),
                4.35f, .58f, Color.GOLD);
        for (int i = 0; i < (curses == null ? 3 : 2); i++) {
            float y = 3.45f - i * .85f;
            game.draw.rect(game.batch, .5f, y - .69f, 6f, .76f, ROW, i == menu.selected() ? 1f : .45f);
            String detail = curses == null ? game.tr(offer.get(i).description)
                    : game.tr(curses[i].rule.description) + "   +   " + game.tr(curses[i].extraToy ? "Extra Lost Toy" : "Free chest");
            line(game, detail, y - .36f, .3f, curses == null ? Color.WHITE : BONUS);
        }
        menu.draw(game, time);
        line(game, game.tr("Yours until you wake up"), .86f, .28f, BONUS);
        line(game, pockets(game, dream.bed), .48f, .3f, Color.WHITE);
    }

    private void line(ETGFanfic game, String text, float y, float scale, Color color) {
        game.fitText(text, 3.5f, y, scale, 5.85f, color, Align.center);
    }
}
