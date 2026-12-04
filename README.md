# SITRA

**SITRA** (Sistema Integral de TRAnsporte) es una aplicación web para la gestión operativa y administrativa de una flota de camiones. Centraliza la información de vehículos, choferes, viajes, clientes, proveedores, cobranzas, pagos y documentación con vencimientos.

> Estado: proyecto en desarrollo activo. Actualmente no cuenta con una instancia pública de producción.

## Propósito

SITRA busca concentrar, en una sola herramienta, los datos necesarios para la operación diaria de una empresa de transporte: registrar viajes y sus costos, administrar la flota y sus documentos, mantener cuentas corrientes de clientes y proveedores, y anticipar vencimientos importantes.

## Funcionalidades implementadas

- **Dashboard:** resumen operativo y alertas de vencimiento para camiones, documentación y carnets de choferes.
- **Camiones:** alta, edición, consulta, baja lógica y reactivación; gestión de documentos asociados y registro de pagos.
- **Choferes:** administración de datos, asignación de camiones y seguimiento de la vigencia del carnet.
- **Viajes:** registro y consulta de viajes, incluyendo información económica y operativa.
- **Clientes:** gestión de clientes, cuenta corriente, facturas de venta, cobros parciales o totales y saldo acumulado.
- **Proveedores:** gestión de proveedores, cuenta corriente, facturas de compra, pagos parciales o totales y saldo acumulado.
- **Cheques:** registro, edición, listado y control de cheques.
- **Autenticación:** inicio de sesión, cierre de sesión y registro de usuarios.

Las bajas de entidades con actividad asociada se conservan como bajas lógicas; los registros pueden reactivarse. Las reglas de negocio detalladas se encuentran en [docs/reglas-negocio.md](docs/reglas-negocio.md).

## Tecnologías

| Área | Tecnologías |
| --- | --- |
| Lenguaje y plataforma | Java 21, Maven Wrapper |
| Backend | Spring Boot 4.1, Spring MVC, Spring Data JPA, Hibernate |
| Vistas | Thymeleaf, HTML5, CSS3 y JavaScript |
| Seguridad | `spring-security-crypto` para el manejo de credenciales |
| Datos en desarrollo | H2 en archivo local |
| Datos en producción | PostgreSQL |
| Pruebas | Spring Boot Test, JUnit |

## Arquitectura

La aplicación sigue una arquitectura MVC organizada en capas. Cada módulo funcional concentra su entidad, repositorio, servicio, controlador, vistas Thymeleaf y estilos.

```text
Navegador
    ↓
Controller (Spring MVC)
    ↓
Service (reglas de negocio)
    ↓
Repository (Spring Data JPA)
    ↓
Base de datos
```

- **Controller:** recibe solicitudes HTTP, prepara el modelo y selecciona la vista.
- **Service:** contiene validaciones y reglas de negocio.
- **Repository:** encapsula el acceso a datos mediante JPA.
- **Entity/modelo:** representa el dominio persistido.

Para más detalle, consultar [docs/arquitectura.md](docs/arquitectura.md) y [docs/convenciones.md](docs/convenciones.md).

## Requisitos previos

- JDK 21.
- No es necesario instalar Maven globalmente: el repositorio incluye Maven Wrapper (`mvnw` y `mvnw.cmd`).
- PostgreSQL únicamente si se ejecutará con el perfil de producción.

## Ejecutar en desarrollo

1. Clonar el repositorio y abrir una terminal en su directorio raíz.
2. En Windows, ejecutar:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   En macOS o Linux:

   ```bash
   ./mvnw spring-boot:run
   ```

3. Abrir `http://localhost:8080` en el navegador.

Por defecto, el entorno local utiliza una base H2 persistida en `data/sitradb`. La consola de H2 está disponible en `http://localhost:8080/h2-console`.

### Credenciales de desarrollo

Las credenciales de administración se configuran mediante las variables de entorno `SITRA_ADMIN_EMAIL`, `SITRA_ADMIN_PASSWORD`, `SITRA_ADMIN_NOMBRE` y `SITRA_ADMIN_APELLIDO`. Definí valores propios para tu entorno y nunca publiques contraseñas reales.

## Ejecutar las pruebas

La suite cubre el arranque de la aplicación, validaciones de cheques, alertas de vencimiento, documentos, cuenta corriente de clientes y proveedores, liberación de cheques e historial de proveedores al cambiar el CUIT.

En Windows:

```powershell
.\mvnw.cmd test
```

En macOS o Linux:

```bash
./mvnw test
```

## Configuración de producción

El perfil `prod` usa PostgreSQL, deshabilita la consola H2 y el registro SQL, y habilita la caché de Thymeleaf. Para iniciarlo:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Antes de hacerlo, definir estas variables de entorno:

| Variable | Descripción |
| --- | --- |
| `SPRING_DATASOURCE_URL` | URL JDBC de PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | Usuario de la base de datos |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña de la base de datos |
| `SITRA_ADMIN_EMAIL` | Correo del administrador inicial |
| `SITRA_ADMIN_PASSWORD` | Contraseña segura del administrador inicial |
| `SITRA_ADMIN_NOMBRE` | Nombre del administrador |
| `SITRA_ADMIN_APELLIDO` | Apellido del administrador |
| `PORT` | Puerto HTTP opcional; por defecto, `8080` |

No se deben versionar credenciales reales ni cadenas de conexión con secretos.

## Estructura del repositorio

```text
src/
├── main/
│   ├── java/com/sitra/sitra/
│   │   ├── camiones/       # Flota y documentos
│   │   ├── choferes/       # Conductores y carnets
│   │   ├── viajes/         # Gestión de viajes
│   │   ├── clientes/       # Clientes y cuenta corriente
│   │   ├── proveedor/      # Proveedores y cuenta corriente
│   │   ├── cheques/        # Cheques
│   │   ├── usuarios/       # Autenticación
│   │   ├── dashboard/      # Inicio y alertas
│   │   ├── documento/      # Documentación de camiones
│   │   └── config/         # Configuración web y migraciones
│   └── resources/
│       ├── templates/      # Vistas Thymeleaf
│       ├── static/         # CSS y JavaScript
│       └── application*.properties
├── src/test/               # Pruebas automatizadas
├── docs/                   # Arquitectura, reglas y documentación por módulo
├── pom.xml                 # Dependencias y configuración Maven
└── mvnw*                   # Maven Wrapper
```

## Documentación complementaria

- [Arquitectura](docs/arquitectura.md)
- [Convenciones de desarrollo](docs/convenciones.md)
- [Guía para nuevos módulos](docs/desarrollo.md)
- [Reglas de negocio](docs/reglas-negocio.md)
- [Módulo de clientes](docs/modulos/clientes.md)
- [Módulo de proveedores](docs/modulos/proveedores.md)

## Desarrollo y contribuciones

El proyecto está en evolución. Al incorporar un módulo nuevo, mantener la estructura por capas del proyecto y agregar, como mínimo, entidad, repositorio, servicio, controlador, vistas, estilos y documentación relacionada. Los módulos de clientes y proveedores constituyen la referencia de implementación actual.

## Responsable

**Mateo Bogado Mazzola**

## Licencia

La licencia del proyecto todavía no fue definida. Hasta que se incorpore un archivo `LICENSE`, no se otorga ninguna licencia explícita de uso, modificación o distribución.
