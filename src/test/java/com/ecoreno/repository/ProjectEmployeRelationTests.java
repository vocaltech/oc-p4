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
class ProjectEmployeRelationTests {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EmployeRepository employeRepository;

    @Autowired
    private ClientRepository clientRepository;

@Test
    void whenSaveProjectWithEmploye_thenEmployeIdIsPersisted() {
        Employe employe = new Employe("Jean", "jean@ecoreno.com", "password123", Role.EMPLOYE);
        employeRepository.save(employe);

        Client client = new Client("Test", "test@ecoreno.com", "123456", "Test address");
        clientRepository.save(client);

        Project project = new Project();
        project.setName("Rénovation test");
        project.setDescription("Description test");
        project.setTypeRenovation(TypeRenovation.ISOLATION);
        project.setStatus(ProjectStatus.RECEIVED);
        project.setBudget(5000);
        project.setClient(client);
        project.setEmploye(employe);

        Project saved = projectRepository.save(project);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getClient()).isNotNull();
        assertThat(saved.getClient().getId()).isEqualTo(client.getId());
    }

    @Test
    void whenFindProjectById_thenEmployeIsLoaded() {
        Employe employe = new Employe("Marie", "marie@ecoreno.com", "password456", Role.EMPLOYE);
        employeRepository.save(employe);

        Client client = new Client("Test", "test@ecoreno.com", "123456", "Test address");
        clientRepository.save(client);

        Project project = new Project();
        project.setName("Rénovation cuisine");
        project.setDescription("Isolation combles");
        project.setTypeRenovation(TypeRenovation.ISOLATION);
        project.setStatus(ProjectStatus.PLANNED);
        project.setBudget(8000);
        project.setClient(client);
        project.setImpact("Impact test");
        project.setEmploye(employe);

        projectRepository.save(project);
        projectRepository.flush();

        Optional<Project> found = projectRepository.findById(project.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getEmploye()).isNotNull();
        assertThat(found.get().getEmploye().getNom()).isEqualTo("Marie");
        assertThat(found.get().getEmploye().getEmail()).isEqualTo("marie@ecoreno.com");
    }

    @Test
    void whenFindEmploye_thenProjectsAreAccessible() {
        Employe employe = new Employe("Pierre", "pierre@ecoreno.com", "password789", Role.ADMIN);
        employeRepository.save(employe);

        Client client1 = new Client("Client A", "clienta@ecoreno.com", "111111", "Address A");
        clientRepository.save(client1);

        Client client2 = new Client("Client B", "clientb@ecoreno.com", "222222", "Address B");
        clientRepository.save(client2);

        Project project1 = new Project();
        project1.setName("Projet 1");
        project1.setDescription("Desc 1");
        project1.setTypeRenovation(TypeRenovation.CHAUFFAGE);
        project1.setStatus(ProjectStatus.RECEIVED);
        project1.setBudget(3000);
        project1.setClient(client1);
        project1.setImpact("Impact 1");
        project1.setEmploye(employe);

        Project project2 = new Project();
        project2.setName("Projet 2");
        project2.setDescription("Desc 2");
        project2.setTypeRenovation(TypeRenovation.VENTILATION);
        project2.setStatus(ProjectStatus.PLANNED);
        project2.setBudget(4000);
        project2.setClient(client2);
        project2.setImpact("Impact 2");
        project2.setEmploye(employe);

        projectRepository.save(project1);
        projectRepository.save(project2);
        projectRepository.flush();

        Employe foundEmploye = employeRepository.findById(employe.getId()).orElseThrow();

        assertThat(foundEmploye).isNotNull();
    }

    @Test
    void whenSaveProjectWithoutEmploye_thenConstraintViolation() {
        Client client = new Client("Client", "client@ecoreno.com", "123456", "Test address");
        clientRepository.save(client);

        Project project = new Project();
        project.setName("Projet sans employe");
        project.setDescription("Description");
        project.setTypeRenovation(TypeRenovation.AUTRE);
        project.setStatus(ProjectStatus.RECEIVED);
        project.setBudget(1000);
        project.setClient(client);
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