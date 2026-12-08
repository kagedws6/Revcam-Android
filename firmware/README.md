# Pico / ESP32-S3 USB trigger firmware

The same sketch now supports the owner's original **Raspberry Pi Pico RP2040**.
Start with the [Pico build, BOOTSEL and jumper guide](../docs/pico-bench-test.md).
It produces a Pico UF2 with Arduino-Pico 6.4.0; the ESP32 build still produces its
own binaries. Neither target's firmware is interchangeable with the other.

Bench prototype for the selected Aideepen S3 Mini. No Wi-Fi or Bluetooth stack is
started. Native hardware CDC uses the development board's standard Espressif USB
identity; this project does not allocate a USB VID/PID.

## ESP32-S3 build configuration

- Arduino CLI **1.6.0** / ESP32 Arduino core **3.3.11**.
- Board: **ESP32S3 Dev Module**.
- USB Mode: **Hardware CDC and JTAG**.
- USB CDC On Boot: **Enabled**.
- Flash Size: **4MB**. PSRAM: **Disabled** (not needed).
- Serial: 115200, 8N1; host asserts DTR, not RTS.

```sh
arduino-cli core update-index --additional-urls https://espressif.github.io/arduino-esp32/package_esp32_index.json
arduino-cli core install esp32:esp32@3.3.11 --additional-urls https://espressif.github.io/arduino-esp32/package_esp32_index.json
arduino-cli compile --fqbn 'esp32:esp32:esp32s3:USBMode=hwcdc,CDCOnBoot=cdc,FlashSize=4M,PSRAM=disabled' --build-path build/compile-esp32 --output-dir build/controller firmware/revcam_controller
```

Use Arduino IDE to open `revcam_controller/revcam_controller.ino`, choose these
settings, select the actual board's port and Upload. If it does not enter the
bootloader: hold BOOT, tap RESET, release BOOT, then select the new port. Reset
after flashing if needed. Do not flash arbitrary COM ports or other ESP32 variants.

## Bench switches

| Pin | Signal |
| --- | --- |
| GPIO4 | Reverse |
| GPIO5 | Accessory sense |
| GPIO6 / GPIO7 | Auxiliary inputs |
| GPIO8 / GPIO9 | Buttons 1 / 2 |

All inputs have internal pull-ups and are active low. A normally-open switch
between a pin and **GND** simulates an asserted input. Leave unused pins open.
**Never connect 12V, 5V or a vehicle wire directly to a GPIO.** The future vehicle
installation requires the separately reviewed protection/carrier circuit.

Inputs debounce for 30ms, including asserted inputs at boot. The firmware sends
full snapshots on connection, changes and a 250ms heartbeat. `STATE\n` requests a
snapshot. Frames carry a boot identifier and advancing 32-bit sequence. There is
no startup wait for a host and serial writes have a bounded timeout.

Native tests can run without a board:

```sh
g++ -std=c++17 -Wall -Wextra -Werror firmware/tests/controller_test.cpp -o build/controller-test
./build/controller-test protocol/fixtures/valid-state.json
```

Build success is not a physical board test. USB descriptors, pin labels, power
and reconnect behavior must still be verified on the purchased board.
