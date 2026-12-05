package pe.edu.upn.servicedesk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.upn.servicedesk.entity.*;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT COALESCE(MAX(t.id), 0) FROM Ticket t")
    Long maxId();

    @Query("""
        SELECT DISTINCT t FROM Ticket t
        LEFT JOIN FETCH t.creador
        LEFT JOIN FETCH t.tecnicoAsignado
        WHERE (:creadorId IS NULL OR t.creador.id = :creadorId)
          AND (:tecnicoId IS NULL OR t.tecnicoAsignado.id = :tecnicoId)
          AND (:soloSinAsignar = false OR t.tecnicoAsignado IS NULL)
          AND (:texto IS NULL OR LOWER(t.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
                              OR LOWER(t.codigo) LIKE LOWER(CONCAT('%', :texto, '%'))
                              OR LOWER(t.ubicacion) LIKE LOWER(CONCAT('%', :texto, '%')))
          AND (:categoria IS NULL OR t.categoria = :categoria)
          AND (:prioridad IS NULL OR t.prioridad = :prioridad)
          AND (:estado IS NULL OR t.estado = :estado)
        ORDER BY t.fechaCreacion DESC
        """)
    List<Ticket> buscar(@Param("creadorId") Long creadorId,
                        @Param("tecnicoId") Long tecnicoId,
                        @Param("soloSinAsignar") boolean soloSinAsignar,
                        @Param("texto") String texto,
                        @Param("categoria") Categoria categoria,
                        @Param("prioridad") Prioridad prioridad,
                        @Param("estado") EstadoTicket estado);

    long countByEstado(EstadoTicket estado);
    long countByPrioridadAndEstadoNot(Prioridad prioridad, EstadoTicket estado);
    long countByCategoria(Categoria categoria);

    long countByCreadorId(Long creadorId);
    long countByCreadorIdAndEstado(Long creadorId, EstadoTicket estado);
    long countByCreadorIdAndPrioridadAndEstadoNot(Long creadorId, Prioridad prioridad, EstadoTicket estado);
}