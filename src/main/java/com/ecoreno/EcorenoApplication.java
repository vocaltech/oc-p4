package com.ecoreno;

import com.ecoreno.model.*;
import com.ecoreno.repository.ClientRepository;
import com.ecoreno.repository.EmployeRepository;
import com.ecoreno.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.List;

@SpringBootApplication
@EnableJpaAuditing
public class EcorenoApplication {
    private static final Logger logger = LoggerFactory.getLogger(EcorenoApplication.class);
    private static final String ECONOMIE_ENERGIE = "Économie d’énergie";

    private static List<Project> cachedProjects = List.of(); // for debug purpose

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
                Client sophie = clientRepository.findAll().stream()
                        .filter(c -> c.getNom().equals("Sophie"))
                        .findFirst().orElse(null);
                Client marc = clientRepository.findAll().stream()
                        .filter(c -> c.getNom().equals("Marc"))
                        .findFirst().orElse(null);
                Client elodie = clientRepository.findAll().stream()
                        .filter(c -> c.getNom().equals("Élodie"))
                        .findFirst().orElse(null);
                Client antoine = clientRepository.findAll().stream()
                        .filter(c -> c.getNom().equals("Antoine"))
                        .findFirst().orElse(null);
                Employe john = employeRepository.findAll().stream()
                        .filter(e -> e.getNom().equals("john_user"))
                        .findFirst().orElse(null);
                Employe jane = employeRepository.findAll().stream()
                        .filter(e -> e.getNom().equals("jane_admin"))
                        .findFirst().orElse(null);

                Project project = new Project("Rénovation cuisine", "Modernisation d’une cuisine éco-responsable", TypeRenovation.AUTRE, ProjectStatus.RECEIVED, 8500.0, claire, "Faible émission");
                project.setEmploye(john);
                repository.save(project);

                project = new Project("Isolation toiture", "Amélioration thermique d’un logement", TypeRenovation.ISOLATION, ProjectStatus.PLANNED, 12000.0, julien, ECONOMIE_ENERGIE);
                project.setEmploye(john);
                repository.save(project);

                project = new Project("Chauffage solaire", "Installation de panneaux solaires thermiques", TypeRenovation.CHAUFFAGE, ProjectStatus.QUALIFIED, 9500.0, claire, "Réduction CO2");
                project.setEmploye(john);
                repository.save(project);

                project = new Project("Ventilation double flux", "Rénovation du système de ventilation", TypeRenovation.VENTILATION, ProjectStatus.QUOTATION_SENT, 6200.0, sophie, "Qualité air");
                project.setEmploye(john);
                repository.save(project);

                project = new Project("Menuiseries PVC", "Remplacement fenêtres et portes", TypeRenovation.MENUISERIES, ProjectStatus.REJECTED, 7800.0, julien, "Isolation phonique");
                project.setEmploye(john);
                repository.save(project);

                project = new Project("Isolation murs", "Isolation thermique par l’extérieur", TypeRenovation.ISOLATION, ProjectStatus.RECEIVED, 14500.0, marc, ECONOMIE_ENERGIE);
                project.setEmploye(john);
                repository.save(project);

                project = new Project("Pompe à chaleur", "Remplacement de la chaudière", TypeRenovation.CHAUFFAGE, ProjectStatus.QUALIFIED, 11000.0, claire, "Réduction CO2");
                project.setEmploye(john);
                repository.save(project);

                project = new Project("VMC hygroréglable", "Installation VMC basse consommation", TypeRenovation.VENTILATION, ProjectStatus.QUOTATION_SENT, 5300.0, elodie, "Qualité air");
                project.setEmploye(john);
                repository.save(project);

                project = new Project("Fenêtres double vitrage", "Remplacement vitrage existant", TypeRenovation.MENUISERIES, ProjectStatus.PLANNED, 8900.0, sophie, "Isolation phonique");
                project.setEmploye(jane);
                repository.save(project);

                project = new Project("Toiture végétalisée", "Toiture écologique avec plantes", TypeRenovation.AUTRE, ProjectStatus.RECEIVED, 18000.0, antoine, "Biodiversité");
                project.setEmploye(jane);
                repository.save(project);

                project = new Project("Chaudière biomasse", "Chauffage au bois et pellets", TypeRenovation.CHAUFFAGE, ProjectStatus.QUALIFIED, 9200.0, marc, "Énergie renouvelable");
                project.setEmploye(jane);
                repository.save(project);

                project = new Project("Isolation comble perdu", "Isolation des combles non aménagés", TypeRenovation.ISOLATION, ProjectStatus.QUOTATION_SENT, 4100.0, elodie, ECONOMIE_ENERGIE);
                project.setEmploye(jane);
                repository.save(project);

                project = new Project("Porte d’entrée blindée", "Sécurité et isolation thermique", TypeRenovation.MENUISERIES, ProjectStatus.PLANNED, 3500.0, antoine, "Sécurité");
                project.setEmploye(jane);
                repository.save(project);

                project = new Project("Système aéraulique", "Optimisation des flux d’air", TypeRenovation.VENTILATION, ProjectStatus.REJECTED, 7200.0, claire, "Confort");
                project.setEmploye(jane);
                repository.save(project);

                project = new Project("Façade extérieure", "Ravalement et isolation", TypeRenovation.ISOLATION, ProjectStatus.RECEIVED, 16500.0, julien, "Esthétique");
                project.setEmploye(jane);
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

                client = new Client("Sophie", "sophie@example.com", "0698040506", "5 rue du Parc 75010 PARIS");
                clientRepository.save(client);

                client = new Client("Marc", "marc@example.com", "0698060708", "8 avenue de la République 69001 LYON");
                clientRepository.save(client);

                client = new Client("Élodie", "elodie@example.com", "0698080910", "10 rue de la Paix 13001 MARSEILLE");
                clientRepository.save(client);

                client = new Client("Antoine", "antoine@example.com", "0698101112", "12 place Bellecour 69002 LYON");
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

    @Bean
    @Order(3)
    @Profile("dev")
    CommandLineRunner cacheProjectsInMemory(ProjectRepository repository) {
        return args -> {
            cachedProjects = repository.findAll();
            logger.debug("=== PID: {} | Cached: {} ===", ProcessHandle.current().pid(), cachedProjects.size());
        };
    }
}

