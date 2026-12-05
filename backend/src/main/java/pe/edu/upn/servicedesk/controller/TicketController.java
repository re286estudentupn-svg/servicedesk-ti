package pe.edu.upn.servicedesk.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.upn.servicedesk.dto.*;
import pe.edu.upn.servicedesk.entity.Categoria;
import pe.edu.upn.servicedesk.entity.EstadoTicket;
import pe.edu.upn.servicedesk.entity.Prioridad;
import pe.edu.upn.servicedesk.service.TicketService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<TicketResponse> listar(@RequestParam(required = false) String buscar,
                                       @RequestParam(required = false) Categoria categoria,
                                       @RequestParam(required = false) Prioridad prioridad,
                                       @RequestParam(required = false) EstadoTicket estado,
                                       @RequestParam(defaultValue = "false") boolean soloAsignados,
                                       @RequestParam(defaultValue = "false") boolean soloSinAsignar,
                                       Authentication auth) {
        return ticketService.listar(auth.getName(), buscar, categoria, prioridad, estado, soloAsignados, soloSinAsignar);
    }

    @GetMapping("/{id}")
    public TicketResponse detalle(@PathVariable Long id, Authentication auth) {
        return ticketService.obtenerDetalle(id, auth.getName());
    }

    @PostMapping
    public ResponseEntity<TicketResponse> crear(@Valid @RequestBody TicketRequest request, Authentication auth) {
        TicketResponse creado = ticketService.crear(request, auth.getName());
        return ResponseEntity.created(URI.create("/api/tickets/" + creado.id())).body(creado);
    }

    @PatchMapping("/{id}/tomar")
    @PreAuthorize("hasAnyRole('SOPORTE_TI', 'JEFE_TI')")
    public TicketResponse tomar(@PathVariable Long id, Authentication auth) {
        return ticketService.tomarTicket(id, auth.getName());
    }

    @PatchMapping("/{id}/prioridad")
    @PreAuthorize("hasAnyRole('SOPORTE_TI', 'JEFE_TI')")
    public TicketResponse actualizarPrioridad(@PathVariable Long id,
                                              @Valid @RequestBody ActualizarPrioridadRequest request,
                                              Authentication auth) {
        return ticketService.actualizarPrioridad(id, request, auth.getName());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('SOPORTE_TI', 'JEFE_TI')")
    public TicketResponse actualizarEstado(@PathVariable Long id,
                                           @Valid @RequestBody ActualizarEstadoRequest request,
                                           Authentication auth) {
        return ticketService.actualizarEstado(id, request, auth.getName());
    }

    @PatchMapping("/{id}/asignar")
    @PreAuthorize("hasRole('JEFE_TI')")
    public TicketResponse asignar(@PathVariable Long id,
                                  @Valid @RequestBody AsignarTicketRequest request,
                                  Authentication auth) {
        return ticketService.asignarTecnico(id, request, auth.getName());
    }

    @PostMapping("/{id}/bitacora")
    public TicketResponse agregarBitacora(@PathVariable Long id,
                                          @Valid @RequestBody BitacoraRequest request,
                                          Authentication auth) {
        return ticketService.agregarBitacora(id, request, auth.getName());
    }
}