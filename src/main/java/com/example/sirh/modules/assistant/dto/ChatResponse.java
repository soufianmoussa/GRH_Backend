package com.example.sirh.modules.assistant.dto;

/**
 * The assistant's reply returned to the frontend.
 *
 * @param reply the generated answer text.
 * @param model the Gemini model that produced the answer (useful for debugging).
 */
public record ChatResponse(String reply, String model) {
}
