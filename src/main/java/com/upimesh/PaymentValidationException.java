package com.upimesh;

public class PaymentValidationException extends IllegalArgumentException{

    public PaymentValidationException(String message) {
        super(message);
    }

}
