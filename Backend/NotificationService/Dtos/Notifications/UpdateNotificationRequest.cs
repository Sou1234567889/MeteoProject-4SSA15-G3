using System.ComponentModel.DataAnnotations;

namespace Meteo.Notifications.Dtos.Notifications;

/// <summary>Payload for editing a notification that has not been sent yet.</summary>
public class UpdateNotificationRequest
{
    [Required(ErrorMessage = "Message is required.")]
    [StringLength(2000, MinimumLength = 1, ErrorMessage = "Message must contain between 1 and 2000 characters.")]
    public string Message { get; set; } = string.Empty;

    [Range(1, int.MaxValue, ErrorMessage = "CanalNotificationId must be a positive integer.")]
    public int CanalNotificationId { get; set; }
}