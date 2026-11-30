package com.src.code.exception.occupation;

public class OccupationNotFoundException extends RuntimeException {

    public OccupationNotFoundException(String message) {
        super(message);
    }
}