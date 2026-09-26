package com.upimesh.service;


import com.upimesh.DeviceNotConnectedException;
import com.upimesh.PaymentValidationException;
import com.upimesh.model.PaymentStatus;
import com.upimesh.model.SyncStatus;
import com.upimesh.model.Transaction;
import com.upimesh.repository.TransactionRepository;
import com.upimesh.util.JsonUtil;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OfflineCommunicationService implements OfflineCommunication {

    private final JsonUtil jsonUtil;

    private final TransactionRepository transactionRepository;

    private final TransactionService transactionService;

    private final OfflineTransport offlineTransport;

    @Override
    public String sendTransaction(Transaction transaction) throws Exception {

        transaction.setSenderDeviceId(offlineTransport.getDeviceId());
        transaction.setSyncStatus(SyncStatus.SYNCING);

        String json = jsonUtil.toJson(transaction);

        try {
            offlineTransport.send(json);

            transaction.setSyncStatus(SyncStatus.SYNCED);
            transaction.setStatus(PaymentStatus.SUCCESS);
            transaction.setCompletedAt(LocalDateTime.now());
            transaction.setSyncedAt(LocalDateTime.now());

        } catch (Exception e) {
            transaction.setSyncStatus(SyncStatus.FAILED);
            transactionRepository.save(transaction);
            throw e;
        }

        transactionRepository.save(transaction);
        return json;
    }



    public OfflineCommunicationService(
            TransactionRepository transactionRepository,
            TransactionService transactionService,
             OfflineTransport offlineTransport){

        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
        this.offlineTransport = offlineTransport;
        this.jsonUtil = new JsonUtil();
    }

    public Transaction storeReceivedTransaction(Transaction transaction) {

        transaction.setReceiverDeviceId(
                offlineTransport.getDeviceId());

        Transaction saved = transactionService.receiveTransaction(transaction);

        saved.setSyncStatus(SyncStatus.SYNCED);
        saved.setStatus(PaymentStatus.SUCCESS);
        saved.setCompletedAt(LocalDateTime.now());
        saved.setSyncedAt(LocalDateTime.now());

        return transactionRepository.save(saved);
    }



    public String  syncPendingTransactions() throws Exception {

        if (!offlineTransport.isConnected()) {
            throw new DeviceNotConnectedException(
                    "Cannot sync: device is not connected"
            );
        }

        List<Transaction> transactions =
                transactionService.findPendingTransactions();

        if (transactions.isEmpty()) {
            System.out.println("No pending transactions to sync");
            return "No pending transactions";
        }

        for (Transaction transaction : transactions) {
            transaction.setSyncStatus(SyncStatus.SYNCING);
            transactionRepository.save(transaction);
        }

        String json = jsonUtil.toJson(transactions);

        offlineTransport.send(json);

        String acknowledgement = offlineTransport.receiveAcknowledgement();

        if (!"success".equals(acknowledgement)) {
            for (Transaction transaction : transactions) {
                transaction.setSyncStatus(SyncStatus.FAILED);
                transactionRepository.save(transaction);
            }

            throw new IllegalStateException("Transaction sync failed");
        }

        int syncedCount = markTransactionsAsSynced(transactions);

        System.out.println("Successfully synced " + syncedCount + " transactions");

        return "Synced " + syncedCount + " transactions successfully";
    }

    @Override
    public Transaction receiveTransaction(String json) throws Exception {

        Transaction transaction = jsonUtil.fromJson(json);

        transaction.setReceiverDeviceId(
                offlineTransport.getDeviceId());

        return transaction;
    }

    public List<Transaction> receiveTransactions() throws Exception {

        String receivedData = offlineTransport.receive();

        return jsonUtil.fromJsonList(receivedData);
    }

    public void storeReceivedTransactions() throws Exception {

        List<Transaction> transactions =
                receiveTransactions();

        for (Transaction transaction : transactions) {
            try {
                storeReceivedTransaction(transaction);
            } catch (PaymentValidationException e) {
                if (!e.getMessage().equals("Transaction already received")) {
                    throw e;
                }
                System.out.println("Duplicate transaction skipped");
            }
        }
    }

    public int markTransactionsAsSynced(List<Transaction> transactions) {

        int count = 0;

        for (Transaction transaction : transactions) {
            transaction.setSyncStatus(SyncStatus.SYNCED);
            transaction.setStatus(PaymentStatus.SUCCESS);
            transaction.setCompletedAt(LocalDateTime.now());
            transaction.setSyncedAt(LocalDateTime.now());

            transactionRepository.save(transaction);
            count++;
        }
        return count;
    }

    public void syncWithRetry() throws Exception {
        int attempts = 0;

        while (attempts < 3) {
            try {
                syncPendingTransactions();
                return;
            } catch (Exception e) {
                attempts++;
                System.out.println("Sync attempt failed: " + attempts);
                Thread.sleep(1000);
            }
        }

        throw new IllegalStateException("Sync failed after 3 attempts");

    }


    @Scheduled(fixedRate = 30000)
    public void automaticSync() throws Exception {
        if (offlineTransport.isConnected()) {
            try {
                syncWithRetry();
            } catch (Exception e) {
                System.out.println("Automatic sync failed: " + e.getMessage());
            }
        }
    }


}
