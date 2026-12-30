using Meteo.Notifications.Dtos.Canaux;
using Meteo.Notifications.Exceptions;
using Meteo.Notifications.Models;
using Meteo.Notifications.Repositories;

namespace Meteo.Notifications.Services;

public class CanalNotificationService : ICanalNotificationService
{
    private readonly ICanalNotificationRepository _canalRepository;
    private readonly INotificationRepository _notificationRepository;

    public CanalNotificationService(
        ICanalNotificationRepository canalRepository,
        INotificationRepository notificationRepository)
    {
        _canalRepository = canalRepository;
        _notificationRepository = notificationRepository;
    }

    public async Task<IReadOnlyList<CanalResponse>> GetAllAsync(CancellationToken cancellationToken = default)
    {
        var canaux = await _canalRepository.GetAllAsync(cancellationToken);
        return canaux.Select(ToResponse).ToList();
    }

    public async Task<CanalResponse> GetByIdAsync(int id, CancellationToken cancellationToken = default)
    {
        var canal = await GetEntityAsync(id, cancellationToken);
        return ToResponse(canal);
    }

    public async Task<CanalResponse> CreateAsync(CreateCanalRequest request, CancellationToken cancellationToken = default)
    {
        var sameType = await _canalRepository.GetByTypeAsync(request.Type, cancellationToken);
        if (sameType is not null)
        {
            throw new ConflictException(
                $"A channel of type '{request.Type}' already exists (id {sameType.Id}). Only one channel per type is allowed.");
        }

        var sameName = await _canalRepository.GetByNameAsync(request.Nom, cancellationToken);
        if (sameName is not null)
        {
            throw new ConflictException($"A channel named '{request.Nom}' already exists (id {sameName.Id}).");
        }

        var canal = new CanalNotification
        {
            Nom = request.Nom,
            Type = request.Type,
            Configuration = request.Configuration ?? string.Empty
        };

        await _canalRepository.AddAsync(canal, cancellationToken);
        await _canalRepository.SaveChangesAsync(cancellationToken);

        return ToResponse(canal);
    }

    public async Task<CanalResponse> UpdateAsync(int id, UpdateCanalRequest request, CancellationToken cancellationToken = default)
    {
        var canal = await GetEntityAsync(id, cancellationToken);

        var sameType = await _canalRepository.GetByTypeAsync(request.Type, cancellationToken);
        if (sameType is not null && sameType.Id != id)
        {
            throw new ConflictException(
                $"A channel of type '{request.Type}' already exists (id {sameType.Id}). Only one channel per type is allowed.");
        }

        var sameName = await _canalRepository.GetByNameAsync(request.Nom, cancellationToken);
        if (sameName is not null && sameName.Id != id)
        {
            throw new ConflictException($"A channel named '{request.Nom}' already exists (id {sameName.Id}).");
        }

        canal.Nom = request.Nom;
        canal.Type = request.Type;
        canal.Configuration = request.Configuration ?? string.Empty;

        await _canalRepository.SaveChangesAsync(cancellationToken);

        return ToResponse(canal);
    }

    public async Task DeleteAsync(int id, CancellationToken cancellationToken = default)
    {
        var canal = await GetEntityAsync(id, cancellationToken);

        if (await _notificationRepository.ExistsForCanalAsync(id, cancellationToken))
        {
            throw new ConflictException(
                $"Channel {id} is used by existing notifications and cannot be deleted.");
        }

        _canalRepository.Remove(canal);
        await _canalRepository.SaveChangesAsync(cancellationToken);
    }

    private async Task<CanalNotification> GetEntityAsync(int id, CancellationToken cancellationToken)
    {
        return await _canalRepository.GetByIdAsync(id, cancellationToken)
               ?? throw new NotFoundException("CanalNotification", id);
    }

    private static CanalResponse ToResponse(CanalNotification canal)
    {
        return new CanalResponse
        {
            Id = canal.Id,
            Nom = canal.Nom,
            Type = canal.Type,
            Configuration = canal.Configuration
        };
    }
}