package pe.edu.upn.servicedesk.dto;

import pe.edu.upn.servicedesk.entity.Rol;
import pe.edu.upn.servicedesk.entity.Usuario;

public record UsuarioResponse(
    Long id,
    String nombre,
    String email,
    Rol rol,
    String rolEtiqueta,
    String area,
    boolean activo,
    boolean debeCambiarPassword
) {
    public static UsuarioResponse de(Usuario u) {
        if (u == null) return null;
        return new UsuarioResponse(
            u.getId(), u.getNombre(), u.getEmail(),
            u.getRol(), u.getRol().getEtiqueta(), u.getArea(),
            u.isActivo(), u.isDebeCambiarPassword()
        );
    }
}