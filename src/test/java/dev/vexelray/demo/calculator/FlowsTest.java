package dev.vexelray.demo.calculator;

import dev.vexelray.framework.shell.Shell;
import dev.vexelray.framework.shell.VexelApplication;
import dev.vexelray.gui.widget.Button;
import dev.vexelray.gui.widget.Segment;
import dev.vexelray.gui.widget.Select;
import dev.vexelray.gui.widget.TextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sibarum.cott.calculator.Mode;
import sibarum.cott.calculator.Modeset;
import sibarum.cott.algebra.NumberType;

import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** The flows as the application wires them, headlessly: what a widget says, and what comes of it. */
class FlowsTest {

    private CalculatorAppWiring wiring;
    private Shell shell;

    @BeforeEach
    void build() {
        wiring = new CalculatorAppWiring();
        shell = VexelApplication.tree(wiring, new String[0]);
    }

    @AfterEach
    void close() {
        shell.disposer().close();
    }

    private void eventually(String what, BooleanSupplier test) throws InterruptedException {
        long until = System.nanoTime() + 10_000_000_000L;
        VexelApplication.frame(shell);
        while (!test.getAsBoolean()) {
            if (System.nanoTime() > until) {
                throw new AssertionError("timed out waiting for " + what);
            }
            Thread.sleep(2);
            VexelApplication.frame(shell);
        }
    }

    private void enter(String line) {
        shell.bus().publish(TextField.SUBMITTED, new TextField.Submitted(Calculating.ENTRY, line));
    }

    private void choose(Mode mode) {
        shell.bus().publish(Select.COMMITTED, new Select.Committed("settings.mode."
                + mode.modeset().name().toLowerCase(java.util.Locale.ROOT), Set.of(mode)));
    }

    private Doc doc() {
        return wiring.model().doc();
    }

    /** Every address a flow starts on is a widget's: misspelt, it would be a control that silently does nothing. */
    @Test
    void everyFlowStartsOnAWidget() {
        assertEquals(List.of(), VexelApplication.frames(shell).unanswered());
    }

    /** The job lane keeps no order, so this holds only while the flow does: x + 1 reads the x defined just before it. */
    @Test
    void linesEnteredAtOnceAreEvaluatedInOrder() throws InterruptedException {
        int pairs = 40;
        for (int i = 0; i < pairs; i++) {
            enter("x = " + (i + 2));
            enter("x + 1");
        }
        eventually("every line on the tape", () -> doc().tape().size() == 2 * pairs);
        for (int i = 0; i < pairs; i++) {
            assertEquals("= " + (i + 3), doc().tape().get(2 * i + 1).answer());
        }
    }

    @Test
    void aLineRunsInTheModeChosenBeforeIt() throws InterruptedException {
        for (int i = 0; i < 10; i++) {
            choose(NumberType.DECIMAL);
            enter("0.5");
            choose(NumberType.INTEGER);
            enter("1/2");
        }
        // An integer calculator refuses 0.5, so all twenty are taken only if each ran in its own mode.
        eventually("every line on the tape", () -> doc().tape().size() == 20);
        eventually("the last mode shown", () -> doc().mode(Modeset.NUMBER_TYPE) == NumberType.INTEGER);
    }

    @Test
    void aBlankLineIsNotEnteredAndHoldsNothingUp() throws InterruptedException {
        enter("  ");
        enter("1 + 1");
        eventually("the line after it", () -> doc().tape().size() == 1);
        assertEquals("", doc().error());
    }

    @Test
    void eachPlotsButtonPopsItsOwnLineOut() throws InterruptedException {
        for (String line : List.of("x", "1 + 1", "cos(t)")) {
            enter(line);
        }
        eventually("the lines on the tape", () -> doc().tape().size() == 3);
        shell.bus().publish(Button.PRESSED, new Button.Pressed("main.explore.2"));
        eventually("the third line on show", () -> wiring.plotExplorer().entry() != null);
        assertSame(doc().tape().get(2), wiring.plotExplorer().entry());
    }

    @Test
    void theExplorersChipsAndDensityReachIt() throws InterruptedException {
        PlotExplorer explorer = wiring.plotExplorer();
        shell.bus().publish(Button.TOGGLED, new Button.Toggled(PlotExplorer.GRID, false));
        shell.bus().publish(Button.TOGGLED, new Button.Toggled(PlotExplorer.POINTS, true));
        shell.bus().publish(Button.TOGGLED, new Button.Toggled(PlotExplorer.PLACES, false));
        shell.bus().publish(Segment.CHANGED, new Segment.Changed(PlotExplorer.DENSITY, PlotExplorer.Density.FINE));
        eventually("all four", () -> explorer.style().equals(new Chart.Style(false, true, false))
                && explorer.density() == PlotExplorer.Density.FINE);
    }
}
