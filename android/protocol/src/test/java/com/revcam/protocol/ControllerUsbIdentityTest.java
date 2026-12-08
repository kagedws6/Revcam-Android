package com.revcam.protocol;

import org.junit.Test;
import static org.junit.Assert.*;

public class ControllerUsbIdentityTest {
    @Test public void acceptsPinnedPicoSdkSerialIdentity() {
        assertTrue(ControllerUsbIdentity.supports(0x2e8a, 0x000a));
        assertEquals("Raspberry Pi Pico", ControllerUsbIdentity.name(0x2e8a, 0x000a));
    }
    @Test public void rejectsBootselAndOtherPicoFirmwareIdentities() {
        assertFalse(ControllerUsbIdentity.supports(0x2e8a, 0x0003));
        assertFalse(ControllerUsbIdentity.supports(0x2e8a, 0x0005));
    }
    @Test public void preservesEspressifSelection() {
        assertTrue(ControllerUsbIdentity.supports(0x303a, 0x1001));
        assertEquals("ESP32", ControllerUsbIdentity.name(0x303a, 0x1001));
    }
    @Test public void rejectsUnrelatedDevicesAndSerialBridges() {
        assertFalse(ControllerUsbIdentity.supports(0x1234, 0x000a));
        assertFalse(ControllerUsbIdentity.supports(0x10c4, 0xea60));
        assertFalse(ControllerUsbIdentity.supports(0x1a86, 0x7523));
    }
}
