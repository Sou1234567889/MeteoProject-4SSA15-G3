using Meteo.Notifications.Dtos.Canaux;
using Meteo.Notifications.Services;
using Microsoft.AspNetCore.Mvc;

namespace Meteo.Notifications.Controllers;

/// <summary>CRUD for notification channel configurations.</summary>
[ApiController]
[Route("api/canaux")]
[Produces("application/json")]
public class CanauxController : ControllerBase
{
    private readonly ICanalNotificationService _canalService;

    public CanauxController(ICanalNotificationService canalService)
    {
        _canalService = canalService;
    }

    /// <summary>Lists every configured channel.</summary>
    [HttpGet]
    [ProducesResponseType(typeof(IReadOnlyList<CanalResponse>), StatusCodes.Status200OK)]
    public async Task<ActionResult<IReadOnlyList<CanalResponse>>> GetAll(CancellationToken cancellationToken)
    {
        var canaux = await _canalService.GetAllAsync(cancellationToken);
        return Ok(canaux);
    }

    /// <summary>Returns one channel by its integer identifier.</summary>
    [HttpGet("{id:int}")]
    [ProducesResponseType(typeof(CanalResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    public async Task<ActionResult<CanalResponse>> GetById(int id, CancellationToken cancellationToken)
    {
        var canal = await _canalService.GetByIdAsync(id, cancellationToken);
        return Ok(canal);
    }

    /// <summary>Creates a channel. Only one channel per type (EMAIL, SMS, PUSH) is allowed.</summary>
    [HttpPost]
    [ProducesResponseType(typeof(CanalResponse), StatusCodes.Status201Created)]
    [ProducesResponseType(typeof(ValidationProblemDetails), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<ActionResult<CanalResponse>> Create(
        [FromBody] CreateCanalRequest request,
        CancellationToken cancellationToken)
    {
        var created = await _canalService.CreateAsync(request, cancellationToken);
        return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
    }

    /// <summary>Replaces the name, type and configuration of a channel.</summary>
    [HttpPut("{id:int}")]
    [ProducesResponseType(typeof(CanalResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ValidationProblemDetails), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<ActionResult<CanalResponse>> Update(
        int id,
        [FromBody] UpdateCanalRequest request,
        CancellationToken cancellationToken)
    {
        var updated = await _canalService.UpdateAsync(id, request, cancellationToken);
        return Ok(updated);
    }

    /// <summary>Deletes a channel that is not referenced by any notification.</summary>
    [HttpDelete("{id:int}")]
    [ProducesResponseType(StatusCodes.Status204NoContent)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<IActionResult> Delete(int id, CancellationToken cancellationToken)
    {
        await _canalService.DeleteAsync(id, cancellationToken);
        return NoContent();
    }
}