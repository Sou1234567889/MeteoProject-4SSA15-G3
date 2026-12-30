
package tn.esprit.UsersService.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.UsersService.dto.*;
import tn.esprit.UsersService.entities.*;
import tn.esprit.UsersService.enums.NomRole;
import tn.esprit.UsersService.repositories.*;
import tn.esprit.UsersService.services.IUtilisateurService;
import tn.esprit.UsersService.messaging.UtilisateurProducer;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.Collection;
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

    // RabbitMQ Producer
    private final UtilisateurProducer utilisateurProducer;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // ==========================================
    // SYNCHRONISATION KEYCLOAK / MYSQL
    // ==========================================

    @Override
    public UtilisateurResponse synchroniserUtilisateur(Jwt jwt) {

        String keycloakId = jwt.getSubject();

        String username =
                jwt.getClaimAsString("preferred_username");

        String email =
                jwt.getClaimAsString("email");

        if (keycloakId == null || keycloakId.isBlank()
                || username == null || username.isBlank()
                || email == null || email.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informations Keycloak incompletes");
        }

        Set<Role> roles = new HashSet<>();

        Map<String, Object> realmAccess =
                jwt.getClaimAsMap("realm_access");

        if (realmAccess != null
                && realmAccess.get("roles")
                instanceof Collection<?> keycloakRoles) {

            for (Object roleName : keycloakRoles) {

                if ("ADMIN".equals(roleName)) {

                    roles.add(findRole(NomRole.ADMIN));

                } else if ("USER".equals(roleName)) {

                    roles.add(findRole(NomRole.USER));
                }
            }
        }

        if (roles.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Aucun role autorise");
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByKeycloakId(keycloakId)
                .orElseGet(() -> Utilisateur.builder()
                        .keycloakId(keycloakId)
                        .dateCreation(new Date())
                        .build());

        // Verifier si nouveau compte
        boolean nouvelUtilisateur =
                utilisateur.getId() == null;

        // Verifier les conflits sans fusionner les comptes
        utilisateurRepository.findByEmail(email)
                .ifPresent(existing -> {

                    if (!keycloakId.equals(
                            existing.getKeycloakId())) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Email deja associe a un autre compte");
                    }
                });

        utilisateurRepository.findByNomUtilisateur(username)
                .ifPresent(existing -> {

                    if (!keycloakId.equals(
                            existing.getKeycloakId())) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Nom utilisateur deja utilise");
                    }
                });

        utilisateur.setNomUtilisateur(username);
        utilisateur.setEmail(email);

        // Keycloak gere le mot de passe
        utilisateur.setMotDePasse(null);

        // Keycloak est la source officielle des roles
        utilisateur.getRoles().clear();
        utilisateur.getRoles().addAll(roles);

        Utilisateur saved =
                utilisateurRepository.save(utilisateur);

        // RabbitMQ uniquement pour un nouveau compte
        if (nouvelUtilisateur) {

            publierCreationApresCommit(saved.getId());
        }

        return toResponse(saved);
    }

    // ==========================================
    // CREATE
    // ==========================================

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

        Role role = findRole(NomRole.USER);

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

        // Communication asynchrone RabbitMQ
        publierCreationApresCommit(saved.getId());

        return toResponse(saved);
    }

    // ==========================================
    // READ ALL
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<UtilisateurResponse> getAllUtilisateurs() {

        return utilisateurRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================
    // READ BY ID
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public UtilisateurResponse getUtilisateurById(Long id) {

        return toResponse(findUtilisateur(id));
    }

    // ==========================================
    // READ BY EMAIL
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public UtilisateurResponse getUtilisateurByEmail(
            String email) {

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable"));

        return toResponse(utilisateur);
    }

    // ==========================================
    // UPDATE
    // ==========================================

    @Override
    public UtilisateurResponse updateUtilisateur(
            Long id, UtilisateurRequest request) {

        Utilisateur utilisateur = findUtilisateur(id);

        verifierCompteLocal(utilisateur);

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

    // ==========================================
    // DELETE
    // ==========================================

    @Override
    public void deleteUtilisateur(Long id) {

        Utilisateur utilisateur = findUtilisateur(id);

        verifierCompteLocal(utilisateur);

        cleApiRepository.deleteAll(
                cleApiRepository.findByIdUtilisateur(id));

        utilisateur.getRoles().clear();

        utilisateurRepository.delete(utilisateur);

        // Communication asynchrone RabbitMQ
        publierSuppressionApresCommit(id);
    }

    // ==========================================
    // ATTRIBUER ROLE
    // ==========================================

    @Override
    public UtilisateurResponse attribuerRole(
            Long id, NomRole nomRole) {

        Utilisateur utilisateur = findUtilisateur(id);

        verifierCompteLocal(utilisateur);

        Role role = findRole(nomRole);

        utilisateur.getRoles().add(role);

        return toResponse(
                utilisateurRepository.save(utilisateur));
    }

    // ==========================================
    // COMMUNICATION SYNCHRONE
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public boolean existsUtilisateur(Long id) {

        return utilisateurRepository.existsById(id);
    }

    // ==========================================
    // COMMUNICATION ASYNCHRONE RABBITMQ
    // ==========================================

    private void publierCreationApresCommit(
            Long idUtilisateur) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {

                                utilisateurProducer
                                        .publierUtilisateurCree(
                                                idUtilisateur);
                            }
                        }
                );
    }

    private void publierSuppressionApresCommit(
            Long idUtilisateur) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {

                                utilisateurProducer
                                        .publierUtilisateurSupprime(
                                                idUtilisateur);
                            }
                        }
                );
    }

    // ==========================================
    // RECHERCHE INTERNE
    // ==========================================

    private Utilisateur findUtilisateur(Long id) {

        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable"));
    }

    private Role findRole(NomRole nomRole) {

        return roleRepository.findByNom(nomRole)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role non initialise : " + nomRole));
    }

    // Protection des comptes Keycloak
    private void verifierCompteLocal(
            Utilisateur utilisateur) {

        if (utilisateur.getKeycloakId() != null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce compte doit etre gere dans Keycloak");
        }
    }

    // ==========================================
    // HACHAGE DU MOT DE PASSE
    // ==========================================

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

    // ==========================================
    // ENTITY VERS DTO
    // ==========================================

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
