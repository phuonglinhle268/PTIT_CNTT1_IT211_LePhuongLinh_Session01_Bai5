package org.example.java_web_service_session01_bai5.exception;

public class WishLimitExceededException extends RuntimeException {

    //hết lượt ước
    public WishLimitExceededException(String message) {
        super(message);
    }
}