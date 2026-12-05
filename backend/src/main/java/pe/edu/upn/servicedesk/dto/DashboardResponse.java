package pe.edu.upn.servicedesk.dto;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
    long totalTickets,
    long pendientes,
    long enAtencion,
    long resueltos,
    long criticosActivos,
    Map<String, Long> porCategoria,
    List<TicketResponse> recientes
) {}