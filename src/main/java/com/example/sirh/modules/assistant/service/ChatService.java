package com.example.sirh.modules.assistant.service;

import com.example.sirh.modules.assistant.dto.ChatRequest;
import com.example.sirh.modules.assistant.dto.ChatResponse;

/** Application service orchestrating chatbot conversations. */
public interface ChatService {

    /**
     * Produce an assistant reply for the given request.
     *
     * @param request validated chat request (current message + optional history).
     * @return the assistant's reply.
     */
    ChatResponse reply(ChatRequest request);
}
