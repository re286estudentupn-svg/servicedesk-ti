package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BitacoraRequest(
    @NotBlank(message = "La anotación técnica es obligatoria")
    @Size(min = 5, max = 500, message = "La anotación debe tener entre 5 y 500 caracteres")
    String comentario
) {}