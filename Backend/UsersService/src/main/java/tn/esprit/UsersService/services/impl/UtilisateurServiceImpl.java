package tn.esprit.UsersService.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.UsersService.dto.*;
import tn.esprit.UsersService.entities.*;
import tn.esprit.UsersService.enums.NomRole;
import tn.esprit.UsersService.repositories.*;
import tn.esprit.UsersService.services.IUtilisateurService;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Transactional
public class UtilisateurServiceImpl
        implements IUtilisateurService {

    private final IUtilisateurRepository utilisateurRepository;
    private final IRoleRepository roleRepository;
    private final ICleApiRepository cleApiRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // CREATE
    @Override
    public UtilisateurResponse addUtilisateur(
            UtilisateurRequest request) {

        if (utilisateurRepository.existsByEmail(
                request.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email deja utilise");
        }

        if (utilisateurRepository.existsByNomUtilisateur(
                request.getNomUtilisateur())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nom utilisateur deja utilise");
        }

        Role role = roleRepository.findByNom(NomRole.USER)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Role USER non initialise"));

        Utilisateur utilisateur = Utilisateur.builder()
                .nomUtilisateur(request.getNomUtilisateur())
                .email(request.getEmail())
                .motDePasse(encoderMotDePasse(
                        request.getMotDePasse()))
                .dateCreation(new Date())
                .build();

        utilisateur.getRoles().add(role);

        Utilisateur saved =
                utilisateurRepository.save(utilisateur);

        return toResponse(saved);
    }

    // READ ALL
    @Override
    public List<UtilisateurResponse> getAllUtilisateurs() {

        return utilisateurRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // READ BY ID
    @Override
    public UtilisateurResponse getUtilisateurById(Long id) {

        return toResponse(findUtilisateur(id));
    }

    // READ BY EMAIL
    @Override
    public UtilisateurResponse getUtilisateurByEmail(
            String email) {

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable"));

        return toResponse(utilisateur);
    }

    // UPDATE
    @Override
    public UtilisateurResponse updateUtilisateur(
            Long id, UtilisateurRequest request) {

        Utilisateur utilisateur = findUtilisateur(id);

        if (!utilisateur.getEmail().equals(request.getEmail())
                && utilisateurRepository.existsByEmail(
                request.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email deja utilise");
        }

        if (!utilisateur.getNomUtilisateur()
                .equals(request.getNomUtilisateur())
                && utilisateurRepository.existsByNomUtilisateur(
                request.getNomUtilisateur())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nom utilisateur deja utilise");
        }

        utilisateur.setNomUtilisateur(
                request.getNomUtilisateur());

        utilisateur.setEmail(request.getEmail());

        if (request.getMotDePasse() != null
                && !request.getMotDePasse().isBlank()) {

            utilisateur.setMotDePasse(
                    encoderMotDePasse(request.getMotDePasse()));
        }

        return toResponse(
                utilisateurRepository.save(utilisateur));
    }

    // DELETE
    @Override
    public void deleteUtilisateur(Long id) {

        Utilisateur utilisateur = findUtilisateur(id);

        cleApiRepository.deleteAll(
                cleApiRepository.findByIdUtilisateur(id));

        utilisateur.getRoles().clear();

        utilisateurRepository.delete(utilisateur);
    }

    // ATTRIBUER ROLE
    @Override
    public UtilisateurResponse attribuerRole(
            Long id, NomRole nomRole) {

        Utilisateur utilisateur = findUtilisateur(id);

        Role role = roleRepository.findByNom(nomRole)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role introuvable"));

        utilisateur.getRoles().add(role);

        return toResponse(
                utilisateurRepository.save(utilisateur));
    }

    // COMMUNICATION SYNCHRONE
    @Override
    public boolean existsUtilisateur(Long id) {

        return utilisateurRepository.existsById(id);
    }

    // RECHERCHE INTERNE
    private Utilisateur findUtilisateur(Long id) {

        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable"));
    }

    // HACHAGE DU MOT DE PASSE
    private String encoderMotDePasse(String motDePasse) {

        if (motDePasse == null
                || motDePasse.length() < 8
                || motDePasse.length() > 64
                || motDePasse.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mot de passe invalide");
        }

        return passwordEncoder.encode(motDePasse);
    }

    // ENTITY VERS DTO
    private UtilisateurResponse toResponse(
            Utilisateur utilisateur) {

        return UtilisateurResponse.builder()
                .id(utilisateur.getId())
                .nomUtilisateur(utilisateur.getNomUtilisateur())
                .email(utilisateur.getEmail())
                .dateCreation(utilisateur.getDateCreation())
                .roles(utilisateur.getRoles()
                        .stream()
                        .map(Role::getNom)
                        .collect(Collectors.toSet()))
                .build();
    }
}