package dev.vexelray.demo.calculator;

import dev.vexelray.demo.calculator.Messages.Act;
import dev.vexelray.demo.calculator.Messages.Action;
import dev.vexelray.demo.calculator.Messages.Entered;
import dev.vexelray.runtime.api.Subscribe;
import dev.vexelray.framework.core.CloseRequested;
import dev.vexelray.framework.core.Modifiers;
import dev.vexelray.framework.core.WindowCommand;
import dev.vexelray.gui.core.Gui;
import dev.vexelray.gui.core.input.ClaimScope;
import dev.vexelray.gui.core.input.Shortcut;
import dev.vexelray.gui.keymap.Keymap;
import sibarum.atchung.Sender;
import sibarum.tactroller.api.Key;
import sibarum.tactroller.api.Modifier;

/**
 * The view: what the main window does when a flow tells it to. A {@code @View}, so it runs on the GUI thread, in each
 * frame's widget tick (vexelray-framework's {@code docs/threading.md}, T7.4).
 *
 * <p><b>It hears no widget.</b> What a press, a line, a chip or a chord does is a flow, in {@link Calculating},
 * {@link ScreenFlows} and {@link ExplorerTools}: each starts on its widget by its address, so nothing here asks which
 * widget a message is about. What it does hear is {@link Modifiers}, which is no interaction but a state it shows: the
 * numbers on the tape while Ctrl is held.
 *
 * <p>It declares the chords, since a chord names the message it sends through a {@link Sender} only the container
 * hands out (T7.5). It keeps the window commands' sender, for the windows it shows when told.
 */
@dev.vexelray.runtime.api.View
final class Screen {

    private final Gui gui;
    private final Model model;
    private final Ui ui;
    private final SettingsWindow settings;
    private final PlotExplorer explorer;
    private final Sender<WindowCommand> windows;

    Screen(Gui gui, Keymap keys, Model model, Ui ui, SettingsWindow settings, PlotExplorer explorer,
           Sender<Act> acts, Sender<WindowCommand> windows) {
        this.gui = gui;
        this.model = model;
        this.ui = ui;
        this.settings = settings;
        this.explorer = explorer;
        this.windows = windows;

        ui.declare(acts);
        explorer.declare(acts);
        ui.onExplore(this::explore);

        keys.action("window.settings", "Settings", Shortcut.of(Key.COMMA, Modifier.CONTROL))
                .sends(windows, WindowCommand.show(settings.key()));
        zoom(keys, acts);
        zoom(settings.gui(), settings.key(), acts);
        zoom(explorer.gui(), explorer.key(), acts);
    }

    /**
     * Ctrl+= / Ctrl+- / Ctrl+0, and the numpad's three, in the main window, as commands the title bar's key button
     * lists. An application decision: which chord zooms, or whether zooming exists at all, is not something a
     * framework should choose. <b>How far the zoom goes is</b>, and it is not stated here: that is
     * {@code Appearance.ZoomRange}, applied by the framework before the first widget.
     */
    private static void zoom(Keymap keys, Sender<Act> acts) {
        String main = CloseRequested.MAIN;
        keys.action("view.zoom-in", "Zoom in", Shortcut.of(Key.EQUAL, Modifier.CONTROL),
                Shortcut.of(Key.NUMPAD_ADD, Modifier.CONTROL)).sends(acts, new Act(Action.ZOOM_IN, main));
        keys.action("view.zoom-out", "Zoom out", Shortcut.of(Key.MINUS, Modifier.CONTROL),
                Shortcut.of(Key.NUMPAD_SUBTRACT, Modifier.CONTROL)).sends(acts, new Act(Action.ZOOM_OUT, main));
        keys.action("view.zoom-reset", "Reset zoom", Shortcut.of(Key.DIGIT_0, Modifier.CONTROL),
                Shortcut.of(Key.NUMPAD_0, Modifier.CONTROL)).sends(acts, new Act(Action.ZOOM_RESET, main));
    }

    /** The same chords in a second window, which has its own tree and so its own zoom, claimed over its root. */
    private static void zoom(Gui gui, String window, Sender<Act> acts) {
        claim(gui, acts, new Act(Action.ZOOM_IN, window), Key.EQUAL, Key.NUMPAD_ADD);
        claim(gui, acts, new Act(Action.ZOOM_OUT, window), Key.MINUS, Key.NUMPAD_SUBTRACT);
        claim(gui, acts, new Act(Action.ZOOM_RESET, window), Key.DIGIT_0, Key.NUMPAD_0);
    }

    private static void claim(Gui gui, Sender<Act> acts, Act act, Key... keys) {
        for (Key k : keys) {
            gui.claim(gui.root(), Shortcut.of(k, Modifier.CONTROL), ClaimScope.VISIBLE, acts, act);
        }
    }

    // ------------------------------------------------------------------ what the flows tell it

    /** A line was evaluated: draw the document it left, and clear the entry if the line was taken. */
    void entered(Entered m) {
        showDoc();
        if (m.taken()) {
            ui.taken();
        }
    }

    /** The document as it is now, in both windows. */
    void showDoc() {
        Doc doc = model.doc();
        ui.show(doc);
        settings.show(doc);
    }

    void openSettings() {
        windows.send(WindowCommand.show(settings.key()));
    }

    /** Pop the {@code line}th line of the tape out, from 0. */
    void explore(int line) {
        explore(model.doc().tape().get(line));
    }

    private void explore(Doc.Entry line) {
        explorer.open(line);
        windows.send(WindowCommand.show(explorer.key()));
    }

    /** Something asked for by chord or menu. */
    void act(Act act) {
        switch (act.action()) {
            case ZOOM_IN -> treeOf(act.window()).zoomIn();
            case ZOOM_OUT -> treeOf(act.window()).zoomOut();
            case ZOOM_RESET -> treeOf(act.window()).resetZoom();
            case EXPLORE_RESET, EXPLORE_FIT, EXPLORE_ZOOM_IN, EXPLORE_ZOOM_OUT, EXPLORE_CLEAR_PINS -> explorer.act(act);
            default -> ui.act(act);
        }
    }

    private Gui treeOf(String window) {
        if (window.equals(settings.key())) return settings.gui();
        if (window.equals(explorer.key())) return explorer.gui();
        return gui;
    }

    // ------------------------------------------------------------------ the windows

    /** Control and Shift held: the tape's numbered lines in the main window, the wheel's axes in the explorer. */
    @Subscribe
    public void modifiers(Modifiers m) {
        if (m.main()) {
            ui.reuse().held(m.control(), m.shift());
        } else if (m.window().equals(explorer.key())) {
            explorer.held(m.shift(), m.control());
        }
    }
}
