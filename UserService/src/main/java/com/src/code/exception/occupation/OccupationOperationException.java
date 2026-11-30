package com.src.code.exception.occupation;

public class OccupationOperationException extends RuntimeException {

    public OccupationOperationException(String message) {
        super(message);
    }

    public OccupationOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}