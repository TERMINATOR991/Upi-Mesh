package com.upimesh.service;

import com.upimesh.PaymentNotFoundException;
import com.upimesh.PaymentValidationException;
import com.upimesh.model.Payment;
import com.upimesh.model.PaymentRequest;
import com.upimesh.model.PaymentStatus;
import com.upimesh.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

import java.util.Collection;



@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;


    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
//        addSamplePayment();
    }

    public String test() {
        return "Payment Service Working";
    }

    public void validatePayment(PaymentRequest request){

        if(request.getSenderId()==null || request.getSenderId().isEmpty()) {
            throw new PaymentValidationException("Sender cannot be empty");
        }

        if(request.getReceiverId()==null || request.getReceiverId().isEmpty()){
            throw new PaymentValidationException("Receiver cannot be empty");
        }

        if(request.getSenderId().equals(request.getReceiverId())){
            throw new PaymentValidationException("Sender and Receiver cannot be the same");
        }

        if(request.getAmount() <= 0){
            throw new PaymentValidationException("Amount must be greater than 0");
        }


        System.out.println("Payment from " + request.getSenderId()
                + " to " + request.getReceiverId()
                + " amount: " + request.getAmount());
    }

    public Payment findPayment(String paymentId){
        return paymentRepository.findById(paymentId)
                .orElseThrow(()->
                        new PaymentNotFoundException("Payment Not Found " +paymentId));
    }

    public Payment createPayment(PaymentRequest request) {

        validatePayment(request);

        Payment payment = new Payment();
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setSenderId(request.getSenderId());
        payment.setReceiverId(request.getReceiverId());
        payment.setAmount(request.getAmount());

        payment.setStatus(PaymentStatus.PENDING);

        LocalDateTime now = LocalDateTime.now();

        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);

        paymentRepository.save(payment);

        return payment;
    }

    // update payment
    @Transactional

    public Payment updatePaymentStatus(String paymentId, PaymentStatus status) {
        Payment payment = findPayment(paymentId);

        if(status != PaymentStatus.SUCCESS && status != PaymentStatus.FAILED){
            throw new PaymentValidationException("Payment can only be updated to success or failed");
        }

        if(payment.getStatus()== PaymentStatus.SUCCESS ||
                payment.getStatus()== PaymentStatus.FAILED){
            throw new PaymentValidationException("Completed payment status cannot be changed");
        }

        LocalDateTime now=LocalDateTime.now();

        payment.setStatus(status);

        if (status == PaymentStatus.SUCCESS || status == PaymentStatus.FAILED) {
            payment.setCompletedAt(now);
        }

        payment.setUpdatedAt(now);

        payment.setStatus(status);

        paymentRepository.save(payment);

        return payment;
    }

    // get all payments

    public List<Payment> getAllPayments(){
        return paymentRepository.findAll();
    }

    // Delete a Payment

    public void deletePayment(String paymentId){
        findPayment(paymentId);
        paymentRepository.deleteById(paymentId);

    }

    //expose the number of stored payments.

    public long getPaymentCount(){
        return paymentRepository.count();
    }

    public List<Payment> getPaymentsBySender(String senderId){
        return paymentRepository.findBySenderId(senderId);
    }

    public List<Payment> getPaymentsByReceiver(String receiverId){
        return paymentRepository.findByReceiverId(receiverId);
    }

    public List<Payment> getPaymentBystatus(PaymentStatus status){
        return paymentRepository.findByStatus(status);
    }

    public List<Payment> getPaymentBySenderAndStatus(
            String senderId, PaymentStatus status) {
        return paymentRepository.findBySenderIdAndStatus(senderId,status);
    }

    public List<Payment> getPaymentsBySenderAndReceiver(
            String senderId, String receiverId) {

        return paymentRepository.findBySenderIdAndReceiverId(
                senderId, receiverId);
    }

}