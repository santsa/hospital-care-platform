package com.hospitalcare.emergency.triage.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hospitalcare.emergency.triage.application.port.in.AssessTriageCaseUseCase;
import com.hospitalcare.emergency.triage.application.port.in.TriageCaseNotFoundException;
import com.hospitalcare.emergency.triage.domain.Discriminator;
import com.hospitalcare.emergency.triage.domain.EncounterId;
import com.hospitalcare.emergency.triage.domain.FlowchartCatalogue;
import com.hospitalcare.emergency.triage.domain.TriageCase;
import com.hospitalcare.emergency.triage.domain.TriagePriority;
import com.hospitalcare.emergency.triage.domain.TriageSuggestion;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AssessTriageCaseServiceTest {

    private static final UUID ENCOUNTER_ID = UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b");
    private static final Instant ARRIVED_AT = Instant.parse("2026-12-29T10:00:00Z");
    private static final String CHIEF_COMPLAINT = "Severe chest pain since this morning";
    private static final Discriminator SEVERE_PAIN = new Discriminator("Severe pain", TriagePriority.VERY_URGENT);
    private static final Discriminator MODERATE_PAIN = new Discriminator("Moderate pain", TriagePriority.URGENT);

    private final InMemoryTriageCaseRepository cases = new InMemoryTriageCaseRepository();
    private final StubTriageAdvisor advisor = new StubTriageAdvisor();
    private final AssessTriageCaseUseCase assessTriageCase = new AssessTriageCaseService(cases, advisor);

    @Test
    void sets_the_priority_of_the_most_urgent_discriminator_chosen_by_the_advisor() {
        storeCase();
        advisor.willSuggest(new TriageSuggestion(FlowchartCatalogue.CHEST_PAIN, Set.of(MODERATE_PAIN, SEVERE_PAIN)));

        assertThat(assessTriageCase.assess(ENCOUNTER_ID)).hasValueSatisfying(outcome -> {
            assertThat(outcome.priority()).isEqualTo(TriagePriority.VERY_URGENT);
            assertThat(outcome.decidingDiscriminator()).contains(SEVERE_PAIN);
        });
    }

    @Test
    void asks_the_advisor_about_the_chief_complaint_with_every_flowchart() {
        storeCase();

        assessTriageCase.assess(ENCOUNTER_ID);

        assertThat(advisor.chiefComplaints()).containsExactly(CHIEF_COMPLAINT);
        assertThat(advisor.offeredFlowcharts()).containsExactlyElementsOf(FlowchartCatalogue.all());
    }

    @Test
    void returns_no_outcome_when_the_advisor_finds_no_suitable_flowchart() {
        storeCase();

        assertThat(assessTriageCase.assess(ENCOUNTER_ID)).isEmpty();
    }

    @Test
    void returns_no_outcome_when_the_advisor_recognizes_no_discriminator() {
        storeCase();
        advisor.willSuggest(new TriageSuggestion(FlowchartCatalogue.CHEST_PAIN, Set.of()));

        assertThat(assessTriageCase.assess(ENCOUNTER_ID)).isEmpty();
    }

    @Test
    void fails_without_asking_the_advisor_when_the_case_does_not_exist() {
        assertThatThrownBy(() -> assessTriageCase.assess(ENCOUNTER_ID))
                .isInstanceOf(TriageCaseNotFoundException.class)
                .hasMessage("No triage case for encounter " + ENCOUNTER_ID);
        assertThat(advisor.chiefComplaints()).isEmpty();
    }

    private void storeCase() {
        cases.save(TriageCase.open(new EncounterId(ENCOUNTER_ID), "MRN-000123", CHIEF_COMPLAINT, ARRIVED_AT));
    }
}
