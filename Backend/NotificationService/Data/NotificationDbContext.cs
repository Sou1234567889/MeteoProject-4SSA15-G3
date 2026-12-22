using Meteo.Notifications.Dtos;
using Meteo.Notifications.Models;
using Microsoft.EntityFrameworkCore;

namespace Meteo.Notifications.Data;

public class NotificationDbContext : DbContext
{
    public NotificationDbContext(DbContextOptions<NotificationDbContext> options)
        : base(options)
    {
    }

    public DbSet<Notification> Notifications => Set<Notification>();
    public DbSet<CanalNotification> CanauxNotification => Set<CanalNotification>();
    public DbSet<ModeleNotification> ModelesNotification => Set<ModeleNotification>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        base.OnModelCreating(modelBuilder);

        modelBuilder.Entity<CanalNotification>(entity =>
        {
            entity.ToTable("CanauxNotification");
            entity.HasKey(c => c.Id);
            entity.Property(c => c.Id).ValueGeneratedOnAdd();

            entity.Property(c => c.Nom)
                  .IsRequired()
                  .HasMaxLength(100);

            // Stored as text (EMAIL/SMS/PUSH) instead of its ordinal: readable in SQL and stable if the enum is reordered.
            entity.Property(c => c.Type)
                  .IsRequired()
                  .HasConversion<string>()
                  .HasMaxLength(20);

            entity.Property(c => c.Configuration)
                  .IsRequired()
                  .HasMaxLength(1000);

            entity.HasIndex(c => c.Nom).IsUnique();
            entity.HasIndex(c => c.Type).IsUnique(); // one configuration per channel type

            entity.HasData(
                new CanalNotification
                {
                    Id = 1,
                    Nom = "Email principal",
                    Type = TypeCanal.EMAIL,
                    Configuration = "{\"smtpHost\":\"smtp.gmail.com\",\"smtpPort\":587,\"from\":\"no-reply@meteoproject.tn\"}"
                },
                new CanalNotification
                {
                    Id = 2,
                    Nom = "SMS principal",
                    Type = TypeCanal.SMS,
                    Configuration = "{\"provider\":\"twilio\",\"from\":\"+21600000000\"}"
                },
                new CanalNotification
                {
                    Id = 3,
                    Nom = "Push principal",
                    Type = TypeCanal.PUSH,
                    Configuration = "{\"provider\":\"firebase\",\"topic\":\"meteo-alerts\"}"
                });
        });

        modelBuilder.Entity<Notification>(entity =>
        {
            entity.ToTable("Notifications");
            entity.HasKey(n => n.Id);
            entity.Property(n => n.Id).ValueGeneratedOnAdd();

            entity.Property(n => n.Message)
                  .IsRequired()
                  .HasMaxLength(2000);

            entity.Property(n => n.Statut)
                  .IsRequired()
                  .HasConversion<string>()
                  .HasMaxLength(20);

            // Nullable: a notification exists before it has been sent.
            entity.Property(n => n.DateEnvoi);

            // Frequent lookups: a user's notifications, and filtering by status.
            entity.HasIndex(n => n.IdUtilisateur);
            entity.HasIndex(n => n.Statut);

            // One notification per consumed event. Filtered so API-created rows (NULL) are not constrained.
            entity.Property(n => n.EventId);
            entity.HasIndex(n => n.EventId)
                  .IsUnique()
                  .HasFilter("[EventId] IS NOT NULL");

            // 1 CanalNotification -> many Notifications. Restrict: deleting a channel
            // must never silently delete the notification history.
            entity.HasOne(n => n.CanalNotification)
                  .WithMany(c => c.Notifications)
                  .HasForeignKey(n => n.CanalNotificationId)
                  .OnDelete(DeleteBehavior.Restrict);
        });

        modelBuilder.Entity<ModeleNotification>(entity =>
        {
            entity.ToTable("ModelesNotification");
            entity.HasKey(m => m.Id);
            entity.Property(m => m.Id).ValueGeneratedOnAdd();

            entity.Property(m => m.Nom).IsRequired().HasMaxLength(100);
            entity.Property(m => m.Sujet).IsRequired().HasMaxLength(200);
            entity.Property(m => m.Corps).IsRequired().HasMaxLength(4000);

            entity.Property(m => m.Canal)
                  .IsRequired()
                  .HasConversion<string>()
                  .HasMaxLength(20);

            entity.HasIndex(m => m.Nom).IsUnique();

            entity.HasData(new ModeleNotification
            {
                Id = 1,
                Nom = "Bienvenue",
                Sujet = "Bienvenue sur MeteoProject",
                Corps = "Bonjour, votre compte MeteoProject est actif. Vous recevrez vos alertes meteo sur ce canal.",
                Canal = TypeCanal.EMAIL
            });
        });
    }
}