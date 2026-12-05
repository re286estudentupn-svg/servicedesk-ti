package pe.edu.upn.servicedesk.dto;

import pe.edu.upn.servicedesk.entity.Categoria;
import pe.edu.upn.servicedesk.entity.EstadoTicket;
import pe.edu.upn.servicedesk.entity.Prioridad;
import pe.edu.upn.servicedesk.entity.Ticket;

import java.time.LocalDateTime;
import java.util.List;

public record TicketResponse(
    Long id,
    String codigo,
    String titulo,
    Categoria categoria,
    String categoriaEtiqueta,
    Prioridad prioridad,
    String prioridadEtiqueta,
    String ubicacion,
    String descripcion,
    EstadoTicket estado,
    String estadoEtiqueta,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaActualizacion,
    UsuarioResponse creador,
    UsuarioResponse tecnicoAsignado,
    List<BitacoraResponse> bitacoras
) {
    public static TicketResponse de(Ticket t, boolean incluirBitacora) {
        List<BitacoraResponse> historial = incluirBitacora
            ? t.getBitacoras().stream().map(BitacoraResponse::de).toList()
            : List.of();
        return new TicketResponse(
            t.getId(), t.getCodigo(), t.getTitulo(),
            t.getCategoria(), t.getCategoria().getEtiqueta(),
            t.getPrioridad(), t.getPrioridad().getEtiqueta(),
            t.getUbicacion(), t.getDescripcion(),
            t.getEstado(), t.getEstado().getEtiqueta(),
            t.getFechaCreacion(), t.getFechaActualizacion(),
            UsuarioResponse.de(t.getCreador()),
            UsuarioResponse.de(t.getTecnicoAsignado()),
            historial
        );
    }
}