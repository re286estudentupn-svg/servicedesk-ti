package pe.edu.upn.servicedesk.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.upn.servicedesk.dto.ActualizarUsuarioRequest;
import pe.edu.upn.servicedesk.dto.CrearUsuarioRequest;
import pe.edu.upn.servicedesk.dto.UsuarioResponse;
import pe.edu.upn.servicedesk.service.AuthService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final AuthService authService;

    public UsuarioController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    @PreAuthorize("hasRole('JEFE_TI')")
    public List<UsuarioResponse> listarTodos() {
        return authService.listarTodosUsuarios();
    }

    @PostMapping
    @PreAuthorize("hasRole('JEFE_TI')")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody CrearUsuarioRequest request) {
        UsuarioResponse creado = authService.crearUsuarioPorAdmin(request);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('JEFE_TI')")
    public UsuarioResponse actualizar(@PathVariable Long id,
                                      @Valid @RequestBody ActualizarUsuarioRequest request,
                                      Authentication auth) {
        return authService.actualizarUsuario(id, request, auth.getName());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('JEFE_TI')")
    public UsuarioResponse alternarEstado(@PathVariable Long id, Authentication auth) {
        return authService.cambiarEstadoUsuario(id, auth.getName());
    }

    @GetMapping("/soporte")
    @PreAuthorize("hasAnyRole('SOPORTE_TI', 'JEFE_TI')")
    public List<UsuarioResponse> especialistasSoporte() {
        return authService.listarEspecialistasSoporte();
    }
}