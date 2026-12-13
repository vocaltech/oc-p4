package com.ecoreno.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(nullable = false)
    private Long id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "nom_normalized", nullable = true)
    private String nomNormalized;

    @Email
    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "telephone")
    private String telephone;

    @NotBlank(message = "L'adresse de logement est obligatoire")
    @Column(name = "adresse_logement", nullable = false)
    private String adresseLogement;

    @OneToMany(mappedBy = "client")
    @JsonIgnore
    private List<Project> projets = new ArrayList<>();

    public Client() {}

    public Client(String nom, String email, String telephone, String adresseLogement) {
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
        this.adresseLogement = adresseLogement;
        this.nomNormalized = normalize(nom);
    }

    public void setNom(String nom) {
        this.nom = nom;
        this.nomNormalized = normalize(nom);
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }
}
