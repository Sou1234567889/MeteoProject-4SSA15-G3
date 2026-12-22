using Meteo.Notifications.Models;

namespace Meteo.Notifications.Repositories;

public interface IModeleNotificationRepository
{
    Task<IReadOnlyList<ModeleNotification>> GetAllAsync(CancellationToken cancellationToken = default);
    Task<ModeleNotification?> GetByIdAsync(int id, CancellationToken cancellationToken = default);
    Task<ModeleNotification?> GetByNameAsync(string nom, CancellationToken cancellationToken = default);
    Task AddAsync(ModeleNotification modele, CancellationToken cancellationToken = default);
    void Remove(ModeleNotification modele);
    Task SaveChangesAsync(CancellationToken cancellationToken = default);
}