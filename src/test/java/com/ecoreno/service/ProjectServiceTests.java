package com.ecoreno.service;

import com.ecoreno.dto.ProjectDto;
import com.ecoreno.exception.ResourceNotFoundException;
import com.ecoreno.model.*;
import com.ecoreno.repository.ClientRepository;
import com.ecoreno.repository.EmployeRepository;
import com.ecoreno.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTests {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private EmployeRepository employeRepository;

    @InjectMocks
    private ProjectService service;

    private Project project1;
    private Client client;
    private Employe employe;

    @BeforeEach
    void setUp() {
        client = new Client("Claire", "claire@example.com", "0698010203", "3 rue Vallet 94230 CACHAN");
        client.setId(1L);
        employe = new Employe("John", "john@example.com", "password", Role.EMPLOYE);
        employe.setId(1L);
        project1 = new Project(1L, "Rénovation cuisine", client, 8000, "Desc", "Impact", ProjectStatus.PLANNED);
        project1.setEmploye(employe);
    }

    @Test
    void givenProjects_whenFindAll_thenReturnPreloadedProjects() {
        when(projectRepository.findAll()).thenReturn(List.of(project1, new Project(2L, "Isolation", client, 6000, "Desc2", "Impact2", ProjectStatus.PLANNED)));
        assertThat(service.findAll()).hasSize(2);
    }

    @Test
    void givenProject_whenFindById_thenReturnProject() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project1));
        Project project = service.findById(1L);

        assertThat(project.getId()).isEqualTo(1L);
        assertThat(project.getName()).isEqualTo("Rénovation cuisine");
    }

    @Test
    void givenProject_whenFindByIdAndNotFound_thenThrowResourceNotFoundException() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Projet introuvable avec l'id 99");
    }

    @Test
    void givenProject_whenSave_thenAssignIdAndAddProject() {
        ProjectDto newProjectDto = new ProjectDto(
                "Isolation double vitrage",
                "Travaux complémentaires",
                TypeRenovation.ISOLATION,
                ProjectStatus.PLANNED.name(),
                6000,
                "Très bon",
                1L,
                1L
        );
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> {
            Project p = invocation.getArgument(0);
            if (p.getId() == null) {
                p.setId(1L);
            }
            return p;
        });
        Project saved = service.create(newProjectDto);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Isolation double vitrage");
    }

    @Test
    void givenProject_whenUpdate_thenModifyExistingProject() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project1));
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(employeRepository.findByNom("john@example.com")).thenReturn(Optional.of(employe));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ProjectDto updatedDto = new ProjectDto(
                "Rénovation cuisine v2",
                "Nouvelle description",
                TypeRenovation.AUTRE,
                ProjectStatus.COMPLETED.name(),
                9000,
                "Moyenne émission",
                1L,
                1L
        );

        // Mock Spring Security so getCurrentEmploye() doesn't throw
        Authentication authentication = new UsernamePasswordAuthenticationToken("john@example.com", "password", List.of());
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        Project result = service.update(1L, updatedDto);

        assertThat(result.getName()).isEqualTo("Rénovation cuisine v2");
        assertThat(result.getBudget()).isEqualTo(9000);
        assertThat(result.getStatus()).isEqualTo(ProjectStatus.COMPLETED);
    }

    @Test
    void givenProject_whenUpdateAndNotFound_thenThrowResourceNotFoundException() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());
        ProjectDto updatedDto = new ProjectDto(
                "Nom",
                "Desc",
                TypeRenovation.AUTRE,
                ProjectStatus.PLANNED.name(),
                1000,
                "Impact",
                1L,
                1L
        );
        assertThatThrownBy(() -> service.update(99L, updatedDto))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}