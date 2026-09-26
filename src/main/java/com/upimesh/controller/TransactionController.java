package com.upimesh.controller;


import com.upimesh.model.PaymentStatus;
import com.upimesh.model.Transaction;
import com.upimesh.service.OfflineCommunicationService;
import com.upimesh.service.OfflineTransport;
import com.upimesh.service.TransactionService;

import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final OfflineCommunicationService offlineCommunicationService;
    private final OfflineTransport offlineTransport;

    public TransactionController(TransactionService transactionService, OfflineCommunicationService offlineCommunicationService, OfflineTransport offlineTransport) {
        this.transactionService = transactionService;
        this.offlineCommunicationService = offlineCommunicationService;
        this.offlineTransport = offlineTransport;
    }

    @PostMapping
    public Transaction createTransaction(@RequestBody Transaction transaction) {
        return transactionService.createTransaction(transaction);
    }

    @GetMapping("/{transactionId}")
    public Transaction findTransaction(@PathVariable String transactionId) {
        return transactionService.findTransaction(transactionId);
    }

    @GetMapping
    public List<Transaction> findAllTransactions() {
        return transactionService.findAllTransactions();
    }

    @PutMapping("/{transactionId}/status/{status}")
    public Transaction updateTransactionStatus(
            @PathVariable String transactionId,
            @PathVariable PaymentStatus status) {

        return transactionService.updateTransactionStatus(
                transactionId, status);
    }

    @PostMapping("/receive")

    public Transaction receiveTransaction(@RequestBody String json) throws Exception {

        Transaction transaction =
                offlineCommunicationService.receiveTransaction(json);

        return offlineCommunicationService.storeReceivedTransaction(transaction);
    }

    @PostMapping("/send")
    public String sendTransaction(@RequestBody Transaction transaction)
            throws Exception {

        return offlineCommunicationService.sendTransaction(transaction);
    }

    @GetMapping("/pending")
    public List<Transaction> getPendingTransactions() {
        return transactionService.findPendingTransactions();
    }

    @PostMapping("/sync")
    public String syncTransactions() throws Exception {

        return offlineCommunicationService.syncPendingTransactions();
    }

    @PostMapping("/sync/receive")
    public String receiveSyncedTransactions() throws Exception {

        offlineCommunicationService.storeReceivedTransactions();

        return "Success";
    }

    @PostMapping("/connect")
    public String connect() {
        offlineTransport.setConnected(true);
        return "Device connected";
    }

    @PostMapping("/disconnect")
    public String disconnect() {
        offlineTransport.setConnected(false);
        return "Device disconnected";
    }

    @GetMapping("/sync/status")
    public String syncStatus() {
        return "Sync scheduler is running";
    }

    @PostMapping("/sync/automatic")
    public String automaticSync() throws Exception {
        offlineCommunicationService.automaticSync();
        return "Automatic sync triggered";
    }

    @GetMapping("/sync/history")
    public List<Transaction> syncHistory() {
        return transactionService.findSyncedTransactions();
    }

    @GetMapping("/sync/pending")
    public List<Transaction> pendingSync() {
        return transactionService.findPendingTransactions();
    }

    @GetMapping("/device")
    public String deviceId() {
        return offlineTransport.getDeviceId();
    }

    @GetMapping("/connection")
    public boolean connectionStatus() {
        return offlineTransport.isConnected();
    }

    @GetMapping("/sync/success")
    public List<Transaction> successfulSyncs() {
        return transactionService.findSyncedTransactions();
    }

    @GetMapping("/sync/failed")
    public List<Transaction> failedSyncs() {
        return transactionService.findFailedTransactions();
    }

    @PostMapping("/sync/retry")
    public String retryFailedTransactions() throws Exception {
        transactionService.retryFailedTransactions();
        return offlineCommunicationService.syncPendingTransactions();
    }

    @GetMapping("/sync/count")
    public long syncCount() {
        return transactionService.countSyncedTransactions();
    }

    @GetMapping("/count")
    public long transactionCount() {
        return transactionService.countAllTransactions();
    }

    @GetMapping("/sync/summary")
    public String syncSummary() {
        long total = transactionService.countAllTransactions();
        long synced = transactionService.countSyncedTransactions();
        long failed = transactionService.countFailedTransactions();

        return       "Total: " + total
                + ", Synced: " + synced
                + ", Failed: " + failed;
    }

    @GetMapping("/sync/dashboard")
    public String syncDashboard() {

        long total = transactionService.countAllTransactions();
        long synced = transactionService.countSyncedTransactions();
        long failed = transactionService.countFailedTransactions();
        long pending = transactionService.countPendingTransactions();

        double syncPercentage = total == 0
                ? 0
                : Math.round((synced * 10000.0) / total) / 100.0;

        return "Total=" + total
                + " | Synced=" + synced
                + " | Failed=" + failed
                + " | Pending=" + pending
                + " | Sync Rate=" + syncPercentage + "%";
    }

    @GetMapping("/sync/health")
    public String syncHealth() {
        if (!offlineTransport.isConnected()) {
            return "OFFLINE";
        }

        return "ONLINE";
    }

    @PostMapping("/sync/retry-now")
    public String retryNow() throws Exception {
        offlineCommunicationService.syncWithRetry();
        return "Retry sync completed";
    }

    @GetMapping("/{transactionId}/status")
    public String transactionStatus(@PathVariable String transactionId) {
        Transaction transaction =
                transactionService.findTransaction(transactionId);

        return "Transaction=" + transaction.getTransactionId()
                + " | Status=" + transaction.getStatus()
                + " | SyncStatus=" + transaction.getSyncStatus();
    }

    @GetMapping("/{transactionId}/summary")
    public String transactionSummary(@PathVariable String transactionId) {

        Transaction transaction =
                transactionService.findTransaction(transactionId);

        return "ID=" + transaction.getTransactionId()
                + " | Sender=" + transaction.getSenderId()
                + " | Receiver=" + transaction.getReceiverId()
                + " | Amount=" + transaction.getAmount()
                + " | Status=" + transaction.getStatus()
                + " | Sync=" + transaction.getSyncStatus();
    }
    
}
