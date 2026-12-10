package tn.esprit.abonnement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.abonnement.entity.AbonnementAlerte;
import tn.esprit.abonnement.entity.CategorieAbonnement;
import tn.esprit.abonnement.entity.StatutAbonnement;

import java.util.List;

public interface AbonnementRepository extends JpaRepository<AbonnementAlerte, Long> {

    List<AbonnementAlerte> findByIdUtilisateur(Long idUtilisateur);

    List<AbonnementAlerte> findByIdVilleAndStatut(Long idVille, StatutAbonnement statut);

    boolean existsByIdUtilisateurAndIdVilleAndCategorie(Long idUtilisateur, Long idVille,
                                                        CategorieAbonnement categorie);
}
