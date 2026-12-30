using Meteo.Notifications.Dtos;
using Meteo.Notifications.Dtos.Common;
using Meteo.Notifications.Dtos.Notifications;
using Meteo.Notifications.Exceptions;
using Meteo.Notifications.Models;
using Meteo.Notifications.Repositories;

namespace Meteo.Notifications.Services;

public class NotificationService : INotificationService
{
    private readonly INotificationRepository _notificationRepository;
    private readonly ICanalNotificationRepository _canalRepository;
    private readonly ILogger<NotificationService> _logger;

    public NotificationService(
        INotificationRepository notificationRepository,
        ICanalNotificationRepository canalRepository,
        ILogger<NotificationService> logger)
    {
        _notificationRepository = notificationRepository;
        _canalRepository = canalRepository;
        _logger = logger;
    }

    public async Task<PagedResponse<NotificationResponse>> GetAsync(
        NotificationQuery query,
        CancellationToken cancellationToken = default)
    {
        var (items, totalCount) = await _notificationRepository.SearchAsync(
            query.IdUtilisateur,
            query.Statut,
            query.Type,
            query.Page,
            query.PageSize,
            cancellationToken);

        return new PagedResponse<NotificationResponse>
        {
            Items = items.Select(ToResponse).ToList(),
            Page = query.Page,
            PageSize = query.PageSize,
            TotalCount = totalCount
        };
    }

    public async Task<NotificationResponse> GetByIdAsync(int id, CancellationToken cancellationToken = default)
    {
        var notification = await GetEntityAsync(id, cancellationToken);
        return ToResponse(notification);
    }

    public async Task<NotificationResponse> CreateAsync(
        CreateNotificationRequest request,
        CancellationToken cancellationToken = default)
    {
        var canal = await _canalRepository.GetByIdAsync(request.CanalNotificationId, cancellationToken)
                    ?? throw new NotFoundException("CanalNotification", request.CanalNotificationId);

        var notification = new Notification
        {
            IdUtilisateur = request.IdUtilisateur,
            Message = request.Message,
            CanalNotificationId = canal.Id,
            CanalNotification = canal,
            Statut = StatutNotification.EN_ATTENTE,
            DateEnvoi = null
        };

        await _notificationRepository.AddAsync(notification, cancellationToken);
        await _notificationRepository.SaveChangesAsync(cancellationToken);

        _logger.LogInformation(
            "Notification {NotificationId} created for user {IdUtilisateur} on channel {CanalId} ({Type}).",
            notification.Id, notification.IdUtilisateur, notification.CanalNotificationId, canal.Type);

        return ToResponse(notification);
    }

    public async Task<NotificationResponse> UpdateAsync(
        int id,
        UpdateNotificationRequest request,
        CancellationToken cancellationToken = default)
    {
        var notification = await GetEntityAsync(id, cancellationToken);

        if (notification.Statut is StatutNotification.ENVOYEE or StatutNotification.LUE)
        {
            throw new ConflictException(
                $"Notification {id} is '{notification.Statut}' and can no longer be modified.");
        }

        var canal = await _canalRepository.GetByIdAsync(request.CanalNotificationId, cancellationToken)
                    ?? throw new NotFoundException("CanalNotification", request.CanalNotificationId);

        notification.Message = request.Message;
        notification.CanalNotificationId = canal.Id;
        notification.CanalNotification = canal;

        await _notificationRepository.SaveChangesAsync(cancellationToken);

        return ToResponse(notification);
    }

    public async Task<NotificationResponse> SendAsync(int id, CancellationToken cancellationToken = default)
    {
        var notification = await GetEntityAsync(id, cancellationToken);

        if (notification.Statut is StatutNotification.ENVOYEE or StatutNotification.LUE)
        {
            throw new ConflictException(
                $"Notification {id} has already been sent (status '{notification.Statut}').");
        }

        // ---------------------------------------------------------------------------------
        // DELIVERY SEAM. The diagram defines no provider. This is where a real SMTP / SMS /
        // push adapter would be called. For now the attempt is logged and considered
        // successful; a provider exception would set Statut = ECHOUEE before rethrowing.
        // ---------------------------------------------------------------------------------
        _logger.LogInformation(
            "Dispatching notification {NotificationId} via channel {CanalId} ({Type}).",
            notification.Id, notification.CanalNotificationId, notification.CanalNotification!.Type);

        notification.Statut = StatutNotification.ENVOYEE;
        notification.DateEnvoi = DateTime.UtcNow;

        await _notificationRepository.SaveChangesAsync(cancellationToken);

        return ToResponse(notification);
    }

    public async Task<NotificationResponse> MarkAsReadAsync(int id, CancellationToken cancellationToken = default)
    {
        var notification = await GetEntityAsync(id, cancellationToken);

        if (notification.Statut == StatutNotification.LUE)
        {
            throw new ConflictException($"Notification {id} has already been read.");
        }

        if (notification.Statut != StatutNotification.ENVOYEE)
        {
            throw new ConflictException(
                $"Only a sent notification can be marked as read (current status: '{notification.Statut}').");
        }

        notification.Statut = StatutNotification.LUE;
        await _notificationRepository.SaveChangesAsync(cancellationToken);

        return ToResponse(notification);
    }

    public async Task DeleteAsync(int id, CancellationToken cancellationToken = default)
    {
        var notification = await GetEntityAsync(id, cancellationToken);

        if (notification.Statut is StatutNotification.ENVOYEE or StatutNotification.LUE)
        {
            throw new ConflictException(
                $"Notification {id} is '{notification.Statut}' and is kept as history; it cannot be deleted.");
        }

        _notificationRepository.Remove(notification);
        await _notificationRepository.SaveChangesAsync(cancellationToken);
    }

    private async Task<Notification> GetEntityAsync(int id, CancellationToken cancellationToken)
    {
        return await _notificationRepository.GetByIdAsync(id, cancellationToken)
               ?? throw new NotFoundException("Notification", id);
    }

    private static NotificationResponse ToResponse(Notification notification)
    {
        return new NotificationResponse
        {
            Id = notification.Id,
            IdUtilisateur = notification.IdUtilisateur,
            Message = notification.Message,
            // Derived from the channel: never stored twice.
            Type = notification.CanalNotification!.Type,
            Statut = notification.Statut,
            DateEnvoi = notification.DateEnvoi,
            CanalNotificationId = notification.CanalNotificationId,
            CanalNom = notification.CanalNotification?.Nom ?? string.Empty
        };
    }
}