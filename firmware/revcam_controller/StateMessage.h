#pragma once
#include <stdint.h>
#include <stdio.h>

inline int encodeState(char* dst, size_t capacity, const char* bootId,
                       uint32_t seq, uint64_t uptime, const bool* inputs) {
  return snprintf(dst, capacity,
      "{\"v\":0,\"type\":\"state\",\"device\":\"revcam-controller\","
      "\"boot_id\":\"%s\",\"seq\":%lu,\"uptime_ms\":%llu,"
      "\"reverse\":%s,\"accessory\":%s,\"aux1\":%s,\"aux2\":%s,"
      "\"button1\":%s,\"button2\":%s}\n",
      bootId, static_cast<unsigned long>(seq),
      static_cast<unsigned long long>(uptime),
      inputs[0] ? "true" : "false", inputs[1] ? "true" : "false",
      inputs[2] ? "true" : "false", inputs[3] ? "true" : "false",
      inputs[4] ? "true" : "false", inputs[5] ? "true" : "false");
}
