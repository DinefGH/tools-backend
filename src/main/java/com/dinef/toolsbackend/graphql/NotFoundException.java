package com.dinef.toolsbackend.graphql;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}