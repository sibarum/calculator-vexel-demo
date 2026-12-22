package dev.vexelray.demo.calculator;

import dev.vexelray.demo.calculator.Messages.Act;
import dev.vexelray.gui.widget.Button;
import dev.vexelray.runtime.api.Flow;
import dev.vexelray.runtime.api.Flows;
import dev.vexelray.runtime.api.Retrigger;

/**
 * The main window's buttons and every chord, each told to the {@link Screen} in the frame it was pressed. Entering a
 * line is {@link Calculating}'s, and the explorer's own controls are {@link ExplorerTools}'.
 */
@Flows
final class ScreenFlows {

    /** The gear beside the entry. */
    static final String GEAR = "main." + Ui.GEAR;
    /** The button under each plot on the tape, named after its line. */
    static final String EXPLORE = "main." + Ui.EXPLORE + "*";

    private ScreenFlows() {
    }

    /** <b>The gear</b> opens the settings window, or raises it. */
    static Flow openingSettings() {
        return Flow.on(Button.Pressed.class, GEAR)
                .then(Button.Pressed.class, Flow.tell(Screen.class, ScreenFlows::openSettings))
                .retrigger(Retrigger.MANY);
    }

    /** <b>A plot's button</b> pops its line out into the explorer. */
    static Flow exploring() {
        return Flow.on(Button.Pressed.class, EXPLORE)
                .then(Button.Pressed.class, Flow.tell(Screen.class, ScreenFlows::explore))
                .retrigger(Retrigger.MANY);
    }

    /** <b>A chord or a menu item</b>, in any window. */
    static Flow acting() {
        return Flow.on(Act.class)
                .then(Act.class, Flow.tell(Screen.class, ScreenFlows::act))
                .retrigger(Retrigger.MANY);
    }

    static void openSettings(Screen screen, Button.Pressed press) {
        screen.openSettings();
    }

    static void explore(Screen screen, Button.Pressed press) {
        screen.explore(Integer.parseInt(press.button().substring(EXPLORE.length() - 1)));
    }

    static void act(Screen screen, Act act) {
        screen.act(act);
    }
}
