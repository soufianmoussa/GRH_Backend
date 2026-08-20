package com.example.sirh.modules.assistant.service;

import com.example.sirh.modules.assistant.dto.AssistantContextDto;
import com.example.sirh.modules.assistant.dto.NavScreenDto;
import com.example.sirh.modules.onboarding.dto.OnboardingAssistantContextDto;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Turns the per-request {@link AssistantContextDto} into a compact, human-readable
 * context block that is appended to the assistant's static system instruction.
 *
 * <p><strong>Security:</strong> the authoritative roles are re-derived from the JWT
 * (Spring {@code SecurityContext}), never trusted from the client. Screens whose
 * roles do not intersect the JWT roles are dropped, so a tampered client can never
 * make the assistant describe screens the user is not actually allowed to reach.
 */
@Component
public class AssistantPromptBuilder {

    /**
     * Build the dynamic context section, or an empty string when there is nothing
     * useful to add (the assistant then falls back to its generic behaviour).
     */
    public String build(AssistantContextDto context) {
        return build(context, null);
    }

    /**
     * Build the dynamic context section, optionally extended with an onboarding-copilot
     * block when {@code onboarding} is supplied (the caller only passes it for a real AGENT
     * in onboarding mode — see {@code ChatServiceImpl}).
     */
    public String build(AssistantContextDto context, OnboardingAssistantContextDto onboarding) {
        String navBlock = buildNavBlock(context);
        String onboardingBlock = onboarding == null ? "" : buildOnboardingBlock(onboarding);
        return navBlock + onboardingBlock;
    }

