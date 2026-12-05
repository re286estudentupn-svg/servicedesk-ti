package pe.edu.upn.servicedesk.dto;

public record LoginResponse(
    String token,
    String tipo,
    long expiraEnSegundos,
    UsuarioResponse usuario
) {}