package com.ecoreno.service;

import com.ecoreno.model.Employe;
import com.ecoreno.model.Project;
import com.ecoreno.model.ProjectStatus;
import com.ecoreno.model.TypeRenovation;
import com.ecoreno.repository.EmployeRepository;
import com.ecoreno.repository.ProjectRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProjectServicePageSortFilterTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EmployeRepository employeRepository;

    private List<Project> johnProjects() {
        Employe john = employeRepository.findByNom("john_user").orElseThrow();
        return projectRepository.findByEmploye(john);
    }

    private List<Project> allProjects() {
        return projectRepository.findAll();
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenRegularUser_whenFindAllProjects_thenReturnProjectsForUser() {
        List<Project> expected = johnProjects();
        Page<Project> result = projectService.findCurrentEmployeProjects(null, null, 0, 100, "dateMaj", "desc");

        assertThat(result.getContent()).hasSize(expected.size());
        assertThat(result.getTotalElements()).isEqualTo(expected.size());
        assertThat(result.getTotalPages()).isEqualTo(Math.ceilDiv(expected.size(), 100));
    }

    @Test
    @WithMockUser(username = "jane_admin", roles = "ADMIN")
    void givenAdminUser_whenFindAllProjects_thenReturnAllProjects() {
        List<Project> expected = allProjects();
        Page<Project> result = projectService.findCurrentEmployeProjects(null, null, 0, 100, "dateMaj", "desc");

        assertThat(result.getContent()).hasSize(expected.size());
        assertThat(result.getTotalElements()).isEqualTo(expected.size());
        assertThat(result.getTotalPages()).isEqualTo(Math.ceilDiv(expected.size(), 100));
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenFilterByType_whenFindProjects_thenReturnFilteredProjects() {
        List<Project> expected = johnProjects().stream()
                .filter(p -> p.getTypeRenovation() == TypeRenovation.ISOLATION)
                .toList();
        Page<Project> result = projectService.findCurrentEmployeProjects(TypeRenovation.ISOLATION, null, 0, 100, "dateMaj", "desc");

        assertThat(result.getContent()).hasSize(expected.size());
        assertThat(result.getContent()).allSatisfy(p ->
                assertThat(p.getTypeRenovation()).isEqualTo(TypeRenovation.ISOLATION));
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenFilterByStatus_whenFindProjects_thenReturnFilteredProjects() {
        List<Project> expected = johnProjects().stream()
                .filter(p -> p.getStatus() == ProjectStatus.PLANNED)
                .toList();
        Page<Project> result = projectService.findCurrentEmployeProjects(null, ProjectStatus.PLANNED, 0, 100, "dateMaj", "desc");

        assertThat(result.getContent()).hasSize(expected.size());
        assertThat(result.getContent()).allSatisfy(p ->
                assertThat(p.getStatus()).isEqualTo(ProjectStatus.PLANNED));
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenFilterByTypeAndStatus_whenFindProjects_thenReturnFilteredProjects() {
        List<Project> expected = johnProjects().stream()
                .filter(p -> p.getTypeRenovation() == TypeRenovation.AUTRE && p.getStatus() == ProjectStatus.RECEIVED)
                .toList();
        Page<Project> result = projectService.findCurrentEmployeProjects(TypeRenovation.AUTRE, ProjectStatus.RECEIVED, 0, 100, "dateMaj", "desc");

        assertThat(result.getContent()).hasSize(expected.size());
        assertThat(result.getContent()).allSatisfy(p -> {
            assertThat(p.getTypeRenovation()).isEqualTo(TypeRenovation.AUTRE);
            assertThat(p.getStatus()).isEqualTo(ProjectStatus.RECEIVED);
        });
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenPagination_whenFindProjects_thenReturnPagedResults() {
        List<Project> expected = johnProjects();
        Page<Project> page1 = projectService.findCurrentEmployeProjects(null, null, 0, 5, "dateMaj", "desc");
        Page<Project> page2 = projectService.findCurrentEmployeProjects(null, null, 1, 5, "dateMaj", "desc");

        assertThat(page1.getContent()).hasSize(Math.min(5, expected.size()));
        assertThat(page1.getTotalElements()).isEqualTo(expected.size());
        assertThat(page1.getTotalPages()).isEqualTo(Math.ceilDiv(expected.size(), 5));
        assertThat(page2.getContent()).hasSize(Math.min(5, Math.max(0, expected.size() - 5)));
        assertThat(page1.getContent()).doesNotContainAnyElementsOf(page2.getContent());
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenSortByDateCreationDesc_whenFindProjects_thenReturnSortedDesc() {
        List<Project> expected = johnProjects();
        Page<Project> result = projectService.findCurrentEmployeProjects(null, null, 0, 100, "dateCreation", "desc");
        List<Project> content = result.getContent();

        assertThat(content)
                .hasSize(expected.size())
                .isSortedAccordingTo((a, b) -> b.getDateCreation().compareTo(a.getDateCreation()));

        assertThat(content.getFirst().getDateCreation()).isAfterOrEqualTo(content.getLast().getDateCreation());
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenSortByDateCreationAsc_whenFindProjects_thenReturnSortedAsc() {
        List<Project> expected = johnProjects();
        Page<Project> result = projectService.findCurrentEmployeProjects(null, null, 0, 100, "dateCreation", "asc");
        List<Project> content = result.getContent();

        assertThat(content).hasSize(expected.size());
        assertThat(content.getFirst().getDateCreation()).isBeforeOrEqualTo(content.getLast().getDateCreation());
        assertThat(content).isSortedAccordingTo((a, b) -> a.getDateCreation().compareTo(b.getDateCreation()));
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenSortByDateMajDesc_whenFindProjects_thenReturnSortedDesc() {
        List<Project> expected = johnProjects();
        Page<Project> result = projectService.findCurrentEmployeProjects(null, null, 0, 100, "dateMaj", "desc");
        List<Project> content = result.getContent();

        assertThat(content).hasSize(expected.size());
        assertThat(content.getFirst().getDateMaj()).isAfterOrEqualTo(content.getLast().getDateMaj());
        assertThat(content).isSortedAccordingTo((a, b) -> b.getDateMaj().compareTo(a.getDateMaj()));
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenSortByDateMajAsc_whenFindProjects_thenReturnSortedAsc() {
        List<Project> expected = johnProjects();
        Page<Project> result = projectService.findCurrentEmployeProjects(null, null, 0, 100, "dateMaj", "asc");
        List<Project> content = result.getContent();

        assertThat(content).hasSize(expected.size());
        assertThat(content.getFirst().getDateMaj()).isBeforeOrEqualTo(content.getLast().getDateMaj());
        assertThat(content).isSortedAccordingTo((a, b) -> a.getDateMaj().compareTo(b.getDateMaj()));
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenFilterAndSortAndPagination_whenFindProjects_thenReturnCorrectResults() {
        List<Project> expected = johnProjects().stream()
                .filter(p -> p.getTypeRenovation() == TypeRenovation.ISOLATION)
                .toList();
        Page<Project> result = projectService.findCurrentEmployeProjects(TypeRenovation.ISOLATION, null, 0, 2, "dateCreation", "asc");

        assertThat(result.getContent()).hasSize(Math.min(2, expected.size()));
        assertThat(result.getContent()).allSatisfy(p ->
                assertThat(p.getTypeRenovation()).isEqualTo(TypeRenovation.ISOLATION));
        assertThat(result.getTotalElements()).isEqualTo(expected.size());
        assertThat(result.getTotalPages()).isEqualTo((expected.size() + 1) / 2);
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenInvalidSortField_whenFindProjects_thenFallbackOrHandleGracefully() {
        Page<Project> result = projectService.findCurrentEmployeProjects(null, null, 0, 100, "invalidField", "desc");

        List<Project> expected = johnProjects();
        assertThat(result.getContent()).hasSize(expected.size());
    }

    @Test
    @WithMockUser(username = "john_user", roles = "USER")
    void givenCaseInsensitiveSortDirection_whenFindProjects_thenReturnSorted() {
        List<Project> expected = johnProjects();
        Page<Project> resultDesc = projectService.findCurrentEmployeProjects(null, null, 0, 100, "dateCreation", "DESC");
        Page<Project> resultAsc = projectService.findCurrentEmployeProjects(null, null, 0, 100, "dateCreation", "ASC");

        assertThat(resultDesc.getContent()).hasSize(expected.size());
        assertThat(resultAsc.getContent()).hasSize(expected.size());
        assertThat(resultDesc.getContent().getFirst().getDateCreation()).isAfterOrEqualTo(resultDesc.getContent().get(expected.size() - 1).getDateCreation());
        assertThat(resultAsc.getContent().getFirst().getDateCreation()).isBeforeOrEqualTo(resultAsc.getContent().get(expected.size() - 1).getDateCreation());
    }
}