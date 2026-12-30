package com.hospitalcare.emergency.triage.adapter.out.ai;

import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisor;
import java.util.Optional;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Connects the triage advisor to the AI provider selected with {@code spring.ai.model.chat}. Without a provider, the
 * advisor makes no suggestions (see ADR-0020).
 */
@Configuration(proxyBeanMethods = false)
public class AiAdapterConfiguration {

    @Bean
    TriageAdvisor triageAdvisor(ObjectProvider<ChatModel> chatModel) {
        ChatModel provider = chatModel.getIfAvailable();
        if (provider == null) {
            return (chiefComplaint, flowcharts) -> Optional.empty();
        }
        return new SpringAiTriageAdvisor(ChatClient.create(provider));
    }
}
