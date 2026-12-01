package com.ecoreno.repository;

import com.ecoreno.model.Employe;
import com.ecoreno.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>  {
    List<Project> findByEmploye(Employe employe);
}
