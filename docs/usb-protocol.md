# USB protocol proposal v0 — not implemented

Transport: ESP32-S3 native USB CDC, newline-delimited UTF-8 JSON. The tablet is
USB host. The controller is a USB device powered by the hub. No USB VID/PID is
assigned by this proposal; choose legitimate identifiers during implementation.

Send a full state immediately when the session opens, on each debounced change,
and periodically (proposed 250ms heartbeat). Example:

```json
{"v":0,"type":"state","boot_id":"session-token","seq":42,"uptime_ms":12500,"reverse":true,"accessory":true,"aux1":false,"aux2":false,"button1":false,"button2":false}
```

Use explicit true/false states, not toggle commands. Physical optocoupler GPIOs
are active low; firmware reports logical asserted states after debounce. Button
fields are debounced pressed states, not repeated toggles. The Android app derives
press edges within a session and should not toggle a view from a button already
held when a new session connects.

Proposed debounce is 30ms; validate against the actual signals. A new boot_id
indicates a controller restart, while seq and uptime help identify ordering and
session discontinuities. The app uses its own monotonic receive clock for freshness.
Treat no valid state for 1000ms as stale; show unavailable status, never assume
reverse=false. Ignore malformed lines, cap input at 1024 bytes per line, and
discard an overlong line through the next newline to resynchronize. Reject unsupported
versions and wrong field types. Reconnect with bounded retries and require full state.

Neither a heartbeat nor a valid reverse state proves the camera has fresh frames.
Camera freshness must be monitored independently. Values and timing are provisional
until Android and firmware prototypes are exercised together.
