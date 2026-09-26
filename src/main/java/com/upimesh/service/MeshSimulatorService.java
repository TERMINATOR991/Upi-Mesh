package com.upimesh.service;

import com.upimesh.model.MeshPacket;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import java.util.HashSet;
import java.util.Set;

@Service
public class MeshSimulatorService {

    private final List<VirtualDevice> devices = new ArrayList<>();

    private final BridgeIngestionService bridgeIngestionService;

    public MeshSimulatorService(
            BridgeIngestionService bridgeIngestionService
    ) {
        this.bridgeIngestionService = bridgeIngestionService;
    }

    public void addDevice(VirtualDevice device) {
        devices.add(device);
    }

    public List<VirtualDevice> getDevices() {
        return devices;
    }

    public boolean gossip(MeshPacket packet) {

        if (devices.isEmpty() || packet.getTtl() <= 0) {
            return false;
        }

        Set<String> visitedDevices = new HashSet<>();

        forwardPacket(
                devices.get(0),
                packet,
                visitedDevices
        );

        return true;
    }

    private void forwardPacket(
            VirtualDevice device,
            MeshPacket packet,
            Set<String> visitedDevices
    ) {

        if (packet.getTtl() <= 0) {
            return;
        }

        if (!visitedDevices.add(device.getDeviceId())) {
            return;
        }

        int nextTtl = packet.getTtl() - 1;

        MeshPacket forwardedPacket = new MeshPacket(
                packet.getPacketId(),
                nextTtl,
                packet.getCreatedAt(),
                packet.getCiphertext()
        );

        device.receivePacket(forwardedPacket);

        for (VirtualDevice neighbor : device.getNeighbors()) {
            forwardPacket(
                    neighbor,
                    forwardedPacket,
                    visitedDevices
            );
        }
    }

    public void flush() throws Exception {

        for (VirtualDevice device : devices) {

            if (device.isHasInternet()) {

                for (MeshPacket packet : device.getPackets()) {
                    bridgeIngestionService.ingest(packet);
                }

                device.getPackets().clear();
            }
        }
    }
}