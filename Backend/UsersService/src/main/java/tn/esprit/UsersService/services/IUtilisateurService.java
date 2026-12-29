
package tn.esprit.UsersService.services;

import tn.esprit.UsersService.dto.UtilisateurRequest;
import tn.esprit.UsersService.dto.UtilisateurResponse;
import tn.esprit.UsersService.enums.NomRole;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

public interface IUtilisateurService {

    UtilisateurResponse addUtilisateur(UtilisateurRequest request);

    List<UtilisateurResponse> getAllUtilisateurs();

    UtilisateurResponse getUtilisateurById(Long id);

    UtilisateurResponse getUtilisateurByEmail(String email);

    UtilisateurResponse updateUtilisateur(
            Long id, UtilisateurRequest request);

    void deleteUtilisateur(Long id);

    UtilisateurResponse attribuerRole(Long id, NomRole nomRole);

    boolean existsUtilisateur(Long id);

    // Synchronisation Keycloak
    UtilisateurResponse synchroniserUtilisateur(Jwt jwt);
}
