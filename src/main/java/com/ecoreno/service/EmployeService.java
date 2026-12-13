package com.ecoreno.service;

import com.ecoreno.dto.EmployeDto;
import com.ecoreno.repository.EmployeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeService {
    private final EmployeRepository employeRepository;

    public EmployeService(EmployeRepository employeRepository) {
        this.employeRepository = employeRepository;
    }

    public List<EmployeDto> getEmployes() {
        return employeRepository.findAll().stream()
                .map(employe -> new EmployeDto(employe.getId(), employe.getNom(), employe.getEmail()))
                .collect(Collectors.toList());
    }
}
