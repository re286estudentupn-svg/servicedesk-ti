package pe.edu.upn.servicedesk.entity;

public enum Categoria {
    RED_WIFI("Redes y Conectividad"),
    ERP_ODOO("ERP Odoo / Sistemas"),
    BASE_DATOS("Bases de Datos y Backups"),
    HARDWARE_SOFTWARE("Hardware y Equipos"),
    SOFTWARE_OFIMATICA("Software y Ofimática"),
    IMPRESORAS_PERIFERICOS("Impresoras y Periféricos"),
    CORREO_COLABORACION("Correo y Microsoft 365"),
    ACCESOS_CUENTAS("Accesos y Cuentas"),
    SEGURIDAD_INFORMATICA("Seguridad Informática");

    private final String etiqueta;

    Categoria(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}