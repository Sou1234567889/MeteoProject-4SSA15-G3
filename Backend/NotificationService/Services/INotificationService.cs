using Meteo.Notifications.Dtos.Common;
using Meteo.Notifications.Dtos.Notifications;

namespace Meteo.Notifications.Services;

public interface INotificationService
{
    Task<PagedResponse<NotificationResponse>> GetAsync(NotificationQuery query, CancellationToken cancellationToken = default);
    Task<NotificationResponse> GetByIdAsync(int id, CancellationToken cancellationToken = default);
    Task<NotificationResponse> CreateAsync(CreateNotificationRequest request, CancellationToken cancellationToken = default);
    Task<NotificationResponse> UpdateAsync(int id, UpdateNotificationRequest request, CancellationToken cancellationToken = default);
    Task<NotificationResponse> SendAsync(int id, CancellationToken cancellationToken = default);
    Task<NotificationResponse> MarkAsReadAsync(int id, CancellationToken cancellationToken = default);
    Task DeleteAsync(int id, CancellationToken cancellationToken = default);
}