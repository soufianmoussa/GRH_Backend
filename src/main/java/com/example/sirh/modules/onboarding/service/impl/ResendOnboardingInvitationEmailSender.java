package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.onboarding.service.OnboardingInvitationEmailSender;
import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationEmailMessage;
import com.example.sirh.shared.email.EmailRequest;
import com.example.sirh.shared.email.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Sends onboarding invitations via the shared {@link EmailService} (Resend in production).
 * <p>Composes a branded HTML email containing the agent's name, the activation link and the
 * link expiration date. Activated when {@code app.email.provider=resend}.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.email.provider", havingValue = "resend")
public class ResendOnboardingInvitationEmailSender implements OnboardingInvitationEmailSender {

    private static final DateTimeFormatter EXPIRES_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.FRENCH);

    private final EmailService emailService;

    @Override
    public void send(OnboardingInvitationEmailMessage message) {
        String displayName = message.recipientName() == null || message.recipientName().isBlank()
                ? "Bonjour"
                : "Bonjour " + escapeHtml(message.recipientName());

        String expiresLabel = message.expiresAt() == null
                ? ""
                : message.expiresAt().format(EXPIRES_FORMATTER);

        String html = renderHtml(displayName, message.activationLink(), expiresLabel,
                message.supportMessage());
        String text = renderText(displayName, message.activationLink(), expiresLabel,
                message.supportMessage());

        emailService.send(EmailRequest.builder()
                .to(message.email())
                .recipientName(message.recipientName())
                .subject("Activation de votre espace SIRH")
                .htmlBody(html)
                .textFallback(text)
                .build());
    }

    private String renderHtml(String greeting, String link, String expires, String supportMessage) {
        String safeLink = escapeAttribute(link);
        String safeSupport = supportMessage == null ? "" : escapeHtml(supportMessage);
        String expiresBlock = expires.isEmpty() ? "" :
                "<p style=\"margin:0 0 16px;color:#475569;font-size:14px;\">"
                        + "Ce lien est valable jusqu'au <strong>" + expires + "</strong>."
                        + "</p>";

        return """
                <!doctype html>
                <html lang="fr">
                  <head>
                    <meta charset="utf-8">
                    <title>Activation de votre espace SIRH</title>
                  </head>
                  <body style="margin:0;padding:0;background:#f4f8fc;font-family:'Segoe UI',Roboto,Arial,sans-serif;color:#0f172a;">
                    <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background:#f4f8fc;padding:32px 16px;">
                      <tr>
                        <td align="center">
                          <table role="presentation" width="560" cellpadding="0" cellspacing="0" style="background:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 12px 32px rgba(15,23,42,0.08);">
                            <tr>
                              <td style="background:#1E3A8A;padding:28px 32px;color:#ffffff;">
                                <div style="font-size:13px;font-weight:600;letter-spacing:0.08em;text-transform:uppercase;opacity:0.85;">Bienvenue chez nous</div>
                                <div style="font-size:22px;font-weight:700;margin-top:6px;">Activation de votre espace SIRH</div>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:32px;">
                                <p style="margin:0 0 16px;font-size:16px;">%s,</p>
                                <p style="margin:0 0 16px;font-size:15px;line-height:1.55;color:#334155;">
                                  Votre dossier d'integration vient d'etre cree. Pour acceder a votre espace
                                  personnel et definir votre mot de passe, cliquez sur le bouton ci-dessous.
                                </p>
                                <table role="presentation" cellpadding="0" cellspacing="0" style="margin:24px 0;">
                                  <tr>
                                    <td style="border-radius:10px;background:#0F8B9D;">
                                      <a href="%s"
                                         style="display:inline-block;padding:14px 28px;font-size:15px;font-weight:600;color:#ffffff;text-decoration:none;border-radius:10px;">
                                        Activer mon compte
                                      </a>
                                    </td>
                                  </tr>
                                </table>
                                %s
                                <p style="margin:0 0 8px;font-size:13px;color:#64748b;">
                                  Si le bouton ne fonctionne pas, copiez/collez ce lien dans votre navigateur :
                                </p>
                                <p style="margin:0 0 24px;font-size:13px;word-break:break-all;">
                                  <a href="%s" style="color:#0F8B9D;text-decoration:none;">%s</a>
                                </p>
                                <hr style="border:none;border-top:1px solid #e2e8f0;margin:24px 0;">
                                <p style="margin:0;font-size:12px;color:#94a3b8;line-height:1.5;">
                                  %s
                                </p>
                              </td>
                            </tr>
                            <tr>
                              <td style="background:#f8fafc;padding:18px 32px;text-align:center;font-size:12px;color:#94a3b8;">
                                Cet email a ete envoye automatiquement, merci de ne pas y repondre.
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>
                    </table>
                  </body>
                </html>
                """.formatted(greeting, safeLink, expiresBlock, safeLink, safeLink, safeSupport);
    }

    private String renderText(String greeting, String link, String expires, String supportMessage) {
        StringBuilder sb = new StringBuilder();
        sb.append(greeting).append(",\n\n")
                .append("Votre dossier d'integration vient d'etre cree.\n")
                .append("Activez votre compte SIRH en suivant ce lien :\n\n")
                .append(link).append("\n\n");
        if (!expires.isEmpty()) {
            sb.append("Ce lien est valable jusqu'au ").append(expires).append(".\n\n");
        }
        if (supportMessage != null && !supportMessage.isBlank()) {
            sb.append(supportMessage).append("\n");
        }
        return sb.toString();
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String escapeAttribute(String value) {
        if (value == null) return "";
        return value.replace("\"", "%22").replace("<", "%3C").replace(">", "%3E");
    }
}
