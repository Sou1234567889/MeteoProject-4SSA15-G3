using Meteo.Notifications.Data;
using Meteo.Notifications.Dtos;
using Meteo.Notifications.Models;
using Microsoft.EntityFrameworkCore;

namespace Meteo.Notifications.Repositories;

public class NotificationRepository : INotificationRepository
{
    private readonly NotificationDbContext _context;

    public NotificationRepository(NotificationDbContext context)
    {
        _context = context;
    }

    public Task<Notification?> GetByIdAsync(int id, CancellationToken cancellationToken = default)
    {
        // Tracked query: the service may modify and save the entity.
        return _context.Notifications
            .Include(n => n.CanalNotification)
            .FirstOrDefaultAsync(n => n.Id == id, cancellationToken);
    }

    public async Task<(IReadOnlyList<Notification> Items, int TotalCount)> SearchAsync(
        int idUtilisateur,
        StatutNotification? statut,
        TypeCanal? type,
        int page,
        int pageSize,
        CancellationToken cancellationToken = default)
    {
        // Read-only query: no need to track entities that will only be serialized.
        var query = _context.Notifications
            .AsNoTracking()
            .Include(n => n.CanalNotification)
            .Where(n => n.IdUtilisateur == idUtilisateur);

        if (statut.HasValue)
        {
            query = query.Where(n => n.Statut == statut.Value);
        }

        if (type.HasValue)
        {
            query = query.Where(n => n.CanalNotification!.Type == type.Value);
        }

        var totalCount = await query.CountAsync(cancellationToken);

        var items = await query
            .OrderByDescending(n => n.Id)
            .Skip((page - 1) * pageSize)
            .Take(pageSize)
            .ToListAsync(cancellationToken);

        return (items, totalCount);
    }

    public async Task AddAsync(Notification notification, CancellationToken cancellationToken = default)
    {
        await _context.Notifications.AddAsync(notification, cancellationToken);
    }

    public void Remove(Notification notification)
    {
        _context.Notifications.Remove(notification);
    }

    public Task<bool> ExistsForCanalAsync(int canalNotificationId, CancellationToken cancellationToken = default)
    {
        return _context.Notifications.AnyAsync(n => n.CanalNotificationId == canalNotificationId, cancellationToken);
    }

    public Task SaveChangesAsync(CancellationToken cancellationToken = default)
    {
        return _context.SaveChangesAsync(cancellationToken);
    }

    public Task<bool> ExistsByEventIdAsync(Guid eventId, CancellationToken cancellationToken = default)
    {
        return _context.Notifications
            .AsNoTracking()
            .AnyAsync(n => n.EventId == eventId, cancellationToken);
    }
}