package com.ecoreno.controller;

import com.ecoreno.dto.ProjectDto;
import com.ecoreno.model.Project;
import com.ecoreno.model.ProjectStatus;
import com.ecoreno.model.TypeRenovation;
import com.ecoreno.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Objects;

@Controller
public class ProjectPageController {
    private final ProjectService projectService;

    public ProjectPageController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @ModelAttribute
    public void addGlobalAttributes(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("username", authentication.getName());
            List<String> roles = authentication.getAuthorities().stream()
                    .map(a -> Objects.requireNonNull(a.getAuthority()).replace("ROLE_", ""))
                    .toList();
            model.addAttribute("roles", roles);
            model.addAttribute("role", roles.isEmpty() ? "USER" : roles.getFirst());
        } else {
            model.addAttribute("username", "Utilisateur");
            model.addAttribute("roles", List.of());
            model.addAttribute("role", "USER");
        }
    }

    @GetMapping("/")
    public String projects(Model model,
                           @RequestParam(required = false) TypeRenovation type,
                           @RequestParam(required = false) ProjectStatus status,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(defaultValue = "dateMaj") String sortBy,
                           @RequestParam(defaultValue = "desc") String sortDirection) {
        Page<Project> projectPage = projectService.findCurrentEmployeProjects(type, status, page, size, sortBy, sortDirection);
        model.addAttribute("projects", projectPage.getContent());
        model.addAttribute("page", projectPage);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("nextSortDirection", "desc".equalsIgnoreCase(sortDirection) ? "asc" : "desc");
        model.addAttribute("filterType", type == null ? "" : type);
        model.addAttribute("filterStatus", status == null ? "" : status);
        model.addAttribute("types", TypeRenovation.values());
        model.addAttribute("statuses", ProjectStatus.values());
        return "projects";
    }

    @GetMapping("/projects/create")
    public String showCreateForm(Model model) {
        model.addAttribute("projectDto", new ProjectDto(null, null, null, "RECEIVED", 0.0, null, null, null));
        return "create-project";
    }

    @PostMapping("/projects/create")
    public String createProject(@Valid @ModelAttribute("projectDto") ProjectDto projectDto,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            // Validation failed -> re-display form with Thymeleaf error messages
            return "create-project";
        }

        projectService.create(projectDto);
        redirectAttributes.addFlashAttribute("message", "Projet créé avec succès");
        return "redirect:/";
    }

    @GetMapping("/projects/{id}/update")
    public String updateProject(@PathVariable Long id, Model model) {
        Project project = projectService.findById(id);
        model.addAttribute("project", project);
        model.addAttribute("allowedStatus", project.getStatus().getAllowedNextStatuses());
        return "update-project";
    }

    @GetMapping("/logout-success")
    public String logoutSuccess() {
        return "logout";
    }
}
