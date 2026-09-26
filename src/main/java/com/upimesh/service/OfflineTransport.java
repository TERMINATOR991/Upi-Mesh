package com.upimesh.service;

public interface OfflineTransport {
    void send(String data) throws Exception;

    String receive() throws Exception;

    String getDeviceId();

    boolean isConnected();

    String receiveAcknowledgement() throws Exception;

    void setConnected(boolean connected);
}
