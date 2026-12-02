package com.ecoreno.controller;

import com.ecoreno.dto.EmployeDto;
import com.ecoreno.service.EmployeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "employe-controller", description = "Manage employees")
@SecurityRequirement(name = "basicAuth")
public class EmployeController {
    private final EmployeService employeService;

    public EmployeController(EmployeService employeService) {
        this.employeService = employeService;
    }

    @GetMapping("/employes")
    @Operation(summary = "List all employees")
    @ApiResponse(
            responseCode = "200",
            description = "List of employees",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = List.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = org.springframework.web.ErrorResponse.class))
    )
    public List<EmployeDto> getEmployes() {
        return employeService.getEmployes();
    }
}
