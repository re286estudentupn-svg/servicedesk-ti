package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AsignarTicketRequest(
    @NotNull(message = "Debe seleccionar un especialista de soporte")
    Long tecnicoId,

    @Size(max = 500, message = "La observación no debe superar los 500 caracteres")
    String comentario
) {}