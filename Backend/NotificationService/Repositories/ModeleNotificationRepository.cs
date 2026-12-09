using Meteo.Notifications.Data;
using Meteo.Notifications.Models;
using Microsoft.EntityFrameworkCore;

namespace Meteo.Notifications.Repositories;

public class ModeleNotificationRepository : IModeleNotificationRepository
{
    private readonly NotificationDbContext _context;

    public ModeleNotificationRepository(NotificationDbContext context)
    {
        _context = context;
    }

    public async Task<IReadOnlyList<ModeleNotification>> GetAllAsync(CancellationToken cancellationToken = default)
    {
        return await _context.ModelesNotification
            .AsNoTracking()
            .OrderBy(m => m.Nom)
            .ToListAsync(cancellationToken);
    }

    public Task<ModeleNotification?> GetByIdAsync(int id, CancellationToken cancellationToken = default)
    {
        return _context.ModelesNotification.FirstOrDefaultAsync(m => m.Id == id, cancellationToken);
    }

    public Task<ModeleNotification?> GetByNameAsync(string nom, CancellationToken cancellationToken = default)
    {
        return _context.ModelesNotification
            .AsNoTracking()
            .FirstOrDefaultAsync(m => m.Nom == nom, cancellationToken);
    }

    public async Task AddAsync(ModeleNotification modele, CancellationToken cancellationToken = default)
    {
        await _context.ModelesNotification.AddAsync(modele, cancellationToken);
    }

    public void Remove(ModeleNotification modele)
    {
        _context.ModelesNotification.Remove(modele);
    }

    public Task SaveChangesAsync(CancellationToken cancellationToken = default)
    {
        return _context.SaveChangesAsync(cancellationToken);
    }
}