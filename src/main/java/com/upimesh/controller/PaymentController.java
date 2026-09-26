package com.upimesh.controller;

import com.upimesh.model.Payment;
import com.upimesh.model.PaymentRequest;
import com.upimesh.model.PaymentStatus;
import com.upimesh.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;


@RestController

public class PaymentController {

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    private final PaymentService paymentService;

    @GetMapping("/test")
    public String test() {
        return paymentService.test();
    }

    @GetMapping("/payments/{paymentId}")
    public Payment findPayment(@PathVariable String paymentId){
        return paymentService.findPayment(paymentId);
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public Payment createPayment(@RequestBody PaymentRequest request){
        return paymentService.createPayment(request);
    }

    @PutMapping("/payments/{paymentId}/status")
    public Payment updatePaymentStatus(
            @PathVariable String paymentId,
            @RequestParam PaymentStatus status) {

        return paymentService.updatePaymentStatus(paymentId, status);
    }

    @GetMapping("/payments")
    public Collection<Payment> getAllPayments(){
        return paymentService.getAllPayments();
    }

    @DeleteMapping("/payments/{paymentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePayment(@PathVariable String paymentId){
        paymentService.deletePayment(paymentId);
    }

    @GetMapping("/payments/count")
    public long getPaymentCount(){
        return paymentService.getPaymentCount();
    }

    @GetMapping("/payments/sender/{senderId}")
    public List<Payment> getPaymentsBySenderId(@PathVariable String senderId){
        return paymentService.getPaymentsBySender(senderId);
    }

    @GetMapping("/payments/receiver/{receiverId}")
    public List<Payment> getPaymentByReceiverId(@PathVariable String receiverId){
        return paymentService.getPaymentsByReceiver(receiverId);
    }

    @GetMapping("/payments/status/{status}")
    public List<Payment> getPaymentsByStatus(@PathVariable PaymentStatus status){
        return paymentService.getPaymentBystatus(status);
    }

    @GetMapping("/payments/sender/{senderId}/status/{status}")
    public List<Payment> getPaymentsBySenderAndStatus(
            @PathVariable String senderId,
            @PathVariable PaymentStatus status){
        return paymentService.getPaymentBySenderAndStatus(senderId,status);
    }

    @GetMapping("/payments/sender/{senderId}/receiver/{receiverId}")
    public List<Payment> getPaymentsBySenderAndReceiver(
            @PathVariable String senderId,
            @PathVariable String receiverId
    ){
        return paymentService.getPaymentsBySenderAndReceiver
                (senderId, receiverId);
    }
}
