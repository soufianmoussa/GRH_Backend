package com.example.sirh.modules.documents.ocr;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration de l'intégration Azure AI Document Intelligence (ex-Form Recognizer).
 * Alimentée par les clés {@code azure.document-intelligence.*} de {@code application.properties}.
 *
 * <p>Comme {@code GeminiProperties}, l'endpoint et la clé viennent EXCLUSIVEMENT de variables
 * d'environnement ({@code AZURE_DI_ENDPOINT} / {@code AZURE_DI_KEY}) et ne sont jamais commités
 * ni exposés au frontend. Volontairement pas de {@code @NotBlank} : l'application doit démarrer
 * sans clé, l'OCR renvoyant alors un 503 explicite au lieu de faire échouer le boot
 * (voir {@link AzureDocumentIntelligenceClient#isConfigured()}).</p>
 */
@ConfigurationProperties(prefix = "azure.document-intelligence")
public record AzureDocumentIntelligenceProperties(
        String endpoint,
        String apiKey,
        String apiVersion,
        String idModelId,
        String readModelId,
        Integer timeoutSeconds,
        Integer pollIntervalMs,
        Boolean analyzeOnSubmit
) {
    public AzureDocumentIntelligenceProperties {
        if (apiVersion == null || apiVersion.isBlank()) {
            apiVersion = "2024-11-30";
        }
        if (idModelId == null || idModelId.isBlank()) {
            idModelId = "prebuilt-idDocument";
        }
        if (readModelId == null || readModelId.isBlank()) {
            readModelId = "prebuilt-read";
        }
        if (timeoutSeconds == null || timeoutSeconds <= 0) {
            timeoutSeconds = 60;
        }
        if (pollIntervalMs == null || pollIntervalMs < 200) {
            pollIntervalMs = 1000;
        }
        if (analyzeOnSubmit == null) {
            analyzeOnSubmit = Boolean.FALSE;
        }
        if (endpoint != null) {
            endpoint = endpoint.trim();
            while (endpoint.endsWith("/")) {
                endpoint = endpoint.substring(0, endpoint.length() - 1);
            }
        }
    }

    /** Vrai lorsqu'un endpoint ET une clé utilisables ont été provisionnés. */
    public boolean isConfigured() {
        return endpoint != null && !endpoint.isBlank() && apiKey != null && !apiKey.isBlank();
    }
}
