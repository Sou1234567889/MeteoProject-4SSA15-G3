package tn.esprit.abonnement.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class AbonnementAlerte {

    public enum Categorie { CHALEUR, PLUIE, VENT, ORAGE, FROID }

    public enum Statut { ACTIF, SUSPENDU, ANNULE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idUtilisateur;

    @Column(nullable = false)
    private Long idVille;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categorie categorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut statut = Statut.ACTIF;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    public Long getId() { return id; }
    public Long getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Long idUtilisateur) { this.idUtilisateur = idUtilisateur; }
    public Long getIdVille() { return idVille; }
    public void setIdVille(Long idVille) { this.idVille = idVille; }
    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
}
