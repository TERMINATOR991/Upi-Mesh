package com.upimesh;

public class ErrorResponse {
    private String message;
    private int status;

    public ErrorResponse(String msg, int sts){
        this.message = msg;
        this.status = sts;
    }

    public String getMessage() {
        return message;
    }

    public int getStatus() {
        return status;
    }
}
