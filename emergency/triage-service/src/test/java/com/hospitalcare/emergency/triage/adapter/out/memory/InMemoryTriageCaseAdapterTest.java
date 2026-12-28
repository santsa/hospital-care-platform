package com.hospitalcare.emergency.triage.adapter.out.memory;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.triage.domain.EncounterId;
import com.hospitalcare.emergency.triage.domain.TriageCase;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InMemoryTriageCaseAdapterTest {

    private static final EncounterId ENCOUNTER_ID =
            new EncounterId(UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b"));

    private final InMemoryTriageCaseAdapter adapter = new InMemoryTriageCaseAdapter();

    @Test
    void finds_a_saved_case_by_its_encounter() {
        TriageCase triageCase = TriageCase.open(
                ENCOUNTER_ID, "MRN-000123", "Chest pain", Instant.parse("2026-12-28T10:00:00Z"));

        adapter.save(triageCase);

        assertThat(adapter.findByEncounterId(ENCOUNTER_ID)).containsSame(triageCase);
    }

    @Test
    void finds_nothing_for_an_unknown_encounter() {
        assertThat(adapter.findByEncounterId(ENCOUNTER_ID)).isEmpty();
    }
}
