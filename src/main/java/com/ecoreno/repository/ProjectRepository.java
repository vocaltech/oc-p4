package com.ecoreno.repository;

import com.ecoreno.model.Employe;
import com.ecoreno.model.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {
    List<Project> findByEmploye(Employe employe);
    Page<Project> findByEmploye(Employe employe, Specification<Project> spec, Pageable pageable);
}
