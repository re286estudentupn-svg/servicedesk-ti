package pe.edu.upn.servicedesk.entity;

public enum EstadoTicket {
    PENDIENTE("Pendiente"),
    ASIGNADO("Asignado"),
    EN_PROGRESO("En Progreso"),
    RESUELTO("Resuelto");

    private final String etiqueta;

    EstadoTicket(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}