package com.ecoreno.service;

import com.ecoreno.model.Client;
import com.ecoreno.repository.ClientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {
    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client create(Client client) {
        client.setNom(client.getNom());
        return clientRepository.save(client);
    }

    public List<Client> getClients() {
        return clientRepository.findAll();
    }

    public Page<Client> findClients(int page, int size, String sortBy, String sortDirection) {
        String validatedSortBy = validateSortBy(sortBy);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort.Order order = direction == Sort.Direction.DESC ? Sort.Order.desc(validatedSortBy) : Sort.Order.asc(validatedSortBy);
        Sort sort = Sort.by(order.ignoreCase());
        return clientRepository.findAll(PageRequest.of(page, size, sort));
    }

    private static String validateSortBy(String sortBy) {
        return switch (sortBy) {
            case "nom" -> "nomNormalized";
            case "email", "telephone", "adresseLogement" -> sortBy;
            default -> "nomNormalized";
        };
    }
}
