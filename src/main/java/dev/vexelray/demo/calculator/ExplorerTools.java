package dev.vexelray.demo.calculator;

import dev.vexelray.gui.widget.Button;
import dev.vexelray.runtime.api.Flow;
import dev.vexelray.runtime.api.Flows;
import dev.vexelray.runtime.api.Retrigger;

/**
 * The plot explorer's tool buttons, each a flow started by its own button's press (runtime flows plan F3): the press
 * is told to the {@link PlotExplorer} on the GUI thread, in the widget tick, as a view's mail is. Nothing routes a press
 * by address. A press is independent of the last, so runs are too ({@link Retrigger#MANY}).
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

    static Flow resetting() {
        return Flow.on(Button.Pressed.class, PlotExplorer.RESET)
                .then(Button.Pressed.class, Flow.tell(PlotExplorer.class, ExplorerTools::reset))
                .retrigger(Retrigger.MANY);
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

    static void reset(PlotExplorer explorer, Button.Pressed press) {
        explorer.reset();
    }

    static void help(PlotExplorer explorer, Button.Pressed press) {
        explorer.help();
    }
}
