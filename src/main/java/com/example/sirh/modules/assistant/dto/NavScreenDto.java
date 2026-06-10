package com.example.sirh.modules.assistant.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * A single navigable screen as known by the frontend navigation catalog.
 *
 * <p>This is purely <em>navigation metadata</em> (route, human label, what the
 * screen is for, the actions it offers) — it never carries agent PII. The
 * frontend sends only the screens accessible to the current role; the backend
 * additionally re-filters by the JWT roles before grounding the assistant
 * (see {@code AssistantPromptBuilder}).
 *
 * @param route       the Angular route the screen lives at (e.g. {@code /conge}).
 * @param label       the human-readable screen name in the user's language.
 * @param module      the business module / sidebar section it belongs to.
 * @param description a one-line explanation of what the screen is for.
 * @param actions     the key actions available on the screen.
 * @param roles       the roles allowed to reach the screen (ADMIN / AGENT / RESPONSABLE_UNITE).
 */
public record NavScreenDto(
        @Size(max = 200) String route,
        @Size(max = 200) String label,
        @Size(max = 200) String module,
        @Size(max = 600) String description,
        @Size(max = 12) List<@Size(max = 200) String> actions,
        @Size(max = 8) List<@Size(max = 40) String> roles
) {
    public List<String> safeActions() {
        return actions == null ? List.of() : actions;
    }

    public List<String> safeRoles() {
        return roles == null ? List.of() : roles;
    }
}
