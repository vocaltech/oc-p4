package com.ecoreno;

import com.ecoreno.model.*;
import com.ecoreno.repository.ClientRepository;
import com.ecoreno.repository.EmployeRepository;
import com.ecoreno.repository.ProjectRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EcorenoApplication {
    static void main(String[] args) {
        SpringApplication.run(EcorenoApplication.class, args);
    }

    @Bean
    @Order(2)
    CommandLineRunner populateProjects(ProjectRepository repository, ClientRepository clientRepository, EmployeRepository employeRepository) {
        return args -> {
            if (repository.count() == 0) {
                Client claire = clientRepository.findAll().stream()
                        .filter(c -> c.getNom().equals("Claire"))
                        .findFirst().orElse(null);
                Client julien = clientRepository.findAll().stream()
                        .filter(c -> c.getNom().equals("Julien"))
                        .findFirst().orElse(null);
                Employe employe = employeRepository.findAll().stream().findFirst().orElse(null);

                Project project = new Project("Rénovation cuisine", "Modernisation d’une cuisine éco-responsable", TypeRenovation.AUTRE, ProjectStatus.RECEIVED, 8500.0, claire, "Faible émission");
                project.setEmploye(employe);
                repository.save(project);

                project = new Project("Isolation toiture", "Amélioration thermique d’un logement", TypeRenovation.ISOLATION, ProjectStatus.PLANNED, 12000.0, julien, "Économie d’énergie");
                project.setEmploye(employe);
                repository.save(project);
            }
        };
    }

    @Bean
    @Order(1)
    CommandLineRunner populateClients(ClientRepository clientRepository) {
        return args -> {
            if (clientRepository.count() == 0) {
                Client client = new Client("Claire", "claire@example.com", "0698010203", "3 rue Vallet 94230 CACHAN");
                clientRepository.save(client);

                client = new Client("Julien", "julien@example.com", "0698030201", "11 rue Guesde 91000 EVRY");
                clientRepository.save(client);
            }
        };
    }

    @Bean
    @Order(0)
    CommandLineRunner populateEmployes(EmployeRepository employeRepository) {
        return args -> {
            if (employeRepository.count() == 0) {
                Employe employe = new Employe("john_user", "john.user@example.com", "pass_staff", Role.EMPLOYE);
                employeRepository.save(employe);

                employe = new Employe("jane_admin", "jane.admin@example.com", "pass_admin", Role.ADMIN);
                employeRepository.save(employe);
            }
        };
    }
}

