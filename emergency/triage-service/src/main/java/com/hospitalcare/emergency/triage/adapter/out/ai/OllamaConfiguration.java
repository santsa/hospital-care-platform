package com.hospitalcare.emergency.triage.adapter.out.ai;

import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;

/**
 * Connection to Ollama with an API key, which Ollama Cloud requires and Spring AI has no property for. The key is
 * optional, because a local Ollama server does not use it.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.ai.model.chat", havingValue = "ollama")
public class OllamaConfiguration {

    @Bean
    OllamaApi ollamaApi(
            @Value("${spring.ai.ollama.base-url}") String baseUrl,
            @Value("${hospitalcare.ollama.api-key:}") String apiKey,
            ObjectProvider<ResponseErrorHandler> errorHandler) {
        RestClient.Builder restClient = RestClient.builder();
        if (!apiKey.isBlank()) {
            restClient.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
        }
        OllamaApi.Builder ollama = OllamaApi.builder().baseUrl(baseUrl).restClientBuilder(restClient);
        errorHandler.ifAvailable(ollama::responseErrorHandler);
        return ollama.build();
    }
}
