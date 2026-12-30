package tn.esprit.abonnement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.abonnement.entity.AbonnementAlerte;
import tn.esprit.abonnement.entity.CategorieAbonnement;

import java.util.List;

public interface AbonnementRepository extends JpaRepository<AbonnementAlerte, Long> {

    List<AbonnementAlerte> findByIdUtilisateur(Long idUtilisateur);

    boolean existsByIdUtilisateurAndIdVilleAndCategorie(Long idUtilisateur, Long idVille,
                                                        CategorieAbonnement categorie);
    void deleteByIdUtilisateur(Long idUtilisateur);
}
