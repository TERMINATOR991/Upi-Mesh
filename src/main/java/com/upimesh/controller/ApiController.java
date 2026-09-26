package com.upimesh.controller;

import com.upimesh.model.Account;
import com.upimesh.model.AccountRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import com.upimesh.model.MeshPacket;
import com.upimesh.service.BridgeIngestionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.upimesh.model.Transaction;
import com.upimesh.repository.TransactionRepository;

import com.upimesh.crypto.ServerKeyHolder;
import java.util.Base64;
import java.security.PublicKey;

import com.upimesh.crypto.HybridCryptoService;
import com.upimesh.model.MeshPacket;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.upimesh.service.MeshSimulatorService;
import com.upimesh.service.VirtualDevice;

import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final AccountRepository accountRepository;
    private final BridgeIngestionService bridgeIngestionService;
    private final TransactionRepository transactionRepository;
    private final ServerKeyHolder serverKeyHolder;
    private final HybridCryptoService hybridCryptoService;
    private final MeshSimulatorService meshSimulatorService;

    public ApiController(
            AccountRepository accountRepository,
            BridgeIngestionService bridgeIngestionService,
            TransactionRepository transactionRepository,
            ServerKeyHolder serverKeyHolder,
            HybridCryptoService hybridCryptoService,
            MeshSimulatorService meshSimulatorService
    ) {
        this.accountRepository = accountRepository;
        this.bridgeIngestionService = bridgeIngestionService;
        this.transactionRepository = transactionRepository;
        this.serverKeyHolder = serverKeyHolder;
        this.hybridCryptoService = hybridCryptoService;
        this.meshSimulatorService = meshSimulatorService;
    }

    @GetMapping("/accounts")
    public List<Account> getAccounts() {
        return accountRepository.findAll();
    }

    @PostMapping("/bridge/ingest")
    public String ingest(@RequestBody MeshPacket packet) throws Exception {

        bridgeIngestionService.ingest(packet);

        return "Packet ingested successfully";
    }

    @GetMapping("/transactions")
    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }

    @GetMapping("/server-key")
    public String getServerKey() {

        PublicKey publicKey = serverKeyHolder.getPublicKey();

        return Base64.getEncoder()
                .encodeToString(publicKey.getEncoded());
    }

    @PostMapping("/demo/send")
    public MeshPacket sendDemoPayment(
            @RequestParam String senderId,
            @RequestParam String receiverId,
            @RequestParam double amount
    ) throws Exception {

        return hybridCryptoService.createPacket(
                senderId,
                receiverId,
                amount
        );
    }

    @GetMapping("/mesh/state")
    public List<VirtualDevice> getMeshState() {
        return meshSimulatorService.getDevices();
    }

    @PostMapping("/mesh/gossip")
    public String gossip(@RequestBody MeshPacket packet) {

        boolean forwarded = meshSimulatorService.gossip(packet);

        if (!forwarded) {
            return "Packet not forwarded: TTL expired or no devices available";
        }

        return "Packet gossiped successfully";
    }

    @PostMapping("/mesh/flush")
    public String flushMesh() throws Exception {

        meshSimulatorService.flush();

        return "Mesh flushed successfully";
    }


    @PostMapping("/mesh/reset")
    public String resetMesh() {

        meshSimulatorService.getDevices().
                forEach(VirtualDevice::reset);

        return "Mesh reset successfully";
    }
}