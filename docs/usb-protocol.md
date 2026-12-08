# USB protocol v0 — bench implementation

ESP32-S3 hardware CDC or original Pico RP2040 USB CDC carries newline-delimited
ASCII JSON. The tablet is USB host; the hub powers the controller. Firmware uses
the selected board/core's standard USB identity. The app accepts Espressif VID
303A, or Pico SDK serial VID 2E8A / PID 000A, with a single CDC-ACM control/data
pair. Pico BOOTSEL and other Pico identities are not accepted. No project VID/PID
is allocated. Host settings: 115200 8N1, DTR on, RTS off.
Opening a session sends `STATE\n`; this command also requests a snapshot.

```json
{"v":0,"type":"state","device":"revcam-controller","boot_id":"0123456789abcdef","seq":42,"uptime_ms":12500,"reverse":true,"accessory":false,"aux1":false,"aux2":false,"button1":false,"button2":false}
```

Every snapshot includes all fields. The boot identifier is 16 lowercase hex
characters. Sequence is an unsigned 32-bit integer, wrapping at 2^32; uptime is a
nonnegative integer in milliseconds. Signal fields must be JSON booleans. Pins
are active low; transmitted values are logical assertions after 30ms debounce.
Snapshots are sent after initial settling, on connection/changes and every 250ms.

The receiver caps lines at 1024 bytes and discards malformed or overlong input
through the next newline. Unsupported versions, wrong types, missing fields and
trailing JSON are rejected. Within a boot, only forward sequence changes smaller
than 2^31 with nondecreasing uptime are accepted. A new boot starts a new baseline.

Freshness uses the Android monotonic receive clock. After 1000ms without an
accepted advancing state, all signals are UNKNOWN. Duplicate or old frames never
refresh this timer. Button press edges are counted only between fresh snapshots
in the same boot; a button held at connection or after a stale period is a baseline.

The foreground session retries a lost connection with a 250–5000ms capped backoff.
It reopens after 5s without valid progress. Re-enumeration must find one matching
device; missing permission requires returning to the app. No background permission
dialog or automatic boot launch is attempted.

Timing and USB behavior still require physical testing. A fresh controller state
does not prove fresh camera frames. Reverse inactive never establishes Park.
