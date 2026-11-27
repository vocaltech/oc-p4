package com.ecoreno.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Project {

    private Long id;

    @NotBlank(message = "Le nom du projet est obligatoire")
    private String name;

    @NotBlank(message = "Le nom du client est obligatoire")
    private String owner;

    @Positive(message = "Le budget doit être positif")
    private double budget;

    private String description;
    private String impact = "Impact estimé à calculer";
    private ProjectStatus status = ProjectStatus.PLANNED;

    public Project() {
    }

    public Project(Long id, String name, String owner, double budget, String description, String impact, ProjectStatus status) {
        this.id = id;
        this.name = name;
        this.owner = owner;
        this.budget = budget;
        this.description = description;
        this.impact = impact;
        this.status = status;
    }
}
