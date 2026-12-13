package com.ecoreno.controller;

import com.ecoreno.dto.ProjectDto;
import com.ecoreno.model.Project;
import com.ecoreno.model.ProjectStatus;
import com.ecoreno.model.TypeRenovation;
import com.ecoreno.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "project-controller", description = "List, create and update renovation projects")
@SecurityRequirement(name = "basicAuth")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/auth/login")
    @Operation(summary = "Login")
    @SecurityRequirement // This endpoint is publicly available
    public String login() {
        return "This route is publicly available";
    }

    /**
     * List all projects with pagination, filtering and sorting
     * @param type - Type of renovation filter
     * @param status - Project status filter
     * @param page - Page number (0-based)
     * @param size - Page size
     * @param sortBy - Field to sort by
     * @param sortDirection - Sort direction (asc/desc)
     * @return A page of projects
     */
    @GetMapping("/demandes")
    @Operation(summary = "List all projects with pagination and filtering")
    @ApiResponse(
            responseCode = "200",
            description = "Liste paginée des demandes",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    public Page<Project> getProjects(
            @Parameter(description = "Type of renovation") @RequestParam(required = false) TypeRenovation type,
            @Parameter(description = "Project status") @RequestParam(required = false) ProjectStatus status,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "dateMaj") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {
        return projectService.findCurrentEmployeProjects(type, status, page, size, sortBy, sortDirection);
    }

    /**
     * Get a project details
     * @param id - The project ID
     * @return - The project details
     */
    @GetMapping("/demandes/{id}")
    @Operation(summary = "Get project by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Project found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Project.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Project not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    public Project getProject(
            @PathVariable
            @Parameter(description = "The demand ID")
            Long id) {
        return projectService.findById(id);
    }

    @PostMapping("/demandes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new project")
    @ApiResponse(
            responseCode = "201",
            description = "Project created",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Project.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid input",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    public Project createProject(@Valid @RequestBody ProjectDto projectDto) {
        return projectService.create(projectDto);
    }

    @PutMapping("/demandes/{id}")
    @Operation(
            summary = "Update a project",
            parameters = {
                    @Parameter(
                            in = ParameterIn.HEADER,
                            name = "X-CSRF-TOKEN",
                            description = "CSRF token",
                            required = true,
                            schema = @Schema(type = "string")
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Project updated",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Project.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid input",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Project not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    public Project updateProject(@PathVariable Long id, @Valid @RequestBody ProjectDto projectDto) {
        return projectService.update(id, projectDto);
    }

    @DeleteMapping("/demandes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a project")
    @ApiResponse(
            responseCode = "204",
            description = "Project deleted"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Project not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    public void deleteProject(@PathVariable Long id) {
        projectService.delete(id);
    }

    @GetMapping("/csrf-token")
    @Operation(summary = "Get CSRF token")
    @SecurityRequirement // This endpoint is publicly available
    @ApiResponse(
            responseCode = "200",
            description = "CSRF token",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))
    )
    public Map<String, String> csrfToken(HttpServletRequest request) {
        CsrfToken token = (CsrfToken) request.getAttribute("_csrf");
        return Map.of(
                "token", token.getToken(),
                "header", token.getHeaderName(),   // usually "X-XSRF-TOKEN"
                "param", token.getParameterName()  // usually "_csrf"
        );
    }
}
