package com.hospitalcare.emergency.triage.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.triage.adapter.out.ai.SpringAiTriageAdvisor;
import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisor;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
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
    void uses_a_small_ollama_model_with_the_least_random_answers() {
        assertThat(chatModel).isInstanceOf(OllamaChatModel.class);
        assertThat(chatModel.getOptions().getModel()).isEqualTo("llama3.2:3b");
        assertThat(chatModel.getOptions().getTemperature()).isZero();
    }
}
