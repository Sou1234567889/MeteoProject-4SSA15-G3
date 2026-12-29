
package tn.esprit.abonnement.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import tn.esprit.abonnement.dto.AbonnementRequest;
import tn.esprit.abonnement.dto.AbonnementResponse;
import tn.esprit.abonnement.entity.AbonnementAlerte;
import tn.esprit.abonnement.entity.StatutAbonnement;
import tn.esprit.abonnement.exception.ConflictException;
import tn.esprit.abonnement.exception.ResourceNotFoundException;
import tn.esprit.abonnement.mapper.AbonnementMapper;
import tn.esprit.abonnement.repository.AbonnementRepository;
import tn.esprit.abonnement.event.AbonnementEvent;
import tn.esprit.abonnement.messaging.AbonnementProducer;

import java.util.List;

@Service
@Transactional
public class AbonnementService {

    private final AbonnementRepository abonnementRepository;
    private final ValidationService validationService;
    private final AbonnementProducer abonnementProducer;

    public AbonnementService(
            AbonnementRepository abonnementRepository,
            ValidationService validationService,
            AbonnementProducer abonnementProducer) {

        this.abonnementRepository = abonnementRepository;
        this.validationService = validationService;
        this.abonnementProducer = abonnementProducer;
    }

    @Transactional(readOnly = true)
    public List<AbonnementResponse> findAll() {

        return abonnementRepository.findAll()
                .stream()
                .map(AbonnementMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AbonnementResponse findById(Long id) {

        return AbonnementMapper.toResponse(
                getAbonnement(id)
        );
    }

    @Transactional(readOnly = true)
    public List<AbonnementResponse> findByUtilisateur(
            Long idUtilisateur) {

        return abonnementRepository
                .findByIdUtilisateur(idUtilisateur)
                .stream()
                .map(AbonnementMapper::toResponse)
                .toList();
    }

    public AbonnementResponse create(
            AbonnementRequest request) {

        // Communication synchrone avec UsersService
        validationService.verifierUtilisateur(
                request.idUtilisateur()
        );

        // Communication synchrone avec Localisation
        validationService.verifierVille(
                request.idVille()
        );

        // Verification des doublons
        if (abonnementRepository
                .existsByIdUtilisateurAndIdVilleAndCategorie(
                        request.idUtilisateur(),
                        request.idVille(),
                        request.categorie())) {

            throw new ConflictException(
                    "L'utilisateur " + request.idUtilisateur()
                            + " est deja abonne aux alertes "
                            + request.categorie()
                            + " de la ville " + request.idVille()
            );
        }

        // Enregistrement dans PostgreSQL
        AbonnementAlerte abonnement =
                AbonnementMapper.toEntity(request);

        AbonnementAlerte saved =
                abonnementRepository.save(abonnement);

        // Creation de l'evenement RabbitMQ
        AbonnementEvent event = new AbonnementEvent(
                saved.getId(),
                saved.getIdUtilisateur(),
                saved.getIdVille(),
                saved.getCategorie().name(),
                saved.getStatut().name(),
                saved.getDateCreation()
        );

        // Publication apres validation de la transaction
        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {

                                abonnementProducer
                                        .publierAbonnementCree(event);
                            }
                        }
                );

        return AbonnementMapper.toResponse(saved);
    }

    public AbonnementResponse updateStatut(
            Long id, StatutAbonnement statut) {

        AbonnementAlerte abonnement = getAbonnement(id);

        abonnement.setStatut(statut);

        return AbonnementMapper.toResponse(abonnement);
    }

    public void delete(Long id) {

        abonnementRepository.delete(
                getAbonnement(id)
        );
    }

    private AbonnementAlerte getAbonnement(Long id) {

        return abonnementRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Abonnement", id
                        )
                );
    }
}
