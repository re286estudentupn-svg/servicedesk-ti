package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "El correo corporativo es obligatorio")
    @Email(message = "Ingrese un correo electrónico válido")
    String email,

    @NotBlank(message = "La contraseña es obligatoria")
    String password
) {}