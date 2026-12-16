package com.ecoreno.repository;

import com.ecoreno.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ProjectRepositoryTests {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EmployeRepository employeRepository;

    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void cleanUp() {
        projectRepository.deleteAllInBatch();
        employeRepository.deleteAllInBatch();
        clientRepository.deleteAllInBatch();
        projectRepository.flush();
        employeRepository.flush();
        clientRepository.flush();
    }

    @Test
    void given_projectsAssignedToEmploye_when_findByEmploye_then_returnOnlyThoseProjects() {
        Employe employe = new Employe("Jean", "jean.test@ecoreno.com", "password123", Role.EMPLOYE);
        employeRepository.save(employe);

        Employe otherEmploye = new Employe("Marie", "marie.test@ecoreno.com", "password456", Role.EMPLOYE);
        employeRepository.save(otherEmploye);

        Client client = new Client("Test", "client.test@ecoreno.com", "123456", "Test address");
        clientRepository.save(client);

        Project project1 = new Project();
        project1.setName("Projet 1");
        project1.setDescription("Desc 1");
        project1.setTypeRenovation(TypeRenovation.ISOLATION);
        project1.setStatus(ProjectStatus.RECEIVED);
        project1.setBudget(5000);
        project1.setClient(client);
        project1.setEmploye(employe);

        Project project2 = new Project();
        project2.setName("Projet 2");
        project2.setDescription("Desc 2");
        project2.setTypeRenovation(TypeRenovation.CHAUFFAGE);
        project2.setStatus(ProjectStatus.PLANNED);
        project2.setBudget(8000);
        project2.setClient(client);
        project2.setEmploye(employe);

        Project project3 = new Project();
        project3.setName("Projet 3");
        project3.setDescription("Desc 3");
        project3.setTypeRenovation(TypeRenovation.VENTILATION);
        project3.setStatus(ProjectStatus.RECEIVED);
        project3.setBudget(3000);
        project3.setClient(client);
        project3.setEmploye(otherEmploye);

        projectRepository.save(project1);
        projectRepository.save(project2);
        projectRepository.save(project3);
        projectRepository.flush();

        List<Project> found = projectRepository.findByEmploye(employe);

        assertThat(found).hasSize(2);
        assertThat(found).extracting(Project::getName)
                .containsExactlyInAnyOrder("Projet 1", "Projet 2");
    }

    @Test
    void given_noProjectsAssignedToEmploye_when_findByEmploye_then_returnEmptyList() {
        Employe employe = new Employe("Jean", "jean.test@ecoreno.com", "password123", Role.EMPLOYE);
        employeRepository.save(employe);

        List<Project> found = projectRepository.findByEmploye(employe);

        assertThat(found).isEmpty();
    }

    @Test
    void given_projectsMatchingSpecification_when_findAllWithPageable_then_returnPagedResults() {
        Employe employe = new Employe("Jean", "jean.test@ecoreno.com", "password123", Role.EMPLOYE);
        employeRepository.save(employe);

        Client client = new Client("Test", "client.test@ecoreno.com", "123456", "Test address");
        clientRepository.save(client);

        for (int i = 1; i <= 5; i++) {
            Project project = new Project();
            project.setName("Projet " + i);
            project.setDescription("Desc " + i);
            project.setTypeRenovation(TypeRenovation.ISOLATION);
            project.setStatus(i <= 3 ? ProjectStatus.RECEIVED : ProjectStatus.PLANNED);
            project.setBudget(5000);
            project.setClient(client);
            project.setEmploye(employe);
            projectRepository.save(project);
        }
        projectRepository.flush();

        Specification<Project> spec = Specification.allOf(
                ProjectSpecifications.hasStatus(ProjectStatus.RECEIVED));

        Page<Project> page = projectRepository.findAll(spec, PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(3);
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(1);
        assertThat(page.getContent())
                .extracting(Project::getName)
                .allMatch(name -> name.startsWith("Projet"));
    }

    @Test
    void given_noMatchingSpecification_when_findAllWithPageable_then_returnEmptyPage() {
        Employe employe = new Employe("Jean", "jean.test@ecoreno.com", "password123", Role.EMPLOYE);
        employeRepository.save(employe);

        Client client = new Client("Test", "client.test@ecoreno.com", "123456", "Test address");
        clientRepository.save(client);

        Project project = new Project();
        project.setName("Projet 1");
        project.setDescription("Desc 1");
        project.setTypeRenovation(TypeRenovation.ISOLATION);
        project.setStatus(ProjectStatus.PLANNED);
        project.setBudget(5000);
        project.setClient(client);
        project.setEmploye(employe);
        projectRepository.save(project);
        projectRepository.flush();

        Specification<Project> spec = Specification.allOf(
                ProjectSpecifications.hasStatus(ProjectStatus.RECEIVED));

        Page<Project> page = projectRepository.findAll(spec, PageRequest.of(0, 10));

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }
}
