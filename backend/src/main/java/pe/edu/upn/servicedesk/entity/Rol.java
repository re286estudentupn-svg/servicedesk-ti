package pe.edu.upn.servicedesk.entity;

public enum Rol {
    USUARIO_FINAL("Usuario Final"),
    SOPORTE_TI("Soporte Técnico TI"),
    JEFE_TI("Jefe de TI");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}