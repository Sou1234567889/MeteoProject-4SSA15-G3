using Meteo.Notifications.Dtos.Modeles;

namespace Meteo.Notifications.Services;

public interface IModeleNotificationService
{
    Task<IReadOnlyList<ModeleResponse>> GetAllAsync(CancellationToken cancellationToken = default);
    Task<ModeleResponse> GetByIdAsync(int id, CancellationToken cancellationToken = default);
    Task<ModeleResponse> CreateAsync(CreateModeleRequest request, CancellationToken cancellationToken = default);
    Task<ModeleResponse> UpdateAsync(int id, UpdateModeleRequest request, CancellationToken cancellationToken = default);
    Task DeleteAsync(int id, CancellationToken cancellationToken = default);
}