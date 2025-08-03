package com.example.bankcards.exception;

public class EncododeCardNumberException extends RuntimeException {
    public EncododeCardNumberException(String format) {
        super(format);
    }
}
