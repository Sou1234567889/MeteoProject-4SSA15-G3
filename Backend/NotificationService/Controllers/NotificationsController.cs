using Meteo.Notifications.Dtos.Common;
using Meteo.Notifications.Dtos.Notifications;
using Meteo.Notifications.Services;
using Microsoft.AspNetCore.Mvc;

namespace Meteo.Notifications.Controllers;

/// <summary>Notification lifecycle: create, list, edit, send, read, delete.</summary>
[ApiController]
[Route("api/notifications")]
[Produces("application/json")]
public class NotificationsController : ControllerBase
{
    private readonly INotificationService _notificationService;

    public NotificationsController(INotificationService notificationService)
    {
        _notificationService = notificationService;
    }

    /// <summary>Returns a page of a user's notifications, optionally filtered by status and channel type.</summary>
    [HttpGet]
    [ProducesResponseType(typeof(PagedResponse<NotificationResponse>), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ValidationProblemDetails), StatusCodes.Status400BadRequest)]
    public async Task<ActionResult<PagedResponse<NotificationResponse>>> GetAll(
        [FromQuery] NotificationQuery query,
        CancellationToken cancellationToken)
    {
        var result = await _notificationService.GetAsync(query, cancellationToken);
        return Ok(result);
    }

    /// <summary>Returns one notification by its integer identifier.</summary>
    [HttpGet("{id:int}")]
    [ProducesResponseType(typeof(NotificationResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    public async Task<ActionResult<NotificationResponse>> GetById(int id, CancellationToken cancellationToken)
    {
        var notification = await _notificationService.GetByIdAsync(id, cancellationToken);
        return Ok(notification);
    }

    /// <summary>Creates a notification in EN_ATTENTE status. The channel determines the notification type.</summary>
    [HttpPost]
    [ProducesResponseType(typeof(NotificationResponse), StatusCodes.Status201Created)]
    [ProducesResponseType(typeof(ValidationProblemDetails), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    public async Task<ActionResult<NotificationResponse>> Create(
        [FromBody] CreateNotificationRequest request,
        CancellationToken cancellationToken)
    {
        var created = await _notificationService.CreateAsync(request, cancellationToken);
        return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
    }

    /// <summary>Edits the message or channel of a notification that has not been sent successfully.</summary>
    [HttpPut("{id:int}")]
    [ProducesResponseType(typeof(NotificationResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ValidationProblemDetails), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<ActionResult<NotificationResponse>> Update(
        int id,
        [FromBody] UpdateNotificationRequest request,
        CancellationToken cancellationToken)
    {
        var updated = await _notificationService.UpdateAsync(id, request, cancellationToken);
        return Ok(updated);
    }

    /// <summary>Dispatches the notification and records the UTC send date.</summary>
    [HttpPost("{id:int}/envoyer")]
    [ProducesResponseType(typeof(NotificationResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<ActionResult<NotificationResponse>> Send(int id, CancellationToken cancellationToken)
    {
        var sent = await _notificationService.SendAsync(id, cancellationToken);
        return Ok(sent);
    }

    /// <summary>Marks a sent notification as read.</summary>
    [HttpPost("{id:int}/lire")]
    [ProducesResponseType(typeof(NotificationResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<ActionResult<NotificationResponse>> MarkAsRead(int id, CancellationToken cancellationToken)
    {
        var notification = await _notificationService.MarkAsReadAsync(id, cancellationToken);
        return Ok(notification);
    }

    /// <summary>Deletes a notification that has not been sent successfully.</summary>
    [HttpDelete("{id:int}")]
    [ProducesResponseType(StatusCodes.Status204NoContent)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<IActionResult> Delete(int id, CancellationToken cancellationToken)
    {
        await _notificationService.DeleteAsync(id, cancellationToken);
        return NoContent();
    }
}