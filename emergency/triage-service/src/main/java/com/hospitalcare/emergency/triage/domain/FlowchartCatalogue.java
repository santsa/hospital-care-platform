package com.hospitalcare.emergency.triage.domain;

import java.util.List;

/**
 * Presentation flowcharts supported by the service. They are simplified examples, not the official Manchester
 * flowcharts, and are not valid for clinical use (see ADR-0016).
 */
public final class FlowchartCatalogue {

    private static final Discriminator AIRWAY_OR_BREATHING_FAILURE =
            new Discriminator("Airway or breathing failure", TriagePriority.IMMEDIATE);
    private static final Discriminator SIGNS_OF_SHOCK =
            new Discriminator("Signs of shock", TriagePriority.IMMEDIATE);

    public static final PresentationFlowchart CHEST_PAIN = PresentationFlowchart.define("Chest pain", List.of(
            AIRWAY_OR_BREATHING_FAILURE,
            SIGNS_OF_SHOCK,
            new Discriminator("Severe pain", TriagePriority.VERY_URGENT),
            new Discriminator("Pain spreading to arm or jaw", TriagePriority.VERY_URGENT),
            new Discriminator("Moderate pain", TriagePriority.URGENT),
            new Discriminator("Pain that worsens when breathing", TriagePriority.URGENT),
            new Discriminator("Mild pain", TriagePriority.STANDARD)));

    public static final PresentationFlowchart SHORTNESS_OF_BREATH =
            PresentationFlowchart.define("Shortness of breath", List.of(
                    AIRWAY_OR_BREATHING_FAILURE,
                    SIGNS_OF_SHOCK,
                    new Discriminator("Unable to speak full sentences", TriagePriority.VERY_URGENT),
                    new Discriminator("Very low oxygen saturation", TriagePriority.VERY_URGENT),
                    new Discriminator("Low oxygen saturation", TriagePriority.URGENT),
                    new Discriminator("Fever with productive cough", TriagePriority.URGENT),
                    new Discriminator("Mild breathlessness on exertion", TriagePriority.STANDARD)));

    private static final List<PresentationFlowchart> ALL = List.of(CHEST_PAIN, SHORTNESS_OF_BREATH);

    private FlowchartCatalogue() {
    }

    public static List<PresentationFlowchart> all() {
        return ALL;
    }
}
