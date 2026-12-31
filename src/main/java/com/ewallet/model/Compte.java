package com.ewallet.model;

/**
 * Compte de portefeuille électronique.
 * Entité JPA simple : un titulaire et un solde.
 * C'est la seule table de la base de données (sujet le plus simple).
 */
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "COMPTE")
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulaire; // nom du titulaire du compte
    private double solde;     // solde en devise

    public Compte() {
    }

    public Compte(String titulaire, double solde) {
        this.titulaire = titulaire;
        this.solde = solde;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulaire() {
        return titulaire;
    }

    public void setTitulaire(String titulaire) {
        this.titulaire = titulaire;
    }

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    @Override
    public String toString() {
        return "Compte{id=" + id + ", titulaire='" + titulaire + "', solde=" + solde + "}";
    }
}
