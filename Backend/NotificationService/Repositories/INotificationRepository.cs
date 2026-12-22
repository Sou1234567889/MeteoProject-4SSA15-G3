using Meteo.Notifications.Dtos;
using Meteo.Notifications.Models;

namespace Meteo.Notifications.Repositories;

public interface INotificationRepository
{
    Task<Notification?> GetByIdAsync(int id, CancellationToken cancellationToken = default);

    Task<(IReadOnlyList<Notification> Items, int TotalCount)> SearchAsync(
        int idUtilisateur,
        StatutNotification? statut,
        TypeCanal? type,
        int page,
        int pageSize,
        CancellationToken cancellationToken = default);

    Task AddAsync(Notification notification, CancellationToken cancellationToken = default);

    void Remove(Notification notification);

    Task<bool> ExistsForCanalAsync(int canalNotificationId, CancellationToken cancellationToken = default);

    Task SaveChangesAsync(CancellationToken cancellationToken = default);

    Task<bool> ExistsByEventIdAsync(Guid eventId, CancellationToken cancellationToken = default);
}