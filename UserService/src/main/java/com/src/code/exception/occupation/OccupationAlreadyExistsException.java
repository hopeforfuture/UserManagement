package com.src.code.exception.occupation;

public class OccupationAlreadyExistsException extends RuntimeException {

    public OccupationAlreadyExistsException(String message) {
        super(message);
    }
}