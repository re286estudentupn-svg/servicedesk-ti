package pe.edu.upn.servicedesk.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upn.servicedesk.dto.DashboardResponse;
import pe.edu.upn.servicedesk.entity.Categoria;
import pe.edu.upn.servicedesk.entity.EstadoTicket;
import pe.edu.upn.servicedesk.entity.Prioridad;
import pe.edu.upn.servicedesk.service.DashboardService;

import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class GeneralController {

    private final DashboardService dashboardService;

    public GeneralController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(Authentication auth) {
        return dashboardService.obtenerMetricas(auth.getName());
    }

    @GetMapping("/catalogos")
    public Map<String, Object> catalogos() {
        return Map.of(
            "categorias", Arrays.stream(Categoria.values())
                .map(c -> Map.of("valor", c.name(), "etiqueta", c.getEtiqueta())).toList(),
            "prioridades", Arrays.stream(Prioridad.values())
                .map(p -> Map.of("valor", p.name(), "etiqueta", p.getEtiqueta())).toList(),
            "estados", Arrays.stream(EstadoTicket.values())
                .map(e -> Map.of("valor", e.name(), "etiqueta", e.getEtiqueta())).toList()
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servicio", "ServiceDesk-TI API");
    }
}