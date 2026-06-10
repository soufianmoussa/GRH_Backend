package com.example.sirh.modules.assistant.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Navigation context captured by the frontend at send time, used to ground the
 * assistant in the user's current situation (role, screen, what they can reach).
 *
 * <p>All fields are optional: a missing context simply yields a less specific —
 * but still functional — assistant. The {@code activeRole}/{@code roles} sent
 * here are treated as hints only; the backend always re-derives the authoritative
 * roles from the JWT before exposing any screen (see {@code AssistantPromptBuilder}).
 *
 * @param activeRole       the role the user is currently acting as.
 * @param roles            all roles the user holds.
 * @param currentRoute     the route the user is on when asking.
 * @param currentScreen    the human label of the current screen.
 * @param locale           UI language code (e.g. {@code fr}, {@code en}, {@code ar}).
 * @param accessibleScreens the screens reachable by the current role.
 */
public record AssistantContextDto(
        @Size(max = 40) String activeRole,
        @Size(max = 8) List<@Size(max = 40) String> roles,
        @Size(max = 200) String currentRoute,
        @Size(max = 200) String currentScreen,
        @Size(max = 10) String locale,

        @Valid
        @Size(max = 120, message = "Trop d'écrans transmis dans le contexte.")
        List<NavScreenDto> accessibleScreens
) {
    public List<String> safeRoles() {
        return roles == null ? List.of() : roles;
    }

    public List<NavScreenDto> safeAccessibleScreens() {
        return accessibleScreens == null ? List.of() : accessibleScreens;
    }
}
