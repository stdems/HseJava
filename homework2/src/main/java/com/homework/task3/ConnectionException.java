package com.homework.task3;

public class ConnectionException extends RuntimeException {
    public ConnectionException() {}
    public ConnectionException(String message) {
        super(message);
    }
    public ConnectionException(String message, Throwable mess) {
        super(message, mess);
    }
}