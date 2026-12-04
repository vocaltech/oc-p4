package com.ecoreno.controller;

import com.ecoreno.model.Project;
import com.ecoreno.model.ProjectStatus;
import com.ecoreno.model.TypeRenovation;
import com.ecoreno.service.ProjectService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ProjectPageController {
    private static final String USERNAME = "username";
    private final ProjectService projectService;

    public ProjectPageController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/")
    public String projects(Model model,
                           @RequestParam(required = false) TypeRenovation type,
                           @RequestParam(required = false) ProjectStatus status,
                           @RequestParam(defaultValue = "dateMaj") String sortBy,
                           @RequestParam(defaultValue = "desc") String sortDirection) {
        List<Project> projects = projectService.findCurrentEmployeProjects(type, status, sortBy, sortDirection);
        model.addAttribute("projects", projects);
        model.addAttribute(USERNAME, getCurrentUsername());
        model.addAttribute("role", getCurrentRole());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("nextSortDirection", "desc".equalsIgnoreCase(sortDirection) ? "asc" : "desc");
        model.addAttribute("filterType", type);
        model.addAttribute("filterStatus", status);
        model.addAttribute("types", TypeRenovation.values());
        model.addAttribute("statuses", ProjectStatus.values());
        return "projects";
    }

    @GetMapping("/projects/create")
    public String createProject(Model model) {
        model.addAttribute(USERNAME, getCurrentUsername());
        model.addAttribute("role", getCurrentRole());
        return "create-project";
    }

    @GetMapping("/projects/{id}/update")
    public String updateProject(@PathVariable Long id, Model model) {
        Project project = projectService.findById(id);
        model.addAttribute("project", project);
        model.addAttribute("allowedStatus", project.getStatus().allowedNext());
        model.addAttribute(USERNAME, getCurrentUsername());
        model.addAttribute("role", getCurrentRole());
        return "update-project";
    }

    @GetMapping("/logout-success")
    public String logoutSuccess() {
        return "logout";
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "Utilisateur";
    }

    private String getCurrentRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getAuthorities().stream()
                    .map(a -> a.getAuthority().replace("ROLE_", ""))
                    .findFirst()
                    .orElse("USER");
        }
        return "USER";
    }
}
