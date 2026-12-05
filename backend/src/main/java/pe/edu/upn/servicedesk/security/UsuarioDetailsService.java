package pe.edu.upn.servicedesk.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pe.edu.upn.servicedesk.entity.Usuario;
import pe.edu.upn.servicedesk.repository.UsuarioRepository;

import java.util.List;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByEmailIgnoreCase(email)
            .filter(Usuario::isActivo)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));

        return new User(
            u.getEmail(),
            u.getPassword(),
            List.of(new SimpleGrantedAuthority("ROLE_" + u.getRol().name()))
        );
    }
}