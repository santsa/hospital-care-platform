package com.hospitalcare.emergency.triage.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.triage.adapter.out.ai.SpringAiTriageAdvisor;
import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisor;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.ollama.api.ThinkOption;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// No Ollama server runs during this test: the model is not downloaded.
@SpringBootTest(properties = "spring.ai.ollama.init.pull-model-strategy=never")
@ActiveProfiles("ollama")
class OllamaProfileTest {

    @Autowired
    private TriageAdvisor triageAdvisor;

    @Autowired
    private ChatModel chatModel;

    @Test
    void asks_a_language_model_for_advice() {
        assertThat(triageAdvisor).isInstanceOf(SpringAiTriageAdvisor.class);
    }

    @Test
    void uses_a_small_ollama_model_that_answers_directly_and_with_the_least_randomness() {
        assertThat(chatModel).isInstanceOf(OllamaChatModel.class);
        assertThat(chatModel.getOptions()).isInstanceOfSatisfying(OllamaChatOptions.class, options -> {
            assertThat(options.getModel()).isEqualTo("qwen3:4b");
            assertThat(options.getTemperature()).isZero();
            assertThat(options.getThinkOption()).isEqualTo(ThinkOption.ThinkBoolean.DISABLED);
        });
    }
}
