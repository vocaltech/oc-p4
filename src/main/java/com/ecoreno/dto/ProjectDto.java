package com.ecoreno.dto;

import com.ecoreno.model.TypeRenovation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ProjectDto(
        @NotBlank(message = "Le nom du projet est obligatoire")
        String name,
        @NotBlank(message = "La description est obligatoire")
        String description,
        TypeRenovation typeRenovation,
        String status,
        @Positive(message = "Le budget doit être positif")
        double budget,
        String impact,
        Long clientId,
        Long employeId
) {
}
