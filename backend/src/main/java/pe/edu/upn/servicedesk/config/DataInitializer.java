package pe.edu.upn.servicedesk.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.upn.servicedesk.entity.*;
import pe.edu.upn.servicedesk.repository.TicketRepository;
import pe.edu.upn.servicedesk.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           TicketRepository ticketRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.ticketRepository = ticketRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) return;

        Usuario jefe = new Usuario("Ing. Renzo Palomino", "admin@empresa.pe",
            passwordEncoder.encode("admin123"), Rol.JEFE_TI, "TI / Sistemas");
        Usuario soporte1 = new Usuario("Diego Paredes", "soporte1@empresa.pe",
            passwordEncoder.encode("soporte123"), Rol.SOPORTE_TI, "TI / Sistemas");
        Usuario soporte2 = new Usuario("Valeria Salazar", "soporte2@empresa.pe",
            passwordEncoder.encode("soporte123"), Rol.SOPORTE_TI, "Desarrollo / TI");
        Usuario colaborador = new Usuario("Jorge Huamán", "usuario@empresa.pe",
            passwordEncoder.encode("usuario123"), Rol.USUARIO_FINAL, "Contabilidad");

        usuarioRepository.saveAll(List.of(jefe, soporte1, soporte2, colaborador));

        Ticket t1 = new Ticket();
        t1.setCodigo("TCK-1021");
        t1.setTitulo("Falla de autenticación en punto de acceso Wi-Fi Aruba (Piso 2)");
        t1.setCategoria(Categoria.RED_WIFI);
        t1.setPrioridad(Prioridad.ALTA);
        t1.setUbicacion("AP-PISO2-COMERCIAL");
        t1.setDescripcion("Los equipos portátiles del área comercial pierden conexión cada 10 minutos al conectarse al SSID corporativo.");
        t1.setEstado(EstadoTicket.EN_PROGRESO);
        t1.setCreador(colaborador);
        t1.setTecnicoAsignado(soporte1);
        t1.setFechaCreacion(LocalDateTime.now().minusHours(5));
        t1.setFechaActualizacion(LocalDateTime.now().minusHours(2));
        t1.agregarBitacora(new BitacoraTicket(colaborador, "Registro inicial", "Incidencia reportada desde estación comercial."));
        t1.agregarBitacora(new BitacoraTicket(soporte1, "Diagnóstico técnico", "Se revisa controladora Aruba y se detecta saturación en canal 5 GHz."));

        Ticket t2 = new Ticket();
        t2.setCodigo("TCK-1022");
        t2.setTitulo("Bloqueo de usuario en módulo de facturación ERP Odoo");
        t2.setCategoria(Categoria.ERP_ODOO);
        t2.setPrioridad(Prioridad.CRITICA);
        t2.setUbicacion("Estación CONTAB-04 / Odoo Producción");
        t2.setDescripcion("Al emitir comprobantes electrónicos aparece error de sesión bloqueada y no permite validar facturas.");
        t2.setEstado(EstadoTicket.ASIGNADO);
        t2.setCreador(colaborador);
        t2.setTecnicoAsignado(soporte2);
        t2.setFechaCreacion(LocalDateTime.now().minusHours(3));
        t2.setFechaActualizacion(LocalDateTime.now().minusHours(1));
        t2.agregarBitacora(new BitacoraTicket(colaborador, "Registro inicial", "Bloqueo presentado durante cierre de facturación."));
        t2.agregarBitacora(new BitacoraTicket(jefe, "Asignación de ticket", "Asignado a Valeria Salazar por prioridad crítica en ERP Odoo."));

        Ticket t3 = new Ticket();
        t3.setCodigo("TCK-1023");
        t3.setTitulo("Verificación de tarea programada: Backup SQL nocturno");
        t3.setCategoria(Categoria.BASE_DATOS);
        t3.setPrioridad(Prioridad.MEDIA);
        t3.setUbicacion("Servidor SRV-SQL-01");
        t3.setDescripcion("Validar integridad del respaldo diferencial generado a las 02:00 AM en el almacenamiento NAS.");
        t3.setEstado(EstadoTicket.RESUELTO);
        t3.setCreador(jefe);
        t3.setTecnicoAsignado(soporte2);
        t3.setFechaCreacion(LocalDateTime.now().minusDays(1));
        t3.setFechaActualizacion(LocalDateTime.now().minusHours(18));
        t3.agregarBitacora(new BitacoraTicket(jefe, "Registro inicial", "Solicitud de verificación preventiva semanal de copias de seguridad."));
        t3.agregarBitacora(new BitacoraTicket(soporte2, "Resolución aplicada", "Backup verificado sin errores de consistencia (RESTORE VERIFYONLY OK)."));

        Ticket t4 = new Ticket();
        t4.setCodigo("TCK-1024");
        t4.setTitulo("Lentitud extrema al abrir hojas de cálculo pesadas en estación contable");
        t4.setCategoria(Categoria.HARDWARE_SOFTWARE);
        t4.setPrioridad(Prioridad.SIN_ASIGNAR);
        t4.setUbicacion("PC-CONTAB-02");
        t4.setDescripcion("El equipo tarda más de 3 minutos en iniciar sesión y presenta alto consumo de memoria RAM.");
        t4.setEstado(EstadoTicket.PENDIENTE);
        t4.setCreador(colaborador);
        t4.setFechaCreacion(LocalDateTime.now().minusMinutes(45));
        t4.setFechaActualizacion(LocalDateTime.now().minusMinutes(45));
        t4.agregarBitacora(new BitacoraTicket(colaborador, "Registro inicial", "Solicitud enviada a la cola de soporte técnico."));

        ticketRepository.saveAll(List.of(t1, t2, t3, t4));
    }
}