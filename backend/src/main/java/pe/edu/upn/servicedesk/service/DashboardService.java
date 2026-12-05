package pe.edu.upn.servicedesk.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.servicedesk.dto.DashboardResponse;
import pe.edu.upn.servicedesk.dto.TicketResponse;
import pe.edu.upn.servicedesk.entity.*;
import pe.edu.upn.servicedesk.repository.TicketRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final TicketRepository ticketRepository;
    private final AuthService authService;

    public DashboardService(TicketRepository ticketRepository, AuthService authService) {
        this.ticketRepository = ticketRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse obtenerMetricas(String emailUsuario) {
        Usuario actual = authService.buscarPorEmail(emailUsuario);
        boolean esUsuarioFinal = actual.getRol() == Rol.USUARIO_FINAL;

        long total = esUsuarioFinal ? ticketRepository.countByCreadorId(actual.getId()) : ticketRepository.count();
        long pendientes = esUsuarioFinal
            ? ticketRepository.countByCreadorIdAndEstado(actual.getId(), EstadoTicket.PENDIENTE)
            : ticketRepository.countByEstado(EstadoTicket.PENDIENTE);
        long asignados = esUsuarioFinal
            ? ticketRepository.countByCreadorIdAndEstado(actual.getId(), EstadoTicket.ASIGNADO)
            : ticketRepository.countByEstado(EstadoTicket.ASIGNADO);
        long enProgreso = esUsuarioFinal
            ? ticketRepository.countByCreadorIdAndEstado(actual.getId(), EstadoTicket.EN_PROGRESO)
            : ticketRepository.countByEstado(EstadoTicket.EN_PROGRESO);
        long resueltos = esUsuarioFinal
            ? ticketRepository.countByCreadorIdAndEstado(actual.getId(), EstadoTicket.RESUELTO)
            : ticketRepository.countByEstado(EstadoTicket.RESUELTO);
        long criticos = esUsuarioFinal
            ? ticketRepository.countByCreadorIdAndPrioridadAndEstadoNot(actual.getId(), Prioridad.CRITICA, EstadoTicket.RESUELTO)
            : ticketRepository.countByPrioridadAndEstadoNot(Prioridad.CRITICA, EstadoTicket.RESUELTO);

        Map<String, Long> porCategoria = new LinkedHashMap<>();
        for (Categoria cat : Categoria.values()) {
            porCategoria.put(cat.getEtiqueta(), ticketRepository.countByCategoria(cat));
        }

        Long filtroCreador = esUsuarioFinal ? actual.getId() : null;
        List<TicketResponse> recientes = ticketRepository.buscar(filtroCreador, null, false, null, null, null, null)
            .stream()
            .limit(5)
            .map(t -> TicketResponse.de(t, false))
            .toList();

        return new DashboardResponse(total, pendientes, asignados + enProgreso, resueltos, criticos, porCategoria, recientes);
    }
}