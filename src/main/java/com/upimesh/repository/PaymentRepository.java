package com.upimesh.repository;

import com.upimesh.model.Payment;
import com.upimesh.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface PaymentRepository extends JpaRepository<Payment,String> {
    List<Payment> findBySenderId(String senderId);

    List<Payment> findByReceiverId(String receiverId);

    List<Payment> findByStatus(PaymentStatus status);

    List<Payment> findBySenderIdAndStatus(String senderId,PaymentStatus status);

    List<Payment> findBySenderIdAndReceiverId(String senderId,String receiverId);
}
