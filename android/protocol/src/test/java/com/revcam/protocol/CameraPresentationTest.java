package com.revcam.protocol;

import org.junit.Test;
import static org.junit.Assert.*;
import static com.revcam.protocol.CameraPresentation.Reverse.*;

public class CameraPresentationTest {
    @Test public void reverseOpensAndReleaseCloses() {
        CameraPresentation p = new CameraPresentation();
        assertEquals(UNKNOWN, p.reverse()); assertFalse(p.isVisible());
        p.updateReverse(ACTIVE); assertTrue(p.isVisible());
        p.updateReverse(INACTIVE); assertFalse(p.isVisible());
    }
    @Test public void unavailableTriggerClosesAutomaticView() {
        CameraPresentation p = new CameraPresentation();
        p.updateReverse(ACTIVE); p.updateReverse(UNKNOWN);
        assertFalse(p.isVisible()); assertEquals(UNKNOWN, p.reverse());
    }
    @Test public void closeStaysClosedUntilNewReverseAssertion() {
        CameraPresentation p = new CameraPresentation();
        p.updateReverse(ACTIVE); p.closeView(); p.updateReverse(ACTIVE);
        assertFalse(p.isVisible());
        p.updateReverse(INACTIVE); p.updateReverse(ACTIVE); assertTrue(p.isVisible());
    }
    @Test public void manualViewSurvivesInactiveOrUnknownUntilClosed() {
        CameraPresentation p = new CameraPresentation();
        p.openManual(); p.updateReverse(INACTIVE); assertTrue(p.isVisible());
        p.updateReverse(UNKNOWN); assertTrue(p.isVisible()); assertTrue(p.isManual());
        p.closeView(); assertFalse(p.isVisible());
    }
    @Test public void manualViewCanReopenDismissedReverse() {
        CameraPresentation p = new CameraPresentation();
        p.updateReverse(ACTIVE); p.closeView(); p.openManual(); assertTrue(p.isVisible());
        p.closeView(); assertFalse(p.isVisible());
    }
}
