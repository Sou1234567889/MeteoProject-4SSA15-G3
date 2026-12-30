using Meteo.Notifications.Data;
using Meteo.Notifications.Dtos;
using Meteo.Notifications.Models;
using Microsoft.EntityFrameworkCore;

namespace Meteo.Notifications.Repositories;

public class CanalNotificationRepository : ICanalNotificationRepository
{
    private readonly NotificationDbContext _context;

    public CanalNotificationRepository(NotificationDbContext context)
    {
        _context = context;
    }

    public async Task<IReadOnlyList<CanalNotification>> GetAllAsync(CancellationToken cancellationToken = default)
    {
        return await _context.CanauxNotification
            .AsNoTracking()
            .OrderBy(c => c.Nom)
            .ToListAsync(cancellationToken);
    }

    public Task<CanalNotification?> GetByIdAsync(int id, CancellationToken cancellationToken = default)
    {
        return _context.CanauxNotification.FirstOrDefaultAsync(c => c.Id == id, cancellationToken);
    }

    public Task<CanalNotification?> GetByTypeAsync(TypeCanal type, CancellationToken cancellationToken = default)
    {
        return _context.CanauxNotification
            .AsNoTracking()
            .FirstOrDefaultAsync(c => c.Type == type, cancellationToken);
    }

    public Task<CanalNotification?> GetByNameAsync(string nom, CancellationToken cancellationToken = default)
    {
        return _context.CanauxNotification
            .AsNoTracking()
            .FirstOrDefaultAsync(c => c.Nom == nom, cancellationToken);
    }

    public async Task AddAsync(CanalNotification canal, CancellationToken cancellationToken = default)
    {
        await _context.CanauxNotification.AddAsync(canal, cancellationToken);
    }

    public void Remove(CanalNotification canal)
    {
        _context.CanauxNotification.Remove(canal);
    }

    public Task SaveChangesAsync(CancellationToken cancellationToken = default)
    {
        return _context.SaveChangesAsync(cancellationToken);
    }
}