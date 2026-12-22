package dev.vexelray.demo.calculator;

import dev.vexelray.framework.core.WindowClosed;
import dev.vexelray.gui.widget.Button;
import dev.vexelray.gui.widget.Segment;
import dev.vexelray.runtime.api.Flow;
import dev.vexelray.runtime.api.Flows;
import dev.vexelray.runtime.api.Retrigger;
import sibarum.kronometer.Dur;
import sibarum.kronometer.anim.Ease;
import sibarum.kronometer.anim.Motion;
import sibarum.kronometer.anim.Tween;

/**
 * The plot explorer's controls, each a flow started by its own widget (runtime flows plan F3): the press
 * is told to the {@link PlotExplorer} on the GUI thread, in the widget tick, as a view's mail is. Nothing routes a press
 * by address. A press is independent of the last, so runs are too ({@link Retrigger#MANY}). Reset is the exception: it
 * plays a glide on the timeline (flows plan F4), and drops a press while it glides. A chip or the density is a state,
 * so only its latest value matters, and a change cuts the run of the one before ({@link Retrigger#RESTART}).
 */
@Flows
final class ExplorerTools {

    private ExplorerTools() {
    }

    static Flow zoomingOut() {
        return Flow.on(Button.Pressed.class, PlotExplorer.ZOOM_OUT)
                .then(Button.Pressed.class, Flow.tell(PlotExplorer.class, ExplorerTools::zoomOut))
                .retrigger(Retrigger.MANY);
    }

    static Flow zoomingIn() {
        return Flow.on(Button.Pressed.class, PlotExplorer.ZOOM_IN)
                .then(Button.Pressed.class, Flow.tell(PlotExplorer.class, ExplorerTools::zoomIn))
                .retrigger(Retrigger.MANY);
    }

    static Flow fitting() {
        return Flow.on(Button.Pressed.class, PlotExplorer.FIT)
                .then(Button.Pressed.class, Flow.tell(PlotExplorer.class, ExplorerTools::fit))
                .retrigger(Retrigger.MANY);
    }

    /**
     * Reset glides home rather than jumping (runtime flows plan F4): the glide is a kronometer motion played on the
     * timeline, and the run ends once it has settled. A press while it glides is the same request, so it is dropped.
     */
    static Flow resetting() {
        return Flow.on(Button.Pressed.class, PlotExplorer.RESET)
                .then(Button.Pressed.class, Flow.play(PlotExplorer.class, ExplorerTools::reset))
                .retrigger(Retrigger.IGNORE);
    }

    static Flow helping() {
        return Flow.on(Button.Pressed.class, PlotExplorer.HELP)
                .then(Button.Pressed.class, Flow.tell(PlotExplorer.class, ExplorerTools::help))
                .retrigger(Retrigger.MANY);
    }

    /** <b>A chip</b>: what is drawn besides the curve, or whether a unit is as long up as across. */
    static Flow gridding() {
        return Flow.on(Button.Toggled.class, PlotExplorer.GRID)
                .then(Button.Toggled.class, Flow.tell(PlotExplorer.class, ExplorerTools::grid))
                .retrigger(Retrigger.RESTART);
    }

    static Flow pointing() {
        return Flow.on(Button.Toggled.class, PlotExplorer.POINTS)
                .then(Button.Toggled.class, Flow.tell(PlotExplorer.class, ExplorerTools::points))
                .retrigger(Retrigger.RESTART);
    }

    static Flow placing() {
        return Flow.on(Button.Toggled.class, PlotExplorer.PLACES)
                .then(Button.Toggled.class, Flow.tell(PlotExplorer.class, ExplorerTools::places))
                .retrigger(Retrigger.RESTART);
    }

    static Flow equalizing() {
        return Flow.on(Button.Toggled.class, PlotExplorer.EQUAL)
                .then(Button.Toggled.class, Flow.tell(PlotExplorer.class, ExplorerTools::equal))
                .retrigger(Retrigger.RESTART);
    }

    /** <b>The density</b>: how closely the curve is sampled. */
    static Flow sampling() {
        return Flow.on(Segment.Changed.class, PlotExplorer.DENSITY)
                .then(Segment.Changed.class, Flow.tell(PlotExplorer.class, ExplorerTools::density))
                .retrigger(Retrigger.RESTART);
    }

    /** <b>The window closed</b>: samples being taken for it stop. */
    static Flow closing() {
        return Flow.on(WindowClosed.class)
                .then(WindowClosed.class, Flow.tell(PlotExplorer.class, ExplorerTools::closed))
                .retrigger(Retrigger.MANY);
    }

    static void grid(PlotExplorer explorer, Button.Toggled chip) {
        explorer.grid(chip.pressed());
    }

    static void points(PlotExplorer explorer, Button.Toggled chip) {
        explorer.points(chip.pressed());
    }

    static void places(PlotExplorer explorer, Button.Toggled chip) {
        explorer.places(chip.pressed());
    }

    static void equal(PlotExplorer explorer, Button.Toggled chip) {
        explorer.equalAxes(chip.pressed());
    }

    static void density(PlotExplorer explorer, Segment.Changed m) {
        if (m.value() instanceof PlotExplorer.Density d) {
            explorer.density(d);
        }
    }

    static void closed(PlotExplorer explorer, WindowClosed m) {
        explorer.closed(m);
    }

    static void zoomOut(PlotExplorer explorer, Button.Pressed press) {
        explorer.zoomOut();
    }

    static void zoomIn(PlotExplorer explorer, Button.Pressed press) {
        explorer.zoomIn();
    }

    static void fit(PlotExplorer explorer, Button.Pressed press) {
        explorer.fitY();
    }

    /** How long the way home takes. */
    static final Dur GLIDE = Dur.ms(240);
    /** How often a glide shows where it is: about a frame. */
    static final Dur FRAME = Dur.ms(16);

    /**
     * From the view on show to the plot's home, eased out, drawn a frame at a time and sampled once it lands. Built and
     * played on the timeline, which the GUI ticks on its main thread, where the explorer is drawn.
     */
    static Motion reset(PlotExplorer explorer, Button.Pressed press) {
        View from = explorer.view();
        View home = explorer.homeView();
        if (home == null) {
            return Motion.of(() -> { });
        }
        return () -> {
            Tween.run(GLIDE, FRAME, Ease.OUT_CUBIC, t -> explorer.glide(from.toward(home, t)));
            explorer.land(home);
        };
    }

    static void help(PlotExplorer explorer, Button.Pressed press) {
        explorer.help();
    }
}
