
namespace Meteo.Notifications.Messaging;

public sealed record AbonnementCreeMessage(
    long IdAbonnement,
    long IdUtilisateur,
    long IdVille,
    string Categorie,
    string Statut,
    DateTime DateCreation
);
