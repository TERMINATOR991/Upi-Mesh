package com.upimesh.service;

import com.upimesh.model.Account;
import com.upimesh.model.AccountRepository;
import com.upimesh.model.PaymentStatus;
import com.upimesh.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.upimesh.model.Transaction;


import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SettlementService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public SettlementService(AccountRepository accountRepository,
                             TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void settle(
            String senderId,
            String receiverId,
            double amount,
            String packetHash
    ) {

        Account sender = accountRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        Account receiver = accountRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));


        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException(
                    "Sender and receiver cannot be the same"
            );
        }

        if (sender.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        if (transactionRepository.existsByPacketHash(packetHash)) {
            throw new IllegalArgumentException(
                    "Transaction already settled"
            );
        }

        sender.setBalance(sender.getBalance() - amount);

        receiver.setBalance(receiver.getBalance() + amount);

        accountRepository.save(sender);
        accountRepository.save(receiver);

        Transaction transaction = new Transaction();

        transaction.setTransactionId(UUID.randomUUID().toString());
        transaction.setSenderId(senderId);
        transaction.setReceiverId(receiverId);
        transaction.setAmount(amount);
        transaction.setPacketHash(packetHash);

        transaction.setStatus(PaymentStatus.SUCCESS);
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setUpdatedAt(LocalDateTime.now());
        transaction.setCompletedAt(LocalDateTime.now());

        transactionRepository.save(transaction);
    }
}