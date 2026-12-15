package com.ecoreno.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectStatusTests {
    @ParameterizedTest(name = "{0} -> {1} should be {2}")
    @CsvSource({
            "RECEIVED, QUALIFIED, true",
            "RECEIVED, QUOTATION_SENT, false", // cannot skip step
            "RECEIVED, PLANNED, false",        // cannot skip step
            "RECEIVED, COMPLETED, false",      // cannot skip step
            "RECEIVED, REJECTED, false",       // cannot reject before qualification
            "RECEIVED, RECEIVED, true",        // self-transition allowed
            "QUALIFIED, QUOTATION_SENT, true",
            "QUALIFIED, REJECTED, true",
            "QUALIFIED, RECEIVED, false",      // cannot go backward
            "QUALIFIED, PLANNED, false",       // cannot skip step
            "QUALIFIED, COMPLETED, false",     // cannot skip step
            "QUALIFIED, QUALIFIED, true",      // self-transition allowed
            "QUOTATION_SENT, PLANNED, true",
            "QUOTATION_SENT, REJECTED, true",
            "QUOTATION_SENT, QUALIFIED, false",// cannot go backward
            "QUOTATION_SENT, RECEIVED, false", // cannot go backward
            "QUOTATION_SENT, COMPLETED, false",// cannot skip step
            "QUOTATION_SENT, QUOTATION_SENT, true", // self-transition allowed
            "PLANNED, COMPLETED, true",
            "PLANNED, REJECTED, false",        // cannot reject once planned
            "PLANNED, RECEIVED, false",        // cannot go backward
            "PLANNED, QUALIFIED, false",       // cannot go backward
            "PLANNED, QUOTATION_SENT, false",  // cannot go backward
            "PLANNED, PLANNED, true",          // self-transition allowed
            "COMPLETED, RECEIVED, false",      // terminal state
            "COMPLETED, QUALIFIED, false",     // terminal state
            "COMPLETED, QUOTATION_SENT, false",// terminal state
            "COMPLETED, PLANNED, false",       // terminal state
            "COMPLETED, COMPLETED, false",     // terminal state
            "COMPLETED, REJECTED, false",      // terminal state
            "REJECTED, RECEIVED, false",       // terminal state
            "REJECTED, QUALIFIED, false",      // terminal state
            "REJECTED, QUOTATION_SENT, false", // terminal state
            "REJECTED, PLANNED, false",        // terminal state
            "REJECTED, COMPLETED, false",      // terminal state
            "REJECTED, REJECTED, false",       // terminal state
    })
    void shouldValidateTransitions(ProjectStatus current, ProjectStatus next, boolean expected) {
        assertThat(current.hasNext(next)).isEqualTo(expected);
    }

    @Test
    void shouldReturnFalseWhenNextStatusIsNull() {
        assertThat(ProjectStatus.RECEIVED.hasNext(null)).isFalse();
        assertThat(ProjectStatus.COMPLETED.hasNext(null)).isFalse();
        assertThat(ProjectStatus.REJECTED.hasNext(null)).isFalse();
    }

    @ParameterizedTest(name = "{0} allowed next statuses: {1}")
    @CsvSource({
            "RECEIVED, RECEIVED|QUALIFIED",
            "QUALIFIED, QUALIFIED|QUOTATION_SENT|REJECTED",
            "QUOTATION_SENT, QUOTATION_SENT|PLANNED|REJECTED",
            "PLANNED, PLANNED|COMPLETED"
    })
    void shouldReturnAllowedNextStatuses(ProjectStatus current, String expected) {
        List<ProjectStatus> expectedList = Arrays.stream(expected.split("\\|"))
                .filter(s -> !s.isBlank())
                .map(ProjectStatus::valueOf)
                .toList();

        assertThat(current.getAllowedNextStatuses())
                .containsExactlyInAnyOrderElementsOf(expectedList);
    }

    @Test
    void shouldReturnEmptyListForTerminalStatuses() {
        assertThat(ProjectStatus.COMPLETED.getAllowedNextStatuses()).isEmpty();
        assertThat(ProjectStatus.REJECTED.getAllowedNextStatuses()).isEmpty();
    }

}
