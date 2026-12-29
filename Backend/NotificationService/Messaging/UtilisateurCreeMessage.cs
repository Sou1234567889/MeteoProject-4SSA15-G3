namespace Meteo.Notifications.Messaging;

public sealed record UtilisateurCreeMessage(
    string IdUtilisateur,
    string Action
);