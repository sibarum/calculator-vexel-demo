package dev.vexelray.demo.calculator;

import dev.vexelray.gui.core.Gui;
import dev.vexelray.gui.core.Node;
import dev.vexelray.gui.core.layout.LayoutEnums.AlignItems;
import dev.vexelray.gui.core.layout.LayoutEnums.Direction;
import dev.vexelray.gui.core.layout.LayoutEnums.ScrollLock;
import dev.vexelray.gui.core.layout.Length;
import dev.vexelray.gui.core.style.Role;
import dev.vexelray.gui.icons.Icon;
import dev.vexelray.gui.widget.IconButton;
import dev.vexelray.gui.widget.TextField;
import dev.vexelray.gui.widget.TitleBar;
import dev.vexelray.gui.widget.Tooltip;
import dev.vexelray.gui.core.text.TextFaces;
import dev.vexelray.gui.typeset.Box;
import dev.vexelray.gui.typeset.FaceKeys;
import dev.vexelray.gui.typeset.Profile;
import dev.vexelray.gui.typeset.Recipes;
import dev.vexelray.gui.typeset.Typeset;
import dev.vexelray.gui.typeset.TypesetBlock;
import dev.vexelray.demo.calculator.Messages.Act;
import sibarum.atchung.Sender;

import java.util.function.Consumer;

/**
 * The tree: a tape of past lines filling the window, the reason the last line was refused under it, and an
 * entry with a settings gear beside it at the bottom. The settings themselves are in {@link SettingsWindow}.
 *
 * <p>The tape only grows, so {@link #show} appends the entries it has not drawn yet rather than rebuilding the
 * column; {@code shown} is a count of nodes rather than a value anything is derived from.
 *
 * <p>Putting past lines back in the entry is {@link Reuse}'s; this only tells it about each line it draws.
 */
final class Ui {

    /** What the flows' addresses name in this tree: the entry, the gear, and each plot's button, by its line from 0. */
    static final String ENTRY = "entry";
    static final String GEAR = "settings";
    static final String EXPLORE = "explore.";

    /** The settings gear's side: about the entry's height, so the row does not grow for it. */
    private static final Length GEAR_SIDE = Length.rem(1.75f);

    private final Gui gui;
    private final Node tape;
    private final Node error;
    private final Tooltip tips;
    private volatile Consumer<Doc.Entry> explore = e -> { };
    private final Reuse reuse;
    private final TextField entry;
    private int shown;

    // The math typesetter a tape answer is written in, or null where the atlas it measures with is missing; then the
    // answer is its text, as before.
    private final Profile math = Profile.math();
    private final Typeset typeset;

    Ui(Gui gui, Model model, TitleBar titleBar) {
        this.gui = gui;
        this.typeset = typesetter(math);

        tape = gui.column()
                .width(Length.FILL).height(Length.grow(1f))
                .gap(Type.WIDE)
                .padding(Type.WIDE, Type.TAPE_EDGE)
                .scroll(false, true)
                .scrollLock(ScrollLock.BOTTOM);
        gui.landmark(Landmarks.TAPE, tape);

        error = gui.text("")
                .font(Type.UI)
                .textSize(Type.SMALL)
                .textColor(gui.theme().color(Role.DANGER));
        gui.landmark(Landmarks.ERROR, error);

        TextField entry = new TextField(gui).name(ENTRY);
        entry.node().width(Length.grow(1f)).font(Type.MONO).textSize(Type.LABEL);
        gui.landmark(Landmarks.ENTRY, entry.node());

        tips = new Tooltip(gui);
        reuse = new Reuse(gui, model, entry, tips);
        this.entry = entry;

        Node gear = new IconButton(gui, Icon.SETTINGS, "Settings").name(GEAR)
                .size(GEAR_SIDE, Length.rem(1f)).tip("Settings (Ctrl+,)").node();
        gui.landmark(Landmarks.SETTINGS, gear);

        Node bottom = gui.column()
                .width(Length.FILL).height(Length.AUTO)
                .gap(Type.TIGHT)
                .padding(Type.WIDE, Type.EDGE)
                .background(gui.theme().color(Role.PANEL))
                .children(error,
                        gui.row().width(Length.FILL).gap(Type.GAP).alignItems(AlignItems.CENTER)
                                .children(entry.node(), gear));

        // Never scrolled: the tape is what scrolls, and a window too small for the rest crops it.
        gui.root().direction(Direction.COLUMN)
                .scroll(false, false)
                .background(gui.theme().color(Role.PAGE))
                .children(titleBar.node(), tape, bottom);
        gui.focus(entry.node());
    }

