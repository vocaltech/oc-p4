package com.ecoreno.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectTests {

    @Test
    void givenClientAndEmploye_whenCreateProject_thenReturnExpectedValues() {
        Client client = new Client("Jean Dupont", "jean@example.com", "0123456789", "1 rue de Paris");
        Employe employe = new Employe("Marie Curie", "marie@example.com", "password", Role.EMPLOYE);

        Project project = new Project(
                "Isolation comble",
                "Isolation des combles perdus",
                TypeRenovation.ISOLATION,
                ProjectStatus.RECEIVED,
                5000.0,
                client,
                "Impact estimé à calculer"
        );
        project.setEmploye(employe);

        assertThat(project.getName()).isEqualTo("Isolation comble");
        assertThat(project.getDescription()).isEqualTo("Isolation des combles perdus");
        assertThat(project.getTypeRenovation()).isEqualTo(TypeRenovation.ISOLATION);
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.RECEIVED);
        assertThat(project.getBudget()).isEqualTo(5000.0);
        assertThat(project.getClient()).isEqualTo(client);
        assertThat(project.getEmploye()).isEqualTo(employe);
        assertThat(project.getImpact()).isEqualTo("Impact estimé à calculer");
    }
}
