package tn.esprit.UsersService.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.UsersService.dto.*;
import tn.esprit.UsersService.entities.*;
import tn.esprit.UsersService.repositories.*;
import tn.esprit.UsersService.services.ICleApiService;

import java.util.Date;
import java.util.List;
import java.util.Base64;
import java.util.HexFormat;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import tn.esprit.UsersService.dto.CleApiCreationResponse;
@Service
@RequiredArgsConstructor
@Transactional
public class CleApiServiceImpl implements ICleApiService {

    private final ICleApiRepository cleApiRepository;
    private final IUtilisateurRepository utilisateurRepository;

    private final SecureRandom secureRandom =
            new SecureRandom();

    // CREATE
    @Override
    public CleApiCreationResponse addCleApi(
            CleApiRequest request) {

        Utilisateur utilisateur = utilisateurRepository
                .findById(request.getIdUtilisateur())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable"));

        verifierDateExpiration(request.getDateExpiration());

        String cleOriginale = genererCle();

        CleApi cleApi = CleApi.builder()
                .cle(hacherCle(cleOriginale))
                .idUtilisateur(utilisateur.getId())
                .utilisateur(utilisateur)
                .dateExpiration(request.getDateExpiration())
                .actif(true)
                .build();

        CleApi saved = cleApiRepository.save(cleApi);

        return CleApiCreationResponse.builder()
                .informations(toResponse(saved))
                .cle(cleOriginale)
                .build();
    }

    // READ ALL
    @Override
    public List<CleApiResponse> getAllClesApi() {

        return cleApiRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // READ BY ID
    @Override
    public CleApiResponse getCleApiById(Long id) {

        return toResponse(findCleApi(id));
    }

    // READ BY UTILISATEUR
    @Override
    public List<CleApiResponse> getClesApiByUtilisateur(
            Long idUtilisateur) {

        return cleApiRepository
                .findByIdUtilisateur(idUtilisateur)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // UPDATE
    @Override
    public CleApiResponse updateCleApi(
            Long id, CleApiRequest request) {

        CleApi cleApi = findCleApi(id);

        if (!cleApi.getIdUtilisateur()
                .equals(request.getIdUtilisateur())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Changement de proprietaire interdit");
        }

        verifierDateExpiration(request.getDateExpiration());

        cleApi.setDateExpiration(
                request.getDateExpiration());

        return toResponse(cleApiRepository.save(cleApi));
    }

    // DELETE
    @Override
    public void deleteCleApi(Long id) {

        cleApiRepository.delete(findCleApi(id));
    }

    // ACTIVER
    @Override
    public CleApiResponse activerCleApi(Long id) {

        CleApi cleApi = findCleApi(id);

        verifierDateExpiration(cleApi.getDateExpiration());

        cleApi.setActif(true);

        return toResponse(cleApiRepository.save(cleApi));
    }

    // DESACTIVER
    @Override
    public CleApiResponse desactiverCleApi(Long id) {

        CleApi cleApi = findCleApi(id);

        cleApi.setActif(false);

        return toResponse(cleApiRepository.save(cleApi));
    }

    // VERIFIER CLE API
    @Override
    public boolean verifierCleApi(String cle) {

        if (cle == null || cle.isBlank()) {
            return false;
        }

        return cleApiRepository.findByCle(hacherCle(cle))
                .map(cleApi ->
                        cleApi.isActif()
                                && cleApi.getDateExpiration() != null
                                && cleApi.getDateExpiration()
                                .after(new Date()))
                .orElse(false);
    }

    // RECHERCHE INTERNE
    private CleApi findCleApi(Long id) {

        return cleApiRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cle API introuvable"));
    }

    // VERIFIER EXPIRATION
    private void verifierDateExpiration(Date date) {

        if (date == null || !date.after(new Date())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date expiration invalide");
        }
    }

    // GENERER CLE ALEATOIRE
    private String genererCle() {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // HACHAGE SHA-256
    private String hacherCle(String cle) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    cle.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "Erreur de hachage", e);
        }
    }

    // ENTITY VERS DTO
    private CleApiResponse toResponse(CleApi cleApi) {

        return CleApiResponse.builder()
                .id(cleApi.getId())
                .idUtilisateur(cleApi.getIdUtilisateur())
                .dateExpiration(cleApi.getDateExpiration())
                .actif(cleApi.isActif())
                .build();
    }
}