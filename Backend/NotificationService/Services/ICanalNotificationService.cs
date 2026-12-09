using Meteo.Notifications.Dtos.Canaux;

namespace Meteo.Notifications.Services;

public interface ICanalNotificationService
{
    Task<IReadOnlyList<CanalResponse>> GetAllAsync(CancellationToken cancellationToken = default);
    Task<CanalResponse> GetByIdAsync(int id, CancellationToken cancellationToken = default);
    Task<CanalResponse> CreateAsync(CreateCanalRequest request, CancellationToken cancellationToken = default);
    Task<CanalResponse> UpdateAsync(int id, UpdateCanalRequest request, CancellationToken cancellationToken = default);
    Task DeleteAsync(int id, CancellationToken cancellationToken = default);
}