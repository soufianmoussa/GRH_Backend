package com.example.sirh.exception;

public class InvalidMouvementDateException extends BadRequestException {

    public InvalidMouvementDateException(String message) {
        super(message);
    }
}
