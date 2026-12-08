#pragma once
#include <Arduino.h>

#if defined(CONFIG_IDF_TARGET_ESP32S3)
#include <esp_system.h>
#include <esp_timer.h>
#if !ARDUINO_USB_CDC_ON_BOOT || ARDUINO_USB_MODE != 1
#error "ESP32-S3 requires Hardware CDC and JTAG, with USB CDC On Boot enabled."
#endif
inline uint32_t controllerRandom32() { return esp_random(); }
inline uint64_t controllerUptimeMs() { return uint64_t(esp_timer_get_time()) / 1000; }
inline void controllerBegin() { Serial.begin(115200); Serial.setTxTimeoutMs(20); }
inline void controllerReverseIndicator(bool) {} // S3 Mini LED hardware is not assumed.
inline bool controllerWrite(const uint8_t* data, size_t size) {
  return Serial.write(data, size) == size;
}

#elif defined(ARDUINO_ARCH_RP2040) && defined(ARDUINO_RASPBERRY_PI_PICO)
#include <pico/time.h>
#if defined(USE_TINYUSB) || defined(NO_USB) || defined(DISABLE_USB_SERIAL)
#error "Original Pico requires the Arduino-Pico core's default Pico SDK USB stack."
#endif
inline uint32_t controllerRandom32() { return rp2040.hwrand32(); }
inline uint64_t controllerUptimeMs() { return time_us_64() / 1000; }
inline void controllerBegin() {
  digitalWrite(LED_BUILTIN, LOW);
  pinMode(LED_BUILTIN, OUTPUT);
  Serial.begin(115200);
}
inline void controllerReverseIndicator(bool asserted) { digitalWrite(LED_BUILTIN, asserted ? HIGH : LOW); }
inline bool controllerWrite(const uint8_t* data, size_t size) {
  // One writer; only send a complete, current snapshot when the FIFO can take it.
  // Avoid the core's normal write timeout when the host stalls. Default TX FIFO
  // is 256 bytes; the maximum v0 state frame is 223 bytes (covered by native tests).
  if (Serial.availableForWrite() < int(size)) return false;
  return Serial.write(data, size) == size;
}

#else
#error "Supported targets: ESP32-S3 hardware CDC or original Raspberry Pi Pico RP2040 (Arduino-Pico)."
#endif