    private String buildNavBlock(AssistantContextDto context) {
        Set<String> jwtRoles = currentJwtRoles();

        // Effective role: the claimed active role only if the JWT confirms it.
        String activeRole = (context != null && context.activeRole() != null
                && jwtRoles.contains(context.activeRole().toUpperCase()))
                ? context.activeRole().toUpperCase()
                : jwtRoles.stream().findFirst().orElse(null);

        List<NavScreenDto> screens = context == null ? List.of()
                : context.safeAccessibleScreens().stream()
                        .filter(s -> intersects(s.safeRoles(), jwtRoles))
                        .toList();

        if (activeRole == null && screens.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n\n=== CONTEXTE UTILISATEUR (live) ===\n");
        sb.append("Utilise EXCLUSIVEMENT ce contexte pour guider la navigation. ")
          .append("Ne mentionne jamais d'écran absent de la liste ci-dessous.\n");

        if (activeRole != null) {
            sb.append("- Rôle actif : ").append(activeRole).append('\n');
        }
        if (!jwtRoles.isEmpty()) {
            sb.append("- Rôles de l'utilisateur : ").append(String.join(", ", jwtRoles)).append('\n');
        }
        if (context != null && notBlank(context.currentScreen())) {
            sb.append("- Écran actuel : ").append(context.currentScreen());
            if (notBlank(context.currentRoute())) {
                sb.append(" (").append(context.currentRoute()).append(')');
            }
            sb.append('\n');
        }
        if (context != null && notBlank(context.locale())) {
            sb.append("- Langue de l'interface : ").append(context.locale()).append('\n');
        }

        if (!screens.isEmpty()) {
            sb.append("\nÉcrans accessibles à cet utilisateur (").append(screens.size())
              .append("), groupés par module. Cite TOUJOURS la route exacte (ex. /conge) ")
              .append("pour qu'un bouton de navigation puisse être proposé :\n");

            Map<String, List<NavScreenDto>> byModule = screens.stream()
                    .collect(Collectors.groupingBy(
                            s -> notBlank(s.module()) ? s.module() : "Autres",
                            LinkedHashMap::new,
                            Collectors.toList()));

            byModule.forEach((module, list) -> {
                sb.append("\n## ").append(module).append('\n');
                for (NavScreenDto s : list) {
                    sb.append("- ").append(safe(s.label())).append(" — route: ").append(safe(s.route()));
                    if (notBlank(s.description())) {
                        sb.append(" — ").append(s.description());
                    }
                    if (!s.safeActions().isEmpty()) {
                        sb.append(" — actions: ").append(String.join("; ", s.safeActions()));
                    }
                    sb.append('\n');
                }
            });
        }

        sb.append("=== FIN DU CONTEXTE ===\n");
        return sb.toString();
    }

    /**
     * Onboarding-copilot block: behaviour rules (guide/explain only, never act, own data only)
     * plus the connected agent's live onboarding state. Appended after the navigation block.
     */
    private String buildOnboardingBlock(OnboardingAssistantContextDto onb) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n\n=== MODE ONBOARDING (copilote d'intégration) ===\n");
        sb.append("Tu assistes l'agent connecté PENDANT son onboarding (avant la validation admin). ")
          .append("Règles STRICTES :\n")
          .append("- Tu GUIDES, EXPLIQUES et RECOMMANDES uniquement. Tu ne peux JAMAIS valider, rejeter, ")
          .append("supprimer ou modifier le dossier : la validation finale est une action ADMIN.\n")
          .append("- Réponds EXCLUSIVEMENT au sujet de l'onboarding de CET agent. N'expose jamais de ")
          .append("données admin ni d'autres agents.\n")
          .append("- Aide-le à comprendre l'étape courante, les documents requis, ce qui manque, pourquoi ")
          .append("il ne peut pas encore soumettre, les documents refusés et ce qui se passe après l'envoi.\n");

        sb.append("\nÉtat du dossier de l'agent :\n");
        sb.append("- Statut : ").append(humanStatus(onb.status())).append('\n');
        if (notBlank(onb.currentStep())) {
            sb.append("- Étape courante : ").append(humanStep(onb.currentStep())).append('\n');
        }
        sb.append("- Progression : ").append(onb.progressPercent()).append("%\n");
        if (onb.completedSteps() != null && !onb.completedSteps().isEmpty()) {
            sb.append("- Étapes terminées : ")
              .append(onb.completedSteps().stream().map(this::humanStep).collect(Collectors.joining(", ")))
              .append('\n');
        }
        if (onb.missingItems() == null || onb.missingItems().isEmpty()) {
            sb.append("- Éléments obligatoires manquants : aucun (le dossier semble complet).\n");
        } else {
            sb.append("- Éléments obligatoires manquants : ")
              .append(String.join(" ; ", onb.missingItems())).append('\n');
        }
        if (onb.rejectedDocuments() != null && !onb.rejectedDocuments().isEmpty()) {
            sb.append("- Documents refusés par l'admin (à corriger puis re-téléverser) :\n");
            for (OnboardingAssistantContextDto.RejectedDocument d : onb.rejectedDocuments()) {
                sb.append("    • ").append(safe(d.title()));
                if (notBlank(d.reason())) {
                    sb.append(" — motif : ").append(d.reason());
                }
                sb.append('\n');
            }
        }
        if (notBlank(onb.rejectionReason())) {
            sb.append("- Motif de rejet du dossier : ").append(onb.rejectionReason()).append('\n');
        }
        sb.append("- Peut soumettre maintenant : ").append(onb.canSubmit() ? "oui" : "non").append('\n');
        if (!onb.canSubmit()) {
            sb.append("  (Explique clairement ce qui bloque la soumission à partir des éléments ci-dessus.)\n");
        }

        sb.append("\nAprès soumission : le dossier passe « en attente de validation », un admin le vérifie, ")
          .append("puis il est VALIDÉ (le compte SIRH est activé et l'agent accède à son espace) ou ")
          .append("REJETÉ avec un motif à corriger avant de re-soumettre.\n");
        sb.append("=== FIN DU MODE ONBOARDING ===\n");
        return sb.toString();
    }

    private String humanStatus(String status) {
        if (status == null) {
            return "inconnu";
        }
        return switch (status) {
            case "PROFILE_INCOMPLETE" -> "Profil incomplet";
            case "IN_PROGRESS" -> "En cours";
            case "PENDING_VALIDATION" -> "En attente de validation";
            case "VALIDATED" -> "Validé";
            case "ACTIVE" -> "Actif";
            case "REJECTED" -> "Rejeté";
            default -> status;
        };
    }

    private String humanStep(String step) {
        if (step == null) {
            return "";
        }
        return switch (step) {
            case "MATRICULE_ALLOCATION" -> "Attribution du matricule";
            case "ACCOUNT_ACTIVATION" -> "Activation du compte";
            case "PROFILE" -> "Profil";
            case "DOCUMENTS" -> "Documents";
            case "REVIEW" -> "Vérification";
            case "VALIDATION" -> "Validation";
            default -> step;
        };
    }

    private Set<String> currentJwtRoles() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return Set.of();
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith("ROLE_") ? a.substring(5) : a)
                .map(String::toUpperCase)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private boolean intersects(List<String> screenRoles, Set<String> jwtRoles) {
        if (screenRoles.isEmpty()) {
            return true; // unrestricted screen
        }
        return screenRoles.stream().map(String::toUpperCase).anyMatch(jwtRoles::contains);
    }

    private boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}
