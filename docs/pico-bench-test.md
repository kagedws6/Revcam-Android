# Original Raspberry Pi Pico (RP2040) bench test

The owner supplied a photo identifying an original **Raspberry Pi Pico**, with
RP2040, Micro-USB and no soldered headers. This build targets that board, not Pico W,
Pico 2/RP2350 or an arbitrary RP2040 clone. It does not fit the existing S3 Mini socket.
No carrier redesign is implied by supporting this bench board.

## Files

- Android **0.3.0-pico** APK: latest successful Bench prototype build, artifact
  `revcam-bench-apk`. Earlier app versions do not select the Pico USB identity.
- Pico firmware: artifact `revcam-controller-pico-rp2040`, containing
  `revcam_controller.ino.uf2`. Only use a UF2 built with the Pico configuration below.
- Both targets use the same source in `firmware/revcam_controller/` and v0 protocol.

## Flash using BOOTSEL

1. Disconnect the Pico from other circuits. Keep a restore copy first if it contains
   firmware or data you want to retain; flashing replaces the running application.
2. Hold **BOOTSEL**, connect its Micro-USB port to the computer with a **data cable**,
   then release BOOTSEL. A drive named **RPI-RP2** should appear.
3. Copy the Pico `revcam_controller.ino.uf2` to that drive. It normally disconnects
   and restarts as a USB serial device. Do not copy an ESP32 `.bin` to the drive.
4. Connect normally without BOOTSEL for use. The app deliberately excludes the
   BOOTSEL mass-storage device; it needs the running Revcam CDC firmware.

No automatic drive copy, COM-port flashing or board erase is performed by the
repository scripts. The supplied photo establishes model identity, not successful
flashing or electrical/USB behavior. Those remain physical checks.

## First jumper test — no vehicle wires

Solder suitable headers or short temporary leads to the bare board. Disconnect
power while soldering. For orientation, view the component side with USB at the top;
physical pin numbers below refer to the official Pico pinout, not GPIO numbers.

| Signal | Pico GPIO | Physical pin |
| --- | --- | --- |
| Reverse | GP4 | 6 |
| Accessory sense | GP5 | 7 |
| Auxiliary 1 | GP6 | 9 |
| Auxiliary 2 | GP7 | 10 |
| Button 1 | GP8 | 11 |
| Button 2 | GP9 | 12 |
| Ground for the reverse test | GND | 8 |

**Connect only GP4 (physical pin 6) to GND (physical pin 8)** to simulate reverse.
Do not confuse GP4 with physical pin 4. All signal inputs have internal pull-ups;
leave unused signals open. Never connect vehicle 12V, VBUS/5V or 3V3 to these inputs.

The original Pico's onboard LED (GP25) follows the debounced reverse state. It is
off at startup until an assertion passes 30ms debounce. This is a reverse indicator,
not a power LED; it works without an attached tablet. Future carrier PWR/REV LEDs
remain a separate design requirement. No GP10 indicator output is implemented here.

Install the new APK, attach the Pico through the USB hub, refresh, select
**Raspberry Pi Pico 2E8A:000A** and tap **Connect selected controller**. Grant USB
permission. Serial settings are 115200 8N1 with DTR asserted, RTS off. Avoid a
1200-baud serial monitor setting: that can reboot Arduino-Pico into BOOTSEL.

| Test | Expected result | Actual |
| --- | --- | --- |
| GP4 open | LED off; reverse INACTIVE; sequence advances | Not yet tested |
| GP4 connected to GND | LED on; reverse ACTIVE | Not yet tested |
| Release jumper | LED off; reverse INACTIVE | Not yet tested |
| Boot with jumper held | LED and first settled state active after debounce | Not yet tested |
| Unplug Pico | App shows UNKNOWN | Not yet tested |
| Replug | Session reconnects if permission remains; otherwise reconnect in app | Not yet tested |

The live USB monitor and the five-minute overlay simulator are still separate.
A real jumper changes the monitor and onboard LED; it does not yet open the overlay.
No USB-camera capture/video is implemented by this build.

## Reproduce the firmware

Arduino CLI **1.6.0**, Earle Philhower Arduino-Pico core **6.4.0**, board
**Raspberry Pi Pico**, USB stack **Pico SDK** (default, not Adafruit TinyUSB/host).
The 2MB flash/default no-filesystem layout is used.

```sh
arduino-cli core update-index --additional-urls https://github.com/earlephilhower/arduino-pico/releases/download/global/package_rp2040_index.json
arduino-cli core install rp2040:rp2040@6.4.0 --additional-urls https://github.com/earlephilhower/arduino-pico/releases/download/global/package_rp2040_index.json
arduino-cli compile --fqbn 'rp2040:rp2040:rpipico:usbstack=picosdk' --build-path build/compile-pico --output-dir build/controller-pico firmware/revcam_controller
```

Use separate `--build-path` directories if building different architectures from
the same sketch locally. In Arduino IDE, open the sketch and choose the same board,
core version and USB stack. Do not select Arduino's Mbed RP2040 core for this build.

The firmware never waits for the host. It sends current snapshots only when a full
frame fits the Pico CDC FIFO, keeping GPIO/LED processing responsive to backpressure.
The random boot ID, debounce, heartbeat, sequence rollover and `STATE` command are
shared with the ESP32 implementation. This is prototype firmware, not an automotive
qualified controller.

## References

- [Official Pico pinout](https://datasheets.raspberrypi.com/pico/Pico-R3-A4-Pinout.pdf)
- [Official Pico documentation / BOOTSEL](https://www.raspberrypi.com/documentation/microcontrollers/pico-series.html)
- [Pinned board USB identifiers](https://github.com/earlephilhower/arduino-pico/blob/6.4.0/boards.txt)
- [Pinned serial implementation](https://github.com/earlephilhower/arduino-pico/blob/6.4.0/cores/rp2040/SerialUSB.cpp)
