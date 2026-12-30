package com.hospitalcare.emergency.triage.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisor;
import com.hospitalcare.emergency.triage.domain.FlowchartCatalogue;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Uses the {@code ollama} profile against a local HTTP server that answers like Ollama. */
@SpringBootTest(properties = {"OLLAMA_API_KEY=test-key", "OLLAMA_MODEL=gemma4:31b"})
@ActiveProfiles("ollama")
class OllamaProfileTest {

    private static final String ANSWER = """
            {"model": "gemma4:31b", "done": true, "message": {"role": "assistant",
             "content": "{\\"flowchart\\": \\"Chest pain\\", \\"discriminators\\": []}"}}""";

    private static final AtomicReference<String> authorization = new AtomicReference<>();
    private static final AtomicReference<String> requestBody = new AtomicReference<>();
    private static HttpServer server;

    @Autowired
    private TriageAdvisor triageAdvisor;

    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/api/chat", exchange -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = ANSWER.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    @DynamicPropertySource
    static void ollamaServer(DynamicPropertyRegistry registry) {
        registry.add("OLLAMA_BASE_URL", () -> "http://localhost:" + server.getAddress().getPort());
    }

    @Test
    void asks_the_ollama_model_for_advice_with_the_api_key() {
        assertThat(triageAdvisor.suggest("Chest pain", FlowchartCatalogue.all()))
                .hasValueSatisfying(suggestion ->
                        assertThat(suggestion.flowchart()).isEqualTo(FlowchartCatalogue.CHEST_PAIN));

        assertThat(authorization.get()).isEqualTo("Bearer test-key");
        JsonNode request = JsonMapper.shared().readTree(requestBody.get());
        assertThat(request.at("/model").stringValue()).isEqualTo("gemma4:31b");
    }

    @Test
    void requests_direct_answers_with_the_least_randomness() {
        triageAdvisor.suggest("Chest pain", FlowchartCatalogue.all());

        JsonNode request = JsonMapper.shared().readTree(requestBody.get());
        assertThat(request.at("/options/temperature").doubleValue()).isZero();
        assertThat(request.at("/think").booleanValue(true)).isFalse();
    }
}
