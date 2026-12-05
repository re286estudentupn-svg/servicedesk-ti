package pe.edu.upn.servicedesk.dto;

import pe.edu.upn.servicedesk.entity.BitacoraTicket;
import java.time.LocalDateTime;

public record BitacoraResponse(
    Long id,
    String accion,
    String comentario,
    String autorNombre,
    String autorRol,
    LocalDateTime fecha
) {
    public static BitacoraResponse de(BitacoraTicket b) {
        return new BitacoraResponse(
            b.getId(), b.getAccion(), b.getComentario(),
            b.getAutor().getNombre(), b.getAutor().getRol().getEtiqueta(), b.getFecha()
        );
    }
}