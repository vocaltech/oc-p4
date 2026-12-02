package com.ecoreno.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectStatusTests {

    @Test
    void givenReceived_whenAllowedNext_thenReturnQualified() {
        Set<ProjectStatus> result = ProjectStatus.RECEIVED.allowedNext();

        assertThat(result).containsExactly(ProjectStatus.QUALIFIED);
    }

    @Test
    void givenQualified_whenAllowedNext_thenReturnQuotationSentAndRejected() {
        Set<ProjectStatus> result = ProjectStatus.QUALIFIED.allowedNext();

        assertThat(result).containsExactlyInAnyOrder(ProjectStatus.QUOTATION_SENT, ProjectStatus.REJECTED);
    }

    @Test
    void givenQuotationSent_whenAllowedNext_thenReturnPlannedAndRejected() {
        Set<ProjectStatus> result = ProjectStatus.QUOTATION_SENT.allowedNext();

        assertThat(result).containsExactlyInAnyOrder(ProjectStatus.PLANNED, ProjectStatus.REJECTED);
    }

    @Test
    void givenPlanned_whenAllowedNext_thenReturnCompleted() {
        Set<ProjectStatus> result = ProjectStatus.PLANNED.allowedNext();

        assertThat(result).containsExactly(ProjectStatus.COMPLETED);
    }

    @Test
    void givenFinalStatus_whenAllowedNext_thenReturnEmpty() {
        assertThat(ProjectStatus.COMPLETED.allowedNext()).isEmpty();
        assertThat(ProjectStatus.REJECTED.allowedNext()).isEmpty();
    }

    @Test
    void givenReceived_whenCanTransitionToQualified_thenReturnTrue() {
        boolean result = ProjectStatus.RECEIVED.canTransitionTo(ProjectStatus.QUALIFIED);

        assertThat(result).isTrue();
    }

    @Test
    void givenReceived_whenCanTransitionToCompleted_thenReturnFalse() {
        boolean result = ProjectStatus.RECEIVED.canTransitionTo(ProjectStatus.COMPLETED);

        assertThat(result).isFalse();
    }

    @Test
    void givenQualified_whenCanTransitionToRejected_thenReturnTrue() {
        boolean result = ProjectStatus.QUALIFIED.canTransitionTo(ProjectStatus.REJECTED);

        assertThat(result).isTrue();
    }

    @Test
    void givenQuotationSent_whenCanTransitionToCompleted_thenReturnFalse() {
        boolean result = ProjectStatus.QUOTATION_SENT.canTransitionTo(ProjectStatus.COMPLETED);

        assertThat(result).isFalse();
    }

    @Test
    void givenPlanned_whenCanTransitionToCompleted_thenReturnTrue() {
        boolean result = ProjectStatus.PLANNED.canTransitionTo(ProjectStatus.COMPLETED);

        assertThat(result).isTrue();
    }

    @Test
    void givenFinalStatus_whenCanTransitionToAny_thenReturnFalse() {
        assertThat(ProjectStatus.COMPLETED.canTransitionTo(ProjectStatus.RECEIVED)).isFalse();
        assertThat(ProjectStatus.REJECTED.canTransitionTo(ProjectStatus.RECEIVED)).isFalse();
    }

    @Test
    void givenAnyStatus_whenCanTransitionToNull_thenReturnFalse() {
        assertThat(ProjectStatus.RECEIVED.canTransitionTo(null)).isFalse();
        assertThat(ProjectStatus.PLANNED.canTransitionTo(null)).isFalse();
    }

    @Test
    void givenSameStatus_whenCanTransitionToItself_thenReturnFalse() {
        assertThat(ProjectStatus.RECEIVED.canTransitionTo(ProjectStatus.RECEIVED)).isFalse();
        assertThat(ProjectStatus.QUALIFIED.canTransitionTo(ProjectStatus.QUALIFIED)).isFalse();
    }
}