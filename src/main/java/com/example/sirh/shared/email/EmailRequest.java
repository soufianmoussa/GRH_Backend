package com.example.sirh.shared.email;

import java.util.List;
import java.util.Objects;

/**
 * Immutable email payload accepted by {@link EmailService}.
 * <p>Use the builder for readability at call sites.</p>
 */
public record EmailRequest(
        String to,
        String recipientName,
        String subject,
        String htmlBody,
        String textFallback,
        List<String> replyTo
) {
    public EmailRequest {
        Objects.requireNonNull(to, "to is required");
        Objects.requireNonNull(subject, "subject is required");
        Objects.requireNonNull(htmlBody, "htmlBody is required");
        replyTo = replyTo == null ? List.of() : List.copyOf(replyTo);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String to;
        private String recipientName;
        private String subject;
        private String htmlBody;
        private String textFallback;
        private List<String> replyTo = List.of();

        public Builder to(String to) { this.to = to; return this; }
        public Builder recipientName(String recipientName) { this.recipientName = recipientName; return this; }
        public Builder subject(String subject) { this.subject = subject; return this; }
        public Builder htmlBody(String htmlBody) { this.htmlBody = htmlBody; return this; }
        public Builder textFallback(String textFallback) { this.textFallback = textFallback; return this; }
        public Builder replyTo(List<String> replyTo) { this.replyTo = replyTo; return this; }

        public EmailRequest build() {
            return new EmailRequest(to, recipientName, subject, htmlBody, textFallback, replyTo);
        }
    }
}
