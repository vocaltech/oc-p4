package com.ecoreno.dto;

import com.ecoreno.model.ProjectStatus;
import com.ecoreno.model.TypeRenovation;

public record ProjectDto(

        String name,
        String description,
        TypeRenovation typeRenovation,
        ProjectStatus status,
        double budget,
        String impact,
        Long clientId,
        Long employeId
) {
}
