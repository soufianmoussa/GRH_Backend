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
        String baseUrl,
        String verifiedDomain
) {
    public ResendProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://api.resend.com";
        }
        if (fromName == null || fromName.isBlank()) {
            fromName = "Service RH";
        }
        if (verifiedDomain == null || verifiedDomain.isBlank()) {
            verifiedDomain = "soufiane.codes";
        }
    }

    /** Renders the "From" header as {@code "Name <email@domain>"} when a display name is configured. */
    public String formattedFromHeader() {
        return fromName == null || fromName.isBlank() ? from : fromName + " <" + from + ">";
    }

    /** Domain part of the configured sender address (lower-cased), or empty if malformed. */
    public String fromDomain() {
        if (from == null) {
            return "";
        }
        int at = from.lastIndexOf('@');
        return at >= 0 ? from.substring(at + 1).trim().toLowerCase() : "";
    }

    /** True when the sender belongs to the verified production domain. */
    public boolean usesVerifiedDomain() {
        return fromDomain().equalsIgnoreCase(verifiedDomain);
    }

    /** True when the sender still points at Resend's shared test domain (not deliverable to externals). */
    public boolean usesResendTestDomain() {
        return fromDomain().endsWith("resend.dev");
    }
}
