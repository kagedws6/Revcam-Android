#pragma once
#include <stdint.h>

// Unsigned subtraction deliberately handles the millis() rollover.
class DebouncedInput {
 public:
  void begin(bool asserted, uint32_t now) {
    candidate_ = asserted;
    stable_ = false;  // Asserted inputs must first satisfy the debounce interval.
    changedAt_ = now;
  }
  bool update(bool asserted, uint32_t now) {
    if (asserted != candidate_) {
      candidate_ = asserted;
      changedAt_ = now;
    }
    if (candidate_ != stable_ && uint32_t(now - changedAt_) >= 30) {
      stable_ = candidate_;
      return true;
    }
    return false;
  }
  bool state() const { return stable_; }
 private:
  bool candidate_ = false;
  bool stable_ = false;
  uint32_t changedAt_ = 0;
};
