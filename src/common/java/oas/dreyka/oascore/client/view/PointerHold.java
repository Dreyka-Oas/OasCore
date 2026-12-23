package oas.dreyka.oascore.client.view;

/** What a screen lets be held with the mouse, told while it moves and when it is let go. */
public interface PointerHold {
    PointerHold NONE = new PointerHold() {
        @Override
        public boolean drag(double mouseY) {
            return false;
        }

        @Override
        public boolean release() {
            return false;
        }
    };

    boolean drag(double mouseY);

    boolean release();
}