    /**
     * The chords this tree claims, declared once the {@link Screen} hands over what they send: {@link Reuse}'s keys in
     * the entry.
     */
    void declare(Sender<Act> acts) {
        reuse.declare(acts);
    }

    /**
     * The line submitted was taken. A refused line stays where it is, to be fixed; a taken one is cleared with replace
     * rather than text, so Ctrl+Z brings it back.
     */
    void taken() {
        reuse.submitted();
        entry.replace("");
        tape.scrollToEdge();
    }

    Reuse reuse() {
        return reuse;
    }

    /** A chord's {@link Act}, if it is this tree's. */
    void act(Act act) {
        switch (act.action()) {
            case OLDER, NEWER, INSERT_VALUE, INSERT_TYPED -> reuse.act(act);
            default -> { }
        }
    }

    /**
     * One line of the tape: what was typed, dim; the answer; its plot, if it has one; and its other readings, small.
     * {@code index} is its place on the tape, from 0.
     */
    private Node line(Doc.Entry e, int index) {
        Node input = chip(gui.text(e.input()).font(Type.MONO).textSize(Type.LABEL)
                .textColor(gui.theme().color(Role.DIM)));
        // Stretched, so long text wraps; the wash is therefore a row's width rather than the text's. Hugging the
        // text would need a width capped at the row's, which the layout cannot say.
        Node node = gui.column().width(Length.FILL).height(Length.AUTO).gap(Type.TIGHT).children(input);
        Node value = null;
        // A plotted line's answer is the expression back again; worth showing only when substitution changed it.
        boolean echo = e.graph() != null && e.answer().replace(" ", "").equals(e.input().replace(" ", ""));
        if (!echo) {
            Node answer = chip(e.value() != null && typeset != null ? typeset(e) : gui.text(e.answer())
                    .font(Type.MONO).textSize(Type.HEADING).textColor(gui.theme().color(Role.INK)));
            node.append(answer);
            // A value reads "= 1/3"; anything else (a refusal, an expression left standing) is not a value to reuse.
            if (e.answer().startsWith("= ")) value = answer;
        }
        reuse.row(node, input, e.input(), value, value == null ? null : e.answer().substring(2));
        if (e.graph() != null) {
            Plot plot = new Plot(gui, e.graph(), EXPLORE + index, () -> explore.accept(e));
            gui.landmark(Landmarks.explore(index + 1), plot.exploreButton());
            node.append(plot.node().padding(Length.ZERO, Type.WASH));
        }
        if (!e.readings().isEmpty()) {
            node.append(gui.text(e.readings()).font(Type.MONO).textSize(Type.SMALL)
                    .textColor(gui.theme().color(Role.FAINT)).padding(Length.ZERO, Type.WASH));
        }
        return node;
    }

    /**
     * A line's text with room round it for {@link Reuse}'s hover wash, and the panel's corners. Given to every
     * input and answer, reusable or not, so the tape's rhythm does not depend on which lines are; the tape's
     * {@link Type#TAPE_EDGE} gives the sideways room back, so the text itself sits where it always did.
     */
    /**
     * A value's answer typeset as an expression, {@code = 6·0 + 9 + 0²}, at the size the answer's text was. In a row
     * of its own, since the block's children float against its box and a chip's padding belongs outside it.
     */
    private Node typeset(Doc.Entry e) {
        Box answer = Box.row(Recipes.relation("="), Expressions.of(e.value(), e.constructed(), Expressions.boxes(math)))
                .withSize(ANSWER_SIZE);
        return gui.row().width(Length.FILL).height(Length.AUTO).alignItems(AlignItems.CENTER)
                .children(new TypesetBlock(gui, typeset, answer).node());
    }

    /** A tape answer's size against the root em the typesetter solves at: {@link Type#HEADING}'s. */
    private static final double ANSWER_SIZE = 1.125;

    /** The typesetter, or null where it cannot measure: the answers are then their text. */
    private static Typeset typesetter(Profile math) {
        try {
            return new Typeset(TextFaces.standard(), math, FaceKeys.single());
        } catch (RuntimeException noAtlas) {
            return null;
        }
    }

    private static Node chip(Node text) {
        return text.padding(Type.WASH_Y, Type.WASH).corner(Type.CORNER);
    }

    /** Write everything derived from the document. */
    synchronized void show(Doc doc) {
        for (; shown < doc.tape().size(); shown++) {
            tape.append(line(doc.tape().get(shown), shown));
        }
        error.text(doc.error());
    }

    /**
     * What a double-click on a plot does, handed the line it is on: pops it out, as the button under it does through
     * {@link ScreenFlows#exploring}. Handed in, since a node's own double-click is no message a flow could start on.
     */
    void onExplore(Consumer<Doc.Entry> action) {
        explore = action == null ? e -> { } : action;
    }
}
