package com.revcam.bench;

import android.hardware.usb.*;
import com.revcam.protocol.ControllerUsbIdentity;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Narrow native CDC-ACM transport for supported controllers, not UVC. */
final class UsbCdcTransport implements AutoCloseable {
    private final UsbDeviceConnection connection;
    private final UsbInterface control, data;
    private final UsbEndpoint input, output;
    private volatile boolean closed;

    static boolean supports(UsbDevice device) {
        if (!ControllerUsbIdentity.supports(device.getVendorId(), device.getProductId())) return false;
        int controls=0, streams=0;
        for(int i=0;i<device.getInterfaceCount();i++) {
            UsbInterface it=device.getInterface(i);
            if(it.getInterfaceClass()==UsbConstants.USB_CLASS_COMM && it.getInterfaceSubclass()==2) controls++;
            if(it.getInterfaceClass()==UsbConstants.USB_CLASS_CDC_DATA && bulk(it,true)!=null && bulk(it,false)!=null) streams++;
        }
        return controls==1 && streams==1;
    }
    static List<UsbDevice> candidates(UsbManager manager) {
        List<UsbDevice> result=new ArrayList<>();
        for(UsbDevice d:manager.getDeviceList().values())if(supports(d))result.add(d);
        result.sort((a,b)->a.getDeviceName().compareTo(b.getDeviceName()));
        return result;
    }
    private static UsbEndpoint bulk(UsbInterface it, boolean in) {
        for(int i=0;i<it.getEndpointCount();i++) {
            UsbEndpoint e=it.getEndpoint(i);
            if(e.getType()==UsbConstants.USB_ENDPOINT_XFER_BULK &&
                    e.getDirection()==(in?UsbConstants.USB_DIR_IN:UsbConstants.USB_DIR_OUT))return e;
        }
        return null;
    }
    UsbCdcTransport(UsbManager manager,UsbDevice device) throws IOException {
        if(!supports(device))throw new IOException("Expected one supported native CDC-ACM port");
        UsbInterface c=null,d=null;
        for(int i=0;i<device.getInterfaceCount();i++) {
            UsbInterface it=device.getInterface(i);
            if(it.getInterfaceClass()==UsbConstants.USB_CLASS_COMM && it.getInterfaceSubclass()==2)c=it;
            if(it.getInterfaceClass()==UsbConstants.USB_CLASS_CDC_DATA)d=it;
        }
        control=c;data=d;input=bulk(data,true);output=bulk(data,false);
        connection=manager.openDevice(device);
        if(connection==null)throw new IOException("USB access unavailable; grant permission and reconnect");
        try {
            if(!connection.claimInterface(control,true) || !connection.claimInterface(data,true))
                throw new IOException("Could not claim CDC interfaces");
            byte[] coding={0x00,(byte)0xc2,0x01,0x00,0x00,0x00,0x08}; // 115200 8N1
            if(connection.controlTransfer(0x21,0x20,0,control.getId(),coding,7,1000)!=7)
                throw new IOException("CDC line coding was rejected");
            // DTR only. Do not assert RTS: ESP32 hardware can use it as a reset signal.
            if(connection.controlTransfer(0x21,0x22,1,control.getId(),null,0,1000)<0)
                throw new IOException("CDC DTR was rejected");
            byte[] request="STATE\n".getBytes(StandardCharsets.US_ASCII);
            if(connection.bulkTransfer(output,request,request.length,1000)!=request.length)
                throw new IOException("Could not request controller state");
        } catch(IOException|RuntimeException e) { close(); throw e; }
    }
    int read(byte[] buffer) throws IOException {
        if(closed)throw new IOException("USB connection closed");
        return connection.bulkTransfer(input,buffer,buffer.length,200);
    }
    @Override public void close() {
        if(closed)return;
        closed=true;
        connection.close(); // Also cancels a pending bulk transfer.
    }
}
