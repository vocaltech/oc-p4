package com.ecoreno.controller;

import com.ecoreno.service.ClientService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ClientPageController {
    private static final String USERNAME = "username";
    private final ClientService clientService;

    public ClientPageController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/clients")
    public String clients(Model model,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(defaultValue = "nom") String sortBy,
                          @RequestParam(defaultValue = "asc") String sortDirection) {
        Page<com.ecoreno.model.Client> clientPage = clientService.findClients(page, size, sortBy, sortDirection);
        model.addAttribute("clients", clientPage.getContent());
        model.addAttribute("page", clientPage);
        model.addAttribute(USERNAME, getCurrentUsername());
        model.addAttribute("role", getCurrentRole());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("nextSortDirection", "desc".equalsIgnoreCase(sortDirection) ? "asc" : "desc");
        return "clients";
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
