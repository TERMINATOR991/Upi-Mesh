package com.upimesh.service;

import com.upimesh.model.MeshPacket;

import java.util.ArrayList;
import java.util.List;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class VirtualDevice {

    private final String deviceId;
    private final boolean hasInternet;
    private final List<MeshPacket> packets = new ArrayList<>();
    private final Set<String> receivedPacketIds =
            ConcurrentHashMap.newKeySet();

    private final List<VirtualDevice> neighbors = new ArrayList<>();


    public VirtualDevice(String deviceId, boolean hasInternet) {
        this.deviceId = deviceId;
        this.hasInternet = hasInternet;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public boolean isHasInternet() {
        return hasInternet;
    }

    public List<MeshPacket> getPackets() {
        return packets;
    }

    public void receivePacket(MeshPacket packet) {
        if (!receivedPacketIds.add(packet.getPacketId())) {
            return;
        }

        packets.add(packet);
    }

    public void reset() {
        packets.clear();
        receivedPacketIds.clear();
    }

    public void addNeighbor(VirtualDevice device) {
        neighbors.add(device);
    }

    public List<VirtualDevice> getNeighbors() {
        return neighbors;
    }


}