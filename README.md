# ServiceDesk-TI — Sistema Web Distribuido de Gestión de Incidencias de TI

Proyecto Final del curso **Soluciones Web y Aplicaciones Distribuidas** (Universidad Privada del Norte — Grupo 15).

## Estructura del Repositorio
* `backend/`: API REST desarrollada en **Java 21 + Spring Boot 3.4.5** (Spring Security, JWT, Spring Data JPA / Hibernate, MySQL 8.4 y colección de pruebas en `backend/postman/ServiceDeskTI.postman_collection.json`).
* `frontend/`: Aplicación SPA desarrollada en **Angular 22 + Bootstrap 5.3** con vistas y permisos diferenciados por rol (`JEFE_TI`, `SOPORTE_TI`, `USUARIO_FINAL`).

## Requisitos Previos
* **Java JDK 21** (Eclipse Temurin) y **Apache Maven 3.9+**
* **MySQL Server 8.4** activo en `localhost:3306` (opcional si se usa el perfil `h2`)
* **Node.js 22 LTS** y **Angular CLI 22**

## Instrucciones de Ejecución Local

### 1. Levantar el Backend (`http://localhost:8080/api`)
1. Ingresar a la carpeta del servidor:
   `cd backend`
2. Definir la contraseña de MySQL mediante variable de entorno (si tu usuario `root` tiene clave) y ejecutar:
   `set DB_PASSWORD=tu_clave_mysql`
   `mvn spring-boot:run`
3. **Alternativa sin MySQL (base de datos H2 en memoria):**
   `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

### 2. Levantar el Frontend (`http://localhost:4200`)
1. En otra terminal, ingresar a la carpeta cliente:
   `cd frontend`
2. Instalar dependencias e iniciar el servidor de desarrollo:
   `npm install`
   `ng serve`
3. Abrir `http://localhost:4200` en el navegador.

## Cuentas de Demostración Precargadas
| Rol | Correo Corporativo | Contraseña |
|---|---|---|
| **Jefe de TI** | `admin@empresa.pe` | `admin123` |
| **Soporte Técnico TI** | `soporte1@empresa.pe` | `soporte123` |
| **Soporte Técnico TI** | `soporte2@empresa.pe` | `soporte123` |
| **Usuario Final** | `usuario@empresa.pe` | `usuario123` |

## Pruebas de API con Postman
Importar el archivo `backend/postman/ServiceDeskTI.postman_collection.json` en Postman Desktop y ejecutar la colección completa desde *Collection Runner* (25 peticiones y 46 aserciones).
