package com.example.sirh.shared.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Diagnostics endpoints for the transactional email infrastructure (Resend).
 * <p>Secured to ADMIN via {@code /api/admin/**} in SecurityConfig. Lets an operator verify that
 * the verified production sender ({@code soufiane.codes}) can deliver to external mailboxes
 * (Gmail, Outlook, Yahoo) and inspect the configured sender — without touching business flows.</p>
 */
@RestController
@RequestMapping("/api/admin/email")
@Slf4j
public class EmailTestController {

    private final ObjectProvider<EmailService> emailServiceProvider;
    private final ObjectProvider<ResendProperties> propertiesProvider;

    public EmailTestController(ObjectProvider<EmailService> emailServiceProvider,
                              ObjectProvider<ResendProperties> propertiesProvider) {
        this.emailServiceProvider = emailServiceProvider;
        this.propertiesProvider = propertiesProvider;
    }

    /** Reports the effective sender configuration (no secrets) so operators can confirm the domain. */
    @GetMapping("/config")
    public ResponseEntity<EmailConfigResponse> config() {
        ResendProperties props = propertiesProvider.getIfAvailable();
        if (props == null) {
            return ResponseEntity.ok(new EmailConfigResponse(
                    false, null, null, null, false, false,
                    "Aucun fournisseur Resend actif (EMAIL_PROVIDER != resend). Les emails sont seulement journalises."));
        }
        return ResponseEntity.ok(new EmailConfigResponse(
                true,
                props.formattedFromHeader(),
                props.fromDomain(),
                props.verifiedDomain(),
                props.usesVerifiedDomain(),
                props.usesResendTestDomain(),
                props.usesResendTestDomain()
                        ? "Le domaine de test Resend est encore utilise : la livraison externe echouera."
                        : (props.usesVerifiedDomain() ? "OK : expediteur sur le domaine verifie." : "Domaine expediteur non verifie.")));
    }

    /**
     * Sends a real test email through the configured provider.
     *
     * @param to destination mailbox (use a Gmail/Outlook/Yahoo address to validate external delivery)
     */
    @PostMapping("/test")
    public ResponseEntity<EmailTestResponse> sendTest(@RequestParam("to") String to) {
        if (to == null || !to.contains("@")) {
            return ResponseEntity.badRequest().body(EmailTestResponse.failure(
                    null, to, "Adresse destinataire invalide."));
        }

        EmailService emailService = emailServiceProvider.getIfAvailable();
        if (emailService == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(EmailTestResponse.failure(
                    null, to, "Aucun fournisseur d'email actif. Definissez EMAIL_PROVIDER=resend et RESEND_API_KEY."));
        }

        EmailRequest request = EmailRequest.builder()
                .to(to.trim())
                .subject("Test de configuration email SIRH")
                .htmlBody("""
                        <div style="font-family:'Segoe UI',Arial,sans-serif;color:#0f172a;">
                          <h2 style="color:#1E3A8A;">Test d'envoi reussi</h2>
                          <p>Cet email confirme que l'infrastructure d'envoi (Resend) du SIRH est correctement
                          configuree sur le domaine verifie.</p>
                          <p style="color:#64748b;font-size:13px;">Email automatique de diagnostic — ne pas repondre.</p>
                        </div>
                        """)
                .textFallback("Test d'envoi reussi : l'infrastructure email SIRH (Resend) est correctement configuree.")
                .build();

        try {
            EmailSendResult result = emailService.send(request);
            log.info("Test email dispatched to={} from={} id={} status={}",
                    to, result.fromAddress(), result.messageId(), result.statusCode());
            return ResponseEntity.ok(new EmailTestResponse(
                    true, result.fromAddress(), to, result.messageId(), result.statusCode(), "ACCEPTED", null));
        } catch (EmailDeliveryException ex) {
            log.warn("Test email to={} failed: {}", to, ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(EmailTestResponse.failure(
                    null, to, ex.getMessage()));
        }
    }

    /** Sender configuration snapshot (no secrets). */
    public record EmailConfigResponse(
            boolean providerActive,
            String fromHeader,
            String fromDomain,
            String verifiedDomain,
            boolean usesVerifiedDomain,
            boolean usesResendTestDomain,
            String message) {
    }

    /** Result of a test send. */
    public record EmailTestResponse(
            boolean sent,
            String fromAddress,
            String to,
            String messageId,
            Integer statusCode,
            String deliveryStatus,
            String error) {

        static EmailTestResponse failure(String fromAddress, String to, String error) {
            return new EmailTestResponse(false, fromAddress, to, null, null, "FAILED", error);
        }
    }
}
