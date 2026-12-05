package pe.edu.upn.servicedesk.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.servicedesk.dto.*;
import pe.edu.upn.servicedesk.entity.*;
import pe.edu.upn.servicedesk.exception.RecursoNoEncontradoException;
import pe.edu.upn.servicedesk.exception.ReglaNegocioException;
import pe.edu.upn.servicedesk.repository.TicketRepository;
import pe.edu.upn.servicedesk.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuthService authService;

    public TicketService(TicketRepository ticketRepository,
                         UsuarioRepository usuarioRepository,
                         AuthService authService) {
        this.ticketRepository = ticketRepository;
        this.usuarioRepository = usuarioRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listar(String emailUsuario, String buscar,
                                       Categoria categoria, Prioridad prioridad, EstadoTicket estado,
                                       boolean soloAsignados, boolean soloSinAsignar) {
        Usuario actual = authService.buscarPorEmail(emailUsuario);
        Long filtroCreadorId = (actual.getRol() == Rol.USUARIO_FINAL) ? actual.getId() : null;
        Long filtroTecnicoId = (soloAsignados && actual.getRol() != Rol.USUARIO_FINAL) ? actual.getId() : null;
        boolean filtroSinAsignar = soloSinAsignar && actual.getRol() != Rol.USUARIO_FINAL;
        String textoLimpio = (buscar != null && !buscar.isBlank()) ? buscar.trim() : null;

        return ticketRepository.buscar(filtroCreadorId, filtroTecnicoId, filtroSinAsignar,
                textoLimpio, categoria, prioridad, estado)
            .stream()
            .map(t -> TicketResponse.de(t, false))
            .toList();
    }

    @Transactional(readOnly = true)
    public TicketResponse obtenerDetalle(Long id, String emailUsuario) {
        Usuario actual = authService.buscarPorEmail(emailUsuario);
        Ticket ticket = buscarPorId(id);

        if (actual.getRol() == Rol.USUARIO_FINAL && !ticket.getCreador().getId().equals(actual.getId())) {
            throw new AccessDeniedException("No tiene permisos para visualizar tickets de otros usuarios");
        }
        return TicketResponse.de(ticket, true);
    }

    @Transactional
    public TicketResponse crear(TicketRequest req, String emailUsuario) {
        Usuario creador = authService.buscarPorEmail(emailUsuario);
        long siguienteNumero = 1021 + ticketRepository.maxId();

        Prioridad prioridadInicial = (creador.getRol() == Rol.USUARIO_FINAL || req.prioridad() == null)
            ? Prioridad.SIN_ASIGNAR
            : req.prioridad();

        Ticket ticket = new Ticket();
        ticket.setCodigo("TCK-" + siguienteNumero);
        ticket.setTitulo(req.titulo().trim());
        ticket.setCategoria(req.categoria());
        ticket.setPrioridad(prioridadInicial);
        ticket.setUbicacion(req.ubicacion().trim());
        ticket.setDescripcion(req.descripcion().trim());
        ticket.setEstado(EstadoTicket.PENDIENTE);
        ticket.setCreador(creador);
        ticket.setFechaCreacion(LocalDateTime.now());
        ticket.setFechaActualizacion(LocalDateTime.now());
        ticket.agregarBitacora(new BitacoraTicket(creador, "Registro inicial", "Incidencia creada por el usuario."));

        Ticket guardado = ticketRepository.save(ticket);
        return TicketResponse.de(guardado, true);
    }

    @Transactional
    public TicketResponse tomarTicket(Long id, String emailUsuario) {
        Usuario especialista = authService.buscarPorEmail(emailUsuario);
        Ticket ticket = buscarPorId(id);

        if (ticket.getEstado() == EstadoTicket.RESUELTO) {
            throw new ReglaNegocioException("No se puede tomar un ticket que ya fue resuelto");
        }
        if (ticket.getTecnicoAsignado() != null) {
            throw new ReglaNegocioException("Este ticket ya fue tomado por " + ticket.getTecnicoAsignado().getNombre());
        }

        ticket.setTecnicoAsignado(especialista);
        if (ticket.getEstado() == EstadoTicket.PENDIENTE) {
            ticket.setEstado(EstadoTicket.ASIGNADO);
        }
        ticket.setFechaActualizacion(LocalDateTime.now());
        ticket.agregarBitacora(new BitacoraTicket(
            especialista,
            "Ticket tomado",
            "El especialista " + especialista.getNombre() + " asumió la atención del ticket."
        ));

        return TicketResponse.de(ticketRepository.save(ticket), true);
    }

    @Transactional
    public TicketResponse actualizarPrioridad(Long id, ActualizarPrioridadRequest req, String emailUsuario) {
        Usuario especialista = authService.buscarPorEmail(emailUsuario);
        Ticket ticket = buscarPorId(id);

        if (req.prioridad() == Prioridad.SIN_ASIGNAR) {
            throw new ReglaNegocioException("Seleccione un nivel de prioridad válido (Baja, Media, Alta o Crítica)");
        }
        if (ticket.getPrioridad() == req.prioridad()) {
            throw new ReglaNegocioException("El ticket ya tiene prioridad " + req.prioridad().getEtiqueta());
        }

        Prioridad anterior = ticket.getPrioridad();
        ticket.setPrioridad(req.prioridad());
        ticket.setFechaActualizacion(LocalDateTime.now());

        String detalle = (req.comentario() != null && !req.comentario().isBlank())
            ? req.comentario().trim()
            : "Prioridad clasificada tras evaluación técnica inicial.";

        ticket.agregarBitacora(new BitacoraTicket(
            especialista,
            "Prioridad: " + anterior.getEtiqueta() + " -> " + req.prioridad().getEtiqueta(),
            detalle
        ));

        return TicketResponse.de(ticketRepository.save(ticket), true);
    }

    @Transactional
    public TicketResponse actualizarEstado(Long id, ActualizarEstadoRequest req, String emailUsuario) {
        Usuario especialista = authService.buscarPorEmail(emailUsuario);
        Ticket ticket = buscarPorId(id);

        if (ticket.getEstado() == req.estado()) {
            throw new ReglaNegocioException("El ticket ya se encuentra en estado " + req.estado().getEtiqueta());
        }
        if (ticket.getEstado() == EstadoTicket.RESUELTO && req.estado() == EstadoTicket.PENDIENTE) {
            throw new ReglaNegocioException("Un ticket resuelto no puede volver a Pendiente; reábralo en estado En Progreso");
        }

        EstadoTicket anterior = ticket.getEstado();
        ticket.setEstado(req.estado());
        if (ticket.getTecnicoAsignado() == null) {
            ticket.setTecnicoAsignado(especialista);
        }
        ticket.setFechaActualizacion(LocalDateTime.now());
        ticket.agregarBitacora(new BitacoraTicket(
            especialista,
            "Cambio de estado: " + anterior.getEtiqueta() + " -> " + req.estado().getEtiqueta(),
            req.comentario().trim()
        ));

        return TicketResponse.de(ticketRepository.save(ticket), true);
    }

    @Transactional
    public TicketResponse asignarTecnico(Long id, AsignarTicketRequest req, String emailUsuario) {
        Usuario jefe = authService.buscarPorEmail(emailUsuario);
        Ticket ticket = buscarPorId(id);

        if (ticket.getEstado() == EstadoTicket.RESUELTO) {
            throw new ReglaNegocioException("No se puede reasignar un ticket que ya fue resuelto");
        }

        Usuario tecnico = usuarioRepository.findById(req.tecnicoId())
            .filter(Usuario::isActivo)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el especialista con id " + req.tecnicoId()));

        if (tecnico.getRol() == Rol.USUARIO_FINAL) {
            throw new ReglaNegocioException("Solo se pueden asignar tickets a usuarios con rol Soporte TI o Jefe de TI");
        }

        ticket.setTecnicoAsignado(tecnico);
        if (ticket.getEstado() == EstadoTicket.PENDIENTE) {
            ticket.setEstado(EstadoTicket.ASIGNADO);
        }
        ticket.setFechaActualizacion(LocalDateTime.now());

        String detalle = (req.comentario() != null && !req.comentario().isBlank())
            ? req.comentario().trim()
            : "Ticket asignado al especialista " + tecnico.getNombre() + ".";

        ticket.agregarBitacora(new BitacoraTicket(jefe, "Asignación de especialista", detalle));
        return TicketResponse.de(ticketRepository.save(ticket), true);
    }

    @Transactional
    public TicketResponse agregarBitacora(Long id, BitacoraRequest req, String emailUsuario) {
        Usuario autor = authService.buscarPorEmail(emailUsuario);
        Ticket ticket = buscarPorId(id);

        if (autor.getRol() == Rol.USUARIO_FINAL) {
            if (!ticket.getCreador().getId().equals(autor.getId())) {
                throw new AccessDeniedException("Solo puede agregar comentarios en sus propios tickets");
            }
            if (ticket.getEstado() == EstadoTicket.RESUELTO) {
                throw new ReglaNegocioException("No se pueden agregar comentarios en un ticket ya resuelto");
            }
        }

        String tipoAccion = (autor.getRol() == Rol.USUARIO_FINAL)
            ? "Comentario del usuario"
            : "Anotación técnica";

        ticket.setFechaActualizacion(LocalDateTime.now());
        ticket.agregarBitacora(new BitacoraTicket(autor, tipoAccion, req.comentario().trim()));
        return TicketResponse.de(ticketRepository.save(ticket), true);
    }

    private Ticket buscarPorId(Long id) {
        return ticketRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el ticket con id " + id));
    }
}