package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.upn.servicedesk.entity.Rol;

public record ActualizarUsuarioRequest(
    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
    String nombre,

    @NotNull(message = "El rol es obligatorio")
    Rol rol,

    @NotBlank(message = "El área es obligatoria")
    @Size(min = 2, max = 60, message = "Seleccione un área válida")
    String area
) {}