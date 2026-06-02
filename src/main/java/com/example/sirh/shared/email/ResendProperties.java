package com.example.sirh.shared.email;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Strongly-typed Resend configuration. Populated from {@code resend.*} keys in
 * {@code application.properties}. Secrets must come from environment variables
 * (never committed): {@code RESEND_API_KEY}.
 */
@Validated
@ConfigurationProperties(prefix = "resend")
public record ResendProperties(
        @NotBlank(message = "RESEND_API_KEY is required when app.email.provider=resend") String apiKey,
        @NotBlank(message = "resend.from is required") String from,
        String fromName,
        String baseUrl
) {
    public ResendProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://api.resend.com";
        }
        if (fromName == null || fromName.isBlank()) {
            fromName = "Service RH";
        }
    }

    /** Renders the "From" header as {@code "Name <email@domain>"} when a display name is configured. */
    public String formattedFromHeader() {
        return fromName == null || fromName.isBlank() ? from : fromName + " <" + from + ">";
    }
}
