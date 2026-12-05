package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroUsuarioRequest(
    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
    String nombre,

    @NotBlank(message = "El correo corporativo es obligatorio")
    @Email(message = "Ingrese un correo electrónico válido")
    String email,

    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,12}$",
        message = "La contraseña debe tener entre 6 y 12 caracteres, con al menos 1 mayúscula, 1 minúscula y 1 número"
    )
    String password,

    @NotBlank(message = "El área es obligatoria")
    @Size(min = 2, max = 60, message = "Seleccione un área válida")
    String area
) {}