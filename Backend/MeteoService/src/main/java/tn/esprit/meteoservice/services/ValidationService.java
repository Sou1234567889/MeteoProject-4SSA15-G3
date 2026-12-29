package tn.esprit.meteoservice.services;

import tn.esprit.meteoservice.client.VilleClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ValidationService {

    private final VilleClient villeClient;

    public void verifierVille(String idVille) {

        Long id;

        try {
            id = Long.valueOf(idVille);

            if (id <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identifiant de ville invalide"
            );
        }

        try {
            villeClient.getVilleById(id);

        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Ville introuvable"
            );

        } catch (FeignException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Service Localisation indisponible"
            );
        }
    }
}
