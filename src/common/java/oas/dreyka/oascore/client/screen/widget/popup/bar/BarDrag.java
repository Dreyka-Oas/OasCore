package oas.dreyka.oascore.client.screen.widget.popup.bar;

/** A scrollbar held with the mouse: the handle follows the pointer from the spot where it was caught. */
public final class BarDrag {
    private boolean held;
    private double grab;

    /** A press beside the handle brings its middle under the pointer. */
    public boolean press(double x, double y, Bar bar) {
        if (!bar.contains(x, y)) {
            return false;
        }
        boolean onHandle = y >= bar.handleTop() && y < bar.handleTop() + bar.handleHeight();
        grab = onHandle ? y - bar.handleTop() : bar.handleHeight() / 2.0;
        held = true;
        follow(y, bar);
        return true;
    }

    /** The pointer may leave the bar while it is held. */
    public boolean drag(double y, Bar bar) {
        if (held) {
            follow(y, bar);
        }
        return held;
    }

    public boolean release() {
        boolean was = held;
        held = false;
        return was;
    }

    private void follow(double y, Bar bar) {
        double part = (y - grab - bar.top()) / Math.max(1, bar.height() - bar.handleHeight());
        bar.move().accept((int) Math.round(Math.max(0, Math.min(1, part)) * bar.lastFirst()));
    }
}
