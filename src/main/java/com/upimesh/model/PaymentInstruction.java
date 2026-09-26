package com.upimesh.model;

public class PaymentInstruction {

    private String senderId;
    private String receiverId;
    private double amount;
    private long signedAt;

    public PaymentInstruction() {
    }

    public PaymentInstruction(String senderId, String receiverId,
                              double amount, long signedAt) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.signedAt = signedAt;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public long getSignedAt() {
        return signedAt;
    }

    public void setSignedAt(long signedAt) {
        this.signedAt = signedAt;
    }
}