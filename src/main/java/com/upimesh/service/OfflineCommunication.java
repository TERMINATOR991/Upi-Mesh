package com.upimesh.service;

import com.upimesh.model.Transaction;

public interface OfflineCommunication {
    String sendTransaction(Transaction transaction) throws Exception;

    Transaction receiveTransaction(String json) throws Exception;

}
