package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambiarPasswordRequest(
    @NotBlank(message = "La contraseña actual es obligatoria")
    String passwordActual,

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,12}$",
        message = "La nueva contraseña debe tener entre 6 y 12 caracteres, con al menos 1 mayúscula, 1 minúscula y 1 número"
    )
    String nuevaPassword
) {}