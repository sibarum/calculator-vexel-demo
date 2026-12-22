package dev.vexelray.demo.calculator;

import sibarum.atchung.Topic;
import sibarum.cott.calculator.Modeset;

/**
 * Every message this application's parts send each other, each record beside its topic.
 *
 * <p>Two kinds. What the job lane is asked and answers, {@link Evaluate}'s and {@link ChangeMode}'s, which the
 * {@link Calculating} flow sends and takes. And what the person asked for by a chord, a claim or a menu item, an
 * {@link Act}, since a declared chord sends a message rather than running code (vexelray-framework's
 * {@code docs/threading.md}, T7.5); it starts {@link ScreenFlows#acting}. What a widget says is the widget's own
 * message, and a flow starts on it.
 */
final class Messages {

    private Messages() {
    }

    /** Evaluate this line and put it on the tape. */
    record Enter(String line) {
        static final Topic<Enter> TOPIC = Topic.edge(Enter.class);
    }

    /** What became of an {@link Enter}: {@code taken}, or refused with the reason in the document's error. */
    record Entered(String line, boolean taken) {
        static final Topic<Entered> TOPIC = Topic.edge(Entered.class);
    }

    /** Run the next lines in the {@code index}th mode of {@code modeset}. */
    record SetMode(Modeset modeset, int index) {
        static final Topic<SetMode> TOPIC = Topic.edge(SetMode.class);
    }

    /** A {@link SetMode} done (or found already in force). */
    record ModeSet(Modeset modeset, int index) {
        static final Topic<ModeSet> TOPIC = Topic.edge(ModeSet.class);
    }

    /**
     * Something the person asked for by a chord or a menu: {@code action}, in the window keyed {@code window}, with
     * {@code n} where the action counts (which line Ctrl+number inserts).
     */
    record Act(Action action, String window, int n) {
        static final Topic<Act> TOPIC = Topic.edge(Act.class);

        Act(Action action, String window) {
            this(action, window, 0);
        }
    }

    enum Action {
        /** Up and Down in the entry. */
        OLDER, NEWER,
        /** Ctrl+number and Ctrl+Shift+number in the entry. */
        INSERT_VALUE, INSERT_TYPED,
        /** A window's own zoom. */
        ZOOM_IN, ZOOM_OUT, ZOOM_RESET,
        /** The plot explorer's context menu. */
        EXPLORE_RESET, EXPLORE_FIT, EXPLORE_ZOOM_IN, EXPLORE_ZOOM_OUT, EXPLORE_CLEAR_PINS
    }
}
