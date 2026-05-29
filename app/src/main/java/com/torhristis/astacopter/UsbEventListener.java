package com.torhristis.astacopter;

import android.hardware.usb.UsbDevice;

public interface UsbEventListener {
    void onUsbPermissionGranted(UsbDevice device);
    void onUsbPermissionDenied(UsbDevice device);
    void onUsbDeviceAttached(UsbDevice device);
    void onUsbDeviceDetached(UsbDevice device);
}

