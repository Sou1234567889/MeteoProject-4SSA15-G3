package esprit.tn.prefrance.services;

import esprit.tn.prefrance.clients.UtilisateurClient;
import esprit.tn.prefrance.clients.VilleClient;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ValidationService {

    private final UtilisateurClient utilisateurClient;
    private final VilleClient villeClient;

    public ValidationService(UtilisateurClient utilisateurClient,
                             VilleClient villeClient) {
        this.utilisateurClient = utilisateurClient;
        this.villeClient = villeClient;
    }

    public void verifierUtilisateur(String idUtilisateur) {
        Long id = convertir(idUtilisateur, "utilisateur");
        try {
            if (!Boolean.TRUE.equals(utilisateurClient.existeUtilisateur(id))) {
                throw erreur(HttpStatus.BAD_REQUEST, "Utilisateur introuvable");
            }
        } catch (FeignException.NotFound e) {
            throw erreur(HttpStatus.BAD_REQUEST, "Utilisateur introuvable");
        } catch (FeignException e) {
            throw erreur(HttpStatus.SERVICE_UNAVAILABLE, "UsersService indisponible");
        }
    }

    public void verifierVille(String idVille) {
        Long id = convertir(idVille, "ville");
        try {
            if (villeClient.getVilleById(id) == null) {
                throw erreur(HttpStatus.BAD_REQUEST, "Ville introuvable");
            }
        } catch (FeignException.NotFound e) {
            throw erreur(HttpStatus.BAD_REQUEST, "Ville introuvable");
        } catch (FeignException e) {
            throw erreur(HttpStatus.SERVICE_UNAVAILABLE, "Service Localisation indisponible");
        }
    }

    private Long convertir(String valeur, String nom) {
        try {
            return Long.valueOf(valeur);
        } catch (NumberFormatException e) {
            throw erreur(HttpStatus.BAD_REQUEST, "Identifiant " + nom + " invalide");
        }
    }

    private ResponseStatusException erreur(HttpStatus statut, String message) {
        System.out.println(">>> VALIDATION : " + statut + " - " + message);
        return new ResponseStatusException(statut, message);
    }
}