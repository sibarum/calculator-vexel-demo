package dev.vexelray.demo.calculator;

import dev.vexelray.demo.calculator.Messages.Enter;
import dev.vexelray.demo.calculator.Messages.Entered;
import dev.vexelray.demo.calculator.Messages.ModeSet;
import dev.vexelray.demo.calculator.Messages.SetMode;
import dev.vexelray.gui.widget.Select;
import dev.vexelray.gui.widget.TextField;
import dev.vexelray.runtime.api.Flow;
import dev.vexelray.runtime.api.Flows;
import sibarum.cott.calculator.Mode;
import sibarum.cott.calculator.Modeset;

/**
 * What the person has the engine do: a line entered, or a setting changed. Each is asked of a job, since an evaluation
 * can take as long as the limits allow, and the document it leaves is drawn when it answers.
 *
 * <p><b>One flow, because the order matters across both.</b> A line may use what the one before it defined, and runs in
 * the mode chosen before it was entered. The job lane keeps no order, so two lines sent to it at once could be
 * evaluated either way round. So the flow queues: each run starts when
 * the one before has been drawn.
 */
@Flows
final class Calculating {

    /** The entry, in the main window's tree. */
    static final String ENTRY = "main." + Ui.ENTRY;
    /** Every drop-down of the settings window: one per modeset, named after it. */
    static final String MODES = "settings." + SettingsWindow.MODE + "*";

    private Calculating() {
    }

    /** The queue holds more than anybody types ahead of the engine, or a script sends. */
    static Flow calculating() {
        return Flow.on(TextField.Submitted.class, ENTRY).orOn(Select.Committed.class, MODES)
                .then(TextField.Submitted.class, Flow.decide(Calculating::line))
                .or(Select.Committed.class, Flow.decide(Calculating::mode))
                .then(Enter.class, Flow.work(Evaluate.class)).forever()
                .or(SetMode.class, Flow.work(ChangeMode.class)).forever()
                .then(Entered.class, Flow.tell(Screen.class, Calculating::entered))
                .or(ModeSet.class, Flow.tell(Screen.class, Calculating::modeSet))
                .queue(256);
    }

    /** What Enter asks for; nothing, on a blank line. */
    static Enter line(TextField.Submitted m) {
        return m.text().isBlank() ? null : new Enter(m.text());
    }

    /** What a drop-down's commit asks for; nothing, when it chose nothing. */
    static SetMode mode(Select.Committed m) {
        if (m.chosen().isEmpty() || !(m.chosen().iterator().next() instanceof Mode mode)) {
            return null;
        }
        Modeset modeset = mode.modeset();
        int index = modeset.modes().indexOf(mode);
        return index < 0 ? null : new SetMode(modeset, index);
    }

    static void entered(Screen screen, Entered m) {
        screen.entered(m);
    }

    static void modeSet(Screen screen, ModeSet m) {
        screen.showDoc();
    }
}
