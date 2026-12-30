package tn.esprit.abonnement.mapper;

import tn.esprit.abonnement.dto.AbonnementRequest;
import tn.esprit.abonnement.dto.AbonnementResponse;
import tn.esprit.abonnement.entity.AbonnementAlerte;

/** Conversion entre l'entite et les DTO. */
public final class AbonnementMapper {

    private AbonnementMapper() {
    }

    public static AbonnementAlerte toEntity(AbonnementRequest request) {
        return new AbonnementAlerte(request.idUtilisateur(), request.idVille(), request.categorie());
    }

    public static AbonnementResponse toResponse(AbonnementAlerte a) {
        return new AbonnementResponse(a.getId(), a.getIdUtilisateur(), a.getIdVille(),
                a.getCategorie(), a.getStatut(), a.getDateCreation());
    }
}
