package com.example.sirh.modules.assistant.service;

import com.example.sirh.modules.assistant.dto.AssistantContextDto;
import com.example.sirh.modules.assistant.dto.NavScreenDto;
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
