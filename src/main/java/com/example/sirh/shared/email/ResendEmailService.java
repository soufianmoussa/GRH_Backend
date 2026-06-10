package com.example.sirh.shared.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Resend-backed {@link EmailService}. Uses Spring's native {@link RestClient}
 * (no SDK dependency) to POST against {@code /emails}. Activated when
 * {@code app.email.provider=resend}.
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "app.email.provider", havingValue = "resend")
@EnableConfigurationProperties(ResendProperties.class)
public class ResendEmailService implements EmailService {

    private final ResendProperties properties;
    private final RestClient restClient;

    public ResendEmailService(ResendProperties properties, RestClient.Builder builder) {
        this.properties = properties;
        this.restClient = builder
                .baseUrl(properties.baseUrl())
                .defaultHeader("Authorization", "Bearer " + properties.apiKey())
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /** Logs the effective sender configuration once at startup and flags non-production domains. */
    @jakarta.annotation.PostConstruct
    void logSenderConfiguration() {
        log.info("Resend email provider active — from='{}' (domain={}, verifiedDomain={})",
                properties.formattedFromHeader(), properties.fromDomain(), properties.verifiedDomain());
        if (properties.usesResendTestDomain()) {
            log.error("Resend sender '{}' still uses the shared test domain. Emails to EXTERNAL recipients "
                    + "(Gmail/Outlook/Yahoo) will be REJECTED. Set RESEND_FROM to an address on the verified "
                    + "domain '{}'.", properties.from(), properties.verifiedDomain());
        } else if (!properties.usesVerifiedDomain()) {
            log.warn("Resend sender domain '{}' does not match the verified domain '{}'. Delivery may fail "
                    + "until this domain is verified in Resend.", properties.fromDomain(), properties.verifiedDomain());
        }
    }

    @Override
    public EmailSendResult send(EmailRequest request) {
        Map<String, Object> payload = buildPayload(request);
        try {
            org.springframework.http.ResponseEntity<Map> entity = restClient.post()
                    .uri("/emails")
                    .body(payload)
                    .retrieve()
                    .toEntity(Map.class);
            int status = entity.getStatusCode().value();
            Map<?, ?> body = entity.getBody();
            Object id = body == null ? null : body.get("id");
            log.info("Resend accepted email from={} to={} subject='{}' status={} id={}",
                    properties.from(), maskRecipient(request.to()), request.subject(), status, id);
            return new EmailSendResult(id == null ? null : id.toString(), status, properties.from());
        } catch (HttpStatusCodeException ex) {
            HttpStatusCode status = ex.getStatusCode();
            String body = ex.getResponseBodyAsString();
            log.warn("Resend rejected email from={} to={} status={} body={}",
                    properties.from(), maskRecipient(request.to()), status.value(), body);
            throw new EmailDeliveryException(
                    "Resend rejected the request (" + status.value() + "): " + extractMessage(body), ex);
        } catch (ResourceAccessException ex) {
            log.warn("Resend unreachable while sending to={}: {}", maskRecipient(request.to()), ex.getMessage());
            throw new EmailDeliveryException("Resend is unreachable: " + ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            log.warn("Unexpected error contacting Resend for to={}: {}", maskRecipient(request.to()), ex.getMessage());
            throw new EmailDeliveryException("Unexpected error while contacting Resend", ex);
        }
    }

    private Map<String, Object> buildPayload(EmailRequest request) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("from", properties.formattedFromHeader());
        payload.put("to", new String[]{request.to()});
        payload.put("subject", request.subject());
        payload.put("html", request.htmlBody());
        if (request.textFallback() != null && !request.textFallback().isBlank()) {
            payload.put("text", request.textFallback());
        }
        if (!request.replyTo().isEmpty()) {
            payload.put("reply_to", request.replyTo().toArray(new String[0]));
        }
        return payload;
    }

    private String extractMessage(String body) {
        if (body == null || body.isBlank()) {
            return "(empty body)";
        }
        // The Resend API returns {"message":"...","name":"..."} on errors. We don't pull in a
        // JSON parser here — just truncate so we don't leak details into logs/audit fields.
        return body.length() > 500 ? body.substring(0, 500) + "..." : body;
    }

    private String maskRecipient(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        int at = email.indexOf('@');
        String local = email.substring(0, at);
        if (local.length() <= 2) {
            return local.charAt(0) + "***" + email.substring(at);
        }
        return local.substring(0, 2) + "***" + email.substring(at);
    }

    /**
     * Registers a default {@link RestClient.Builder} when none exists in the context.
     * Spring Boot already provides one in most setups; this fallback keeps the bean
     * graph resolvable in slice tests.
     */
    @Configuration
    static class RestClientFallbackConfig {
        @org.springframework.context.annotation.Bean
        @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
        RestClient.Builder restClientBuilder() {
            return RestClient.builder();
        }
    }
}
