package com.src.code.exception.user;

public class LocationServiceUnavailableException
        extends RuntimeException {

    public LocationServiceUnavailableException(String message) {
        super(message);
    }
}