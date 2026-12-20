package dev.vexelray.demo.calculator;

import dev.vexelray.gui.widget.Button;
import dev.vexelray.runtime.api.Flow;
import dev.vexelray.runtime.api.Flows;
import dev.vexelray.runtime.api.Retrigger;
import sibarum.kronometer.Dur;
import sibarum.kronometer.anim.Ease;
import sibarum.kronometer.anim.Motion;
import sibarum.kronometer.anim.Tween;

/**
 * The plot explorer's tool buttons, each a flow started by its own button's press (runtime flows plan F3): the press
 * is told to the {@link PlotExplorer} on the GUI thread, in the widget tick, as a view's mail is. Nothing routes a press
 * by address. A press is independent of the last, so runs are too ({@link Retrigger#MANY}). Reset is the exception: it
 * plays a glide on the timeline (flows plan F4), and drops a press while it glides.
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
