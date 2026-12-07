package com.revcam.protocol;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class ProtocolTest {
    private String fixture() throws Exception {
        try (var in = getClass().getResourceAsStream("/valid-state.json")) {
            assertNotNull(in); return new String(in.readAllBytes(),StandardCharsets.US_ASCII).trim();
        }
    }
    private StateMessage message(long seq, long uptime, boolean button) throws Exception {
        return StateMessage.parse(fixture().replace("\"seq\":42", "\"seq\":"+seq)
                .replace("\"uptime_ms\":12500", "\"uptime_ms\":"+uptime)
                .replace("\"button1\":false", "\"button1\":"+button));
    }
    private void rejected(String line) {
        assertThrows(Exception.class, () -> StateMessage.parse(line));
    }
    @Test public void acceptsFirmwareFixture() throws Exception {
        StateMessage m=StateMessage.parse(fixture());
        assertTrue(m.reverse); assertFalse(m.accessory); assertEquals(42,m.seq);
    }
    @Test public void rejectsWrongTypesMissingFieldsAndVersions() throws Exception {
        String f=fixture();
        rejected(f.replace("\"v\":0","\"v\":1"));
        rejected(f.replace("\"v\":0","\"v\":0.0"));
        rejected(f.replace("\"reverse\":true","\"reverse\":\"true\""));
        rejected(f.replace("\"button2\":false","\"button2\":null"));
        rejected(f.replace("\"aux2\":false,",""));
        rejected(f.replace("\"seq\":42","\"seq\":-1"));
        rejected(f.replace("\"seq\":42","\"seq\":4294967296"));
        rejected(f.replace("0123456789abcdef","not-a-session"));
        rejected(f.replace("revcam-controller","unrelated-device"));
        rejected("[]"); rejected(f+"garbage"); rejected(f+f);
    }
    @Test public void fragmentedAndMultipleLines() throws Exception {
        List<StateMessage> messages=new ArrayList<>(); int[] errors={0};
        LineDecoder d=new LineDecoder(new LineDecoder.Sink(){
            public void onMessage(StateMessage m){messages.add(m);}
            public void onRejectedLine(){errors[0]++;}
        });
        byte[] bytes=(fixture()+"\r\n"+fixture()+"\n").getBytes(StandardCharsets.US_ASCII);
        for(byte b:bytes)d.accept(new byte[]{b},1);
        assertEquals(2,messages.size()); assertEquals(0,errors[0]);
    }
    @Test public void discardsOversizeSuffixAndResynchronizes() throws Exception {
        List<StateMessage> messages=new ArrayList<>(); int[] errors={0};
        LineDecoder d=new LineDecoder(new LineDecoder.Sink(){
            public void onMessage(StateMessage m){messages.add(m);}
            public void onRejectedLine(){errors[0]++;}
        });
        byte[] bytes=("x".repeat(1025)+fixture()+"\n"+fixture()+"\n").getBytes(StandardCharsets.US_ASCII);
        d.accept(bytes,bytes.length);
        assertEquals(1,messages.size()); assertEquals(1,errors[0]);
    }
    @Test public void invalidByteDropsWholeLine() throws Exception {
        int[] good={0},bad={0};
        LineDecoder d=new LineDecoder(new LineDecoder.Sink(){
            public void onMessage(StateMessage m){good[0]++;}
            public void onRejectedLine(){bad[0]++;}
        });
        byte[] prefix={(byte)255};d.accept(prefix,1);
        byte[] body=(fixture()+"\n"+fixture()+"\n").getBytes(StandardCharsets.US_ASCII);
        d.accept(body,body.length);assertEquals(1,good[0]);assertEquals(1,bad[0]);
    }
    @Test public void duplicatesAndOldPacketsCannotRefreshFreshness() throws Exception {
        StateTracker t=new StateTracker();
        assertTrue(t.accept(message(10,100,false),0));
        assertFalse(t.accept(message(10,100,false),900));
        assertFalse(t.accept(message(9,90,false),950));
        assertTrue(t.isFresh(999)); assertNull(t.current(1000));
        assertFalse(t.accept(message(11,99,false),1001));
        assertTrue(t.accept(message(11,110,false),1002)); assertNotNull(t.current(1002));
    }
    @Test public void sequenceWrapAndReboot() throws Exception {
        StateTracker t=new StateTracker();
        t.accept(message(4294967295L,100,false),0);
        assertTrue(t.accept(message(0,101,false),1));
        StateMessage reboot=StateMessage.parse(fixture().replace("0123456789abcdef","fedcba9876543210")
                .replace("\"uptime_ms\":12500","\"uptime_ms\":30"));
        assertTrue(t.accept(reboot,2));assertEquals(30,t.current(2).uptimeMs);
    }
    @Test public void heldButtonOnConnectOrStaleRecoveryIsNotAPress() throws Exception {
        StateTracker t=new StateTracker();
        t.accept(message(1,30,true),0); assertEquals(0,t.buttonEdges());
        t.accept(message(2,40,false),10);
        t.accept(message(3,50,true),20);assertEquals(1,t.buttonEdges());
        t.accept(message(4,60,false),30);
        t.accept(message(5,2000,true),2000);assertEquals(1,t.buttonEdges());
        t.clear();assertNull(t.current(2001));assertEquals(-1,t.ageMs(2001));
    }
}
