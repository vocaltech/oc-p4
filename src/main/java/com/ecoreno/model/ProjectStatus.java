package com.ecoreno.model;

import java.util.List;

public enum ProjectStatus {
    RECEIVED, // ordinal: 0
    QUALIFIED, // ordinal: 1
    QUOTATION_SENT, // ordinal: 2
    PLANNED, // ordinal: 3
    COMPLETED, // ordinal: 4
    REJECTED; // keep as the last state to avoid broken sequence for 'COMPLETED'

    public boolean hasNext(ProjectStatus next) {
        if (next == null)
            return false;

        if (this == COMPLETED || this == REJECTED)
            return false;

        if (next == REJECTED)
            return this == QUALIFIED || this == QUOTATION_SENT;

        if (next == this)
            return true;

        return next.ordinal() == this.ordinal() + 1;
    }

    public List<ProjectStatus> getAllowedNextStatuses() {
        if (this == COMPLETED || this == REJECTED)
            return List.of();

        return java.util.Arrays.stream(values())
                .filter(s -> hasNext(s))
                .toList();
    }
}