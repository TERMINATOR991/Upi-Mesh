package com.upimesh.repository;

import com.upimesh.model.SyncStatus;
import com.upimesh.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction,String> {
    List<Transaction> findBySyncStatus(SyncStatus syncStatus);
    long countBySyncStatus(SyncStatus syncStatus);
    boolean existsByPacketHash(String packetHash);
}
