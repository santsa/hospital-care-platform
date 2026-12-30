package com.hospitalcare.emergency.triage.adapter.out.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisorException;
import com.hospitalcare.emergency.triage.domain.Discriminator;
import com.hospitalcare.emergency.triage.domain.FlowchartCatalogue;
import com.hospitalcare.emergency.triage.domain.PresentationFlowchart;
import com.hospitalcare.emergency.triage.domain.TriagePriority;
import com.hospitalcare.emergency.triage.domain.TriageSuggestion;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.client.ChatClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class SpringAiTriageAdvisorTest {

    private static final String CHIEF_COMPLAINT = "Severe chest pain since this morning";
    private static final List<PresentationFlowchart> FLOWCHARTS = FlowchartCatalogue.all();
    private static final Discriminator SEVERE_PAIN = new Discriminator("Severe pain", TriagePriority.VERY_URGENT);
    private static final String NO_FLOWCHART = """
            {"flowchart": "None", "discriminators": []}""";

    private final StubChatModel model = new StubChatModel();
    private final SpringAiTriageAdvisor advisor = new SpringAiTriageAdvisor(ChatClient.create(model));

    @Test
    void converts_the_answer_of_the_model_into_a_suggestion() {
        model.willAnswer("""
                {"flowchart": "Chest pain", "discriminators": ["Severe pain"]}""");

        assertThat(advisor.suggest(CHIEF_COMPLAINT, FLOWCHARTS))
                .contains(new TriageSuggestion(FlowchartCatalogue.CHEST_PAIN, Set.of(SEVERE_PAIN)));
    }

    @Test
    void accepts_an_answer_wrapped_in_a_markdown_code_block() {
        model.willAnswer("""
                ```json
                {"flowchart": "Chest pain", "discriminators": ["Severe pain"]}
                ```
                """);

        assertThat(advisor.suggest(CHIEF_COMPLAINT, FLOWCHARTS))
                .contains(new TriageSuggestion(FlowchartCatalogue.CHEST_PAIN, Set.of(SEVERE_PAIN)));
    }

    @Test
    void keeps_a_flowchart_without_recognized_discriminators() {
        model.willAnswer("""
                {"flowchart": "Chest pain", "discriminators": []}""");

        assertThat(advisor.suggest(CHIEF_COMPLAINT, FLOWCHARTS))
                .contains(new TriageSuggestion(FlowchartCatalogue.CHEST_PAIN, Set.of()));
    }

    @Test
    void returns_no_suggestion_when_the_model_finds_no_suitable_flowchart() {
        model.willAnswer(NO_FLOWCHART);

        Optional<TriageSuggestion> suggestion = advisor.suggest("Twisted ankle", FLOWCHARTS);

        assertThat(suggestion).isEmpty();
    }

    @Test
    void sends_the_chief_complaint_apart_from_the_instructions() {
        model.willAnswer(NO_FLOWCHART);

        advisor.suggest(CHIEF_COMPLAINT, FLOWCHARTS);

        assertThat(model.lastUserMessage()).contains(CHIEF_COMPLAINT);
        assertThat(model.lastSystemMessage()).doesNotContain(CHIEF_COMPLAINT);
    }

    @Test
    void sends_the_chief_complaint_literally_when_it_contains_template_characters() {
        String complaint = "Chest pain {since <yesterday>}";
        model.willAnswer(NO_FLOWCHART);

        advisor.suggest(complaint, FLOWCHARTS);

        assertThat(model.lastUserMessage()).contains(complaint);
    }

    @Test
    void offers_every_flowchart_with_its_discriminators() {
        model.willAnswer(NO_FLOWCHART);

        advisor.suggest(CHIEF_COMPLAINT, FLOWCHARTS);

        assertThat(FLOWCHARTS).allSatisfy(flowchart -> {
            assertThat(model.lastSystemMessage()).contains(flowchart.name());
            assertThat(flowchart.discriminators()).allSatisfy(discriminator ->
                    assertThat(model.lastSystemMessage()).contains(discriminator.name()));
        });
    }

    @Test
    void lists_the_valid_names_in_the_requested_answer_with_the_flowchart_first() {
        model.willAnswer(NO_FLOWCHART);

        advisor.suggest(CHIEF_COMPLAINT, FLOWCHARTS);

        String userMessage = model.lastUserMessage();
        JsonNode properties = JsonMapper.shared().readTree(userMessage.substring(userMessage.indexOf('{')))
                .get("properties");
        assertThat(properties.propertyNames()).containsExactly("flowchart", "discriminators");
        assertThat(properties.at("/flowchart/enum").valueStream().map(JsonNode::stringValue))
                .containsExactly("Chest pain", "Shortness of breath", "None");
        assertThat(properties.at("/discriminators/items/enum").valueStream().map(JsonNode::stringValue))
                .containsExactlyInAnyOrderElementsOf(discriminatorNames());
    }

    @Test
    void does_not_reveal_the_priorities_to_the_model() {
        model.willAnswer(NO_FLOWCHART);

        advisor.suggest(CHIEF_COMPLAINT, FLOWCHARTS);

        assertThat(model.lastSystemMessage()).doesNotContain(
                Arrays.stream(TriagePriority.values()).map(TriagePriority::name).toList());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            """
            {"flowchart": "Headache", "discriminators": []}""",
            """
            {"flowchart": "Chest pain", "discriminators": ["Severe pain", "Blue lips"]}""",
            """
            {"flowchart": "Chest pain", "discriminators": ["Low oxygen saturation"]}""",
            """
            {"flowchart": "Chest pain"}""",
            """
            {"flowchart": null, "discriminators": []}""",
            """
            {"flowchart": "None", "discriminators": ["Severe pain"]}""",
            "{}",
            "The patient should be seen soon.",
            ""
    })
    void rejects_an_answer_that_does_not_match_the_flowcharts(String answer) {
        model.willAnswer(answer);

        assertThatThrownBy(() -> advisor.suggest(CHIEF_COMPLAINT, FLOWCHARTS))
                .isInstanceOf(TriageAdvisorException.class)
                .hasMessage("The answer of the triage advisor cannot be used");
    }

    private static Set<String> discriminatorNames() {
        return FLOWCHARTS.stream()
                .flatMap(flowchart -> flowchart.discriminators().stream())
                .map(Discriminator::name)
                .collect(Collectors.toSet());
    }
}
