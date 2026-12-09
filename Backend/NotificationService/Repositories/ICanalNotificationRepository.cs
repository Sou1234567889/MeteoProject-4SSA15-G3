using Meteo.Notifications.Dtos;
using Meteo.Notifications.Models;

namespace Meteo.Notifications.Repositories;

public interface ICanalNotificationRepository
{
    Task<IReadOnlyList<CanalNotification>> GetAllAsync(CancellationToken cancellationToken = default);
    Task<CanalNotification?> GetByIdAsync(int id, CancellationToken cancellationToken = default);
    Task<CanalNotification?> GetByTypeAsync(TypeCanal type, CancellationToken cancellationToken = default);
    Task<CanalNotification?> GetByNameAsync(string nom, CancellationToken cancellationToken = default);
    Task AddAsync(CanalNotification canal, CancellationToken cancellationToken = default);
    void Remove(CanalNotification canal);
    Task SaveChangesAsync(CancellationToken cancellationToken = default);
}