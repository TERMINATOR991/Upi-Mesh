package com.upimesh.service;

import com.upimesh.DuplicatePacketException;
import com.upimesh.crypto.HybridCryptoService;
import com.upimesh.model.MeshPacket;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.upimesh.model.PaymentInstruction;

@Service
public class BridgeIngestionService {

    private final HybridCryptoService hybridCryptoService;
    private final IdempotencyService idempotencyService;
    private final SettlementService settlementService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public BridgeIngestionService(
            HybridCryptoService hybridCryptoService,
            IdempotencyService idempotencyService,
            SettlementService settlementService
    ) {
        this.hybridCryptoService = hybridCryptoService;
        this.idempotencyService = idempotencyService;
        this.settlementService = settlementService;
    }

    public void ingest(MeshPacket packet) throws Exception {

        String packetHash =
                hybridCryptoService.hash(packet.getCiphertext());

        String decryptedJson =
                hybridCryptoService.decrypt(packet.getCiphertext());

        PaymentInstruction instruction =
                objectMapper.readValue(
                        decryptedJson,
                        PaymentInstruction.class
                );

        long currentTime = System.currentTimeMillis();

        long age = currentTime - instruction.getSignedAt();

        if (age < 0 || age > 24 * 60 * 60 * 1000L) {
            throw new RuntimeException("Payment instruction expired");
        }

        if (instruction.getAmount() <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        boolean claimed =
                idempotencyService.claim(packetHash);

        if (!claimed) {
            throw new DuplicatePacketException("Duplicate packet");
        }

        try {

            settlementService.settle(
                    instruction.getSenderId(),
                    instruction.getReceiverId(),
                    instruction.getAmount(),
                    packetHash

            );

        } catch (Exception e) {

            idempotencyService.release(packetHash);

            throw e;
        }

    }
}