package pe.edu.upn.servicedesk.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.upn.servicedesk.dto.*;
import pe.edu.upn.servicedesk.service.AuthService;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroUsuarioRequest request) {
        UsuarioResponse creado = authService.registrarUsuarioFinal(request);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.id())).body(creado);
    }

    @PostMapping("/cambiar-password")
    public UsuarioResponse cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request, Authentication auth) {
        return authService.cambiarPassword(auth.getName(), request);
    }

    @GetMapping("/me")
    public UsuarioResponse perfilActual(Authentication auth) {
        return UsuarioResponse.de(authService.buscarPorEmail(auth.getName()));
    }
}