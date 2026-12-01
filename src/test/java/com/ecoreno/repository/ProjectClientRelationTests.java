package com.ecoreno.repository;

import com.ecoreno.config.EncryptDecryptConverter;
import com.ecoreno.model.*;
import com.ecoreno.util.EncryptDecryptUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(locations = "classpath:application-test.properties")
@EnableAutoConfiguration
@EntityScan(basePackages = "com.ecoreno.model")
@EnableJpaRepositories(basePackages = "com.ecoreno.repository")
class ProjectClientRelationTests {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private EmployeRepository employeRepository;

    @Test
    void whenSaveMultipleProjectsForSameClient_thenAllAreLinkedToClient() {
        Client client = new Client("Client Test", "client@test.com", "123456", "Adresse test");
        clientRepository.save(client);

        Employe employe = new Employe("Employe Test", "employe@test.com", "password", Role.EMPLOYE);
        employeRepository.save(employe);

        Project project1 = new Project();
        project1.setName("Projet 1");
        project1.setDescription("Description 1");
        project1.setTypeRenovation(TypeRenovation.ISOLATION);
        project1.setStatus(ProjectStatus.RECEIVED);
        project1.setBudget(5000);
        project1.setClient(client);
        project1.setEmploye(employe);
        project1.setImpact("Impact 1");
        projectRepository.save(project1);

        Project project2 = new Project();
        project2.setName("Projet 2");
        project2.setDescription("Description 2");
        project2.setTypeRenovation(TypeRenovation.CHAUFFAGE);
        project2.setStatus(ProjectStatus.PLANNED);
        project2.setBudget(8000);
        project2.setClient(client);
        project2.setEmploye(employe);
        project2.setImpact("Impact 2");
        projectRepository.save(project2);

        projectRepository.flush();

        Optional<Project> found1 = projectRepository.findById(project1.getId());
        Optional<Project> found2 = projectRepository.findById(project2.getId());

        assertThat(found1).isPresent();
        assertThat(found1.get().getClient()).isNotNull();
        assertThat(found1.get().getClient().getId()).isEqualTo(client.getId());

        assertThat(found2).isPresent();
        assertThat(found2.get().getClient()).isNotNull();
        assertThat(found2.get().getClient().getId()).isEqualTo(client.getId());
    }

    @Test
    void whenFindClient_thenAllItsProjectsAreAccessible() {
        Client client = new Client("Client Multi-Projets", "multi@test.com", "789012", "Adresse multi");
        clientRepository.save(client);

        Employe employe = new Employe("Employe Multi", "employe.multi@test.com", "password", Role.EMPLOYE);
        employeRepository.save(employe);

        Project project1 = new Project();
        project1.setName("Projet A");
        project1.setDescription("Desc A");
        project1.setTypeRenovation(TypeRenovation.VENTILATION);
        project1.setStatus(ProjectStatus.RECEIVED);
        project1.setBudget(3000);
        project1.setClient(client);
        project1.setEmploye(employe);
        project1.setImpact("Impact A");
        client.getProjets().add(project1);
        projectRepository.save(project1);

        Project project2 = new Project();
        project2.setName("Projet B");
        project2.setDescription("Desc B");
        project2.setTypeRenovation(TypeRenovation.MENUISERIES);
        project2.setStatus(ProjectStatus.PLANNED);
        project2.setBudget(4000);
        project2.setClient(client);
        project2.setEmploye(employe);
        project2.setImpact("Impact B");
        client.getProjets().add(project2);
        projectRepository.save(project2);

        projectRepository.flush();

        Client foundClient = clientRepository.findById(client.getId()).orElseThrow();

        assertThat(foundClient).isNotNull();
        assertThat(foundClient.getProjets()).isNotNull();
        assertThat(foundClient.getProjets()).hasSize(2);
    }

    @Test
    void whenSaveProjectWithoutClient_thenConstraintViolation() {
        Employe employe = new Employe("Employe Sans Client", "employe.sansclient@test.com", "password", Role.EMPLOYE);
        employeRepository.save(employe);

        Project project = new Project();
        project.setName("Projet sans client");
        project.setDescription("Description");
        project.setTypeRenovation(TypeRenovation.AUTRE);
        project.setStatus(ProjectStatus.RECEIVED);
        project.setBudget(1000);
        project.setEmploye(employe);
        project.setImpact("Impact");

        assertThatThrownBy(() -> {
            projectRepository.save(project);
            projectRepository.flush();
        }).isInstanceOf(Exception.class);
    }

    @Configuration
    static class TestConfig {
        @Bean
        EncryptDecryptUtil encryptDecryptUtil() {
            return new EncryptDecryptUtil();
        }

        @Bean
        EncryptDecryptConverter encryptDecryptConverter(EncryptDecryptUtil util) {
            return new EncryptDecryptConverter(util);
        }
    }
}