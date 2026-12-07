// SPDX-License-Identifier: GPL-3.0-only
// BENCH PROTOTYPE: direct GPIO-to-GND switches only. Never apply vehicle voltage.
#include <Arduino.h>
#include <esp_system.h>
#include <esp_timer.h>
#include "DebouncedInput.h"
#include "StateMessage.h"

#if !defined(CONFIG_IDF_TARGET_ESP32S3)
#error "Build this firmware for ESP32-S3."
#endif
#if !ARDUINO_USB_CDC_ON_BOOT
#error "Enable USB CDC On Boot."
#endif

constexpr uint8_t kPins[] = {4, 5, 6, 7, 8, 9};
DebouncedInput inputs[6];
char bootId[17];
char command[32];
size_t commandSize = 0;
bool droppingCommand = false;
uint32_t sequence = 0;
uint32_t lastSent = 0;
uint32_t startedAt = 0;
bool previousConnected = false;
bool pending = true;

void setup() {
  const uint32_t now = millis();
  startedAt = now;
  for (size_t i = 0; i < 6; ++i) {
    pinMode(kPins[i], INPUT_PULLUP);
    inputs[i].begin(digitalRead(kPins[i]) == LOW, now);
  }
  snprintf(bootId, sizeof(bootId), "%08lx%08lx",
           static_cast<unsigned long>(esp_random()),
           static_cast<unsigned long>(esp_random()));
  Serial.begin(115200);
  Serial.setTxTimeoutMs(20);
  // Do not wait for Serial: inputs and watchdog logic must run without a host.
}

void loop() {
  const uint32_t now = millis();
  for (size_t i = 0; i < 6; ++i)
    if (inputs[i].update(digitalRead(kPins[i]) == LOW, now)) pending = true;

  const bool connected = bool(Serial);
  if (connected && !previousConnected) pending = true;
  if (!connected) { commandSize = 0; droppingCommand = false; }
  previousConnected = connected;

  // Bounded host command: STATE\n requests a full snapshot, never a toggle.
  for (unsigned count = 0; connected && Serial.available() && count < 64; ++count) {
    const char c = char(Serial.read());
    if (c == '\n') {
      if (!droppingCommand) {
        command[commandSize] = 0;
        if (strcmp(command, "STATE") == 0) pending = true;
      }
      commandSize = 0; droppingCommand = false;
    } else if (c != '\r') {
      if (commandSize >= sizeof(command)-1) droppingCommand = true;
      if (!droppingCommand) command[commandSize++] = c;
    }
  }
  // Delay initial reporting until asserted-at-boot inputs have been debounced.
  if (connected && uint32_t(now-startedAt) >= 30 &&
      (pending || uint32_t(now-lastSent) >= 250)) {
    bool state[6];
    for (size_t i = 0; i < 6; ++i) state[i] = inputs[i].state();
    char message[384];
    const int length = encodeState(message, sizeof(message), bootId, sequence++,
                                  uint64_t(esp_timer_get_time()) / 1000, state);
    if (length > 0 && size_t(length) < sizeof(message))
      Serial.write(reinterpret_cast<const uint8_t*>(message), size_t(length));
    lastSent = now;
    pending = false;
  }
  delay(1);
}
