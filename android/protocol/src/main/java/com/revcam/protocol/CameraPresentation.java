package com.revcam.protocol;

/** Presentation policy only. An inactive reverse signal never establishes Park. */
public final class CameraPresentation {
    public enum Reverse { UNKNOWN, INACTIVE, ACTIVE }
    private Reverse reverse = Reverse.UNKNOWN;
    private boolean manual, dismissed;

    public void updateReverse(Reverse value) {
        if (value == null) throw new IllegalArgumentException("Missing reverse state");
        if (value != Reverse.ACTIVE) dismissed = false;
        reverse = value;
    }
    public void openManual() { manual = true; }
    public void closeView() { manual = false; dismissed = reverse == Reverse.ACTIVE; }
    public boolean isVisible() { return manual || (reverse == Reverse.ACTIVE && !dismissed); }
    public boolean isManual() { return manual; }
    public Reverse reverse() { return reverse; }
}
