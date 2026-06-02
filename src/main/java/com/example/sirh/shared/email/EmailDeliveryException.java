package com.example.sirh.shared.email;

/**
 * Raised when an {@link EmailService} provider rejects a message or is unreachable.
 * <p>The onboarding outbox dispatcher catches it and marks the row as FAILED so a
 * retry job can pick it up later.</p>
 */
public class EmailDeliveryException extends RuntimeException {

    public EmailDeliveryException(String message) {
        super(message);
    }

    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
