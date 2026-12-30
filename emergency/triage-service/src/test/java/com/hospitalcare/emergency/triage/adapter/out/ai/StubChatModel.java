package com.hospitalcare.emergency.triage.adapter.out.ai;

import java.util.List;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.StructuredOutputChatOptions;
import org.springframework.ai.ollama.api.OllamaChatOptions;

/** {@link ChatModel} that returns a fixed answer without calling any provider and keeps the last prompt received. */
class StubChatModel implements ChatModel {

    private String answer = "";
    private Prompt lastPrompt;

    void willAnswer(String answer) {
        this.answer = answer;
    }

    /** Options of a provider that can restrict its answers to a JSON schema. */
    @Override
    public ChatOptions getOptions() {
        return OllamaChatOptions.builder().build();
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        lastPrompt = prompt;
        return new ChatResponse(List.of(new Generation(new AssistantMessage(answer))));
    }

    String lastSystemMessage() {
        return lastPrompt.getSystemMessage().getText();
    }

    String lastOutputSchema() {
        return ((StructuredOutputChatOptions) lastPrompt.getOptions()).getOutputSchema();
    }

    String lastUserMessage() {
        return lastPrompt.getUserMessage().getText();
    }
}
