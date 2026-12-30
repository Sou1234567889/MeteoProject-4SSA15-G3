using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

#pragma warning disable CA1814 // Prefer jagged arrays over multidimensional

namespace Meteo.Notifications.Migrations
{
    /// <inheritdoc />
    public partial class InitialCreate : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.CreateTable(
                name: "CanauxNotification",
                columns: table => new
                {
                    Id = table.Column<int>(type: "int", nullable: false)
                        .Annotation("SqlServer:Identity", "1, 1"),
                    Nom = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                    Type = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                    Configuration = table.Column<string>(type: "nvarchar(1000)", maxLength: 1000, nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_CanauxNotification", x => x.Id);
                });

            migrationBuilder.CreateTable(
                name: "ModelesNotification",
                columns: table => new
                {
                    Id = table.Column<int>(type: "int", nullable: false)
                        .Annotation("SqlServer:Identity", "1, 1"),
                    Nom = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: false),
                    Sujet = table.Column<string>(type: "nvarchar(200)", maxLength: 200, nullable: false),
                    Corps = table.Column<string>(type: "nvarchar(4000)", maxLength: 4000, nullable: false),
                    Canal = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_ModelesNotification", x => x.Id);
                });

            migrationBuilder.CreateTable(
                name: "Notifications",
                columns: table => new
                {
                    Id = table.Column<int>(type: "int", nullable: false)
                        .Annotation("SqlServer:Identity", "1, 1"),
                    IdUtilisateur = table.Column<int>(type: "int", nullable: false),
                    Message = table.Column<string>(type: "nvarchar(2000)", maxLength: 2000, nullable: false),
                    Statut = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: false),
                    DateEnvoi = table.Column<DateTime>(type: "datetime2", nullable: true),
                    CanalNotificationId = table.Column<int>(type: "int", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_Notifications", x => x.Id);
                    table.ForeignKey(
                        name: "FK_Notifications_CanauxNotification_CanalNotificationId",
                        column: x => x.CanalNotificationId,
                        principalTable: "CanauxNotification",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Restrict);
                });

            migrationBuilder.InsertData(
                table: "CanauxNotification",
                columns: new[] { "Id", "Configuration", "Nom", "Type" },
                values: new object[,]
                {
                    { 1, "{\"smtpHost\":\"smtp.gmail.com\",\"smtpPort\":587,\"from\":\"no-reply@meteoproject.tn\"}", "Email principal", "EMAIL" },
                    { 2, "{\"provider\":\"twilio\",\"from\":\"+21600000000\"}", "SMS principal", "SMS" },
                    { 3, "{\"provider\":\"firebase\",\"topic\":\"meteo-alerts\"}", "Push principal", "PUSH" }
                });

            migrationBuilder.InsertData(
                table: "ModelesNotification",
                columns: new[] { "Id", "Canal", "Corps", "Nom", "Sujet" },
                values: new object[] { 1, "EMAIL", "Bonjour, votre compte MeteoProject est actif. Vous recevrez vos alertes meteo sur ce canal.", "Bienvenue", "Bienvenue sur MeteoProject" });

            migrationBuilder.CreateIndex(
                name: "IX_CanauxNotification_Nom",
                table: "CanauxNotification",
                column: "Nom",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_CanauxNotification_Type",
                table: "CanauxNotification",
                column: "Type",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_ModelesNotification_Nom",
                table: "ModelesNotification",
                column: "Nom",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_Notifications_CanalNotificationId",
                table: "Notifications",
                column: "CanalNotificationId");

            migrationBuilder.CreateIndex(
                name: "IX_Notifications_IdUtilisateur",
                table: "Notifications",
                column: "IdUtilisateur");

            migrationBuilder.CreateIndex(
                name: "IX_Notifications_Statut",
                table: "Notifications",
                column: "Statut");
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropTable(
                name: "ModelesNotification");

            migrationBuilder.DropTable(
                name: "Notifications");

            migrationBuilder.DropTable(
                name: "CanauxNotification");
        }
    }
}
