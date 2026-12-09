package tn.esprit.abonnement.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Souscription d'un utilisateur aux alertes d'une categorie pour une ville.
 * idUtilisateur (service Acces) et idVille (service Localisation) sont de simples
 * identifiants : pas de cle etrangere, chaque microservice possede sa propre base.
 */
@Entity
@Table(name = "abonnement_alerte",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_abonnement_utilisateur_ville_categorie",
                columnNames = {"id_utilisateur", "id_ville", "categorie"}))
public class AbonnementAlerte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_utilisateur", nullable = false)
    private Long idUtilisateur;

    @Column(name = "id_ville", nullable = false)
    private Long idVille;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategorieAbonnement categorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutAbonnement statut = StatutAbonnement.ACTIF;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    protected AbonnementAlerte() {
        // requis par JPA
    }

    public AbonnementAlerte(Long idUtilisateur, Long idVille, CategorieAbonnement categorie) {
        this.idUtilisateur = idUtilisateur;
        this.idVille = idVille;
        this.categorie = categorie;
    }

    @PrePersist
    void onCreate() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Long getIdUtilisateur() { return idUtilisateur; }
    public Long getIdVille() { return idVille; }
    public CategorieAbonnement getCategorie() { return categorie; }
    public StatutAbonnement getStatut() { return statut; }
    public void setStatut(StatutAbonnement statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
}
