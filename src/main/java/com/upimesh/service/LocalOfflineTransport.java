package com.upimesh.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class LocalOfflineTransport implements OfflineTransport{

    private String data;
    private final String deviceId;
    private boolean connected = true;

    public LocalOfflineTransport() {
        this.deviceId = UUID.randomUUID().toString();
    }


    @Override
    public void send(String data) {
        this.data = data;
    }

    @Override
    public String receive() {
        if (data == null) {
            throw new IllegalStateException("No data received");
        }
        return data;
    }

    @Override
    public String getDeviceId() {
        return deviceId;
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public String receiveAcknowledgement() {
        return "success";
    }

    @Override
    public void setConnected(boolean connected) {
        this.connected = connected;
    }

}
