#include "../revcam_controller/DebouncedInput.h"
#include "../revcam_controller/StateMessage.h"
#include <assert.h>
#include <string.h>
#include <fstream>
#include <iterator>
#include <string>

int main(int argc, char** argv) {
  DebouncedInput d;
  d.begin(false, 0);
  assert(!d.update(true, 10));
  assert(!d.update(false, 20));
  assert(!d.update(true, 25));
  assert(!d.update(true, 54));
  assert(d.update(true, 55) && d.state());
  assert(!d.update(false, 60));
  assert(d.update(false, 90) && !d.state());
  d.begin(true, 100);
  assert(!d.state() && !d.update(true, 129));
  assert(d.update(true, 130));
  d.begin(false, UINT32_MAX-20);
  assert(!d.update(true, UINT32_MAX-10));
  assert(d.update(true, 19));  // 30ms across wrap
  bool states[6] = {true, false, false, false, false, false};
  char line[384];
  int n = encodeState(line, sizeof(line), "0123456789abcdef", 42, 12500, states);
  assert(n > 0 && size_t(n) < sizeof(line));
  assert(argc == 2);
  std::ifstream f(argv[1]);
  std::string fixture((std::istreambuf_iterator<char>(f)), {});
  assert(fixture == line);
  char small[8];
  assert(encodeState(small, sizeof(small), "0123456789abcdef", 42, 12500, states) >= int(sizeof(small)));
  bool allFalse[6] = {};
  n = encodeState(line, sizeof(line), "ffffffffffffffff", UINT32_MAX, UINT64_MAX, allFalse);
  assert(n == 223 && n < 256); // A whole snapshot must fit the Pico SDK CDC TX FIFO.
}
