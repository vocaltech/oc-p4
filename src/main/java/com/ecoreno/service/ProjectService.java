package com.ecoreno.service;

import com.ecoreno.dto.ProjectDto;
import com.ecoreno.exception.ResourceNotFoundException;
import com.ecoreno.model.*;
import com.ecoreno.repository.ClientRepository;
import com.ecoreno.repository.EmployeRepository;
import com.ecoreno.repository.ProjectRepository;
import com.ecoreno.repository.ProjectSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {
    private static final String DATE_MAJ = "dateMaj";
    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;
    private final EmployeRepository employeRepository;

    public ProjectService(ProjectRepository projectRepository, ClientRepository clientRepository, EmployeRepository employeRepository) {
        this.projectRepository = projectRepository;
        this.clientRepository = clientRepository;
        this.employeRepository = employeRepository;
    }

    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    public List<Project> findCurrentEmployeProjects() {
        return findCurrentEmployeProjects(DATE_MAJ, "desc");
    }

    public List<Project> findCurrentEmployeProjects(String sortBy, String sortDirection) {
        return findCurrentEmployeProjects(null, null, sortBy, sortDirection);
    }

    public List<Project> findCurrentEmployeProjects(TypeRenovation type, ProjectStatus status,
                                                    String sortBy, String sortDirection) {
        Specification<Project> spec = Specification.allOf(
                ProjectSpecifications.hasTypeRenovation(type),
                ProjectSpecifications.hasStatus(status));

        if (!isRoleAdmin()) {
            Employe employe = getCurrentEmploye();
            spec = spec.and(ProjectSpecifications.hasEmploye(employe));
        }

        String validatedSortBy = validateSortBy(sortBy);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return projectRepository.findAll(spec, Sort.by(direction, validatedSortBy));
    }

    public Page<Project> findCurrentEmployeProjects(TypeRenovation type, ProjectStatus status, int page, int size, String sortBy, String sortDirection) {
        Specification<Project> spec = Specification.allOf(
                ProjectSpecifications.hasTypeRenovation(type),
                ProjectSpecifications.hasStatus(status));

        if (!isRoleAdmin()) {
            Employe employe = getCurrentEmploye();
            spec = spec.and(ProjectSpecifications.hasEmploye(employe));
        }

        String validatedSortBy = validateSortBy(sortBy);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, validatedSortBy));

        return projectRepository.findAll(spec, pageable);
    }

    private static String validateSortBy(String sortBy) {
        return switch (sortBy) {
            case "dateCreation", DATE_MAJ, "name", "id", "budget" -> sortBy;
            default -> DATE_MAJ;
        };
    }

    private boolean isRoleAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable avec l'id " + id));
    }

    public Project create(ProjectDto dto) {
        Client client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + dto.clientId()));

        Employe employe = dto.employeId() != null
                ? employeRepository.findById(dto.employeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employé introuvable avec l'id " + dto.employeId()))
                : getCurrentEmploye();

        Project project = new Project();
        project.setName(dto.name());
        project.setDescription(dto.description());
        project.setTypeRenovation(dto.typeRenovation());
        project.setStatus(parseStatusOrDefault(dto.status(), ProjectStatus.RECEIVED));
        project.setBudget(dto.budget());
        project.setImpact(dto.impact() != null && !dto.impact().isBlank() ? dto.impact() : "Impact estimé à calculer");
        project.setClient(client);
        project.setEmploye(employe);
        return projectRepository.save(project);
    }

    private Employe getCurrentEmploye() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName() == null) {
            throw new ResourceNotFoundException("Utilisateur non authentifié");
        }
        return employeRepository.findByNom(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Employé introuvable pour l'utilisateur " + auth.getName()));
    }

    public Project update(Long id, ProjectDto dto) {
        Project existing = findById(id);

        // --- ownership check ---
        if (!isRoleAdmin()) {
            Employe currentEmploye = getCurrentEmploye();
            if (!existing.getEmploye().getId().equals(currentEmploye.getId())) {
                throw new ResourceNotFoundException("Projet introuvable avec l'id " + id);
                // Alternative (more semantic): throw new AccessDeniedException(
                //     "Vous n'êtes pas autorisé à modifier ce projet");
            }
        }

        Client client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + dto.clientId()));
        Employe employe = employeRepository.findById(dto.employeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employé introuvable avec l'id " + dto.employeId()));

        existing.setName(dto.name());
        existing.setClient(client);
        existing.setBudget(dto.budget());
        existing.setDescription(dto.description());
        existing.setTypeRenovation(dto.typeRenovation());
        existing.setImpact(dto.impact());
        existing.setEmploye(employe);

        if (dto.status() != null && !dto.status().isBlank()) {
            ProjectStatus target = ProjectStatus.valueOf(dto.status());
            if (!existing.getStatus().canTransitionTo(target)) {
                throw new IllegalStateException("Transition interdite : " + existing.getStatus() + " -> " + target);
            }
            existing.setStatus(target);
        }
        return projectRepository.save(existing);
    }

    private static ProjectStatus parseStatusOrDefault(String status, ProjectStatus defaultStatus) {
        if (status == null || status.isBlank()) {
            return defaultStatus;
        }
        return ProjectStatus.valueOf(status);
    }

    public void delete(Long id) {
        Project existing = findById(id);
        projectRepository.delete(existing);
    }
}