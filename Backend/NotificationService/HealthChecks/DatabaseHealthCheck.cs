using Meteo.Notifications.Data;
using Microsoft.Extensions.Diagnostics.HealthChecks;

namespace Meteo.Notifications.HealthChecks;

/// <summary>Reports healthy only when the SQL Server database is reachable.</summary>
public class DatabaseHealthCheck : IHealthCheck
{
    private readonly NotificationDbContext _context;

    public DatabaseHealthCheck(NotificationDbContext context)
    {
        _context = context;
    }

    public async Task<HealthCheckResult> CheckHealthAsync(
        HealthCheckContext context,
        CancellationToken cancellationToken = default)
    {
        try
        {
            var canConnect = await _context.Database.CanConnectAsync(cancellationToken);

            return canConnect
                ? HealthCheckResult.Healthy("NotificationDb is reachable.")
                : HealthCheckResult.Unhealthy("NotificationDb is not reachable.");
        }
        catch (Exception exception)
        {
            return HealthCheckResult.Unhealthy("NotificationDb connection failed.", exception);
        }
    }
}