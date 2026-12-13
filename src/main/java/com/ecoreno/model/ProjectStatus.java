package com.ecoreno.model;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum ProjectStatus {
    RECEIVED,
    QUALIFIED,
    QUOTATION_SENT,
    PLANNED,
    REJECTED,
    COMPLETED;

    private static final Map<ProjectStatus, Set<ProjectStatus>> ALLOWED = buildGraph();

    private static Map<ProjectStatus, Set<ProjectStatus>> buildGraph() {
        Map<ProjectStatus, Set<ProjectStatus>> graph = new EnumMap<>(ProjectStatus.class);
        graph.put(RECEIVED, EnumSet.of(QUALIFIED));
        graph.put(QUALIFIED, EnumSet.of(QUOTATION_SENT, REJECTED));
        graph.put(QUOTATION_SENT, EnumSet.of(PLANNED, REJECTED));
        graph.put(PLANNED, EnumSet.of(COMPLETED));
        graph.put(REJECTED, EnumSet.noneOf(ProjectStatus.class));
        graph.put(COMPLETED, EnumSet.noneOf(ProjectStatus.class));
        return Map.copyOf(graph);
    }

    public Set<ProjectStatus> allowedNext() {
        return ALLOWED.getOrDefault(this, Set.of());
    }

    public boolean canTransitionTo(ProjectStatus next) {
        return next != null && allowedNext().contains(next);
    }
}