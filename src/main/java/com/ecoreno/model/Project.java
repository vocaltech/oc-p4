package com.ecoreno.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Getter
@Setter
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Le nom du projet est obligatoire")
    private String name;

    @Column(nullable = false)
    @NotBlank(message = "La description est obligatoire")
    private String description;

    @Enumerated
    @Column(name = "type_renovation", nullable = false)
    private TypeRenovation typeRenovation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status = ProjectStatus.RECEIVED;

    @Positive(message = "Le budget doit être positif")
    private double budget;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    private String impact = "Impact estimé à calculer";

    @Column(name = "date_creation")
    @CreatedDate
    private Instant dateCreation;

    @Column(name = "date_maj")
    @LastModifiedDate
    private Instant dateMaj;

    public Project() {
    }

    public Project(Long id, String name, Client client, double budget, String description, String impact, ProjectStatus status) {
        this.id = id;
        this.name = name;
        this.client = client;
        this.budget = budget;
        this.description = description;
        this.impact = impact;
        this.status = status;
    }

    public Project(String name, String description, TypeRenovation typeRenovation, ProjectStatus status, double budget, Client client, String impact) {
        this.name = name;
        this.description = description;
        this.typeRenovation = typeRenovation;
        this.status = status;
        this.budget = budget;
        this.client = client;
        this.impact = impact;
    }
}
