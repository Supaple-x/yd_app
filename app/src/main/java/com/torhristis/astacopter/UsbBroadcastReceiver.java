package com.torhristis.astacopter;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.util.Log;

public class UsbBroadcastReceiver extends BroadcastReceiver {

    public static final String ACTION_USB_PERMISSION = "com.torhristis.astacopter.USB_PERMISSION";

    private UsbEventListener listener;

    public UsbBroadcastReceiver(UsbEventListener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Log.d("USB", "onReceive: action=" + action);

        if (ACTION_USB_PERMISSION.equals(action)) {
            synchronized (this) {
                UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                boolean granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false);
                Log.d("USB", "Permission granted: " + granted + " for device: " + device);
                if (granted) {
                    if (device != null && listener != null) {
                        new Thread(() -> listener.onUsbPermissionGranted(device)).start();
                    }
                } else {
                    if (device != null && listener != null) {
                        new Thread(() -> listener.onUsbPermissionDenied(device)).start();
                    }
                }
            }
        } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
            UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
            if (device != null && listener != null) {
                new Thread(() -> listener.onUsbDeviceAttached(device)).start();
            }
        } else if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
            UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
            if (device != null && listener != null) {
                new Thread(() -> listener.onUsbDeviceDetached(device)).start();
            }
        }
    }
}

