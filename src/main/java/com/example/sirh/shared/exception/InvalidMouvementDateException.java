package com.example.sirh.shared.exception;

public class InvalidMouvementDateException extends BadRequestException {

    public InvalidMouvementDateException(String message) {
        super(message);
    }
}
