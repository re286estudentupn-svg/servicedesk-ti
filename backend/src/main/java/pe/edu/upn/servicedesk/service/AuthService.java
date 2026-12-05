package pe.edu.upn.servicedesk.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.servicedesk.dto.*;
import pe.edu.upn.servicedesk.entity.Rol;
import pe.edu.upn.servicedesk.entity.Usuario;
import pe.edu.upn.servicedesk.exception.RecursoNoEncontradoException;
import pe.edu.upn.servicedesk.exception.ReglaNegocioException;
import pe.edu.upn.servicedesk.repository.UsuarioRepository;
import pe.edu.upn.servicedesk.security.JwtService;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern PASSWORD_SEGURA = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,12}$");

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       UsuarioRepository usuarioRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email().trim(), request.password())
        );
        Usuario usuario = buscarPorEmail(request.email().trim());
        String token = jwtService.generarToken(usuario);
        return new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds(), UsuarioResponse.de(usuario));
    }

    @Transactional
    public UsuarioResponse registrarUsuarioFinal(RegistroUsuarioRequest req) {
        String emailLimpio = req.email().trim().toLowerCase();
        if (!emailLimpio.endsWith("@empresa.pe")) {
            throw new ReglaNegocioException("Solo se permiten correos corporativos con dominio @empresa.pe");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(emailLimpio)) {
            throw new ReglaNegocioException("Ya existe una cuenta registrada con el correo " + emailLimpio);
        }
        Usuario nuevo = new Usuario(
            req.nombre().trim(),
            emailLimpio,
            passwordEncoder.encode(req.password()),
            Rol.USUARIO_FINAL,
            req.area().trim()
        );
        return UsuarioResponse.de(usuarioRepository.save(nuevo));
    }

    @Transactional
    public UsuarioResponse crearUsuarioPorAdmin(CrearUsuarioRequest req) {
        String emailLimpio = req.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailLimpio)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + emailLimpio);
        }

        if (!req.debeCambiarPassword() && !PASSWORD_SEGURA.matcher(req.password()).matches()) {
            throw new ReglaNegocioException(
                "Si no exige cambio en el primer inicio de sesión, la contraseña debe tener entre 6 y 12 caracteres, con al menos 1 mayúscula, 1 minúscula y 1 número"
            );
        }

        Usuario nuevo = new Usuario(
            req.nombre().trim(),
            emailLimpio,
            passwordEncoder.encode(req.password()),
            req.rol(),
            req.area().trim()
        );
        nuevo.setDebeCambiarPassword(req.debeCambiarPassword());
        return UsuarioResponse.de(usuarioRepository.save(nuevo));
    }

    @Transactional
    public UsuarioResponse actualizarUsuario(Long id, ActualizarUsuarioRequest req, String emailAdmin) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
        if (usuario.getEmail().equalsIgnoreCase(emailAdmin) && req.rol() != Rol.JEFE_TI) {
            throw new ReglaNegocioException("No puede quitarse a sí mismo el rol de Jefe de TI");
        }
        usuario.setNombre(req.nombre().trim());
        usuario.setRol(req.rol());
        usuario.setArea(req.area().trim());
        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse cambiarPassword(String email, CambiarPasswordRequest req) {
        Usuario usuario = buscarPorEmail(email);

        if (!passwordEncoder.matches(req.passwordActual(), usuario.getPassword())) {
            throw new ReglaNegocioException("La contraseña actual ingresada es incorrecta");
        }
        if (passwordEncoder.matches(req.nuevaPassword(), usuario.getPassword())) {
            throw new ReglaNegocioException("La nueva contraseña debe ser diferente a la contraseña temporal o actual");
        }

        usuario.setPassword(passwordEncoder.encode(req.nuevaPassword()));
        usuario.setDebeCambiarPassword(false);
        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodosUsuarios() {
        return usuarioRepository.findAllByOrderByIdAsc().stream()
            .map(UsuarioResponse::de)
            .toList();
    }

    @Transactional
    public UsuarioResponse cambiarEstadoUsuario(Long id, String emailAdmin) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
        if (usuario.getEmail().equalsIgnoreCase(emailAdmin)) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta de Jefe de TI");
        }
        usuario.setActivo(!usuario.isActivo());
        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con correo " + email));
    }

    public List<UsuarioResponse> listarEspecialistasSoporte() {
        return usuarioRepository.findByRolInAndActivoTrueOrderByNombreAsc(List.of(Rol.SOPORTE_TI, Rol.JEFE_TI))
            .stream()
            .map(UsuarioResponse::de)
            .toList();
    }
}