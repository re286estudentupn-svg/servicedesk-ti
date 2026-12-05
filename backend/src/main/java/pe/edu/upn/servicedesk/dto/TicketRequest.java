package pe.edu.upn.servicedesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.upn.servicedesk.entity.Categoria;
import pe.edu.upn.servicedesk.entity.Prioridad;

public record TicketRequest(
    @NotBlank(message = "El título de la incidencia es obligatorio")
    @Size(min = 5, max = 120, message = "El título debe tener entre 5 y 120 caracteres")
    String titulo,

    @NotNull(message = "La categoría del servicio es obligatoria")
    Categoria categoria,

    Prioridad prioridad,

    @NotBlank(message = "La ubicación o equipo afectado es obligatorio")
    @Size(min = 3, max = 100, message = "La ubicación debe tener entre 3 y 100 caracteres")
    String ubicacion,

    @NotBlank(message = "La descripción detallada es obligatoria")
    @Size(min = 10, max = 1500, message = "La descripción debe tener al menos 10 caracteres")
    String descripcion
) {}