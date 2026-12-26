package tn.esprit.abonnement.event;

public record UtilisateurEvent(
        String idUtilisateur,
        String action
) {
}