# CONTEXTO DEL PROYECTO SITRA

## Nombre

SITRA

Sistema web desarrollado para gestion de flota de camiones

---

# Tecnologías

Backend

- Java
- Spring Boot
- Spring MVC
- Spring Data JPA

Frontend

- Thymeleaf
- HTML5
- CSS3

Persistencia

- Spring Data JPA

---

# Arquitectura

El proyecto sigue una arquitectura MVC.

Cada módulo está compuesto por:

Controller
↓
Service
↓
Repository
↓
Entity (Model)

Los Controllers nunca deben acceder directamente al Repository.

Toda la lógica de negocio pertenece al Service.

---

# Estructura del proyecto

src

└── main

    ├── java
    
    │
    
    └── com.sitra.sitra
    
        ├── controller
        
        ├── model
        
        ├── repository
        
        ├── service
        
        └── SitraApplication
        
    └── resources
    
        ├── templates
        
        ├── static
        
        └── application.properties

---

# Templates

Los templates Thymeleaf están organizados por módulo.

Actualmente existen:

clientes/

- listaClientes.html
- formularioCliente.html

proveedores/

- listaProveedores.html
- formularioProveedor.html

fragments/

- layout.html

Cuando se agregue un nuevo módulo deberá seguir esta misma estructura.

---

# Archivos CSS

Cada pantalla tiene su CSS independiente.

Actualmente existen:

layout.css

listaClientes.css

formularioCliente.css

listaProveedores.css

formularioProveedor.css

No mezclar estilos de distintos módulos.

---

# Modelo de desarrollo

Cada entidad debe tener:

- Entity
- Repository
- Service
- Controller
- Templates
- CSS

Mantener siempre esta organización.

---

# Convenciones

No colocar lógica de negocio en los Controllers.

Usar inyección de dependencias mediante constructor.

Mantener nombres descriptivos.

Seguir el estilo existente del proyecto.

No modificar código existente si no es necesario.

---

# Frontend

Se utiliza Thymeleaf.

Toda nueva vista debe ser compatible con Thymeleaf.

Reutilizar el layout existente cuando sea posible.

Mantener el mismo estilo visual de las pantallas actuales.

---

# Objetivo

Cuando se solicite una nueva funcionalidad:

1. Analizar primero la arquitectura existente.

2. Reutilizar el código existente.

3. Mantener la misma organización del proyecto.

4. Generar código consistente con el resto de la aplicación.

5. Antes de realizar cambios importantes, explicar el plan de implementación.
---
# Cómo crear un nuevo módulo

Todo nuevo módulo debe contener:

model/

Entidad

repository/

Repositorio JPA

service/

Servicio

controller/

Controlador MVC

resources/templates/

carpetaDelModulo/
templates Thymeleaf del módulo

resources/static/style/
CSS del módulo

La navegación y el estilo deben ser consistentes con los módulos de Clientes y Proveedores.

Tomar esos módulos como referencia para implementar cualquier nueva funcionalidad.