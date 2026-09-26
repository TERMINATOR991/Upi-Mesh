package com.upimesh.model;

public class PaymentRequest {

    private String senderId;
    private String receiverId;
    private double amount;

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public PaymentRequest(String senderId,String receiverId,double amount){
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.amount = amount;
    }

}
