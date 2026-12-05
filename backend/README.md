# ServiceDesk-TI — Backend (API REST)

API RESTful para el **Sistema Web Distribuido para la Gestión, Monitoreo y Trazabilidad de Incidencias de TI en Entornos Corporativos (ServiceDesk-TI)**, desarrollado para el curso *Soluciones Web y Aplicaciones Distribuidas* (UPN).

## Stack Tecnológico
* **Lenguaje:** Java 21 (Eclipse Temurin)
* **Framework:** Spring Boot 3.4.5 (Spring Web, Spring Security, Spring Data JPA / Hibernate, Bean Validation)
* **Seguridad:** Autenticación sin estado con JWT (HS512) y cifrado de contraseñas con BCrypt
* **Base de datos:** MySQL Server 8.4 (`servicedesk_ti`) y perfil alternativo H2 en memoria

## Requisitos Previos
* JDK 21 instalado
* Apache Maven 3.9+ (o desde IntelliJ IDEA)
* MySQL Server 8.4 activo en `localhost:3306`

## Ejecución Local
1. **Con MySQL (por defecto):**
   Verifica las credenciales en `src/main/resources/application-mysql.properties` (usuario `root`, contraseña por defecto `root123` o variable de entorno `DB_PASSWORD`) y ejecuta `ServicedeskApplication` desde IntelliJ IDEA o en consola con:

        mvn spring-boot:run

   El sistema creará automáticamente la base de datos `servicedesk_ti`, sus tablas (`usuarios`, `tickets`, `bitacora_tickets`) y los datos iniciales.

2. **Sin MySQL (perfil H2 en memoria):**

        mvn spring-boot:run -Dspring-boot.run.profiles=h2

La API quedará disponible en `http://localhost:8080/api`.

## Cuentas de Prueba Precargadas
| Rol | Correo Corporativo | Contraseña |
|---|---|---|
| **Jefe de TI** | `admin@empresa.pe` | `admin123` |
| **Soporte Técnico TI** | `soporte1@empresa.pe` | `soporte123` |
| **Soporte Técnico TI** | `soporte2@empresa.pe` | `soporte123` |
| **Usuario Final** | `usuario@empresa.pe` | `usuario123` |

## Pruebas Automatizadas con Postman
Importar el archivo `postman/ServiceDeskTI.postman_collection.json` en Postman Desktop y ejecutar la colección completa desde *Collection Runner* (25 peticiones y 46 aserciones).