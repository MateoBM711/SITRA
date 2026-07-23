# Patrones del Proyecto

Este documento describe los patrones de diseño y las convenciones arquitectónicas que se utilizan de forma consistente en SITRA.

Toda nueva funcionalidad debe respetar estos patrones.

---

# Arquitectura MVC

El proyecto implementa el patrón Model - View - Controller.

```
Usuario
    │
    ▼
Controller
    │
    ▼
Service
    │
    ▼
Repository
    │
    ▼
Base de Datos
```

Responsabilidades:

- Controller: recibe solicitudes HTTP y prepara las vistas.
- Service: implementa la lógica de negocio.
- Repository: acceso a datos.
- Model: representa las entidades del dominio.

---

# Repository Pattern

El acceso a la base de datos siempre se realiza mediante repositorios que extienden `JpaRepository`.

Ejemplo:

- ClienteRepository
- ProveedorRepository

No realizar consultas SQL directamente desde otras capas.

---

# Service Layer

Toda regla de negocio debe implementarse en la capa Service.

Los controladores no deben contener lógica de negocio compleja.

---

# Soft Delete

Los registros no se eliminan físicamente.

La eliminación consiste en:

```java
activo = false;
```

Las consultas normales deben devolver únicamente registros activos.

Ejemplo:

```java
findByActivoTrue()
```

---

# Post / Redirect / Get

Después de procesar un formulario se realiza una redirección.

Ejemplo:

```
POST /clientes/guardar

↓

redirect:/clientes

↓

GET /clientes
```

Este patrón evita el reenvío accidental del formulario al actualizar la página.

---

# Preservación de datos sensibles

Cuando se edita una entidad existente:

1. Se recupera el registro actual desde la base de datos.
2. Se conservan los campos que no deben modificarse desde el formulario.
3. Se actualizan únicamente los campos permitidos.

Actualmente se preservan:

Cliente

- activo
- saldoActual

Proveedor

- activo
- saldoActual

---

# Organización por módulos

Cada módulo debe contener:

- Entity
- Repository
- Service
- Controller
- Templates
- CSS

Ejemplo:

```
clientes/

Cliente.java

ClienteRepository.java

ClienteService.java

ClienteController.java

templates/clientes/

static/style/
```

---

# Thymeleaf

Todas las vistas deben utilizar Thymeleaf.

Los formularios deben utilizar:

- th:object
- th:field

Las rutas deben generarse mediante:

- th:href
- th:action

---

# Reutilización

Antes de crear una solución nueva se debe verificar si ya existe una implementación similar.

Actualmente los módulos de referencia son:

- Clientes
- Proveedores

Todo nuevo módulo debe seguir la misma estructura y estilo.

---

# Controller Advice

Las variables compartidas entre todas las vistas deben centralizarse mediante `@ControllerAdvice`.

Actualmente:

- currentUri

No repetir esta lógica en cada controlador.

---

# Objetivo

Mantener una arquitectura uniforme y facilitar la incorporación de nuevos módulos sin modificar la estructura existente.