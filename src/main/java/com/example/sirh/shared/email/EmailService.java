package com.example.sirh.shared.email;

/**
 * Provider-agnostic transactional email sender.
 * <p>Implementations are free to use SMTP, Resend, SES, etc. Callers should never depend
 * on a concrete provider — inject this interface instead. The reusable seam keeps the
 * onboarding module decoupled from the email vendor.</p>
 */
public interface EmailService {

    /**
     * Sends a transactional HTML email synchronously.
     *
     * @param request payload describing recipient, subject and body
     * @return delivery metadata (provider message id, HTTP status, sender used)
     * @throws EmailDeliveryException if the provider rejects the request or is unreachable
     */
    EmailSendResult send(EmailRequest request);
}
