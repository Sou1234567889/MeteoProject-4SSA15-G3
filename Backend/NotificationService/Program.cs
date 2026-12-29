
using Meteo.Notifications.Data;
using Meteo.Notifications.HealthChecks;
using Meteo.Notifications.Messaging;
using Meteo.Notifications.Middleware;
using Meteo.Notifications.Repositories;
using Meteo.Notifications.Services;
using Microsoft.EntityFrameworkCore;
using Microsoft.OpenApi;
using Steeltoe.Discovery.Eureka;
using System.Text.Json.Serialization;

var builder = WebApplication.CreateBuilder(args);

// =====================================================
// 1. SQL SERVER
// =====================================================

var connectionString = builder.Configuration
    .GetConnectionString("NotificationDb")

    ?? throw new InvalidOperationException(
        "Connection string NotificationDb is missing."
    );

builder.Services.AddDbContext<NotificationDbContext>(
    options => options.UseSqlServer(connectionString)
);

// =====================================================
// 2. REPOSITORIES
// =====================================================

builder.Services.AddScoped<
    INotificationRepository,
    NotificationRepository>();

builder.Services.AddScoped<
    ICanalNotificationRepository,
    CanalNotificationRepository>();

builder.Services.AddScoped<
    IModeleNotificationRepository,
    ModeleNotificationRepository>();

// =====================================================
// 3. SERVICES
// =====================================================

builder.Services.AddScoped<
    INotificationService,
    NotificationService>();

builder.Services.AddScoped<
    ICanalNotificationService,
    CanalNotificationService>();

builder.Services.AddScoped<
    IModeleNotificationService,
    ModeleNotificationService>();

builder.Services.AddScoped<
    NotificationIngestionService>();

// =====================================================
// 4. COMMUNICATION SYNCHRONE : HTTP CLIENT
// =====================================================

builder.Services.AddHttpClient(
    "MeteoGateway",
    client =>
    {
        client.Timeout = TimeSpan.FromSeconds(10);
    }
);

// =====================================================
// 5. COMMUNICATION ASYNCHRONE : RABBITMQ
// =====================================================

builder.Services.Configure<RabbitMqOptions>(
    builder.Configuration.GetSection(
        RabbitMqOptions.SectionName
    )
);

// Localisation
builder.Services.AddHostedService<
    VilleCreeeConsumer>();

// Abonnement
builder.Services.AddHostedService<
    AbonnementCreeConsumer>();

// Users
builder.Services.AddHostedService<
    UtilisateurCreeConsumer>();

// Alertes
builder.Services.AddHostedService<
    AlerteCreeeConsumer>();

// =====================================================
// 6. CONTROLLERS ET JSON
// =====================================================

builder.Services.AddControllers()
    .AddJsonOptions(options =>
    {
        options.JsonSerializerOptions.Converters.Add(
            new JsonStringEnumConverter()
        );
    });

// =====================================================
// 7. GESTION DES ERREURS
// =====================================================

builder.Services.AddProblemDetails();

builder.Services.AddExceptionHandler<
    GlobalExceptionHandler>();

// =====================================================
// 8. SWAGGER
// =====================================================

builder.Services.AddEndpointsApiExplorer();

builder.Services.AddSwaggerGen(options =>
{
    options.SwaggerDoc("v1", new OpenApiInfo
    {
        Title = "Notification Microservice API",

        Version = "v1",

        Description =
            "Notification microservice of MeteoProject " +
            "(4SSA15-G3) — .NET 10 / SQL Server 2025 Express."
    });

    var xmlFile = Path.Combine(
        AppContext.BaseDirectory,
        "NotificationService.xml"
    );

    if (File.Exists(xmlFile))
    {
        options.IncludeXmlComments(
            xmlFile,
            includeControllerXmlComments: true
        );
    }
});

// =====================================================
// 9. CORS ANGULAR
// =====================================================

var allowedOrigins = builder.Configuration
    .GetSection("Cors:AllowedOrigins")
    .Get<string[]>() ?? [];

builder.Services.AddCors(options =>
{
    options.AddPolicy("FrontendPolicy", policy =>
    {
        policy.WithOrigins(allowedOrigins)
              .AllowAnyHeader()
              .AllowAnyMethod();
    });
});

// =====================================================
// 10. HEALTH CHECKS
// =====================================================

builder.Services.AddHealthChecks()
    .AddCheck<DatabaseHealthCheck>("database");

// =====================================================
// 11. EUREKA
// =====================================================

builder.Services.AddEurekaDiscoveryClient();

// =====================================================
// 12. APPLICATION
// =====================================================

var app = builder.Build();

app.UseExceptionHandler();

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();

    app.UseSwaggerUI(options =>
    {
        options.SwaggerEndpoint(
            "/swagger/v1/swagger.json",
            "Notification API v1"
        );

        options.RoutePrefix = "swagger";
    });
}

app.UseCors("FrontendPolicy");

app.MapControllers();

app.MapHealthChecks("/health");

app.Run();
