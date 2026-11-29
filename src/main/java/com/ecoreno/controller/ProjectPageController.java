package com.ecoreno.controller;

import com.ecoreno.model.Project;
import com.ecoreno.service.ProjectService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class ProjectPageController {
    private static final String USERNAME = "username";
    private final ProjectService projectService;

    public ProjectPageController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/")
    public String projects(Model model) {
        List<Project> projects = projectService.findAll();
        model.addAttribute("projects", projects);
        String username = getCurrentUsername();
        model.addAttribute(USERNAME, username);
        return "projects";
    }

    @GetMapping("/projects/create")
    public String createProject(Model model) {
        String username = getCurrentUsername();
        model.addAttribute(USERNAME, username);
        return "create-project";
    }

    @GetMapping("/projects/{id}/update")
    public String updateProject(@PathVariable Long id, Model model) {
        Project project = projectService.findById(id);
        model.addAttribute("project", project);
        model.addAttribute(USERNAME, getCurrentUsername());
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
}
