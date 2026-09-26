package com.upimesh.service;

import com.upimesh.PaymentValidationException;
import com.upimesh.model.PaymentStatus;
import com.upimesh.model.SyncStatus;
import com.upimesh.model.Transaction;
import com.upimesh.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction createTransaction(Transaction transaction) {
        LocalDateTime now = LocalDateTime.now();

        if (transactionRepository.existsById(transaction.getTransactionId())) {
            throw new PaymentValidationException("Transaction ID already exists");
        }

        validateTransaction(transaction);

        transaction.setStatus(PaymentStatus.PENDING);

        transaction.setSyncStatus(SyncStatus.LOCAL);

        transaction.setCreatedAt(now);
        transaction.setUpdatedAt(now);



        return transactionRepository.save(transaction);
    }

    public Transaction findTransaction(String transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() ->
                        new RuntimeException("Transaction not found"));
    }

    public List<Transaction> findAllTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction updateTransactionStatus(
            String transactionId,
            PaymentStatus status) {

        Transaction transaction = findTransaction(transactionId);
        
        LocalDateTime now = LocalDateTime.now();
        transaction.setUpdatedAt(now);
        transaction.setStatus(status);

        if(status == PaymentStatus.SUCCESS || status == PaymentStatus.FAILED){
            transaction.setCompletedAt(LocalDateTime.now());
        }
        return transactionRepository.save(transaction);
    }

    private void validateTransaction(Transaction transaction) {

        if (transaction.getSenderId() == null ||
                transaction.getSenderId().isEmpty()) {
            throw new PaymentValidationException("Sender ID is required");
        }

        if (transaction.getReceiverId() == null ||
                transaction.getReceiverId().isEmpty()) {
            throw new PaymentValidationException("Receiver ID is required");
        }

        if (transaction.getSenderId().equals(transaction.getReceiverId())) {
            throw new PaymentValidationException("Sender and receiver cannot be the same");
        }

        if (transaction.getAmount() <= 0) {
            throw new PaymentValidationException("Amount must be greater than 0");
        }
    }

    public Transaction receiveTransaction(Transaction transaction) {
        if (transactionRepository.existsById(transaction.getTransactionId())) {
            throw new PaymentValidationException(
                    "Transaction already received");
        }

        validateTransaction(transaction);

        transaction.setStatus(PaymentStatus.PENDING);

        transaction.setSyncStatus(SyncStatus.SYNCED);

        return transactionRepository.save(transaction);
    }

    public List<Transaction> findPendingTransactions() {
        return transactionRepository.findBySyncStatus(SyncStatus.LOCAL);
    }

    public List<Transaction> findSyncedTransactions() {
        return transactionRepository.findBySyncStatus(SyncStatus.SYNCED);
    }

    public List<Transaction> findFailedTransactions() {
        return transactionRepository.findBySyncStatus(SyncStatus.FAILED);
    }

    public void retryFailedTransactions() {
        List<Transaction> failedTransactions =
                transactionRepository.findBySyncStatus(SyncStatus.FAILED);

        for (Transaction transaction : failedTransactions) {
            transaction.setSyncStatus(SyncStatus.LOCAL);
            transactionRepository.save(transaction);
        }
    }

    public long countSyncedTransactions() {
        return transactionRepository.countBySyncStatus(SyncStatus.SYNCED);
    }

    public long countAllTransactions() {
        return transactionRepository.count();
    }

    public long countFailedTransactions() {
        return transactionRepository.countBySyncStatus(SyncStatus.FAILED);
    }

    public long countPendingTransactions() {
        return transactionRepository.countBySyncStatus(SyncStatus.LOCAL);
    }
}
