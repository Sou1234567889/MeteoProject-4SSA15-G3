namespace Meteo.Notifications.Messaging;

public sealed record AlerteCreeeMessage(
    long IdAlerte,
    long IdVille,
    long IdTypeAlerte,
    string Message,
    string Severite,
    DateTime DateCreation
);