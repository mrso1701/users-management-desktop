# users-menagement-desktop-hezagonal-ddd
Ejemplo de una aplicación Desktop que hace CRUDL y control de acceso de Usuarios, escrita en Java,  arquitectura Hexagonal y enfoque DDD, usando buenas practicas y Clean code
Este es un ejemplo de Proyecto Java con hexagonal para los alumnos de UdeC

# Sistema de Gestión y Reportes — Concesionario de Vehículos (CEA 29)

Aplicación de consola desarrollada en **Java 17** bajo **Arquitectura Hexagonal (Ports & Adapters)** con persistencia JDBC sobre **MySQL remoto (Aiven Cloud)**, exportación de reportes mediante el **Patrón Strategy** (`JSON`, `Excel .xlsx`, `PDF`) y notificaciones por correo electrónico vía **SMTP (Brevo)**.

---

## 1. Arquitectura del Proyecto

El código fuente sigue una separación estricta de responsabilidades por capas:

* **`domain`**: Entidades del dominio (`UserModel`, `EmailDestinationModel`), Value Objects (`UserEmail`, `UserId`, `UserName`, `UserPassword`), enumeraciones, eventos de dominio y excepciones de negocio sin acoplamiento a infraestructura.
* **`application`**:
  * **Puertos de salida (`port/out`)**: Contratos desacoplados (`ConcesionarioQueryRepositoryPort`, `ReportExportStrategyPort`, `EmailSenderPort`, `UserRepositoryPort`).
  * **Servicios (`service`)**: Orquestación de casos de uso (`ConcesionarioQueryService`, `ReportExportAndNotifyService`, `EmailNotificationService`, servicios CRUD de usuarios).
* **`infrastructure`**:
  * **`adapter/persistence`**: Configuración JDBC SSL (`DatabaseConnectionFactory`, `DatabaseConfig`) y repositorios MySQL con consultas parametrizadas (`PreparedStatement`).
  * **`adapter/export`**: Implementaciones concretas del **Patrón Strategy** (`JsonReportExporter`, `ExcelReportExporter`, `PdfReportExporter`).
  * **`adapter/email`**: Adaptador SMTP (`JavaMailEmailSenderAdapter`) basado en Jakarta Mail / JavaMail.
  * **`config`**: Contenedor de inyección de dependencias manual (`DependencyContainer`) y lectura segura de propiedades (`AppProperties`).
  * **`entrypoint/desktop`**: Controladores (`UserController`, `ConcesionarioQueryController`) e interfaces de consola (`UserManagementCli`, `ConcesionarioReportesCli`).

---

## 2. Requisitos Previos

* **Java Development Kit (JDK) 17** o superior.
* **Apache Maven 3.8+**.
* Acceso a una instancia **MySQL 8.0+** (local o remota en Aiven Cloud con SSL).
* Una cuenta de proveedor **SMTP** (como **Brevo**) para el envío de notificaciones de reportes.

---

## 3. Configuración de Credenciales (Variables de Entorno)

Por seguridad, ninguna contraseña o clave real se almacena en el repositorio ni se incluye en los correos o reportes generados. El sistema lee los parámetros sensibles desde variables de entorno del sistema operativo:

| Variable | Descripción | Ejemplo / Valor Referencial |
| :--- | :--- | :--- |
| `DB_HOST` | Host del servidor MySQL remoto (Aiven) | `mysql-xxxx-concesionario.aivencloud.com` |
| `DB_PORT` | Puerto del servicio MySQL | `26413` |
| `DB_NAME` | Nombre de la base de datos | `defaultdb` |
| `DB_USERNAME` | Usuario de conexión a MySQL | `avnadmin` |
| `DB_PASSWORD` | Contraseña de acceso a MySQL | `********` |
| `SMTP_HOST` | Servidor de correo saliente SMTP | `smtp-relay.brevo.com` |
| `SMTP_PORT` | Puerto SMTP con STARTTLS | `587` |
| `SMTP_USERNAME` | Usuario SMTP proporcionado por Brevo | `usuario@smtp-brevo.com` |
| `SMTP_PASSWORD` | Clave SMTP proporcionada por Brevo | `********` |
| `SMTP_FROM_ADDRESS` | Dirección de correo remitente verificada | `notificaciones@dominio.com` |
| `SMTP_FROM_NAME` | Nombre visible del remitente | `Concesionario CEA 29` |

*(Nota: Si no se definen variables de entorno de base de datos, la aplicación toma los valores por defecto de `src/main/resources/application.properties` apuntando a `localhost:3306`).*

---

## 4. Base de Datos (CEA 29)

Los scripts SQL para crear el esquema e insertar datos de prueba se encuentran en el repositorio (tablas `concesionarios`, `servicios_oficiales`, `modelos`, `extras`, `modelo_extra`, `vehiculos`, `vendedores`, `ventas` y `users`).

Ejecute primero el script DDL de creación de tablas y posteriormente el script DML de carga inicial sobre la base de datos configurada en `DB_NAME`.

---

## 5. Ejecución de Pruebas Unitarias

Para ejecutar la suite completa de pruebas unitarias con JUnit 5 y Mockito:

```bash
mvn test