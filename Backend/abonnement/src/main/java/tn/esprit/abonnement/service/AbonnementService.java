package tn.esprit.abonnement.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.abonnement.dto.AbonnementRequest;
import tn.esprit.abonnement.dto.AbonnementResponse;
import tn.esprit.abonnement.entity.AbonnementAlerte;
import tn.esprit.abonnement.entity.StatutAbonnement;
import tn.esprit.abonnement.exception.ConflictException;
import tn.esprit.abonnement.exception.ResourceNotFoundException;
import tn.esprit.abonnement.mapper.AbonnementMapper;
import tn.esprit.abonnement.repository.AbonnementRepository;

import java.util.List;

@Service
@Transactional
public class AbonnementService {

    private final AbonnementRepository abonnementRepository;

    public AbonnementService(AbonnementRepository abonnementRepository) {
        this.abonnementRepository = abonnementRepository;
    }

    @Transactional(readOnly = true)
    public List<AbonnementResponse> findAll() {
        return abonnementRepository.findAll().stream().map(AbonnementMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AbonnementResponse findById(Long id) {
        return AbonnementMapper.toResponse(getAbonnement(id));
    }

    @Transactional(readOnly = true)
    public List<AbonnementResponse> findByUtilisateur(Long idUtilisateur) {
        return abonnementRepository.findByIdUtilisateur(idUtilisateur).stream()
                .map(AbonnementMapper::toResponse).toList();
    }

    /** Un utilisateur ne peut s'abonner qu'une fois a la meme categorie pour la meme ville. */
    public AbonnementResponse create(AbonnementRequest request) {
        if (abonnementRepository.existsByIdUtilisateurAndIdVilleAndCategorie(
                request.idUtilisateur(), request.idVille(), request.categorie())) {
            throw new ConflictException("L'utilisateur " + request.idUtilisateur()
                    + " est deja abonne aux alertes " + request.categorie()
                    + " de la ville " + request.idVille());
        }
        return AbonnementMapper.toResponse(abonnementRepository.save(AbonnementMapper.toEntity(request)));
    }

    public AbonnementResponse updateStatut(Long id, StatutAbonnement statut) {
        AbonnementAlerte abonnement = getAbonnement(id);
        abonnement.setStatut(statut);
        return AbonnementMapper.toResponse(abonnement);
    }

    public void delete(Long id) {
        abonnementRepository.delete(getAbonnement(id));
    }

    private AbonnementAlerte getAbonnement(Long id) {
        return abonnementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Abonnement", id));
    }
}
