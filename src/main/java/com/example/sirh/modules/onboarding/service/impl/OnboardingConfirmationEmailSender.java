package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.shared.email.EmailDeliveryException;
import com.example.sirh.shared.email.EmailRequest;
import com.example.sirh.shared.email.EmailSendResult;
import com.example.sirh.shared.email.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

/**
 * Sends the "your Agent workspace is ready" confirmation email once an onboarding is validated by an admin.
 *
 * <p>Provider-agnostic: when no {@link EmailService} is active (e.g. {@code app.email.provider=log}) the
 * call is a no-op log. Delivery failures are logged but never propagated, so a mail outage can never roll
 * back or block the business validation.</p>
 */
@Component
@Slf4j
public class OnboardingConfirmationEmailSender {

    private final ObjectProvider<EmailService> emailServiceProvider;

    public OnboardingConfirmationEmailSender(ObjectProvider<EmailService> emailServiceProvider) {
        this.emailServiceProvider = emailServiceProvider;
    }

    /**
     * Notifies the agent that their account is active. Best-effort: any error is logged and swallowed.
     *
     * @param toEmail   agent's email (their account username)
     * @param agentName display name for the greeting (may be blank)
     */
    public void sendAccountReady(String toEmail, String agentName) {
        if (toEmail == null || !toEmail.contains("@")) {
            log.warn("Onboarding confirmation email skipped: invalid recipient '{}'", toEmail);
            return;
        }
        EmailService emailService = emailServiceProvider.getIfAvailable();
        if (emailService == null) {
            log.info("Onboarding confirmation email not sent (no email provider active) for {}", maskRecipient(toEmail));
            return;
        }

        String greeting = (agentName == null || agentName.isBlank())
                ? "Bonjour"
                : "Bonjour " + escapeHtml(agentName);
        try {
            EmailSendResult result = emailService.send(EmailRequest.builder()
                    .to(toEmail.trim())
                    .recipientName(agentName)
                    .subject("Votre espace Agent est pret")
                    .htmlBody(renderHtml(greeting))
                    .textFallback(renderText(greeting))
                    .build());
            log.info("Onboarding confirmation email sent to={} id={} status={}",
                    maskRecipient(toEmail), result.messageId(), result.statusCode());
        } catch (EmailDeliveryException ex) {
            // Métier déjà validé : on n'annule rien, on journalise l'échec pour suivi/retry manuel.
            log.error("Onboarding confirmation email FAILED for {} (validation not affected): {}",
                    maskRecipient(toEmail), ex.getMessage());
        }
    }

    private String renderHtml(String greeting) {
        return """
                <!doctype html>
                <html lang="fr">
                  <head><meta charset="utf-8"><title>Votre espace Agent est pret</title></head>
                  <body style="margin:0;padding:0;background:#f4f8fc;font-family:'Segoe UI',Roboto,Arial,sans-serif;color:#0f172a;">
                    <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background:#f4f8fc;padding:32px 16px;">
                      <tr><td align="center">
                        <table role="presentation" width="560" cellpadding="0" cellspacing="0" style="background:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 12px 32px rgba(15,23,42,0.08);">
                          <tr><td style="background:#16A34A;padding:28px 32px;color:#ffffff;">
                            <div style="font-size:13px;font-weight:600;letter-spacing:0.08em;text-transform:uppercase;opacity:0.9;">Dossier valide</div>
                            <div style="font-size:22px;font-weight:700;margin-top:6px;">Votre espace Agent est pret</div>
                          </td></tr>
                          <tr><td style="padding:32px;">
                            <p style="margin:0 0 16px;font-size:16px;">%s,</p>
                            <p style="margin:0 0 16px;font-size:15px;line-height:1.55;color:#334155;">
                              Votre dossier d'integration a ete <strong>valide avec succes</strong>.
                            </p>
                            <p style="margin:0 0 16px;font-size:15px;line-height:1.55;color:#334155;">
                              Votre espace Agent est desormais pret. Vous pouvez vous connecter a la plateforme
                              pour acceder a vos informations, vos documents et vos services RH.
                            </p>
                            <hr style="border:none;border-top:1px solid #e2e8f0;margin:24px 0;">
                            <p style="margin:0;font-size:14px;color:#475569;">Cordialement,<br>L'equipe RH</p>
                          </td></tr>
                          <tr><td style="background:#f8fafc;padding:18px 32px;text-align:center;font-size:12px;color:#94a3b8;">
                            Cet email a ete envoye automatiquement, merci de ne pas y repondre.
                          </td></tr>
                        </table>
                      </td></tr>
                    </table>
                  </body>
                </html>
                """.formatted(greeting);
    }

    private String renderText(String greeting) {
        return greeting + ",\n\n"
                + "Votre dossier d'integration a ete valide avec succes.\n"
                + "Votre espace Agent est desormais pret : vous pouvez vous connecter a la plateforme pour "
                + "acceder a vos informations, vos documents et vos services RH.\n\n"
                + "Cordialement,\nL'equipe RH\n";
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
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
}
