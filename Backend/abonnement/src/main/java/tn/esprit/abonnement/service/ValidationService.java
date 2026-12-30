
package tn.esprit.abonnement.service;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.abonnement.client.UtilisateurClient;
import tn.esprit.abonnement.client.VilleClient;

@Service
public class ValidationService {

    private final UtilisateurClient utilisateurClient;
    private final VilleClient villeClient;

    public ValidationService(UtilisateurClient utilisateurClient,
                             VilleClient villeClient) {
        this.utilisateurClient = utilisateurClient;
        this.villeClient = villeClient;
    }

    public void verifierUtilisateur(Long idUtilisateur) {

        if (idUtilisateur == null || idUtilisateur <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identifiant utilisateur invalide");
        }

        try {
            if (!utilisateurClient.existsUtilisateur(idUtilisateur)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable");
            }
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Utilisateur introuvable");
        } catch (FeignException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Service UsersService indisponible");
        }
    }

    public void verifierVille(Long idVille) {

        if (idVille == null || idVille <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identifiant ville invalide");
        }

        try {
            if (villeClient.getVilleById(idVille) == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ville introuvable");
            }
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Ville introuvable");
        } catch (FeignException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Service Localisation indisponible");
        }
    }
}
