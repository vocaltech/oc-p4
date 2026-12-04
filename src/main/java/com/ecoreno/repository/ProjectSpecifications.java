package com.ecoreno.repository;

import com.ecoreno.model.Employe;
import com.ecoreno.model.Project;
import com.ecoreno.model.ProjectStatus;
import com.ecoreno.model.TypeRenovation;
import org.springframework.data.jpa.domain.Specification;

public class ProjectSpecifications {
    public static Specification<Project> hasTypeRenovation(TypeRenovation typeRenovation) {
        return (root, query, cb) ->
                typeRenovation == null ? null : cb.equal(root.get("typeRenovation"), typeRenovation);
    }

    public static Specification<Project> hasStatus(ProjectStatus status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Project> hasEmploye(Employe employe) {
        return (root, query, cb) ->
                employe == null ? null : cb.equal(root.get("employe"), employe);
    }
}
