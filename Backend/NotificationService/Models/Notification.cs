using Meteo.Notifications.Dtos;

namespace Meteo.Notifications.Models;

/// <summary>A message addressed to one user and delivered through one channel.</summary>
public class Notification
{
    public int Id { get; set; }

    /// <summary>Identifier of the user in the Access/Auth microservice (no cross-service FK).</summary>
    public int IdUtilisateur { get; set; }

    public string Message { get; set; } = string.Empty;

    public StatutNotification Statut { get; set; } = StatutNotification.EN_ATTENTE;

    /// <summary>UTC timestamp set when the notification is sent; null while never sent.</summary>
    public DateTime? DateEnvoi { get; set; }

    public int CanalNotificationId { get; set; }

    public CanalNotification? CanalNotification { get; set; }

    /// <summary>Id of the RabbitMQ event that created this row; null for notifications created through the API.</summary>
    public Guid? EventId { get; set; }
}