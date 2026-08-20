package com.example.sirh.modules.assistant.service;

import com.example.sirh.modules.assistant.dto.ChatRequest;
import com.example.sirh.modules.assistant.dto.ChatResponse;
import com.example.sirh.modules.auth.entity.User;

/** Application service orchestrating chatbot conversations. */
public interface ChatService {

    /**
     * Produce an assistant reply for the given request.
     *
     * @param request     validated chat request (current message + optional history).
     * @param currentUser the authenticated principal, used to enrich the prompt with the
     *                    agent's own onboarding state when in onboarding mode.
     * @return the assistant's reply.
     */
    ChatResponse reply(ChatRequest request, User currentUser);
}
