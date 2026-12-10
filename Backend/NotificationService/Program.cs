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

// ---------------------------------------------------------------------------------------------
// 1. Database
// ---------------------------------------------------------------------------------------------
var connectionString = builder.Configuration.GetConnectionString("NotificationDb")
    ?? throw new InvalidOperationException(
        "Connection string 'NotificationDb' is missing from appsettings.json.");

builder.Services.AddDbContext<NotificationDbContext>(options =>
    options.UseSqlServer(connectionString));

// ---------------------------------------------------------------------------------------------
// 2. Repositories and services (scoped = one instance per HTTP request, sharing the DbContext)
// ---------------------------------------------------------------------------------------------
builder.Services.AddScoped<INotificationRepository, NotificationRepository>();
builder.Services.AddScoped<ICanalNotificationRepository, CanalNotificationRepository>();
builder.Services.AddScoped<IModeleNotificationRepository, ModeleNotificationRepository>();

builder.Services.AddScoped<INotificationService, NotificationService>();
builder.Services.AddScoped<ICanalNotificationService, CanalNotificationService>();
builder.Services.AddScoped<IModeleNotificationService, ModeleNotificationService>();


// ---------------------------------------------------------------------------------------------
// 2b. RabbitMQ consumer (asynchronous communication from Localisation)
// ---------------------------------------------------------------------------------------------
builder.Services.Configure<RabbitMqOptions>(builder.Configuration.GetSection(RabbitMqOptions.SectionName));
builder.Services.AddScoped<NotificationIngestionService>();
builder.Services.AddHostedService<VilleCreeeConsumer>();

// ---------------------------------------------------------------------------------------------
// 3. Controllers and JSON
// ---------------------------------------------------------------------------------------------
builder.Services.AddControllers()
    .AddJsonOptions(options =>
    {
        // Enums travel as "EMAIL", "ENVOYEE", ... instead of 0/1/2.
        options.JsonSerializerOptions.Converters.Add(new JsonStringEnumConverter());
    });

// ---------------------------------------------------------------------------------------------
// 4. Errors
// ---------------------------------------------------------------------------------------------
builder.Services.AddProblemDetails();
builder.Services.AddExceptionHandler<GlobalExceptionHandler>();

// ---------------------------------------------------------------------------------------------
// 5. Swagger / OpenAPI
// ---------------------------------------------------------------------------------------------
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen(options =>
{
    options.SwaggerDoc("v1", new OpenApiInfo
    {
        Title = "Notification Microservice API",
        Version = "v1",
        Description = "Notification microservice of MeteoProject (4SSA15-G3) — .NET 10 / SQL Server 2025 Express."
    });

    // XML comments written in controllers and DTOs become Swagger descriptions.
    var xmlFile = Path.Combine(AppContext.BaseDirectory, "NotificationService.xml");
    if (File.Exists(xmlFile))
    {
        options.IncludeXmlComments(xmlFile, includeControllerXmlComments: true);
    }
});

// ---------------------------------------------------------------------------------------------
// 6. CORS for the Angular front end
// ---------------------------------------------------------------------------------------------
var allowedOrigins = builder.Configuration
    .GetSection("Cors:AllowedOrigins")
    .Get<string[]>() ?? [];

builder.Services.AddCors(options =>
{
    options.AddPolicy("FrontendPolicy", policy =>
        policy.WithOrigins(allowedOrigins)
              .AllowAnyHeader()
              .AllowAnyMethod());
});

// ---------------------------------------------------------------------------------------------
// 7. Health checks
// ---------------------------------------------------------------------------------------------
builder.Services.AddHealthChecks()
    .AddCheck<DatabaseHealthCheck>("database");

// ---------------------------------------------------------------------------------------------
// 8. Eureka service discovery (Steeltoe 4)
// ---------------------------------------------------------------------------------------------
builder.Services.AddEurekaDiscoveryClient();

var app = builder.Build();

// ---------------------------------------------------------------------------------------------
// 9. Middleware pipeline — order is significant
// ---------------------------------------------------------------------------------------------
app.UseExceptionHandler();

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI(options =>
    {
        options.SwaggerEndpoint("/swagger/v1/swagger.json", "Notification API v1");
        options.RoutePrefix = "swagger";
    });
}

app.UseCors("FrontendPolicy");

app.MapControllers();
app.MapHealthChecks("/health");

app.Run();