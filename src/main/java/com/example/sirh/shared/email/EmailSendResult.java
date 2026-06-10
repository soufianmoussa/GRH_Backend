package com.example.sirh.shared.email;

/**
 * Outcome of a successful {@link EmailService#send(EmailRequest)} call.
 *
 * @param messageId provider-assigned id of the queued message (Resend "id"), may be null
 * @param statusCode HTTP status returned by the provider (e.g. 200/202)
 * @param fromAddress the verified sender address actually used for the message
 */
public record EmailSendResult(String messageId, int statusCode, String fromAddress) {
}
