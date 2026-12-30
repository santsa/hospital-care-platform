package com.hospitalcare.emergency.triage.adapter.out.ai;

import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisorException;
import com.hospitalcare.emergency.triage.domain.Discriminator;
import com.hospitalcare.emergency.triage.domain.PresentationFlowchart;
import com.hospitalcare.emergency.triage.domain.TriageSuggestion;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.springframework.ai.converter.StructuredOutputConverter;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Describes to the model the JSON answer expected for a set of flowcharts, and converts that answer. The schema lists
 * the valid names, and keeps the flowchart first because small models choose better discriminators once the flowchart
 * is fixed.
 */
class TriageAnswerConverter implements StructuredOutputConverter<Optional<TriageSuggestion>> {

    static final String NO_FLOWCHART = "None";

    private static final Pattern MARKDOWN_FENCE = Pattern.compile("^```(?:json)?\\s*|\\s*```$");
    private static final JsonMapper JSON = JsonMapper.shared();

    private final List<PresentationFlowchart> flowcharts;

    TriageAnswerConverter(List<PresentationFlowchart> flowcharts) {
        this.flowcharts = List.copyOf(flowcharts);
    }

    @Override
    public String getJsonSchema() {
        List<String> flowchartNames = Stream.concat(
                flowcharts.stream().map(PresentationFlowchart::name), Stream.of(NO_FLOWCHART)).toList();
        List<String> discriminatorNames = flowcharts.stream()
                .flatMap(flowchart -> flowchart.discriminators().stream())
                .map(Discriminator::name)
                .distinct()
                .toList();
        ObjectNode schema = JSON.createObjectNode().put("type", "object");
        ObjectNode properties = schema.putObject("properties");
        addNames(properties.putObject("flowchart"), flowchartNames);
        addNames(properties.putObject("discriminators").put("type", "array").putObject("items"), discriminatorNames);
        schema.putArray("required").add("flowchart").add("discriminators");
        schema.put("additionalProperties", false);
        return schema.toString();
    }

    /** Added by Spring AI to the user message. */
    @Override
    public String getFormat() {
        return "Answer only with a JSON object that follows this JSON Schema, without explanations or Markdown:\n"
                + getJsonSchema();
    }

    /** The cause of a failure is left out on purpose: it may quote the answer, and with it the complaint. */
    @Override
    public Optional<TriageSuggestion> convert(String answer) {
        try {
            return JSON.readValue(withoutMarkdownFence(answer), TriageAnswer.class).toSuggestion(flowcharts);
        } catch (RuntimeException unusableAnswer) {
            throw new TriageAdvisorException("The answer of the triage advisor cannot be used");
        }
    }

    /** Some models wrap the JSON in a Markdown code block even when told not to. */
    private static String withoutMarkdownFence(String answer) {
        return MARKDOWN_FENCE.matcher(answer.strip()).replaceAll("");
    }

    private static void addNames(ObjectNode property, List<String> names) {
        ArrayNode values = property.put("type", "string").putArray("enum");
        names.forEach(values::add);
    }
}
