package com.upimesh;

public class DeviceNotConnectedException extends RuntimeException {
    public DeviceNotConnectedException(String message) {
        super(message);
    }
}
