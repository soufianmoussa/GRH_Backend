package com.example.sirh.modules.assistant.client;

import com.example.sirh.modules.assistant.config.GeminiProperties;
import com.example.sirh.modules.assistant.dto.ChatMessageDto;
import com.example.sirh.shared.exception.ServiceUnavailableException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Thin client around the Google Gemini (Generative Language API) free tier.
 *
 * <p>Follows the same pattern as {@code ResendEmailService}: Spring's native
 * {@link RestClient}, no SDK dependency. The API key is sent in the
 * {@code x-goog-api-key} header (never in the URL/query string, so it can't leak
 * into access logs) and is read exclusively from configuration backed by the
 * {@code GEMINI_API_KEY} environment variable.
 */
@Slf4j
@Component
@EnableConfigurationProperties(GeminiProperties.class)
public class GeminiClient {

    private final GeminiProperties properties;
    private final RestClient restClient;

    public GeminiClient(GeminiProperties properties, RestClient.Builder builder) {
        this.properties = properties;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(properties.timeoutSeconds()));

        this.restClient = builder
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /** Whether the assistant is usable (an API key has been provisioned). */
    public boolean isConfigured() {
        return properties.hasApiKey();
    }

    /**
     * Generate a reply for {@code userMessage}, given the prior {@code history}.
     *
     * @return the generated text.
     * @throws ServiceUnavailableException when the key is missing or the upstream
     *                                     API is unreachable / errors / returns nothing.
     */
    public String generate(String userMessage, List<ChatMessageDto> history) {
        return generate(userMessage, history, null);
    }

    /**
     * Generate a reply, augmenting the static system instruction with a per-request
     * {@code dynamicContext} block (live user role, current screen, accessible screens).
     */
    public String generate(String userMessage, List<ChatMessageDto> history, String dynamicContext) {
        if (!isConfigured()) {
            throw new ServiceUnavailableException(
                    "L'assistant n'est pas configuré (clé API manquante). Contactez l'administrateur.");
        }

        GeminiRequest payload = buildPayload(userMessage, history, dynamicContext);
        String uri = "/models/" + properties.model() + ":generateContent";

        try {
            GeminiResponse response = restClient.post()
                    .uri(uri)
                    .header("x-goog-api-key", properties.apiKey())
                    .body(payload)
                    .retrieve()
                    .body(GeminiResponse.class);

            String text = extractText(response);
            if (text == null || text.isBlank()) {
                log.warn("Gemini returned an empty/blocked response (model={})", properties.model());
                throw new ServiceUnavailableException(
                        "L'assistant n'a pas pu générer de réponse. Reformulez votre question.");
            }
            return text.trim();

        } catch (HttpStatusCodeException ex) {
            HttpStatusCode status = ex.getStatusCode();
            // Never log the raw body at error level (may echo the prompt); keep it short.
            log.warn("Gemini API rejected the request status={} body={}",
                    status.value(), truncate(ex.getResponseBodyAsString()));
            if (status.value() == 429) {
                throw new ServiceUnavailableException(
                        "L'assistant est temporairement surchargé (quota atteint). Réessayez dans un instant.");
            }
            throw new ServiceUnavailableException(
                    "L'assistant est momentanément indisponible. Réessayez plus tard.");
        } catch (ResourceAccessException ex) {
            log.warn("Gemini API unreachable: {}", ex.getMessage());
            throw new ServiceUnavailableException(
                    "Impossible de contacter l'assistant. Vérifiez votre connexion et réessayez.");
        } catch (ServiceUnavailableException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            log.error("Unexpected error while contacting Gemini", ex);
            throw new ServiceUnavailableException(
                    "Une erreur est survenue avec l'assistant. Réessayez plus tard.");
        }
    }

    public String model() {
        return properties.model();
    }

    private GeminiRequest buildPayload(String userMessage, List<ChatMessageDto> history, String dynamicContext) {
        List<Content> contents = new ArrayList<>();
        for (ChatMessageDto msg : history) {
            contents.add(new Content(msg.role(), List.of(new Part(msg.content()))));
        }
        contents.add(new Content("user", List.of(new Part(userMessage))));

        String instruction = properties.systemInstruction();
        if (dynamicContext != null && !dynamicContext.isBlank()) {
            instruction = instruction + dynamicContext;
        }
        Content systemInstruction = new Content(null, List.of(new Part(instruction)));
        GenerationConfig generationConfig =
                new GenerationConfig(properties.maxOutputTokens(), properties.temperature());

        return new GeminiRequest(systemInstruction, contents, generationConfig);
    }

    private String extractText(GeminiResponse response) {
        if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
            return null;
        }
        Candidate candidate = response.candidates().get(0);
        if (candidate.content() == null || candidate.content().parts() == null
                || candidate.content().parts().isEmpty()) {
            return null;
        }
        return candidate.content().parts().get(0).text();
    }

    private String truncate(String body) {
        if (body == null || body.isBlank()) {
            return "(empty)";
        }
        return body.length() > 300 ? body.substring(0, 300) + "..." : body;
    }

    // ── Wire format (Gemini generateContent) ────────────────────────────────

    record GeminiRequest(
            @JsonProperty("system_instruction") Content systemInstruction,
            List<Content> contents,
            GenerationConfig generationConfig
    ) {
    }

    record Content(String role, List<Part> parts) {
    }

    record Part(String text) {
    }

    record GenerationConfig(Integer maxOutputTokens, Double temperature) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeminiResponse(List<Candidate> candidates) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Candidate(Content content, String finishReason) {
    }
}
