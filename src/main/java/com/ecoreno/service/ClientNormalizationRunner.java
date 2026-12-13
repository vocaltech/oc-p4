package com.ecoreno.service;

import com.ecoreno.model.Client;
import com.ecoreno.repository.ClientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ClientNormalizationRunner implements CommandLineRunner {
    private final ClientRepository clientRepository;

    public ClientNormalizationRunner(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public void run(String... args) {
        for (Client client : clientRepository.findAll()) {
            client.setNom(client.getNom());
            clientRepository.save(client);
        }
    }
}
