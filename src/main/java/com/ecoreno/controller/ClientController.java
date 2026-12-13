package com.ecoreno.controller;

import com.ecoreno.model.Client;
import com.ecoreno.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "client-controller", description = "Manage clients")
@SecurityRequirement(name = "basicAuth")
public class ClientController {
    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping("/clients")
    @Operation(summary = "Create a new client")
    @ApiResponse(
            responseCode = "201",
            description = "Client created",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Client.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid input",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = org.springframework.web.ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = org.springframework.web.ErrorResponse.class))
    )
    public Client create(@Valid @RequestBody Client client) {
        return clientService.create(client);
    }

    @GetMapping("/clients")
    @Operation(summary = "List all clients")
    @ApiResponse(
            responseCode = "200",
            description = "List of clients",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = List.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = org.springframework.web.ErrorResponse.class))
    )
    public List<Client> getClients() {
        return clientService.getClients();
    }
}
