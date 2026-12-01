package com.ecoreno.model;

import com.ecoreno.config.EncryptDecryptConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Employe {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(nullable = false)
    private Long id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Email
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "mot_de_passe", nullable = false)
    @Convert(converter = EncryptDecryptConverter.class)
    private String motDePasse;

    @Enumerated
    @Column(name = "role", nullable = false)
    private Role role = Role.EMPLOYE;

    public Employe() {}

    public Employe(String nom, String email, String motDePasse, Role role) {
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
    }
}
