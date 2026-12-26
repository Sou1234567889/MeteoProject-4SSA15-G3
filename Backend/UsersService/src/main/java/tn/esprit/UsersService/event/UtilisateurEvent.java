package tn.esprit.UsersService.event;

public record UtilisateurEvent(
        String idUtilisateur,
        String action
) {
}
