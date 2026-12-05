package pe.edu.upn.servicedesk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.servicedesk.entity.Rol;
import pe.edu.upn.servicedesk.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<Usuario> findAllByOrderByIdAsc();
    List<Usuario> findByRolInAndActivoTrueOrderByNombreAsc(List<Rol> roles);
}