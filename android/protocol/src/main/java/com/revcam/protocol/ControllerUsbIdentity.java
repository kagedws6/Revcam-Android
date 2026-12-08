package com.revcam.protocol;

/** USB selection hints only. CDC descriptors and valid protocol state are also required. */
public final class ControllerUsbIdentity {
    private ControllerUsbIdentity() {}
    public static boolean supports(int vendor, int product) {
        return vendor == 0x303a || (vendor == 0x2e8a && product == 0x000a);
    }
    public static String name(int vendor, int product) {
        if (vendor == 0x303a) return "ESP32";
        if (vendor == 0x2e8a && product == 0x000a) return "Raspberry Pi Pico";
        return "Unsupported device";
    }
}
