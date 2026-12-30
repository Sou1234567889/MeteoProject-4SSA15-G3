
package tn.esprit.UsersService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.UsersService.entities.Utilisateur;

import java.util.Optional;

public interface IUtilisateurRepository
        extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    Optional<Utilisateur> findByNomUtilisateur(String nomUtilisateur);

    boolean existsByEmail(String email);

    boolean existsByNomUtilisateur(String nomUtilisateur);

    // Recherche par identifiant Keycloak
    Optional<Utilisateur> findByKeycloakId(String keycloakId);
}
