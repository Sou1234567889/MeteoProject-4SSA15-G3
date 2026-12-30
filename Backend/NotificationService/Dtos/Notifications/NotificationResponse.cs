using Meteo.Notifications.Models;

namespace Meteo.Notifications.Dtos.Notifications;

/// <summary>What the API returns for a notification (the channel name is included for convenience).</summary>
public class NotificationResponse
{
    public int Id { get; init; }
    public int IdUtilisateur { get; init; }
    public string Message { get; init; } = string.Empty;
    public TypeCanal Type { get; init; }
    public StatutNotification Statut { get; init; }
    public DateTime? DateEnvoi { get; init; }
    public int CanalNotificationId { get; init; }
    public string CanalNom { get; init; } = string.Empty;
}