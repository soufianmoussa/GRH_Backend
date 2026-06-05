package com.example.sirh.modules.agent.enums;

/**
 * Review lifecycle of an {@link com.example.sirh.modules.agent.entity.AgentDocumentEntity}.
 *
 * Newly created documents start in {@code PENDING_REVIEW}. An admin / RH
 * can then {@code VALIDATED} or {@code REJECTED} them via the corresponding
 * endpoints. Replacing the file resets the status back to PENDING_REVIEW
 * so the previous decision does not silently apply to the new content.
 */
public enum AgentDocumentStatus {
    PENDING_REVIEW,
    VALIDATED,
    REJECTED
}
