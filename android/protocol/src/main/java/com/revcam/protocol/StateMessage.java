package com.revcam.protocol;

import org.json.JSONObject;
import org.json.JSONTokener;

/** Strict v0 envelope, independent of Android USB and UI. */
public final class StateMessage {
    public final String bootId;
    public final long seq, uptimeMs;
    public final boolean reverse, accessory, aux1, aux2, button1, button2;

    private StateMessage(JSONObject o) throws Exception {
        if (integer(o, "v") != 0 || !"state".equals(o.get("type")) ||
                !"revcam-controller".equals(o.get("device")))
            throw new IllegalArgumentException("Unsupported controller message");
        Object boot = o.get("boot_id");
        if (!(boot instanceof String) || !((String) boot).matches("[0-9a-f]{16}"))
            throw new IllegalArgumentException("Invalid boot identifier");
        bootId = (String) boot;
        seq = integer(o, "seq");
        uptimeMs = integer(o, "uptime_ms");
        if (seq > 0xffff_ffffL) throw new IllegalArgumentException("Sequence out of range");
        reverse = bool(o,"reverse"); accessory = bool(o,"accessory");
        aux1 = bool(o,"aux1"); aux2 = bool(o,"aux2");
        button1 = bool(o,"button1"); button2 = bool(o,"button2");
    }
    private static long integer(JSONObject o, String key) throws Exception {
        Object value = o.get(key);
        if (!(value instanceof Integer || value instanceof Long) || ((Number)value).longValue() < 0)
            throw new IllegalArgumentException("Invalid integer: " + key);
        return ((Number)value).longValue();
    }
    private static boolean bool(JSONObject o, String key) throws Exception {
        Object value = o.get(key);
        if (!(value instanceof Boolean)) throw new IllegalArgumentException("Invalid boolean: " + key);
        return (Boolean)value;
    }
    public static StateMessage parse(String line) throws Exception {
        if (!line.trim().startsWith("{") || !line.trim().endsWith("}"))
            throw new IllegalArgumentException("Expected JSON object");
        JSONTokener tokener = new JSONTokener(line);
        JSONObject object = new JSONObject(tokener);
        if (tokener.nextClean() != 0) throw new IllegalArgumentException("Trailing JSON content");
        return new StateMessage(object);
    }
}
