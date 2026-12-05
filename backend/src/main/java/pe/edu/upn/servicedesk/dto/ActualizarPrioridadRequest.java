package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.upn.servicedesk.entity.Prioridad;

public record ActualizarPrioridadRequest(
    @NotNull(message = "Debe seleccionar un nivel de prioridad")
    Prioridad prioridad,

    @Size(max = 500, message = "La observación no debe superar los 500 caracteres")
    String comentario
) {}