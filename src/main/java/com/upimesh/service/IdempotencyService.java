package com.upimesh.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class IdempotencyService {

    private final Map<String, Long> claimedPackets =
            new ConcurrentHashMap<>();

    private static final long CACHE_DURATION =
            24 * 60 * 60 * 1000L;

    public boolean claim(String packetHash) {

        return claimedPackets.putIfAbsent(
                packetHash,
                System.currentTimeMillis()
        ) == null;
    }

    public void release(String packetHash) {
        claimedPackets.remove(packetHash);
    }

    @Scheduled(fixedRate = 60 * 60 * 1000L)
    public void evictExpiredPackets() {

        long currentTime = System.currentTimeMillis();

        claimedPackets.entrySet().removeIf(
                entry ->
                        currentTime - entry.getValue()
                                > CACHE_DURATION
        );
    }
}