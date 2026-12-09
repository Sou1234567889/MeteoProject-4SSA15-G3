using Meteo.Notifications.Dtos.Modeles;
using Meteo.Notifications.Services;
using Microsoft.AspNetCore.Mvc;

namespace Meteo.Notifications.Controllers;

/// <summary>CRUD for reusable notification templates.</summary>
[ApiController]
[Route("api/modeles")]
[Produces("application/json")]
public class ModelesController : ControllerBase
{
    private readonly IModeleNotificationService _modeleService;

    public ModelesController(IModeleNotificationService modeleService)
    {
        _modeleService = modeleService;
    }

    /// <summary>Lists every template.</summary>
    [HttpGet]
    [ProducesResponseType(typeof(IReadOnlyList<ModeleResponse>), StatusCodes.Status200OK)]
    public async Task<ActionResult<IReadOnlyList<ModeleResponse>>> GetAll(CancellationToken cancellationToken)
    {
        var modeles = await _modeleService.GetAllAsync(cancellationToken);
        return Ok(modeles);
    }

    /// <summary>Returns one template by its integer identifier.</summary>
    [HttpGet("{id:int}")]
    [ProducesResponseType(typeof(ModeleResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    public async Task<ActionResult<ModeleResponse>> GetById(int id, CancellationToken cancellationToken)
    {
        var modele = await _modeleService.GetByIdAsync(id, cancellationToken);
        return Ok(modele);
    }

    /// <summary>Creates a template. Names are unique.</summary>
    [HttpPost]
    [ProducesResponseType(typeof(ModeleResponse), StatusCodes.Status201Created)]
    [ProducesResponseType(typeof(ValidationProblemDetails), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<ActionResult<ModeleResponse>> Create(
        [FromBody] CreateModeleRequest request,
        CancellationToken cancellationToken)
    {
        var created = await _modeleService.CreateAsync(request, cancellationToken);
        return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
    }

    /// <summary>Replaces the name, subject, body and channel type of a template.</summary>
    [HttpPut("{id:int}")]
    [ProducesResponseType(typeof(ModeleResponse), StatusCodes.Status200OK)]
    [ProducesResponseType(typeof(ValidationProblemDetails), StatusCodes.Status400BadRequest)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status409Conflict)]
    public async Task<ActionResult<ModeleResponse>> Update(
        int id,
        [FromBody] UpdateModeleRequest request,
        CancellationToken cancellationToken)
    {
        var updated = await _modeleService.UpdateAsync(id, request, cancellationToken);
        return Ok(updated);
    }

    /// <summary>Deletes a template.</summary>
    [HttpDelete("{id:int}")]
    [ProducesResponseType(StatusCodes.Status204NoContent)]
    [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
    public async Task<IActionResult> Delete(int id, CancellationToken cancellationToken)
    {
        await _modeleService.DeleteAsync(id, cancellationToken);
        return NoContent();
    }
}