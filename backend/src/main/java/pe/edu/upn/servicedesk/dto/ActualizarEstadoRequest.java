package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.upn.servicedesk.entity.EstadoTicket;

public record ActualizarEstadoRequest(
    @NotNull(message = "El nuevo estado es obligatorio")
    EstadoTicket estado,

    @NotBlank(message = "Debe registrar un comentario técnico para la bitácora")
    @Size(min = 5, max = 500, message = "El comentario debe tener entre 5 y 500 caracteres")
    String comentario
) {}