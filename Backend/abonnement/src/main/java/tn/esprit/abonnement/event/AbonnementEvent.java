package tn.esprit.abonnement.event;

import java.time.LocalDateTime;

public record AbonnementEvent(
        Long idAbonnement,
        Long idUtilisateur,
        Long idVille,
        String categorie,
        String statut,
        LocalDateTime dateCreation
) {
}